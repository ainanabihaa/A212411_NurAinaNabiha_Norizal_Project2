package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.data.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel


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

    var selectedTab by rememberSaveable {
        mutableIntStateOf(1)
    }

    var responseFeedback by remember(viewModel.userName) {
        mutableStateOf("")
    }

    var dismissedPopupIds by remember(viewModel.userName) {
        mutableStateOf(setOf<String>())
    }

    val pending = viewModel.pendingCloudInvitations()

    val popupInvitation = pending.firstOrNull {
        it.id !in dismissedPopupIds
    }

    // INCOMING INVITATION POPUP

    if (
        viewModel.userName != "Guest" &&
        popupInvitation != null
    ) {

        AlertDialog(

            onDismissRequest = {
                if (!viewModel.isInvitationBusy) {
                    dismissedPopupIds =
                        dismissedPopupIds + popupInvitation.id
                }
            },

            title = {
                Text("Rental Invitation")
            },

            text = {
                Text(
                    "${popupInvitation.ownerName} invited you to " +
                            "${popupInvitation.rentalName}, " +
                            "${popupInvitation.roomName}. " +
                            "Would you like to accept? " +
                            "You can only have one active My Stay."
                )
            },

            confirmButton = {

                TextButton(

                    enabled =
                        !viewModel.isInvitationBusy &&
                                viewModel.activeCloudTenancy == null,

                    onClick = {

                        viewModel.respondToCloudInvitation(
                            popupInvitation.id,
                            true
                        ) { result ->

                            responseFeedback = result

                            if (result == "Invitation accepted.") {

                                dismissedPopupIds =
                                    dismissedPopupIds +
                                            popupInvitation.id

                                selectedTab = 0
                            }
                        }
                    }
                ) {
                    Text("Accept")
                }
            },

            dismissButton = {

                Row {

                    TextButton(

                        enabled = !viewModel.isInvitationBusy,

                        onClick = {

                            viewModel.respondToCloudInvitation(
                                popupInvitation.id,
                                false
                            ) { result ->

                                responseFeedback = result

                                if (result == "Invitation declined.") {

                                    dismissedPopupIds =
                                        dismissedPopupIds +
                                                popupInvitation.id

                                    selectedTab = 0
                                }
                            }
                        }
                    ) {
                        Text("Decline")
                    }

                    TextButton(

                        enabled = !viewModel.isInvitationBusy,

                        onClick = {

                            dismissedPopupIds =
                                dismissedPopupIds +
                                        popupInvitation.id

                            selectedTab = 0
                        }
                    ) {
                        Text("Later")
                    }
                }
            }
        )
    }

    // MAIN LAYOUT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = "My Rental",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "View your stay and manage rental listings.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        // TAB NAVIGATION

        TabRow(
            selectedTabIndex = selectedTab
        ) {

            listOf(
                "My Stay",
                "Managed Listings"
            ).forEachIndexed { index, title ->

                Tab(
                    selected = selectedTab == index,

                    onClick = {
                        selectedTab = index
                        responseFeedback = ""
                    },

                    text = {
                        Text(title)
                    }
                )
            }
        }

        // RESPONSE MESSAGE

        if (responseFeedback.isNotBlank()) {

            Text(
                text = responseFeedback,
                style = StayMateText15,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // GUEST VIEW

        if (viewModel.userName == "Guest") {

            Text(
                text = "Log in to view your stay, " +
                        "invitations and managed listings.",
                style = StayMateText15,
                color = MaterialTheme.colorScheme.secondary
            )

            Button(
                onClick = onLoginClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Go to Login")
            }

        } else {

            // INVITATION LOADING AND ERROR

            if (viewModel.isInvitationLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (viewModel.invitationError.isNotBlank()) {

                Text(
                    text = viewModel.invitationError,
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.error
                )

                TextButton(

                    enabled = !viewModel.isInvitationBusy,

                    onClick = {
                        viewModel.observeCloudInvitations()
                    }
                ) {
                    Text("Retry")
                }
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


// =====================================
// MY STAY SECTION
// =====================================

@Composable
private fun MyStaySection(
    viewModel: StayMateViewModel,
    onFeedback: (String) -> Unit
) {

    val activeStay =
        viewModel.getActiveStay(viewModel.userName)

    Text(
        text = "My Stay",
        style = StayMateSemiBold18,
        color = MaterialTheme.colorScheme.onSurface
    )

    // EMPTY MY STAY

    if (activeStay == null) {

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.outlinedCardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 30.dp
                    ),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,

                    tint = MaterialTheme.colorScheme.secondary.copy(
                        alpha = 0.7f
                    ),

                    modifier = Modifier.size(52.dp)
                )

                Text(
                    text = if (viewModel.activeCloudTenancy != null) {
                        "Loading Your Stay"
                    } else {
                        "No Active Stay Yet"
                    },

                    style = StayMateSemiBold18,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = if (viewModel.activeCloudTenancy != null) {
                        "Your tenancy exists, but rental details " +
                                "are currently unavailable."
                    } else {
                        "You haven't joined a rental yet. " +
                                "Once a house representative invites you " +
                                "and you accept, your stay will appear here."
                    },

                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            }
        }

    } else {

        // ACTIVE MY STAY

        val rental = activeStay.first
        val room = activeStay.second

        Card(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.surfaceContainerHigh
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),

                verticalArrangement =
                    Arrangement.spacedBy(14.dp)
            ) {

                // RENTAL NAME + ACTIVE BADGE

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = rental.name,
                        style = StayMateBold18,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )

                    StatusPill(
                        text = "Active",
                        positive = true
                    )
                }

                Text(
                    text = "📍 ${rental.locationRange}",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline
                )

                // ROOM INFORMATION

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp)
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

                // REPRESENTATIVE INFORMATION

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    StayInfoItem(
                        label = "House Representative",
                        value = rental.posterName,
                        modifier = Modifier.weight(1f)
                    )

                    StayInfoItem(
                        label = "Rental Price",
                        value = rental.rentalPrice,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline
                )

                CloudLeaveRequestSection(
                    viewModel = viewModel,
                    onFeedback = onFeedback
                )

            }
        }
    }

    // PENDING TENANT INVITATIONS

    HorizontalDivider()

    Text(
        text = "Pending Invitations",
        style = StayMateSemiBold16,
        color = MaterialTheme.colorScheme.onSurface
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

    val pending =
        viewModel.pendingCloudInvitations()

    when {

        viewModel.isInvitationLoading -> {

            CircularProgressIndicator(
                modifier = Modifier.size(24.dp)
            )
        }

        viewModel.invitationError.isNotBlank() &&
                pending.isEmpty() -> {

            Text(
                text = "Invitation information unavailable.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        pending.isEmpty() -> {

            Text(
                text = "No pending invitations.",
                style = StayMateText15,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        else -> {

            pending.forEach { invitation ->

                key(invitation.id) {

                    OutlinedCard(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(12.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = invitation.rentalName,
                                style = StayMateSemiBold16
                            )

                            Text(
                                text = invitation.roomName,
                                style = StayMateText15
                            )

                            Text(
                                text = "Invited by " +
                                        invitation.ownerName,

                                style = StayMateText13,
                                color =
                                    MaterialTheme.colorScheme.secondary
                            )

                            Text(
                                text = "Pending Approval",
                                style = StayMateText12,
                                color =
                                    MaterialTheme.colorScheme.secondary
                            )

                            if (viewModel.activeCloudTenancy != null) {

                                Text(
                                    text = "You already have an active stay.",
                                    style = StayMateText13,
                                    color =
                                        MaterialTheme.colorScheme.error
                                )
                            }

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedButton(

                                    enabled =
                                        !viewModel.isInvitationBusy,

                                    onClick = {

                                        viewModel.respondToCloudInvitation(
                                            invitation.id,
                                            false,
                                            onFeedback
                                        )
                                    }
                                ) {
                                    Text("Decline")
                                }

                                Button(

                                    enabled =
                                        !viewModel.isInvitationBusy &&
                                                viewModel.activeCloudTenancy == null,

                                    onClick = {

                                        viewModel.respondToCloudInvitation(
                                            invitation.id,
                                            true,
                                            onFeedback
                                        )
                                    }
                                ) {
                                    Text("Accept")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}


// =====================================
// REUSABLE MY STAY INFORMATION
// =====================================

@Composable
private fun StayInfoItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier,

        verticalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = StayMateText12,
            color = MaterialTheme.colorScheme.secondary
        )

        Text(
            text = value,
            style = StayMateSemiBold15,
            color = MaterialTheme.colorScheme.onSurface
        )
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

    Text(
        text = "Managed Listings",
        style = StayMateSemiBold18,
        color = MaterialTheme.colorScheme.onSurface
    )

    Button(
        onClick = onAddListingClick,
        modifier = Modifier.fillMaxWidth(),

        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {

        Text(
            text = "+ Add Listing",
            style = LocalTextStyle.current.stayMateSemiBold()
        )
    }

    val myListings = viewModel.managedRentals

    // EMPTY MANAGED LISTINGS

    if (myListings.isEmpty()) {

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),

            colors = CardDefaults.outlinedCardColors(
                containerColor =
                    MaterialTheme.colorScheme.secondaryContainer
            )
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 32.dp
                    ),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),

                    tint = MaterialTheme.colorScheme.secondary.copy(
                        alpha = 0.7f
                    )
                )

                Text(
                    text = "No Listings Yet",
                    style = StayMateSemiBold18,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "You haven't published any rental listings. " +
                            "Add your first property to start managing " +
                            "rooms and tenants.",

                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary,
                    textAlign = TextAlign.Center
                )
            }
        }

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

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // RENTAL NAME

            Text(
                text = rental.name,
                style = StayMateBold18,
                color = MaterialTheme.colorScheme.onSurface
            )

            // LOCATION + PRICE

            Text(
                text = "📍 ${rental.locationRange}",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            Text(
                text = rental.rentalPrice,
                style = StayMateSemiBold18,
                color = MaterialTheme.colorScheme.primary
            )

            Text(
                text = "Tenant Preference: ${rental.tenantPreference}",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            // RENTAL STATISTICS

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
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

            // EDIT LISTING BUTTON

            OutlinedButton(

                onClick = {
                    onEditListingClick(rental.id)
                },

                enabled = viewModel.canEditRental(rental),

                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    text = "Edit Listing",
                    style = LocalTextStyle.current.stayMateSemiBold()
                )
            }

            // MANAGE ROOMS BUTTON

            DeleteListingSection(
                rental = rental,
                viewModel = viewModel
            )

            Button(

                onClick = {
                    expanded = !expanded
                },

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {

                Text(
                    text = if (expanded) {
                        "Hide Rooms"
                    } else {
                        "Manage Rooms"
                    },

                    style = LocalTextStyle.current.stayMateSemiBold()
                )
            }

            // EXPANDED ROOM MANAGEMENT

            if (expanded) {

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant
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

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),

        color =
            MaterialTheme.colorScheme.surfaceContainerLowest
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 4.dp,
                vertical = 12.dp
            ),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = number,
                style = StayMateBold21,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Text(
                text = label,
                style = StayMateText11,
                color = MaterialTheme.colorScheme.secondary,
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

    Surface(

        color = if (positive) {
            MaterialTheme.colorScheme.tertiaryContainer
        } else {
            MaterialTheme.colorScheme.errorContainer
        },

        shape = RoundedCornerShape(8.dp)
    ) {

        Text(
            text = text,
            style = StayMateSemiBold12,

            color = if (positive) {
                MaterialTheme.colorScheme.tertiary
            } else {
                MaterialTheme.colorScheme.error
            },

            modifier = Modifier.padding(
                horizontal = 9.dp,
                vertical = 5.dp
            )
        )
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

    // ACCEPTED TENANTS
    // Temporary display based on accepted invitations.
    // Occupancy synchronization will be completed separately.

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

    val displayedOccupiedCount = room.occupiedCount

    val displayedAvailableSpots =
        (room.capacity - displayedOccupiedCount)
            .coerceAtLeast(0)

    val displayedIsFull =
        displayedAvailableSpots == 0

    // INVITE TENANT DIALOG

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

                feedbackError =
                    result != "Invitation sent."
            }
        )
    }

    // ROOM CARD UI

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // ROOM HEADER

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = room.name,
                        style = StayMateSemiBold16,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${acceptedTenants.size} accepted · " +
                                "Capacity ${room.capacity}",

                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                StatusPill(
                    text = if (displayedIsFull) {
                        "Capacity Reached"
                    } else {
                        "Room $rentalId".let {
                            "${room.capacity} Capacity"
                        }
                    },

                    positive = !displayedIsFull
                )
            }

            HorizontalDivider()

            // CURRENT TENANTS

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Accepted Tenants",
                    style = StayMateSemiBold14,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = acceptedTenants.size.toString(),
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (acceptedTenants.isEmpty()) {

                Text(
                    text = "No accepted tenants yet.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

            } else {

                acceptedTenants.forEach { tenant ->

                    key(tenant.tenantUid) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "👤 ${tenant.tenantName}",
                                style = StayMateText13,

                                color =
                                    MaterialTheme.colorScheme.onSurface,

                                modifier = Modifier.weight(1f)
                            )

                            // Removal workflow: Phase 8.5

                            TextButton(
                                onClick = {},
                                enabled = false
                            ) {
                                Text("Remove")
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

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

            HorizontalDivider()

            // PENDING INVITATIONS

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween,

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Pending Invitations",
                    style = StayMateSemiBold14,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (roomInvitations.isEmpty()) {

                    Text(
                        text = "None",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            roomInvitations.forEach { invitation ->

                key(invitation.id) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),

                            verticalArrangement =
                                Arrangement.spacedBy(3.dp)
                        ) {

                            Text(
                                text = invitation.tenantName,
                                style = StayMateMedium13,

                                color =
                                    MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = "Pending Approval",
                                style = StayMateText12,

                                color =
                                    MaterialTheme.colorScheme.secondary
                            )
                        }

                        TextButton(

                            enabled =
                                !viewModel.isInvitationBusy,

                            onClick = {

                                viewModel.cancelCloudInvitation(
                                    invitation.id
                                ) { result ->

                                    feedback = result

                                    feedbackError =
                                        result != "Invitation cancelled."
                                }
                            }
                        ) {

                            Text(
                                text = "Cancel",
                                style = StayMateText13
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // INVITE A TENANT

            Text(
                text = "Invite a Tenant",
                style = StayMateSemiBold14,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Select a tenant who has sent an enquiry " +
                        "about this rental listing.",

                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            Button(

                onClick = {
                    feedback = ""
                    showInviteDialog = true
                },

                enabled =
                    !displayedIsFull &&
                            !viewModel.isInvitationBusy &&
                            !viewModel.isInvitationLoading &&
                            viewModel.invitationError.isBlank() &&
                            viewModel.isRentalDataServerConfirmed,

                modifier = Modifier.fillMaxWidth(),

                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        MaterialTheme.colorScheme.primary
                )
            ) {

                Text(
                    text = "Invite a Tenant",
                    style = LocalTextStyle.current.stayMateSemiBold()
                )
            }

            // FEEDBACK

            if (feedback.isNotBlank()) {

                Text(
                    text = feedback,
                    style = StayMateText13,

                    color = if (feedbackError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.tertiary
                    }
                )
            }
        }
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

    val eligibleTenants =
        viewModel.getEligibleTenants(rentalId)

    var selectedConversationId by remember {
        mutableStateOf("")
    }

    var dialogFeedback by remember {
        mutableStateOf("")
    }

    val selectedTenant =
        eligibleTenants.firstOrNull {
            it.id == selectedConversationId
        }

    AlertDialog(

        onDismissRequest = {

            if (!viewModel.isInvitationBusy) {
                onDismiss()
            }
        },

        title = {
            Text("Invite a Tenant")
        },

        text = {

            Column(
                modifier = Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(
                        rememberScrollState()
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Select a tenant who has contacted " +
                            "you about this listing.",

                    style = StayMateText15
                )

                if (eligibleTenants.isEmpty()) {

                    Text(
                        text = "No eligible tenants available. " +
                                "Tenants must send an enquiry first.",

                        style = StayMateText13,

                        color =
                            MaterialTheme.colorScheme.secondary
                    )

                } else {

                    eligibleTenants.forEach { tenant ->

                        key(tenant.id) {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                RadioButton(

                                    selected =
                                        selectedConversationId ==
                                                tenant.id,

                                    enabled =
                                        !viewModel.isInvitationBusy,

                                    onClick = {

                                        selectedConversationId =
                                            tenant.id

                                        dialogFeedback = ""
                                    }
                                )

                                Column(
                                    modifier = Modifier.weight(1f),

                                    verticalArrangement =
                                        Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        text = tenant.tenantName,
                                        style = StayMateSemiBold15
                                    )

                                    Text(
                                        text = tenant.lastMessage,
                                        style = StayMateText13,
                                        maxLines = 2,

                                        overflow =
                                            TextOverflow.Ellipsis,

                                        color =
                                            MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (dialogFeedback.isNotBlank()) {

                    Text(
                        text = dialogFeedback,
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                enabled =
                    selectedTenant != null &&
                            !viewModel.isInvitationBusy,

                onClick = {

                    dialogFeedback = ""

                    viewModel.sendCloudInvitation(
                        rentalId = rentalId,
                        roomId = roomId,

                        conversationId =
                            selectedConversationId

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
                    if (viewModel.isInvitationBusy) {
                        "Sending..."
                    } else {
                        "Send Invitation"
                    }
                )
            }
        },

        dismissButton = {

            TextButton(
                enabled = !viewModel.isInvitationBusy,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )}

    // =====================================
    // TENANT LEAVE REQUEST SECTION
    // =====================================

    @Composable
    private fun CloudLeaveRequestSection(
        viewModel: StayMateViewModel,
        onFeedback: (String) -> Unit
    ) {

        var showDialog by remember(viewModel.userName) {
            mutableStateOf(false)
        }

        var reason by remember(viewModel.userName) {
            mutableStateOf("")
        }

        val pendingRequest =
            viewModel.myPendingCloudLeaveRequest()

        val isBusy =
            viewModel.isLeaveRequestBusy

        if (showDialog) {

            AlertDialog(

                onDismissRequest = {

                    if (!isBusy) {
                        showDialog = false
                    }
                },

                title = {
                    Text("Request to Leave")
                },

                text = {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            "Your house representative must approve " +
                                    "this request before your tenancy ends."
                        )

                        OutlinedTextField(
                            value = reason,

                            onValueChange = {

                                if (it.length <= 500) {
                                    reason = it
                                }
                            },

                            label = {
                                Text("Reason for leaving")
                            },

                            modifier = Modifier.fillMaxWidth(),

                            minLines = 3,

                            enabled = !isBusy,

                            supportingText = {
                                Text("${reason.length}/500")
                            }
                        )
                    }
                },

                confirmButton = {

                    TextButton(

                        enabled =
                            reason.isNotBlank() && !isBusy,

                        onClick = {

                            viewModel.sendCloudLeaveRequest(
                                reason
                            ) { result ->

                                onFeedback(result)

                                if (result == "Leave request sent.") {

                                    showDialog = false
                                    reason = ""
                                }
                            }
                        }
                    ) {

                        Text(
                            if (isBusy) {
                                "Sending..."
                            } else {
                                "Send Request"
                            }
                        )
                    }
                },

                dismissButton = {

                    TextButton(

                        enabled = !isBusy,

                        onClick = {
                            showDialog = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        when {

            viewModel.isLeaveRequestLoading -> {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            viewModel.leaveRequestError.isNotBlank() -> {

                Text(
                    text = viewModel.leaveRequestError,
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.error
                )

                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        viewModel.observeCloudLeaveRequests()
                    }
                ) {
                    Text("Retry")
                }
            }

            pendingRequest != null -> {

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        StatusPill(
                            text = "Leave Request Pending",
                            positive = false
                        )

                        Text(
                            text = pendingRequest.reason,
                            style = StayMateText13
                        )

                        Text(
                            text = "Your tenancy remains active " +
                                    "until the request is approved.",
                            style = StayMateText13,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        OutlinedButton(

                            enabled = !isBusy,

                            onClick = {

                                viewModel.cancelCloudLeaveRequest(
                                    pendingRequest.id,
                                    onFeedback
                                )
                            },

                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cancel Leave Request")
                        }
                    }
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

                    Text(
                        text = "Your previous leave request was rejected.",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedButton(

                    enabled = !isBusy && tenancy != null,

                    onClick = {
                        reason = ""
                        showDialog = true
                    },

                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        text = "Request to Leave",
                        style =
                            LocalTextStyle.current.stayMateSemiBold()
                    )
                }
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

        val requests =
            viewModel.pendingCloudLeaveRequestsForRoom(
                rentalId,
                roomId
            )

        var selectedRequest by remember(
            rentalId,
            roomId,
            viewModel.userName
        ) {
            mutableStateOf<CloudLeaveRequest?>(null)
        }

        val requestToApprove = selectedRequest

        if (requestToApprove != null) {

            AlertDialog(

                onDismissRequest = {

                    if (!viewModel.isLeaveRequestBusy) {
                        selectedRequest = null
                    }
                },

                title = {
                    Text("Approve Leave Request?")
                },

                text = {

                    Text(
                        "${requestToApprove.tenantName} will be " +
                                "removed from this room and one rental " +
                                "spot will become available."
                    )
                },

                confirmButton = {

                    TextButton(

                        enabled = !viewModel.isLeaveRequestBusy,

                        onClick = {

                            viewModel.respondToCloudLeaveRequest(
                                requestToApprove.id,
                                true
                            ) { result ->

                                onFeedback(result)
                                selectedRequest = null
                            }
                        }
                    ) {
                        Text("Approve")
                    }
                },

                dismissButton = {

                    TextButton(

                        enabled = !viewModel.isLeaveRequestBusy,

                        onClick = {
                            selectedRequest = null
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            )
        }

        Text(
            text = "Leave Requests",
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        when {

            viewModel.isLeaveRequestLoading -> {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            viewModel.leaveRequestError.isNotBlank() -> {

                Text(
                    text = viewModel.leaveRequestError,
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.error
                )

                TextButton(
                    enabled = !viewModel.isLeaveRequestBusy,
                    onClick = {
                        viewModel.observeCloudLeaveRequests()
                    }
                ) {
                    Text("Retry")
                }
            }

            requests.isEmpty() -> {

                Text(
                    text = "No pending leave requests.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            else -> {

                requests.forEach { request ->

                    key(request.id) {

                        OutlinedCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(

                                modifier = Modifier.padding(12.dp),

                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = request.tenantName,
                                    style = StayMateSemiBold15
                                )

                                Text(
                                    text = "Reason: ${request.reason}",
                                    style = StayMateText13
                                )

                                StatusPill(
                                    text = "Pending",
                                    positive = false
                                )

                                Row(
                                    horizontalArrangement =
                                        Arrangement.spacedBy(8.dp)
                                ) {

                                    OutlinedButton(

                                        modifier = Modifier.weight(1f),

                                        enabled =
                                            !viewModel.isLeaveRequestBusy,

                                        onClick = {

                                            viewModel.respondToCloudLeaveRequest(
                                                request.id,
                                                false,
                                                onFeedback
                                            )
                                        }
                                    ) {
                                        Text("Reject")
                                    }

                                    Button(

                                        modifier = Modifier.weight(1f),

                                        enabled =
                                            !viewModel.isLeaveRequestBusy,

                                        onClick = {
                                            selectedRequest = request
                                        }
                                    ) {
                                        Text("Approve")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

// =====================================
// DELETE LISTING SECTION
// =====================================

@Composable
private fun DeleteListingSection(
    rental: Rental,
    viewModel: StayMateViewModel
) {

    var showConfirmation by remember(rental.id) {
        mutableStateOf(false)
    }

    var isDeleting by remember(rental.id) {
        mutableStateOf(false)
    }

    var feedback by remember(rental.id) {
        mutableStateOf("")
    }

    OutlinedButton(

        onClick = {

            feedback = ""

            val blockReason =
                viewModel.rentalDeletionBlockReason(rental)

            if (blockReason != null) {

                feedback = blockReason

            } else {

                showConfirmation = true
            }
        },

        enabled = !isDeleting &&
                viewModel.canEditRental(rental),

        modifier = Modifier.fillMaxWidth(),

        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.error
        )

    ) {

        Text(
            text = if (isDeleting) {
                "Deleting..."
            } else {
                "Delete Listing"
            },
            style = LocalTextStyle.current.stayMateSemiBold()
        )
    }

    if (feedback.isNotBlank()) {

        Text(
            text = feedback,
            style = StayMateText13,
            color = if (
                feedback == "Listing deleted successfully."
            ) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )
    }

    if (showConfirmation) {

        AlertDialog(

            onDismissRequest = {
                showConfirmation = false
            },

            title = {
                Text("Delete Listing?")
            },

            text = {

                Text(
                    "Are you sure you want to delete " +
                            "\"${rental.name}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        showConfirmation = false
                        isDeleting = true

                        viewModel.deleteCloudRental(
                            rental.id
                        ) { result ->

                            isDeleting = false
                            feedback = result
                        }
                    }
                ) {

                    Text(
                        text = "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}