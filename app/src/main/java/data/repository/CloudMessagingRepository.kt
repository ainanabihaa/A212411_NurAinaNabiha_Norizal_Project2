package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudConversation
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudMessage
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.security.MessageDigest

class CloudMessagingRepository {

    private val firestore = FirebaseFirestore.getInstance()

    private val auth = FirebaseAuth.getInstance()

    private val conversations =
        firestore.collection("conversations")

    private val rentals =
        firestore.collection("rentals")

    private val users =
        firestore.collection("users")

    // =====================================
    // GENERATE CONVERSATION ID
    // =====================================

    // =====================================
// SYNCHRONIZE PARTICIPANT EMAIL
// =====================================

    fun synchronizeParticipantEmail(
        conversation: CloudConversation,
        uid: String,
        email: String
    ): Task<Void> {

        require(auth.currentUser?.uid == uid)

        require(conversation.id.isNotBlank())

        require(email.isNotBlank())

        val field = when (uid) {

            conversation.ownerUid -> "ownerEmail"

            conversation.tenantUid -> "tenantEmail"

            else -> throw IllegalArgumentException(
                "User is not a conversation participant."
            )
        }

        return conversations
            .document(conversation.id)
            .update(field, email)
    }

    fun generateConversationId(
        rentalId: String,
        tenantUid: String
    ): String {

        val key = "$rentalId:$tenantUid"

        return MessageDigest
            .getInstance("SHA-256")
            .digest(key.toByteArray(Charsets.UTF_8))
            .joinToString("") {
                "%02x".format(it.toInt() and 0xff)
            }
    }

    // =====================================
    // OBSERVE USER CONVERSATIONS
    // =====================================

    fun observeConversations(
        uid: String
    ): Flow<List<CloudConversation>> = callbackFlow {

        require(auth.currentUser?.uid == uid)

        val listener = conversations
            .whereArrayContains("participantUids", uid)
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
                                CloudConversation::class.java
                            )?.copy(id = document.id)
                        }
                        .filter {
                            uid in it.participantUids
                        }
                        .sortedByDescending {
                            it.updatedAt?.seconds ?: 0L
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

    // =====================================
    // OBSERVE CONVERSATION MESSAGES
    // =====================================

    fun observeMessages(
        conversationId: String,
        uid: String
    ): Flow<List<CloudMessage>> = callbackFlow {

        require(auth.currentUser?.uid == uid)

        val listener = conversations
            .document(conversationId)
            .collection("messages")
            .orderBy(
                "createdAt",
                Query.Direction.ASCENDING
            )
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
                                CloudMessage::class.java
                            )?.copy(id = document.id)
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

    // =====================================
    // START CONVERSATION AND SEND FIRST MESSAGE
    // =====================================

    fun sendFirstMessage(
        rentalId: String,
        text: String
    ): Task<String> {

        val uid = requireNotNull(
            auth.currentUser?.uid
        )

        val messageText = text.trim()

        require(rentalId.isNotBlank())

        require(messageText.length in 1..2000)

        val conversationId =
            generateConversationId(rentalId, uid)

        val conversationRef =
            conversations.document(conversationId)

        val messageRef = conversationRef
            .collection("messages")
            .document()

        return firestore.runTransaction { transaction ->

            check(auth.currentUser?.uid == uid)

            val rentalSnapshot = transaction.get(
                rentals.document(rentalId)
            )

            check(rentalSnapshot.exists()) {
                "Rental not found."
            }

            val ownerUid =
                rentalSnapshot.getString("ownerUid")
                    .orEmpty()

            check(
                rentalSnapshot.getBoolean("isDemo") == false &&
                        ownerUid.isNotBlank() &&
                        ownerUid != uid
            ) {
                "This rental does not support messaging."
            }

            val tenantSnapshot = transaction.get(
                users.document(uid)
            )

            check(tenantSnapshot.exists()) {
                "User profile not found."
            }

            val existingConversation =
                transaction.get(conversationRef)

            if (!existingConversation.exists()) {

                val conversation = mapOf(

                    "id" to conversationId,

                    "rentalId" to rentalId,

                    "rentalName" to
                            rentalSnapshot
                                .getString("name")
                                .orEmpty(),

                    "ownerUid" to ownerUid,

                    "ownerName" to
                            rentalSnapshot
                                .getString("posterName")
                                .orEmpty(),

                    "tenantUid" to uid,

                    "tenantName" to
                            tenantSnapshot
                                .getString("username")
                                .orEmpty(),

                    "participantUids" to
                            listOf(uid, ownerUid),

                    "lastMessage" to messageText,

                    "createdAt" to
                            FieldValue.serverTimestamp(),

                    "updatedAt" to
                            FieldValue.serverTimestamp()
                )

                transaction.set(
                    conversationRef,
                    conversation
                )

            } else {

                check(
                    existingConversation.getString("tenantUid") == uid &&
                            existingConversation.getString("ownerUid") == ownerUid &&
                            existingConversation.getString("rentalId") == rentalId
                ) {
                    "Invalid conversation."
                }

                transaction.update(
                    conversationRef,
                    mapOf(
                        "lastMessage" to messageText,
                        "updatedAt" to
                                FieldValue.serverTimestamp()
                    )
                )
            }

            val message = mapOf(

                "id" to messageRef.id,

                "senderUid" to uid,

                "text" to messageText,

                "createdAt" to
                        FieldValue.serverTimestamp()
            )

            transaction.set(
                messageRef,
                message
            )

            conversationId
        }
    }

    // =====================================
    // SEND MESSAGE TO EXISTING CONVERSATION
    // =====================================

    fun sendMessage(
        conversationId: String,
        text: String
    ): Task<Void> {

        val uid = requireNotNull(
            auth.currentUser?.uid
        )

        val messageText = text.trim()

        require(conversationId.isNotBlank())
        require(messageText.length in 1..2000)

        val conversationRef =
            conversations.document(conversationId)

        val messageRef = conversationRef
            .collection("messages")
            .document()

        return firestore.runTransaction<Void> { transaction ->

            check(auth.currentUser?.uid == uid)

            val snapshot =
                transaction.get(conversationRef)

            check(snapshot.exists())

            val participants =
                snapshot.get("participantUids") as? List<*>

            check(participants?.contains(uid) == true)

            val message = mapOf(
                "id" to messageRef.id,
                "senderUid" to uid,
                "text" to messageText,
                "createdAt" to FieldValue.serverTimestamp()
            )

            transaction.set(
                messageRef,
                message
            )

            transaction.update(
                conversationRef,
                mapOf(
                    "lastMessage" to messageText,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            null
        }
    }
}