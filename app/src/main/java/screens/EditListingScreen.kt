package com.example.a212411_nurainanabiha_norizal_Project2.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.LocationRepository
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// =====================================
// EDIT LISTING SCREEN
// =====================================

@Composable
fun EditListingScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit
) {

    val rental = viewModel.getRental(rentalId)

    if (
        rental == null ||
        rental.isDemo ||
        rental.ownerUid != viewModel.currentUserUid
    ) {
        Column(
            Modifier.padding(16.dp)
        ) {
            Text("Listing unavailable or access denied.")

            TextButton(onClick = onBackClick) {
                Text("Back")
            }
        }

        return
    }

    val context = LocalContext.current

    val repository = remember(context) {
        LocationRepository(context.applicationContext)
    }

    val scope = rememberCoroutineScope()
    val id = rental.cloudId

    // =====================================
    // PRE-FILLED FORM STATE
    // =====================================

    var name by rememberSaveable(id) {
        mutableStateOf(rental.name)
    }

    var price by rememberSaveable(id) {
        mutableStateOf(
            rental.rentalPrice
                .removePrefix("RM")
                .substringBefore("/")
                .trim()
        )
    }

    var deposit by rememberSaveable(id) {
        mutableStateOf(
            rental.deposit.removePrefix("RM").trim()
        )
    }

    var bathrooms by rememberSaveable(id) {
        mutableStateOf(
            rental.bathrooms.substringBefore(" ")
        )
    }

    var furnishing by rememberSaveable(id) {
        mutableStateOf(rental.furnishing)
    }

    var wifi by rememberSaveable(id) {
        mutableStateOf(rental.wifi)
    }

    var address by rememberSaveable(id) {
        mutableStateOf(rental.address)
    }

    var lat by rememberSaveable(id) {
        mutableStateOf(
            rental.latitude?.toString().orEmpty()
        )
    }

    var lng by rememberSaveable(id) {
        mutableStateOf(
            rental.longitude?.toString().orEmpty()
        )
    }

    var confirmed by rememberSaveable(id) {
        mutableStateOf(true)
    }

    var busy by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf("")
    }

    var discard by remember {
        mutableStateOf(false)
    }

    // =====================================
    // DISCARD CONFIRMATION
    // =====================================

    val exit: () -> Unit = {
        if (!busy) {
            discard = true
        }
    }

    BackHandler {
        exit()
    }

    if (discard) {

        AlertDialog(
            onDismissRequest = {
                discard = false
            },

            title = {
                Text("Discard changes?")
            },

            text = {
                Text("Unsaved changes will be lost.")
            },

            confirmButton = {
                TextButton(onClick = onBackClick) {
                    Text("Discard")
                }
            },

            dismissButton = {
                TextButton(
                    onClick = {
                        discard = false
                    }
                ) {
                    Text("Continue editing")
                }
            }
        )
    }

    // =====================================
    // PROPERTY LOCATION DETECTION
    // =====================================

    fun detectLocation() {

        if (busy) return

        busy = true
        error = ""

        scope.launch {

            try {

                val point = repository.getCurrentLocation()
                    ?: throw IllegalStateException(
                        "Location unavailable"
                    )

                val resolved = viewModel.resolvePropertyAddress(
                    point.latitude,
                    point.longitude
                )

                lat = point.latitude.toString()
                lng = point.longitude.toString()
                address = resolved
                confirmed = false

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                error =
                    "Unable to detect location or resolve address."

            } finally {

                busy = false
            }
        }
    }

    val permission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {

        if (repository.hasFineLocationPermission()) {

            detectLocation()

        } else {

            error = "Precise location permission is required."
        }
    }

    // =====================================
    // MAIN SCREEN
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),

        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(
            onClick = exit,
            enabled = !busy
        ) {
            Text("Cancel")
        }

        Text(
            text = "Edit Rental Listing",
            style = MaterialTheme.typography.displaySmall
        )

        // =====================================
        // PROPERTY INFORMATION
        // =====================================

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
            },
            label = {
                Text("Property Name")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = price,
            onValueChange = {
                price = it
            },
            label = {
                Text("Monthly Rent (RM)")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = deposit,
            onValueChange = {
                deposit = it
            },
            label = {
                Text("Deposit (RM)")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = bathrooms,
            onValueChange = {
                bathrooms = it
            },
            label = {
                Text("Bathrooms")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        // =====================================
        // FURNISHING
        // =====================================

        Text("Furnishing")

        listOf(
            "Fully Furnished",
            "Partially Furnished",
            "Not Furnished"
        ).forEach { option ->

            Row {

                RadioButton(
                    selected = furnishing == option,
                    onClick = {
                        furnishing = option
                    },
                    enabled = !busy
                )

                Text(
                    text = option,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        // =====================================
        // WIFI
        // =====================================

        Text("Wi-Fi")

        listOf(
            "Available",
            "Not Available"
        ).forEach { option ->

            Row {

                RadioButton(
                    selected = wifi == option,
                    onClick = {
                        wifi = option
                    },
                    enabled = !busy
                )

                Text(
                    text = option,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        }

        HorizontalDivider()

        // =====================================
        // PROPERTY LOCATION
        // =====================================

        Text(
            text = "Property Location",
            style = MaterialTheme.typography.titleMedium
        )

        OutlinedTextField(
            value = address,
            onValueChange = {
                address = it
                confirmed = false
            },
            label = {
                Text("Property Address")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lat,
            onValueChange = {
                lat = it
                confirmed = false
            },
            label = {
                Text("Latitude")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = lng,
            onValueChange = {
                lng = it
                confirmed = false
            },
            label = {
                Text("Longitude")
            },
            enabled = !busy,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            "Use GPS only when you are at the rental " +
                    "property, or enter its actual coordinates."
        )

        OutlinedButton(
            onClick = {

                if (repository.hasFineLocationPermission()) {

                    detectLocation()

                } else {

                    permission.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },

            enabled = !busy,
            modifier = Modifier.fillMaxWidth()

        ) {
            Text("Detect Property Location")
        }

        Row {

            Checkbox(
                checked = confirmed,
                onCheckedChange = {
                    confirmed = it
                },
                enabled = !busy
            )

            Text(
                text = "I confirm this address and coordinates " +
                        "identify the rental property.",
                modifier = Modifier.padding(top = 12.dp)
            )
        }

        HorizontalDivider()

        // =====================================
        // READ-ONLY RENTAL INFORMATION
        // =====================================

        Text(
            "Tenant preference: ${rental.tenantPreference}"
        )

        Text(
            "Rooms: ${rental.rooms.size} (managed separately)"
        )

        if (!viewModel.canEditRental(rental)) {

            Text(
                "Connect to the server to save changes."
            )
        }

        // =====================================
        // ERROR FEEDBACK
        // =====================================

        if (error.isNotBlank()) {

            Text(
                text = error,
                color = MaterialTheme.colorScheme.error
            )
        }

        // =====================================
        // SAVE CHANGES
        // =====================================

        Button(
            onClick = {

                val p = price.toIntOrNull()
                val d = deposit.toIntOrNull()
                val b = bathrooms.toIntOrNull()

                val latitude = lat.toDoubleOrNull()
                val longitude = lng.toDoubleOrNull()

                if (
                    name.isBlank() ||
                    name.trim().length > 150 ||
                    p == null ||
                    p <= 0 ||
                    d == null ||
                    d < 0 ||
                    b == null ||
                    b <= 0 ||
                    address.isBlank() ||
                    !confirmed ||
                    !DistanceUtils.isValidLocation(
                        latitude,
                        longitude
                    )
                ) {

                    error =
                        "Please enter valid property details " +
                                "and confirm the location."

                } else {

                    busy = true
                    error = ""

                    val updated = rental.copy(
                        name = name.trim(),
                        rentalPrice = "RM$p/month",
                        deposit = "RM$d",
                        bathrooms = "$b Bathrooms",
                        furnishing = furnishing,
                        wifi = wifi,
                        address = address.trim(),
                        locationRange = address.trim(),
                        latitude = latitude,
                        longitude = longitude
                    )

                    scope.launch {

                        try {

                            val success = viewModel.updateRental(
                                rentalId,
                                updated
                            )

                            if (success) {

                                onBackClick()

                            } else {

                                error =
                                    "Unable to save changes. " +
                                            "Check your connection " +
                                            "and ownership."
                            }

                        } finally {

                            busy = false
                        }
                    }
                }
            },

            enabled =
                !busy && viewModel.canEditRental(rental),

            modifier = Modifier.fillMaxWidth()

        ) {

            Text(
                if (busy) {
                    "Please wait..."
                } else {
                    "Save Changes"
                }
            )
        }
    }
}