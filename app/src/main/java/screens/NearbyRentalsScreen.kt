package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn

import androidx.compose.material3.*

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.RentalInfo
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateExtraBold22

@Composable
fun NearbyRentalsScreen(
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    onLoginClick: () -> Unit = {},
    onRentalClick: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {

    // =====================================
    // SEARCH RADIUS
    // =====================================

    var selectedRadius by rememberSaveable {
        mutableStateOf(10)
    }

    val radiusOptions = listOf(5, 10, 20, 50)

    // =====================================
    // LOCATION AND RENTAL STATE
    // =====================================

    val currentLocation = viewModel.currentLocation
    val isLocationLoading = viewModel.isLocationLoading

    // =====================================
    // FILTER AND SORT NEARBY RENTALS
    // =====================================

    val nearbyRentals =
        if (currentLocation != null) {

            viewModel.rentals

                .mapNotNull { rental ->

                    val distance =
                        viewModel.getDistanceFromUserKm(rental)

                    if (distance != null) {
                        rental to distance
                    } else {
                        null
                    }
                }

                .filter { (_, distance) ->
                    distance <= selectedRadius.toDouble()
                }

                .sortedBy { (_, distance) ->
                    distance
                }

        } else {
            emptyList()
        }

    // =====================================
    // SCREEN CONTENT
    // =====================================

    LazyColumn(
        modifier = modifier.fillMaxSize(),

        contentPadding = PaddingValues(
            horizontal = 16.dp,
            vertical = 12.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        // SCREEN HEADER

        item {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBackClick
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,

                        contentDescription = "Back"
                    )
                }

                Text(
                    text = "Nearby Rentals",
                    style = StayMateExtraBold22,

                    color =
                        MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = "Discover rental properties near your current location.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.secondary
            )
        }

        // GPS LOCATION CONTROLS

        item {

            LocationControls(
                viewModel = viewModel,

                modifier = Modifier.fillMaxWidth()
            )
        }

        // RADIUS SELECTION

        item {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Search Radius",

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    radiusOptions.forEach { radius ->

                        FilterChip(

                            selected =
                                selectedRadius == radius,

                            onClick = {
                                selectedRadius = radius
                            },

                            label = {
                                Text("$radius km")
                            },

                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // RESULT HEADER

        if (
            currentLocation != null &&
            !isLocationLoading
        ) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "${nearbyRentals.size} nearby rentals",

                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Nearest first",

                        style =
                            MaterialTheme.typography.bodySmall,

                        color =
                            MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // LOADING STATE

        if (isLocationLoading) {

            item {

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally,

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    CircularProgressIndicator()

                    Text("Finding nearby rentals...")
                }
            }

            // LOCATION NOT AVAILABLE

        } else if (currentLocation == null) {

            item {

                NearbyRentalEmptyState(
                    title = "Location Required",

                    description =
                        "Use your current location to discover nearby rental properties."
                )
            }

            // NO RENTALS WITHIN RADIUS

        } else if (nearbyRentals.isEmpty()) {

            item {

                NearbyRentalEmptyState(
                    title = "No Nearby Rentals",

                    description =
                        "No rental properties found within $selectedRadius km. Try increasing your search radius."
                )
            }

            // RENTAL RESULTS

        } else {

            items(
                items = nearbyRentals,
                key = { it.first.id }
            ) { result ->

                val rental = result.first

                RentalInfo(
                    rental = rental,
                    viewModel = viewModel,
                    onLoginClick = onLoginClick,
                    onRentalClick = onRentalClick
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// =====================================
// EMPTY STATE COMPONENT
// =====================================

@Composable
private fun NearbyRentalEmptyState(
    title: String,
    description: String
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        colors = CardDefaults.cardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,

                modifier = Modifier.size(42.dp),

                tint = MaterialTheme.colorScheme.primary
            )

            Text(
                text = title,

                style =
                    MaterialTheme.typography.titleMedium
            )

            Text(
                text = description,

                style =
                    MaterialTheme.typography.bodyMedium,

                textAlign =
                    androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}