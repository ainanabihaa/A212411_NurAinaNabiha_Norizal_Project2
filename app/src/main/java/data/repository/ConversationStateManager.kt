package com.example.a212411_nurainanabiha_norizal_Project2.data.repository

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudConversation
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudConversationState
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions

class ConversationStateManager {

    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private var accountUid: String? = null

    private val stateListeners =
        mutableMapOf<String, ListenerRegistration>()

    private val messageListeners =
        mutableMapOf<String, ListenerRegistration>()

    private val pendingReads = mutableSetOf<String>()
    private val pendingUnarchives = mutableSetOf<String>()

    private var activeConversationId: String? = null

    var states by mutableStateOf<
            Map<String, CloudConversationState>
            >(emptyMap())
        private set

    var latestIncoming by mutableStateOf<
            Map<String, Timestamp>
            >(emptyMap())
        private set

    var error by mutableStateOf("")
        private set

    private fun validAccount(uid: String): Boolean {
        return accountUid == uid &&
                auth.currentUser?.uid == uid
    }

    private fun stateRef(
        conversationId: String,
        uid: String
    ) = firestore.collection("conversations")
        .document(conversationId)
        .collection("participantStates")
        .document(uid)

    fun observe(
        uid: String,
        conversations: List<CloudConversation>
    ) {
        if (auth.currentUser?.uid != uid) return

        if (accountUid != uid) {
            clear()
            accountUid = uid
        }

        val allowed = conversations.filter {
            uid in it.participantUids
        }

        val ids = allowed.map { it.id }.toSet()

        stateListeners.keys.toList()
            .filter { it !in ids }
            .forEach { id ->
                stateListeners.remove(id)?.remove()
                messageListeners.remove(id)?.remove()
                states = states - id
                latestIncoming = latestIncoming - id
            }

        allowed.forEach { conversation ->

            val id = conversation.id

            if (id !in stateListeners) {

                stateListeners[id] =
                    stateRef(id, uid)
                        .addSnapshotListener { snapshot, exception ->

                            if (!validAccount(uid)) {
                                return@addSnapshotListener
                            }

                            if (exception != null) {
                                error = "Unable to load conversation settings."
                                return@addSnapshotListener
                            }

                            if (snapshot == null) {
                                return@addSnapshotListener
                            }

                            val state = CloudConversationState(
                                isStarred =
                                    snapshot.getBoolean("isStarred") ?: false,

                                archivedAt =
                                    snapshot.getTimestamp("archivedAt"),

                                lastReadAt =
                                    snapshot.getTimestamp("lastReadAt")
                            )

                            states = states + (id to state)

                            reconcile(id)
                        }
            }

            if (id !in messageListeners) {

                val otherUid =
                    if (conversation.ownerUid == uid) {
                        conversation.tenantUid
                    } else {
                        conversation.ownerUid
                    }

                messageListeners[id] =
                    firestore.collection("conversations")
                        .document(id)
                        .collection("messages")
                        .whereEqualTo("senderUid", otherUid)
                        .orderBy(
                            "createdAt",
                            Query.Direction.DESCENDING
                        )
                        .limit(1)
                        .addSnapshotListener { snapshot, exception ->

                            if (!validAccount(uid)) {
                                return@addSnapshotListener
                            }

                            if (exception != null) {
                                error = "Unable to check unread messages."
                                return@addSnapshotListener
                            }

                            val timestamp = snapshot
                                ?.documents
                                ?.firstOrNull()
                                ?.getTimestamp("createdAt")

                            latestIncoming =
                                if (timestamp != null) {
                                    latestIncoming + (id to timestamp)
                                } else {
                                    latestIncoming - id
                                }

                            reconcile(id)
                        }
            }
        }
    }

    fun isStarred(id: String): Boolean {
        return states[id]?.isStarred == true
    }

