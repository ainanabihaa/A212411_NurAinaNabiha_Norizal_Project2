package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudConversation
import com.example.a212411_nurainanabiha_norizal_Project2.data.CloudMessage
import com.example.a212411_nurainanabiha_norizal_Project2.data.MessageSender
import com.example.a212411_nurainanabiha_norizal_Project2.data.QuickQuestion
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import java.text.SimpleDateFormat
import java.util.Locale

// ============================================================
// MESSAGES SCREEN
// ============================================================

@Composable
fun MessagesScreen(
    viewModel: StayMateViewModel,
    onChatClick: (Int) -> Unit,
    onLoginClick: () -> Unit,
    onExploreClick: () -> Unit,
    onConversationClick: (String) -> Unit,
    onRentalClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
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
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // PAGE HEADER

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Messages",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface
            )

            Text(
                text = "Manage your rental conversations.",
                style = StayMateText15,
                color = colors.secondary
            )
        }

        // GUEST STATE

        if (uid == null) {
            MessageEmptyState(
                title = "Login to View Messages",
                description = "Log in to access your conversations.",
                buttonLabel = "Go to Login",
                onButtonClick = onLoginClick
            )

            return@Column
        }

        // LOADING STATE

        if (viewModel.isMessagingLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        // ERROR STATE

        if (viewModel.messagingError.isNotBlank()) {
            Text(
                text = viewModel.messagingError,
                style = StayMateText15,
                color = colors.error
            )

            OutlinedButton(
                onClick = {
                    viewModel.observeCloudConversations()
                }
            ) {
                Text("Retry")
            }
        }

        if (viewModel.conversationStateManager.error.isNotBlank()) {
            Text(
                text = viewModel.conversationStateManager.error,
                style = StayMateText13,
                color = colors.error
            )
        }

        // INBOX AND ARCHIVED TABS

        val unreadCount = viewModel.unreadConversationCount
        val archivedCount = viewModel.archivedConversations.size

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = colors.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                MessageTab(
                    title = if (unreadCount > 0) {
                        "Inbox ($unreadCount)"
                    } else {
                        "Inbox"
                    },
                    selected = !showArchived,
                    onClick = {
                        showArchived = false
                    },
                    modifier = Modifier.weight(1f)
                )

                MessageTab(
                    title = "Archived ($archivedCount)",
                    selected = showArchived,
                    onClick = {
                        showArchived = true
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ARCHIVED CONVERSATIONS

        if (showArchived) {

            MessageSectionHeading(
                title = "Archived Conversations"
            )

            Text(
                text = "Archived conversations return to your inbox when a new message arrives.",
                style = StayMateText15,
                color = colors.secondary
            )

            if (viewModel.archivedConversations.isEmpty()) {
                Text(
                    text = "No archived conversations.",
                    style = StayMateText15,
                    color = colors.secondary
                )
            } else {
                viewModel.archivedConversations.forEach { conversation ->
                    key(conversation.id) {
                        CloudConversationCard(
                            conversation = conversation,
                            currentUid = uid,
                            viewModel = viewModel,
                            onClick = {
                                onConversationClick(conversation.id)
                            },
                            onRentalClick = onRentalClick
                        )
                    }
                }
            }

            return@Column
        }

        // CONVERSATION GROUPS

        val conversations = viewModel.inboxConversations

        val starredConversations = conversations.filter {
            viewModel.isConversationStarred(it.id)
        }

        val myEnquiries = conversations.filter {
            it.tenantUid == uid &&
                    !viewModel.isConversationStarred(it.id)
        }

        val rentalEnquiries = conversations.filter {
            it.ownerUid == uid &&
                    !viewModel.isConversationStarred(it.id)
        }

        // STARRED CONVERSATIONS

        if (starredConversations.isNotEmpty()) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF4B400),
                    modifier = Modifier.size(20.dp)
                )

                MessageSectionHeading(
                    title = "Starred"
                )
            }

            starredConversations.forEach { conversation ->
                key(conversation.id) {
                    CloudConversationCard(
                        conversation = conversation,
                        currentUid = uid,
                        viewModel = viewModel,
                        onClick = {
                            onConversationClick(conversation.id)
                        },
                        onRentalClick = onRentalClick
                    )
                }
            }

            HorizontalDivider(
                color = colors.outlineVariant
            )
        }

        // MY ENQUIRIES

        MessageSectionHeading(
            title = "My Enquiries"
        )

        if (myEnquiries.isEmpty()) {

            if (starredConversations.none { it.tenantUid == uid }) {
                MessageEmptyState(
                    title = "No Conversations Yet",
                    description = "Explore rentals and contact a representative.",
                    buttonLabel = "Explore Rentals",
                    onButtonClick = onExploreClick
                )
            } else {
                Text(
                    text = "No other enquiries.",
                    style = StayMateText15,
                    color = colors.secondary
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
                            onConversationClick(conversation.id)
                        },
                        onRentalClick = onRentalClick
                    )
                }
            }
        }

        // RENTAL ENQUIRIES

        if (
            viewModel.managedRentals.isNotEmpty() ||
            rentalEnquiries.isNotEmpty() ||
            starredConversations.any { it.ownerUid == uid }
        ) {

            HorizontalDivider(
                color = colors.outlineVariant
            )

            MessageSectionHeading(
                title = "Rental Enquiries"
            )

            if (rentalEnquiries.isEmpty()) {
                Text(
                    text = "No other rental enquiries.",
                    style = StayMateText15,
                    color = colors.secondary
                )
            } else {
                rentalEnquiries.forEach { conversation ->
                    key(conversation.id) {
                        CloudConversationCard(
                            conversation = conversation,
                            currentUid = uid,
                            viewModel = viewModel,
                            onClick = {
                                onConversationClick(conversation.id)
                            },
                            onRentalClick = onRentalClick
                        )
                    }
                }
            }
        }

        // DEMO ENQUIRIES

        val demoRentalIds = viewModel.chatHistory.keys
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

            MessageSectionHeading(
                title = "Demo Enquiries"
            )

            demoRentalIds.forEach { rentalId ->

                val rental = viewModel.getRental(rentalId)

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
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Open Conversation")
                            }

                            OutlinedButton(
                                onClick = {
                                    onRentalClick(rentalId)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp)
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

// ============================================================
// MESSAGE TABS
// ============================================================

@Composable
private fun MessageTab(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(9.dp),
        color = if (selected) {
            colors.primary
        } else {
            Color.Transparent
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                style = StayMateSemiBold15,
                color = if (selected) {
                    colors.onPrimary
                } else {
                    colors.onSurfaceVariant
                },
                textAlign = TextAlign.Center
            )
        }
    }
}

