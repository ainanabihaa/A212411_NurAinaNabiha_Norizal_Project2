package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.outlined.FavoriteBorder

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign

import com.example.a212411_nurainanabiha_norizal_Project2.RentalInfo
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateTheme

// =====================================
// WISHLIST SCREEN
// =====================================

@Composable
fun WishlistScreen(
    viewModel: StayMateViewModel,
    onLoginClick: () -> Unit,
    onRentalClick: (Int) -> Unit,
    onChatClick: (Int) -> Unit = {},
    onExploreClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions

    val favorites = viewModel.wishlistRentals

    val isGuest = viewModel.userName == "Guest"

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = dimensions.ScreenPadding
                )
                .padding(
                    top = dimensions.Space16,
                    bottom = dimensions.ScreenBottomPadding
                ),

            verticalArrangement = Arrangement.spacedBy(
                dimensions.SectionSpacing
            )
        ) {

            // =====================================
            // HEADER
            // =====================================

            Column(
                modifier = Modifier.fillMaxWidth(),

                verticalArrangement = Arrangement.spacedBy(
                    dimensions.Space4
                )
            ) {

                Text(
                    text = "My Wishlist",

                    style = typography.ScreenTitle,

                    color = colors.onSurface
                )

                Text(
                    text = "Keep track of your favourite rentals.",

                    style = typography.Body,

                    color = colors.onSurfaceVariant
                )
            }

            // =====================================
            // WISHLIST STATES
            // =====================================

            when {

                // GUEST STATE

                isGuest -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center
                    ) {

                        WishlistEmptyState(
                            icon = Icons.Default.Lock,

                            title = "Log in to save rentals",

                            description =
                                "Log in to save and revisit your favourite rental listings.",

                            buttonText = "Go to Login",

                            buttonIcon = Icons.Default.Login,

                            onButtonClick = onLoginClick
                        )
                    }
                }

                // ERROR STATE

                viewModel.wishlistError.isNotBlank() &&
                        favorites.isEmpty() -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center
                    ) {

                        WishlistErrorState(
                            message = viewModel.wishlistError
                        )
                    }
                }

                // LOADING STATE

                !viewModel.savedRentalsReady -> {

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment =
                                Alignment.CenterHorizontally,

                            verticalArrangement =
                                Arrangement.spacedBy(
                                    dimensions.Space12
                                )
                        ) {

                            CircularProgressIndicator(
                                color = colors.primary
                            )

                            Text(
                                text = "Loading saved rentals...",

                                style = typography.Body,

                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }

                // EMPTY WISHLIST

                favorites.isEmpty() -> {

                    WishlistSavedHeader(
                        count = 0
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),

                        contentAlignment = Alignment.Center
                    ) {

                        WishlistEmptyState(
                            icon = Icons.Outlined.FavoriteBorder,

                            title = "No saved rentals yet",

                            description =
                                "Found a place you like? Tap the heart icon to save it here.",

                            buttonText = "Explore Rentals",

                            buttonIcon = Icons.Default.Search,

                            onButtonClick = onExploreClick
                        )
                    }
                }

                // SAVED RENTALS

                else -> {

                    WishlistSavedHeader(
                        count = favorites.size
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .verticalScroll(
                                rememberScrollState()
                            ),

                        verticalArrangement =
                            Arrangement.spacedBy(
                                dimensions.SectionSpacing
                            )
                    ) {

                        favorites.forEach { rental ->

                            key(rental.id) {

                                RentalInfo(
                                    rental = rental,

                                    viewModel = viewModel,

                                    onLoginClick = onLoginClick,

                                    onRentalClick = onRentalClick
                                )
                            }
                        }

                        Spacer(
                            modifier = Modifier.height(
                                dimensions.Space4
                            )
                        )
                    }
                }
            }
        }
    }
}

// =====================================
// SAVED RENTALS HEADER
// =====================================

@Composable
private fun WishlistSavedHeader(
    count: Int
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(
            dimensions.Space8
        )
    ) {

        Text(
            text = "Saved Rentals",

            style = typography.SectionTitle,

            color = colors.onSurface
        )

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

// =====================================
// REUSABLE WISHLIST EMPTY STATE
// =====================================

@Composable
private fun WishlistEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    buttonText: String,
    buttonIcon: ImageVector,
    onButtonClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal =
                    dimensions.EmptyStateHorizontalPadding
            ),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(
            dimensions.EmptyStateSpacing
        )
    ) {

        // ICON CONTAINER

        Surface(
            modifier = Modifier.size(
                dimensions.EmptyStateIconContainer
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
                        dimensions.EmptyStateIcon
                    )
                )
            }
        }

        // TITLE

        Text(
            text = title,

            style = typography.EmptyStateTitle,

            color = colors.onSurface,

            textAlign = TextAlign.Center
        )

        // DESCRIPTION

        Text(
            text = description,

            style = typography.EmptyStateDescription,

            color = colors.onSurfaceVariant,

            textAlign = TextAlign.Center
        )

        // ACTION BUTTON

        Button(
            onClick = onButtonClick,

            modifier = Modifier
                .padding(
                    top = dimensions.Space4
                )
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
                    dimensions.EmptyStateButtonHorizontalPadding,

                vertical =
                    dimensions.ButtonVerticalPadding
            )
        ) {

            Icon(
                imageVector = buttonIcon,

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
                text = buttonText,

                style = typography.Button
            )
        }
    }
}

// =====================================
// WISHLIST ERROR STATE
// =====================================

@Composable
private fun WishlistErrorState(
    message: String
) {

    val colors = MaterialTheme.colorScheme
    val typography = StayMateTheme.typography
    val dimensions = StayMateTheme.dimensions
    val shapes = StayMateTheme.shapes

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal =
                    dimensions.EmptyStateHorizontalPadding
            ),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.spacedBy(
            dimensions.EmptyStateSpacing
        )
    ) {

        Surface(
            modifier = Modifier.size(
                dimensions.EmptyStateIconContainer
            ),

            shape = shapes.Circle,

            color = colors.errorContainer
        ) {

            Box(
                modifier = Modifier.fillMaxSize(),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Default.ErrorOutline,

                    contentDescription = null,

                    tint = colors.onErrorContainer,

                    modifier = Modifier.size(
                        dimensions.EmptyStateIcon
                    )
                )
            }
        }

        Text(
            text = "Unable to load wishlist",

            style = typography.EmptyStateTitle,

            color = colors.onSurface,

            textAlign = TextAlign.Center
        )

        Text(
            text = message,

            style = typography.EmptyStateDescription,

            color = colors.error,

            textAlign = TextAlign.Center
        )
    }
}