package com.example.sewanada.data.repository

import com.example.sewanada.data.local.TokenStorage
import com.example.sewanada.data.model.*
import com.example.sewanada.data.remote.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.IOException

class AppRepository(private val api: ApiService, private val tokens: TokenStorage) {

    // ---------- Helper ----------
    private fun parseError(e: Throwable): String = when (e) {
        is HttpException -> {
            val body = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
            runCatching { Gson().fromJson(body, ApiResponse::class.java)?.message }.getOrNull()
                ?: "Terjadi kesalahan (${e.code()})"
        }
        is IOException -> "Tidak dapat terhubung ke server"
        else -> e.message ?: "Terjadi kesalahan"
    }

    private suspend fun <T> safe(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Throwable) {
        Result.failure(Exception(parseError(e)))
    }

    private fun <T> ApiResponse<T>.need(): T = data ?: throw Exception(message ?: "Data kosong")
    private fun text(s: String): RequestBody = s.toRequestBody("text/plain".toMediaType())

    // ---------- Auth ----------
    suspend fun login(email: String, password: String) = safe {
        val d = api.login(mapOf("email" to email, "password" to password)).need()
        tokens.save(d.accessToken, d.refreshToken ?: "", d.user ?: throw Exception("Data pengguna kosong"))
    }

    suspend fun register(name: String, email: String, password: String, phone: String, role: String, shop: String) = safe {
        api.register(
            mapOf("name" to name, "email" to email, "password" to password,
                "phone" to phone, "role" to role, "shop_name" to shop)
        ); Unit
    }

    suspend fun logout() {
        val refresh = tokens.refreshToken.first()
        runCatching { if (refresh != null) api.logout(mapOf("refresh_token" to refresh)) }
        tokens.clear()
    }

    suspend fun me() = safe { api.me().need() }
    suspend fun updateMe(name: String, phone: String, shop: String, address: String) = safe {
        val u = api.updateMe(mapOf("name" to name, "phone" to phone, "shop_name" to shop, "address" to address)).need()
        tokens.updateName(u.name); u
    }

    // ---------- Kategori ----------
    suspend fun categories(search: String? = null) = safe { api.categories(search?.ifBlank { null }).data ?: emptyList() }
    suspend fun saveCategory(id: Int?, name: String, desc: String) = safe {
        val body = mapOf("name" to name, "description" to desc)
        if (id == null) api.createCategory(body) else api.updateCategory(id, body); Unit
    }
    suspend fun deleteCategory(id: Int) = safe { api.deleteCategory(id); Unit }

    // ---------- Alat ----------
    suspend fun instruments(search: String?, category: Int?, from: String?, to: String?) = safe {
        api.instruments(search?.ifBlank { null }, category, from, to).data ?: emptyList()
    }
    suspend fun myInstruments() = safe { api.myInstruments().data ?: emptyList() }
    suspend fun instrument(id: Int) = safe { api.instrument(id).need() }

    suspend fun saveInstrument(
        id: Int?, name: String, brand: String, categoryId: Int, price: String,
        stock: String, condition: String, desc: String, photo: ByteArray?
    ) = safe {
        val fields = mapOf(
            "name" to text(name), "brand" to text(brand), "category_id" to text(categoryId.toString()),
            "price_per_day" to text(price), "stock" to text(stock),
            "condition" to text(condition), "description" to text(desc)
        )
        val part = photo?.let {
            MultipartBody.Part.createFormData("photo", "photo.jpg", it.toRequestBody("image/jpeg".toMediaType()))
        }
        if (id == null) api.createInstrument(fields, part) else api.updateInstrument(id, fields, part); Unit
    }
    suspend fun deleteInstrument(id: Int) = safe { api.deleteInstrument(id); Unit }

    // ---------- Transaksi ----------
    suspend fun createRental(instrumentId: Int, qty: Int, start: String, end: String, note: String) = safe {
        api.createRental(
            mapOf("instrument_id" to instrumentId, "quantity" to qty,
                "start_date" to start, "end_date" to end, "note" to note)
        ); Unit
    }
    suspend fun myRentals() = safe { api.myRentals().data ?: emptyList() }
    suspend fun incomingRentals() = safe { api.incomingRentals().data ?: emptyList() }
    suspend fun receipt(id: Int) = safe { api.receipt(id).need() }
    suspend fun setRentalStatus(id: Int, status: String) = safe { api.setRentalStatus(id, mapOf("status" to status)); Unit }
    suspend fun setPayment(id: Int, paid: String) = safe { api.setRentalStatus(id, mapOf("payment_status" to paid)); Unit }
    suspend fun cancelRental(id: Int) = safe { api.cancelRental(id); Unit }

    // ---------- Review ----------
    suspend fun reviews(instrumentId: Int) = safe { api.reviews(instrumentId).data ?: emptyList() }
    suspend fun createReview(rentalId: Int, rating: Int, comment: String) = safe {
        api.createReview(mapOf("rental_id" to rentalId, "rating" to rating, "comment" to comment)); Unit
    }
    suspend fun updateReview(id: Int, rating: Int, comment: String) = safe {
        api.updateReview(id, mapOf("rating" to rating, "comment" to comment)); Unit
    }
    suspend fun deleteReview(id: Int) = safe { api.deleteReview(id); Unit }

    // ---------- Admin ----------
    suspend fun adminUsers(search: String?) = safe { api.adminUsers(search?.ifBlank { null }).data ?: emptyList() }
    suspend fun setUserRole(id: Int, role: String) = safe { api.setUserRole(id, mapOf("role" to role)); Unit }
    suspend fun deleteUser(id: Int) = safe { api.deleteUser(id); Unit }
}