// ============================================================
// SECTION HEADING
// ============================================================

@Composable
private fun MessageSectionHeading(
    title: String
) {
    Text(
        text = title,
        style = StayMateBold18,
        color = MaterialTheme.colorScheme.onSurface
    )
}

// ============================================================
// EMPTY STATE CARD
// ============================================================

@Composable
private fun MessageEmptyState(
    title: String,
    description: String,
    buttonLabel: String,
    onButtonClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surfaceContainerLowest
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer
            ) {
                Box(
                    modifier = Modifier.size(64.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Text(
                text = title,
                style = StayMateSemiBold18,
                color = colors.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                style = StayMateText15,
                color = colors.secondary,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = onButtonClick
            ) {
                Text(
                    text = buttonLabel,
                    style = StayMateSemiBold14
                )
            }
        }
    }
}

// ============================================================
// CLOUD CONVERSATION CARD
// DISPLAY EMAIL INSTEAD OF USERNAME
// ============================================================

@Composable
private fun CloudConversationCard(
    conversation: CloudConversation,
    currentUid: String,
    viewModel: StayMateViewModel,
    onClick: () -> Unit,
    onRentalClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val isOwner = conversation.ownerUid == currentUid

    // Get the other participant's email.

    val otherEmail = if (isOwner) {
        conversation.tenantEmail
    } else {
        conversation.ownerEmail
    }

    val displayEmail = otherEmail.ifBlank {
        "Email unavailable"
    }

    val avatarInitial = otherEmail
        .trim()
        .take(1)
        .uppercase()
        .ifBlank { "?" }

    val isStarred = viewModel.isConversationStarred(
        conversation.id
    )

    val isUnread = viewModel.isConversationUnread(
        conversation.id
    )

    val isArchived = viewModel.isConversationArchived(
        conversation.id
    )

    val rentalId = viewModel.getConversationRentalId(
        conversation
    )

    val settingsReady = viewModel.conversationStateManager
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
                colors.outlineVariant
            }
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isUnread) {
                colors.primaryContainer.copy(alpha = 0.20f)
            } else {
                colors.surface
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // PARTICIPANT INFORMATION

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                // EMAIL AVATAR

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = colors.primaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = avatarInitial,
                        style = StayMateBold17,
                        color = colors.onPrimaryContainer
                    )
                }

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        // DISPLAY PARTICIPANT EMAIL

                        Text(
                            text = displayEmail,
                            style = StayMateSemiBold15,
                            modifier = Modifier.weight(
                                weight = 1f,
                                fill = false
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isStarred) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = "Starred conversation",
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
                        color = colors.onSurfaceVariant
                    )
                }

                // CONVERSATION OPTIONS

                Box {
                    IconButton(
                        onClick = {
                            menuExpanded = true
                        },
                        enabled = settingsReady
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Conversation options"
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
                                    if (isStarred) "Unstar" else "Star"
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

            // RENTAL NAME

            Text(
                text = conversation.rentalName,
                style = StayMateSemiBold15,
                color = colors.primary
            )

            HorizontalDivider()

            // LAST MESSAGE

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

            // OPEN CONVERSATION

            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("Open Conversation")
            }

            // VIEW LISTING

            OutlinedButton(
                onClick = {
                    rentalId?.let {
                        onRentalClick(it)
                    }
                },
                enabled = rentalId != null,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp)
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

// ============================================================
// FIRST CHAT ENTRY
// ============================================================

@Composable
fun ChatConversationScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onConversationCreated: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val rental = viewModel.getRental(rentalId)
    val uid = viewModel.currentUserUid

    if (rental == null || uid == null) {
        ChatUnavailableState(
            message = "Rental or account unavailable.",
            onBackClick = onBackClick
        )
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
        ChatUnavailableState(
            message = "You cannot start a conversation with your own listing.",
            onBackClick = onBackClick
        )
        return
    }

    val existingConversation =
        viewModel.findCloudConversation(rental.cloudId)

    LaunchedEffect(existingConversation?.id) {
        if (existingConversation != null) {
            onConversationCreated(existingConversation.id)
        }
    }

    var messageText by rememberSaveable(
        uid,
        rental.cloudId
    ) {
        mutableStateOf("")
    }

    var showQuestions by rememberSaveable(
        uid,
        rental.cloudId
    ) {
        mutableStateOf(false)
    }

    val canSend =
        !viewModel.isSendingMessage &&
                viewModel.isRentalDataServerConfirmed &&
                existingConversation == null

    val representativeEmail =
        existingConversation?.ownerEmail.orEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {

        // FIRST CONVERSATION HEADER

        StayMateChatHeader(
            participantName = representativeEmail.ifBlank {
                "Rental Representative"
            },
            rentalName = rental.name,
            onBackClick = onBackClick,
            avatarSource = representativeEmail
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MessageEmptyStateContent(
                title = "Start a Conversation",
                description = "Send a message directly to the rental representative."
            )

            if (!viewModel.isRentalDataServerConfirmed) {
                Text(
                    text = "Waiting for rental information.",
                    style = StayMateText13,
                    color = colors.secondary
                )
            }
        }

        if (viewModel.chatError.isNotBlank()) {
            Text(
                text = viewModel.chatError,
                style = StayMateText13,
                color = colors.error,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 4.dp
                )
            )
        }

        HorizontalDivider(
            color = colors.outlineVariant
        )

        QuickQuestionsPanel(
            expanded = showQuestions,
            onToggle = {
                showQuestions = !showQuestions
            },
            enabled = canSend,
            onQuestionClick = { question ->

                viewModel.sendFirstCloudMessage(
                    rentalId = rentalId,
                    text = question.questionText,
                    onSuccess = onConversationCreated
                )
            }
        )

        ChatMessageComposer(
            messageText = messageText,
            onMessageChange = {
                messageText = it
            },
            inputEnabled = !viewModel.isSendingMessage,
            sendEnabled = canSend && messageText.isNotBlank(),
            isSending = viewModel.isSendingMessage,
            onSend = {
                viewModel.sendFirstCloudMessage(
                    rentalId = rentalId,
                    text = messageText,
                    onSuccess = onConversationCreated
                )
            }
        )
    }
}

