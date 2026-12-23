package com.example.sewanada.data.remote

import android.content.Context
import com.example.sewanada.Config
import com.example.sewanada.data.local.TokenStorage
import com.example.sewanada.data.repository.AppRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Menambahkan header Authorization: Bearer <access_token> ke setiap request. */
class AuthInterceptor(private val tokens: TokenStorage) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val req = chain.request()
        if (req.header("Authorization") != null) return chain.proceed(req)

        // Ambil token secara aman menggunakan runBlocking di luar main thread (karena diakses dari OkHttp background thread)
        val token = try {
            runBlocking { tokens.accessToken.first() }
        } catch (e: Exception) {
            null
        }

        val newReq = if (!token.isNullOrEmpty()) {
            req.newBuilder().header("Authorization", "Bearer $token").build()
        } else {
            req
        }
        return chain.proceed(newReq)
    }
}

class TokenAuthenticator(
    private val tokens: TokenStorage,
    private val getRefreshApi: () -> ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val sent = response.request.header("Authorization")?.removePrefix("Bearer ")

        // Jika request awal tidak pakai token (seperti /auth/login atau /auth/register), jangan di-refresh
        if (sent.isNullOrEmpty()) return null
        if (responseCount(response) >= 2) return null

        return synchronized(this) {
            val current = try {
                runBlocking { tokens.accessToken.first() }
            } catch (e: Exception) {
                null
            }

            // Jika token sudah diperbarui oleh request lain, ulangi pakai token baru
            if (!current.isNullOrEmpty() && current != sent) {
                return@synchronized retry(response, current)
            }

            val refreshToken = try {
                runBlocking { tokens.refreshToken.first() }
            } catch (e: Exception) {
                null
            }

            if (refreshToken.isNullOrEmpty()) {
                runBlocking { tokens.clear() }
                return@synchronized null
            }

            try {
                // Panggil API refresh secara synchronous menggunakan lazy/provider API agar tidak circular dependency
                val result = runBlocking {
                    runCatching { getRefreshApi().refresh(mapOf("refresh_token" to refreshToken)) }.getOrNull()
                }
                val data = result?.data
                if (data == null) {
                    runBlocking { tokens.clear() }
                    return@synchronized null
                }
                runBlocking {
                    tokens.saveTokens(data.accessToken, data.refreshToken ?: refreshToken)
                }
                retry(response, data.accessToken)
            } catch (e: Exception) {
                runBlocking { tokens.clear() }
                null
            }
        }
    }

    private fun retry(response: Response, token: String) =
        response.request.newBuilder().header("Authorization", "Bearer $token").build()

    private fun responseCount(response: Response): Int {
        var r: Response? = response
        var n = 1
        while (r?.priorResponse != null) { n++; r = r.priorResponse }
        return n
    }
}

object ServiceLocator {
    lateinit var tokens: TokenStorage
    lateinit var api: ApiService
    lateinit var repo: AppRepository

    fun init(context: Context) {
        tokens = TokenStorage(context.applicationContext)
        val logging = HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }

        // Klien polos khusus untuk refresh token
        val plainClient = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        val plainRetrofit = retrofit(plainClient)
        val plainApi = plainRetrofit.create(ApiService::class.java)

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokens))
            .authenticator(TokenAuthenticator(tokens) { plainApi })
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()

        api = retrofit(client).create(ApiService::class.java)
        repo = AppRepository(api, tokens)
    }

    private fun retrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(Config.BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}