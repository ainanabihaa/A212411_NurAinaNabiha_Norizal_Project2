package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.NearbyFacility
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import kotlin.math.roundToInt

@Composable
fun NearbyFacilitiesScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val rental = viewModel.getRental(rentalId)

    // =====================================
    // SCREEN STATES
    // =====================================

    var selectedRadius by rememberSaveable(rentalId) {
        mutableIntStateOf(1000)
    }

    var selectedCategory by rememberSaveable(rentalId) {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All",
        "Food & Drinks",
        "Shopping",
        "Healthcare",
        "Transport",
        "Banking",
        "Laundry"
    )

    val radiusOptions = listOf(
        500,
        1000,
        2000
    )

    val radiusLabel =
        formatFacilityRadius(selectedRadius)

    val uriHandler = LocalUriHandler.current

    // =====================================
    // SCREEN LIFECYCLE
    // =====================================

    DisposableEffect(
        viewModel,
        rentalId,
        rental?.latitude,
        rental?.longitude
    ) {

        viewModel.clearNearbyFacilities()

        onDispose {

            viewModel.clearNearbyFacilities()
        }
    }

    // =====================================
    // LOCAL RADIUS AND CATEGORY FILTERING
    // =====================================

    val filteredFacilities = remember(
        viewModel.nearbyFacilities,
        selectedRadius,
        selectedCategory
    ) {

        viewModel.nearbyFacilities.filter { facility ->

            val matchesRadius =
                facility.distanceKm <=
                        selectedRadius / 1000.0

            val matchesCategory =
                selectedCategory == "All" ||
                        facility.category == selectedCategory

            matchesRadius && matchesCategory

        }.sortedBy {

            it.distanceKm
        }
    }

    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)
    ) {

        // SCREEN HEADER

        Row(
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            TextButton(
                onClick = onBackClick
            ) {

                Text("Back")
            }

            Text(
                text = "Nearby Facilities",
                style = MaterialTheme.typography.titleLarge
            )
        }

        HorizontalDivider()

        // RENTAL AVAILABILITY

        if (rental == null) {

            if (viewModel.isRentalLoading) {

                CircularProgressIndicator()

            } else {

                Text(
                    text = "Rental listing is unavailable.",
                    color = MaterialTheme.colorScheme.error
                )
            }

            return@Column
        }

        // PROPERTY INFORMATION

        Text(
            text = rental.name,
            style = MaterialTheme.typography.titleLarge
        )

        Text(
            text = rental.address.ifBlank {
                rental.locationRange
            },

            style = MaterialTheme.typography.bodyMedium,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (
            !DistanceUtils.isValidLocation(
                rental.latitude,
                rental.longitude
            )
        ) {

            Text(
                text = "Property coordinates are unavailable.",
                color = MaterialTheme.colorScheme.error
            )

            return@Column
        }

        // =====================================
        // SEARCH RADIUS
        // =====================================

        Text(
            text = "Search Radius",
            style = MaterialTheme.typography.titleMedium
        )

        Row(
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            radiusOptions.forEach { radius ->

                FilterChip(

                    selected =
                        selectedRadius == radius,

                    onClick = {

                        // Local filtering only.
                        // No additional API request.
                        selectedRadius = radius
                    },

                    label = {

                        Text(
                            formatFacilityRadius(radius)
                        )
                    }
                )
            }
        }

        // =====================================
        // SEARCH BUTTON
        // =====================================

        if (!viewModel.hasLoadedFacilities) {

            Button(

                onClick = {

                    viewModel.loadNearbyFacilities(
                        rental = rental
                    )
                },

                enabled =
                    !viewModel.isFacilitiesLoading,

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(
                    text = if (
                        viewModel.isFacilitiesLoading
                    ) {

                        "Searching..."

                    } else {

                        "Find Nearby Facilities"
                    }
                )
            }
        }

        // =====================================
        // CATEGORY FILTER
        // =====================================

        if (viewModel.hasLoadedFacilities) {

            Text(
                text = "Facility Category",
                style = MaterialTheme.typography.titleMedium
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                categories.forEach { category ->

                    FilterChip(

                        selected =
                            selectedCategory == category,

                        onClick = {

                            selectedCategory = category
                        },

                        label = {

                            Text(category)
                        }
                    )
                }
            }
        }

        // =====================================
        // FACILITY RESULTS
        // =====================================

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // LOADING STATE

                viewModel.isFacilitiesLoading -> {

                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        CircularProgressIndicator()

                        Text(
                            text = "Finding nearby facilities...",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "This may take a moment.",

                            style =
                                MaterialTheme.typography.bodySmall,

                            color =
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // ERROR STATE

                viewModel.facilitiesError.isNotBlank() -> {

                    Column(
                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = viewModel.facilitiesError,

                            color =
                                MaterialTheme.colorScheme.error
                        )

                        OutlinedButton(
                            onClick = {

                                viewModel.loadNearbyFacilities(
                                    rental = rental
                                )
                            }
                        ) {

                            Text("Retry")
                        }
                    }
                }

                // INITIAL STATE

                !viewModel.hasLoadedFacilities -> {

                    Text(
                        text = "Search for facilities around this property.",

                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // EMPTY STATE

                filteredFacilities.isEmpty() -> {

                    Text(
                        text = if (
                            selectedCategory == "All"
                        ) {

                            "No facilities found within $radiusLabel."

                        } else {

                            "No $selectedCategory facilities found within $radiusLabel."
                        },

                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        color =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // SUCCESSFUL RESULTS

                else -> {

                    LazyColumn(
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp),

                        modifier =
                            Modifier.fillMaxSize()
                    ) {

                        item {

                            Text(
                                text = "${filteredFacilities.size} facilities found within $radiusLabel",

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                color =
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        items(
                            items = filteredFacilities,

                            key = { facility ->
                                facility.id
                            }

                        ) { facility ->

                            NearbyFacilityCard(
                                facility = facility
                            )
                        }
                    }
                }
            }
        }

        // =====================================
        // DISTANCE DISCLAIMER AND ATTRIBUTION
        // =====================================

        HorizontalDivider()

        Text(
            text = "Distances are measured in a straight line from the rental property.",

            style =
                MaterialTheme.typography.bodySmall,

            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(
            onClick = {

                uriHandler.openUri(
                    "https://www.openstreetmap.org/copyright"
                )
            },

            modifier = Modifier.align(
                Alignment.CenterHorizontally
            )
        ) {

            Text(
                text = "© OpenStreetMap contributors",

                style =
                    MaterialTheme.typography.bodySmall
            )
        }
    }
}

// =====================================
// FORMAT SEARCH RADIUS
// =====================================

private fun formatFacilityRadius(
    radiusMeters: Int
): String {

    return if (radiusMeters < 1000) {

        "$radiusMeters m"

    } else {

        "${radiusMeters / 1000} km"
    }
}

// =====================================
// FORMAT FACILITY DISTANCE
// =====================================

private fun formatFacilityDistance(
    distanceKm: Double
): String {

    return if (distanceKm < 1.0) {

        "${(distanceKm * 1000).roundToInt()} m"

    } else {

        DistanceUtils.formatDistance(distanceKm)
    }
}

// =====================================
// REUSABLE FACILITY CARD
// =====================================

@Composable
private fun NearbyFacilityCard(
    facility: NearbyFacility
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth()
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = facility.name,

                    style =
                        MaterialTheme.typography.titleMedium
                )

                Text(
                    text = facility.category,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = formatFacilityDistance(
                    facility.distanceKm
                ),

                style =
                    MaterialTheme.typography.bodyMedium,

                color =
                    MaterialTheme.colorScheme.primary
            )
        }
    }
}