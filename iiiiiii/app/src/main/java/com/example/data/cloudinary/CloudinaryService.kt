package com.example.data.cloudinary

import android.graphics.Bitmap
import com.example.utils.AppConfig
import com.example.utils.ImageUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class CloudinaryUploadResult {
    data class Success(val imageUrl: String, val publicId: String) : CloudinaryUploadResult()
    data class Error(val message: String) : CloudinaryUploadResult()
}

class CloudinaryService(
    private var cloudName: String = AppConfig.DEFAULT_CLOUDINARY_CLOUD_NAME,
    private var uploadPreset: String = AppConfig.DEFAULT_CLOUDINARY_PRESET
) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    fun updateConfig(newCloudName: String, newUploadPreset: String) {
        if (newCloudName.isNotBlank()) cloudName = newCloudName.trim()
        if (newUploadPreset.isNotBlank()) uploadPreset = newUploadPreset.trim()
    }

    suspend fun uploadImage(bitmap: Bitmap): CloudinaryUploadResult = withContext(Dispatchers.IO) {
        try {
            val imageBytes = ImageUtils.bitmapToByteArray(bitmap, quality = 85)
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart(
                    "file",
                    "upload_${System.currentTimeMillis()}.jpg",
                    imageBytes.toRequestBody("image/jpeg".toMediaTypeOrNull())
                )
                .build()

            val url = "https://api.cloudinary.com/v1_1/$cloudName/image/upload"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            val responseBody = response.body?.string()

            if (response.isSuccessful && responseBody != null) {
                val json = JSONObject(responseBody)
                val secureUrl = json.optString("secure_url", "")
                val publicId = json.optString("public_id", "")
                if (secureUrl.isNotEmpty()) {
                    return@withContext CloudinaryUploadResult.Success(secureUrl, publicId)
                }
            }

            return@withContext CloudinaryUploadResult.Error("Upload failed: ${response.message}")
        } catch (e: Exception) {
            return@withContext CloudinaryUploadResult.Error(e.localizedMessage ?: "Image upload failed.")
        }
    }
}
