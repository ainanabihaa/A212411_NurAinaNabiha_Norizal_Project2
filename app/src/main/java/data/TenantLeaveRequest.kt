
package com.example.a212411_nurainanabiha_norizal_Project2.data

// Possible status of a tenant's request to leave
enum class LeaveRequestStatus {
    PENDING,
    APPROVED,
    REJECTED,
    CANCELLED
}

// Represents a request submitted by a tenant
// to leave their current rental room
data class TenantLeaveRequest(
    val id: Int,
    val rentalId: Int,
    val roomId: Int,
    val tenantUsername: String,
    val representativeUsername: String,
    val status: LeaveRequestStatus = LeaveRequestStatus.PENDING
)


