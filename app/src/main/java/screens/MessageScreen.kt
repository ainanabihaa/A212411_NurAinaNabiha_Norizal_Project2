
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.LocalTextStyle
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateSemiBold
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateMedium13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateMedium14
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold11
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold16
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold17
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold20
import com.example.a212411_nurainanabiha_norizal_Project2.data.ChatMessage
import com.example.a212411_nurainanabiha_norizal_Project2.data.MessageSender
import com.example.a212411_nurainanabiha_norizal_Project2.data.QuickQuestion
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudConversation
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudMessage
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight


// =====================================
// MESSAGES INBOX
// =====================================

@Composable
private fun LegacyMessagesScreen(
    viewModel: StayMateViewModel,
    onChatClick: (Int) -> Unit,
    onLoginClick: () -> Unit,
    onExploreClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // =====================================
        // PAGE HEADER
        // =====================================

        Text(
            text = "Messages",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Keep track of your rental " +
                    "conversations and enquiries.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        // =====================================
        // GUEST STATE
        // =====================================

        if (viewModel.userName == "Guest") {

            MessageEmptyState(
                title = "Login to View Messages",
                description = "Log in to view your rental " +
                        "conversations and enquiries.",
                buttonLabel = "Go to Login",
                onButtonClick = onLoginClick
            )

        } else {

            // =====================================
            // MY ENQUIRIES
            // =====================================

            Text(
                text = "My Enquiries",
                style = StayMateSemiBold18,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Your automated rental conversations.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            val myConversationRentalIds =
                viewModel.chatHistory.keys
                    .filter { key ->
                        key.first.equals(
                            viewModel.userName,
                            ignoreCase = true
                        )
                    }
                    .map { key -> key.second }
                    .distinct()

            if (myConversationRentalIds.isEmpty()) {

                // =====================================
                // EMPTY MY ENQUIRIES
                // =====================================

                MessageEmptyState(
                    title = "No Conversations Yet",
                    description = "Have questions about a rental? " +
                            "Explore listings and select a Quick " +
                            "Question to get started.",
                    buttonLabel = "Explore Rentals",
                    onButtonClick = onExploreClick
                )

            } else {

                myConversationRentalIds.forEach { rentalId ->

                    val rental = viewModel.getRental(rentalId)

                    if (rental != null) {

                        val messages =
                            viewModel.getMessages(rentalId)

                        val lastQuestion = messages.lastOrNull {
                            it.sender == MessageSender.STUDENT
                        }?.text

                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.outlinedCardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        ) {

                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(10.dp)
                            ) {

                                Text(
                                    text = rental.name,
                                    style = StayMateBold17,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Text(
                                    text = rental.locationRange,
                                    style = StayMateText13,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                Text(
                                    text = "Representative: " +
                                            rental.posterName,
                                    style = StayMateText13,
                                    color = MaterialTheme.colorScheme.secondary
                                )

                                HorizontalDivider()

                                Text(
                                    text = lastQuestion
                                        ?: "No questions asked yet.",
                                    style = StayMateText13,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Button(
                                    onClick = {
                                        onChatClick(rentalId)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    Text(
                                        text = "Open Conversation",
                                        style = LocalTextStyle.current.stayMateSemiBold()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // =====================================
            // OWNER RENTAL ENQUIRIES
            // =====================================

            val managedRentals = viewModel.managedRentals

            if (managedRentals.isNotEmpty()) {

                HorizontalDivider()

                Text(
                    text = "Rental Enquiries",
                    style = StayMateSemiBold18,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Owner View — See which students " +
                            "have asked questions about your listings.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

                val ownerEnquiries =
                    viewModel.getOwnerEnquiries()

                if (ownerEnquiries.isEmpty()) {

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.outlinedCardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    ) {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally,
                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "No Rental Enquiries Yet",
                                style = StayMateSemiBold16,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = "Students who ask Quick Questions " +
                                        "about your listings will appear here.",
                                style = StayMateText13,
                                color = MaterialTheme.colorScheme.secondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                } else {

                    ownerEnquiries.forEach { enquiry ->

                        key(
                            enquiry.rentalId,
                            enquiry.studentUsername
                        ) {

                            OwnerEnquiryCard(
                                viewModel = viewModel,
                                rentalId = enquiry.rentalId,
                                studentUsername =
                                    enquiry.studentUsername
                            )
                        }
                    }
                }
            }
        }
    }
}


// =====================================
// REUSABLE EMPTY STATE
// =====================================

@Composable
private fun MessageEmptyState(
    title: String,
    description: String,
    buttonLabel: String,
    onButtonClick: () -> Unit
) {
    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 22.dp,
                    vertical = 28.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Icon(
                imageVector = Icons.Default.Email,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f),
                modifier = Modifier.size(56.dp)
            )

            Text(
                text = title,
                style = StayMateSemiBold18,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                style = StayMateText15,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onButtonClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = buttonLabel,
                    style = LocalTextStyle.current.stayMateSemiBold()
                )
            }
        }
    }
}


// =====================================
// OWNER ENQUIRY CARD
// READ-ONLY
// =====================================

@Composable
private fun OwnerEnquiryCard(
    viewModel: StayMateViewModel,
    rentalId: Int,
    studentUsername: String
) {
    val rental = viewModel.getRental(rentalId)
        ?: return

    var expanded by rememberSaveable(
        rentalId,
        studentUsername
    ) {
        mutableStateOf(false)
    }

    val messages =
        viewModel.getOwnerEnquiryMessages(
            rentalId = rentalId,
            studentUsername = studentUsername
        )

    val questionCount = messages.count {
        it.sender == MessageSender.STUDENT
    }

    val latestQuestion = messages.lastOrNull {
        it.sender == MessageSender.STUDENT
    }?.text

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.outlinedCardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // =====================================
            // STUDENT NAME + QUESTION COUNT
            // =====================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = studentUsername,
                    style = StayMateBold17,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp)
                ) {

                    Text(
                        text = "$questionCount " +
                                if (questionCount == 1) {
                                    "Question"
                                } else {
                                    "Questions"
                                },
                        style = StayMateSemiBold12,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(
                            horizontal = 9.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Text(
                text = "Interested in: ${rental.name}",
                style = StayMateMedium14,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = rental.locationRange,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            if (latestQuestion != null) {

                Text(
                    text = "Latest question",
                    style = StayMateSemiBold12,
                    color = MaterialTheme.colorScheme.secondary
                )

                Text(
                    text = latestQuestion,
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            OutlinedButton(
                onClick = {
                    expanded = !expanded
                },
                modifier = Modifier.fillMaxWidth(),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.primary
                )
            ) {

                Text(
                    text = if (expanded) {
                        "Hide Enquiry"
                    } else {
                        "View Enquiry"
                    },
                    color = MaterialTheme.colorScheme.primary,
                    style = LocalTextStyle.current.stayMateSemiBold()
                )
            }

            // =====================================
            // EXPANDED READ-ONLY HISTORY
            // =====================================

            if (expanded) {

                HorizontalDivider()

                Text(
                    text = "Conversation History",
                    style = StayMateSemiBold15,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Read-only conversation. " +
                            "Automated replies were sent to the student.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

                messages.forEachIndexed { index, message ->

                    key(index) {

                        RentalChatBubble(
                            message = message,
                            studentLabel = studentUsername
                        )
                    }
                }
            }
        }
    }
}


// =====================================
// STUDENT CHAT CONVERSATION
// =====================================

@Composable
private fun DemoChatConversationScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit
) {
    val rental = viewModel.getRental(rentalId)

    // Opening a chat does not notify the owner.
    // An owner enquiry is shown only after
    // a student sends a Quick Question.

    LaunchedEffect(
        rentalId,
        viewModel.userName
    ) {
        if (viewModel.userName != "Guest") {
            viewModel.startConversation(rentalId)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // =====================================
        // BACK BUTTON
        // =====================================

        TextButton(
            onClick = onBackClick,
            contentPadding = PaddingValues(
                horizontal = 0.dp,
                vertical = 6.dp
            )
        ) {

            Text(
                text = "← Back",
                style = StayMateText15,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // =====================================
        // INVALID RENTAL
        // =====================================

        if (rental == null) {

            Text(
                text = "Rental not found.",
                color = MaterialTheme.colorScheme.onSurface
            )

        } else if (viewModel.userName == "Guest") {

            // =====================================
            // GUEST RESTRICTION
            // =====================================

            MessageEmptyState(
                title = "Login to Ask About This Rental",
                description = "Please log in before sending " +
                        "rental enquiries.",
                buttonLabel = "Back",
                onButtonClick = onBackClick
            )

        } else {

            // =====================================
            // CHAT HEADER
            // =====================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(12.dp)
                            .size(26.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = rental.name,
                        style = StayMateBold20,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Representative: ${rental.posterName}",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {

                        Text(
                            text = "Automated Enquiry",
                            style = StayMateSemiBold11,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 5.dp
                            )
                        )
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = "Select a Quick Question to learn " +
                        "more about this rental.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            // =====================================
            // CHAT HISTORY
            // =====================================

            val messages = viewModel.getMessages(rentalId)

            if (messages.isEmpty()) {

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {

                    Text(
                        text = "No messages yet. Choose a question " +
                                "below to start your enquiry.",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    )
                }

            } else {

                messages.forEachIndexed { index, message ->

                    key(index) {

                        RentalChatBubble(
                            message = message,
                            studentLabel = "You"
                        )
                    }
                }
            }

            HorizontalDivider()

            // =====================================
            // QUICK QUESTIONS
            // =====================================

            Text(
                text = "Quick Questions",
                style = StayMateSemiBold16,
                color = MaterialTheme.colorScheme.onSurface
            )

            QuickQuestion.entries.forEach { question ->

                OutlinedButton(
                    onClick = {
                        viewModel.sendQuickQuestion(
                            rentalId = rentalId,
                            question = question
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 14.dp,
                        vertical = 12.dp
                    )
                ) {

                    Text(
                        text = question.questionText,
                        style = StayMateMedium13,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // =====================================
            // READ-ONLY NOTICE
            // =====================================

            Text(
                text = "This is an automated enquiry. " +
                        "The house representative can view your " +
                        "questions but cannot reply directly.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}


// =====================================
// REUSABLE CHAT BUBBLE
// =====================================

@Composable
private fun RentalChatBubble(
    message: ChatMessage,
    studentLabel: String
) {
    val isStudent =
        message.sender == MessageSender.STUDENT

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isStudent) {
            Arrangement.End
        } else {
            Arrangement.Start
        }
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(0.88f),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isStudent) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceDim
                }
            )
        ) {

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = if (isStudent) {
                        studentLabel
                    } else {
                        "Automated Reply"
                    },
                    style = StayMateSemiBold11,
                    color = if (isStudent) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSecondaryContainer
                    }
                )

                Text(
                    text = message.text,
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// =====================================
// REAL MESSAGING INBOX
// =====================================

@Composable
fun MessagesScreen(
    viewModel: StayMateViewModel,
    onChatClick: (Int) -> Unit,
    onLoginClick: () -> Unit,
    onExploreClick: () -> Unit,
    onConversationClick: (String) -> Unit,
    onRentalClick: (Int) -> Unit
) {

    val uid = viewModel.currentUserUid

    var showArchived by rememberSaveable(uid) {
        mutableStateOf(false)
    }

    LaunchedEffect(uid) {

        if (uid != null) {
            viewModel.observeCloudConversations()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "Messages",
            style = MaterialTheme.typography.displaySmall
        )

        Text(
            text = "Manage your rental conversations.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        if (uid == null) {

            MessageEmptyState(
                title = "Login to View Messages",
                description =
                    "Log in to access your conversations.",
                buttonLabel = "Go to Login",
                onButtonClick = onLoginClick
            )

            return@Column
        }

        if (viewModel.isMessagingLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (viewModel.messagingError.isNotBlank()) {

            Text(
                text = viewModel.messagingError,
                color = MaterialTheme.colorScheme.error
            )

            OutlinedButton(
                onClick = {
                    viewModel.observeCloudConversations()
                }
            ) {
                Text("Retry")
            }
        }

        if (
            viewModel.conversationStateManager
                .error.isNotBlank()
        ) {

            Text(
                text = viewModel.conversationStateManager.error,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.error
            )
        }

        val unreadCount =
            viewModel.unreadConversationCount

        val archivedCount =
            viewModel.archivedConversations.size

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = !showArchived,

                onClick = {
                    showArchived = false
                },

                label = {

                    Text(
                        if (unreadCount > 0) {
                            "Inbox ($unreadCount)"
                        } else {
                            "Inbox"
                        }
                    )
                }
            )

            FilterChip(
                selected = showArchived,

                onClick = {
                    showArchived = true
                },

                label = {
                    Text("Archived ($archivedCount)")
                }
            )
        }

        if (showArchived) {

            Text(
                text = "Archived Conversations",
                style = StayMateSemiBold18
            )

            Text(
                text = "Archived conversations return to your inbox when a new message arrives.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            if (
                viewModel.archivedConversations.isEmpty()
            ) {

                Text(
                    text = "No archived conversations.",
                    style = StayMateText15
                )

            } else {

                viewModel.archivedConversations
                    .forEach { conversation ->

                        key(conversation.id) {

                            CloudConversationCard(
                                conversation = conversation,
                                currentUid = uid,
                                viewModel = viewModel,

                                onClick = {
                                    onConversationClick(
                                        conversation.id
                                    )
                                },

                                onRentalClick = onRentalClick
                            )
                        }
                    }
            }

            return@Column
        }

        val conversations =
            viewModel.inboxConversations

        val starredConversations =
            conversations.filter {
                viewModel.isConversationStarred(it.id)
            }

        val myEnquiries =
            conversations.filter {

                it.tenantUid == uid &&
                        !viewModel.isConversationStarred(it.id)
            }

        val rentalEnquiries =
            conversations.filter {

                it.ownerUid == uid &&
                        !viewModel.isConversationStarred(it.id)
            }

        // =====================================
        // STARRED CONVERSATIONS
        // =====================================

        if (starredConversations.isNotEmpty()) {

            Row(
                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF4B400)
                )

                Text(
                    text = "Starred",
                    style = StayMateSemiBold18
                )
            }

            starredConversations.forEach { conversation ->

                key(conversation.id) {

                    CloudConversationCard(
                        conversation = conversation,
                        currentUid = uid,
                        viewModel = viewModel,

                        onClick = {
                            onConversationClick(
                                conversation.id
                            )
                        },

                        onRentalClick = onRentalClick
                    )
                }
            }

            HorizontalDivider()
        }

        // =====================================
        // MY ENQUIRIES
        // =====================================

        Text(
            text = "My Enquiries",
            style = StayMateSemiBold18
        )

        if (myEnquiries.isEmpty()) {

            if (
                starredConversations.none {
                    it.tenantUid == uid
                }
            ) {

                MessageEmptyState(
                    title = "No Conversations Yet",

                    description =
                        "Explore rentals and contact a representative.",

                    buttonLabel = "Explore Rentals",

                    onButtonClick = onExploreClick
                )
            } else {

                Text(
                    text = "No other enquiries.",
                    style = StayMateText13
                )
            }

        } else {

            myEnquiries.forEach { conversation ->

                key(conversation.id) {

                    CloudConversationCard(
                        conversation = conversation,
                        currentUid = uid,
                        viewModel = viewModel,

                        onClick = {
                            onConversationClick(
                                conversation.id
                            )
                        },

                        onRentalClick = onRentalClick
                    )
                }
            }
        }

        // =====================================
        // RENTAL ENQUIRIES
        // =====================================

        if (
            viewModel.managedRentals.isNotEmpty() ||
            rentalEnquiries.isNotEmpty() ||
            starredConversations.any {
                it.ownerUid == uid
            }
        ) {

            HorizontalDivider()

            Text(
                text = "Rental Enquiries",
                style = StayMateSemiBold18
            )

            if (rentalEnquiries.isEmpty()) {

                Text(
                    text = "No other rental enquiries.",
                    style = StayMateText13
                )

            } else {

                rentalEnquiries.forEach { conversation ->

                    key(conversation.id) {

                        CloudConversationCard(
                            conversation = conversation,
                            currentUid = uid,
                            viewModel = viewModel,

                            onClick = {
                                onConversationClick(
                                    conversation.id
                                )
                            },

                            onRentalClick = onRentalClick
                        )
                    }
                }
            }
        }

        // =====================================
        // DEMO ENQUIRIES
        // =====================================

        val demoRentalIds =
            viewModel.chatHistory.keys
                .filter {
                    it.first.equals(
                        viewModel.userName,
                        ignoreCase = true
                    )
                }
                .map { it.second }
                .distinct()
                .filter {
                    viewModel.getRental(it)?.isDemo == true
                }

        if (demoRentalIds.isNotEmpty()) {

            HorizontalDivider()

            Text(
                text = "Demo Enquiries",
                style = StayMateSemiBold18
            )

            demoRentalIds.forEach { rentalId ->

                val rental =
                    viewModel.getRental(rentalId)

                if (rental != null) {

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(14.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = rental.name,
                                style = StayMateBold17
                            )

                            Text(
                                text = "Automated demo conversation",
                                style = StayMateText13
                            )

                            Button(
                                onClick = {
                                    onChatClick(rentalId)
                                },

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {
                                Text("Open Conversation")
                            }

                            OutlinedButton(
                                onClick = {
                                    onRentalClick(rentalId)
                                },

                                modifier =
                                    Modifier.fillMaxWidth()
                            ) {
                                Text("View Listing")
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// CLOUD CONVERSATION CARD
// =====================================

@Composable
private fun CloudConversationCard(
    conversation: CloudConversation,
    currentUid: String,
    viewModel: StayMateViewModel,
    onClick: () -> Unit,
    onRentalClick: (Int) -> Unit
) {

    val isOwner =
        conversation.ownerUid == currentUid

    val otherName =
        if (isOwner) {
            conversation.tenantName
        } else {
            conversation.ownerName
        }

    val isStarred =
        viewModel.isConversationStarred(
            conversation.id
        )

    val isUnread =
        viewModel.isConversationUnread(
            conversation.id
        )

    val isArchived =
        viewModel.isConversationArchived(
            conversation.id
        )

    val rentalId =
        viewModel.getConversationRentalId(
            conversation
        )

    val settingsReady =
        viewModel.conversationStateManager
            .isReady(conversation.id)

    var menuExpanded by remember {
        mutableStateOf(false)
    }

    val unreadColor = Color(0xFF2E9D65)

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(16.dp),

        border = BorderStroke(
            width = 1.dp,

            color = if (isUnread) {
                unreadColor
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),

        colors = CardDefaults.outlinedCardColors(

            containerColor = if (isUnread) {

                MaterialTheme.colorScheme
                    .primaryContainer.copy(alpha = 0.20f)

            } else {

                MaterialTheme.colorScheme.surface
            }
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = MaterialTheme.colorScheme
                                .primaryContainer,
                            shape = CircleShape
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = otherName
                            .take(1)
                            .uppercase(),

                        style = StayMateBold17,

                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Text(
                            text = otherName,

                            style = StayMateBold17,

                            modifier = Modifier.weight(
                                weight = 1f,
                                fill = false
                            ),

                            maxLines = 1,

                            overflow = TextOverflow.Ellipsis
                        )

                        if (isStarred) {

                            Icon(
                                imageVector = Icons.Default.Star,

                                contentDescription =
                                    "Starred conversation",

                                tint = Color(0xFFF4B400),

                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (isUnread) {

                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .background(
                                        unreadColor,
                                        CircleShape
                                    )
                            )
                        }
                    }

                    Text(
                        text = if (isOwner) {
                            "Prospective Tenant"
                        } else {
                            "Rental Representative"
                        },

                        style = StayMateText12,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant
                    )
                }

                Box {

                    IconButton(
                        onClick = {
                            menuExpanded = true
                        },

                        enabled = settingsReady
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.MoreVert,

                            contentDescription =
                                "Conversation options"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,

                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {

                                Text(
                                    if (isStarred) {
                                        "Unstar"
                                    } else {
                                        "Star"
                                    }
                                )
                            },

                            onClick = {

                                menuExpanded = false

                                viewModel.toggleConversationStar(
                                    conversation.id
                                )
                            }
                        )

                        DropdownMenuItem(
                            text = {

                                Text(
                                    if (isArchived) {
                                        "Unarchive"
                                    } else {
                                        "Archive"
                                    }
                                )
                            },

                            onClick = {

                                menuExpanded = false

                                if (isArchived) {

                                    viewModel.unarchiveConversation(
                                        conversation.id
                                    )

                                } else {

                                    viewModel.archiveConversation(
                                        conversation.id
                                    )
                                }
                            }
                        )
                    }
                }
            }

            Text(
                text = conversation.rentalName,

                style = StayMateSemiBold15,

                color = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider()

            Text(
                text = conversation.lastMessage,

                style = StayMateText13.copy(

                    fontWeight = if (isUnread) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Normal
                    }
                ),

                maxLines = 2,

                overflow = TextOverflow.Ellipsis
            )

            if (isUnread) {

                Text(
                    text = "New message",
                    style = StayMateSemiBold12,
                    color = unreadColor
                )
            }

            Button(
                onClick = onClick,

                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Conversation")
            }

            OutlinedButton(
                onClick = {

                    rentalId?.let {
                        onRentalClick(it)
                    }
                },

                enabled = rentalId != null,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    if (rentalId != null) {
                        "View Listing"
                    } else {
                        "Listing Unavailable"
                    }
                )
            }
        }
    }
}

// =====================================
// RENTAL CHAT ENTRY
// =====================================

@Composable
fun ChatConversationScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onConversationCreated: (String) -> Unit
) {

    val rental = viewModel.getRental(rentalId)

    val uid = viewModel.currentUserUid

    if (rental == null || uid == null) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            TextButton(onClick = onBackClick) {
                Text("Back")
            }

            Text("Rental or account unavailable.")
        }

        return
    }

    if (rental.isDemo) {

        DemoChatConversationScreen(
            rentalId = rentalId,
            viewModel = viewModel,
            onBackClick = onBackClick
        )

        return
    }

    if (
        rental.ownerUid == uid ||
        rental.ownerUid.isBlank()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            TextButton(onClick = onBackClick) {
                Text("Back")
            }

            Text(
                "You cannot start a conversation " +
                        "with your own listing."
            )
        }

        return
    }

    val existingConversation =
        viewModel.findCloudConversation(rental.cloudId)

    LaunchedEffect(existingConversation?.id) {

        if (existingConversation != null) {

            onConversationCreated(
                existingConversation.id
            )
        }
    }

    var messageText by rememberSaveable(
        uid,
        rental.cloudId
    ) {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("Back")
        }

        Text(
            text = rental.name,
            style = StayMateBold20
        )

        Text(
            text = "Representative: ${rental.posterName}",
            style = StayMateText13
        )

        HorizontalDivider()

        Text(
            text = "Start a Conversation",
            style = StayMateSemiBold18
        )

        Text(
            text = "Send a message directly to the " +
                    "house representative.",
            style = StayMateText13
        )

        Text(
            text = "Quick Questions",
            style = StayMateSemiBold16
        )

        QuickQuestion.entries.forEach { question ->

            OutlinedButton(
                onClick = {

                    viewModel.sendFirstCloudMessage(
                        rentalId = rentalId,
                        text = question.questionText,
                        onSuccess = onConversationCreated
                    )
                },

                enabled =
                    !viewModel.isSendingMessage &&
                            viewModel.isRentalDataServerConfirmed &&
                            existingConversation == null,

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(question.questionText)
            }
        }

        HorizontalDivider()

        OutlinedTextField(
            value = messageText,

            onValueChange = {

                if (it.length <= 2000) {
                    messageText = it
                }
            },

            label = {
                Text("Write a message")
            },

            enabled = !viewModel.isSendingMessage,

            modifier = Modifier.fillMaxWidth(),

            minLines = 2,

            maxLines = 5
        )

        Button(
            onClick = {

                viewModel.sendFirstCloudMessage(
                    rentalId = rentalId,
                    text = messageText,
                    onSuccess = onConversationCreated
                )
            },

            enabled =
                messageText.isNotBlank() &&
                        !viewModel.isSendingMessage &&
                        viewModel.isRentalDataServerConfirmed &&
                        existingConversation == null,

            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                if (viewModel.isSendingMessage) {
                    "Sending..."
                } else {
                    "Send Message"
                }
            )
        }

        if (viewModel.chatError.isNotBlank()) {

            Text(
                text = viewModel.chatError,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// =====================================
// REAL-TIME CHAT CONVERSATION
// =====================================

@Composable
fun CloudChatScreen(
    conversationId: String,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onRentalClick: (Int) -> Unit
) {

    val uid = viewModel.currentUserUid

    if (uid == null) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            TextButton(onClick = onBackClick) {
                Text("Back")
            }

            Text("Please log in to view messages.")
        }

        return
    }

    DisposableEffect(conversationId, uid) {

        viewModel.observeCloudMessages(
            conversationId
        )

        onDispose {

            viewModel.stopObservingCloudMessages()
        }
    }

    val conversation =
        viewModel.myCloudConversations.firstOrNull {
            it.id == conversationId
        }

    val rentalId = conversation?.let {
        viewModel.getConversationRentalId(it)
    }

    val otherName = conversation?.let {

        if (it.ownerUid == uid) {
            it.tenantName
        } else {
            it.ownerName
        }

    } ?: "Participant"

    val messages = viewModel.cloudMessages

    val listState = rememberLazyListState()

    var messageText by rememberSaveable(
        conversationId,
        uid
    ) {
        mutableStateOf("")
    }

    var showQuestions by rememberSaveable(
        conversationId,
        uid
    ) {
        mutableStateOf(false)
    }

    LaunchedEffect(messages.lastOrNull()?.id) {

        if (messages.isNotEmpty()) {

            listState.animateScrollToItem(
                messages.lastIndex
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        TextButton(onClick = onBackClick) {
            Text("Back")
        }

        if (conversation != null) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(
                            color = MaterialTheme.colorScheme
                                .primaryContainer,

                            shape = CircleShape
                        ),

                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = otherName
                            .take(1)
                            .uppercase(),

                        style = StayMateBold20,

                        color = MaterialTheme.colorScheme
                            .onPrimaryContainer
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = otherName,
                        style = StayMateBold20
                    )

                    TextButton(
                        onClick = {

                            rentalId?.let {
                                onRentalClick(it)
                            }
                        },

                        enabled = rentalId != null,

                        contentPadding = PaddingValues(0.dp)
                    ) {

                        Text(
                            text = conversation.rentalName,

                            style = StayMateSemiBold12,

                            maxLines = 2,

                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (rentalId == null) {

                        Text(
                            text = "Listing unavailable",

                            style = StayMateText12,

                            color = MaterialTheme.colorScheme
                                .onSurfaceVariant
                        )
                    }
                }
            }

        } else {

            Text(
                text = "Conversation",
                style = StayMateBold20
            )
        }

        HorizontalDivider()

        if (viewModel.isChatLoading) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        LazyColumn(
            state = listState,

            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            items(
                items = messages,
                key = { it.id }
            ) { message ->

                CloudChatBubble(
                    message = message,
                    currentUid = uid,
                    otherName = otherName
                )
            }
        }

        if (viewModel.chatError.isNotBlank()) {

            Text(
                text = viewModel.chatError,

                color = MaterialTheme.colorScheme.error
            )
        }

        HorizontalDivider()

        // =====================================
        // QUICK QUESTIONS
        // =====================================

        if (conversation?.tenantUid == uid) {

            TextButton(
                onClick = {

                    showQuestions = !showQuestions
                }
            ) {

                Text(
                    if (showQuestions) {
                        "Hide Quick Questions"
                    } else {
                        "Quick Questions"
                    }
                )
            }

            if (showQuestions) {

                QuickQuestion.entries.forEach { question ->

                    OutlinedButton(
                        onClick = {

                            viewModel.sendCloudMessage(

                                conversationId =
                                    conversationId,

                                text =
                                    question.questionText,

                                onSuccess = {
                                    showQuestions = false
                                }
                            )
                        },

                        enabled =
                            !viewModel.isSendingMessage &&
                                    !viewModel.isChatLoading,

                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text(question.questionText)
                    }
                }
            }
        }

        // =====================================
        // MESSAGE COMPOSER
        // =====================================

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            OutlinedTextField(
                value = messageText,

                onValueChange = {

                    if (it.length <= 2000) {

                        messageText = it
                    }
                },

                placeholder = {
                    Text("Type a message...")
                },

                modifier = Modifier.weight(1f),

                enabled =
                    !viewModel.isSendingMessage &&
                            conversation != null,

                maxLines = 4
            )

            Button(
                onClick = {

                    viewModel.sendCloudMessage(
                        conversationId = conversationId,

                        text = messageText,

                        onSuccess = {

                            messageText = ""
                        }
                    )
                },

                enabled =
                    messageText.isNotBlank() &&
                            !viewModel.isSendingMessage &&
                            !viewModel.isChatLoading &&
                            conversation != null
            ) {

                Text(
                    if (viewModel.isSendingMessage) {
                        "Sending"
                    } else {
                        "Send"
                    }
                )
            }
        }
    }
}

// =====================================
// REAL MESSAGE BUBBLE
// =====================================

@Composable
private fun CloudChatBubble(
    message: CloudMessage,
    currentUid: String,
    otherName: String
) {

    val isMine =
        message.senderUid == currentUid

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement = if (isMine) {

            Arrangement.End

        } else {

            Arrangement.Start
        }
    ) {

        Card(
            modifier = Modifier.fillMaxWidth(0.82f),

            shape = RoundedCornerShape(14.dp),

            colors = CardDefaults.cardColors(

                containerColor = if (isMine) {

                    MaterialTheme.colorScheme.primaryContainer

                } else {

                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {

            Column(
                modifier = Modifier.padding(12.dp),

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                Text(
                    text = if (isMine) {
                        "You"
                    } else {
                        otherName
                    },

                    style = StayMateSemiBold11,

                    color = MaterialTheme.colorScheme.primary
                )

                Text(
                    text = message.text,
                    style = StayMateText15
                )

                if (message.createdAt == null) {

                    Text(
                        text = "Pending...",
                        style = StayMateText12
                    )

                } else {

                    val formattedTime = remember(
                        message.createdAt
                    ) {

                        java.text.SimpleDateFormat(
                            "dd MMM, h:mm a",
                            java.util.Locale.getDefault()
                        ).format(
                            message.createdAt!!.toDate()
                        )
                    }

                    Text(
                        text = formattedTime,

                        style = StayMateText12,

                        color = MaterialTheme.colorScheme
                            .onSurfaceVariant,

                        modifier = Modifier.align(
                            Alignment.End
                        )
                    )
                }
            }
        }
    }
}
