package com.example.a212411_nurainanabiha_norizal_Project2.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.example.a212411_nurainanabiha_norizal_Project2.data.DistanceUtils
import com.example.a212411_nurainanabiha_norizal_Project2.data.NearbyFacility
import com.example.a212411_nurainanabiha_norizal_Project2.ui.theme.*
import com.example.a212411_nurainanabiha_norizal_Project2.viewmodel.StayMateViewModel

import kotlin.math.roundToInt

// ============================================================
// NEARBY FACILITIES SCREEN
// ============================================================

@Composable
fun NearbyFacilitiesScreen(
    rentalId: Int,
    viewModel: StayMateViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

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

    val radiusLabel = formatFacilityRadius(selectedRadius)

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
            .padding(horizontal = 16.dp)
            .padding(top = 4.dp, bottom = 4.dp)
    ) {

        // =====================================
        // SCREEN HEADER
        // =====================================

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = onBackClick
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onSurface
                )
            }

            Text(
                text = "Nearby Facilities",
                style = MaterialTheme.typography.displaySmall,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )
        }

        // =====================================
        // RENTAL AVAILABILITY
        // =====================================

        if (rental == null) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                if (viewModel.isRentalLoading) {

                    FacilityLoadingState(
                        title = "Loading Rental",
                        description = "Retrieving rental information."
                    )

                } else {

                    FacilityStateContent(
                        icon = Icons.Default.Home,
                        title = "Listing Unavailable",
                        description = "Rental listing is unavailable."
                    )
                }
            }

            return@Column
        }

        // =====================================
        // PROPERTY COORDINATE VALIDATION
        // =====================================

        val hasValidLocation =
            DistanceUtils.isValidLocation(
                rental.latitude,
                rental.longitude
            )

        // =====================================
        // SCROLLABLE SCREEN CONTENT
        // =====================================

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                top = 4.dp,
                bottom = 12.dp
            )
        ) {

            // =====================================
            // PROPERTY INFORMATION & SEARCH RADIUS
            // =====================================

            item {
                FacilityPropertyCard(
                    propertyName = rental.name,
                    propertyAddress = rental.address.ifBlank {
                        rental.locationRange
                    },
                    selectedRadius = selectedRadius,
                    radiusOptions = radiusOptions,
                    showRadiusOptions = hasValidLocation,
                    onRadiusSelected = { radius ->

                        // Local filtering only.
                        // No additional API request.

                        selectedRadius = radius
                    }
                )
            }

            if (!hasValidLocation) {

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 240.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        FacilityStateContent(
                            icon = Icons.Default.LocationOff,
                            title = "Location Unavailable",
                            description = "Property coordinates are unavailable."
                        )
                    }
                }

            } else {

                // =====================================
                // CATEGORY FILTERS
                // =====================================

                if (viewModel.hasLoadedFacilities) {

                    item {
                        FacilityCategoryFilters(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onCategorySelected = { category ->

                                selectedCategory = category
                            }
                        )
                    }
                }

                // =====================================
                // FACILITY RESULTS
                // =====================================

                when {

                    // =====================================
                    // LOADING STATE
                    // =====================================

                    viewModel.isFacilitiesLoading -> {

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillParentMaxHeight(0.55f)
                                    .heightIn(min = 220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                FacilityLoadingState(
                                    title = "Finding Nearby Facilities",
                                    description = "Discovering facilities around this rental property."
                                )
                            }
                        }
                    }

                    // =====================================
                    // ERROR STATE
                    // =====================================

                    viewModel.facilitiesError.isNotBlank() -> {

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillParentMaxHeight(0.55f)
                                    .heightIn(min = 240.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                FacilityStateContent(
                                    icon = Icons.Default.ErrorOutline,
                                    title = "Unable to Find Facilities",
                                    description = viewModel.facilitiesError,
                                    isError = true,
                                    actionLabel = "Retry",
                                    actionIcon = Icons.Default.Refresh,
                                    onAction = {

                                        viewModel.loadNearbyFacilities(
                                            rental = rental
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // =====================================
                    // INITIAL STATE
                    // =====================================

                    !viewModel.hasLoadedFacilities -> {

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillParentMaxHeight(0.55f)
                                    .heightIn(min = 260.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                FacilityStateContent(
                                    icon = Icons.Default.LocationOn,
                                    title = "Explore Nearby Facilities",
                                    description = "Discover shops, restaurants, clinics and other facilities around this rental property.",
                                    actionLabel = "Find Nearby Facilities",
                                    actionIcon = Icons.Default.Search,
                                    onAction = {

                                        viewModel.loadNearbyFacilities(
                                            rental = rental
                                        )
                                    }
                                )
                            }
                        }
                    }

                    // =====================================
                    // EMPTY RESULTS
                    // =====================================

                    filteredFacilities.isEmpty() -> {

                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillParentMaxHeight(0.40f)
                                    .heightIn(min = 220.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                FacilityStateContent(
                                    icon = Icons.Default.SearchOff,
                                    title = "No Facilities Found",
                                    description = if (
                                        selectedCategory == "All"
                                    ) {
                                        "No facilities found within $radiusLabel."
                                    } else {
                                        "No $selectedCategory facilities found within $radiusLabel."
                                    },
                                    supportingText = "Try increasing the search radius or selecting another category."
                                )
                            }
                        }
                    }

                    // =====================================
                    // SUCCESSFUL RESULTS
                    // =====================================

                    else -> {

                        item {
                            FacilityResultsHeader(
                                facilityCount = filteredFacilities.size,
                                radiusLabel = radiusLabel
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

        if (hasValidLocation) {
            FacilityAttribution(
                onAttributionClick = {

                    uriHandler.openUri(
                        "https://www.openstreetmap.org/copyright"
                    )
                }
            )
        }
    }
}

// ============================================================
// PROPERTY INFORMATION CARD
// ============================================================

@Composable
private fun FacilityPropertyCard(
    propertyName: String,
    propertyAddress: String,
    selectedRadius: Int,
    radiusOptions: List<Int>,
    showRadiusOptions: Boolean,
    onRadiusSelected: (Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surfaceContainerLowest
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // PROPERTY NAME

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FacilityIconBox(
                    icon = Icons.Default.Home,
                    size = 42
                )

                Text(
                    text = propertyName,
                    style = StayMateBold17,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            // PROPERTY ADDRESS

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = propertyAddress,
                    style = StayMateText13,
                    color = colors.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
            }

            if (showRadiusOptions) {

                HorizontalDivider(
                    color = colors.outlineVariant
                )

                // SEARCH RADIUS

                Text(
                    text = "Search Radius",
                    style = StayMateSemiBold15,
                    color = colors.onSurface
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    radiusOptions.forEach { radius ->

                        val selected = selectedRadius == radius

                        FilterChip(
                            selected = selected,
                            onClick = {
                                onRadiusSelected(radius)
                            },
                            modifier = Modifier.weight(1f),
                            label = {
                                Text(
                                    text = formatFacilityRadius(radius),
                                    style = StayMateSemiBold14,
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = TextAlign.Center
                                )
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor =
                                    colors.surfaceContainerLowest,
                                labelColor = colors.primary,
                                selectedContainerColor = colors.primary,
                                selectedLabelColor = colors.onPrimary
                            )
                        )
                    }
                }
            }
        }
    }
}

// ============================================================
// FACILITY CATEGORY FILTERS
// ============================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FacilityCategoryFilters(
    categories: List<String>,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Facility Category",
            style = StayMateBold18,
            color = colors.onSurface
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {

            categories.forEach { category ->

                val selected = selectedCategory == category

                FilterChip(
                    selected = selected,
                    onClick = {
                        onCategorySelected(category)
                    },
                    label = {
                        Text(
                            text = category,
                            style = StayMateText13
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = getFacilityCategoryIcon(
                                category
                            ),
                            contentDescription = null,
                            tint = if (selected) {
                                colors.onPrimary
                            } else {
                                colors.primary
                            },
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    shape = RoundedCornerShape(8.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor =
                            colors.surfaceContainerLowest,
                        labelColor = colors.primary,
                        selectedContainerColor = colors.primary,
                        selectedLabelColor = colors.onPrimary
                    )
                )
            }
        }
    }
}

// ============================================================
// FACILITY RESULTS HEADER
// ============================================================

@Composable
private fun FacilityResultsHeader(
    facilityCount: Int,
    radiusLabel: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Nearby Facilities",
                style = StayMateBold18,
                color = colors.onSurface,
                modifier = Modifier.weight(1f)
            )

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = colors.primaryContainer
            ) {
                Text(
                    text = "$facilityCount found",
                    style = StayMateSemiBold12,
                    color = colors.onPrimaryContainer,
                    modifier = Modifier.padding(
                        horizontal = 9.dp,
                        vertical = 5.dp
                    )
                )
            }
        }

        Text(
            text = "Within $radiusLabel of the rental property",
            style = StayMateText13,
            color = colors.onSurfaceVariant
        )
    }
}

