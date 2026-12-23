
package com.example.a212411_nurainanabiha_norizal_Project2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.House
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier

import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController

import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.a212411_nurainanabiha_norizal_Project2.HomeScreen
import com.example.a212411_nurainanabiha_norizal_Project2.screens.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.AppViewModelProvider
import androidx.compose.ui.graphics.Color


// =====================================
// NAVIGATION ROUTES
// =====================================

object Routes {

    const val HOME = "home"
    const val WISHLIST = "wishlist"
    const val MY_RENTAL = "my_rental"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"

    const val ADD_LISTING = "add_listing"

    const val EDIT_LISTING = "edit_listing/{rentalId}"

    fun editListing(rentalId: Int): String {
        return "edit_listing/$rentalId"
    }

    const val NEARBY_RENTALS = "nearby_rentals"

    const val RENTAL_DETAIL = "rental_detail/{rentalId}"

    fun rentalDetail(rentalId: Int): String {
        return "rental_detail/$rentalId"
    }

    const val CHAT = "chat/{rentalId}"

    fun chat(rentalId: Int): String {
        return "chat/$rentalId"
    }

    const val NEARBY_FACILITIES =
        "nearby_facilities/{rentalId}"

    fun nearbyFacilities(rentalId: Int): String {
        return "nearby_facilities/$rentalId"
    }

    const val CLOUD_CHAT =
        "cloud_chat/{conversationId}"

    fun cloudChat(conversationId: String): String {

        return "cloud_chat/$conversationId"
    }
}


// =====================================
// BOTTOM NAVIGATION ITEM
// =====================================

data class NavigationItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)


// =====================================
// STAYMATE NAVIGATION
// =====================================

