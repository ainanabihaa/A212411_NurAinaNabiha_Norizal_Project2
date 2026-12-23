package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder

import androidx.compose.material3.*
import androidx.compose.runtime.Composable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*

// =====================================
// RENTAL DETAIL SCREEN
// =====================================

@Composable
fun RentalDetailScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onChatClick: (Int) -> Unit,
    onLoginClick: () -> Unit,
    onNearbyFacilitiesClick: (Int) -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val availableRental = viewModel.getRental(rentalId)

    val savedRental = viewModel.getSavedRentalModel(rentalId)

    val rental = availableRental ?: savedRental

    val isCachedRental =
        availableRental == null ||
                !viewModel.isRentalDataServerConfirmed

    val currentUid = viewModel.currentUserUid

    val isGuest = currentUid.isNullOrBlank()

    // =====================================
    // RENTAL NOT FOUND
    // =====================================

    if (rental == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensions.ScreenPadding),

            verticalArrangement =
                Arrangement.spacedBy(dimensions.SectionSpacing)
        ) {

            RentalBackButton(
                onBackClick = onBackClick
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),

                horizontalAlignment = Alignment.CenterHorizontally,

                verticalArrangement = Arrangement.Center
            ) {

                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(
                        dimensions.IconButtonSize
                    )
                )

                Spacer(
                    modifier = Modifier.height(dimensions.Space8)
                )

                Text(
                    text = "Rental not found",
                    style = typography.EmptyStateTitle,
                    color = colors.onSurface
                )

                Text(
                    text = "This listing may no longer be available.",
                    style = typography.EmptyStateDescription,
                    color = colors.onSurfaceVariant
                )

                Spacer(
                    modifier = Modifier.height(
                        dimensions.EmptyStateButtonSpacing
                    )
                )

                Button(
                    onClick = onBackClick,

                    shape = shapes.Button,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {

                    Text(
                        text = "Go Back",
                        style = typography.Button
                    )
                }
            }
        }

        return
    }

    // =====================================
    // USER AND RENTAL STATE
    // =====================================

    val isOwnRental =
        !isGuest &&
                !rental.isDemo &&
                rental.ownerUid.isNotBlank() &&
                rental.ownerUid == currentUid

    val isFavorite = viewModel.isFavorite(rental.id)

    val availableSpots = rental.rooms.sumOf {
        it.availableSpots
    }

    val totalOccupants = rental.rooms.sumOf {
        it.occupiedCount
    }

    val totalCapacity = rental.rooms.sumOf {
        it.capacity
    }

    val canOpenNearbyFacilities =
        !isCachedRental &&
                DistanceUtils.isValidLocation(
                    rental.latitude,
                    rental.longitude
                )

    // =====================================
    // MAIN SCREEN
    // =====================================

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = dimensions.ScreenPadding
                )
                .padding(
                    top = dimensions.ScreenTopPadding,
                    bottom = dimensions.ScreenBottomPadding
                ),

            verticalArrangement =
                Arrangement.spacedBy(dimensions.SectionSpacing)
        ) {

            // =====================================
            // BACK BUTTON
            // =====================================

            RentalBackButton(
                onBackClick = onBackClick
            )

            // =====================================
            // CACHED RENTAL WARNING
            // =====================================

            if (isCachedRental) {

                RentalCachedWarning()
            }

            // =====================================
            // PROPERTY IMAGE
            // =====================================

            Image(
                painter = painterResource(
                    id = rental.imageRes
                ),

                contentDescription = rental.name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        dimensions.RentalDetailImageHeight
                    )
                    .clip(shapes.Image),

                contentScale = ContentScale.Crop
            )

            // =====================================
            // PROPERTY MAIN INFORMATION
            // =====================================

            Column(
                modifier = Modifier.fillMaxWidth(),

                verticalArrangement =
                    Arrangement.spacedBy(
                        dimensions.CompactButtonVerticalPadding
                    )
            ) {

                if (isOwnRental) {

                    Surface(
                        shape = shapes.Badge,

                        color = colors.secondaryContainer,

                        border = BorderStroke(
                            dimensions.BorderWidth,
                            colors.outline
                        )
                    ) {

                        Row(
                            modifier = Modifier.padding(
                                horizontal =
                                    dimensions.BadgeHorizontalPadding,

                                vertical =
                                    dimensions.BadgeVerticalPadding
                            ),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.BadgeIconSpacing
                                )
                        ) {

                            Icon(
                                imageVector = Icons.Default.Home,

                                contentDescription = null,

                                tint = colors.onSecondaryContainer,

                                modifier = Modifier.size(
                                    dimensions.SmallIcon
                                )
                            )

                            Text(
                                text = "Your Listing",

                                style = typography.Badge,

                                color = colors.onSecondaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = rental.name,

                    style = typography.RentalTitle,

                    color = colors.onSurface
                )

                RentalLocationRow(
                    icon = Icons.Default.School,
                    text = rental.locationRange,
                    color = colors.onSurface
                )

                viewModel.getDistanceFromUserText(rental)
                    ?.let { distance ->

                        RentalLocationRow(
                            icon = Icons.Default.MyLocation,
                            text = distance,
                            color = colors.primary
                        )
                    }

                RentalDetailPrice(
                    price = rental.rentalPrice
                )
            }

            // =====================================
            // NEARBY FACILITIES
            // =====================================

            OutlinedButton(
                onClick = {
                    onNearbyFacilitiesClick(rental.id)
                },

                enabled = canOpenNearbyFacilities,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = dimensions.ButtonMinHeight
                    ),

                shape = shapes.Button,

                border = BorderStroke(
                    dimensions.BorderWidth,

                    if (canOpenNearbyFacilities) {
                        colors.primary
                    } else {
                        colors.outline
                    }
                ),

                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = colors.surface,
                    contentColor = colors.primary,
                    disabledContentColor = colors.onSurfaceVariant
                ),

                contentPadding = PaddingValues(
                    horizontal =
                        dimensions.ButtonHorizontalPadding,

                    vertical =
                        dimensions.ButtonVerticalPadding
                )
            ) {

                Icon(
                    imageVector = Icons.Default.LocationOn,

                    contentDescription = null,

                    modifier = Modifier.size(
                        dimensions.MediumIcon
                    )
                )

                Spacer(
                    modifier = Modifier.width(
                        dimensions.ButtonIconSpacing
                    )
                )

                Text(
                    text = "Nearby Facilities",

                    style = typography.Button
                )
            }

            if (!canOpenNearbyFacilities) {

                Text(
                    text = if (isCachedRental) {

                        "Nearby facilities require confirmed rental information."

                    } else {

                        "Location information is unavailable."
                    },

                    style = typography.Supporting,

                    color = colors.onSurfaceVariant
                )
            }

            // =====================================
            // ROOM AVAILABILITY SUMMARY
            // =====================================

            RentalAvailabilitySummary(
                availableSpots = availableSpots,
                totalOccupants = totalOccupants,
                totalCapacity = totalCapacity,
                totalRooms = rental.rooms.size
            )

            // =====================================
            // PROPERTY DETAILS
            // =====================================

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        dimensions.HeadingSpacing
                    )
            ) {

                RentalSectionHeading(
                    title = "Property Details"
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    shape = shapes.Card,

                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface,
                        contentColor = colors.onSurface
                    ),

                    border = BorderStroke(
                        dimensions.BorderWidth,
                        colors.outline
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(
                            horizontal = dimensions.CardPadding,
                            vertical = dimensions.Space6
                        )
                    ) {

                        RentalDetailItem(
                            icon = Icons.Default.Bed,
                            label = "Bedrooms",
                            value = rental.bedrooms
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.Bathtub,
                            label = "Bathrooms",
                            value = rental.bathrooms
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.Weekend,
                            label = "Furnishing",
                            value = rental.furnishing
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.Wifi,
                            label = "Wi-Fi",
                            value = rental.wifi
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.AccountBalanceWallet,
                            label = "Deposit",
                            value = rental.deposit
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.People,
                            label = "Tenant Preference",
                            value = rental.tenantPreference
                        )

                        RentalPropertyDivider()

                        RentalDetailItem(
                            icon = Icons.Default.Person,
                            label = "Representative",
                            value = rental.posterName
                        )
                    }
                }
            }

            // =====================================
            // ROOMS AND OCCUPANTS
            // =====================================

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        dimensions.HeadingSpacing
                    )
            ) {

                RentalSectionHeading(
                    title = "Rooms & Occupants"
                )

                if (rental.rooms.isEmpty()) {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),

                        shape = shapes.SmallCard,

                        color = colors.surface,

                        border = BorderStroke(
                            dimensions.BorderWidth,
                            colors.outline
                        )
                    ) {

                        Text(
                            text = "No room information available.",

                            style = typography.Body,

                            color = colors.onSurfaceVariant,

                            modifier = Modifier.padding(
                                dimensions.CardPadding
                            )
                        )
                    }

                } else {

                    rental.rooms.forEach { room ->

                        RentalRoomCard(
                            room = room
                        )
                    }
                }
            }

            // =====================================
            // RENTAL ACTIONS
            // =====================================

            if (isOwnRental) {

                RentalOwnerInformation()

            } else {

                Column(
                    modifier = Modifier.fillMaxWidth(),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            dimensions.Space8
                        )
                ) {

                    // WISHLIST BUTTON

                    OutlinedButton(
                        onClick = {

                            if (isGuest) {

                                onLoginClick()

                            } else {

                                viewModel.toggleFavorite(
                                    rental.id
                                )
                            }
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = dimensions.ButtonMinHeight
                            ),

                        shape = shapes.Button,

                        border = BorderStroke(
                            dimensions.BorderWidth,

                            if (isFavorite) {

                                colors.error

                            } else {

                                colors.primary
                            }
                        ),

                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = colors.surface,

                            contentColor = if (isFavorite) {

                                colors.error

                            } else {

                                colors.primary
                            }
                        ),

                        contentPadding = PaddingValues(
                            horizontal =
                                dimensions.ButtonHorizontalPadding,

                            vertical =
                                dimensions.ButtonVerticalPadding
                        )
                    ) {

                        Icon(
                            imageVector = if (isFavorite) {

                                Icons.Filled.Favorite

                            } else {

                                Icons.Outlined.FavoriteBorder
                            },

                            contentDescription = null,

                            modifier = Modifier.size(
                                dimensions.MediumIcon
                            )
                        )

                        Spacer(
                            modifier = Modifier.width(
                                dimensions.ButtonIconSpacing
                            )
                        )

                        Text(
                            text = if (isFavorite) {

                                "Remove from Wishlist"

                            } else {

                                "Add to Wishlist"
                            },

                            style = typography.Button
                        )
                    }

                    // CHAT REPRESENTATIVE BUTTON

                    Button(
                        onClick = {

                            if (isGuest) {

                                onLoginClick()

                            } else {

                                onChatClick(rental.id)
                            }
                        },

                        enabled = !isCachedRental,

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(
                                min = dimensions.ButtonMinHeight
                            ),

                        shape = shapes.Button,

                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),

                        contentPadding = PaddingValues(
                            horizontal =
                                dimensions.ButtonHorizontalPadding,

                            vertical =
                                dimensions.ButtonVerticalPadding
                        )
                    ) {

                        Icon(
                            imageVector = Icons.Default.Message,

                            contentDescription = null,

                            modifier = Modifier.size(
                                dimensions.MediumIcon
                            )
                        )

                        Spacer(
                            modifier = Modifier.width(
                                dimensions.ButtonIconSpacing
                            )
                        )

                        Text(
                            text = "Chat Representative",

                            style = typography.Button
                        )
                    }

                    if (isGuest) {

                        Text(
                            text = "Log in to save this listing or contact the representative.",

                            style = typography.Supporting,

                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// =====================================
// BACK BUTTON
// =====================================

@Composable
private fun RentalBackButton(
    onBackClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    TextButton(
        onClick = onBackClick,

        contentPadding = PaddingValues(
            horizontal = 0.dp,
            vertical = dimensions.Space4
        ),

        colors = ButtonDefaults.textButtonColors(
            contentColor = colors.primary
        )
    ) {

        Icon(
            imageVector = Icons.Default.ArrowBack,

            contentDescription = null,

            modifier = Modifier.size(
                dimensions.MediumIcon
            )
        )

        Spacer(
            modifier = Modifier.width(
                dimensions.CompactButtonVerticalPadding
            )
        )

        Text(
            text = "Back",

            style = typography.Button
        )
    }
}

// =====================================
// CACHED RENTAL WARNING
// =====================================

@Composable
private fun RentalCachedWarning() {

    val semanticColors = StayMateTheme.colors
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Surface(
        modifier = Modifier.fillMaxWidth(),

        shape = shapes.SmallCard,

        color = semanticColors.warningContainer,

        border = BorderStroke(
            dimensions.BorderWidth,

            semanticColors.warning.copy(
                alpha = 0.4f
            )
        )
    ) {

        Row(
            modifier = Modifier.padding(
                dimensions.CardPadding
            ),

            verticalAlignment = Alignment.Top,

            horizontalArrangement =
                Arrangement.spacedBy(dimensions.Space8)
        ) {

            Icon(
                imageVector = Icons.Default.Info,

                contentDescription = null,

                tint = semanticColors.warning,

                modifier = Modifier.size(
                    dimensions.MediumIcon
                )
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(
                        dimensions.Space4
                    )
            ) {

                Text(
                    text = "Cached Rental Information",

                    style = typography.Body.copy(
                        fontWeight = FontWeight.Bold
                    ),

                    color = semanticColors.warning
                )

                Text(
                    text = "You are viewing cached or unconfirmed information. Rental details and availability may have changed.",

                    style = typography.Supporting,

                    color = semanticColors.warning
                )
            }
        }
    }
}

// =====================================
// LOCATION INFORMATION ROW
// =====================================

@Composable
private fun RentalLocationRow(
    icon: ImageVector,
    text: String,
    color: Color
) {

    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(dimensions.Space6)
    ) {

        Icon(
            imageVector = icon,

            contentDescription = null,

            tint = color,

            modifier = Modifier.size(
                dimensions.InformationIcon
            )
        )

        Text(
            text = text,

            style = typography.BodyMedium,

            color = color
        )
    }
}

// =====================================
// RENTAL PRICE
// =====================================

@Composable
private fun RentalDetailPrice(
    price: String
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val cleanPrice = price.trim()

    val hasMonthlySuffix =
        cleanPrice.endsWith(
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

        horizontalArrangement =
            Arrangement.spacedBy(dimensions.Space4)
    ) {

        Text(
            text = amount,

            style = typography.RentalPrice,

            color = colors.primary
        )

        if (hasMonthlySuffix) {

            Text(
                text = "/month",

                style = typography.Body,

                color = colors.onSurface
            )
        }
    }
}

// =====================================
// SECTION HEADING
// =====================================

@Composable
private fun RentalSectionHeading(
    title: String
) {

    Text(
        text = title,

        style = StayMateTheme.typography.SectionTitle,

        color = MaterialTheme.colorScheme.onSurface
    )
}

// =====================================
// ROOM AVAILABILITY SUMMARY
// =====================================

@Composable
private fun RentalAvailabilitySummary(
    availableSpots: Int,
    totalOccupants: Int,
    totalCapacity: Int,
    totalRooms: Int
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val hasRoomInformation =
        totalRooms > 0 && totalCapacity > 0

    val isAvailable = availableSpots > 0

    val statusColor = when {

        !hasRoomInformation ->
            colors.onSurfaceVariant

        isAvailable ->
            colors.tertiary

        else ->
            colors.error
    }

    val availabilityText = when {

        !hasRoomInformation ->
            "Availability unknown"

        availableSpots == 1 ->
            "1 spot available"

        availableSpots > 1 ->
            "$availableSpots spots available"

        else ->
            "Fully occupied"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = shapes.Card,

        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface
        ),

        border = BorderStroke(
            dimensions.BorderWidth,
            colors.outline
        )
    ) {

        Column(
            modifier = Modifier.padding(
                dimensions.CardPadding
            ),

            verticalArrangement =
                Arrangement.spacedBy(
                    dimensions.CardContentSpacing
                )
        ) {

            Text(
                text = "Room Availability",

                style = typography.SmallTitle,

                color = colors.onSurface
            )

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        dimensions.Space6
                    )
            ) {

                Text(
                    text = availabilityText,

                    style = typography.StatusTitle,

                    color = statusColor,

                    modifier = Modifier.weight(1f)
                )

                Icon(
                    imageVector = when {

                        !hasRoomInformation ->
                            Icons.Default.Info

                        isAvailable ->
                            Icons.Default.CheckCircle

                        else ->
                            Icons.Default.Block
                    },

                    contentDescription = null,

                    tint = statusColor,

                    modifier = Modifier.size(
                        dimensions.LargeIcon
                    )
                )
            }

            if (hasRoomInformation) {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "Occupancy",

                        style = typography.Body,

                        color = colors.onSurfaceVariant
                    )

                    Text(
                        text = "$totalOccupants / $totalCapacity",

                        style = typography.BodySemiBold,

                        color = colors.onSurface
                    )
                }

                RentalOccupancyProgress(
                    occupiedCount = totalOccupants,
                    capacity = totalCapacity
                )

                Text(
                    text = "$totalRooms " +
                            if (totalRooms == 1) {

                                "room · $totalCapacity total capacity"

                            } else {

                                "rooms · $totalCapacity total capacity"
                            },

                    style = typography.Supporting,

                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

// =====================================
// OCCUPANCY PROGRESS BAR
// =====================================

@Composable
private fun RentalOccupancyProgress(
    occupiedCount: Int,
    capacity: Int
) {

    val colors = MaterialTheme.colorScheme
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val progress = if (capacity > 0) {

        (occupiedCount.toFloat() / capacity.toFloat())
            .coerceIn(0f, 1f)

    } else {

        0f
    }

    LinearProgressIndicator(
        progress = { progress },

        modifier = Modifier
            .fillMaxWidth()
            .height(dimensions.ProgressBarHeight)
            .clip(shapes.ProgressBar),

        color = if (progress >= 1f) {

            colors.error

        } else {

            colors.primary
        },

        trackColor = colors.primaryContainer
    )
}

// =====================================
// PROPERTY DETAIL ROW
// =====================================

@Composable
private fun RentalDetailItem(
    icon: ImageVector,
    label: String,
    value: String
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                vertical = dimensions.InformationRowPadding
            ),

        verticalAlignment = Alignment.Top,

        horizontalArrangement =
            Arrangement.spacedBy(dimensions.Space8)
    ) {

        Icon(
            imageVector = icon,

            contentDescription = null,

            tint = colors.primary,

            modifier = Modifier.size(
                dimensions.MediumIcon
            )
        )

        Text(
            text = label,

            style = typography.Body,

            color = colors.onSurfaceVariant,

            modifier = Modifier.weight(1f)
        )

        Text(
            text = value,

            style = typography.BodySemiBold,

            color = colors.onSurface,

            modifier = Modifier.weight(1f)
        )
    }
}

