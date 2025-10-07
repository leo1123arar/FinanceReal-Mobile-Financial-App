package com.example.financereal.utils

import android.content.Context
import android.net.Uri
import java.util.UUID
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object ImageStorageManager {
    
    // Store image locally only (no Firebase Storage)
    suspend fun storeImage(context: Context, imageUri: Uri): ImageStorageResult {
        return try {
            val localPath = storeImageLocally(context, imageUri)
            ImageStorageResult.LocalSuccess(localPath)
        } catch (e: Exception) {
            ImageStorageResult.Failure(e.message ?: "Failed to store image locally")
        }
    }
    
    private fun storeImageLocally(context: Context, imageUri: Uri): String {
        println("DEBUG: 📁 storeImageLocally() called with URI: $imageUri")
        
        // Use a simple user identifier (you can modify this as needed)
        val userId = "user_${System.currentTimeMillis()}"
        println("DEBUG: 📁 Generated userId: $userId")
        
        // Create local storage directory
        val imagesDir = File(context.filesDir, "transaction_images/$userId")
        println("DEBUG: 📁 Images directory path: ${imagesDir.absolutePath}")
        
        if (!imagesDir.exists()) {
            val created = imagesDir.mkdirs()
            println("DEBUG: 📁 Directory created: $created")
        } else {
            println("DEBUG: 📁 Directory already exists")
        }
        
        // Generate unique filename
        val fileName = "${UUID.randomUUID()}.jpg"
        val imageFile = File(imagesDir, fileName)
        println("DEBUG: 📁 Target file path: ${imageFile.absolutePath}")
        
        // Copy image to local storage
        println("DEBUG: 📁 Opening input stream for URI: $imageUri")
        val inputStream = context.contentResolver.openInputStream(imageUri)
        
        if (inputStream == null) {
            throw Exception("Could not open input stream for URI: $imageUri")
        }
        
        println("DEBUG: 📁 Input stream opened successfully")
        val outputStream = FileOutputStream(imageFile)
        println("DEBUG: 📁 Output stream created")
        
        inputStream.use { input ->
            outputStream.use { output ->
                val bytesCopied = input.copyTo(output)
                println("DEBUG: 📁 Copied $bytesCopied bytes")
            }
        }
        
        val localPath = imageFile.absolutePath
        println("DEBUG: 📁 Image stored locally: $localPath")
        
        // Verify file exists and has content
        if (imageFile.exists()) {
            val fileSize = imageFile.length()
            println("DEBUG: 📁 File exists with size: $fileSize bytes")
        } else {
            throw Exception("File was not created successfully")
        }
        
        return localPath
    }
    
    // Load image from local path only
    fun loadImage(imagePath: String): Bitmap? {
        return try {
            // Only handle local file paths
            val file = File(imagePath)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    // Check if image path is accessible (local files only)
    fun isImageAccessible(imagePath: String): Boolean {
        return try {
            // Only check if local file exists
            File(imagePath).exists()
        } catch (e: Exception) {
            false
        }
    }
    
    // Clean up old local images (optional maintenance)
    fun cleanupOldLocalImages(context: Context, olderThanDays: Int = 30) {
        try {
            val imagesDir = File(context.filesDir, "transaction_images")
            if (imagesDir.exists()) {
                val cutoffTime = System.currentTimeMillis() - (olderThanDays * 24 * 60 * 60 * 1000L)
                
                imagesDir.walkTopDown()
                    .filter { it.isFile && it.lastModified() < cutoffTime }
                    .forEach { it.delete() }
                
                println("DEBUG: Cleaned up old local images")
            }
        } catch (e: Exception) {
            println("DEBUG: Error cleaning up local images: ${e.message}")
        }
    }
}

// Result classes for local storage only
sealed class ImageStorageResult {
    data class LocalSuccess(val localPath: String) : ImageStorageResult()
    data class Failure(val error: String) : ImageStorageResult()
    
    fun getImagePath(): String? {
        return when (this) {
            is LocalSuccess -> localPath
            is Failure -> null
        }
    }
    
    fun isSuccess(): Boolean {
        return this is LocalSuccess
    }
}
