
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.navigation.StayMateNavigation
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.A212411_NurAinaNabiha_Norizal_Project2Theme
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateExtraBold22
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateSemiBold
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateWelcomeSpacing
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateUsernameStyle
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

    // Search state
    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "StayMate",
            style = StayMateExtraBold22,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        // WELCOME MESSAGE
        Row(
            modifier = Modifier.padding(start = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Welcome, ",
                style = MaterialTheme.typography.displayMedium.stayMateWelcomeSpacing()
            )

            Text(
                text = viewModel.currentUserProfile?.username ?: "Guest",
                style = MaterialTheme.typography.displayMedium.stayMateUsernameStyle(),
                color = if (viewModel.userName != "Guest") {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // WORKING SEARCH BAR
        SearchBar(
            query = searchQuery,
            onQueryChange = {
                searchQuery = it
            }
        )

        // GPS LOCATION CONTROLS
        LocationControls(
            viewModel = viewModel,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )

        Button(
            onClick = onNearbyRentalsClick,

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)

        ) {

            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Nearby Rentals")
        }

        Text(
            text = "Explore Places to Stay",
            style = MaterialTheme.typography.displayMedium
        )

        // RENTAL LISTINGS
        RInfo(
            viewModel = viewModel,
            searchQuery = searchQuery,
            onLoginClick = onLoginClick,
            onRentalClick = onRentalClick
        )

        Spacer(modifier = Modifier.height(16.dp))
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

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,

        placeholder = {
            Text(
                "Start your search",
                style = MaterialTheme.typography.labelMedium
            )
        },

        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        },

        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp),

        shape = RoundedCornerShape(12.dp),
        singleLine = true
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

    // HEART ANIMATION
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

    // Entire card is clickable
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onRentalClick(rental.id)
            },

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.primaryContainer
        ),

        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {

        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {

            // RENTAL IMAGE
            Image(
                painter = painterResource(
                    id = rental.imageRes
                ),

                contentDescription = rental.name,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp
                        )
                    ),

                contentScale = ContentScale.Crop
            )

            // RENTAL TITLE + BUTTONS
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(top = 5.dp)
            ) {

                Text(
                    text = rental.name,
                    maxLines = 1,
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurface
                )

                // HEART BUTTON
                IconButton(
                    onClick = {

                        if (viewModel.userName == "Guest") {

                            showLoginDialog = true

                        } else {

                            viewModel.toggleFavorite(rental.id)
                            isBouncing = true
                        }
                    },

                    modifier = Modifier.size(36.dp)
                ) {

                    Icon(
                        imageVector = if (isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },

                        contentDescription = "Favorite",

                        tint = if (isFavorite) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },

                        modifier = Modifier.scale(heartScale)
                    )
                }

                // EXPAND / COLLAPSE BUTTON
                RentalItemButton(
                    expanded = expanded,
                    onClick = {
                        expanded = !expanded
                    }
                )
            }

            // RENTAL SUMMARY
            Text(
                text = "📍 ${rental.locationRange}",
                color = MaterialTheme.colorScheme.error.copy(alpha = 0.87f),
                style = MaterialTheme.typography.bodyMedium
            )

            viewModel.getDistanceFromUserText(rental)?.let { distance ->

                Text(
                    text = "📍 $distance",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "💰 ${rental.rentalPrice}",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodyMedium
            )

            val availableSpots = rental.rooms.sumOf {
                it.availableSpots
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "👤 ${rental.posterName}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = if (availableSpots > 0) {
                        "$availableSpots Available Spot(s)"
                    } else {
                        "Fully Occupied"
                    },
                    color = if (availableSpots > 0) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.error
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // EXPANDABLE DETAILS
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {

                Column {

                    HorizontalDivider(
                        modifier = Modifier.padding(
                            vertical = 8.dp
                        )
                    )

                    RentalDetails(rental = rental)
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

            title = {
                Text("Login Required")
            },

            text = {
                Text(
                    "Please log in to add this rental " +
                            "to your wishlist."
                )
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showLoginDialog = false
                        onLoginClick()
                    }
                ) {
                    Text("Go to Login")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        showLoginDialog = false
                    }
                ) {
                    Text("Not Now")
                }
            }
        )
    }
}


// =====================================
// EXPANDABLE RENTAL DETAILS
// =====================================

@Composable
fun RentalDetails(
    rental: Rental
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, bottom = 15.dp),

        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        Text(
            text = stringResource(R.string.details),
            style = MaterialTheme.typography.titleMedium.stayMateSemiBold(),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 5.dp)
        )

        // BEDROOMS + BATHROOMS
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

        // HOUSEMATES + FURNISHING
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

        // WI-FI + DEPOSIT
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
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

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(20.dp)
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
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

    IconButton(
        onClick = onClick,
        modifier = Modifier.size(36.dp)
    ) {

        Icon(
            imageVector = if (expanded) {
                Icons.Default.ExpandLess
            } else {
                Icons.Default.ExpandMore
            },

            contentDescription = if (expanded) {
                "Show Less"
            } else {
                "Show More"
            }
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

    val filteredRentals = viewModel.rentals.filter { rental ->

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
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        if (filteredRentals.isEmpty()) {

            Text(
                text = "No rental listings found.",
                style = MaterialTheme.typography.bodyMedium
            )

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
