
package com.example.a212411_nurainanabiha_norizal_Project2.data

// Possible invitation statuses
enum class InvitationStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    CANCELLED
}

// Store a tenant invitation
data class TenantInvitation(
    val id: Int,
    val rentalId: Int,
    val roomId: Int,
    val senderUsername: String,
    val recipientUsername: String,
    val status: InvitationStatus = InvitationStatus.PENDING
)
