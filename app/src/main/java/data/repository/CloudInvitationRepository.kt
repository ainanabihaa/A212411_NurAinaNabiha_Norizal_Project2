package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudInvitation
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudTenancy
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine

class CloudInvitationRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val invitations = firestore.collection("invitations")
    private val conversations = firestore.collection("conversations")
    private val rentals = firestore.collection("rentals")
    private val tenancies = firestore.collection("tenancies")

    // =====================================
    // OBSERVE INVITATIONS
    // =====================================

    private fun observeByRole(
        uid: String,
        field: String
    ): Flow<List<CloudInvitation>> = callbackFlow {

        require(auth.currentUser?.uid == uid)

        val listener = invitations
            .whereEqualTo(field, uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                if (auth.currentUser?.uid != uid) {
                    close()
                    return@addSnapshotListener
                }

                try {

                    val result = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(
                                CloudInvitation::class.java
                            )?.copy(id = document.id)
                        }
                        .filter {
                            it.ownerUid == uid ||
                                    it.tenantUid == uid
                        }

                    trySend(result)

                } catch (e: Exception) {
                    close(e)
                }
            }

        awaitClose {
            listener.remove()
        }
    }

    fun observeInvitations(
        uid: String
    ): Flow<List<CloudInvitation>> {

        return combine(
            observeByRole(uid, "ownerUid"),
            observeByRole(uid, "tenantUid")
        ) { sent, received ->

            (sent + received)
                .distinctBy { it.id }
                .sortedByDescending {
                    it.createdAt?.seconds ?: 0L
                }
        }
    }

    // =====================================
    // OBSERVE ACTIVE TENANCY
    // =====================================

    fun observeMyTenancy(
        uid: String
    ): Flow<CloudTenancy?> = callbackFlow {

        require(auth.currentUser?.uid == uid)

        val listener = tenancies
            .document(uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (auth.currentUser?.uid != uid) {
                    close()
                    return@addSnapshotListener
                }

                try {

                    val tenancy = snapshot
                        ?.toObject(CloudTenancy::class.java)
                        ?.takeIf {
                            it.tenantUid == uid &&
                                    it.status == "ACTIVE"
                        }

                    trySend(tenancy)

                } catch (e: Exception) {
                    close(e)
                }
            }

        awaitClose {
            listener.remove()
        }
    }

    // =====================================
    // SEND INVITATION
    // =====================================

    fun sendInvitation(
        conversationId: String,
        roomId: Int
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        require(conversationId.isNotBlank())
        require(roomId > 0)

        val conversationRef =
            conversations.document(conversationId)

        val invitationRef =
            invitations.document(conversationId)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val conversation =
                transaction.get(conversationRef)

            check(conversation.exists()) {
                "Conversation not found."
            }

            check(conversation.getString("ownerUid") == uid) {
                "Only the rental owner can invite tenants."
            }

            val rentalId = requireNotNull(
                conversation.getString("rentalId")
            )

            val tenantUid = requireNotNull(
                conversation.getString("tenantUid")
            )

            check(tenantUid != uid)

            val rental = transaction.get(
                rentals.document(rentalId)
            )

            check(rental.exists()) {
                "Rental not found."
            }

            check(rental.getString("ownerUid") == uid)
            check(rental.getBoolean("isDemo") == false)

            val rooms = rental.get("rooms") as? List<*>
                ?: error("Room information unavailable.")

            val room = rooms
                .filterIsInstance<Map<*, *>>()
                .firstOrNull {
                    (it["id"] as? Number)?.toInt() == roomId
                }
                ?: error("Room not found.")

            val capacity =
                (room["capacity"] as Number).toInt()

            val occupiedCount =
                (room["occupiedCount"] as Number).toInt()

            check(occupiedCount < capacity) {
                "This room is full."
            }

            val existing =
                transaction.get(invitationRef)

            check(
                !existing.exists() ||
                        existing.getString("status") in
                        listOf("DECLINED", "CANCELLED", "ENDED")
            ) {
                "An invitation already exists."
            }

            val invitation = mapOf(
                "id" to invitationRef.id,
                "conversationId" to conversationId,
                "rentalId" to rentalId,
                "rentalName" to rental.getString("name"),
                "roomId" to roomId,
                "roomName" to room["name"],
                "ownerUid" to uid,
                "ownerName" to rental.getString("posterName"),
                "tenantUid" to tenantUid,
                "tenantName" to conversation.getString("tenantName"),
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "respondedAt" to null
            )

            transaction.set(
                invitationRef,
                invitation
            )

            invitationRef.id
        }
    }

    // =====================================
    // ACCEPT / DECLINE INVITATION
    // =====================================

    fun respondToInvitation(
        invitationId: String,
        accept: Boolean
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        require(invitationId.isNotBlank())

        val invitationRef =
            invitations.document(invitationId)

        val tenancyRef =
            tenancies.document(uid)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val invitation =
                transaction.get(invitationRef)

            check(invitation.exists()) {
                "Invitation not found."
            }

            check(invitation.getString("tenantUid") == uid) {
                "Only the invited tenant can respond."
            }

            check(invitation.getString("status") == "PENDING") {
                "This invitation is no longer pending."
            }

            // DECLINE INVITATION

            if (!accept) {

                transaction.update(
                    invitationRef,
                    mapOf(
                        "status" to "DECLINED",
                        "respondedAt" to FieldValue.serverTimestamp()
                    )
                )

                return@runTransaction "Invitation declined."
            }

            // CHECK EXISTING TENANCY

            val existingTenancy =
                transaction.get(tenancyRef)

            check(!existingTenancy.exists()) {
                "You already have a tenancy record."
            }

            val rentalId = requireNotNull(
                invitation.getString("rentalId")
            )

            val roomId = requireNotNull(
                invitation.getLong("roomId")
            ).toInt()

            val ownerUid = requireNotNull(
                invitation.getString("ownerUid")
            )

            val rentalRef =
                rentals.document(rentalId)

            val rental =
                transaction.get(rentalRef)

            check(rental.exists()) {
                "Rental no longer exists."
            }

            check(
                rental.getString("ownerUid") == ownerUid &&
                        rental.getBoolean("isDemo") == false
            )

            // VALIDATE TENANT PREFERENCE

            val profile = transaction.get(
                firestore.collection("users").document(uid)
            )

            check(profile.exists())

            val preference =
                rental.getString("tenantPreference")

            check(
                preference == "Not Specified" ||
                        preference == profile.getString(
                    "tenantPreference"
                )
            ) {
                "Your account does not match the tenant preference."
            }

            // VALIDATE ROOM

            val rawRooms = rental.get("rooms") as? List<*>
                ?: error("Room information unavailable.")

            check(rawRooms.size in 1..10)

            val rooms = rawRooms.map { item ->

                val roomMap = item as? Map<*, *>
                    ?: error("Invalid room information.")

                roomMap.entries.associate { entry ->

                    val key = entry.key as? String
                        ?: error("Invalid room field.")

                    key to entry.value
                }
            }.toMutableList()

            val roomIndex = rooms.indexOfFirst {
                (it["id"] as? Number)?.toInt() == roomId
            }

            check(roomIndex >= 0) {
                "Room not found."
            }

            val room = rooms[roomIndex]

            val capacity =
                (room["capacity"] as Number).toInt()

            val occupiedCount =
                (room["occupiedCount"] as Number).toInt()

            val occupantUids =
                (room["occupantUids"] as? List<*>)
                    ?.map {
                        it as? String
                            ?: error("Invalid occupant information.")
                    }
                    ?: error("Occupant information unavailable.")

            check(occupiedCount == occupantUids.size) {
                "Room occupancy information is inconsistent."
            }

            check(uid !in occupantUids) {
                "You are already assigned to this room."
            }

            check(occupiedCount < capacity) {
                "This room is full."
            }

            // PREPARE UPDATED ROOM

            val updatedRoom = room.toMutableMap()

            updatedRoom["occupantUids"] =
                occupantUids + uid

            updatedRoom["occupiedCount"] =
                occupiedCount + 1

            rooms[roomIndex] = updatedRoom

            // PREPARE ACTIVE TENANCY

            val tenancy = mapOf(
                "tenantUid" to uid,
                "ownerUid" to ownerUid,
                "rentalId" to rentalId,
                "roomId" to roomId,
                "roomIndex" to roomIndex,
                "invitationId" to invitationId,
                "status" to "ACTIVE",
                "joinedAt" to FieldValue.serverTimestamp()
            )

            // ATOMIC TRANSACTION
            // All three operations must succeed.

            transaction.set(
                tenancyRef,
                tenancy
            )

            transaction.update(
                invitationRef,
                mapOf(
                    "status" to "ACCEPTED",
                    "respondedAt" to FieldValue.serverTimestamp()
                )
            )

            transaction.update(
                rentalRef,
                "rooms",
                rooms
            )

            "Invitation accepted."
        }
    }

    // =====================================
    // CANCEL INVITATION
    // =====================================

    fun cancelInvitation(
        invitationId: String
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        require(invitationId.isNotBlank())

        val invitationRef =
            invitations.document(invitationId)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val invitation =
                transaction.get(invitationRef)

            check(invitation.exists()) {
                "Invitation not found."
            }

            check(invitation.getString("ownerUid") == uid) {
                "Only the owner can cancel this invitation."
            }

            check(invitation.getString("status") == "PENDING") {
                "This invitation is no longer pending."
            }

            transaction.update(
                invitationRef,
                mapOf(
                    "status" to "CANCELLED",
                    "respondedAt" to FieldValue.serverTimestamp()
                )
            )

            "Invitation cancelled."
        }
    }
}