// ============================================================
// REUSABLE FACILITY CARD
// ============================================================

@Composable
private fun NearbyFacilityCard(
    facility: NearbyFacility
) {
    val colors = MaterialTheme.colorScheme

    OutlinedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        ),
        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surfaceContainerLowest
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // FACILITY CATEGORY ICON

            FacilityIconBox(
                icon = getFacilityCategoryIcon(
                    facility.category
                ),
                size = 44
            )

            // FACILITY NAME AND CATEGORY

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = facility.name,
                    style = StayMateSemiBold15,
                    color = colors.onSurface
                )

                Text(
                    text = facility.category,
                    style = StayMateText13,
                    color = colors.onSurfaceVariant
                )
            }

            // DISTANCE FROM RENTAL PROPERTY

            Text(
                text = formatFacilityDistance(
                    facility.distanceKm
                ),
                style = StayMateSemiBold14,
                color = colors.primary
            )
        }
    }
}

// ============================================================
// REUSABLE FACILITY ICON BOX
// ============================================================

@Composable
private fun FacilityIconBox(
    icon: ImageVector,
    size: Int = 44
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = colors.primaryContainer
    ) {
        Box(
            modifier = Modifier.size(size.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// ============================================================
// INITIAL, EMPTY AND ERROR STATE
// ============================================================

@Composable
private fun FacilityStateContent(
    icon: ImageVector,
    title: String,
    description: String,
    supportingText: String? = null,
    isError: Boolean = false,
    actionLabel: String? = null,
    actionIcon: ImageVector? = null,
    onAction: (() -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        // STATE ICON

        Surface(
            shape = CircleShape,
            color = if (isError) {
                colors.errorContainer
            } else {
                colors.primaryContainer
            }
        ) {
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isError) {
                        colors.error
                    } else {
                        colors.primary
                    },
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // STATE TITLE

        Text(
            text = title,
            style = StayMateBold18,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )

        // STATE DESCRIPTION

        Text(
            text = description,
            style = StayMateText15,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // OPTIONAL SUPPORTING TEXT

        if (!supportingText.isNullOrBlank()) {
            Text(
                text = supportingText,
                style = StayMateText13,
                color = colors.secondary,
                textAlign = TextAlign.Center
            )
        }

        // OPTIONAL ACTION BUTTON

        if (
            actionLabel != null &&
            onAction != null
        ) {

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Button(
                onClick = onAction,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp),
                shape = RoundedCornerShape(10.dp)
            ) {
                if (actionIcon != null) {
                    Icon(
                        imageVector = actionIcon,
                        contentDescription = null,
                        modifier = Modifier.size(19.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )
                }

                Text(
                    text = actionLabel,
                    style = StayMateSemiBold14
                )
            }
        }
    }
}

// ============================================================
// LOADING STATE
// ============================================================

@Composable
private fun FacilityLoadingState(
    title: String,
    description: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        CircularProgressIndicator(
            modifier = Modifier.size(44.dp),
            color = colors.primary,
            strokeWidth = 4.dp
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Text(
            text = title,
            style = StayMateBold18,
            color = colors.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = StayMateText15,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Text(
            text = "This may take a moment.",
            style = StayMateText13,
            color = colors.secondary,
            textAlign = TextAlign.Center
        )
    }
}

// ============================================================
// DISTANCE DISCLAIMER AND OPENSTREETMAP ATTRIBUTION
// ============================================================

@Composable
private fun FacilityAttribution(
    onAttributionClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        HorizontalDivider(
            color = colors.outlineVariant
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )

            Text(
                text = "Distances are measured in a straight line from the rental property.",
                style = StayMateText12,
                color = colors.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
        }

        TextButton(
            onClick = onAttributionClick
        ) {
            Text(
                text = "© OpenStreetMap contributors",
                style = StayMateText12,
                color = colors.primary
            )
        }
    }
}

// ============================================================
// FACILITY CATEGORY ICONS
// ============================================================

private fun getFacilityCategoryIcon(
    category: String
): ImageVector {

    return when (category) {

        "All" ->
            Icons.Default.Apps

        "Food & Drinks" ->
            Icons.Default.Restaurant

        "Shopping" ->
            Icons.Default.ShoppingCart

        "Healthcare" ->
            Icons.Default.LocalHospital

        "Transport" ->
            Icons.Default.DirectionsBus

        "Banking" ->
            Icons.Default.AccountBalance

        "Laundry" ->
            Icons.Default.LocalLaundryService

        else ->
            Icons.Default.Place
    }
}

// ============================================================
// FORMAT SEARCH RADIUS
// ============================================================

private fun formatFacilityRadius(
    radiusMeters: Int
): String {

    return if (radiusMeters < 1000) {

        "$radiusMeters m"

    } else {

        "${radiusMeters / 1000} km"
    }
}

// ============================================================
// FORMAT FACILITY DISTANCE
// ============================================================

private fun formatFacilityDistance(
    distanceKm: Double
): String {

    return if (distanceKm < 1.0) {

        "${(distanceKm * 1000).roundToInt()} m"

    } else {

        DistanceUtils.formatDistance(distanceKm)
    }
}