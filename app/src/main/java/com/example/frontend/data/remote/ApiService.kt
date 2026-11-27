package com.example.sewanada.data.remote

import com.example.sewanada.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface ApiService {
    // Auth
    @POST("auth/register") suspend fun register(@Body body: Map<String, String>): ApiResponse<Any>
    @POST("auth/login") suspend fun login(@Body body: Map<String, String>): ApiResponse<AuthData>
    @POST("auth/refresh") suspend fun refresh(@Body body: Map<String, String>): ApiResponse<AuthData>
    @POST("auth/logout") suspend fun logout(@Body body: Map<String, String>): ApiResponse<Any>
    @GET("users/me") suspend fun me(): ApiResponse<User>
    @PUT("users/me") suspend fun updateMe(@Body body: Map<String, String>): ApiResponse<User>

    // Kategori
    @GET("categories") suspend fun categories(@Query("search") search: String?): ApiResponse<List<Category>>
    @POST("categories") suspend fun createCategory(@Body body: Map<String, String>): ApiResponse<Any>
    @PUT("categories/{id}") suspend fun updateCategory(@Path("id") id: Int, @Body body: Map<String, String>): ApiResponse<Any>
    @DELETE("categories/{id}") suspend fun deleteCategory(@Path("id") id: Int): ApiResponse<Any>

    // Alat
    @GET("instruments") suspend fun instruments(
        @Query("search") search: String?,
        @Query("category") category: Int?,
        @Query("available_from") from: String?,
        @Query("available_to") to: String?
    ): ApiResponse<List<Instrument>>
    @GET("instruments/mine") suspend fun myInstruments(): ApiResponse<List<Instrument>>
    @GET("instruments/{id}") suspend fun instrument(@Path("id") id: Int): ApiResponse<Instrument>
    @Multipart @POST("instruments")
    suspend fun createInstrument(
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): ApiResponse<Any>
    @Multipart @PUT("instruments/{id}")
    suspend fun updateInstrument(
        @Path("id") id: Int,
        @PartMap fields: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part photo: MultipartBody.Part?
    ): ApiResponse<Any>
    @DELETE("instruments/{id}") suspend fun deleteInstrument(@Path("id") id: Int): ApiResponse<Any>

    // Transaksi
    @POST("rentals") suspend fun createRental(@Body body: Map<String, @JvmSuppressWildcards Any>): ApiResponse<Any>
    @GET("rentals/mine") suspend fun myRentals(): ApiResponse<List<Rental>>
    @GET("rentals/incoming") suspend fun incomingRentals(): ApiResponse<List<Rental>>
    @GET("rentals/{id}/receipt") suspend fun receipt(@Path("id") id: Int): ApiResponse<Receipt>
    @PATCH("rentals/{id}/status") suspend fun setRentalStatus(@Path("id") id: Int, @Body body: Map<String, String>): ApiResponse<Any>
    @PATCH("rentals/{id}/cancel") suspend fun cancelRental(@Path("id") id: Int): ApiResponse<Any>

    // Review
    @GET("instruments/{id}/reviews") suspend fun reviews(@Path("id") id: Int): ApiResponse<List<Review>>
    @POST("reviews") suspend fun createReview(@Body body: Map<String, @JvmSuppressWildcards Any>): ApiResponse<Any>
    @PUT("reviews/{id}") suspend fun updateReview(@Path("id") id: Int, @Body body: Map<String, @JvmSuppressWildcards Any>): ApiResponse<Any>
    @DELETE("reviews/{id}") suspend fun deleteReview(@Path("id") id: Int): ApiResponse<Any>

    // Admin
    @GET("admin/users") suspend fun adminUsers(@Query("search") search: String?): ApiResponse<List<User>>
    @PATCH("admin/users/{id}/role") suspend fun setUserRole(@Path("id") id: Int, @Body body: Map<String, String>): ApiResponse<Any>
    @DELETE("admin/users/{id}") suspend fun deleteUser(@Path("id") id: Int): ApiResponse<Any>
}