// ============================================================
// REAL-TIME CLOUD CHAT
// HEADER = EMAIL
// RECEIVED MESSAGE BUBBLE = USERNAME
// ============================================================

@Composable
fun CloudChatScreen(
    conversationId: String,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onRentalClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val uid = viewModel.currentUserUid

    if (uid == null) {
        ChatUnavailableState(
            message = "Please log in to view messages.",
            onBackClick = onBackClick
        )
        return
    }

    DisposableEffect(conversationId, uid) {

        viewModel.observeCloudMessages(conversationId)

        onDispose {
            viewModel.stopObservingCloudMessages()
        }
    }

    val conversation = viewModel.myCloudConversations
        .firstOrNull {
            it.id == conversationId
        }

    val rentalId = conversation?.let {
        viewModel.getConversationRentalId(it)
    }

    // EMAIL FOR CHAT HEADER

    val otherEmail = conversation?.let {
        if (it.ownerUid == uid) {
            it.tenantEmail
        } else {
            it.ownerEmail
        }
    }.orEmpty()

    // USERNAME FOR CHAT BUBBLES

    val otherName = conversation?.let {
        if (it.ownerUid == uid) {
            it.tenantName
        } else {
            it.ownerName
        }
    }.orEmpty().ifBlank {
        "Participant"
    }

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

    val canSend =
        !viewModel.isSendingMessage &&
                !viewModel.isChatLoading &&
                conversation != null

    LaunchedEffect(
        conversationId,
        messages.lastOrNull()?.id
    ) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {

        // CHAT HEADER - DISPLAY EMAIL

        StayMateChatHeader(
            participantName = if (conversation != null) {
                otherEmail.ifBlank {
                    "Email unavailable"
                }
            } else {
                "Conversation"
            },
            rentalName = conversation?.rentalName ?: "",
            onBackClick = onBackClick,
            onRentalClick = if (rentalId != null) {
                { onRentalClick(rentalId) }
            } else {
                null
            },
            supportingText = if (
                conversation != null &&
                rentalId == null
            ) {
                "Listing unavailable"
            } else {
                null
            },
            avatarSource = otherEmail
        )

        // LOADING STATE

        if (viewModel.isChatLoading) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        // MESSAGE HISTORY

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.background)
        ) {

            if (
                messages.isEmpty() &&
                !viewModel.isChatLoading
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MessageEmptyStateContent(
                        title = "No Messages Yet",
                        description = "Send a message to start your conversation."
                    )
                }

            } else {

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    items(
                        items = messages,
                        key = { it.id }
                    ) { message ->

                        // Pass username, not email.

                        CloudChatBubble(
                            message = message,
                            currentUid = uid,
                            otherName = otherName
                        )
                    }
                }
            }
        }

        // ERROR MESSAGE

        if (viewModel.chatError.isNotBlank()) {
            Text(
                text = viewModel.chatError,
                style = StayMateText13,
                color = colors.error,
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 6.dp
                )
            )
        }

        HorizontalDivider(
            color = colors.outlineVariant
        )

        // QUICK QUESTIONS - TENANT ONLY

        if (conversation?.tenantUid == uid) {

            QuickQuestionsPanel(
                expanded = showQuestions,
                onToggle = {
                    showQuestions = !showQuestions
                },
                enabled = canSend,
                onQuestionClick = { question ->
                    viewModel.sendCloudMessage(
                        conversationId = conversationId,
                        text = question.questionText,
                        onSuccess = {
                            showQuestions = false
                        }
                    )
                }
            )
        }

        // MESSAGE COMPOSER

        ChatMessageComposer(
            messageText = messageText,
            onMessageChange = {
                messageText = it
            },
            inputEnabled =
                !viewModel.isSendingMessage &&
                        conversation != null,
            sendEnabled =
                canSend && messageText.isNotBlank(),
            isSending = viewModel.isSendingMessage,
            onSend = {
                viewModel.sendCloudMessage(
                    conversationId = conversationId,
                    text = messageText,
                    onSuccess = {
                        messageText = ""
                    }
                )
            }
        )
    }
}

