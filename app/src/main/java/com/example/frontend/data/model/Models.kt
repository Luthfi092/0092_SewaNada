package com.example.sewanada.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(val success: Boolean, val message: String?, val data: T?)

data class User(
    val id: Int,
    val name: String,
    val email: String,
    val role: String,
    val phone: String?,
    @SerializedName("shop_name") val shopName: String?,
    val address: String?,
    val avatar: String?
)

data class AuthData(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String?,
    val user: User?
)

data class Category(val id: Int, val name: String, val description: String?)

data class Instrument(
    val id: Int,
    @SerializedName("owner_id") val ownerId: Int,
    @SerializedName("category_id") val categoryId: Int,
    val name: String,
    val brand: String?,
    val description: String?,
    @SerializedName("price_per_day") val pricePerDay: Double,
    val stock: Int,
    val condition: String?,
    val photo: String?,
    @SerializedName("category_name") val categoryName: String?,
    @SerializedName("shop_name") val shopName: String?,
    @SerializedName("owner_name") val ownerName: String?,
    @SerializedName("avg_rating") val avgRating: Double?
)

data class Rental(
    val id: Int,
    @SerializedName("instrument_id") val instrumentId: Int,
    @SerializedName("instrument_name") val instrumentName: String?,
    val photo: String?,
    @SerializedName("renter_name") val renterName: String?,
    val quantity: Int,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("total_days") val totalDays: Int,
    @SerializedName("total_price") val totalPrice: Double,
    val status: String,
    @SerializedName("payment_status") val paymentStatus: String,
    val note: String?,
    @SerializedName("has_review") val hasReview: Int?
)

data class Review(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("user_name") val userName: String?,
    val rating: Int,
    val comment: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class Receipt(
    val id: Int,
    @SerializedName("instrument_name") val instrumentName: String,
    @SerializedName("renter_name") val renterName: String,
    @SerializedName("owner_name") val ownerName: String,
    @SerializedName("shop_name") val shopName: String?,
    val quantity: Int,
    @SerializedName("price_per_day") val pricePerDay: Double,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("total_days") val totalDays: Int,
    @SerializedName("total_price") val totalPrice: Double,
    val status: String,
    @SerializedName("payment_status") val paymentStatus: String,
    @SerializedName("created_at") val createdAt: String?
)
