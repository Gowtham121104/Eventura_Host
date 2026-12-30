package com.eventura.app.network

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream

class ProfileApiService(private val api: ProfileApi) {

    // ✅ REMOVED userId parameter - it comes from token now
    suspend fun getProfile(): Response<ProfileResponse> {
        return withContext(Dispatchers.IO) {
            api.getProfile()
        }
    }

    // ✅ REMOVED userId parameter
    suspend fun uploadProfileImage(
        context: Context,
        imageUri: Uri
    ): Response<ProfileResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(imageUri)
                val file = File(context.cacheDir, "upload_${System.currentTimeMillis()}.jpg")
                val outputStream = FileOutputStream(file)
                inputStream?.copyTo(outputStream)
                inputStream?.close()
                outputStream.close()

                val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
                val imagePart = MultipartBody.Part.createFormData("image", file.name, requestFile)

                // ✅ REMOVED userId parameter
                val response = api.uploadProfileImage(imagePart)

                file.delete()
                response
            } catch (e: Exception) {
                Log.e("ProfileApiService", "Upload error", e)
                throw e
            }
        }
    }

    // ✅ REMOVED userId parameter
    suspend fun updateProfile(
        name: String,
        email: String,
        phone: String
    ): Response<UpdateProfileResponse> {
        return withContext(Dispatchers.IO) {
            api.updateProfile(name, email, phone)
        }
    }

    // ✅ REMOVED userId parameter
    suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Response<ChangePasswordResponse> {
        return withContext(Dispatchers.IO) {
            api.changePassword(currentPassword, newPassword)
        }
    }
}