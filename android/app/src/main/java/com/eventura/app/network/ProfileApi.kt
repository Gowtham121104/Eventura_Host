package com.eventura.app.network

import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ProfileApi {

    @GET("get_profile.php")  // ✅ REMOVED api/
    suspend fun getProfile(): Response<ProfileResponse>

    @Multipart
    @POST("upload_profile_image.php")  // ✅ REMOVED api/
    suspend fun uploadProfileImage(
        @Part image: MultipartBody.Part
    ): Response<ProfileResponse>

    @FormUrlEncoded
    @POST("update_profile.php")  // ✅ REMOVED api/
    suspend fun updateProfile(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("phone") phone: String
    ): Response<UpdateProfileResponse>

    @FormUrlEncoded
    @POST("change_password.php")  // ✅ REMOVED api/
    suspend fun changePassword(
        @Field("current_password") currentPassword: String,
        @Field("new_password") newPassword: String
    ): Response<ChangePasswordResponse>
}

// Response models
data class ProfileResponse(
    val success: Boolean,
    val message: String,
    val user: UserData?
)

data class UserData(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String?,
    val profile_image: String?
)

data class UpdateProfileResponse(
    val success: Boolean,
    val message: String,
    val data: UserData?
)

data class ChangePasswordResponse(
    val success: Boolean,
    val message: String
)