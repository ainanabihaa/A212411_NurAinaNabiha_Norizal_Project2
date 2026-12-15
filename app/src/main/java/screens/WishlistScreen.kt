
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold16

import com.example.a212411_nurainanabiha_norizal_Project2.RentalInfo
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel


@Composable
fun WishlistScreen(
    viewModel: StayMateViewModel,
    onLoginClick: () -> Unit,
    onRentalClick: (Int) -> Unit,
    onChatClick: (Int) -> Unit = {},
    onExploreClick: () -> Unit
) {
    val favorites = viewModel.wishlistRentals

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // =====================================
        // HEADER
        // =====================================

        Text(
            text = "My Wishlist",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "Your saved rental listings.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        // =====================================
        // GUEST STATE
        // =====================================

        if (viewModel.userName == "Guest") {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(56.dp)
                    )

                    Text(
                        text = "Login to save rentals",
                        style = StayMateSemiBold18,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Log in to keep track of your favorite rental listings.",
                        style = StayMateText15,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Button(
                        onClick = onLoginClick
                    ) {
                        Text("Go to Login")
                    }
                }
            }

        } else if (viewModel.wishlistError.isNotBlank() &&
            favorites.isEmpty()
        ) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = viewModel.wishlistError,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

        } else if (!viewModel.savedRentalsReady) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }

        } else if (favorites.isEmpty()) {

            // =====================================
            // EMPTY WISHLIST
            // =====================================

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    Icon(
                        imageVector = Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(60.dp)
                    )

                    Text(
                        text = "No saved rentals yet",
                        style = StayMateSemiBold18,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Explore rentals and tap the heart icon to save your favorites.",
                        style = StayMateText15,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.secondary
                    )

                    Button(
                        onClick = onExploreClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Text("Explore Rentals")
                    }
                }
            }

        } else {

            // =====================================
            // SAVED RENTALS
            // =====================================

            Text(
                text = "Saved Rentals (${favorites.size})",
                style = StayMateSemiBold16,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(top = 8.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                favorites.forEach { rental ->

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
