package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.data.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.components.StayMateDialog
import com.example.a212411_nurainanabiha_norizal_Project2.ui.components.StayMateConfirmationDialog
import com.example.a212411_nurainanabiha_norizal_Project2.ui.components.StayMateDialogType
import androidx.compose.foundation.shape.CircleShape

// =====================================
// MY RENTAL MAIN SCREEN
// =====================================

@Composable
fun MyRentalScreen(
    viewModel: StayMateViewModel,
    onAddListingClick: () -> Unit,
    onEditListingClick: (Int) -> Unit,
    onLoginClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    var selectedTab by rememberSaveable {
        mutableIntStateOf(1)
    }

    var responseFeedback by remember(viewModel.userName) {
        mutableStateOf("")
    }

    var dismissedPopupIds by remember(viewModel.userName) {
        mutableStateOf(setOf<String>())
    }

    val isGuest = viewModel.userName == "Guest"
    val pending = viewModel.pendingCloudInvitations()

    val popupInvitation = pending.firstOrNull {
        it.id !in dismissedPopupIds
    }

    // =====================================
// INCOMING INVITATION POPUP
// =====================================

    var invitationAction by remember(popupInvitation?.id) {
        mutableStateOf("")
    }

    if (!isGuest && popupInvitation != null) {

        when (invitationAction) {

            "ACCEPT", "DECLINE" -> {

                val accepting = invitationAction == "ACCEPT"

                StayMateConfirmationDialog(
                    title = if (accepting) {
                        "Accept Invitation?"
                    } else {
                        "Decline Invitation?"
                    },
                    description = if (accepting) {
                        "You will become an active tenant in " +
                                "${popupInvitation.roomName} at " +
                                "${popupInvitation.rentalName}."
                    } else {
                        "Are you sure you want to decline the " +
                                "invitation to ${popupInvitation.rentalName}?"
                    },
                    confirmText = if (accepting) {
                        "Accept"
                    } else {
                        "Decline"
                    },
                    icon = if (accepting) {
                        Icons.Default.CheckCircle
                    } else {
                        Icons.Default.MailOutline
                    },
                    type = if (accepting) {
                        StayMateDialogType.SUCCESS
                    } else {
                        StayMateDialogType.DESTRUCTIVE
                    },
                    isBusy = viewModel.isInvitationBusy,
                    confirmEnabled = !accepting ||
                            viewModel.activeCloudTenancy == null,
                    onDismissRequest = {
                        invitationAction = ""
                    },
                    onConfirm = {
                        viewModel.respondToCloudInvitation(
                            popupInvitation.id,
                            accepting
                        ) { result ->

                            responseFeedback = result

                            if (
                                result == "Invitation accepted." ||
                                result == "Invitation declined."
                            ) {
                                dismissedPopupIds =
                                    dismissedPopupIds + popupInvitation.id

                                selectedTab = 0
                            }

                            invitationAction = ""
                        }
                    }
                )
            }

            else -> {

                StayMateDialog(
                    title = "Rental Invitation",
                    icon = Icons.Default.MailOutline,
                    confirmText = "Accept",
                    dismissText = "Decide Later",
                    tertiaryText = "Decline Invitation",
                    confirmEnabled =
                        viewModel.activeCloudTenancy == null,
                    isBusy = viewModel.isInvitationBusy,
                    onDismissRequest = {
                        dismissedPopupIds =
                            dismissedPopupIds + popupInvitation.id

                        selectedTab = 0
                    },
                    onConfirm = {
                        invitationAction = "ACCEPT"
                    },
                    onTertiaryClick = {
                        invitationAction = "DECLINE"
                    }
                ) {

                    Text(
                        text = "You have been invited to join the following rental.",
                        style = typography.Body,
                        color = colors.onSurfaceVariant
                    )

                    MyRentalCard(secondary = true) {

                        Text(
                            text = popupInvitation.rentalName,
                            style = typography.CardTitle,
                            color = colors.onSurface
                        )

                        MyRentalIconText(
                            icon = Icons.Default.Bed,
                            text = popupInvitation.roomName
                        )

                        MyRentalEmailIdentity(
                            email = viewModel.conversationContactEmail(
                                conversationId = popupInvitation.conversationId,
                                contactUid = popupInvitation.ownerUid
                            ),
                            label = "Invited by",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Text(
                        text = "You can only have one active stay at a time.",
                        style = typography.Supporting,
                        color = colors.onSurfaceVariant
                    )

                    if (viewModel.activeCloudTenancy != null) {

                        MyRentalFeedback(
                            message = "You already have an active stay.",
                            isError = true
                        )
                    }
                }
            }
        }
    }

    // MAIN LAYOUT

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = dimensions.ScreenPadding)
                .padding(
                    top = dimensions.Space16,
                    bottom = dimensions.ScreenBottomPadding
                ),
            verticalArrangement = Arrangement.spacedBy(
                dimensions.SectionSpacing
            )
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(
                    dimensions.Space4
                )
            ) {
                Text(
                    text = "My Rental",
                    style = typography.ScreenTitle,
                    color = colors.onSurface
                )

                Text(
                    text = "View your stay and manage rental listings.",
                    style = typography.Body,
                    color = colors.onSurfaceVariant
                )
            }

            MyRentalTabs(
                selectedTab = selectedTab,
                onTabSelected = {
                    selectedTab = it
                    responseFeedback = ""
                }
            )

            if (isGuest) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    MyRentalEmptyState(
                        icon = Icons.Default.Lock,
                        title = "Log in to manage rentals",
                        description = "Log in to view your stay, " +
                                "invitations and managed listings.",
                        buttonText = "Go to Login",
                        buttonIcon = Icons.Default.Login,
                        onButtonClick = onLoginClick
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(
                        dimensions.SectionSpacing
                    )
                ) {
                    if (responseFeedback.isNotBlank()) {
                        MyRentalFeedback(
                            message = responseFeedback,
                            isError = responseFeedback !in listOf(
                                "Invitation accepted.",
                                "Invitation declined.",
                                "Leave request sent.",
                                "Leave request cancelled."
                            )
                        )
                    }

                    if (viewModel.isInvitationLoading) {
                        MyRentalLoading()
                    }

                    if (viewModel.invitationError.isNotBlank()) {
                        MyRentalError(
                            message = viewModel.invitationError,
                            enabled = !viewModel.isInvitationBusy,
                            onRetry = {
                                viewModel.observeCloudInvitations()
                            }
                        )
                    }

                    if (selectedTab == 0) {
                        MyStaySection(
                            viewModel = viewModel,
                            onFeedback = {
                                responseFeedback = it
                            }
                        )
                    } else {
                        ManagedListingsSection(
                            viewModel = viewModel,
                            onAddListingClick = onAddListingClick,
                            onEditListingClick = onEditListingClick
                        )
                    }
                }
            }
        }
    }
}

