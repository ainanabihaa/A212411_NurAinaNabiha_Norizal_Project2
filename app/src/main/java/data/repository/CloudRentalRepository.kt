package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudRental
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.MetadataChanges
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import com.google.firebase.auth.FirebaseAuth

// Rental listings together with their Firestore metadata.
data class CloudRentalSnapshot(
    val listings: List<CloudRental>,
    val isFromCache: Boolean,
    val hasPendingWrites: Boolean
) {
    val isServerConfirmed: Boolean
        get() = !isFromCache && !hasPendingWrites
}

class CloudRentalRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val rentals = firestore.collection("rentals")

    // Generate a unique rental document ID.
    fun generateRentalId(): String {
        return rentals.document().id
    }

    // Create a new rental listing.
    fun addRental(rental: CloudRental): Task<Void> {
        return rentals.document(rental.id).set(rental)
    }

    // Retrieve rental listings and their metadata in real time.
    fun observeRentals(): Flow<CloudRentalSnapshot> = callbackFlow {

        val listener = rentals.addSnapshotListener(
            MetadataChanges.INCLUDE
        ) { snapshot, error ->

            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshot == null) {
                return@addSnapshotListener
            }

            try {

                val rentalList = snapshot.documents.mapNotNull { document ->

                    document.toObject(CloudRental::class.java)
                        ?.copy(id = document.id)
                }

                trySend(
                    CloudRentalSnapshot(
                        listings = rentalList,
                        isFromCache = snapshot.metadata.isFromCache,
                        hasPendingWrites = snapshot.metadata.hasPendingWrites()
                    )
                )

            } catch (e: Exception) {
                close(e)
            }
        }

        awaitClose {
            listener.remove()
        }
    }

    // Retrieve a specific rental listing.
    fun getRental(rentalId: String): Task<DocumentSnapshot> {
        return rentals.document(rentalId).get()
    }

    // Update an existing rental listing.
    fun updateRental(
        rentalId: String,
        updates: Map<String, Any>
    ): Task<Void> {
        return rentals.document(rentalId).update(updates)
    }

    // Delete a rental listing.
    fun deleteRental(rentalId: String): Task<Void> {
        return rentals.document(rentalId).delete()
    }

    // =====================================
// SAFE DELETE RENTAL LISTING
// =====================================

    fun deleteRental(
        rentalId: String,
        ownerUid: String
    ): Task<Boolean> {

        val firestore = FirebaseFirestore.getInstance()
        val auth = FirebaseAuth.getInstance()

        val rentalRef = firestore
            .collection("rentals")
            .document(rentalId)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == ownerUid) {
                "Unauthorized account."
            }

            val snapshot = transaction.get(rentalRef)

            check(snapshot.exists()) {
                "Rental listing no longer exists."
            }

            check(
                snapshot.getString("ownerUid") == ownerUid &&
                        snapshot.getBoolean("isDemo") == false
            ) {
                "You cannot delete this listing."
            }

            val rooms = snapshot.get("rooms") as? List<*>
                ?: error("Invalid room data.")

            check(rooms.isNotEmpty()) {
                "Invalid room data."
            }

            val allRoomsEmpty = rooms.all { item ->

                val room = item as? Map<*, *>

                room != null &&
                        (room["occupiedCount"] as? Number)?.toInt() == 0 &&
                        (room["occupantUids"] as? List<*>)?.isEmpty() == true
            }

            check(allRoomsEmpty) {
                "Cannot delete a listing with active tenants."
            }

            transaction.delete(rentalRef)

            true
        }
    }
}