// ============================================================
// SHARED CHAT HEADER
// ============================================================

@Composable
private fun StayMateChatHeader(
    participantName: String,
    rentalName: String,
    onBackClick: () -> Unit,
    onRentalClick: (() -> Unit)? = null,
    supportingText: String? = null,
    avatarSource: String = participantName
) {
    val colors = MaterialTheme.colorScheme

    val avatarInitial = avatarSource
        .trim()
        .take(1)
        .uppercase()
        .ifBlank { "?" }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 4.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // BACK ARROW

            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onSurface,
                    modifier = Modifier.size(24.dp)
                )
            }

            // PROFILE AVATAR

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = colors.primary,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = avatarInitial,
                    style = StayMateBold20,
                    color = colors.onPrimary
                )
            }

            // PARTICIPANT EMAIL AND RENTAL NAME

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = participantName,
                    style = StayMateBold17,
                    color = colors.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (rentalName.isNotBlank()) {
                    Row(
                        modifier = if (onRentalClick != null) {
                            Modifier.clickable {
                                onRentalClick()
                            }
                        } else {
                            Modifier
                        },
                        verticalAlignment =
                            Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = rentalName,
                            style = StayMateSemiBold14,
                            color = colors.primary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(
                                weight = 1f,
                                fill = false
                            )
                        )

                        if (onRentalClick != null) {
                            Icon(
                                imageVector =
                                    Icons.Default.KeyboardArrowRight,
                                contentDescription = "View rental listing",
                                tint = colors.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (!supportingText.isNullOrBlank()) {
                    Text(
                        text = supportingText,
                        style = StayMateText13,
                        color = colors.secondary
                    )
                }
            }
        }

        HorizontalDivider(
            color = colors.outlineVariant
        )
    }
}