// =====================================
// SEGMENTED TAB NAVIGATION
// =====================================

@Composable
private fun MyRentalTabs(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.Button,
        color = colors.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(dimensions.Space4),
            horizontalArrangement = Arrangement.spacedBy(
                dimensions.Space4
            )
        ) {
            listOf("My Stay", "Managed Listings")
                .forEachIndexed { index, title ->

                    val selected = selectedTab == index

                    Surface(
                        onClick = {
                            onTabSelected(index)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = dimensions.ButtonMinHeight),
                        shape = shapes.Button,
                        color = if (selected) {
                            colors.primary
                        } else {
                            colors.secondaryContainer
                        }
                    ) {
                        Box(
                            modifier = Modifier.padding(
                                horizontal = dimensions.Space4,
                                vertical = dimensions.Space8
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = title,
                                style = typography.CompactButton,
                                color = if (selected) {
                                    colors.onPrimary
                                } else {
                                    colors.onSecondaryContainer
                                },
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
        }
    }
}

// =====================================
// MY STAY SECTION
// =====================================

@Composable
private fun MyStaySection(
    viewModel: StayMateViewModel,
    onFeedback: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val activeStay = viewModel.getActiveStay(
        viewModel.userName
    )

    MyRentalSectionHeader(
        title = "Current Stay"
    )

    if (activeStay == null) {
        MyRentalCard {
            MyRentalEmptyState(
                icon = Icons.Default.Home,
                title = if (viewModel.activeCloudTenancy != null) {
                    "Loading Your Stay"
                } else {
                    "No active stay"
                },
                description = if (
                    viewModel.activeCloudTenancy != null
                ) {
                    "Your tenancy exists, but rental details " +
                            "are currently unavailable."
                } else {
                    "Your rental information will appear here " +
                            "once you accept a tenant invitation."
                },
                compact = true
            )
        }
    } else {
        val rental = activeStay.first
        val room = activeStay.second

        MyRentalCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(
                    dimensions.Space8
                )
            ) {
                Text(
                    text = rental.name,
                    style = typography.CardTitle,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )

                StatusPill(
                    text = "Active",
                    positive = true
                )
            }

            MyRentalIconText(
                icon = Icons.Default.School,
                text = rental.locationRange
            )

            MyRentalPrice(
                price = rental.rentalPrice
            )

            MyRentalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(
                    dimensions.Space12
                )
            ) {
                StayInfoItem(
                    label = "Assigned Room",
                    value = room.name,
                    modifier = Modifier.weight(1f)
                )

                StayInfoItem(
                    label = "Room Capacity",
                    value = "${room.capacity} tenants",
                    modifier = Modifier.weight(1f)
                )
            }

            MyRentalEmailIdentity(
                email = viewModel.activeCloudTenancy
                    ?.let { tenancy ->

                        viewModel.conversationContactEmail(
                            conversationId = tenancy.invitationId,
                            contactUid = tenancy.ownerUid
                        )

                    }.orEmpty(),
                label = "House Representative",
                modifier = Modifier.fillMaxWidth()
            )

            MyRentalDivider()

            CloudLeaveRequestSection(
                viewModel = viewModel,
                onFeedback = onFeedback
            )
        }
    }

    MyRentalSectionHeader(
        title = "Pending Invitations",
        count = viewModel.pendingCloudInvitations().size
    )

    CloudIncomingInvitations(
        viewModel = viewModel,
        onFeedback = onFeedback
    )
}

// =====================================
// INCOMING CLOUD INVITATIONS
// =====================================

