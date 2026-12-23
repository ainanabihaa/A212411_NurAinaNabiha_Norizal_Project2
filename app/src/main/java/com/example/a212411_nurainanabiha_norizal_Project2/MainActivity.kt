package com.example.a212411_nurainanabiha_norizal_Project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.navigation.StayMateNavigation
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.screens.LocationControls

// =====================================
// MAIN ACTIVITY
// =====================================

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            A212411_NurAinaNabiha_Norizal_Project2Theme {

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    StayMateNavigation()
                }
            }
        }
    }
}

// =====================================
// HOME SCREEN
// =====================================

@Composable
fun HomeScreen(
    viewModel: StayMateViewModel,
    onLoginClick: () -> Unit = {},
    onRentalClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier,
    onNearbyRentalsClick: () -> Unit = {}
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = dimensions.ScreenPadding),

        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        Spacer(
            modifier = Modifier.height(dimensions.Space8)
        )

        // APPLICATION TITLE

        Text(
            text = "StayMate",
            style = StayMateExtraBold22.copy(
                fontSize = 26.sp
            ),
            color = colors.primary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        // PERSONALISED GREETING

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = dimensions.Space4),

            horizontalArrangement =
                Arrangement.spacedBy(5.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Welcome,",
                style = typography.Welcome,
                color = colors.onSurface
            )

            Text(
                text = viewModel.currentUserProfile
                    ?.username ?: "Guest",

                style = typography.Username,

                color = if (
                    viewModel.userName != "Guest"
                ) {
                    colors.primary
                } else {
                    colors.onSurface
                },

                maxLines = 1,
                overflow = TextOverflow.Ellipsis,

                modifier = Modifier.weight(
                    weight = 1f,
                    fill = false
                )
            )
        }

        // SEARCH AND LOCATION CONTROLS

        Column(
            modifier = Modifier.fillMaxWidth(),

            verticalArrangement =
                Arrangement.spacedBy(dimensions.Space12)
        ) {

            SearchBar(
                query = searchQuery,
                onQueryChange = {
                    searchQuery = it
                }
            )

            LocationControls(
                viewModel = viewModel,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = onNearbyRentalsClick,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(
                        min = dimensions.ButtonMinHeight
                    ),

                shape = shapes.RentalCard,

                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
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
                        dimensions.Space8
                    )
                )

                Text(
                    text = "Nearby Rentals",
                    style = typography.Button
                )
            }
        }

        // RENTAL LISTING HEADING

        Column(
            modifier = Modifier.fillMaxWidth(),

            verticalArrangement =
                Arrangement.spacedBy(dimensions.Space4)
        ) {

            Text(
                text = if (searchQuery.isBlank()) {
                    "Explore Places to Stay"
                } else {
                    "Search Results"
                },

                style = StayMateBold21.copy(
                    fontWeight = FontWeight.SemiBold
                ),

                color = colors.onSurface
            )

            Text(
                text = if (searchQuery.isBlank()) {
                    "Find a place that feels like home."
                } else {
                    "Showing rentals matching your search."
                },

                style = typography.Supporting,
                color = colors.onSurfaceVariant
            )
        }

        // RENTAL LISTINGS

        RInfo(
            viewModel = viewModel,
            searchQuery = searchQuery,
            onLoginClick = onLoginClick,
            onRentalClick = onRentalClick
        )

        Spacer(
            modifier = Modifier.height(
                dimensions.ScreenBottomPadding
            )
        )
    }
}

// =====================================
// SEARCH BAR
// =====================================

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography

    OutlinedTextField(
        value = query,

        onValueChange = onQueryChange,

        placeholder = {

            Text(
                text = "Search rentals...",
                style = typography.Body,
                color = colors.onSurfaceVariant
            )
        },

        leadingIcon = {

            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = colors.primary
            )
        },

        trailingIcon = {

            if (query.isNotEmpty()) {

                IconButton(
                    onClick = {
                        onQueryChange("")
                    }
                ) {

                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = colors.onSurfaceVariant
                    )
                }
            }
        },

        modifier = Modifier.fillMaxWidth(),

        shape = StayMateTheme.shapes.RentalCard,

        singleLine = true,

        textStyle = typography.Body,

        colors = OutlinedTextFieldDefaults.colors(

            focusedTextColor = colors.onSurface,
            unfocusedTextColor = colors.onSurface,

            focusedBorderColor = colors.primary,
            unfocusedBorderColor = colors.outline,

            focusedContainerColor = colors.surface,
            unfocusedContainerColor = colors.surface,

            cursorColor = colors.primary
        )
    )
}

// =====================================
// RENTAL CARD
// =====================================

