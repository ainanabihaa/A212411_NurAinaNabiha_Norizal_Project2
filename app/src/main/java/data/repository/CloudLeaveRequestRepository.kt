package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudLeaveRequest
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine

class CloudLeaveRequestRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val leaveRequests = firestore.collection("leaveRequests")
    private val tenancies = firestore.collection("tenancies")
    private val rentals = firestore.collection("rentals")
    private val invitations = firestore.collection("invitations")
    private val users = firestore.collection("users")

    // =====================================
    // OBSERVE LEAVE REQUESTS
    // =====================================

    private fun observeByRole(
        uid: String,
        field: String
    ): Flow<List<CloudLeaveRequest>> = callbackFlow {

        require(auth.currentUser?.uid == uid)

        val listener = leaveRequests
            .whereEqualTo(field, uid)
            .addSnapshotListener { snapshot, error ->

                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (auth.currentUser?.uid != uid) {
                    close()
                    return@addSnapshotListener
                }

                if (snapshot == null) {
                    return@addSnapshotListener
                }

                try {

                    val requests = snapshot.documents
                        .mapNotNull { document ->
                            document.toObject(
                                CloudLeaveRequest::class.java
                            )?.copy(id = document.id)
                        }
                        .filter {
                            it.ownerUid == uid ||
                                    it.tenantUid == uid
                        }

                    trySend(requests)

                } catch (e: Exception) {
                    close(e)
                }
            }

        awaitClose {
            listener.remove()
        }
    }

    fun observeLeaveRequests(
        uid: String
    ): Flow<List<CloudLeaveRequest>> {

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
    // SEND LEAVE REQUEST
    // =====================================

    fun sendLeaveRequest(
        reason: String
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        val cleanReason = reason.trim()

        require(cleanReason.length in 1..500)

        val tenancyRef = tenancies.document(uid)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val tenancy = transaction.get(tenancyRef)

            check(tenancy.exists()) {
                "No active tenancy found."
            }

            check(tenancy.getString("status") == "ACTIVE")
            check(tenancy.getString("tenantUid") == uid)

            val rentalId = requireNotNull(
                tenancy.getString("rentalId")
            )

            val ownerUid = requireNotNull(
                tenancy.getString("ownerUid")
            )

            val invitationId = requireNotNull(
                tenancy.getString("invitationId")
            )

            val roomId = requireNotNull(
                tenancy.getLong("roomId")
            ).toInt()

            val rental = transaction.get(
                rentals.document(rentalId)
            )

            check(rental.exists())
            check(rental.getString("ownerUid") == ownerUid)
            check(rental.getBoolean("isDemo") == false)

            val profile = transaction.get(
                users.document(uid)
            )

            check(profile.exists())

            val invitation = transaction.get(
                invitations.document(invitationId)
            )

            check(invitation.exists())
            check(invitation.getString("status") == "ACCEPTED")
            check(invitation.getString("tenantUid") == uid)
            check(invitation.getString("rentalId") == rentalId)
            check(invitation.getString("ownerUid") == ownerUid)
            check(invitation.getLong("roomId")?.toInt() == roomId)

            val rooms = rental.get("rooms") as? List<*>
                ?: error("Room information unavailable.")

            val room = rooms
                .filterIsInstance<Map<*, *>>()
                .firstOrNull {
                    (it["id"] as? Number)?.toInt() == roomId
                }
                ?: error("Assigned room not found.")

            val requestRef = leaveRequests.document(uid)

            val existing = transaction.get(requestRef)

            check(
                !existing.exists() ||
                        existing.getString("status") in listOf(
                    "REJECTED",
                    "CANCELLED",
                    "APPROVED"
                )
            ) {
                "You already have a pending leave request."
            }

            val request = mapOf(
                "id" to requestRef.id,
                "tenancyId" to uid,
                "invitationId" to invitationId,
                "rentalId" to rentalId,
                "rentalName" to rental.getString("name"),
                "roomId" to roomId,
                "roomName" to room["name"],
                "ownerUid" to ownerUid,
                "tenantUid" to uid,
                "tenantName" to profile.getString("username"),
                "reason" to cleanReason,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "respondedAt" to null
            )

            transaction.set(requestRef, request)

            "Leave request sent."
        }
    }

    // =====================================
    // APPROVE / REJECT LEAVE REQUEST
    // =====================================

    fun respondToLeaveRequest(
        requestId: String,
        approve: Boolean
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        require(requestId.isNotBlank())

        val requestRef = leaveRequests.document(requestId)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val request = transaction.get(requestRef)

            check(request.exists()) {
                "Leave request not found."
            }

            check(request.getString("ownerUid") == uid)

            check(request.getString("status") == "PENDING") {
                "This request is no longer pending."
            }

            val tenantUid = requireNotNull(
                request.getString("tenantUid")
            )

            check(requestId == tenantUid)

            val tenancyRef = tenancies.document(tenantUid)

            val tenancy = transaction.get(tenancyRef)

            check(tenancy.exists())
            check(tenancy.getString("status") == "ACTIVE")
            check(tenancy.getString("ownerUid") == uid)
            check(tenancy.getString("tenantUid") == tenantUid)

            val rentalId = requireNotNull(
                request.getString("rentalId")
            )

            val invitationId = requireNotNull(
                request.getString("invitationId")
            )

            val roomId = requireNotNull(
                request.getLong("roomId")
            ).toInt()

            check(tenancy.getString("rentalId") == rentalId)
            check(tenancy.getString("invitationId") == invitationId)
            check(tenancy.getLong("roomId")?.toInt() == roomId)

            // REJECT REQUEST

            if (!approve) {

                transaction.update(
                    requestRef,
                    mapOf(
                        "status" to "REJECTED",
                        "respondedAt" to FieldValue.serverTimestamp()
                    )
                )

                return@runTransaction "Leave request rejected."
            }

            // VALIDATE RENTAL

            val rentalRef = rentals.document(rentalId)

            val rental = transaction.get(rentalRef)

            check(rental.exists())
            check(rental.getString("ownerUid") == uid)
            check(rental.getBoolean("isDemo") == false)

            // VALIDATE INVITATION

            val invitationRef =
                invitations.document(invitationId)

            val invitation =
                transaction.get(invitationRef)

            check(invitation.exists())
            check(invitation.getString("status") == "ACCEPTED")
            check(invitation.getString("tenantUid") == tenantUid)
            check(invitation.getString("ownerUid") == uid)
            check(invitation.getString("rentalId") == rentalId)
            check(invitation.getLong("roomId")?.toInt() == roomId)

            // VALIDATE ROOM

            val rawRooms = rental.get("rooms") as? List<*>
                ?: error("Room information unavailable.")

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

            check(roomIndex >= 0)

            val room = rooms[roomIndex]

            val occupantUids =
                (room["occupantUids"] as? List<*>)
                    ?.map {
                        it as? String
                            ?: error("Invalid occupant.")
                    }
                    ?: error("Occupants unavailable.")

            val occupiedCount =
                (room["occupiedCount"] as Number).toInt()

            check(occupiedCount == occupantUids.size)
            check(occupiedCount > 0)
            check(occupantUids.count { it == tenantUid } == 1)

            // PREPARE OCCUPANCY UPDATE

            val updatedRoom = room.toMutableMap()

            updatedRoom["occupantUids"] =
                occupantUids.filterNot { it == tenantUid }

            updatedRoom["occupiedCount"] =
                occupiedCount - 1

            rooms[roomIndex] = updatedRoom

            // ATOMIC LEAVE APPROVAL

            transaction.update(
                rentalRef,
                mapOf(
                    "rooms" to rooms,
                    "lastLeaveRequestId" to requestId
                )
            )

            transaction.update(
                invitationRef,
                mapOf(
                    "status" to "ENDED",
                    "respondedAt" to FieldValue.serverTimestamp()
                )
            )

            transaction.delete(tenancyRef)

            transaction.update(
                requestRef,
                mapOf(
                    "status" to "APPROVED",
                    "respondedAt" to FieldValue.serverTimestamp()
                )
            )

            "Leave request approved."
        }
    }

    // =====================================
    // CANCEL LEAVE REQUEST
    // =====================================

    fun cancelLeaveRequest(
        requestId: String
    ): Task<String> {

        val uid = requireNotNull(auth.currentUser?.uid)

        require(requestId == uid)

        val requestRef = leaveRequests.document(requestId)

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val request = transaction.get(requestRef)

            check(request.exists())
            check(request.getString("tenantUid") == uid)
            check(request.getString("status") == "PENDING")

            transaction.update(
                requestRef,
                mapOf(
                    "status" to "CANCELLED",
                    "respondedAt" to FieldValue.serverTimestamp()
                )
            )

            "Leave request cancelled."
        }
    }
}