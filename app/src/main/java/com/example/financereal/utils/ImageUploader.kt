package com.example.financereal.utils

import android.content.Context
import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import java.util.UUID

object ImageUploader {
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    
    suspend fun uploadImage(uri: Uri): String? {
        return try {
            val user = auth.currentUser
            if (user == null) {
                println("DEBUG: User not authenticated, cannot upload image")
                return null
            }
            
            // Create a unique filename
            val filename = "transaction_images/${user.uid}/${UUID.randomUUID()}.jpg"
            
            // Get reference to the storage location
            val storageRef = storage.reference.child(filename)
            
            // Upload the file
            storageRef.putFile(uri).await()
            
            // Get the download URL
            val downloadUrl = storageRef.downloadUrl.await()
            
            println("DEBUG: Image uploaded successfully: ${downloadUrl.toString()}")
            downloadUrl.toString()
        } catch (e: Exception) {
            println("DEBUG: Failed to upload image: ${e.message}")
            null
        }
    }
    
    suspend fun deleteImage(imageUrl: String): Boolean {
        return try {
            val user = auth.currentUser
            if (user == null) {
                println("DEBUG: User not authenticated, cannot delete image")
                return false
            }
            
            // Extract the path from the URL
            val storageRef = storage.getReferenceFromUrl(imageUrl)
            storageRef.delete().await()
            
            println("DEBUG: Image deleted successfully: $imageUrl")
            true
        } catch (e: Exception) {
            println("DEBUG: Failed to delete image: ${e.message}")
            false
        }
    }
}