@Composable
fun StayMateNavigation() {

    val navController = rememberNavController()

    // One shared ViewModel for the application
    val stayMateViewModel: StayMateViewModel = viewModel(
        factory = AppViewModelProvider.Factory
    )

    Scaffold(
        bottomBar = {

            val currentEntry by navController
                .currentBackStackEntryAsState()

            val currentRoute = currentEntry
                ?.destination
                ?.route

            // Hide bottom navigation on Add Listing
            if (
                currentRoute != Routes.ADD_LISTING &&
                currentRoute != Routes.EDIT_LISTING &&
                currentRoute != Routes.NEARBY_RENTALS &&
                currentRoute != Routes.NEARBY_FACILITIES &&
                currentRoute != Routes.CLOUD_CHAT &&
                currentRoute != Routes.CHAT
            ) {
                StayMateBottomBar(
                    navController = navController,
                    unreadCount =
                        stayMateViewModel.unreadConversationCount
                )
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {

            // =====================================
            // HOME SCREEN
            // =====================================

            composable(Routes.HOME) {

                HomeScreen(
                    viewModel = stayMateViewModel,

                    onLoginClick = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },

                    onRentalClick = { rentalId ->
                        navController.navigate(
                            Routes.rentalDetail(rentalId)
                        )
                    },

                    onNearbyRentalsClick = {
                        navController.navigate(
                            Routes.NEARBY_RENTALS
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // =====================================
// NEARBY RENTALS SCREEN
// =====================================

            composable(Routes.NEARBY_RENTALS) {

                NearbyRentalsScreen(

                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onLoginClick = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },

                    onRentalClick = { rentalId ->
                        navController.navigate(
                            Routes.rentalDetail(rentalId)
                        )
                    }
                )
            }


            // =====================================
            // WISHLIST SCREEN
            // =====================================

            composable(Routes.WISHLIST) {

                WishlistScreen(
                    viewModel = stayMateViewModel,

                    onRentalClick = { rentalId ->
                        navController.navigate(
                            Routes.rentalDetail(rentalId)
                        )
                    },

                    onLoginClick = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },

                    onExploreClick = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }


            // =====================================
            // MY RENTAL SCREEN
            // =====================================

            composable(Routes.MY_RENTAL) {

                MyRentalScreen(
                    viewModel = stayMateViewModel,

                    onAddListingClick = {
                        navController.navigate(
                            Routes.ADD_LISTING
                        )
                    },

                    onEditListingClick = { rentalId ->
                        navController.navigate(
                            Routes.editListing(rentalId)
                        )
                    },

                    onLoginClick = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    }
                )
            }


            // =====================================
            // ADD LISTING SCREEN
            // =====================================

            composable(Routes.ADD_LISTING) {

                AddListingScreen(
                    viewModel = stayMateViewModel,

                    onListingAdded = {
                        // Return after successful publishing
                        navController.popBackStack()
                    },

                    onCancelClick = {
                        // Return without publishing
                        navController.popBackStack()
                    }
                )
            }

            // =====================================
            // EDIT LISTING SCREEN
            // =====================================

            composable(
                route = Routes.EDIT_LISTING,

                arguments = listOf(
                    navArgument("rentalId") {
                        type = NavType.IntType
                    }
                )

            ) { backStackEntry ->

                val rentalId = backStackEntry.arguments
                    ?.getInt("rentalId") ?: return@composable

                EditListingScreen(
                    rentalId = rentalId,

                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }


            // =====================================
            // MESSAGES SCREEN
            // =====================================

            composable(Routes.MESSAGES) {

                MessagesScreen(
                    viewModel = stayMateViewModel,

                    onLoginClick = {

                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },

                    onChatClick = { rentalId ->

                        navController.navigate(
                            Routes.chat(rentalId)
                        )
                    },

                    onExploreClick = {

                        navController.navigate(Routes.HOME) {
                            launchSingleTop = true
                        }
                    },

                    onConversationClick = { conversationId ->

                        navController.navigate(
                            Routes.cloudChat(conversationId)
                        ) {
                            launchSingleTop = true
                        }
                    },

                    onRentalClick = { rentalId ->

                        navController.navigate(
                            Routes.rentalDetail(rentalId)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }


            // =====================================
            // PROFILE SCREEN
            // =====================================

            composable(Routes.PROFILE) {

                ProfileScreen(
                    viewModel = stayMateViewModel
                )
            }


            // =====================================
            // RENTAL DETAILS SCREEN
            // =====================================

            composable(
                route = Routes.RENTAL_DETAIL,

                arguments = listOf(
                    navArgument("rentalId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val rentalId = backStackEntry.arguments
                    ?.getInt("rentalId") ?: return@composable

                RentalDetailScreen(
                    rentalId = rentalId,
                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onChatClick = { selectedRentalId ->

                        navController.navigate(
                            Routes.chat(selectedRentalId)
                        )
                    },

                    onLoginClick = {
                        navController.navigate(Routes.PROFILE) {
                            launchSingleTop = true
                        }
                    },

                    onNearbyFacilitiesClick = { selectedRentalId ->

                        navController.navigate(
                            Routes.nearbyFacilities(selectedRentalId)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            // =====================================
            // NEARBY FACILITIES SCREEN
            // =====================================

            composable(
                route = Routes.NEARBY_FACILITIES,

                arguments = listOf(
                    navArgument("rentalId") {
                        type = NavType.IntType
                    }
                )
            ) { backStackEntry ->

                val rentalId = backStackEntry.arguments
                    ?.getInt("rentalId") ?: return@composable

                NearbyFacilitiesScreen(
                    rentalId = rentalId,

                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }


            // =====================================
            // CHAT CONVERSATION SCREEN
            // =====================================

            composable(
                route = Routes.CHAT,

                arguments = listOf(
                    navArgument("rentalId") {
                        type = NavType.IntType
                    }
                )

            ) { backStackEntry ->

                val rentalId = backStackEntry.arguments
                    ?.getInt("rentalId") ?: return@composable

                ChatConversationScreen(
                    rentalId = rentalId,
                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onConversationCreated = { conversationId ->

                        navController.navigate(
                            Routes.cloudChat(conversationId)
                        ) {
                            popUpTo(Routes.CHAT) {
                                inclusive = true
                            }

                            launchSingleTop = true
                        }
                    }
                )
            }

            // =====================================
// CLOUD CHAT SCREEN
// =====================================

            composable(
                route = Routes.CLOUD_CHAT,

                arguments = listOf(
                    navArgument("conversationId") {
                        type = NavType.StringType
                    }
                )

            ) { backStackEntry ->

                val conversationId =
                    backStackEntry.arguments
                        ?.getString("conversationId")
                        ?: return@composable

                CloudChatScreen(
                    conversationId = conversationId,
                    viewModel = stayMateViewModel,

                    onBackClick = {
                        navController.popBackStack()
                    },

                    onRentalClick = { rentalId ->
                        navController.navigate(
                            Routes.rentalDetail(rentalId)
                        ) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}


// =====================================
// BOTTOM NAVIGATION BAR
// =====================================

@Composable
fun StayMateBottomBar(
    navController: NavHostController,
    unreadCount: Int = 0
) {

    val items = listOf(

        NavigationItem(
            route = Routes.HOME,
            title = "Home",
            icon = Icons.Default.Home
        ),

        NavigationItem(
            route = Routes.WISHLIST,
            title = "Wishlist",
            icon = Icons.Default.Favorite
        ),

        NavigationItem(
            route = Routes.MY_RENTAL,
            title = "My Rental",
            icon = Icons.Default.House
        ),

        NavigationItem(
            route = Routes.MESSAGES,
            title = "Messages",
            icon = Icons.Default.Message
        ),

        NavigationItem(
            route = Routes.PROFILE,
            title = "Profile",
            icon = Icons.Default.Person
        )
    )

    val navBackStackEntry by
    navController.currentBackStackEntryAsState()

    val currentRoute =
        navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor =
            MaterialTheme.colorScheme.surfaceContainer
    ) {

        items.forEach { item ->

            NavigationBarItem(

                selected =
                    currentRoute == item.route,

                onClick = {

                    if (currentRoute != item.route) {

                        navController.navigate(
                            item.route
                        ) {

                            popUpTo(
                                navController.graph
                                    .startDestinationId
                            ) {
                                saveState = true
                            }

                            launchSingleTop = true

                            restoreState = false
                        }
                    }
                },

                icon = {

                    if (
                        item.route == Routes.MESSAGES &&
                        unreadCount > 0
                    ) {

                        BadgedBox(

                            badge = {

                                Badge(
                                    containerColor =
                                        Color(0xFF2E9D65),

                                    contentColor = Color.White
                                ) {

                                    Text(
                                        text = if (
                                            unreadCount > 99
                                        ) {
                                            "99+"
                                        } else {
                                            unreadCount.toString()
                                        }
                                    )
                                }
                            }
                        ) {

                            Icon(
                                imageVector = item.icon,

                                contentDescription =
                                    "${item.title}, $unreadCount unread conversations"
                            )
                        }

                    } else {

                        Icon(
                            imageVector = item.icon,

                            contentDescription =
                                item.title
                        )
                    }
                },

                label = {

                    Text(
                        text = item.title,

                        style =
                            MaterialTheme.typography.bodySmall
                    )
                },

                colors =
                    NavigationBarItemDefaults.colors(

                        selectedIconColor =
                            MaterialTheme.colorScheme.primary,

                        selectedTextColor =
                            MaterialTheme.colorScheme.onSurface,

                        indicatorColor =
                            MaterialTheme.colorScheme.primaryContainer,

                        unselectedIconColor =
                            MaterialTheme.colorScheme.onSurfaceVariant,

                        unselectedTextColor =
                            MaterialTheme.colorScheme.onSurfaceVariant
                    )
            )
        }
    }
}