@Composable
private fun CloudIncomingInvitations(
    viewModel: StayMateViewModel,
    onFeedback: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val pending = viewModel.pendingCloudInvitations()

    var selectedInvitationId by remember(
        viewModel.currentUserUid
    ) {
        mutableStateOf<String?>(null)
    }

    var accepting by remember(
        viewModel.currentUserUid
    ) {
        mutableStateOf(false)
    }

    val selectedInvitation = pending.firstOrNull {
        it.id == selectedInvitationId
    }

    if (selectedInvitation != null) {

        StayMateConfirmationDialog(
            title = if (accepting) {
                "Accept Invitation?"
            } else {
                "Decline Invitation?"
            },
            description = if (accepting) {
                "You will become an active tenant in " +
                        "${selectedInvitation.roomName} at " +
                        "${selectedInvitation.rentalName}."
            } else {
                "Are you sure you want to decline the invitation " +
                        "to ${selectedInvitation.rentalName}?"
            },
            confirmText = if (accepting) {
                "Accept"
            } else {
                "Decline"
            },
            icon = if (accepting) {
                Icons.Default.CheckCircle
            } else {
                Icons.Default.MailOutline
            },
            type = if (accepting) {
                StayMateDialogType.SUCCESS
            } else {
                StayMateDialogType.DESTRUCTIVE
            },
            confirmEnabled = !accepting ||
                    viewModel.activeCloudTenancy == null,
            isBusy = viewModel.isInvitationBusy,
            onDismissRequest = {
                selectedInvitationId = null
            },
            onConfirm = {
                viewModel.respondToCloudInvitation(
                    selectedInvitation.id,
                    accepting
                ) { result ->
                    onFeedback(result)
                    selectedInvitationId = null
                }
            }
        )
    }

    when {

        viewModel.isInvitationLoading -> {
            MyRentalLoading()
        }

        viewModel.invitationError.isNotBlank() &&
                pending.isEmpty() -> {

            Text(
                text = "Invitation information unavailable.",
                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )
        }

        pending.isEmpty() -> {

            MyRentalCard {

                MyRentalEmptyState(
                    icon = Icons.Default.MailOutline,
                    title = "No pending invitations",
                    description =
                        "New rental invitations will appear here.",
                    compact = true
                )
            }
        }

        else -> {

            pending.forEach { invitation ->

                key(invitation.id) {

                    MyRentalCard {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.Space8
                                )
                        ) {

                            Text(
                                text = invitation.rentalName,
                                style = typography.CardTitle,
                                color = colors.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            MyRentalPendingBadge(
                                text = "Pending"
                            )
                        }

                        MyRentalIconText(
                            icon = Icons.Default.Bed,
                            text = invitation.roomName
                        )

                        MyRentalEmailIdentity(
                            email = viewModel.conversationContactEmail(
                                conversationId = invitation.conversationId,
                                contactUid = invitation.ownerUid
                            ),
                            label = "Invited by",
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (
                            viewModel.activeCloudTenancy != null
                        ) {

                            MyRentalFeedback(
                                message =
                                    "You already have an active stay.",
                                isError = true
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.Space8
                                )
                        ) {

                            MyRentalOutlinedAction(
                                text = "Decline",
                                icon = Icons.Default.Close,
                                destructive = true,
                                enabled = !viewModel.isInvitationBusy,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    accepting = false
                                    selectedInvitationId =
                                        invitation.id
                                }
                            )

                            MyRentalPrimaryAction(
                                text = "Accept",
                                icon = Icons.Default.Check,
                                enabled =
                                    !viewModel.isInvitationBusy &&
                                            viewModel.activeCloudTenancy == null,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    accepting = true
                                    selectedInvitationId =
                                        invitation.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// MANAGED LISTINGS SECTION
// =====================================

@Composable
private fun ManagedListingsSection(
    viewModel: StayMateViewModel,
    onAddListingClick: () -> Unit,
    onEditListingClick: (Int) -> Unit
) {
    val dimensions = StayMateTheme.dimensions

    val myListings = viewModel.managedRentals

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space8
        )
    ) {
        MyRentalSectionHeader(
            title = "Your Listings",
            count = myListings.size,
            modifier = Modifier.weight(1f)
        )

        if (myListings.isNotEmpty()) {
            MyRentalPrimaryAction(
                text = "Add Listing",
                icon = Icons.Default.Add,
                onClick = onAddListingClick,
                compact = true
            )
        }
    }

    if (myListings.isEmpty()) {
        MyRentalEmptyState(
            icon = Icons.Default.Home,
            title = "No listings yet",
            description = "Publish your first rental listing " +
                    "to start managing rooms and tenants.",
            buttonText = "Add Listing",
            buttonIcon = Icons.Default.Add,
            onButtonClick = onAddListingClick,
            modifier = Modifier.padding(
                vertical = dimensions.Space24
            )
        )
    } else {
        myListings.forEach { rental ->
            key(rental.id) {
                ManagedRentalCard(
                    rental = rental,
                    viewModel = viewModel,
                    onEditListingClick = onEditListingClick
                )
            }
        }
    }
}

// =====================================
// MANAGED RENTAL CARD
// =====================================

@Composable
private fun ManagedRentalCard(
    rental: Rental,
    viewModel: StayMateViewModel,
    onEditListingClick: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    var expanded by rememberSaveable(rental.id) {
        mutableStateOf(false)
    }

    val totalRooms = rental.rooms.size

    val totalCapacity = rental.rooms.sumOf {
        it.capacity
    }

    val acceptedInvitations =
        viewModel.cloudInvitations.filter {
            it.rentalId == rental.cloudId &&
                    it.ownerUid == viewModel.currentUserUid &&
                    it.status == "ACCEPTED"
        }.distinctBy {
            it.tenantUid
        }

    MyRentalCard {
        Text(
            text = rental.name,
            style = typography.CardTitle,
            color = colors.onSurface
        )

        MyRentalIconText(
            icon = Icons.Default.School,
            text = rental.locationRange
        )

        MyRentalPrice(
            price = rental.rentalPrice
        )

        MyRentalIconText(
            icon = Icons.Default.People,
            text = "Tenant Preference: ${rental.tenantPreference}"
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                dimensions.Space8
            )
        ) {
            RentalStatBox(
                number = totalRooms.toString(),
                label = "Rooms",
                modifier = Modifier.weight(1f)
            )

            RentalStatBox(
                number = acceptedInvitations.size.toString(),
                label = "Accepted",
                modifier = Modifier.weight(1f)
            )

            RentalStatBox(
                number = totalCapacity.toString(),
                label = "Capacity",
                modifier = Modifier.weight(1f)
            )
        }

        DeleteListingSection(
            rental = rental,
            viewModel = viewModel,
            onEditListingClick = onEditListingClick
        )

        MyRentalPrimaryAction(
            text = if (expanded) {
                "Hide Rooms"
            } else {
                "Manage Rooms"
            },
            icon = if (expanded) {
                Icons.Default.KeyboardArrowUp
            } else {
                Icons.Default.Bed
            },
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                expanded = !expanded
            }
        )

        if (expanded) {
            MyRentalDivider()

            Text(
                text = "Room Management",
                style = typography.SectionTitle,
                color = colors.onSurface
            )

            rental.rooms.forEach { room ->
                key(room.id) {
                    RoomManagementCard(
                        rentalId = rental.id,
                        room = room,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

// =====================================
// ROOM MANAGEMENT CARD
// =====================================

@Composable
private fun RoomManagementCard(
    rentalId: Int,
    room: Room,
    viewModel: StayMateViewModel
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val rental = viewModel.getRental(rentalId)
        ?: return

    var showInviteDialog by rememberSaveable(
        rentalId,
        room.id,
        viewModel.userName
    ) {
        mutableStateOf(false)
    }

    var feedback by remember(viewModel.userName) {
        mutableStateOf("")
    }

    var feedbackError by remember(viewModel.userName) {
        mutableStateOf(false)
    }

    val acceptedTenants =
        viewModel.cloudInvitations.filter {
            it.rentalId == rental.cloudId &&
                    it.roomId == room.id &&
                    it.ownerUid == viewModel.currentUserUid &&
                    it.status == "ACCEPTED"
        }.distinctBy {
            it.tenantUid
        }

    val roomInvitations =
        viewModel.pendingCloudInvitationsForRoom(
            rentalId,
            room.id
        )

    var invitationToCancelId by remember(
        rentalId,
        room.id,
        viewModel.currentUserUid
    ) {
        mutableStateOf<String?>(null)
    }

    val invitationToCancel = roomInvitations.firstOrNull {
        it.id == invitationToCancelId
    }

    if (invitationToCancel != null) {

        StayMateConfirmationDialog(
            title = "Cancel Invitation?",
            description = "Are you sure you want to cancel " +
                    "the invitation sent to " +
                    "${viewModel.conversationContactEmail(
                        invitationToCancel.conversationId,
                        invitationToCancel.tenantUid
                    ).ifBlank { "this tenant" }}?",
            confirmText = "Cancel Invitation",
            dismissText = "Keep Invitation",
            icon = Icons.Default.Warning,
            type = StayMateDialogType.WARNING,
            destructiveConfirm = true,
            isBusy = viewModel.isInvitationBusy,
            onDismissRequest = {
                invitationToCancelId = null
            },
            onConfirm = {

                viewModel.cancelCloudInvitation(
                    invitationToCancel.id
                ) { result ->

                    feedback = result

                    feedbackError =
                        result != "Invitation cancelled."

                    invitationToCancelId = null
                }
            }
        )
    }

    val displayedOccupiedCount = room.occupiedCount

    val displayedAvailableSpots =
        (room.capacity - displayedOccupiedCount)
            .coerceAtLeast(0)

    val displayedIsFull = displayedAvailableSpots == 0

    if (showInviteDialog) {
        CloudInviteTenantDialog(
            rentalId = rentalId,
            roomId = room.id,
            viewModel = viewModel,
            onDismiss = {
                showInviteDialog = false
            },
            onFeedback = { result ->
                feedback = result
                feedbackError = result != "Invitation sent."
            }
        )
    }

    MyRentalCard(
        secondary = true
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(
                dimensions.Space8
            )
        ) {
            Icon(
                imageVector = Icons.Default.Bed,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(dimensions.LargeIcon)
            )

            Text(
                text = room.name,
                style = typography.CardTitle,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )

            StatusPill(
                text = if (displayedIsFull) {
                    "Full"
                } else {
                    "Available"
                },
                positive = !displayedIsFull
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Occupancy",
                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )

            Text(
                text = "$displayedOccupiedCount / ${room.capacity}",
                style = typography.BodySemiBold,
                color = colors.onSurface
            )
        }

        val progress = if (room.capacity > 0) {
            (
                    displayedOccupiedCount.toFloat() /
                            room.capacity.toFloat()
                    ).coerceIn(0f, 1f)
        } else {
            0f
        }

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp),
            color = if (displayedIsFull) {
                colors.error
            } else {
                colors.primary
            },
            trackColor = colors.primaryContainer
        )

        Text(
            text = when (displayedAvailableSpots) {
                0 -> "Capacity reached"
                1 -> "1 spot available"
                else -> "$displayedAvailableSpots spots available"
            },
            style = typography.SupportingSemiBold,
            color = if (displayedIsFull) {
                colors.error
            } else {
                colors.tertiary
            }
        )

        MyRentalDivider()

        MyRentalSectionHeader(
            title = "Accepted Tenants",
            count = acceptedTenants.size,
            compact = true
        )

        if (acceptedTenants.isEmpty()) {
            Text(
                text = "No accepted tenants yet.",
                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )
        } else {
            acceptedTenants.forEach { tenant ->
                key(tenant.tenantUid) {
                    MyRentalEmailIdentity(
                        email = viewModel.conversationContactEmail(
                            conversationId = tenant.conversationId,
                            contactUid = tenant.tenantUid
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        MyRentalDivider()

        CloudOwnerLeaveRequestsSection(
            rentalId = rentalId,
            roomId = room.id,
            viewModel = viewModel,
            onFeedback = { result ->
                feedback = result

                feedbackError = result !in listOf(
                    "Leave request approved.",
                    "Leave request rejected."
                )
            }
        )

        MyRentalDivider()

        MyRentalSectionHeader(
            title = "Pending Invitations",
            count = roomInvitations.size,
            compact = true
        )

        if (roomInvitations.isEmpty()) {
            Text(
                text = "No pending invitations.",
                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )
        }

        roomInvitations.forEach { invitation ->

            key(invitation.id) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = StayMateTheme.shapes.SmallCard,
                    color = colors.secondaryContainer
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            MyRentalEmailIdentity(
                                email = viewModel.conversationContactEmail(
                                    conversationId =
                                        invitation.conversationId,
                                    contactUid =
                                        invitation.tenantUid
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            MyRentalPendingBadge(
                                text = "Pending Approval"
                            )
                        }

                        MyRentalOutlinedAction(
                            text = "Cancel",
                            destructive = true,
                            compact = true,
                            enabled = !viewModel.isInvitationBusy,
                            onClick = {
                                invitationToCancelId = invitation.id
                            }
                        )
                    }
                }
            }
        }
        }

        MyRentalDivider()

        Text(
            text = "Select a tenant who has sent an enquiry " +
                    "about this rental listing.",
            style = typography.Supporting,
            color = colors.onSurfaceVariant
        )

        MyRentalPrimaryAction(
            text = "Invite a Tenant",
            icon = Icons.Default.PersonAdd,
            enabled = !displayedIsFull &&
                    !viewModel.isInvitationBusy &&
                    !viewModel.isInvitationLoading &&
                    viewModel.invitationError.isBlank() &&
                    viewModel.isRentalDataServerConfirmed,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                feedback = ""
                showInviteDialog = true
            }
        )

        if (feedback.isNotBlank()) {
            MyRentalFeedback(
                message = feedback,
                isError = feedbackError
            )
        }
    }


// =====================================
// CLOUD TENANT SELECTION DIALOG
// =====================================

@Composable
private fun CloudInviteTenantDialog(
    rentalId: Int,
    roomId: Int,
    viewModel: StayMateViewModel,
    onDismiss: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val eligibleTenants =
        viewModel.getEligibleTenants(rentalId)

    var selectedConversationId by remember {
        mutableStateOf("")
    }

    var dialogFeedback by remember {
        mutableStateOf("")
    }

    val selectedTenant = eligibleTenants.firstOrNull {
        it.id == selectedConversationId
    }

    StayMateDialog(
        title = "Invite a Tenant",
        confirmText = "Send Invitation",
        confirmEnabled = selectedTenant != null,
        isBusy = viewModel.isInvitationBusy,
        onDismissRequest = onDismiss,
        onConfirm = {

            dialogFeedback = ""

            viewModel.sendCloudInvitation(
                rentalId = rentalId,
                roomId = roomId,
                conversationId = selectedConversationId
            ) { result ->

                onFeedback(result)

                if (result == "Invitation sent.") {
                    onDismiss()
                } else {
                    dialogFeedback = result
                }
            }
        }
    ) {

        Text(
            text = "Select a tenant who has contacted you " +
                    "about this listing.",
            style = typography.Body,
            color = colors.onSurfaceVariant
        )

        if (eligibleTenants.isEmpty()) {

            MyRentalEmptyState(
                icon = Icons.Default.People,
                title = "No eligible tenants",
                description =
                    "Tenants must send an enquiry first.",
                compact = true
            )

        } else {

            eligibleTenants.forEach { tenant ->

                key(tenant.id) {

                    val selected =
                        selectedConversationId == tenant.id

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = shapes.SmallCard,
                        color = if (selected) {
                            colors.secondaryContainer
                        } else {
                            colors.surface
                        },
                        border = BorderStroke(
                            dimensions.BorderWidth,
                            if (selected) {
                                colors.primary
                            } else {
                                colors.outline
                            }
                        ),
                        onClick = {
                            if (!viewModel.isInvitationBusy) {
                                selectedConversationId = tenant.id
                                dialogFeedback = ""
                            }
                        }
                    ) {

                        Row(
                            modifier = Modifier.padding(
                                dimensions.Space8
                            ),
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            RadioButton(
                                selected = selected,
                                enabled =
                                    !viewModel.isInvitationBusy,
                                onClick = {
                                    selectedConversationId = tenant.id
                                    dialogFeedback = ""
                                }
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement =
                                    Arrangement.spacedBy(
                                        dimensions.Space4
                                    )
                            ) {

                                MyRentalEmailIdentity(
                                    email = viewModel.conversationContactEmail(
                                        conversationId = tenant.id,
                                        contactUid = tenant.tenantUid
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = tenant.lastMessage,
                                    style = typography.Supporting,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        if (dialogFeedback.isNotBlank()) {

            MyRentalFeedback(
                message = dialogFeedback,
                isError = true
            )
        }
    }
}

// =====================================
// TENANT LEAVE REQUEST SECTION
// =====================================

@Composable
private fun CloudLeaveRequestSection(
    viewModel: StayMateViewModel,
    onFeedback: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    var showDialog by remember(viewModel.currentUserUid) {
        mutableStateOf(false)
    }

    var showCancelDialog by remember(viewModel.currentUserUid) {
        mutableStateOf(false)
    }

    var reason by remember(viewModel.currentUserUid) {
        mutableStateOf("")
    }

    var dialogFeedback by remember(viewModel.currentUserUid) {
        mutableStateOf("")
    }

    val pendingRequest =
        viewModel.myPendingCloudLeaveRequest()

    val isBusy = viewModel.isLeaveRequestBusy

    // =====================================
    // REQUEST TO LEAVE DIALOG
    // =====================================

    if (showDialog) {

        StayMateDialog(
            title = "Request to Leave",
            confirmText = "Send Request",
            confirmEnabled = reason.isNotBlank(),
            isBusy = isBusy,
            onDismissRequest = {
                showDialog = false
            },
            onConfirm = {

                dialogFeedback = ""

                viewModel.sendCloudLeaveRequest(
                    reason.trim()
                ) { result ->

                    onFeedback(result)

                    if (result == "Leave request sent.") {

                        showDialog = false
                        reason = ""

                    } else {

                        dialogFeedback = result
                    }
                }
            }
        ) {

            Text(
                text = "Your house representative must approve " +
                        "this request before your tenancy ends.",
                style = typography.Body,
                color = colors.onSurfaceVariant
            )

            OutlinedTextField(
                value = reason,
                onValueChange = {
                    if (it.length <= 500) {
                        reason = it
                        dialogFeedback = ""
                    }
                },
                label = {
                    Text(
                        text = "Reason for leaving",
                        style = typography.Supporting
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = shapes.TextField,
                textStyle = typography.Body,
                minLines = 3,
                maxLines = 5,
                enabled = !isBusy,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface,
                    cursorColor = colors.primary
                ),
                supportingText = {

                    Text(
                        text = "${reason.length}/500",
                        style = typography.Supporting,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                }
            )

            if (dialogFeedback.isNotBlank()) {

                MyRentalFeedback(
                    message = dialogFeedback,
                    isError = true
                )
            }
        }
    }

    // =====================================
    // CANCEL LEAVE REQUEST CONFIRMATION
    // =====================================

    if (showCancelDialog && pendingRequest != null) {

        StayMateConfirmationDialog(
            title = "Cancel Leave Request?",
            description = "Your leave request will be cancelled " +
                    "and your tenancy will remain active.",
            confirmText = "Cancel Request",
            dismissText = "Keep Request",
            icon = Icons.Default.Warning,
            type = StayMateDialogType.WARNING,
            destructiveConfirm = true,
            isBusy = isBusy,
            onDismissRequest = {
                showCancelDialog = false
            },
            onConfirm = {

                viewModel.cancelCloudLeaveRequest(
                    pendingRequest.id
                ) { result ->

                    onFeedback(result)
                    showCancelDialog = false
                }
            }
        )
    }

    // =====================================
    // LEAVE REQUEST STATE
    // =====================================

    when {

        viewModel.isLeaveRequestLoading -> {
            MyRentalLoading()
        }

        viewModel.leaveRequestError.isNotBlank() -> {

            MyRentalError(
                message = viewModel.leaveRequestError,
                enabled = !isBusy,
                onRetry = {
                    viewModel.observeCloudLeaveRequests()
                }
            )
        }

        pendingRequest != null -> {

            MyRentalCard(secondary = true) {

                MyRentalPendingBadge(
                    text = "Leave Request Pending"
                )

                Text(
                    text = pendingRequest.reason,
                    style = typography.Body,
                    color = colors.onSurface
                )

                Text(
                    text = "Your tenancy remains active until " +
                            "the request is approved.",
                    style = typography.Supporting,
                    color = colors.onSurfaceVariant
                )

                MyRentalOutlinedAction(
                    text = "Cancel Leave Request",
                    icon = Icons.Default.Close,
                    enabled = !isBusy,
                    destructive = true,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        showCancelDialog = true
                    }
                )
            }
        }

        else -> {

            val tenancy = viewModel.activeCloudTenancy

            val latestRequest =
                viewModel.cloudLeaveRequests.firstOrNull {
                    it.tenantUid == viewModel.currentUserUid &&
                            it.invitationId == tenancy?.invitationId
                }

            if (latestRequest?.status == "REJECTED") {

                MyRentalFeedback(
                    message =
                        "Your previous leave request was rejected.",
                    isError = true
                )
            }

            MyRentalOutlinedAction(
                text = "Request to Leave",
                icon = Icons.Default.Logout,
                destructive = true,
                enabled = !isBusy && tenancy != null,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    reason = ""
                    dialogFeedback = ""
                    showDialog = true
                }
            )
        }
    }
}

// =====================================
// OWNER LEAVE REQUESTS SECTION
// =====================================

@Composable
private fun CloudOwnerLeaveRequestsSection(
    rentalId: Int,
    roomId: Int,
    viewModel: StayMateViewModel,
    onFeedback: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val requests =
        viewModel.pendingCloudLeaveRequestsForRoom(
            rentalId,
            roomId
        )

    var selectedRequestId by remember(
        rentalId,
        roomId,
        viewModel.currentUserUid
    ) {
        mutableStateOf<String?>(null)
    }

    var approving by remember(
        rentalId,
        roomId,
        viewModel.currentUserUid
    ) {
        mutableStateOf(false)
    }

    val selectedRequest = requests.firstOrNull {
        it.id == selectedRequestId
    }

    // =====================================
    // APPROVE / REJECT CONFIRMATION
    // =====================================

    if (selectedRequest != null) {

        StayMateConfirmationDialog(
            title = if (approving) {
                "Approve Leave Request?"
            } else {
                "Reject Leave Request?"
            },
            description = if (approving) {
                "$\${viewModel.conversationContactEmail(\n    selectedRequest.invitationId,\n    selectedRequest.tenantUid\n).ifBlank { \"this tenant\" }} " +
                        "will be removed " +
                        "from this room and one rental spot " +
                        "will become available."
            } else {
                "Are you sure you want to reject " +
                        "\${viewModel.conversationContactEmail(\n    selectedRequest.invitationId,\n    selectedRequest.tenantUid\n).ifBlank { \"this tenant\" }}'s leave request? " +
                        "Their tenancy will remain active."
            },
            confirmText = if (approving) {
                "Approve"
            } else {
                "Reject"
            },
            icon = if (approving) {
                Icons.Default.CheckCircle
            } else {
                Icons.Default.Warning
            },
            type = if (approving) {
                StayMateDialogType.DEFAULT
            } else {
                StayMateDialogType.DESTRUCTIVE
            },
            isBusy = viewModel.isLeaveRequestBusy,
            onDismissRequest = {
                selectedRequestId = null
            },
            onConfirm = {

                viewModel.respondToCloudLeaveRequest(
                    selectedRequest.id,
                    approving
                ) { result ->

                    onFeedback(result)
                    selectedRequestId = null
                }
            }
        )
    }

    // =====================================
    // LEAVE REQUEST LIST
    // =====================================

    MyRentalSectionHeader(
        title = "Leave Requests",
        count = requests.size,
        compact = true
    )

    when {

        viewModel.isLeaveRequestLoading -> {
            MyRentalLoading()
        }

        viewModel.leaveRequestError.isNotBlank() -> {

            MyRentalError(
                message = viewModel.leaveRequestError,
                enabled = !viewModel.isLeaveRequestBusy,
                onRetry = {
                    viewModel.observeCloudLeaveRequests()
                }
            )
        }

        requests.isEmpty() -> {

            Text(
                text = "No pending leave requests.",
                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )
        }

        else -> {

            requests.forEach { request ->

                key(request.id) {

                    MyRentalCard {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.Space8
                                )
                        ) {

                            MyRentalEmailIdentity(
                                email = viewModel.conversationContactEmail(
                                    conversationId = request.invitationId,
                                    contactUid = request.tenantUid
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            MyRentalPendingBadge(
                                text = "Pending"
                            )
                        }

                        Text(
                            text = "Reason: ${request.reason}",
                            style = typography.Body,
                            color = colors.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.Space8
                                )
                        ) {

                            MyRentalOutlinedAction(
                                text = "Reject",
                                icon = Icons.Default.Close,
                                destructive = true,
                                modifier = Modifier.weight(1f),
                                enabled =
                                    !viewModel.isLeaveRequestBusy,
                                onClick = {
                                    approving = false
                                    selectedRequestId = request.id
                                }
                            )

                            MyRentalPrimaryAction(
                                text = "Approve",
                                icon = Icons.Default.Check,
                                modifier = Modifier.weight(1f),
                                enabled =
                                    !viewModel.isLeaveRequestBusy,
                                onClick = {
                                    approving = true
                                    selectedRequestId = request.id
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// =====================================
// EDIT AND DELETE LISTING SECTION
// =====================================

@Composable
private fun DeleteListingSection(
    rental: Rental,
    viewModel: StayMateViewModel,
    onEditListingClick: (Int) -> Unit
) {
    val dimensions = StayMateTheme.dimensions

    var showConfirmation by remember(
        rental.id,
        viewModel.currentUserUid
    ) {
        mutableStateOf(false)
    }

    var isDeleting by remember(
        rental.id,
        viewModel.currentUserUid
    ) {
        mutableStateOf(false)
    }

    var feedback by remember(
        rental.id,
        viewModel.currentUserUid
    ) {
        mutableStateOf("")
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space8
        )
    ) {

        MyRentalOutlinedAction(
            text = "Edit Listing",
            icon = Icons.Default.Edit,
            modifier = Modifier.weight(1f),
            enabled = !isDeleting &&
                    viewModel.canEditRental(rental),
            compact = true,
            onClick = {
                onEditListingClick(rental.id)
            }
        )

        MyRentalOutlinedAction(
            text = if (isDeleting) {
                "Deleting..."
            } else {
                "Delete Listing"
            },
            icon = Icons.Default.Delete,
            destructive = true,
            modifier = Modifier.weight(1f),
            enabled = !isDeleting &&
                    viewModel.canEditRental(rental),
            compact = true,
            onClick = {

                feedback = ""

                val blockReason =
                    viewModel.rentalDeletionBlockReason(rental)

                if (blockReason != null) {

                    feedback = blockReason

                } else {

                    showConfirmation = true
                }
            }
        )
    }

    if (feedback.isNotBlank()) {

        MyRentalFeedback(
            message = feedback,
            isError =
                feedback != "Listing deleted successfully."
        )
    }

    // =====================================
    // DELETE CONFIRMATION
    // =====================================

    if (showConfirmation) {

        StayMateConfirmationDialog(
            title = "Delete Listing?",
            description = "Are you sure you want to delete " +
                    "\"${rental.name}\"? " +
                    "This action cannot be undone.",
            confirmText = "Delete",
            icon = Icons.Default.Delete,
            type = StayMateDialogType.DESTRUCTIVE,
            isBusy = isDeleting,
            onDismissRequest = {
                showConfirmation = false
            },
            onConfirm = {

                val blockReason =
                    viewModel.rentalDeletionBlockReason(rental)

                if (blockReason != null) {

                    feedback = blockReason
                    showConfirmation = false

                } else {

                    isDeleting = true

                    viewModel.deleteCloudRental(
                        rental.id
                    ) { result ->

                        isDeleting = false
                        feedback = result
                        showConfirmation = false
                    }
                }
            }
        )
    }
}

// =====================================
// REUSABLE RENTAL CARD
// =====================================

@Composable
private fun MyRentalCard(
    secondary: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = shapes.Card,
        colors = CardDefaults.cardColors(
            containerColor = if (secondary) {
                colors.surfaceContainerLow
            } else {
                colors.surface
            },
            contentColor = colors.onSurface
        ),
        border = BorderStroke(
            dimensions.BorderWidth,
            colors.outline
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensions.CardPadding),
            verticalArrangement = Arrangement.spacedBy(
                dimensions.Space8
            ),
            content = content
        )
    }
}

// =====================================
// REUSABLE SECTION HEADER
// =====================================

@Composable
private fun MyRentalSectionHeader(
    title: String,
    count: Int? = null,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space8
        )
    ) {
        Text(
            text = title,
            style = if (compact) {
                typography.SmallTitle
            } else {
                typography.SectionTitle
            },
            color = colors.onSurface
        )

        if (count != null) {
            Surface(
                shape = shapes.Badge,
                color = colors.secondaryContainer,
                border = BorderStroke(
                    dimensions.BorderWidth,
                    colors.outline
                )
            ) {
                Text(
                    text = count.toString(),
                    style = typography.Badge,
                    color = colors.onSecondaryContainer,
                    modifier = Modifier.padding(
                        horizontal = dimensions.BadgeHorizontalPadding,
                        vertical = dimensions.BadgeVerticalPadding
                    )
                )
            }
        }
    }
}

// =====================================
// REUSABLE EMPTY STATE
// =====================================

@Composable
private fun MyRentalEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    buttonText: String? = null,
    buttonIcon: ImageVector? = null,
    onButtonClick: (() -> Unit)? = null,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = if (compact) {
                    dimensions.Space8
                } else {
                    dimensions.EmptyStateHorizontalPadding
                },
                vertical = if (compact) {
                    dimensions.Space8
                } else {
                    dimensions.Space16
                }
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            dimensions.EmptyStateSpacing
        )
    ) {
        Surface(
            modifier = Modifier.size(
                if (compact) {
                    dimensions.IconButtonSize
                } else {
                    dimensions.EmptyStateIconContainer
                }
            ),
            shape = shapes.Circle,
            color = colors.secondaryContainer
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(
                        if (compact) {
                            dimensions.ExtraLargeIcon
                        } else {
                            dimensions.EmptyStateIcon
                        }
                    )
                )
            }
        }

        Text(
            text = title,
            style = if (compact) {
                typography.SmallTitle
            } else {
                typography.EmptyStateTitle
            },
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = if (compact) {
                typography.Supporting
            } else {
                typography.EmptyStateDescription
            },
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        if (buttonText != null && onButtonClick != null) {
            Spacer(
                modifier = Modifier.height(dimensions.Space4)
            )

            MyRentalPrimaryAction(
                text = buttonText,
                icon = buttonIcon,
                onClick = onButtonClick
            )
        }
    }
}

// =====================================
// REUSABLE PRIMARY BUTTON
// =====================================

@Composable
private fun MyRentalPrimaryAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(
            min = dimensions.ButtonMinHeight
        ),
        shape = shapes.Button,
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        ),
        contentPadding = PaddingValues(
            horizontal = if (compact) {
                dimensions.Space8
            } else {
                dimensions.ButtonHorizontalPadding
            },
            vertical = dimensions.ButtonVerticalPadding
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(
                    if (compact) {
                        dimensions.InformationIcon
                    } else {
                        dimensions.MediumIcon
                    }
                )
            )

            Spacer(
                modifier = Modifier.width(
                    dimensions.ButtonIconSpacing
                )
            )
        }

        Text(
            text = text,
            style = if (compact) {
                typography.CompactButton
            } else {
                typography.Button
            },
            textAlign = TextAlign.Center
        )
    }
}

// =====================================
// REUSABLE OUTLINED BUTTON
// =====================================

@Composable
private fun MyRentalOutlinedAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    compact: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val actionColor = if (destructive) {
        colors.error
    } else {
        colors.primary
    }

    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(
            min = dimensions.ButtonMinHeight
        ),
        shape = shapes.Button,
        border = BorderStroke(
            dimensions.BorderWidth,
            if (enabled) {
                actionColor
            } else {
                colors.outline
            }
        ),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = actionColor,
            disabledContentColor =
                colors.onSurfaceVariant.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(
            horizontal = if (compact) {
                dimensions.Space6
            } else {
                dimensions.ButtonHorizontalPadding
            },
            vertical = dimensions.ButtonVerticalPadding
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(
                    if (compact) {
                        dimensions.InformationIcon
                    } else {
                        dimensions.MediumIcon
                    }
                )
            )

            Spacer(
                modifier = Modifier.width(
                    dimensions.Space4
                )
            )
        }

        Text(
            text = text,
            style = if (compact) {
                typography.CompactButton
            } else {
                typography.Button
            },
            textAlign = TextAlign.Center
        )
    }
}

// =====================================
// RENTAL STATISTICS BOX
// =====================================

@Composable
private fun RentalStatBox(
    number: String,
    label: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Surface(
        modifier = modifier,
        shape = shapes.SmallCard,
        color = colors.secondaryContainer
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = dimensions.Space4,
                vertical = dimensions.Space8
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(
                dimensions.Space2
            )
        ) {
            Text(
                text = number,
                style = typography.StatusTitle,
                color = colors.onSurface
            )

            Text(
                text = label,
                style = typography.Supporting,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// =====================================
// STATUS PILL
// =====================================

@Composable
private fun StatusPill(
    text: String,
    positive: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val contentColor = if (positive) {
        colors.onTertiaryContainer
    } else {
        colors.onErrorContainer
    }

    Surface(
        color = if (positive) {
            colors.tertiaryContainer
        } else {
            colors.errorContainer
        },
        shape = shapes.Badge,
        border = BorderStroke(
            dimensions.BorderWidth,
            contentColor.copy(alpha = 0.3f)
        )
    ) {
        Text(
            text = text,
            style = typography.Badge,
            color = contentColor,
            modifier = Modifier.padding(
                horizontal = dimensions.BadgeHorizontalPadding,
                vertical = dimensions.BadgeVerticalPadding
            )
        )
    }
}

// =====================================
// PENDING STATUS BADGE
// =====================================

@Composable
private fun MyRentalPendingBadge(
    text: String
) {
    val semanticColors = StayMateTheme.colors
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Surface(
        color = semanticColors.warningContainer,
        shape = StayMateTheme.shapes.Badge,
        border = BorderStroke(
            dimensions.BorderWidth,
            semanticColors.warning.copy(alpha = 0.3f)
        )
    ) {
        Text(
            text = text,
            style = typography.Badge,
            color = semanticColors.warning,
            modifier = Modifier.padding(
                horizontal = dimensions.BadgeHorizontalPadding,
                vertical = dimensions.BadgeVerticalPadding
            )
        )
    }
}

// =====================================
// STAY INFORMATION ITEM
// =====================================

@Composable
private fun StayInfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(
            dimensions.Space2
        )
    ) {
        Text(
            text = label,
            style = typography.Supporting,
            color = colors.onSurfaceVariant
        )

        Text(
            text = value,
            style = typography.BodySemiBold,
            color = colors.onSurface
        )
    }
}

// =====================================
// RENTAL INFORMATION WITH ICON
// =====================================

@Composable
private fun MyRentalIconText(
    icon: ImageVector,
    text: String
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space6
        )
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.primary,
            modifier = Modifier.size(
                dimensions.InformationIcon
            )
        )

        Text(
            text = text,
            style = typography.Supporting,
            color = colors.onSurface,
            modifier = Modifier.weight(1f)
        )
    }
}

// =====================================
// RENTAL PRICE
// =====================================

@Composable
private fun MyRentalPrice(
    price: String
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val cleanPrice = price.trim()

    val hasMonthlySuffix = cleanPrice.endsWith(
        "/month",
        ignoreCase = true
    )

    val amount = if (hasMonthlySuffix) {
        cleanPrice.substringBeforeLast("/").trim()
    } else {
        cleanPrice
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space4
        )
    ) {
        Text(
            text = amount,
            style = typography.CardPrice,
            color = colors.primary
        )

        if (hasMonthlySuffix) {
            Text(
                text = "/month",
                style = typography.PriceSuffix,
                color = colors.onSurfaceVariant
            )
        }
    }
}

// =====================================
// DIVIDER
// =====================================

@Composable
private fun MyRentalDivider() {
    HorizontalDivider(
        thickness = StayMateTheme.dimensions.DividerThickness,
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

// =====================================
// LOADING STATE
// =====================================

@Composable
private fun MyRentalLoading() {
    val colors = MaterialTheme.colorScheme
    val dimensions = StayMateTheme.dimensions

    LinearProgressIndicator(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensions.ProgressBarHeight),
        color = colors.primary,
        trackColor = colors.primaryContainer
    )
}

// =====================================
// FEEDBACK MESSAGE
// =====================================

@Composable
private fun MyRentalFeedback(
    message: String,
    isError: Boolean
) {
    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val contentColor = if (isError) {
        colors.onErrorContainer
    } else {
        colors.onTertiaryContainer
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = StayMateTheme.shapes.SmallCard,
        color = if (isError) {
            colors.errorContainer
        } else {
            colors.tertiaryContainer
        }
    ) {
        Row(
            modifier = Modifier.padding(
                dimensions.Space10
            ),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(
                dimensions.Space8
            )
        ) {
            Icon(
                imageVector = if (isError) {
                    Icons.Default.ErrorOutline
                } else {
                    Icons.Default.CheckCircle
                },
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(
                    dimensions.MediumIcon
                )
            )

            Text(
                text = message,
                style = typography.Supporting,
                color = contentColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// =====================================
// ERROR STATE WITH RETRY
// =====================================

@Composable
private fun MyRentalError(
    message: String,
    enabled: Boolean = true,
    onRetry: () -> Unit
) {
    val dimensions = StayMateTheme.dimensions

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(
            dimensions.Space4
        )
    ) {
        MyRentalFeedback(
            message = message,
            isError = true
        )

        MyRentalOutlinedAction(
            text = "Retry",
            icon = Icons.Default.Refresh,
            enabled = enabled,
            onClick = onRetry,
            compact = true
        )
    }
}

// =====================================
// EMAIL IDENTITY WITH INITIAL AVATAR
// =====================================

@Composable
private fun MyRentalEmailIdentity(
    email: String,
    label: String? = null,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme

    val displayedEmail = email.ifBlank {
        "Email unavailable"
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Surface(
            modifier = Modifier.size(36.dp),
            shape = CircleShape,
            color = colors.primaryContainer
        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = email
                        .take(1)
                        .uppercase()
                        .ifBlank { "?" },
                    style = StayMateBold16,
                    color = colors.onPrimaryContainer
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            if (!label.isNullOrBlank()) {

                Text(
                    text = label,
                    style = StayMateText13,
                    color = colors.onSurfaceVariant
                )
            }

            Text(
                text = displayedEmail,
                style = StayMateSemiBold15,
                color = colors.onSurface
            )
        }
    }
}