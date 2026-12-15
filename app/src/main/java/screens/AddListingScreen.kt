
package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText13
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateText18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateMedium14
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold12
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold14
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold15
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateSemiBold18
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.StayMateBold16
import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel
import kotlinx.coroutines.launch
import com.example.a212411_nurainanabiha_norizal_Project2.R
import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.example.a212411_nurainanabiha_norizal_Project2.data.LocationPoint
import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.CampusLocation
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.LocationRepository
import kotlinx.coroutines.CancellationException

// =====================================
// ADD LISTING SCREEN
// =====================================

@Composable
fun AddListingScreen(
    viewModel: StayMateViewModel,
    onListingAdded: () -> Unit,
    onCancelClick: () -> Unit
) {
    val coroutineScope = rememberCoroutineScope()

    var isPublishing by remember {
        mutableStateOf(false)
    }

    // =====================================
    // FORM STATE
    // =====================================

    var name by rememberSaveable {
        mutableStateOf("")
    }

    var location by rememberSaveable {
        mutableStateOf("")
    }

    // PROPERTY LOCATION STATE

    var locationMode by rememberSaveable {
        mutableStateOf("manual")
    }

    var selectedLatitude by rememberSaveable {
        mutableStateOf<Double?>(null)
    }

    var selectedLongitude by rememberSaveable {
        mutableStateOf<Double?>(null)
    }

    var pendingPropertyLocation by remember {
        mutableStateOf<LocationPoint?>(null)
    }

    var pendingPropertyAddress by remember {
        mutableStateOf("")
    }

    var showManualCoordinates by rememberSaveable {
        mutableStateOf(false)
    }

    var manualLatitude by rememberSaveable {
        mutableStateOf("")
    }

    var manualLongitude by rememberSaveable {
        mutableStateOf("")
    }

    var showLocationConfirmation by remember {
        mutableStateOf(false)
    }

    var isPropertyLocationLoading by remember {
        mutableStateOf(false)
    }

    var propertyLocationError by remember {
        mutableStateOf("")
    }

    var price by rememberSaveable {
        mutableStateOf("")
    }

    var deposit by rememberSaveable {
        mutableStateOf("")
    }

    var bathrooms by rememberSaveable {
        mutableStateOf("")
    }

    var furnishing by rememberSaveable {
        mutableStateOf("Fully Furnished")
    }

    var wifi by rememberSaveable {
        mutableStateOf("Available")
    }

    var preference by rememberSaveable {
        mutableStateOf("Female Only")
    }

    // Each integer represents a room's capacity.
    // Default: 1 room with capacity 2.
    var capacities by rememberSaveable {
        mutableStateOf(listOf(2))
    }

    var attemptedSubmit by rememberSaveable {
        mutableStateOf(false)
    }

    var publishError by remember {
        mutableStateOf("")
    }

    var showDiscardConfirmation by remember {
        mutableStateOf(false)
    }

    DisposableEffect(viewModel) {

        viewModel.clearGeocodingResults()

        onDispose {
            viewModel.clearGeocodingResults()
        }
    }

    // =====================================
    // PROPERTY GPS RETRIEVAL
    // =====================================

    val context = LocalContext.current

    val propertyLocationRepository = remember(context) {
        LocationRepository(context.applicationContext)
    }

    fun detectPropertyLocation() {

        if (isPropertyLocationLoading) return

        selectedLatitude = null
        selectedLongitude = null

        pendingPropertyLocation = null
        pendingPropertyAddress = ""

        propertyLocationError = ""
        isPropertyLocationLoading = true

        viewModel.clearGeocodingResults()

        coroutineScope.launch {

            try {

                // Retrieve current GPS coordinates

                val detectedLocation =
                    propertyLocationRepository.getCurrentLocation()

                if (
                    detectedLocation == null ||
                    !DistanceUtils.isValidLocation(
                        detectedLocation.latitude,
                        detectedLocation.longitude
                    )
                ) {

                    propertyLocationError =
                        "Unable to detect property location."

                    return@launch
                }

                pendingPropertyLocation = detectedLocation

                // Reverse geocoding

                pendingPropertyAddress = try {

                    viewModel.resolvePropertyAddress(

                        latitude =
                            detectedLocation.latitude,

                        longitude =
                            detectedLocation.longitude
                    )

                } catch (e: CancellationException) {

                    throw e

                } catch (e: Exception) {

                    propertyLocationError =
                        "Unable to retrieve the address. Please enter it manually."

                    location.trim()
                }

                showLocationConfirmation = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: Exception) {

                propertyLocationError =
                    "Unable to retrieve property location."

            } finally {

                isPropertyLocationLoading = false
            }
        }
    }

    val propertyPermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestMultiplePermissions()
        ) {

            if (propertyLocationRepository.hasFineLocationPermission()) {

                detectPropertyLocation()

            } else {

                propertyLocationError =
                    "Precise location permission is required to detect the property."
            }
        }

    // =====================================
    // VALIDATION
    // =====================================

    val monthlyPrice = price.toIntOrNull()
    val rentalDeposit = deposit.toIntOrNull()
    val bathroomCount = bathrooms.toIntOrNull()

    val invalidName = name.isBlank()
    val hasConfirmedPropertyLocation =
        DistanceUtils.isValidLocation(
            selectedLatitude,
            selectedLongitude
        )

    val invalidLocation =
        location.isBlank() ||
                !hasConfirmedPropertyLocation

    val invalidPrice =
        monthlyPrice == null || monthlyPrice <= 0

    val invalidDeposit =
        rentalDeposit == null || rentalDeposit < 0

    val invalidBathrooms =
        bathroomCount == null || bathroomCount <= 0

    val formValid =
        !invalidName &&
                !invalidLocation &&
                !invalidPrice &&
                !invalidDeposit &&
                !invalidBathrooms &&
                capacities.isNotEmpty() &&
                capacities.all { it in 1..6 }


    // =====================================