@Composable
fun RentalInfo(
    rental: Rental,
    viewModel: StayMateViewModel,
    onLoginClick: () -> Unit = {},
    onRentalClick: (Int) -> Unit = {}
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    var showLoginDialog by remember {
        mutableStateOf(false)
    }

    val isFavorite = viewModel.isFavorite(rental.id)

    var expanded by rememberSaveable(rental.id) {
        mutableStateOf(false)
    }

    var isBouncing by remember {
        mutableStateOf(false)
    }

    val availableSpots = rental.rooms.sumOf {
        it.availableSpots
    }

    val heartScale by animateFloatAsState(
        targetValue = if (isBouncing) 1.3f else 1f,

        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),

        label = "HeartBounce"
    )

    LaunchedEffect(isBouncing) {
        if (isBouncing) {
            kotlinx.coroutines.delay(120)
            isBouncing = false
        }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onRentalClick(rental.id)
            },

        shape = shapes.RentalCard,

        colors = CardDefaults.cardColors(
            containerColor = colors.surface,
            contentColor = colors.onSurface
        ),

        border = BorderStroke(
            dimensions.BorderWidth,
            colors.outline
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column {

            Image(
                painter = painterResource(rental.imageRes),
                contentDescription = rental.name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(
                        dimensions.RentalCardImageHeight
                    ),

                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier.padding(
                    start = dimensions.CardPadding,
                    end = dimensions.CardPadding,
                    top = dimensions.CompactCardVerticalPadding,
                    bottom = dimensions.CompactCardVerticalPadding
                ),

                verticalArrangement = Arrangement.spacedBy(
                    dimensions.CompactCardSpacing
                )
            ) {

                // RENTAL NAME AND WISHLIST

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = rental.name,
                        style = typography.CardTitle,
                        color = colors.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {

                            if (viewModel.userName == "Guest") {

                                showLoginDialog = true

                            } else {

                                viewModel.toggleFavorite(
                                    rental.id
                                )

                                isBouncing = true
                            }
                        },

                        modifier = Modifier.size(
                            dimensions.IconButtonSize
                        )
                    ) {

                        Icon(
                            imageVector = if (isFavorite) {
                                Icons.Filled.Favorite
                            } else {
                                Icons.Outlined.FavoriteBorder
                            },

                            contentDescription = if (isFavorite) {
                                "Remove from wishlist"
                            } else {
                                "Add to wishlist"
                            },

                            tint = if (isFavorite) {
                                colors.error
                            } else {
                                colors.primary
                            },

                            modifier = Modifier
                                .size(23.dp)
                                .scale(heartScale)
                        )
                    }
                }

                // DISTANCE INFORMATION

                Column(
                    verticalArrangement = Arrangement.spacedBy(
                        dimensions.InformationSpacing
                    )
                ) {

                    RentalInformationRow(
                        icon = Icons.Default.School,
                        text = rental.locationRange,
                        color = colors.onSurface
                    )

                    viewModel.getDistanceFromUserText(rental)
                        ?.let { distance ->

                            RentalInformationRow(
                                icon = Icons.Default.MyLocation,
                                text = distance,
                                color = colors.primary,
                                emphasized = true
                            )
                        }
                }

                // RENTAL PRICE

                RentalPriceText(
                    price = rental.rentalPrice
                )

                // POSTER AND AVAILABILITY

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(dimensions.Space6),

                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Row(
                        modifier = Modifier.weight(1f),

                        verticalAlignment = Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(dimensions.Space4)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = colors.onSurfaceVariant,

                            modifier = Modifier.size(
                                dimensions.InformationIcon
                            )
                        )

                        Text(
                            text = rental.posterName,
                            style = typography.PriceSuffix,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    RentalAvailabilityBadge(
                        availableSpots = availableSpots
                    )
                }

                HorizontalDivider(
                    modifier = Modifier.padding(
                        top = dimensions.Space2
                    ),

                    color = colors.outline
                )

                // EXPAND AND COLLAPSE

                RentalItemButton(
                    expanded = expanded,

                    onClick = {
                        expanded = !expanded
                    }
                )

                AnimatedVisibility(
                    visible = expanded,

                    enter = expandVertically() + fadeIn(),

                    exit = shrinkVertically() + fadeOut()
                ) {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(dimensions.Space8)
                    ) {

                        HorizontalDivider(
                            color = colors.outline
                        )

                        RentalDetails(
                            rental = rental
                        )

                        Button(
                            onClick = {
                                onRentalClick(rental.id)
                            },

                            modifier = Modifier.fillMaxWidth(),

                            shape = shapes.Button,

                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            )
                        ) {

                            Text(
                                text = "Open Listing",
                                style = typography.Button
                            )

                            Spacer(
                                modifier = Modifier.width(
                                    dimensions.ButtonIconSpacing
                                )
                            )

                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // LOGIN REQUIRED DIALOG

    if (showLoginDialog) {

        AlertDialog(

            onDismissRequest = {
                showLoginDialog = false
            },

            shape = shapes.Dialog,

            icon = {

                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = colors.primary
                )
            },

            title = {

                Text(
                    text = "Login Required",
                    style = typography.SectionTitle
                )
            },

            text = {

                Text(
                    text = "Please log in to add this rental to your wishlist.",
                    style = typography.Body
                )
            },

            confirmButton = {

                Button(
                    onClick = {
                        showLoginDialog = false
                        onLoginClick()
                    },

                    shape = shapes.Button,

                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary
                    )
                ) {

                    Text(
                        text = "Go to Login",
                        style = typography.Button
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLoginDialog = false
                    }
                ) {

                    Text(
                        text = "Not Now",
                        style = typography.Button
                    )
                }
            }
        )
    }
}

