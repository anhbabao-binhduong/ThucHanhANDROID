package com.example.myapplication

import android.content.Context
import android.net.Uri
import android.util.Log
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.logging.HttpLoggingInterceptor
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

object CloudinaryUploader {

    private const val TAG = "CloudinaryUploader"

    // ====== CẤU HÌNH CLOUDINARY ======
    private const val CLOUD_NAME = "dnqr57eal"
    private const val UNSIGNED_UPLOAD_PRESET = "android_unsigned"
    // =================================

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // Xem chi tiết request/response
            })
            .build()
    }

    /**
     * Upload ảnh bằng unsigned preset, trả về secure_url nếu thành công.
     */
    @Throws(Exception::class)

    fun uploadImage(context: Context, uri: Uri, folder: String? = null): String {
        Log.d(TAG, "Starting upload for URI: $uri")

        val url = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"

        // Đọc bytes từ URI
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: throw IllegalStateException("Không đọc được dữ liệu ảnh")

        Log.d(TAG, "Image size: ${bytes.size} bytes")

        val builder = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", UNSIGNED_UPLOAD_PRESET)
            .addFormDataPart(
                "file",
                "image_${System.currentTimeMillis()}.jpg",
                RequestBody.create("image/*".toMediaTypeOrNull(), bytes)
            )

        if (!folder.isNullOrBlank()) {
            builder.addFormDataPart("folder", folder)
            Log.d(TAG, "Uploading to folder: $folder")
        }

        val request = Request.Builder()
            .url(url)
            .post(builder.build())
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                val errorBody = response.body?.string() ?: "No error body"
                Log.e(TAG, "Upload failed - HTTP ${response.code}: $errorBody")
                throw RuntimeException("Upload thất bại (HTTP ${response.code}): $errorBody")
            }

            val body = response.body?.string().orEmpty()
            Log.d(TAG, "Upload response: $body")

            val json = JSONObject(body)
            if (json.has("secure_url")) {
                val secureUrl = json.getString("secure_url")
                Log.d(TAG, "Upload success: $secureUrl")
                return secureUrl
            } else {
                Log.e(TAG, "No secure_url in response: $body")
                throw RuntimeException("Không tìm thấy URL ảnh trong response")
            }
        }
    }

    /**
     * Upload async với callback
     */
    fun uploadImageAsync(
        context: Context,
        uri: Uri,
        folder: String? = null,
        callback: (String?) -> Unit
    ) {
        Log.d(TAG, "Starting async upload for URI: $uri")

        val url = "https://api.cloudinary.com/v1_1/$CLOUD_NAME/image/upload"

        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Không đọc được dữ liệu ảnh")

            Log.d(TAG, "Image size: ${bytes.size} bytes")

            val builder = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", UNSIGNED_UPLOAD_PRESET)
                .addFormDataPart(
                    "file",
                    "image_${System.currentTimeMillis()}.jpg",
                    RequestBody.create("image/*".toMediaTypeOrNull(), bytes)
                )

            if (!folder.isNullOrBlank()) {
                builder.addFormDataPart("folder", folder)
                Log.d(TAG, "Uploading to folder: $folder")
            }

            val request = Request.Builder()
                .url(url)
                .post(builder.build())
                .build()

            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    Log.e(TAG, "Upload failed: ${e.message}", e)
                    callback(null)
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        if (!response.isSuccessful) {
                            val errorBody = response.body?.string() ?: "No error body"
                            Log.e(TAG, "Upload failed - HTTP ${response.code}: $errorBody")
                            callback(null)
                            return
                        }

                        val body = response.body?.string().orEmpty()
                        Log.d(TAG, "Upload response: $body")

                        val json = JSONObject(body)
                        if (json.has("secure_url")) {
                            val secureUrl = json.getString("secure_url")
                            Log.d(TAG, "Upload success: $secureUrl")
                            callback(secureUrl)
                        } else {
                            Log.e(TAG, "No secure_url in response: $body")
                            callback(null)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing response: ${e.message}", e)
                        callback(null)
                    }
                }
            })

        } catch (e: Exception) {
            Log.e(TAG, "Upload preparation failed: ${e.message}", e)
            callback(null)
        }
    }

    /**
     * Kiểm tra cấu hình Cloudinary
     */
    fun testConfiguration(): Boolean {
        return try {
            !CLOUD_NAME.isBlank() && !UNSIGNED_UPLOAD_PRESET.isBlank()
        } catch (e: Exception) {
            false
        }
    }
}