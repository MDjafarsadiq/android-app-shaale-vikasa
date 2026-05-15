package com.mindmatrix.shaalevikas.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.storage.FirebaseStorage
import com.mindmatrix.shaalevikas.model.Need
import com.mindmatrix.shaalevikas.model.Donor
import com.mindmatrix.shaalevikas.model.School
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import android.net.Uri

/**
 * Firebase Repository for real-time data synchronization
 * Handles all Firebase Database and Storage operations
 */
class FirebaseRepository {
    
    private val database = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()
    
    private val needsRef = database.getReference("needs")
    private val donorsRef = database.getReference("donors")
    private val schoolRef = database.getReference("school")
    private val imagesRef = storage.reference.child("images")
    
    /**
     * Real-time updates for needs
     */
    fun getNeedsFlow(): Flow<List<Need>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val needs = snapshot.children.mapNotNull { 
                    it.getValue(Need::class.java) 
                }
                trySend(needs)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        needsRef.addValueEventListener(listener)
        awaitClose { needsRef.removeEventListener(listener) }
    }
    
    /**
     * Real-time updates for donors
     */
    fun getDonorsFlow(): Flow<List<Donor>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val donors = snapshot.children.mapNotNull { 
                    it.getValue(Donor::class.java) 
                }
                trySend(donors)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        
        donorsRef.addValueEventListener(listener)
        awaitClose { donorsRef.removeEventListener(listener) }
    }
    
    /**
     * Add new need to Firebase
     */
    fun addNeed(need: Need, onSuccess: () -> Unit, onError: (String) -> Unit) {
        needsRef.child(need.id.toString()).setValue(need)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Unknown error") }
    }
    
    /**
     * Update need progress
     */
    fun updateNeedProgress(needId: Int, amountCollected: Double) {
        needsRef.child(needId.toString())
            .child("amountCollected")
            .setValue(amountCollected)
    }
    
    /**
     * Add new donor
     */
    fun addDonor(donor: Donor, onSuccess: () -> Unit, onError: (String) -> Unit) {
        donorsRef.child(donor.id.toString()).setValue(donor)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it.message ?: "Unknown error") }
    }
    
    /**
     * Upload image to Firebase Storage
     */
    fun uploadImage(
        uri: Uri,
        imageName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit,
        onProgress: (Int) -> Unit
    ) {
        val imageRef = imagesRef.child(imageName)
        
        imageRef.putFile(uri)
            .addOnProgressListener { snapshot ->
                val progress = (100.0 * snapshot.bytesTransferred / snapshot.totalByteCount).toInt()
                onProgress(progress)
            }
            .addOnSuccessListener {
                // Get download URL
                imageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                    onSuccess(downloadUri.toString())
                }
            }
            .addOnFailureListener {
                onError(it.message ?: "Upload failed")
            }
    }
    
    /**
     * Update need with before/after photos
     */
    fun updateNeedPhotos(needId: Int, beforeUrl: String?, afterUrl: String?) {
        val updates = mutableMapOf<String, Any?>()
        beforeUrl?.let { updates["beforePhotoUrl"] = it }
        afterUrl?.let { updates["afterPhotoUrl"] = it }
        
        needsRef.child(needId.toString()).updateChildren(updates)
    }
    
    /**
     * Mark need as completed
     */
    fun completeNeed(needId: Int, completedDate: String) {
        val updates = mapOf(
            "status" to "Completed",
            "completedDate" to completedDate
        )
        needsRef.child(needId.toString()).updateChildren(updates)
    }
}