// =====================================
// REUSABLE RENTAL INFORMATION ROW
// =====================================

@Composable
private fun RentalInformationRow(
    icon: ImageVector,
    text: String,
    color: Color,
    emphasized: Boolean = false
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

            style = if (emphasized) {
                typography.UserDistance
            } else {
                typography.Distance
            },

            color = color
        )
    }
}

// =====================================
// RENTAL PRICE
// =====================================

@Composable
private fun RentalPriceText(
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

        horizontalArrangement =
            Arrangement.spacedBy(dimensions.Space4)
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
                color = colors.onSurface
            )
        }
    }
}

// =====================================
// RENTAL AVAILABILITY BADGE
// =====================================

@Composable
private fun RentalAvailabilityBadge(
    availableSpots: Int
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val isAvailable = availableSpots > 0

    val availabilityText = when {

        availableSpots == 1 ->
            "1 spot available"

        availableSpots > 1 ->
            "$availableSpots spots available"

        else ->
            "Fully occupied"
    }

    val badgeColor = if (isAvailable) {

        colors.onTertiaryContainer

    } else {

        colors.onErrorContainer
    }

    Surface(

        shape = StayMateTheme.shapes.Badge,

        color = if (isAvailable) {

            colors.tertiaryContainer

        } else {

            colors.errorContainer
        },

        border = BorderStroke(
            dimensions.BorderWidth,
            badgeColor.copy(alpha = 0.4f)
        )
    ) {

        Row(
            modifier = Modifier.padding(
                horizontal = 7.dp,
                vertical = dimensions.BadgeVerticalPadding
            ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(
                dimensions.BadgeIconSpacing
            )
        ) {

            Icon(
                imageVector = if (isAvailable) {

                    Icons.Default.CheckCircle

                } else {

                    Icons.Default.Block
                },

                contentDescription = null,
                tint = badgeColor,

                modifier = Modifier.size(
                    dimensions.SmallIcon
                )
            )

            Text(
                text = availabilityText,
                style = typography.Badge,
                color = badgeColor
            )
        }
    }
}

// =====================================
// EXPANDABLE RENTAL DETAILS
// =====================================

@Composable
fun RentalDetails(
    rental: Rental
) {

    val colors = MaterialTheme.colorScheme
    val dimensions = StayMateTheme.dimensions

    Column(
        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(dimensions.Space12)
    ) {

        Text(
            text = stringResource(R.string.details),

            style = MaterialTheme.typography
                .titleMedium.stayMateSemiBold(),

            color = colors.onSurface
        )

        // BEDROOMS AND BATHROOMS

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(dimensions.Space10)
        ) {

            DetailItem(
                icon = Icons.Default.Bed,
                label = stringResource(R.string.bedrooms),
                value = rental.bedrooms,
                modifier = Modifier.weight(1f)
            )

            DetailItem(
                icon = Icons.Default.Bathtub,
                label = stringResource(R.string.bathrooms),
                value = rental.bathrooms,
                modifier = Modifier.weight(1f)
            )
        }

        // HOUSEMATES AND FURNISHING

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(dimensions.Space10)
        ) {

            val occupantCount = rental.rooms.sumOf {
                it.occupiedCount
            }

            DetailItem(
                icon = Icons.Default.People,
                label = stringResource(R.string.housemates),
                value = "$occupantCount Housemates",
                modifier = Modifier.weight(1f)
            )

            DetailItem(
                icon = Icons.Default.Weekend,
                label = stringResource(R.string.furnishing),
                value = rental.furnishing,
                modifier = Modifier.weight(1f)
            )
        }

        // WIFI AND DEPOSIT

        Row(
            modifier = Modifier.fillMaxWidth(),

            horizontalArrangement =
                Arrangement.spacedBy(dimensions.Space10)
        ) {

            DetailItem(
                icon = Icons.Default.Wifi,
                label = stringResource(R.string.wifi),
                value = rental.wifi,
                modifier = Modifier.weight(1f)
            )

            DetailItem(
                icon = Icons.Default.AccountBalanceWallet,
                label = stringResource(R.string.deposit),
                value = rental.deposit,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

// =====================================
// REUSABLE DETAIL ITEM
// =====================================

@Composable
fun DetailItem(
    icon: ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme
    val dimensions = StayMateTheme.dimensions

    Surface(
        modifier = modifier,

        shape = StayMateTheme.shapes.Card,

        color = colors.secondaryContainer,

        border = BorderStroke(
            width = dimensions.BorderWidth,
            color = colors.outline
        )
    ) {

        Row(
            modifier = Modifier.padding(
                dimensions.Space10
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

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(dimensions.Space4)
            ) {

                Text(
                    text = label,
                    style = StayMateText12,
                    color = colors.onSurfaceVariant
                )

                Text(
                    text = value,
                    style = StayMateSemiBold13,
                    color = colors.onSurface
                )
            }
        }
    }
}

// =====================================
// EXPAND / COLLAPSE BUTTON
// =====================================

@Composable
fun RentalItemButton(
    expanded: Boolean,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                vertical = dimensions.CompactButtonVerticalPadding
            ),

        horizontalArrangement = Arrangement.Center,

        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = if (expanded) {

                "Hide Details"

            } else {

                "View Details"
            },

            style = typography.CompactButton,
            color = colors.primary
        )

        Spacer(
            modifier = Modifier.width(
                dimensions.Space4
            )
        )

        Icon(
            imageVector = if (expanded) {

                Icons.Default.ExpandLess

            } else {

                Icons.Default.ExpandMore
            },

            contentDescription = null,

            tint = colors.primary,

            modifier = Modifier.size(
                dimensions.InformationIcon
            )
        )
    }
}

