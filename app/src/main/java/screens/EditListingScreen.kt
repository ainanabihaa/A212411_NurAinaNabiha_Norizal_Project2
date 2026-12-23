package com.example.a212411_nurainanabiha_norizal_Project2.screens

import android.Manifest
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.LocationRepository
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch


// ============================================================
// EDIT LISTING SCREEN
// ============================================================

@Composable
fun EditListingScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit
) {

    val rental = viewModel.getRental(rentalId)

    // ========================================================
    // ACCESS VALIDATION
    // ========================================================

    if (
        rental == null ||
        rental.isDemo ||
        rental.ownerUid != viewModel.currentUserUid
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            ListingFormHeader(
                title = "Edit Rental Listing",
                onBackClick = onBackClick
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = "Listing unavailable or access denied.",
                    style = StayMateText15,
                    color = MaterialTheme.colorScheme.error
                )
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

    // ========================================================
    // PRE-FILLED FORM STATE
    // ========================================================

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

    // ========================================================
    // DISCARD CONFIRMATION
    // ========================================================

    val exit: () -> Unit = {

        if (!busy) {
            discard = true
        }
    }

    BackHandler {

        exit()
    }

    if (discard) {

        ListingDiscardDialog(
            title = "Discard Changes?",
            description = "You have unsaved changes. Your changes will not be saved if you leave.",
            onDismiss = {
                discard = false
            },
            onConfirm = {
                onBackClick()
            }
        )
    }

    // ========================================================
    // PROPERTY LOCATION DETECTION
    // ========================================================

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

                val resolved =
                    viewModel.resolvePropertyAddress(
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

    val permission =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            if (repository.hasFineLocationPermission()) {

                detectLocation()

            } else {

                error =
                    "Precise location permission is required."
            }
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
            title = "Edit Rental Listing",
            onBackClick = exit,
            enabled = !busy
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 20.dp),
            verticalArrangement =
                Arrangement.spacedBy(10.dp)
        ) {

            // ================================================
            // PROPERTY INFORMATION
            // ================================================

            ListingFormSectionTitle(
                title = "Property Information"
            )

            ListingFormField(
                label = "Property Name",
                value = name,
                onValueChange = {
                    name = it
                },
                placeholder = "Enter property name",
                enabled = !busy
            )

            HorizontalDivider()

            // ================================================
            // PROPERTY LOCATION
            // ================================================

            ListingFormSectionTitle(
                title = "Property Location"
            )

            ListingFormField(
                label = "Property Address",
                value = address,
                onValueChange = {

                    address = it
                    confirmed = false
                },
                placeholder = "Enter property address",
                enabled = !busy,
                singleLine = false,
                minLines = 2,
                maxLines = 5
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                ListingFormField(
                    label = "Latitude",
                    value = lat,
                    onValueChange = {

                        lat = it
                        confirmed = false
                    },
                    placeholder = "Latitude",
                    modifier = Modifier.weight(1f),
                    enabled = !busy
                )

                ListingFormField(
                    label = "Longitude",
                    value = lng,
                    onValueChange = {

                        lng = it
                        confirmed = false
                    },
                    placeholder = "Longitude",
                    modifier = Modifier.weight(1f),
                    enabled = !busy
                )
            }

            Text(
                text = "Use GPS only when you are at the rental property, or enter its actual coordinates.",
                style = StayMateText13,
                color = MaterialTheme.colorScheme.secondary
            )

            // ================================================
            // GPS ACTION
            // ================================================

            OutlinedButton(
                onClick = {

                    if (
                        repository.hasFineLocationPermission()
                    ) {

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
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),
                shape = RoundedCornerShape(10.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.MyLocation,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Detect Property Location",
                    style = StayMateSemiBold14
                )
            }

            // ================================================
            // LOCATION CONFIRMATION
            // ================================================

            val validConfirmedLocation =
                confirmed &&
                        address.isNotBlank() &&
                        DistanceUtils.isValidLocation(
                            lat.toDoubleOrNull(),
                            lng.toDoubleOrNull()
                        )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    if (validConfirmedLocation) {
                        MaterialTheme.colorScheme.tertiary
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                ),
                colors = CardDefaults.outlinedCardColors(
                    containerColor =
                        if (validConfirmedLocation) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerLowest
                        }
                )
            ) {

                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Checkbox(
                            checked = confirmed,
                            onCheckedChange = {
                                confirmed = it
                            },
                            enabled = !busy
                        )

                        Text(
                            text = "I confirm this address and coordinates identify the rental property.",
                            style = StayMateText13,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 6.dp),
                            color = if (validConfirmedLocation) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    }

                    if (validConfirmedLocation) {

                        Row(
                            modifier = Modifier.padding(
                                start = 8.dp,
                                bottom = 4.dp
                            ),
                            verticalAlignment =
                                Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(17.dp)
                            )

                            Text(
                                text = "Property location confirmed",
                                style = StayMateSemiBold13,
                                color =
                                    MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            HorizontalDivider()

            // ================================================
            // RENTAL DETAILS
            // ================================================

            ListingFormSectionTitle(
                title = "Rental Details"
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                ListingFormField(
                    label = "Monthly Rent (RM)",
                    value = price,
                    onValueChange = {
                        price = it
                    },
                    placeholder = "e.g. 250",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    enabled = !busy
                )

                ListingFormField(
                    label = "Deposit (RM)",
                    value = deposit,
                    onValueChange = {
                        deposit = it
                    },
                    placeholder = "e.g. 500",
                    modifier = Modifier.weight(1f),
                    keyboardType = KeyboardType.Number,
                    enabled = !busy
                )
            }

            ListingFormField(
                label = "Number of Bathrooms",
                value = bathrooms,
                onValueChange = {
                    bathrooms = it
                },
                placeholder = "e.g. 2",
                keyboardType = KeyboardType.Number,
                enabled = !busy
            )

            HorizontalDivider()

            // ================================================
            // FACILITIES
            // ================================================

            ListingFormSectionTitle(
                title = "Facilities"
            )

            ListingFacilitiesFields(
                furnishing = furnishing,
                onFurnishingChange = {
                    furnishing = it
                },
                wifi = wifi,
                onWifiChange = {
                    wifi = it
                },
                enabled = !busy
            )

            HorizontalDivider()

            // ================================================
            // READ-ONLY LISTING CONFIGURATION
            // ================================================

            ListingFormSectionTitle(
                title = "Listing Configuration"
            )

            OutlinedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant
                ),
                colors = CardDefaults.outlinedCardColors(
                    containerColor =
                        MaterialTheme.colorScheme.secondaryContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Group,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        Text(
                            text = "Tenant Preference",
                            style = StayMateText13,
                            modifier = Modifier.weight(1f),
                            color =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Text(
                            text = rental.tenantPreference,
                            style = StayMateSemiBold14,
                            color =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )

                        Text(
                            text = "Rooms",
                            style = StayMateText13,
                            modifier = Modifier.weight(1f),
                            color =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Text(
                            text = "${rental.rooms.size} " +
                                    if (rental.rooms.size == 1) {
                                        "Room"
                                    } else {
                                        "Rooms"
                                    },
                            style = StayMateSemiBold14,
                            color =
                                MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    Text(
                        text = "Rooms are managed separately in Manage Rooms.",
                        style = StayMateText13,
                        color =
                            MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            // ================================================
            // SERVER CONNECTION STATUS
            // ================================================

            if (!viewModel.canEditRental(rental)) {

                Text(
                    text = "Connect to the server to save changes.",
                    style = StayMateText13,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // ================================================
            // ERROR FEEDBACK
            // ================================================

            if (error.isNotBlank()) {

                ListingFormError(error)
            }

            // ================================================
            // SAVE CHANGES
            // ================================================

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
                            "Please enter valid property details and confirm the location."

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

                                val success =
                                    viewModel.updateRental(
                                        rentalId,
                                        updated
                                    )

                                if (success) {

                                    onBackClick()

                                } else {

                                    error =
                                        "Unable to save changes. Check your connection and ownership."
                                }

                            } finally {

                                busy = false
                            }
                        }
                    }
                },
                enabled =
                    !busy && viewModel.canEditRental(rental),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                shape = RoundedCornerShape(10.dp)
            ) {

                if (busy) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                }

                Text(
                    text = if (busy) {
                        "Please wait..."
                    } else {
                        "Save Changes"
                    },
                    style = StayMateSemiBold15
                )
            }
        }
    }
}