// PROPERTY LOCATION CONFIRMATION
// =====================================

    if (showLocationConfirmation) {

        val pendingLocation = pendingPropertyLocation

        if (pendingLocation != null) {

            AlertDialog(

                onDismissRequest = {

                    showLocationConfirmation = false

                    pendingPropertyLocation = null
                    pendingPropertyAddress = ""
                },

                title = {
                    Text("Confirm Property Location")
                },

                text = {

                    Column(

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)

                    ) {

                        Text(
                            "Please verify the property address and coordinates."
                        )

                        OutlinedTextField(

                            value = pendingPropertyAddress,

                            onValueChange = {
                                pendingPropertyAddress = it
                            },

                            label = {
                                Text("Property Address")
                            },

                            modifier = Modifier.fillMaxWidth(),

                            minLines = 2
                        )

                        Text(
                            "Latitude: ${pendingLocation.latitude}"
                        )

                        Text(
                            "Longitude: ${pendingLocation.longitude}"
                        )

                        pendingLocation.accuracyMeters?.let {

                            Text(
                                "Estimated GPS accuracy: ${it.toInt()} m"
                            )
                        }

                        Text(

                            text =
                                "Confirm only if these coordinates represent the actual rental property.",

                            style = StayMateText12
                        )
                    }
                },

                confirmButton = {

                    TextButton(

                        onClick = {

                            location =
                                pendingPropertyAddress.trim()

                            selectedLatitude =
                                pendingLocation.latitude

                            selectedLongitude =
                                pendingLocation.longitude

                            showLocationConfirmation = false

                            pendingPropertyLocation = null
                            pendingPropertyAddress = ""

                            propertyLocationError = ""

                            viewModel.clearGeocodingResults()
                        },

                        enabled =
                            pendingPropertyAddress.isNotBlank()

                    ) {

                        Text("Confirm")
                    }
                },

                dismissButton = {

                    TextButton(

                        onClick = {

                            showLocationConfirmation = false

                            pendingPropertyLocation = null
                            pendingPropertyAddress = ""
                        }

                    ) {

                        Text("Cancel")
                    }
                }
            )
        }
    }

    // =====================================
    // DETECT UNSAVED CHANGES
    // =====================================

    val hasUnsavedChanges =
        selectedLatitude != null ||
                selectedLongitude != null ||
                name.isNotBlank() ||
                location.isNotBlank() ||
                price.isNotBlank() ||
                deposit.isNotBlank() ||
                bathrooms.isNotBlank() ||
                furnishing != "Fully Furnished" ||
                wifi != "Available" ||
                preference != "Female Only" ||
                capacities != listOf(2)

    // Both Back and Cancel use the same logic.
    val requestExit: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardConfirmation = true
        } else {
            onCancelClick()
        }
    }

    // Handles Android system Back as well.
    BackHandler(
        enabled = !showDiscardConfirmation
    ) {
        requestExit()
    }

    // =====================================
    // DISCARD CONFIRMATION DIALOG
    // =====================================

    if (showDiscardConfirmation) {

        AlertDialog(
            onDismissRequest = {
                showDiscardConfirmation = false
            },
            title = {
                Text("Discard Listing?")
            },
            text = {
                Text(
                    "You have unsaved changes. " +
                            "Are you sure you want to leave? " +
                            "Your listing information will not be saved."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirmation = false
                        onCancelClick()
                    }
                ) {
                    Text(
                        text = "Discard",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showDiscardConfirmation = false
                    }
                ) {
                    Text("Keep Editing")
                }
            }
        )
    }

    // =====================================
    // MAIN FORM
    // =====================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // =====================================
        // BACK / CANCEL BUTTONS
        // =====================================
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = requestExit
            ) {
                Text(
                    text = "Cancel",
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }


        // =====================================
        // HEADER
        // =====================================

        Text(
            text = "Add Rental Listing",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Text(
            text = "List your rental property and find " +
                    "housemates among UKM students.",
            style = StayMateText15,
            color = MaterialTheme.colorScheme.secondary
        )

        HorizontalDivider()

        // =====================================
        // PROPERTY INFORMATION
        // =====================================

        ListingSectionTitle("Property Information")

        OutlinedTextField(
            value = name,
            onValueChange = {
                name = it
                publishError = ""
            },
            label = {
                Text("Property Name")
            },
            placeholder = {
                Text("e.g. UKM Student House")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            isError = attemptedSubmit && invalidName,
            supportingText = if (
                attemptedSubmit && invalidName
            ) {
                {
                    Text("Property name is required.")
                }
            } else null
        )

        // =====================================
// PROPERTY LOCATION
// =====================================

        Text(
            text = "Property Location",
            style = StayMateSemiBold15
        )

        Column(
            modifier = Modifier.fillMaxWidth()
        ) {

            CompactRadioOption(
                label = "Enter address manually",
                selected = locationMode == "manual",
                onClick = {

                    if (
                        !isPropertyLocationLoading &&
                        !viewModel.isGeocodingLoading &&
                        !isPublishing &&
                        !showLocationConfirmation &&
                        locationMode != "manual"
                    ) {

                        locationMode = "manual"

                        selectedLatitude = null
                        selectedLongitude = null

                        pendingPropertyLocation = null
                        pendingPropertyAddress = ""

                        propertyLocationError = ""

                        viewModel.clearGeocodingResults()
                    }
                }
            )

            CompactRadioOption(
                label = "Use current GPS location",
                selected = locationMode == "gps",
                onClick = {

                    if (
                        !isPropertyLocationLoading &&
                        !viewModel.isGeocodingLoading &&
                        !isPublishing &&
                        !showLocationConfirmation &&
                        locationMode != "gps"
                    ) {

                        locationMode = "gps"

                        selectedLatitude = null
                        selectedLongitude = null

                        pendingPropertyLocation = null
                        pendingPropertyAddress = ""

                        propertyLocationError = ""

                        viewModel.clearGeocodingResults()
                    }
                }
            )
        }

        OutlinedTextField(
            value = location,

            onValueChange = {

                location = it

                selectedLatitude = null
                selectedLongitude = null

                pendingPropertyLocation = null
                pendingPropertyAddress = ""

                propertyLocationError = ""
                publishError = ""

                viewModel.clearGeocodingResults()
            },

            label = {
                Text("Property Address")
            },

            placeholder = {
                Text("Enter full property address")
            },

            modifier = Modifier.fillMaxWidth(),

            minLines = 2,
            maxLines = 4,

            enabled = !isPropertyLocationLoading &&
                    !isPublishing &&
                    !showLocationConfirmation,

            isError = attemptedSubmit &&
                    location.isBlank(),

            supportingText = if (
                attemptedSubmit && location.isBlank()
            ) {
                {
                    Text("Property address is required.")
                }
            } else null
        )

        if (locationMode == "manual") {

            // SEARCH ADDRESS BUTTON

            OutlinedButton(

                onClick = {

                    selectedLatitude = null
                    selectedLongitude = null

                    propertyLocationError = ""

                    viewModel.searchPropertyAddress(
                        address = location
                    )
                },

                modifier = Modifier.fillMaxWidth(),

                enabled =
                    location.isNotBlank() &&
                            !viewModel.isGeocodingLoading &&
                            !isPropertyLocationLoading &&
                            !isPublishing &&
                            !showLocationConfirmation

            ) {

                Text(

                    text =
                        if (viewModel.isGeocodingLoading) {
                            "Searching Address..."
                        } else {
                            "Search Address"
                        }
                )
            }


            // LOADING STATE

            if (viewModel.isGeocodingLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }


            // SEARCH ERROR

            if (viewModel.geocodingError.isNotBlank()) {

                Text(

                    text = viewModel.geocodingError,

                    color = MaterialTheme.colorScheme.error,

                    style = StayMateText12
                )
            }


            // NO MATCHING ADDRESS

            if (
                viewModel.hasSearchedAddress &&
                viewModel.geocodingResults.isEmpty()
            ) {

                Text(

                    text =
                        "No matching address found. Try a more specific address.",

                    style = StayMateText12,

                    color = MaterialTheme.colorScheme.secondary
                )
            }


            // MATCHING ADDRESS RESULTS

            if (viewModel.geocodingResults.isNotEmpty()) {

                Text(

                    text = "Matching Addresses",

                    style = StayMateSemiBold15
                )

                viewModel.geocodingResults.forEach { result ->

                    OutlinedButton(

                        onClick = {

                            val latitude =
                                result.latitude?.toDoubleOrNull()

                            val longitude =
                                result.longitude?.toDoubleOrNull()

                            if (
                                latitude != null &&
                                longitude != null &&
                                DistanceUtils.isValidLocation(
                                    latitude,
                                    longitude
                                )
                            ) {

                                pendingPropertyLocation =
                                    LocationPoint(
                                        latitude = latitude,
                                        longitude = longitude
                                    )

                                pendingPropertyAddress =
                                    result.displayName.orEmpty()

                                showLocationConfirmation = true
                            }
                        },

                        modifier = Modifier.fillMaxWidth(),

                        enabled =
                            !isPublishing &&
                                    !isPropertyLocationLoading &&
                                    !showLocationConfirmation

                    ) {

                        Text(

                            text = result.displayName.orEmpty(),

                            style = StayMateText12
                        )
                    }
                }
            }
        } else {

            Text(
                text = "Please ensure you are currently at the rental property before using GPS.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            OutlinedButton(

                onClick = {

                    if (
                        propertyLocationRepository
                            .hasFineLocationPermission()
                    ) {

                        detectPropertyLocation()

                    } else {

                        propertyPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },

                enabled =
                    !isPropertyLocationLoading &&
                            !isPublishing &&
                            !viewModel.isGeocodingLoading &&
                            !showLocationConfirmation,

                modifier = Modifier.fillMaxWidth()

            ) {

                Text(
                    text = when {

                        isPropertyLocationLoading ->
                            "Detecting Property Location..."

                        hasConfirmedPropertyLocation ->
                            "Detect Property Location Again"

                        else ->
                            "Detect Property Location"
                    },

                    style = StayMateSemiBold14
                )
            }

            if (isPropertyLocationLoading) {

                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (hasConfirmedPropertyLocation) {

                Text(
                    text = "Property location confirmed",
                    style = StayMateSemiBold14,
                    color = MaterialTheme.colorScheme.primary
                )

                TextButton(

                    onClick = {
                        selectedLatitude = null
                        selectedLongitude = null
                    },

                    enabled = !isPublishing &&
                            !isPropertyLocationLoading

                ) {

                    Text("Remove GPS Location")
                }
            }


        }

        if (
            attemptedSubmit &&
            !hasConfirmedPropertyLocation
        ) {
            Text(
                text = "Please confirm the property location before publishing.",
                color = MaterialTheme.colorScheme.error,
                style = StayMateText12
            )
        }

        if (propertyLocationError.isNotBlank()) {

            Text(
                text = propertyLocationError,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.error
            )
        }

        // =====================================
        // MANUAL COORDINATES FALLBACK
        // =====================================

        TextButton(

            onClick = {
                showManualCoordinates =
                    !showManualCoordinates
            },

            enabled =
                !isPublishing &&
                        !isPropertyLocationLoading &&
                        !viewModel.isGeocodingLoading &&
                        !showLocationConfirmation

        ) {

            Text(

                text =
                    if (showManualCoordinates) {
                        "Hide Manual Coordinates"
                    } else {
                        "Enter Coordinates Manually"
                    }
            )
        }

        if (showManualCoordinates) {

            Text(

                text =
                    "Use this option if address search or GPS is unavailable.",

                style = StayMateText12
            )

            OutlinedTextField(

                value = manualLatitude,

                onValueChange = {
                    manualLatitude = it
                },

                label = {
                    Text("Latitude")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                enabled = !isPublishing &&
                        !isPropertyLocationLoading &&
                        !showLocationConfirmation
            )

            OutlinedTextField(

                value = manualLongitude,

                onValueChange = {
                    manualLongitude = it
                },

                label = {
                    Text("Longitude")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true,

                enabled = !isPublishing &&
                        !isPropertyLocationLoading &&
                        !showLocationConfirmation
            )

            OutlinedButton(

                onClick = {

                    val latitude =
                        manualLatitude.toDoubleOrNull()

                    val longitude =
                        manualLongitude.toDoubleOrNull()

                    if (
                        latitude != null &&
                        longitude != null &&
                        DistanceUtils.isValidLocation(
                            latitude,
                            longitude
                        )
                    ) {

                        propertyLocationError = ""

                        pendingPropertyLocation =
                            LocationPoint(
                                latitude = latitude,
                                longitude = longitude
                            )

                        pendingPropertyAddress =
                            location.trim()

                        showLocationConfirmation = true

                    } else {

                        propertyLocationError =
                            "Please enter valid latitude and longitude."
                    }
                },

                modifier = Modifier.fillMaxWidth(),

                enabled =
                    location.isNotBlank() &&
                            !isPublishing &&
                            !isPropertyLocationLoading &&
                            !viewModel.isGeocodingLoading &&
                            !showLocationConfirmation

            ) {

                Text("Verify Coordinates")
            }
        }

        // =====================================
        // NEAREST UKM CAMPUS PREVIEW
        // =====================================

        val propertyLat = selectedLatitude
        val propertyLng = selectedLongitude

        if (
            propertyLat != null &&
            propertyLng != null &&
            DistanceUtils.isValidLocation(
                propertyLat,
                propertyLng
            )
        ) {

            val nearestCampus = CampusLocation.campuses

                .map { campus ->

                    val distance = DistanceUtils.distanceKm(
                        fromLatitude = campus.latitude,
                        fromLongitude = campus.longitude,
                        toLatitude = propertyLat,
                        toLongitude = propertyLng
                    )

                    campus to distance
                }

                .minByOrNull { it.second }

            nearestCampus?.let { result ->

                Card(
                    modifier = Modifier.fillMaxWidth(),

                    colors = CardDefaults.cardColors(
                        containerColor =
                            MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = "Nearest UKM Campus",
                            style = StayMateSemiBold14
                        )

                        Text(
                            text = result.first.name,
                            style = StayMateSemiBold15,

                            color = MaterialTheme
                                .colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "${DistanceUtils.formatDistance(result.second)} from campus",
                            style = StayMateText13
                        )
                    }
                }
            }

        } else {

            Text(
                text = "Nearest UKM campus will be calculated when property coordinates are available.",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary
            )
        }

        Text(

            text = "© OpenStreetMap contributors",

            style = StayMateText12,

            color = MaterialTheme.colorScheme.secondary
        )

        HorizontalDivider()

        // =====================================
        // RENTAL DETAILS
        // =====================================

        ListingSectionTitle("Rental Details")

        OutlinedTextField(
            value = price,
            onValueChange = { input ->
                price = input.filter { it.isDigit() }.take(8)
                publishError = ""
            },
            label = {
                Text("Monthly Rent (RM)")
            },
            placeholder = {
                Text("e.g. 250")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = attemptedSubmit && invalidPrice,
            supportingText = if (
                attemptedSubmit && invalidPrice
            ) {
                {
                    Text("Enter a monthly rent greater than RM0.")
                }
            } else null
        )

        OutlinedTextField(
            value = deposit,
            onValueChange = { input ->
                deposit = input.filter { it.isDigit() }.take(8)
                publishError = ""
            },
            label = {
                Text("Deposit (RM)")
            },
            placeholder = {
                Text("e.g. 500")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = attemptedSubmit && invalidDeposit,
            supportingText = if (
                attemptedSubmit && invalidDeposit
            ) {
                {
                    Text("Enter a valid deposit (RM0 or more).")
                }
            } else null
        )

        OutlinedTextField(
            value = bathrooms,
            onValueChange = { input ->
                bathrooms = input.filter { it.isDigit() }.take(2)
                publishError = ""
            },
            label = {
                Text("Number of Bathrooms")
            },
            placeholder = {
                Text("e.g. 2")
            },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            isError = attemptedSubmit && invalidBathrooms,
            supportingText = if (
                attemptedSubmit && invalidBathrooms
            ) {
                {
                    Text("Enter at least 1 bathroom.")
                }
            } else null
        )

        HorizontalDivider()

        // =====================================
        // FACILITIES
        // =====================================

        ListingSectionTitle("Facilities")

        Text(
            text = "Furnishing",
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Three options displayed vertically
        // with compact spacing.

        Column(
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            listOf(
                "Fully Furnished",
                "Partially Furnished",
                "Not Furnished"
            ).forEach { option ->

                CompactRadioOption(
                    label = option,
                    selected = furnishing == option,
                    onClick = {
                        furnishing = option
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = "Wi-Fi",
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Compact horizontal options.

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            CompactRadioOption(
                label = "Available",
                selected = wifi == "Available",
                onClick = {
                    wifi = "Available"
                },
                modifier = Modifier.weight(1f)
            )

            CompactRadioOption(
                label = "Not Available",
                selected = wifi == "Not Available",
                onClick = {
                    wifi = "Not Available"
                },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider()

        // =====================================
        // TENANT PREFERENCE
        // =====================================

        ListingSectionTitle("Tenant Preference")

        Text(
            text = "Who can stay in this rental?",
            style = StayMateMedium14,
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            CompactRadioOption(
                label = "Male Only",
                selected = preference == "Male Only",
                onClick = {
                    preference = "Male Only"
                },
                modifier = Modifier.weight(1f)
            )

            CompactRadioOption(
                label = "Female Only",
                selected = preference == "Female Only",
                onClick = {
                    preference = "Female Only"
                },
                modifier = Modifier.weight(1f)
            )
        }

        HorizontalDivider()

        // =====================================
        // ROOM CONFIGURATION
        // =====================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = "Room Configuration",
                style = StayMateSemiBold18,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(8.dp)
            ) {

                Text(
                    text = "${capacities.size} " +
                            if (capacities.size == 1) "Room" else "Rooms",
                    style = StayMateSemiBold12,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(
                        horizontal = 10.dp,
                        vertical = 6.dp
                    )
                )
            }
        }

        Text(
            text = "Set the maximum number of occupants " +
                    "for each room.",
            style = StayMateText13,
            color = MaterialTheme.colorScheme.secondary
        )

        // =====================================
        // ROOM CAPACITY STEPPERS
        // =====================================

        capacities.forEachIndexed { index, capacity ->

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = "Room ${index + 1}",
                        style = StayMateSemiBold15,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.SpaceBetween
                    ) {

                        Text(
                            text = "Maximum\nOccupants",
                            style = StayMateText13,
                            color = MaterialTheme.colorScheme.secondary
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp)
                        ) {

                            OutlinedButton(
                                onClick = {
                                    capacities = capacities.toMutableList()
                                        .apply {
                                            this[index] = capacity - 1
                                        }
                                },
                                enabled = capacity > 1,
                                modifier = Modifier.size(
                                    width = 40.dp,
                                    height = 40.dp
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "−",
                                    style = StayMateText18,
                                )
                            }

                            Text(
                                text = "$capacity",
                                style = StayMateBold16,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.width(20.dp)
                            )

                            OutlinedButton(
                                onClick = {
                                    capacities = capacities.toMutableList()
                                        .apply {
                                            this[index] = capacity + 1
                                        }
                                },
                                enabled = capacity < 6,
                                modifier = Modifier.size(
                                    width = 40.dp,
                                    height = 40.dp
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text(
                                    text = "+",
                                    style = StayMateText18,
                                )
                            }
                        }
                    }
                }
            }
        }

        // =====================================
        // ADD / REMOVE ROOM
        // =====================================

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            OutlinedButton(
                onClick = {
                    if (capacities.size > 1) {
                        capacities = capacities.dropLast(1)
                    }
                },
                enabled = capacities.size > 1,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Remove Room",
                    style = StayMateText12,
                    maxLines = 1
                )
            }

            Button(
                onClick = {
                    if (capacities.size < 8) {
                        capacities = capacities + 2
                    }
                },
                enabled = capacities.size < 8,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text(
                    text = "+ Add Room",
                    style = StayMateText12,
                    maxLines = 1
                )
            }
        }

        Text(
            text = "You can add up to 8 rooms. " +
                    "Each room supports 1–6 occupants. " +
                    "Remove Room removes the last room.",
            style = StayMateText12,
            color = MaterialTheme.colorScheme.secondary
        )

        HorizontalDivider()

        // =====================================
        // PUBLISH LISTING
        // =====================================

        Button(
            onClick = {

                attemptedSubmit = true
                publishError = ""

                when {

                    viewModel.userName == "Guest" -> {
                        publishError =
                            "Please log in before publishing."
                    }

                    !formValid -> {
                        publishError =
                            "Please correct the highlighted fields."
                    }

                    else -> {

                        // Inputs have passed validation.

                        val newRooms = capacities.mapIndexed {
                                index, capacity ->

                            Room(
                                id = index + 1,
                                name = "Room ${index + 1}",
                                capacity = capacity
                            )
                        }

                        val newRental = Rental(
                            id = 0,
                            name = name.trim(),
                            locationRange = location.trim(),
                            rentalPrice = "RM$monthlyPrice/month",
                            posterName = viewModel.userName,

                            // Demo image; image uploading
                            // is not part of this prototype.
                            imageRes = R.drawable.vistabangiahmad,

                            bedrooms = "${newRooms.size} Bedrooms",
                            bathrooms = "$bathroomCount Bathrooms",
                            housemates = "0 Housemates",
                            furnishing = furnishing,
                            wifi = wifi,
                            deposit = "RM$rentalDeposit",
                            rooms = newRooms,
                            tenantPreference = preference,

                            // Property location information
                            address = location.trim(),
                            latitude = selectedLatitude,
                            longitude = selectedLongitude
                        )

                        isPublishing = true

                        coroutineScope.launch {
                            try {
                                val added = viewModel.addRental(newRental)

                                if (added) {
                                    onListingAdded()
                                } else {
                                    publishError =
                                        "Unable to publish listing. " +
                                                "Please check your information."
                                }
                            } finally {
                                isPublishing = false
                            }
                        }
                    }
                }
            },

            modifier = Modifier.fillMaxWidth(),

            enabled = !isPublishing &&
                    !isPropertyLocationLoading &&
                    !viewModel.isGeocodingLoading &&
                    !showLocationConfirmation &&
                    viewModel.databaseReady,

            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {

            Text(
                text = if (isPublishing) "Publishing..." else "Publish Listing",
                style = StayMateSemiBold15,
            )
        }

        // =====================================
        // PUBLISH FEEDBACK
        // =====================================

        if (publishError.isNotBlank()) {

            Text(
                text = publishError,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )
    }
}


// =====================================
// REUSABLE SECTION HEADING
// =====================================

@Composable
private fun ListingSectionTitle(
    title: String
) {
    Text(
        text = title,
        style = StayMateSemiBold18,
        color = MaterialTheme.colorScheme.onSurface
    )
}


// =====================================
// REUSABLE COMPACT RADIO BUTTON
// =====================================

@Composable
private fun CompactRadioOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .heightIn(min = 44.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        RadioButton(
            selected = selected,
            onClick = null,
            modifier = Modifier.size(40.dp),
            colors = RadioButtonDefaults.colors(
                selectedColor = MaterialTheme.colorScheme.primary
            )
        )

        Text(
            text = label,
            style = StayMateText13,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
