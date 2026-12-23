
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
    onConversationClick: (String) -> Unit
) {

    val uid = viewModel.currentUserUid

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

            CircularProgressIndicator(
                modifier = Modifier.align(
                    Alignment.CenterHorizontally
                )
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

        val conversations =
            viewModel.myCloudConversations

        val myEnquiries = conversations.filter {
            it.tenantUid == uid
        }

        val rentalEnquiries = conversations.filter {
            it.ownerUid == uid
        }

        // =====================================
        // MY ENQUIRIES
        // =====================================

        Text(
            text = "My Enquiries",
            style = StayMateSemiBold18
        )

        if (myEnquiries.isEmpty()) {

            MessageEmptyState(
                title = "No Conversations Yet",
                description =
                    "Explore rentals and contact a representative.",
                buttonLabel = "Explore Rentals",
                onButtonClick = onExploreClick
            )

        } else {

            myEnquiries.forEach { conversation ->

                key(conversation.id) {

                    CloudConversationCard(
                        conversation = conversation,
                        currentUid = uid,
                        onClick = {
                            onConversationClick(
                                conversation.id
                            )
                        }
                    )
                }
            }
        }

        // =====================================
        // OWNER ENQUIRIES
        // =====================================

        if (
            viewModel.managedRentals.isNotEmpty() ||
            rentalEnquiries.isNotEmpty()
        ) {

            HorizontalDivider()

            Text(
                text = "Rental Enquiries",
                style = StayMateSemiBold18
            )

            if (rentalEnquiries.isEmpty()) {

                Text(
                    text = "No rental enquiries yet.",
                    style = StayMateText13
                )

            } else {

                rentalEnquiries.forEach { conversation ->

                    key(conversation.id) {

                        CloudConversationCard(
                            conversation = conversation,
                            currentUid = uid,
                            onClick = {
                                onConversationClick(
                                    conversation.id
                                )
                            }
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
    onClick: () -> Unit
) {

    val isOwner =
        conversation.ownerUid == currentUid

    val otherName = if (isOwner) {

        conversation.tenantName

    } else {

        conversation.ownerName
    }

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp)
    ) {

        Column(
            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            Text(
                text = otherName,
                style = StayMateBold17
            )

            Text(
                text = conversation.rentalName,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider()

            Text(
                text = conversation.lastMessage,
                style = StayMateText13,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Conversation")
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
    onBackClick: () -> Unit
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

    val messages = viewModel.cloudMessages

    val listState = rememberLazyListState()

    var messageText by rememberSaveable(
        conversationId,
        uid
    ) {
        mutableStateOf("")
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

            val otherName =
                if (conversation.ownerUid == uid) {

                    conversation.tenantName

                } else {

                    conversation.ownerName
                }

            Text(
                text = otherName,
                style = StayMateBold20
            )

            Text(
                text = conversation.rentalName,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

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
                    currentUid = uid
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

        // Quick Questions are available to the
        // prospective tenant, not the owner.

        if (conversation?.tenantUid == uid) {

            var showQuestions by rememberSaveable {
                mutableStateOf(false)
            }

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

            verticalAlignment = Alignment.CenterVertically,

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

                enabled = !viewModel.isSendingMessage,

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
    currentUid: String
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
                        "Received"
                    },

                    style = StayMateSemiBold11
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
                }
            }
        }
    }
}
