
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
import androidx.compose.material3.LocalTextStyle
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateSemiBold
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText11
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateMedium13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold14
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold16
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold21
import com.example.a212411_nurainanabiha_norizal_Project2.data.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel


// =====================================
// MY RENTAL MAIN SCREEN
// =====================================

@Composable
fun MyRentalScreen(
    viewModel: StayMateViewModel,
    onAddListingClick: () -> Unit,
    onLoginClick: () -> Unit
) {
    var selectedTab by rememberSaveable {
        mutableIntStateOf(1)
    }

    var responseFeedback by remember {
        mutableStateOf("")
    }

    var dismissedPopupIds by remember(viewModel.userName) {
        mutableStateOf(setOf<Int>())
    }

    val pending =
        viewModel.pendingInvitationsForCurrentStudent()

    val popupInvitation = pending.firstOrNull {
        it.id !in dismissedPopupIds
    }

    // INCOMING INVITATION POPUP

    if (
        viewModel.userName != "Guest" &&
        popupInvitation != null
    ) {
        val rental =
            viewModel.getRental(popupInvitation.rentalId)

        val room = rental?.rooms?.find {
            it.id == popupInvitation.roomId
        }

        AlertDialog(
            onDismissRequest = {
                dismissedPopupIds =
                    dismissedPopupIds + popupInvitation.id
            },
            title = {
                Text("Rental Invitation")
            },
            text = {
                Text(
                    "${popupInvitation.senderUsername} invited you to " +
                            "${rental?.name ?: "a rental"}, " +
                            "${room?.name ?: "a room"}. " +
                            "Would you like to accept? " +
                            "You can only have one active My Stay."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        responseFeedback =
                            viewModel.respondToInvitation(
                                popupInvitation.id,
                                true
                            )

                        dismissedPopupIds =
                            dismissedPopupIds + popupInvitation.id

                        selectedTab = 0
                    }
                ) {
                    Text("Accept")
                }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = {
                            responseFeedback =
                                viewModel.respondToInvitation(
                                    popupInvitation.id,
                                    false
                                )

                            dismissedPopupIds =
                                dismissedPopupIds + popupInvitation.id

                            selectedTab = 0
                        }
                    ) {
                        Text("Decline")
                    }

                    TextButton(
                        onClick = {
                            dismissedPopupIds =
                                dismissedPopupIds + popupInvitation.id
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

        } else if (selectedTab == 0) {

            MyStaySection(
                viewModel = viewModel,
                onFeedback = {
                    responseFeedback = it
                }
            )

        } else {

            ManagedListingsSection(
                viewModel = viewModel,
                onAddListingClick = onAddListingClick
            )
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

    val pendingLeaveRequest =
        viewModel.getMyPendingLeaveRequest()

    var showLeaveConfirmation by remember(viewModel.userName) {
        mutableStateOf(false)
    }

    // REQUEST TO LEAVE CONFIRMATION

    if (
        showLeaveConfirmation &&
        activeStay != null
    ) {
        AlertDialog(
            onDismissRequest = {
                showLeaveConfirmation = false
            },
            title = {
                Text("Request to Leave?")
            },
            text = {
                Text(
                    "Send a request to leave " +
                            "${activeStay.first.name}, " +
                            "${activeStay.second.name}? " +
                            "You will remain an occupant until " +
                            "the house representative approves."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val error =
                            viewModel.requestToLeave()

                        onFeedback(
                            error ?: "Leave request submitted. " +
                            "Awaiting owner approval."
                        )

                        showLeaveConfirmation = false
                    }
                ) {
                    Text("Send Request")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLeaveConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // MY STAY HEADING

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
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 30.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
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
                    text = "No Active Stay Yet",
                    style = StayMateSemiBold18,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "You haven't joined a rental yet. " +
                            "Once a house representative invites you " +
                            "and you accept, your stay will appear here.",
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

        val roommates = room.occupantUsernames.filterNot {
            it.equals(
                viewModel.userName,
                ignoreCase = true
            )
        }

        val roommateText =
            if (roommates.isEmpty()) {
                "None"
            } else {
                roommates.joinToString()
            }

        val hasPendingRequest =
            pendingLeaveRequest != null &&
                    pendingLeaveRequest.rentalId == rental.id &&
                    pendingLeaveRequest.roomId == room.id

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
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
                    verticalAlignment = Alignment.CenterVertically,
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

                // ROOM + OCCUPANCY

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
                        label = "Occupancy",
                        value = "${room.occupiedCount}/${room.capacity}",
                        modifier = Modifier.weight(1f)
                    )
                }

                // ROOMMATES + REPRESENTATIVE

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(16.dp)
                ) {

                    StayInfoItem(
                        label = "Roommates",
                        value = roommateText,
                        modifier = Modifier.weight(1f)
                    )

                    StayInfoItem(
                        label = "House Representative",
                        value = rental.posterName,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline
                )

                // REQUEST TO LEAVE

                if (hasPendingRequest) {

                    Text(
                        text = "Leave Request: Pending Approval",
                        style = StayMateSemiBold14,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Text(
                        text = "You are still assigned to this room " +
                                "until your request is approved.",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    OutlinedButton(
                        onClick = {
                            val cancelled =
                                viewModel.cancelLeaveRequest(
                                    pendingLeaveRequest!!.id
                                )

                            onFeedback(
                                if (cancelled) {
                                    "Leave request cancelled."
                                } else {
                                    "Unable to cancel leave request."
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Cancel Leave Request")
                    }

                } else {

                    OutlinedButton(
                        onClick = {
                            showLeaveConfirmation = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Request to Leave",
                            style = LocalTextStyle.current.stayMateSemiBold()
                        )
                    }
                }
            }
        }
    }

    // LEAVE REQUEST HISTORY

    val recentLeaveRequests =
        viewModel.getMyLeaveRequests().take(3)

    if (recentLeaveRequests.isNotEmpty()) {

        HorizontalDivider()

        Text(
            text = "Leave Request History",
            style = StayMateSemiBold16,
            color = MaterialTheme.colorScheme.onSurface
        )

        recentLeaveRequests.forEach { request ->

            val rentalName =
                viewModel.getRental(request.rentalId)?.name
                    ?: "Rental"

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = rentalName,
                        style = LocalTextStyle.current.stayMateSemiBold()
                    )

                    Text(
                        text = "Status: " +
                                request.status.name
                                    .lowercase()
                                    .replaceFirstChar {
                                        it.uppercase()
                                    },
                        style = StayMateText15,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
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

    val pending =
        viewModel.pendingInvitationsForCurrentStudent()

    if (pending.isEmpty()) {

        Text(
            text = "No pending invitations.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

    } else {

        pending.forEach { invitation ->

            val rental =
                viewModel.getRental(invitation.rentalId)

            val room = rental?.rooms?.find {
                it.id == invitation.roomId
            }

            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "${rental?.name ?: "Rental"} — " +
                                "${room?.name ?: "Room"}",
                        style = LocalTextStyle.current.stayMateSemiBold()
                    )

                    Text(
                        text = "Invited by ${invitation.senderUsername} " +
                                "· Pending approval",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Row(
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        OutlinedButton(
                            onClick = {
                                onFeedback(
                                    viewModel.respondToInvitation(
                                        invitation.id,
                                        false
                                    )
                                )
                            }
                        ) {
                            Text("Decline")
                        }

                        Button(
                            onClick = {
                                onFeedback(
                                    viewModel.respondToInvitation(
                                        invitation.id,
                                        true
                                    )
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
        verticalArrangement = Arrangement.spacedBy(4.dp)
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
    onAddListingClick: () -> Unit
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

    val myListings = viewModel.rentals.filter {
        it.posterName.equals(
            viewModel.userName,
            ignoreCase = true
        )
    }

    // EMPTY MANAGED LISTINGS

    if (myListings.isEmpty()) {

        OutlinedCard(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.outlinedCardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 32.dp
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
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

        // OWNER'S RENTAL CARDS

        myListings.forEach { rental ->

            key(rental.id) {
                ManagedRentalCard(
                    rental = rental,
                    viewModel = viewModel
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
    viewModel: StayMateViewModel
) {
    var expanded by rememberSaveable(rental.id) {
        mutableStateOf(false)
    }

    val totalRooms = rental.rooms.size

    val totalOccupants = rental.rooms.sumOf {
        it.occupiedCount
    }

    val availableSpots = rental.rooms.sumOf {
        it.availableSpots
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // RENTAL NAME + STATUS

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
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
                    text = if (availableSpots > 0) {
                        "Available"
                    } else {
                        "Full"
                    },
                    positive = availableSpots > 0
                )
            }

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
                    number = totalOccupants.toString(),
                    label = "Occupants",
                    modifier = Modifier.weight(1f)
                )

                RentalStatBox(
                    number = availableSpots.toString(),
                    label = "Available",
                    modifier = Modifier.weight(1f)
                )
            }

            // MANAGE ROOMS BUTTON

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
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {

        Column(
            modifier = Modifier.padding(
                horizontal = 4.dp,
                vertical = 12.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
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
    var inviteUsername by rememberSaveable(
        rentalId,
        room.id
    ) {
        mutableStateOf("")
    }

    var showInvitationConfirmation by remember {
        mutableStateOf(false)
    }

    var feedback by remember {
        mutableStateOf("")
    }

    var feedbackError by remember {
        mutableStateOf(false)
    }

    // LEAVE REQUEST STATE

    var selectedLeaveRequestId by remember {
        mutableStateOf<Int?>(null)
    }

    var approvingLeaveRequest by remember {
        mutableStateOf(false)
    }

    // REMOVE OCCUPANT STATE

    var selectedOccupantToRemove by remember {
        mutableStateOf<String?>(null)
    }

    // APPROVE / REJECT LEAVE REQUEST

    if (selectedLeaveRequestId != null) {

        val requestId = selectedLeaveRequestId!!

        val request =
            viewModel.getOwnerLeaveRequests(rentalId)
                .find {
                    it.id == requestId
                }

        AlertDialog(
            onDismissRequest = {
                selectedLeaveRequestId = null
            },
            title = {
                Text(
                    if (approvingLeaveRequest) {
                        "Approve Leave Request?"
                    } else {
                        "Reject Leave Request?"
                    }
                )
            },
            text = {
                Text(
                    if (approvingLeaveRequest) {
                        "Remove " +
                                "${request?.tenantUsername ?: "this student"} " +
                                "from ${room.name}? " +
                                "This will free a spot."
                    } else {
                        "Reject the request from " +
                                "${request?.tenantUsername ?: "this student"}? " +
                                "They will remain assigned to this room."
                    }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        feedback =
                            viewModel.respondToLeaveRequest(
                                requestId,
                                approvingLeaveRequest
                            )

                        feedbackError =
                            feedback.startsWith("Unable") ||
                                    feedback.startsWith("Only") ||
                                    feedback.startsWith("This request") ||
                                    feedback.startsWith("Leave request not found") ||
                                    feedback.startsWith("Rental not found")

                        selectedLeaveRequestId = null
                    }
                ) {
                    Text(
                        if (approvingLeaveRequest) {
                            "Approve"
                        } else {
                            "Reject"
                        }
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedLeaveRequestId = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // REMOVE OCCUPANT CONFIRMATION

    if (selectedOccupantToRemove != null) {

        val occupant = selectedOccupantToRemove!!

        AlertDialog(
            onDismissRequest = {
                selectedOccupantToRemove = null
            },
            title = {
                Text("Remove Occupant?")
            },
            text = {
                Text(
                    "Remove $occupant from ${room.name}? " +
                            "Their active My Stay will become empty."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        val success =
                            viewModel.removeOccupant(
                                rentalId,
                                room.id,
                                occupant
                            )

                        feedbackError = !success

                        feedback = if (success) {
                            "$occupant removed. " +
                                    "Their My Stay is now empty."
                        } else {
                            "Unable to remove occupant."
                        }

                        selectedOccupantToRemove = null
                    }
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        selectedOccupantToRemove = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // SEND INVITATION CONFIRMATION

    if (showInvitationConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showInvitationConfirmation = false
            },
            title = {
                Text("Send Tenant Invitation?")
            },
            text = {
                Text(
                    "Invite ${inviteUsername.trim()} " +
                            "to ${room.name}? " +
                            "The student will only become an " +
                            "occupant after accepting."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        val error =
                            viewModel.sendTenantInvitation(
                                rentalId,
                                room.id,
                                inviteUsername
                            )

                        feedbackError = error != null

                        feedback = error
                            ?: "Invitation sent. " +
                                    "Waiting for tenant approval."

                        if (error == null) {
                            inviteUsername = ""
                        }

                        showInvitationConfirmation = false
                    }
                ) {
                    Text("Send Invitation")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showInvitationConfirmation = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    // ROOM CARD UI

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            // ROOM HEADER + AVAILABILITY

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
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
                        text = "${room.occupiedCount} of " +
                                "${room.capacity} occupied",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                StatusPill(
                    text = when {
                        room.isFull -> "Full"

                        room.availableSpots == 1 ->
                            "1 Spot Left"

                        else ->
                            "${room.availableSpots} Spots Left"
                    },
                    positive = !room.isFull
                )
            }

            HorizontalDivider()

            // CURRENT OCCUPANTS

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Current Occupants",
                    style = StayMateSemiBold14,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "${room.occupiedCount}",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            if (room.occupantUsernames.isEmpty()) {

                Text(
                    text = "No occupants assigned.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

            } else {

                room.occupantUsernames.forEach { occupant ->

                    key(occupant) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "👤 $occupant",
                                style = StayMateText13,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            TextButton(
                                onClick = {
                                    selectedOccupantToRemove = occupant
                                },
                                contentPadding = PaddingValues(
                                    horizontal = 4.dp,
                                    vertical = 0.dp
                                )
                            ) {
                                Text(
                                    text = "Remove",
                                    style = StayMateText13,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // LEAVE REQUESTS

            val leaveRequestsForRoom =
                viewModel.getOwnerLeaveRequests(rentalId)
                    .filter {
                        it.roomId == room.id
                    }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Leave Requests",
                    style = StayMateSemiBold14,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (leaveRequestsForRoom.isEmpty()) {

                    Text(
                        text = "None",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            // Only show request details when they exist.

            leaveRequestsForRoom.forEach { request ->

                key(request.id) {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = request.tenantUsername,
                                style = StayMateMedium13,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = request.status.name
                                    .lowercase()
                                    .replaceFirstChar {
                                        it.uppercase()
                                    },
                                style = StayMateText12,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        if (
                            request.status ==
                            LeaveRequestStatus.PENDING
                        ) {

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                OutlinedButton(
                                    onClick = {
                                        approvingLeaveRequest = false
                                        selectedLeaveRequestId =
                                            request.id
                                    }
                                ) {
                                    Text("Reject")
                                }

                                Button(
                                    onClick = {
                                        approvingLeaveRequest = true
                                        selectedLeaveRequestId =
                                            request.id
                                    },
                                    colors =
                                        ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.primary
                                        )
                                ) {
                                    Text("Approve")
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // PENDING INVITATIONS

            val roomInvitations =
                viewModel.pendingInvitationsForRoom(
                    rentalId,
                    room.id
                )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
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

            // Only show invitation details if pending.

            roomInvitations.forEach { invitation ->

                key(invitation.id) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement =
                                Arrangement.spacedBy(3.dp)
                        ) {

                            Text(
                                text = invitation.recipientUsername,
                                style = StayMateMedium13,
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Text(
                                text = "Pending Approval",
                                style = StayMateText12,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        TextButton(
                            onClick = {

                                val cancelled =
                                    viewModel.cancelInvitation(
                                        invitation.id
                                    )

                                feedbackError = !cancelled

                                feedback =
                                    if (cancelled) {
                                        "Invitation cancelled."
                                    } else {
                                        "Unable to cancel invitation."
                                    }
                            }
                        ) {
                            Text(
                                text = "Cancel",
                                style = StayMateText13,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // INVITE A STUDENT

            Text(
                text = "Invite a Student",
                style = StayMateSemiBold14,
                color = MaterialTheme.colorScheme.onSurface
            )

            OutlinedTextField(
                value = inviteUsername,
                onValueChange = {
                    inviteUsername = it
                    feedback = ""
                },
                label = {
                    Text("Student username")
                },
                placeholder = {
                    Text("e.g. Nurin")
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = !room.isFull
            )

            Button(
                onClick = {
                    showInvitationConfirmation = true
                },
                enabled =
                    !room.isFull &&
                            inviteUsername.isNotBlank(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "Send Invitation",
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