// =====================================
// RENTAL LIST WITH SEARCH
// =====================================

@Composable
fun RInfo(
    viewModel: StayMateViewModel,
    searchQuery: String = "",
    onLoginClick: () -> Unit,
    onRentalClick: (Int) -> Unit = {}
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val filteredRentals =
        viewModel.rentals.filter { rental ->

            rental.name.contains(
                searchQuery.trim(),
                ignoreCase = true
            ) ||

                    rental.locationRange.contains(
                        searchQuery.trim(),
                        ignoreCase = true
                    )
        }

    Column(
        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(dimensions.Space12)
    ) {

        if (filteredRentals.isEmpty()) {

            // EMPTY STATE

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),

                shape = StayMateTheme.shapes.RentalCard,

                colors = CardDefaults.outlinedCardColors(
                    containerColor = colors.surface
                ),

                border = BorderStroke(
                    dimensions.BorderWidth,
                    colors.outline
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(dimensions.Space24),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(dimensions.Space10)
                ) {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(42.dp)
                    )

                    Text(
                        text = "No rental listings found",

                        style = typography.CardTitle.copy(
                            fontWeight = FontWeight.SemiBold
                        ),

                        color = colors.onSurface,

                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (searchQuery.isNotBlank()) {

                            "Try another rental name or campus."

                        } else {

                            "Available rentals will appear here."
                        },

                        style = typography.Body,

                        color = colors.onSurfaceVariant,

                        textAlign = TextAlign.Center
                    )
                }
            }

        } else {

            filteredRentals.forEach { rental ->

                key(rental.id) {

                    RentalInfo(
                        rental = rental,
                        viewModel = viewModel,
                        onLoginClick = onLoginClick,
                        onRentalClick = onRentalClick
                    )
                }
            }
        }
    }
}

// =====================================
// PREVIEWS
// =====================================

@Preview(showBackground = true)
@Composable
fun StayMatePreview() {

    A212411_NurAinaNabiha_Norizal_Project2Theme(
        darkTheme = false
    ) {

        StayMatePreviewContent()
    }
}

@Preview(showBackground = true)
@Composable
fun StayMateDarkThemePreview() {

    A212411_NurAinaNabiha_Norizal_Project2Theme(
        darkTheme = true
    ) {

        StayMatePreviewContent()
    }
}

@Composable
private fun StayMatePreviewContent() {

    Text("StayMate Home Preview")
}