// ============================================================
// CLOUD MESSAGE BUBBLE
// KEEP USERNAME
// ============================================================

@Composable
private fun CloudChatBubble(
    message: CloudMessage,
    currentUid: String,
    otherName: String
) {
    val isMine = message.senderUid == currentUid

    val formattedTime = remember(message.createdAt) {
        message.createdAt?.let { timestamp ->

            SimpleDateFormat(
                "dd MMM, h:mm a",
                Locale.getDefault()
            ).format(timestamp.toDate())

        } ?: "Pending..."
    }

    StayMateMessageBubble(
        senderName = if (isMine) {
            "You"
        } else {
            otherName
        },
        messageText = message.text,
        isMine = isMine,
        timestamp = formattedTime
    )
}

// ============================================================
// SHARED MESSAGE BUBBLE
// ============================================================

@Composable
private fun StayMateMessageBubble(
    senderName: String,
    messageText: String,
    isMine: Boolean,
    timestamp: String? = null
) {
    val colors = MaterialTheme.colorScheme

    val bubbleColor = if (isMine) {
        colors.primary
    } else {
        colors.surfaceContainerLowest
    }

    val textColor = if (isMine) {
        colors.onPrimary
    } else {
        colors.onSurface
    }

    val supportingColor = if (isMine) {
        colors.onPrimary.copy(alpha = 0.9f)
    } else {
        colors.onSurfaceVariant
    }

    val bubbleShape = if (isMine) {
        RoundedCornerShape(
            topStart = 14.dp,
            topEnd = 14.dp,
            bottomStart = 14.dp,
            bottomEnd = 4.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 14.dp,
            topEnd = 14.dp,
            bottomStart = 4.dp,
            bottomEnd = 14.dp
        )
    }

    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth()
    ) {
        val bubbleMaxWidth = maxWidth * 0.85f

        Surface(
            modifier = Modifier
                .align(
                    if (isMine) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    }
                )
                .widthIn(max = bubbleMaxWidth),
            shape = bubbleShape,
            color = bubbleColor,
            border = if (isMine) {
                null
            } else {
                BorderStroke(
                    1.dp,
                    colors.outlineVariant
                )
            }
        ) {
            Column(
                modifier = Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 9.dp
                ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = senderName,
                    style = StayMateSemiBold12,
                    color = supportingColor
                )

                Text(
                    text = messageText,
                    style = StayMateText15,
                    color = textColor
                )

                if (timestamp != null) {
                    Text(
                        text = timestamp,
                        style = StayMateText12,
                        color = supportingColor,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}

// ============================================================
// QUICK QUESTIONS PANEL
// ============================================================

@Composable
private fun QuickQuestionsPanel(
    expanded: Boolean,
    onToggle: () -> Unit,
    enabled: Boolean,
    onQuestionClick: (QuickQuestion) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surfaceContainerLowest)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggle)
                .padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Questions",
                style = StayMateSemiBold15,
                color = colors.primary,
                modifier = Modifier.weight(1f)
            )

            Icon(
                imageVector = if (expanded) {
                    Icons.Default.KeyboardArrowUp
                } else {
                    Icons.Default.KeyboardArrowDown
                },
                contentDescription = if (expanded) {
                    "Hide quick questions"
                } else {
                    "Show quick questions"
                },
                tint = colors.primary
            )
        }

        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(
                        start = 12.dp,
                        end = 12.dp,
                        bottom = 8.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                QuickQuestion.entries.forEach { question ->

                    OutlinedButton(
                        onClick = {
                            onQuestionClick(question)
                        },
                        enabled = enabled,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            colors.outline
                        ),
                        contentPadding = PaddingValues(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                    ) {
                        Text(
                            text = question.questionText,
                            style = StayMateMedium14,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// MESSAGE INPUT AND SEND BUTTON
// ============================================================

@Composable
private fun ChatMessageComposer(
    messageText: String,
    onMessageChange: (String) -> Unit,
    inputEnabled: Boolean,
    sendEnabled: Boolean,
    isSending: Boolean,
    onSend: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = colors.surfaceContainerLowest
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = messageText,
                onValueChange = {
                    if (it.length <= 2000) {
                        onMessageChange(it)
                    }
                },
                placeholder = {
                    Text(
                        text = "Type a message...",
                        style = StayMateText15,
                        color = colors.onSurfaceVariant
                    )
                },
                textStyle = StayMateText15,
                enabled = inputEnabled,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                minLines = 1,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor =
                        colors.surfaceContainerLowest,
                    unfocusedContainerColor =
                        colors.surfaceContainerLowest,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline
                )
            )

            FilledIconButton(
                onClick = onSend,
                enabled = sendEnabled,
                modifier = Modifier.size(48.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor = colors.surfaceVariant,
                    disabledContentColor = colors.onSurfaceVariant
                )
            ) {
                if (isSending) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = colors.primary
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = "Send message",
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

// ============================================================
// DEMO CHAT CONVERSATION
// ============================================================

@Composable
private fun DemoChatConversationScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val rental = viewModel.getRental(rentalId)

    LaunchedEffect(rentalId, viewModel.userName) {
        if (
            rental != null &&
            viewModel.userName != "Guest"
        ) {
            viewModel.startConversation(rentalId)
        }
    }

    if (rental == null) {
        ChatUnavailableState(
            message = "Rental not found.",
            onBackClick = onBackClick
        )
        return
    }

    if (viewModel.userName == "Guest") {
        ChatUnavailableState(
            message = "Please log in before sending rental enquiries.",
            onBackClick = onBackClick
        )
        return
    }

    val messages = viewModel.getMessages(rentalId)

    val listState = rememberLazyListState()

    var showQuestions by rememberSaveable(rentalId) {
        mutableStateOf(true)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        StayMateChatHeader(
            participantName = rental.posterName,
            rentalName = rental.name,
            onBackClick = onBackClick,
            supportingText = "Automated Enquiry"
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .background(colors.background)
        ) {
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    MessageEmptyStateContent(
                        title = "Start an Enquiry",
                        description = "Select a Quick Question to learn more about this rental."
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        horizontal = 12.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    items(messages) { message ->

                        val isMine =
                            message.sender == MessageSender.STUDENT

                        StayMateMessageBubble(
                            senderName = if (isMine) {
                                "You"
                            } else {
                                "Automated Reply"
                            },
                            messageText = message.text,
                            isMine = isMine
                        )
                    }
                }
            }
        }

        HorizontalDivider(
            color = colors.outlineVariant
        )

        QuickQuestionsPanel(
            expanded = showQuestions,
            onToggle = {
                showQuestions = !showQuestions
            },
            enabled = true,
            onQuestionClick = { question ->
                viewModel.sendQuickQuestion(
                    rentalId = rentalId,
                    question = question
                )
            }
        )

        Text(
            text = "This is an automated enquiry. The representative cannot reply directly.",
            style = StayMateText13,
            color = colors.secondary,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 10.dp
                )
        )
    }
}

// ============================================================
// CHAT EMPTY CONTENT
// ============================================================

@Composable
private fun MessageEmptyStateContent(
    title: String,
    description: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = CircleShape,
            color = colors.primaryContainer
        ) {
            Box(
                modifier = Modifier.size(68.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Text(
            text = title,
            style = StayMateBold18,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = StayMateText15,
            color = colors.secondary,
            textAlign = TextAlign.Center
        )
    }
}

// ============================================================
// UNAVAILABLE CHAT STATE
// ============================================================

@Composable
private fun ChatUnavailableState(
    message: String,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        StayMateChatHeader(
            participantName = "Conversation",
            rentalName = "",
            onBackClick = onBackClick
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            MessageEmptyStateContent(
                title = "Conversation Unavailable",
                description = message
            )
        }
    }
}