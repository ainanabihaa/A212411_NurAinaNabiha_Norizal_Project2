
package com.example.a212411_nurainanabiha_norizal_Project2.data

// Three predefined questions for rental enquiries
enum class QuickQuestion(val questionText: String) {
    AVAILABILITY("Are there any available rooms?"),
    RENT_PRICE("How much is the monthly rent?"),
    FACILITIES("What facilities are provided?")
}

// Identify who sends each message
enum class MessageSender {
    STUDENT,
    AUTO_REPLY
}

// Store individual chat messages
data class ChatMessage(
    val rentalId: Int,
    val sender: MessageSender,
    val text: String
)
