package com.example.a212411_nurainanabiha_norizal_Project2.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

import com.example.a212411_nurainanabiha_norizal_Project2.R
import com.example.a212411_nurainanabiha_norizal_Project2.data.Rental
import com.example.a212411_nurainanabiha_norizal_Project2.data.Room
import com.example.a212411_nurainanabiha_norizal_Project2.data.LocationPoint
import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.CampusLocation
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.LocationRepository
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch


// ============================================================
// ADD LISTING SCREEN
// ============================================================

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

    // ========================================================
    // FORM STATE
    // ========================================================

    var name by rememberSaveable { mutableStateOf("") }
    var location by rememberSaveable { mutableStateOf("") }
    var locationMode by rememberSaveable { mutableStateOf("manual") }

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

    var manualLatitude by rememberSaveable { mutableStateOf("") }
    var manualLongitude by rememberSaveable { mutableStateOf("") }

    var showLocationConfirmation by remember {
        mutableStateOf(false)
    }

    var isPropertyLocationLoading by remember {
        mutableStateOf(false)
    }

    var propertyLocationError by remember {
        mutableStateOf("")
    }

    var price by rememberSaveable { mutableStateOf("") }
    var deposit by rememberSaveable { mutableStateOf("") }
    var bathrooms by rememberSaveable { mutableStateOf("") }

    var furnishing by rememberSaveable {
        mutableStateOf("Fully Furnished")
    }

    var wifi by rememberSaveable {
        mutableStateOf("Available")
    }

    var preference by rememberSaveable {
        mutableStateOf("Female Only")
    }

    var capacities by rememberSaveable {
        mutableStateOf(listOf(2))
    }

    var attemptedSubmit by rememberSaveable {
        mutableStateOf(false)
    }

    var publishError by remember { mutableStateOf("") }

    var showDiscardConfirmation by remember {
        mutableStateOf(false)
    }

    DisposableEffect(viewModel) {

        viewModel.clearGeocodingResults()

        onDispose {
            viewModel.clearGeocodingResults()
        }
    }

    // ========================================================
    // PROPERTY LOCATION
    // ========================================================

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

                pendingPropertyAddress = try {

                    viewModel.resolvePropertyAddress(
                        latitude = detectedLocation.latitude,
                        longitude = detectedLocation.longitude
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

    // ========================================================
    // VALIDATION
    // ========================================================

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
        location.isBlank() || !hasConfirmedPropertyLocation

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

    val locationControlsEnabled =
        !isPropertyLocationLoading &&
                !viewModel.isGeocodingLoading &&
                !isPublishing &&
                !showLocationConfirmation

    // ========================================================
    // LOCATION CONFIRMATION DIALOG
    // ========================================================

    if (showLocationConfirmation) {

        val pendingLocation = pendingPropertyLocation

        if (pendingLocation != null) {

            ListingLocationDialog(
                address = pendingPropertyAddress,
                onAddressChange = {
                    pendingPropertyAddress = it
                },
                latitude = pendingLocation.latitude,
                longitude = pendingLocation.longitude,
                accuracy = pendingLocation.accuracyMeters?.toInt(),
                onDismiss = {
                    showLocationConfirmation = false
                    pendingPropertyLocation = null
                    pendingPropertyAddress = ""
                },
                onConfirm = {

                    location = pendingPropertyAddress.trim()
                    selectedLatitude = pendingLocation.latitude
                    selectedLongitude = pendingLocation.longitude

                    showLocationConfirmation = false
                    pendingPropertyLocation = null
                    pendingPropertyAddress = ""
                    propertyLocationError = ""

                    viewModel.clearGeocodingResults()
                }
            )
        }
    }

    // ========================================================
    // UNSAVED CHANGES
    // ========================================================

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

    val requestExit: () -> Unit = {

        if (hasUnsavedChanges) {
            showDiscardConfirmation = true
        } else {
            onCancelClick()
        }
    }

    BackHandler(enabled = !showDiscardConfirmation) {
        requestExit()
    }

    if (showDiscardConfirmation) {

        ListingDiscardDialog(
            title = "Discard Listing?",
            description = "You have unsaved changes. Your listing information will not be saved if you leave.",
            onDismiss = {
                showDiscardConfirmation = false
            },
            onConfirm = {
                showDiscardConfirmation = false
                onCancelClick()
            }
        )
    }

    // ========================================================
    // MAIN SCREEN
    // ========================================================

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {

        ListingFormHeader(
            title = "Add Rental Listing",
            onBackClick = requestExit
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // ================================================
            // PROPERTY INFORMATION
            // ================================================

            ListingFormSectionTitle("Property Information")

            ListingFormField(
                label = "Property Name",
                value = name,
                onValueChange = {
                    name = it
                    publishError = ""
                },
                placeholder = "e.g. UKM Student House",
                isError = attemptedSubmit && invalidName,
                errorMessage = "Property name is required."
            )

            HorizontalDivider()

            // ================================================
            // PROPERTY LOCATION
            // ================================================

            ListingFormSectionTitle("Property Location")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                ListingFormOption(
                    label = "Enter Address",
                    icon = Icons.Default.LocationOn,
                    selected = locationMode == "manual",
                    enabled = locationControlsEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = {

                        if (locationMode != "manual") {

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

                ListingFormOption(
                    label = "Use GPS",
                    icon = Icons.Default.MyLocation,
                    selected = locationMode == "gps",
                    enabled = locationControlsEnabled,
                    modifier = Modifier.weight(1f),
                    onClick = {

                        if (locationMode != "gps") {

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

            ListingFormField(
                label = "Property Address",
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
                placeholder = "Enter full property address",
                singleLine = false,
                minLines = 2,
                maxLines = 4,
                enabled =
                    !isPropertyLocationLoading &&
                            !isPublishing &&
                            !showLocationConfirmation,
                isError = attemptedSubmit && location.isBlank(),
                errorMessage = "Property address is required."
            )

            // ================================================
            // ADDRESS SEARCH
            // ================================================

            if (locationMode == "manual") {

                Button(
                    onClick = {

                        selectedLatitude = null
                        selectedLongitude = null
                        propertyLocationError = ""

                        viewModel.searchPropertyAddress(
                            address = location
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp),
                    enabled =
                        location.isNotBlank() &&
                                locationControlsEnabled,
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        text = if (viewModel.isGeocodingLoading) {
                            "Searching Address..."
                        } else {
                            "Search Address"
                        },
                        style = StayMateSemiBold14
                    )
                }

                if (viewModel.isGeocodingLoading) {

                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (viewModel.geocodingError.isNotBlank()) {

                    ListingFormError(viewModel.geocodingError)
                }

                if (
                    viewModel.hasSearchedAddress &&
                    viewModel.geocodingResults.isEmpty()
                ) {

                    Text(
                        text = "No matching address found. Try a more specific address.",
                        style = StayMateText13,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                if (viewModel.geocodingResults.isNotEmpty()) {

                    Text(
                        text = "Matching Addresses",
                        style = StayMateSemiBold15,
                        color = MaterialTheme.colorScheme.onSurface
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
                                        !showLocationConfirmation,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(12.dp)
                        ) {

                            Text(
                                text = result.displayName.orEmpty(),
                                style = StayMateText13
                            )
                        }
                    }
                }

            } else {

                // ============================================
                // GPS LOCATION
                // ============================================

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
                    enabled = locationControlsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Icon(
                        imageVector = Icons.Default.MyLocation,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(Modifier.width(6.dp))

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
            }

            // ================================================
            // CONFIRMED LOCATION
            // ================================================

            if (hasConfirmedPropertyLocation) {

                OutlinedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.tertiary
                    ),
                    colors = CardDefaults.outlinedCardColors(
                        containerColor =
                            MaterialTheme.colorScheme.tertiaryContainer
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(20.dp)
                            )

                            Text(
                                text = "Property location confirmed",
                                style = StayMateSemiBold14,
                                color =
                                    MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }

                        Text(
                            text = location,
                            style = StayMateText13,
                            color =
                                MaterialTheme.colorScheme.onTertiaryContainer
                        )

                        if (locationMode == "gps") {

                            OutlinedButton(
                                onClick = {
                                    selectedLatitude = null
                                    selectedLongitude = null
                                },
                                enabled =
                                    !isPublishing &&
                                            !isPropertyLocationLoading,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor =
                                        MaterialTheme.colorScheme.error
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.error
                                )
                            ) {

                                Text(
                                    text = "Remove GPS Location",
                                    style = StayMateSemiBold14
                                )
                            }
                        }
                    }
                }
            }

            if (
                attemptedSubmit &&
                !hasConfirmedPropertyLocation
            ) {

                ListingFormError(
                    "Please confirm the property location before publishing."
                )
            }

            if (propertyLocationError.isNotBlank()) {

                ListingFormError(propertyLocationError)
            }

            // ================================================
            // MANUAL COORDINATES
            // ================================================

            TextButton(
                onClick = {
                    showManualCoordinates = !showManualCoordinates
                },
                enabled = locationControlsEnabled,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(
                    horizontal = 8.dp,
                    vertical = 4.dp
                )
            ) {

                Text(
                    text = if (showManualCoordinates) {
                        "Hide Manual Coordinates"
                    } else {
                        "Enter Coordinates Manually"
                    },
                    style = StayMateSemiBold14
                )
            }

            if (showManualCoordinates) {

                Text(
                    text = "Use this option if address search or GPS is unavailable.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    ListingFormField(
                        label = "Latitude",
                        value = manualLatitude,
                        onValueChange = {
                            manualLatitude = it
                        },
                        placeholder = "Latitude",
                        modifier = Modifier.weight(1f),
                        enabled =
                            !isPublishing &&
                                    !isPropertyLocationLoading &&
                                    !showLocationConfirmation
                    )

                    ListingFormField(
                        label = "Longitude",
                        value = manualLongitude,
                        onValueChange = {
                            manualLongitude = it
                        },
                        placeholder = "Longitude",
                        modifier = Modifier.weight(1f),
                        enabled =
                            !isPublishing &&
                                    !isPropertyLocationLoading &&
                                    !showLocationConfirmation
                    )
                }

                OutlinedButton(
                    onClick = {

                        val latitude = manualLatitude.toDoubleOrNull()
                        val longitude = manualLongitude.toDoubleOrNull()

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

                            pendingPropertyAddress = location.trim()
                            showLocationConfirmation = true

                        } else {

                            propertyLocationError =
                                "Please enter valid latitude and longitude."
                        }
                    },
                    enabled =
                        location.isNotBlank() &&
                                locationControlsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Text(
                        text = "Verify Coordinates",
                        style = StayMateSemiBold14
                    )
                }
            }

            // ================================================
            // NEAREST CAMPUS PREVIEW
            // ================================================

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

                val nearestCampus =
                    CampusLocation.campuses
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

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color =
                            MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(26.dp)
                            )

                            Column(
                                verticalArrangement =
                                    Arrangement.spacedBy(3.dp)
                            ) {

                                Text(
                                    text = "Nearest UKM Campus",
                                    style = StayMateText13,
                                    color =
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Text(
                                    text = result.first.name,
                                    style = StayMateBold18,
                                    color =
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )

                                Text(
                                    text = "${DistanceUtils.formatDistance(result.second)} from campus",
                                    style = StayMateSemiBold14,
                                    color =
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }

            } else {

                Text(
                    text = "Nearest UKM campus will be calculated when property coordinates are available.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            Text(
                text = "© OpenStreetMap contributors",
                style = StayMateText12,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider()

            // ================================================
            // RENTAL DETAILS
            // ================================================

            ListingFormSectionTitle("Rental Details")

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                ListingFormField(
                    label = "Monthly Rent (RM)",
                    value = price,
                    onValueChange = { input ->
                        price = input.filter { it.isDigit() }.take(8)
                        publishError = ""
                    },
                    placeholder = "e.g. 250",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    isError = attemptedSubmit && invalidPrice,
                    errorMessage = "Enter rent above RM0."
                )

                ListingFormField(
                    label = "Deposit (RM)",
                    value = deposit,
                    onValueChange = { input ->
                        deposit = input.filter { it.isDigit() }.take(8)
                        publishError = ""
                    },
                    placeholder = "e.g. 500",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    isError = attemptedSubmit && invalidDeposit,
                    errorMessage = "Enter a valid deposit."
                )
            }

            ListingFormField(
                label = "Number of Bathrooms",
                value = bathrooms,
                onValueChange = { input ->
                    bathrooms = input.filter { it.isDigit() }.take(2)
                    publishError = ""
                },
                placeholder = "e.g. 2",
                keyboardType = KeyboardType.Number,
                isError = attemptedSubmit && invalidBathrooms,
                errorMessage = "Enter at least 1 bathroom."
            )

            HorizontalDivider()

            // ================================================
            // FACILITIES
            // ================================================

            ListingFormSectionTitle("Facilities")

            ListingFacilitiesFields(
                furnishing = furnishing,
                onFurnishingChange = {
                    furnishing = it
                },
                wifi = wifi,
                onWifiChange = {
                    wifi = it
                },
                enabled = !isPublishing
            )

            HorizontalDivider()

            // ================================================
            // TENANT PREFERENCE
            // ================================================

            ListingFormSectionTitle("Tenant Preference")

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                ListingFormOption(
                    label = "Male Only",
                    selected = preference == "Male Only",
                    modifier = Modifier.weight(1f),
                    enabled = !isPublishing,
                    onClick = {
                        preference = "Male Only"
                    }
                )

                ListingFormOption(
                    label = "Female Only",
                    selected = preference == "Female Only",
                    modifier = Modifier.weight(1f),
                    enabled = !isPublishing,
                    onClick = {
                        preference = "Female Only"
                    }
                )
            }

            HorizontalDivider()

            // ================================================
            // ROOM CONFIGURATION
            // ================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Room Configuration",
                    style = StayMateBold18,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    Text(
                        text = "${capacities.size} " +
                                if (capacities.size == 1) "Room" else "Rooms",
                        style = StayMateSemiBold13,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        )
                    )
                }
            }

            Text(
                text = "Set the maximum number of occupants for each room.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            // TOTAL CAPACITY

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {

                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Total Capacity",
                        style = StayMateSemiBold15,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )

                    Text(
                        text = "${capacities.sum()} occupants",
                        style = StayMateBold17,
                        color =
                            MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // ROOM CARDS

            capacities.forEachIndexed { index, capacity ->

                ListingRoomCapacityCard(
                    roomName = "Room ${index + 1}",
                    capacity = capacity,
                    enabled = !isPublishing,
                    onDecrease = {

                        if (capacity > 1) {

                            capacities = capacities.toMutableList()
                                .apply {
                                    this[index] = capacity - 1
                                }
                        }
                    },
                    onIncrease = {

                        if (capacity < 6) {

                            capacities = capacities.toMutableList()
                                .apply {
                                    this[index] = capacity + 1
                                }
                        }
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                OutlinedButton(
                    onClick = {

                        if (capacities.size > 1) {
                            capacities = capacities.dropLast(1)
                        }
                    },
                    enabled =
                        capacities.size > 1 && !isPublishing,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {

                    Text(
                        text = "Remove Room",
                        style = StayMateSemiBold12
                    )
                }

                Button(
                    onClick = {

                        if (capacities.size < 8) {
                            capacities = capacities + 2
                        }
                    },
                    enabled =
                        capacities.size < 8 && !isPublishing,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(10.dp)
                ) {

                    Text(
                        text = "+ Add Room",
                        style = StayMateSemiBold14
                    )
                }
            }

            Text(
                text = "Up to 8 rooms. Each room supports 1–6 occupants. Remove Room removes the last room.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider()

            // ================================================
            // PUBLISH ERROR
            // ================================================

            if (publishError.isNotBlank()) {

                ListingFormError(publishError)
            }

            // ================================================
            // PUBLISH LISTING
            // ================================================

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

                            val newRooms =
                                capacities.mapIndexed { index, capacity ->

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
                                imageRes = R.drawable.vistabangiahmad,
                                bedrooms = "${newRooms.size} Bedrooms",
                                bathrooms = "$bathroomCount Bathrooms",
                                housemates = "0 Housemates",
                                furnishing = furnishing,
                                wifi = wifi,
                                deposit = "RM$rentalDeposit",
                                rooms = newRooms,
                                tenantPreference = preference,
                                address = location.trim(),
                                latitude = selectedLatitude,
                                longitude = selectedLongitude
                            )

                            isPublishing = true

                            coroutineScope.launch {

                                try {

                                    val added =
                                        viewModel.addRental(newRental)

                                    if (added) {

                                        onListingAdded()

                                    } else {

                                        publishError =
                                            "Unable to publish listing. Please check your information."
                                    }

                                } finally {

                                    isPublishing = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                enabled =
                    locationControlsEnabled &&
                            viewModel.databaseReady,
                shape = RoundedCornerShape(10.dp)
            ) {

                if (isPublishing) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(Modifier.width(8.dp))
                }

                Text(
                    text = if (isPublishing) {
                        "Publishing..."
                    } else {
                        "Publish Listing"
                    },
                    style = StayMateSemiBold15
                )
            }
        }
    }
}


// ============================================================
// SHARED LISTING HEADER
// ============================================================

@Composable
internal fun ListingFormHeader(
    title: String,
    onBackClick: () -> Unit,
    enabled: Boolean = true
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceContainerLowest
    ) {

        Column {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 4.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 4.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                IconButton(
                    onClick = onBackClick,
                    enabled = enabled
                ) {

                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = title,
                    style = StayMateBold21,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant
            )
        }
    }
}


// ============================================================
// SHARED SECTION HEADING
// ============================================================

@Composable
internal fun ListingFormSectionTitle(
    title: String
) {

    Text(
        text = title,
        style = StayMateBold18,
        color = MaterialTheme.colorScheme.onSurface
    )
}


// ============================================================
// SHARED INPUT FIELD
// ============================================================

@Composable
internal fun ListingFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    enabled: Boolean = true,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4,
    keyboardType: KeyboardType = KeyboardType.Text,
    isError: Boolean = false,
    errorMessage: String = ""
) {

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSurface
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {

                Text(
                    text = placeholder,
                    style = StayMateText15
                )
            },
            textStyle = StayMateText15,
            enabled = enabled,
            singleLine = singleLine,
            minLines = minLines,
            maxLines = maxLines,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType
            ),
            shape = RoundedCornerShape(10.dp),
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor =
                    MaterialTheme.colorScheme.primary,
                unfocusedBorderColor =
                    MaterialTheme.colorScheme.outline,
                focusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                unfocusedContainerColor =
                    MaterialTheme.colorScheme.surfaceContainerLowest
            )
        )

        if (isError && errorMessage.isNotBlank()) {

            Text(
                text = errorMessage,
                style = StayMateText12,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}


// ============================================================
// SHARED SELECTABLE OPTION
// ============================================================

@Composable
internal fun ListingFormOption(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerLowest
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
    ) {

        Row(
            modifier = Modifier
                .selectable(
                    selected = selected,
                    onClick = onClick,
                    enabled = enabled,
                    role = Role.RadioButton
                )
                .heightIn(min = 46.dp)
                .padding(
                    horizontal = 10.dp,
                    vertical = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(6.dp)
        ) {

            if (icon != null) {

                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )

            } else {

                RadioButton(
                    selected = selected,
                    onClick = null,
                    enabled = enabled
                )
            }

            Text(
                text = label,
                style = if (selected) {
                    StayMateSemiBold14
                } else {
                    StayMateMedium14
                },
                color = if (selected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }
    }
}


// ============================================================
// SHARED FACILITIES FIELDS
// ============================================================

@Composable
internal fun ListingFacilitiesFields(
    furnishing: String,
    onFurnishingChange: (String) -> Unit,
    wifi: String,
    onWifiChange: (String) -> Unit,
    enabled: Boolean
) {

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Text(
            text = "Furnishing",
            style = StayMateSemiBold14
        )

        Column(
            modifier = Modifier.selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            listOf(
                "Fully Furnished",
                "Partially Furnished",
                "Not Furnished"
            ).forEach { option ->

                ListingFormOption(
                    label = option,
                    selected = furnishing == option,
                    enabled = enabled,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = {
                        onFurnishingChange(option)
                    }
                )
            }
        }

        Text(
            text = "Wi-Fi",
            style = StayMateSemiBold14
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            ListingFormOption(
                label = "Available",
                selected = wifi == "Available",
                enabled = enabled,
                modifier = Modifier.weight(1f),
                onClick = {
                    onWifiChange("Available")
                }
            )

            ListingFormOption(
                label = "Not Available",
                selected = wifi == "Not Available",
                enabled = enabled,
                modifier = Modifier.weight(1f),
                onClick = {
                    onWifiChange("Not Available")
                }
            )
        }
    }
}


// ============================================================
// ROOM CAPACITY CARD
// ============================================================

@Composable
private fun ListingRoomCapacityCard(
    roomName: String,
    capacity: Int,
    enabled: Boolean,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor =
                MaterialTheme.colorScheme.surfaceContainerLowest
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {

                Text(
                    text = roomName,
                    style = StayMateSemiBold16
                )

                Text(
                    text = "Maximum occupants",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )
            }

            OutlinedButton(
                onClick = onDecrease,
                enabled = enabled && capacity > 1,
                modifier = Modifier.size(44.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) {

                Text(
                    text = "−",
                    style = StayMateBold20
                )
            }

            Text(
                text = capacity.toString(),
                style = StayMateBold18
            )

            Button(
                onClick = onIncrease,
                enabled = enabled && capacity < 6,
                modifier = Modifier.size(44.dp),
                contentPadding = PaddingValues(0.dp),
                shape = RoundedCornerShape(8.dp)
            ) {

                Text(
                    text = "+",
                    style = StayMateBold20
                )
            }
        }
    }
}


// ============================================================
// SHARED ERROR MESSAGE
// ============================================================

@Composable
internal fun ListingFormError(
    message: String
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.errorContainer
    ) {

        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(18.dp)
            )

            Text(
                text = message,
                style = StayMateText13,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
        }
    }
}


// ============================================================
// PROPERTY LOCATION CONFIRMATION DIALOG
// ============================================================

@Composable
private fun ListingLocationDialog(
    address: String,
    onAddressChange: (String) -> Unit,
    latitude: Double,
    longitude: Double,
    accuracy: Int?,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    Dialog(
        onDismissRequest = onDismiss
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {

            Column(
                modifier = Modifier
                    .heightIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Text(
                    text = "Confirm Property Location",
                    style = StayMateBold20,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = "Please verify the property address and coordinates.",
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary
                )

                ListingFormField(
                    label = "Property Address",
                    value = address,
                    onValueChange = onAddressChange,
                    singleLine = false,
                    minLines = 2,
                    maxLines = 5
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color =
                        MaterialTheme.colorScheme.secondaryContainer
                ) {

                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        ListingCoordinateRow(
                            label = "Latitude",
                            value = latitude.toString()
                        )

                        ListingCoordinateRow(
                            label = "Longitude",
                            value = longitude.toString()
                        )

                        if (accuracy != null) {

                            ListingCoordinateRow(
                                label = "GPS Accuracy",
                                value = "$accuracy m"
                            )
                        }
                    }
                }

                Text(
                    text = "Confirm only if these coordinates represent the actual rental property.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Text(
                            text = "Cancel",
                            style = StayMateSemiBold14
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = address.isNotBlank(),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Text(
                            text = "Confirm",
                            style = StayMateSemiBold14
                        )
                    }
                }
            }
        }
    }
}


// ============================================================
// COORDINATE INFORMATION ROW
// ============================================================

@Composable
private fun ListingCoordinateRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = label,
            style = StayMateText13,
            modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )

        Text(
            text = value,
            style = StayMateSemiBold14,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}


// ============================================================
// SHARED DISCARD CONFIRMATION DIALOG
// ============================================================

@Composable
internal fun ListingDiscardDialog(
    title: String,
    description: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {

    Dialog(
        onDismissRequest = onDismiss
    ) {

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLowest
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    style = StayMateBold20
                )

                Text(
                    text = description,
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.secondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        contentPadding = PaddingValues(
                            horizontal = 8.dp,
                            vertical = 10.dp
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {

                        Text(
                            text = "Keep Editing",
                            style = StayMateSemiBold13
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                MaterialTheme.colorScheme.error,
                            contentColor =
                                MaterialTheme.colorScheme.onError
                        )
                    ) {

                        Text(
                            text = "Discard",
                            style = StayMateSemiBold14
                        )
                    }
                }
            }
        }
    }
}