// =====================================
// PROPERTY DETAIL DIVIDER
// =====================================

@Composable
private fun RentalPropertyDivider() {

    HorizontalDivider(
        thickness = StayMateTheme.dimensions.DividerThickness,

        color = MaterialTheme.colorScheme.outline
    )
}

// =====================================
// INDIVIDUAL ROOM CARD
// =====================================

@Composable
private fun RentalRoomCard(
    room: Room
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    val isFull = room.isFull

    val statusColor = if (isFull) {

        colors.error

    } else {

        colors.tertiary
    }

    val statusBackground = if (isFull) {

        colors.errorContainer

    } else {

        colors.tertiaryContainer
    }

    val badgeContentColor = if (isFull) {

        colors.onErrorContainer

    } else {

        colors.onTertiaryContainer
    }

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = shapes.Card,

        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface
        ),

        border = BorderStroke(
            dimensions.BorderWidth,
            colors.outline
        )
    ) {

        Column(
            modifier = Modifier.padding(
                dimensions.CardPadding
            ),

            verticalArrangement =
                Arrangement.spacedBy(
                    dimensions.CardContentSpacing
                )
        ) {

            // ROOM NAME AND STATUS

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        dimensions.Space8
                    )
            ) {

                Icon(
                    imageVector = Icons.Default.Bed,

                    contentDescription = null,

                    tint = colors.primary,

                    modifier = Modifier.size(
                        dimensions.MediumIcon
                    )
                )

                Text(
                    text = room.name,

                    style = typography.SmallTitle.copy(
                        fontWeight = FontWeight.Bold
                    ),

                    color = colors.onSurface,

                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = shapes.Badge,

                    color = statusBackground,

                    border = BorderStroke(
                        dimensions.BorderWidth,

                        badgeContentColor.copy(
                            alpha = 0.35f
                        )
                    )
                ) {

                    Text(
                        text = if (isFull) {

                            "Full"

                        } else {

                            "Available"
                        },

                        style = typography.Badge,

                        color = badgeContentColor,

                        modifier = Modifier.padding(
                            horizontal =
                                dimensions.BadgeHorizontalPadding,

                            vertical =
                                dimensions.BadgeVerticalPadding
                        )
                    )
                }
            }

            // OCCUPANCY AND AVAILABLE SPOTS

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        dimensions.Space8
                    )
            ) {

                Text(
                    text = "Occupancy: ${room.occupiedCount}/${room.capacity}",

                    style = typography.Supporting,

                    color = colors.onSurface,

                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = when {

                        room.availableSpots == 0 ->
                            "Fully occupied"

                        room.availableSpots == 1 ->
                            "1 spot available"

                        else ->
                            "${room.availableSpots} spots available"
                    },

                    style = typography.SupportingSemiBold,

                    color = statusColor
                )
            }

            // OCCUPANCY PROGRESS

            RentalOccupancyProgress(
                occupiedCount = room.occupiedCount,
                capacity = room.capacity
            )

            // OCCUPANT INFORMATION
            // Public rental details only show counts.

            Row(
                verticalAlignment = Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        dimensions.CompactButtonVerticalPadding
                    )
            ) {

                Icon(
                    imageVector = Icons.Default.People,

                    contentDescription = null,

                    tint = colors.onSurfaceVariant,

                    modifier = Modifier.size(
                        dimensions.InformationIcon
                    )
                )

                Text(
                    text = when {

                        room.occupiedCount == 0 ->
                            "No current occupants"

                        room.occupiedCount == 1 ->
                            "1 current occupant"

                        else ->
                            "${room.occupiedCount} current occupants"
                    },

                    style = typography.Supporting,

                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

// =====================================
// OWNER INFORMATION
// =====================================

@Composable
private fun RentalOwnerInformation() {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Surface(
        modifier = Modifier.fillMaxWidth(),

        shape = shapes.Card,

        color = colors.secondaryContainer,

        border = BorderStroke(
            dimensions.BorderWidth,
            colors.outline
        )
    ) {

        Row(
            modifier = Modifier.padding(
                dimensions.CardPadding
            ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(
                    dimensions.Space10
                )
        ) {

            Icon(
                imageVector = Icons.Default.Home,

                contentDescription = null,

                tint = colors.onSecondaryContainer,

                modifier = Modifier.size(
                    dimensions.ExtraLargeIcon
                )
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(
                        dimensions.InformationSpacing
                    )
            ) {

                Text(
                    text = "Your Listing",

                    style = typography.SmallTitle.copy(
                        fontWeight = FontWeight.Bold
                    ),

                    color = colors.onSurface
                )

                Text(
                    text = "You can manage this property in My Rental.",

                    style = typography.Body,

                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}