    fun isUnread(id: String): Boolean {

        if (id == activeConversationId) return false

        val incoming = latestIncoming[id] ?: return false

        val readAt = states[id]?.lastReadAt

        return readAt == null || incoming > readAt
    }

    fun isArchived(id: String): Boolean {

        val archivedAt =
            states[id]?.archivedAt ?: return false

        val incoming = latestIncoming[id]

        return incoming == null || incoming <= archivedAt
    }

    fun isReady(id: String): Boolean {
        return id in states
    }

    fun toggleStar(id: String) {

        val uid = accountUid ?: return

        if (!validAccount(uid) || !isReady(id)) return

        updateState(
            id,
            mapOf("isStarred" to !isStarred(id))
        )
    }

    fun archive(id: String) {

        if (!isReady(id)) return

        updateState(
            id,
            mapOf(
                "archivedAt" to FieldValue.serverTimestamp()
            )
        )
    }

    fun unarchive(id: String) {

        if (!isReady(id)) return

        updateState(
            id,
            mapOf("archivedAt" to null)
        )
    }

    private fun updateState(
        id: String,
        values: Map<String, Any?>
    ) {

        val uid = accountUid ?: return

        if (!validAccount(uid)) return
        if (id !in stateListeners) return

        error = ""

        stateRef(id, uid)
            .set(values, SetOptions.merge())
            .addOnFailureListener {

                if (validAccount(uid)) {
                    error = "Unable to update conversation."
                }
            }
    }

    fun openConversation(id: String) {

        activeConversationId = id

        reconcile(id)
    }

    fun closeConversation() {
        activeConversationId = null
    }

    private fun reconcile(id: String) {

        val uid = accountUid ?: return

        if (!validAccount(uid)) return

        val state = states[id] ?: return

        val incoming = latestIncoming[id] ?: return

        val archivedAt = state.archivedAt

        // Automatically restore archived conversations
        // when a new incoming message arrives.

        if (
            archivedAt != null &&
            incoming > archivedAt &&
            pendingUnarchives.add(id)
        ) {

            val ref = stateRef(id, uid)

            firestore.runTransaction { transaction ->

                val snapshot = transaction.get(ref)

                val currentArchive =
                    snapshot.getTimestamp("archivedAt")

                if (
                    currentArchive != null &&
                    incoming > currentArchive
                ) {
                    transaction.update(
                        ref,
                        "archivedAt",
                        null
                    )
                }

                null

            }.addOnCompleteListener { task ->

                if (validAccount(uid)) {

                    pendingUnarchives.remove(id)

                    if (!task.isSuccessful) {
                        error = "Unable to restore archived conversation."
                    }
                }
            }
        }

        // Mark incoming messages as read while
        // the conversation is open.

        if (
            activeConversationId == id &&
            (
                    state.lastReadAt == null ||
                            incoming > state.lastReadAt
                    ) &&
            pendingReads.add(id)
        ) {

            val ref = stateRef(id, uid)

            firestore.runTransaction { transaction ->

                val snapshot = transaction.get(ref)

                val previousRead =
                    snapshot.getTimestamp("lastReadAt")

                if (
                    previousRead == null ||
                    incoming > previousRead
                ) {

                    transaction.set(
                        ref,
                        mapOf("lastReadAt" to incoming),
                        SetOptions.merge()
                    )
                }

                null

            }.addOnCompleteListener { task ->

                if (validAccount(uid)) {

                    pendingReads.remove(id)

                    if (task.isSuccessful) {
                        reconcile(id)
                    } else {
                        error = "Unable to update read status."
                    }
                }
            }
        }
    }

    fun clear() {

        stateListeners.values.forEach {
            it.remove()
        }

        messageListeners.values.forEach {
            it.remove()
        }

        stateListeners.clear()
        messageListeners.clear()

        pendingReads.clear()
        pendingUnarchives.clear()

        states = emptyMap()
        latestIncoming = emptyMap()

        activeConversationId = null
        accountUid = null
        error = ""
    }
}