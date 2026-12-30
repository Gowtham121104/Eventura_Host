package com.eventura.app.utils

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.IOException

/**
 * Utility class for managing images through JSON metadata
 */
data class ImageMetadata(
    val id: String,
    val category: String,
    val type: String?,
    val service: String?,
    val fileName: String,
    val description: String,
    val tags: List<String>
)

class ImageManager private constructor() {
    private var imageMetadataList: List<ImageMetadata> = emptyList()
    private var isInitialized = false

    companion object {
        private const val TAG = "ImageManager"
        private const val IMAGE_METADATA_FILE = "images.json"
        private var INSTANCE: ImageManager? = null

        @JvmStatic
        fun getInstance(): ImageManager {
            if (INSTANCE == null) {
                INSTANCE = ImageManager()
            }
            return INSTANCE!!
        }
    }

    /**
     * Initialize the ImageManager with image metadata from JSON file
     */
    fun initialize(context: Context) {
        if (isInitialized) return

        try {
            val jsonString = context.assets.open(IMAGE_METADATA_FILE).bufferedReader().use { it.readText() }
            val listType = object : TypeToken<List<ImageMetadata>>() {}.type
            imageMetadataList = Gson().fromJson(jsonString, listType)
            isInitialized = true
            Log.d(TAG, "ImageManager initialized with ${imageMetadataList.size} images")
        } catch (e: IOException) {
            Log.e(TAG, "Error reading image metadata file", e)
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing image metadata", e)
        }
    }

    /**
     * Get image metadata by ID
     */
    fun getImageMetadataById(id: String): ImageMetadata? {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return null
        }
        
        return imageMetadataList.find { it.id == id }
    }

    /**
     * Get image file name by ID
     */
    fun getImageFileNameById(id: String): String? {
        return getImageMetadataById(id)?.fileName
    }

    /**
     * Get all images for a specific category
     */
    fun getImagesByCategory(category: String): List<ImageMetadata> {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return emptyList()
        }
        
        return imageMetadataList.filter { it.category == category }
    }

    /**
     * Get images by category and type
     */
    fun getImagesByCategoryAndType(category: String, type: String): List<ImageMetadata> {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return emptyList()
        }
        
        return imageMetadataList.filter { it.category == category && it.type == type }
    }

    /**
     * Get images by category and service
     */
    fun getImagesByCategoryAndService(category: String, service: String): List<ImageMetadata> {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return emptyList()
        }
        
        return imageMetadataList.filter { it.category == category && it.service == service }
    }

    /**
     * Search images by tags
     */
    fun searchImagesByTags(tags: List<String>): List<ImageMetadata> {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return emptyList()
        }
        
        return imageMetadataList.filter { metadata ->
            tags.any { tag -> metadata.tags.contains(tag) }
        }
    }

    /**
     * Get a random image from a specific category
     */
    fun getRandomImageFromCategory(category: String): ImageMetadata? {
        if (!isInitialized) {
            Log.w(TAG, "ImageManager not initialized")
            return null
        }
        
        val filtered = imageMetadataList.filter { it.category == category }
        return if (filtered.isNotEmpty()) filtered.random() else null
    }
}