
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateRentalHeading
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateSemiBold
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.stayMateBold
import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils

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

    val availableRental = viewModel.getRental(rentalId)

    val savedRental = viewModel.getSavedRentalModel(rentalId)

    val rental = availableRental ?: savedRental

    val isCachedRental =
        availableRental == null ||
                !viewModel.isRentalDataServerConfirmed

    // RENTAL NOT FOUND
    if (rental == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Text(
                text = "Rental not found.",
                style = MaterialTheme.typography.titleLarge
            )

            TextButton(onClick = onBackClick) {
                Text("Back")
            }
        }

        return
    }

    // Dynamic occupancy values
    val availableSpots = rental.rooms.sumOf {
        it.availableSpots
    }

    val totalOccupants = rental.rooms.sumOf {
        it.occupiedCount
    }

    val totalCapacity = rental.rooms.sumOf {
        it.capacity
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // BACK BUTTON
        TextButton(
            onClick = onBackClick
        ) {
            Text("← Back")
        }

        if (isCachedRental) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = "Cached Rental Information",
                        style = MaterialTheme.typography.titleSmall
                    )

                    Text(
                        text = "You are viewing cached or unconfirmed information " +
                                "Rental details and availability may have changed.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // RENTAL IMAGE
        Image(
            painter = painterResource(id = rental.imageRes),
            contentDescription = rental.name,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            contentScale = ContentScale.Crop
        )

        // RENTAL NAME

        Text(
            text = rental.name,
            style = StayMateRentalHeading,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = rental.locationRange,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )

        viewModel.getDistanceFromUserText(rental)?.let { distance ->

            Text(
                text = "📍 $distance",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
        }

        Text(
            text = rental.rentalPrice,
            style = MaterialTheme.typography.titleLarge.stayMateSemiBold(),
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = rental.rentalPrice,
            style = MaterialTheme.typography.titleLarge.stayMateSemiBold(),
            color = MaterialTheme.colorScheme.primary
        )

        // =====================================
        // NEARBY FACILITIES BUTTON
        // =====================================

        OutlinedButton(
            onClick = {
                onNearbyFacilitiesClick(rental.id)
            },

            enabled = !isCachedRental &&
                    DistanceUtils.isValidLocation(
                        rental.latitude,
                        rental.longitude
                    ),

            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Nearby Facilities")
        }


        // AVAILABLE SPOTS STATUS
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Room Availability",
                    style = MaterialTheme.typography.labelLarge.stayMateSemiBold(),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLowest,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (availableSpots > 0) {
                            "$availableSpots Available Spot" +
                                    if (availableSpots == 1) "" else "s"
                        } else {
                            "Fully Occupied"
                        },
                        style = MaterialTheme.typography.titleLarge.stayMateBold(),
                        color = if (availableSpots > 0) {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        } else {
                            MaterialTheme.colorScheme.error
                        },
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                    )
                }

                Text(
                    text = "Occupants: $totalOccupants / $totalCapacity",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        // PROPERTY DETAILS
        HorizontalDivider()

        Text(
            text = "Property Details",
            style = MaterialTheme.typography.titleLarge
        )

        RentalDetailItem(
            label = "Bedrooms",
            value = rental.bedrooms
        )

        RentalDetailItem(
            label = "Bathrooms",
            value = rental.bathrooms
        )

        RentalDetailItem(
            label = "Furnishing",
            value = rental.furnishing
        )

        RentalDetailItem(
            label = "Wi-Fi",
            value = rental.wifi
        )

        RentalDetailItem(
            label = "Deposit",
            value = rental.deposit
        )

        RentalDetailItem(
            label = "Tenant Preference",
            value = rental.tenantPreference
        )

        RentalDetailItem(
            label = "House Representative",
            value = rental.posterName
        )

        HorizontalDivider()

        // ROOM INFORMATION
        Text(
            text = "Rooms & Occupants",
            style = MaterialTheme.typography.titleLarge
        )

        if (rental.rooms.isEmpty()) {

            Text("No room information available.")

        } else {

            rental.rooms.forEach { room ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {

                            Text(
                                text = room.name,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = if (room.isFull) {
                                    "Full"
                                } else {
                                    "Available"
                                },
                                color = if (room.isFull) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }

                        Text(
                            text = "Occupancy: " +
                                    "${room.occupiedCount}/${room.capacity}"
                        )

                        Text(
                            text = "Available Spots: ${room.availableSpots}"
                        )

                        HorizontalDivider()

                        Text(
                            text = "Current Occupants",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = when {

                                isCachedRental ->
                                    "Individual occupant details are not cached."

                                room.occupantUsernames.isEmpty() ->
                                    "Occupant names are not available."

                                else ->
                                    room.occupantUsernames.joinToString(", ")
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        // WISHLIST BUTTON
        OutlinedButton(
            onClick = {
                if (viewModel.userName == "Guest") {
                    onLoginClick()
                } else {
                    viewModel.toggleFavorite(rental.id)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = if (viewModel.isFavorite(rental.id)) {
                    "Remove from Wishlist"
                } else {
                    "Add to Wishlist"
                }
            )
        }

        // CHAT REPRESENTATIVE BUTTON
        Button(
            onClick = {
                if (viewModel.userName == "Guest") {
                    onLoginClick()
                } else {
                    onChatClick(rental.id)
                }
            },
            enabled = !isCachedRental,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Chat Representative")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}


// =====================================
// REUSABLE PROPERTY DETAIL ROW
// =====================================

@Composable
private fun RentalDetailItem(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.stayMateSemiBold(),
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

