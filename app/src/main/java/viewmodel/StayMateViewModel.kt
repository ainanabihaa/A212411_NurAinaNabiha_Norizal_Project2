package com.example.a212411_nurainanabiha_norizal_Project2.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.a212411_nurainanabiha_norizal_Project2.data.*
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.StayMateRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.StudentEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.entity.FavoriteEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.mapper.toEntity
import com.example.a212411_nurainanabiha_norizal_Project2.data.mapper.toModel

import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.AuthRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.UserProfileRepository
import android.content.Context
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.CloudRentalRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.mapper.toCloudRental
import kotlin.coroutines.resume
import kotlinx.coroutines.suspendCancellableCoroutine
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.LocationRepository

import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.GeocodingRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.repository.NearbyFacilitiesRepository
import com.example.a212411_nurainanabiha_norizal_Project2.data.remote.model.NominatimResponse

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import retrofit2.HttpException
import java.io.IOException


// Rental enquiry visible to the house representative
data class OwnerRentalEnquiry(
    val rentalId: Int,
    val studentUsername: String,
    val messages: List<ChatMessage>
)


class StayMateViewModel(
    private val repository: StayMateRepository,
    private val context: Context
) : ViewModel() {

    // =====================================
    // RENTAL LISTINGS
    // =====================================

    private val cloudRentalRepository = CloudRentalRepository()

    private val rentalIdManager = RentalIdManager(context)

    // =====================================
    // GPS AND LOCATION
    // =====================================

    private val locationRepository = LocationRepository(context)

    private val geocodingRepository = GeocodingRepository()

    private val nearbyFacilitiesRepository =
        NearbyFacilitiesRepository()

    var currentLocation by mutableStateOf<LocationPoint?>(null)
        private set

    var isLocationLoading by mutableStateOf(false)
        private set

    var locationError by mutableStateOf("")
        private set

    // =====================================
// FORWARD GEOCODING STATE
// =====================================

    var geocodingResults by mutableStateOf<List<NominatimResponse>>(
        emptyList()
    )
        private set

    var isGeocodingLoading by mutableStateOf(false)
        private set

    var geocodingError by mutableStateOf("")
        private set

    var hasSearchedAddress by mutableStateOf(false)
        private set

    private var geocodingJob: Job? = null

    // =====================================
    // NEARBY FACILITIES STATE
    // =====================================

    var nearbyFacilities by mutableStateOf<List<NearbyFacility>>(
        emptyList()
    )
        private set

    var isFacilitiesLoading by mutableStateOf(false)
        private set

    var facilitiesError by mutableStateOf("")
        private set

    var hasLoadedFacilities by mutableStateOf(false)
        private set

    private var facilitiesJob: Job? = null

    private var facilitiesRequestVersion = 0

    private var localRentalIds: Set<Int> = emptySet()

    var rentals by mutableStateOf<List<Rental>>(emptyList())
        private set

    var cloudRentals by mutableStateOf<List<CloudRental>>(emptyList())
        private set

    var isRentalLoading by mutableStateOf(true)
        private set

    var rentalError by mutableStateOf("")
        private set

    val managedRentals: List<Rental>
        get() = rentals.filter { canManage(it) }

    // =====================================
    // CURRENT USER & AUTHENTICATION
    // =====================================

    private val authRepository = AuthRepository()

    private val userProfileRepository = UserProfileRepository()

    var userName by mutableStateOf("Guest")
        private set

    var currentUserProfile by mutableStateOf<UserProfile?>(null)
        private set

    var isAuthLoading by mutableStateOf(false)
        private set

    var authError by mutableStateOf("")
        private set

    val currentUserUid: String?
        get() = currentUserProfile?.uid

    val isLoggedIn: Boolean
        get() = currentUserProfile != null

    fun clearAuthError() {
        authError = ""
    }

    // Temporary case-safe account key for existing Room operations.
    private fun localAccountKey(uid: String): String {
        return "firebase_" + uid.toByteArray(Charsets.UTF_8)
            .joinToString("") { byte ->
                "%02x".format(byte.toInt() and 0xff)
            }
    }

    // =====================================
    // WISHLIST
    // =====================================

    // Observe persistent favorite records from Room.
    private var databaseFavorites by mutableStateOf<
            List<FavoriteEntity>
            >(emptyList())

    private var favoritesReady by mutableStateOf(false)

    // Prevent overlapping database toggle operations.
    private val favoriteMutex = Mutex()

    // Each account has its own wishlist.
    val favoriteRentalIds: Set<Int>
        get() = databaseFavorites
            .filter {
                it.username.equals(userName, ignoreCase = true)
            }
            .map { it.rentalId }
            .toSet()

    // =====================================
    // CHAT HISTORY
    // Key = student username + rental ID
    // =====================================

    var chatHistory by mutableStateOf<
            Map<Pair<String, Int>, List<ChatMessage>>
            >(emptyMap())
        private set

    // =====================================
    // TENANT INVITATIONS
    // =====================================

    var invitations by mutableStateOf<List<TenantInvitation>>(
        emptyList()
    )
        private set

    // =====================================
    // TENANT LEAVE REQUESTS
    // =====================================

    var leaveRequests by mutableStateOf<List<TenantLeaveRequest>>(
        emptyList()
    )
        private set

    // =====================================
    // INITIAL DEMO ACCOUNTS
    // =====================================

    private val initialDemoUsernames: List<String>
        get() = (
                listOf(
                    "Aina",
                    "Nurin",
                    "Sarah",
                    "Adam",
                    "missaisyah",
                    "anitamah",
                    "ahmadhamdan",
                    "ojiedaud"
                ) +
                        rentalList.map { it.posterName } +
                        rentalList.flatMap { rental ->
                            rental.rooms.flatMap { room ->
                                room.occupantUsernames
                            }
                        }
                ).distinctBy { it.lowercase() }

    // Initial demo tenancy categories.
    private fun initialDemoTenantPreference(
        username: String
    ): String? {

        return when (username.lowercase()) {

            "aina", "nurin", "sarah",
            "missaisyah", "anitamah" -> "Female Only"

            "adam", "ahmadhamdan",
            "ojiedaud" -> "Male Only"

            else -> rentalList.firstOrNull { rental ->
                rental.rooms.any { room ->
                    room.occupantUsernames.any {
                        it.equals(username, ignoreCase = true)
                    }
                }
            }?.tenantPreference
        }
    }

    // =====================================
    // DATABASE-BACKED STUDENT ACCOUNTS
    // =====================================

    private var databaseStudents by mutableStateOf<
            List<StudentEntity>
            >(emptyList())

    var databaseReady by mutableStateOf(false)
        private set

    // Retrieve student accounts while preserving
    // the original display name capitalization.
    private val demoUsernames: List<String>
        get() = databaseStudents.map { student ->

            initialDemoUsernames.firstOrNull {
                it.equals(student.username, ignoreCase = true)
            } ?: student.username
        }

    // Retrieve tenant preference from Room data.
    private fun demoTenantPreference(
        username: String
    ): String? {

        return databaseStudents.firstOrNull {
            it.username.equals(username, ignoreCase = true)
        }?.tenantPreference
    }

    // =====================================
    // ROOM DATABASE INITIALIZATION
    // =====================================

    init {
        initializeDatabase()
        observeFavorites()
        restoreSession()
        observeCloudRentals()
    }

    // =====================================
// OBSERVE RENTALS FROM FIRESTORE
// =====================================

    private fun observeCloudRentals() {

        viewModelScope.launch {

            isRentalLoading = true

            try {

                cloudRentalRepository.observeRentals()
                    .collect { listings ->

                        // Store original Firestore data.
                        cloudRentals = listings

                        // Convert Firestore data into existing UI models.
                        rentals = listings.map { cloudRental ->

                            val localId = rentalIdManager.getLocalId(
                                cloudRental.id
                            )

                            cloudRental.toModel(
                                context = context,
                                localId = localId
                            )

                        }.sortedBy { it.id }

                        isRentalLoading = false
                        rentalError = ""

                        android.util.Log.d(
                            "StayMateCloud",
                            "Received ${listings.size} cloud rentals"
                        )

                        android.util.Log.d(
                            "StayMateCloud",
                            "UI updated with ${rentals.size} rentals"
                        )
                    }

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: Exception) {

                isRentalLoading = false
                rentalError = "Unable to load rental listings."

                android.util.Log.e(
                    "StayMateCloud",
                    "Failed to retrieve cloud rentals",
                    e
                )
            }
        }
    }

    fun getDistanceFromUserKm(rental: Rental): Double? {

        if (!locationRepository.hasLocationPermission()) {
            return null
        }

        val userLocation = currentLocation ?: return null

        val rentalLatitude = rental.latitude ?: return null
        val rentalLongitude = rental.longitude ?: return null

        if (!DistanceUtils.isValidLocation(
                rentalLatitude,
                rentalLongitude
            )
        ) {
            return null
        }

        return DistanceUtils.distanceKm(
            fromLatitude = userLocation.latitude,
            fromLongitude = userLocation.longitude,
            toLatitude = rentalLatitude,
            toLongitude = rentalLongitude
        )
    }

    fun getDistanceFromUserText(rental: Rental): String? {

        val distance =
            getDistanceFromUserKm(rental) ?: return null

        return "${DistanceUtils.formatDistance(distance)} from you"
    }

    fun hasLocationPermission(): Boolean {
        return locationRepository.hasLocationPermission()
    }

    fun showLocationPermissionError() {
        currentLocation = null
        locationError = "Location permission was not granted."
    }

    fun refreshCurrentLocation() {

        if (isLocationLoading) return

        viewModelScope.launch {

            isLocationLoading = true
            locationError = ""
            currentLocation = null

            try {

                val location =
                    locationRepository.getCurrentLocation()

                if (location != null) {

                    currentLocation = location

                    android.util.Log.d(
                        "StayMateLocation",
                        "Current location retrieved successfully"
                    )

                } else {

                    locationError =
                        "Unable to get location. Make sure device location is enabled."

                    android.util.Log.w(
                        "StayMateLocation",
                        "Location unavailable"
                    )
                }

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: SecurityException) {

                locationError =
                    "Location permission was not granted."

            } catch (e: Exception) {

                locationError =
                    "Unable to retrieve your current location."

                android.util.Log.e(
                    "StayMateLocation",
                    "Location retrieval failed",
                    e
                )

            } finally {

                isLocationLoading = false
            }
        }
    }

    // =====================================
// FORWARD GEOCODING
// =====================================

    fun searchPropertyAddress(address: String) {

        clearGeocodingResults()

        val cleanAddress = address.trim()

        if (cleanAddress.isBlank()) {

            geocodingError =
                "Please enter the property address."

            return
        }

        geocodingJob = viewModelScope.launch {

            isGeocodingLoading = true

            try {

                geocodingResults =
                    geocodingRepository.searchAddress(
                        address = cleanAddress
                    )

                hasSearchedAddress = true

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                geocodingError =
                    "Unable to connect. Please check your internet connection."

            } catch (e: HttpException) {

                geocodingError = when (e.code()) {

                    429 ->
                        "Too many requests. Please try again later."

                    503 ->
                        "Location service is temporarily unavailable."

                    else ->
                        "Unable to search for the property address."
                }

            } catch (e: Exception) {

                geocodingError =
                    "Something went wrong while searching for the address."

            } finally {

                isGeocodingLoading = false
            }
        }
    }


    // =====================================
    // CLEAR GEOCODING STATE
    // =====================================

    fun clearGeocodingResults() {

        geocodingJob?.cancel()

        geocodingJob = null

        geocodingResults = emptyList()

        geocodingError = ""

        isGeocodingLoading = false

        hasSearchedAddress = false
    }

    // =====================================
    // REVERSE GEOCODING
    // =====================================

    suspend fun resolvePropertyAddress(
        latitude: Double,
        longitude: Double
    ): String {

        val result = geocodingRepository.reverseGeocode(
            latitude = latitude,
            longitude = longitude
        )

        return result.displayName
            ?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException(
                "No address found for this location."
            )
    }

    // =====================================
    // CLEAR NEARBY FACILITIES STATE
    // =====================================

    fun loadNearbyFacilities(
        rental: Rental
    ) {

        if (isFacilitiesLoading) return

        clearNearbyFacilities()

        val latitude = rental.latitude
        val longitude = rental.longitude

        if (
            latitude == null ||
            longitude == null ||
            !DistanceUtils.isValidLocation(
                latitude,
                longitude
            )
        ) {

            facilitiesError =
                "Property location is unavailable."

            return
        }

        val requestVersion =
            facilitiesRequestVersion

        isFacilitiesLoading = true

        facilitiesJob = viewModelScope.launch {

            try {

                val result =
                    nearbyFacilitiesRepository.getNearbyFacilities(
                        latitude = latitude,
                        longitude = longitude
                    )

                if (
                    requestVersion == facilitiesRequestVersion
                ) {

                    nearbyFacilities = result

                    hasLoadedFacilities = true
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IOException) {

                android.util.Log.e(
                    "StayMateFacilities",
                    "Network error while retrieving facilities.",
                    e
                )

                if (
                    requestVersion == facilitiesRequestVersion
                ) {

                    facilitiesError =
                        "Unable to connect to the facility service. Please try again later."
                }

            } catch (e: HttpException) {

                android.util.Log.e(
                    "StayMateFacilities",
                    "Overpass HTTP error: ${e.code()}",
                    e
                )

                if (
                    requestVersion == facilitiesRequestVersion
                ) {

                    facilitiesError = when (e.code()) {

                        429 ->
                            "Too many requests. Please try again later."

                        500, 502, 503, 504 ->
                            "Facility service is temporarily unavailable. Please try again later."

                        else ->
                            "Unable to retrieve nearby facilities (HTTP ${e.code()})."
                    }
                }

            } catch (e: Exception) {

                android.util.Log.e(
                    "StayMateFacilities",
                    "Failed to retrieve nearby facilities.",
                    e
                )

                if (
                    requestVersion == facilitiesRequestVersion
                ) {

                    facilitiesError =
                        "Something went wrong while loading nearby facilities."
                }

            } finally {

                if (
                    requestVersion == facilitiesRequestVersion
                ) {

                    isFacilitiesLoading = false
                }
            }
        }
    }

    // =====================================
    // CLEAR NEARBY FACILITIES STATE
    // =====================================

    fun clearNearbyFacilities() {

        facilitiesRequestVersion++

        facilitiesJob?.cancel()

        facilitiesJob = null

        nearbyFacilities = emptyList()

        facilitiesError = ""

        isFacilitiesLoading = false

        hasLoadedFacilities = false
    }

    // =====================================
    // OBSERVE FAVORITES FROM ROOM
    // =====================================

    private fun observeFavorites() {

        viewModelScope.launch {

            repository.getAllFavorites().collect { favorites ->

                databaseFavorites = favorites
                favoritesReady = true
            }
        }
    }

    // =====================================
    // INITIAL DATA SEEDING AND RETRIEVAL
    // =====================================

    private fun initializeDatabase() {

        viewModelScope.launch {

            try {

                // Prepare existing local student accounts.
                val initialStudents = initialDemoUsernames.map { username ->

                    StudentEntity(
                        username = username.lowercase(),
                        tenantPreference =
                            initialDemoTenantPreference(username)
                    )
                }

                // Preserve existing local rental records
                // for Room wishlist foreign keys.
                val initialRentals = rentalList.map {
                    it.toEntity()
                }

                val initialRooms = rentalList.flatMap { rental ->

                    rental.rooms.map { room ->
                        room.toEntity(rental.id)
                    }
                }

                repository.seedInitialData(
                    students = initialStudents,
                    rentals = initialRentals,
                    rooms = initialRooms
                )

                // Observe local data without overwriting cloud rentals.
                combine(
                    repository.getAllStudents(),
                    repository.getRentalsWithRooms()
                ) { students, rentalRecords ->

                    students to rentalRecords

                }.collect { (students, rentalRecords) ->

                    databaseStudents = students

                    localRentalIds = rentalRecords
                        .map { it.rental.id }
                        .toSet()

                    databaseReady = true
                }

            } catch (e: kotlinx.coroutines.CancellationException) {

                throw e

            } catch (e: Exception) {

                databaseReady = false

                android.util.Log.e(
                    "StayMate",
                    "Failed to initialize local database",
                    e
                )
            }
        }
    }

    // =====================================
// FIREBASE AUTHENTICATION
// =====================================

    fun login(
        email: String,
        password: String
    ) {
        if (isAuthLoading) return

        authError = ""

        if (email.isBlank() || password.isBlank()) {
            authError = "Please enter your email and password."
            return
        }

        isAuthLoading = true

        authRepository.login(email, password)
            .addOnSuccessListener { result ->

                val uid = result.user?.uid

                if (uid == null) {
                    failAuthentication("Unable to retrieve account.")
                } else {
                    loadUserProfile(uid)
                }
            }
            .addOnFailureListener {
                failAuthentication(
                    "Unable to log in. Check your credentials and connection."
                )
            }
    }

// =====================================
// REGISTER
// =====================================

    fun register(
        username: String,
        email: String,
        password: String,
        confirmPassword: String,
        tenantPreference: String
    ) {
        if (isAuthLoading) return

        authError = ""

        val cleanUsername = username.trim()

        when {
            cleanUsername.length !in 3..30 -> {
                authError = "Username must contain 3 to 30 characters."
                return
            }

            cleanUsername.equals("Guest", ignoreCase = true) -> {
                authError = "Please choose another username."
                return
            }

            email.isBlank() -> {
                authError = "Please enter your email."
                return
            }

            password.length < 8 -> {
                authError = "Password must contain at least 8 characters."
                return
            }

            password != confirmPassword -> {
                authError = "Passwords do not match."
                return
            }

            tenantPreference !in listOf("Female Only", "Male Only") -> {
                authError = "Please select your tenant preference."
                return
            }
        }

        isAuthLoading = true

        authRepository.register(email, password)
            .addOnSuccessListener { result ->

                val firebaseUser = result.user

                if (firebaseUser == null) {
                    failAuthentication("Unable to create account.")
                    return@addOnSuccessListener
                }

                val profile = UserProfile(
                    uid = firebaseUser.uid,
                    username = cleanUsername,
                    email = firebaseUser.email ?: email.trim(),
                    tenantPreference = tenantPreference
                )

                userProfileRepository.createProfile(profile)
                    .addOnSuccessListener {
                        loadUserProfile(firebaseUser.uid)
                    }
                    .addOnFailureListener {
                        failAuthentication(
                            "Account created, but profile setup failed. " +
                                    "Please contact support."
                        )
                    }
            }
            .addOnFailureListener {
                failAuthentication(
                    "Registration failed. Check your email, " +
                            "password and internet connection."
                )
            }
    }

// =====================================
// LOAD FIRESTORE USER PROFILE
// =====================================

    private fun loadUserProfile(uid: String) {

        userProfileRepository.getProfile(uid)
            .addOnSuccessListener { document ->

                val profile = document.toObject(UserProfile::class.java)

                if (profile == null || profile.uid != uid) {
                    failAuthentication("Account profile not found.")
                    return@addOnSuccessListener
                }

                if (authRepository.currentUser?.uid != uid) {
                    failAuthentication("Authentication session changed.")
                    return@addOnSuccessListener
                }

                activateUserProfile(profile)
            }
            .addOnFailureListener {
                failAuthentication("Unable to load your account profile.")
            }
    }

// =====================================
// ACTIVATE USER PROFILE
// =====================================

    private fun activateUserProfile(profile: UserProfile) {

        viewModelScope.launch {

            try {
                val accountKey = localAccountKey(profile.uid)

                // Create a local student record for Room foreign keys.
                repository.seedInitialData(
                    students = listOf(
                        StudentEntity(
                            username = accountKey,
                            tenantPreference = profile.tenantPreference
                        )
                    ),
                    rentals = emptyList(),
                    rooms = emptyList()
                )

                if (authRepository.currentUser?.uid != profile.uid) {
                    return@launch
                }

                currentUserProfile = profile
                userName = accountKey

                authError = ""
                isAuthLoading = false

            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                failAuthentication(
                    "Unable to prepare your local account."
                )
            }
        }
    }

    // =====================================
    // RESTORE LOGIN SESSION
    // =====================================

    private fun restoreSession() {

        val firebaseUser = authRepository.currentUser ?: return

        isAuthLoading = true

        loadUserProfile(firebaseUser.uid)
    }

    // =====================================
    // AUTHENTICATION FAILURE
    // =====================================

    private fun failAuthentication(message: String) {

        authRepository.logout()

        currentUserProfile = null
        userName = "Guest"

        isAuthLoading = false
        authError = message
    }

    // =====================================
    // LOGOUT
    // =====================================

    fun logout() {

        authRepository.logout()

        currentUserProfile = null
        userName = "Guest"

        authError = ""
        isAuthLoading = false
    }

    // =====================================
// WISHLIST
// =====================================

    fun isFavorite(rentalId: Int): Boolean {
        return rentalId in favoriteRentalIds
    }

    // Insert or remove a favorite using Room Database.
    fun toggleFavorite(rentalId: Int) {

        if (
            !databaseReady ||
            !favoritesReady ||
            userName == "Guest" ||
            getRental(rentalId) == null ||
            rentalId !in localRentalIds
        ) {
            return
        }

        val account = userName.lowercase()

        viewModelScope.launch {

            favoriteMutex.withLock {

                try {

                    val current = repository
                        .getFavoriteRentalIds(account)
                        .first()

                    if (rentalId in current) {

                        repository.deleteFavorite(
                            username = account,
                            rentalId = rentalId
                        )

                    } else {

                        repository.insertFavorite(
                            FavoriteEntity(
                                username = account,
                                rentalId = rentalId
                            )
                        )
                    }

                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {

                    android.util.Log.e(
                        "StayMate",
                        "Failed to update favorite",
                        e
                    )
                }
            }
        }
    }

    // =====================================
    // RENTAL MANAGEMENT
    // =====================================

    fun getRental(rentalId: Int): Rental? {
        return rentals.find { it.id == rentalId }
    }

    // Retained for compatibility with existing code.
    // New rental IDs are generated automatically by Room.
    fun getNextRentalId(): Int {
        return (rentals.maxOfOrNull { it.id } ?: 0) + 1
    }

    // Save a new rental and its rooms into Room Database.
    suspend fun addRental(rental: Rental): Boolean {

        val profile = currentUserProfile ?: return false

        if (authRepository.currentUser?.uid != profile.uid) {
            return false
        }

        if (
            rental.name.isBlank() ||
            rental.name.length > 150 ||
            rental.locationRange.isBlank() ||
            rental.address.isBlank() ||
            !DistanceUtils.isValidLocation(
                rental.latitude,
                rental.longitude
            ) ||
            rental.rooms.size !in 1..10
        ) {
            return false
        }

        if (rental.rooms.any {
                it.capacity !in 1..20 ||
                        it.occupantUsernames.isNotEmpty() ||
                        it.name.isBlank() ||
                        it.name.length > 50
            }) {
            return false
        }

        if (rental.rooms.map { it.id }.distinct().size !=
            rental.rooms.size
        ) {
            return false
        }

        return try {

            val documentId =
                cloudRentalRepository.generateRentalId()

            val cloudRental = rental.toCloudRental(
                context = context,
                documentId = documentId,
                ownerUid = profile.uid,
                ownerName = profile.username,
                demo = false
            )

            suspendCancellableCoroutine<Boolean> { continuation ->

                cloudRentalRepository.addRental(cloudRental)
                    .addOnSuccessListener {

                        android.util.Log.d(
                            "StayMateCloud",
                            "Rental published: $documentId"
                        )

                        if (continuation.isActive) {
                            continuation.resume(true)
                        }
                    }
                    .addOnFailureListener { error ->

                        android.util.Log.e(
                            "StayMateCloud",
                            "Failed to publish rental",
                            error
                        )

                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
            }

        } catch (e: kotlinx.coroutines.CancellationException) {

            throw e

        } catch (e: Exception) {

            android.util.Log.e(
                "StayMateCloud",
                "Failed to prepare rental",
                e
            )

            false
        }
    }

    // =====================================
    // ACTIVE MY STAY
    // =====================================

    fun getActiveStay(
        username: String
    ): Pair<Rental, Room>? {

        for (rental in rentals) {
            for (room in rental.rooms) {

                val found = room.occupantUsernames.any {
                    it.equals(username, ignoreCase = true)
                }

                if (found) {
                    return rental to room
                }
            }
        }

        return null
    }

    // =====================================
    // HOUSE REPRESENTATIVE CHECK
    // =====================================

    private fun canManage(rental: Rental): Boolean {

        val uid = currentUserUid ?: return false

        return !rental.isDemo &&
                rental.ownerUid.isNotBlank() &&
                rental.ownerUid == uid
    }

    // =====================================
    // SEND TENANT INVITATION
    // =====================================

    // Returns null on success, error text otherwise.
    fun sendTenantInvitation(
        rentalId: Int,
        roomId: Int,
        recipientInput: String
    ): String? {

        val rental = getRental(rentalId)
            ?: return "Rental not found."

        if (!canManage(rental)) {
            return "Only the house representative can invite tenants."
        }

        val room = rental.rooms.find { it.id == roomId }
            ?: return "Room not found."

        if (room.isFull) {
            return "This room is already full."
        }

        val recipient = demoUsernames.firstOrNull {
            it.equals(recipientInput.trim(), ignoreCase = true)
        } ?: return "Student account not found."

        val activeStay = getActiveStay(recipient)

        if (activeStay != null) {
            return "$recipient already has an active My Stay at " +
                    activeStay.first.name + "."
        }

        if (
            rental.tenantPreference != "Not Specified" &&
            demoTenantPreference(recipient) != rental.tenantPreference
        ) {
            return "Student does not match the rental's tenant preference."
        }

        val duplicate = invitations.any {
            it.status == InvitationStatus.PENDING &&
                    it.rentalId == rentalId &&
                    it.recipientUsername.equals(
                        recipient,
                        ignoreCase = true
                    )
        }

        if (duplicate) {
            return "An invitation is already pending for this student."
        }

        val nextId =
            (invitations.maxOfOrNull { it.id } ?: 0) + 1

        invitations = invitations + TenantInvitation(
            id = nextId,
            rentalId = rentalId,
            roomId = roomId,
            senderUsername = userName,
            recipientUsername = recipient,
            status = InvitationStatus.PENDING
        )

        return null
    }

    // =====================================
    // STUDENT PENDING INVITATIONS
    // =====================================

    fun pendingInvitationsForCurrentStudent():
            List<TenantInvitation> {

        if (userName == "Guest") return emptyList()

        return invitations.filter {
            it.status == InvitationStatus.PENDING &&
                    it.recipientUsername.equals(
                        userName,
                        ignoreCase = true
                    )
        }
    }

    // =====================================
    // ROOM PENDING INVITATIONS
    // =====================================

    fun pendingInvitationsForRoom(
        rentalId: Int,
        roomId: Int
    ): List<TenantInvitation> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) return emptyList()

        return invitations.filter {
            it.rentalId == rentalId &&
                    it.roomId == roomId &&
                    it.status == InvitationStatus.PENDING
        }
    }

    // =====================================
    // CANCEL INVITATION
    // =====================================

    fun cancelInvitation(invitationId: Int): Boolean {

        val invitation = invitations.find {
            it.id == invitationId
        } ?: return false

        val rental = getRental(invitation.rentalId)
            ?: return false

        if (
            !canManage(rental) ||
            invitation.status != InvitationStatus.PENDING
        ) {
            return false
        }

        invitations = invitations.map {
            if (it.id == invitationId) {
                it.copy(status = InvitationStatus.CANCELLED)
            } else {
                it
            }
        }

        return true
    }

    // =====================================
    // ACCEPT / DECLINE TENANT INVITATION
    // =====================================

    fun respondToInvitation(
        invitationId: Int,
        accept: Boolean
    ): String {

        val invitation = invitations.find {
            it.id == invitationId
        } ?: return "Invitation not found."

        if (
            userName == "Guest" ||
            !invitation.recipientUsername.equals(
                userName,
                ignoreCase = true
            )
        ) {
            return "Only the invited student can respond."
        }

        if (invitation.status != InvitationStatus.PENDING) {
            return "This invitation is no longer pending."
        }

        if (!accept) {

            invitations = invitations.map {
                if (it.id == invitationId) {
                    it.copy(status = InvitationStatus.DECLINED)
                } else {
                    it
                }
            }

            return "Invitation declined."
        }

        // Recheck single active stay.
        if (getActiveStay(userName) != null) {
            return "You already have an active My Stay. " +
                    "Leave your current rental before joining another."
        }

        val rental = getRental(invitation.rentalId)
            ?: return "Rental not found."

        val room = rental.rooms.find {
            it.id == invitation.roomId
        } ?: return "Room not found."

        if (room.isFull) {
            return "This room is now full."
        }

        if (
            rental.tenantPreference != "Not Specified" &&
            demoTenantPreference(userName) != rental.tenantPreference
        ) {
            return "Your account does not match the rental's tenant preference."
        }

        val updatedRooms = rental.rooms.map { currentRoom ->

            if (currentRoom.id == room.id) {
                currentRoom.copy(
                    occupantUsernames =
                        currentRoom.occupantUsernames + userName
                )
            } else {
                currentRoom
            }
        }

        rentals = rentals.map { currentRental ->
            if (currentRental.id == rental.id) {
                currentRental.copy(rooms = updatedRooms)
            } else {
                currentRental
            }
        }

        // Cancel other pending invitations to prevent
        // the same student joining two rentals.
        invitations = invitations.map { current ->

            when {
                current.id == invitationId ->
                    current.copy(
                        status = InvitationStatus.ACCEPTED
                    )

                current.status == InvitationStatus.PENDING &&
                        current.recipientUsername.equals(
                            userName,
                            ignoreCase = true
                        ) ->
                    current.copy(
                        status = InvitationStatus.CANCELLED
                    )

                else -> current
            }
        }

        return "Invitation accepted. ${rental.name}, " +
                "${room.name} is now your My Stay."
    }

    // =====================================
    // INTERNAL OCCUPANT REMOVAL
    // =====================================

    private fun removeOccupantFromRoom(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        val rental = getRental(rentalId)
            ?: return false

        val room = rental.rooms.find {
            it.id == roomId
        } ?: return false

        val exists = room.occupantUsernames.any {
            it.equals(username.trim(), ignoreCase = true)
        }

        if (!exists) return false

        val updatedRooms = rental.rooms.map { currentRoom ->

            if (currentRoom.id == roomId) {
                currentRoom.copy(
                    occupantUsernames =
                        currentRoom.occupantUsernames.filterNot {
                            it.equals(
                                username.trim(),
                                ignoreCase = true
                            )
                        }
                )
            } else {
                currentRoom
            }
        }

        rentals = rentals.map { currentRental ->
            if (currentRental.id == rentalId) {
                currentRental.copy(rooms = updatedRooms)
            } else {
                currentRental
            }
        }

        return true
    }

    // =====================================
    // MANUAL REMOVE OCCUPANT
    // =====================================

    fun removeOccupant(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        val rental = getRental(rentalId)
            ?: return false

        if (!canManage(rental)) return false

        val success = removeOccupantFromRoom(
            rentalId,
            roomId,
            username
        )

        if (!success) return false

        // Cancel pending leave requests because
        // the student is no longer occupying this room.
        leaveRequests = leaveRequests.map { request ->

            if (
                request.rentalId == rentalId &&
                request.roomId == roomId &&
                request.tenantUsername.equals(
                    username.trim(),
                    ignoreCase = true
                ) &&
                request.status == LeaveRequestStatus.PENDING
            ) {
                request.copy(
                    status = LeaveRequestStatus.CANCELLED
                )
            } else {
                request
            }
        }

        return true
    }

    // =====================================
    // PHASE 4 COMPATIBILITY
    // =====================================

    // Existing code can still call addOccupant().
    // This sends an invitation, NOT direct assignment.
    fun addOccupant(
        rentalId: Int,
        roomId: Int,
        username: String
    ): Boolean {

        return sendTenantInvitation(
            rentalId,
            roomId,
            username
        ) == null
    }

    // =====================================
    // REQUEST TO LEAVE
    // =====================================

    // Returns null on successful submission.
    fun requestToLeave(): String? {

        if (userName == "Guest") {
            return "Please log in first."
        }

        val activeStay = getActiveStay(userName)
            ?: return "You do not have an active My Stay."

        val rental = activeStay.first
        val room = activeStay.second

        // Only one pending request per active stay.
        val alreadyPending = leaveRequests.any {
            it.tenantUsername.equals(
                userName,
                ignoreCase = true
            ) &&
                    it.rentalId == rental.id &&
                    it.status == LeaveRequestStatus.PENDING
        }

        if (alreadyPending) {
            return "You already have a pending leave request."
        }

        val nextId =
            (leaveRequests.maxOfOrNull { it.id } ?: 0) + 1

        leaveRequests = leaveRequests + TenantLeaveRequest(
            id = nextId,
            rentalId = rental.id,
            roomId = room.id,
            tenantUsername = userName,
            representativeUsername = rental.posterName,
            status = LeaveRequestStatus.PENDING
        )

        return null
    }

    // =====================================
    // CURRENT STUDENT LEAVE REQUESTS
    // =====================================

    fun getMyLeaveRequests(): List<TenantLeaveRequest> {

        if (userName == "Guest") return emptyList()

        return leaveRequests.filter {
            it.tenantUsername.equals(
                userName,
                ignoreCase = true
            )
        }.sortedByDescending { it.id }
    }

    fun getMyPendingLeaveRequest(): TenantLeaveRequest? {

        return getMyLeaveRequests().firstOrNull {
            it.status == LeaveRequestStatus.PENDING
        }
    }

    // =====================================
    // CANCEL OWN LEAVE REQUEST
    // =====================================

    fun cancelLeaveRequest(requestId: Int): Boolean {

        val request = leaveRequests.find {
            it.id == requestId
        } ?: return false

        if (
            userName == "Guest" ||
            !request.tenantUsername.equals(
                userName,
                ignoreCase = true
            ) ||
            request.status != LeaveRequestStatus.PENDING
        ) {
            return false
        }

        leaveRequests = leaveRequests.map {
            if (it.id == requestId) {
                it.copy(status = LeaveRequestStatus.CANCELLED)
            } else {
                it
            }
        }

        return true
    }

    // =====================================
    // OWNER LEAVE REQUESTS
    // =====================================

    fun getOwnerLeaveRequests(
        rentalId: Int
    ): List<TenantLeaveRequest> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) return emptyList()

        return leaveRequests.filter {
            it.rentalId == rentalId &&
                    it.representativeUsername.equals(
                        userName,
                        ignoreCase = true
                    )
        }.sortedByDescending { it.id }
    }

    // =====================================
    // OWNER APPROVE / REJECT
    // =====================================

    fun respondToLeaveRequest(
        requestId: Int,
        approve: Boolean
    ): String {

        val request = leaveRequests.find {
            it.id == requestId
        } ?: return "Leave request not found."

        val rental = getRental(request.rentalId)
            ?: return "Rental not found."

        if (
            !canManage(rental) ||
            !request.representativeUsername.equals(
                userName,
                ignoreCase = true
            )
        ) {
            return "Only the house representative can respond."
        }

        if (request.status != LeaveRequestStatus.PENDING) {
            return "This request has already been processed."
        }

        // REJECT
        if (!approve) {

            leaveRequests = leaveRequests.map {
                if (it.id == requestId) {
                    it.copy(status = LeaveRequestStatus.REJECTED)
                } else {
                    it
                }
            }

            return "Leave request rejected. The tenant remains assigned."
        }

        // APPROVE
        // Verify tenant is still in the same room.
        val currentStay = getActiveStay(
            request.tenantUsername
        )

        if (
            currentStay == null ||
            currentStay.first.id != request.rentalId ||
            currentStay.second.id != request.roomId
        ) {

            leaveRequests = leaveRequests.map {
                if (it.id == requestId) {
                    it.copy(status = LeaveRequestStatus.CANCELLED)
                } else {
                    it
                }
            }

            return "Tenant is no longer in this room. " +
                    "The request has been cancelled."
        }

        val removed = removeOccupantFromRoom(
            rentalId = request.rentalId,
            roomId = request.roomId,
            username = request.tenantUsername
        )

        if (!removed) {
            return "Unable to remove tenant."
        }

        leaveRequests = leaveRequests.map {
            if (it.id == requestId) {
                it.copy(status = LeaveRequestStatus.APPROVED)
            } else {
                it
            }
        }

        return "Leave request approved. " +
                "${request.tenantUsername} has been removed from " +
                "${rental.name}."
    }

    // =====================================
    // CHAT HISTORY
    // =====================================

    private fun conversationKey(
        rentalId: Int
    ): Pair<String, Int> {

        return userName.lowercase() to rentalId
    }

    fun startConversation(rentalId: Int) {

        if (
            userName == "Guest" ||
            getRental(rentalId) == null
        ) {
            return
        }

        val key = conversationKey(rentalId)

        if (!chatHistory.containsKey(key)) {
            chatHistory = chatHistory + (key to emptyList())
        }
    }

    fun getMessages(
        rentalId: Int
    ): List<ChatMessage> {

        if (userName == "Guest") return emptyList()

        return chatHistory[conversationKey(rentalId)]
            ?: emptyList()
    }

    // =====================================
    // SEND AUTOMATED QUICK QUESTION
    // =====================================

    fun sendQuickQuestion(
        rentalId: Int,
        question: QuickQuestion
    ) {

        if (userName == "Guest") return

        val rental = getRental(rentalId)
            ?: return

        startConversation(rentalId)

        val answer = when (question) {

            QuickQuestion.AVAILABILITY -> {

                val availableRooms = rental.rooms.filter {
                    it.availableSpots > 0
                }

                when {
                    rental.rooms.isEmpty() ->
                        "Room availability information is not available."

                    availableRooms.isEmpty() ->
                        "Sorry, all rooms are currently full."

                    else -> {

                        val details =
                            availableRooms.joinToString(", ") { room ->

                                val count = room.availableSpots

                                "${room.name}: $count available " +
                                        if (count == 1) "spot" else "spots"
                            }

                        "Available rooms: $details."
                    }
                }
            }

            QuickQuestion.RENT_PRICE ->
                "The rental price is ${rental.rentalPrice}."

            QuickQuestion.FACILITIES ->
                "Furnishing: ${rental.furnishing}. " +
                        "Wi-Fi: ${rental.wifi}."
        }

        val studentMessage = ChatMessage(
            rentalId = rentalId,
            sender = MessageSender.STUDENT,
            text = question.questionText
        )

        val automatedReply = ChatMessage(
            rentalId = rentalId,
            sender = MessageSender.AUTO_REPLY,
            text = answer
        )

        chatHistory = chatHistory + (
                conversationKey(rentalId) to (
                        getMessages(rentalId) +
                                studentMessage +
                                automatedReply
                        )
                )
    }

    // =====================================
    // OWNER RENTAL ENQUIRIES
    // =====================================

    // The representative can view enquiries
    // ONLY for rentals they manage.
    //
    // Opening chat without asking a question
    // does not count as an enquiry.

    fun getOwnerEnquiries(): List<OwnerRentalEnquiry> {

        if (userName == "Guest") return emptyList()

        return chatHistory.mapNotNull { (key, messages) ->

            val studentUsername = key.first
            val rentalId = key.second

            val rental = getRental(rentalId)
                ?: return@mapNotNull null

            if (!canManage(rental)) {
                return@mapNotNull null
            }

            // Do not show the representative's own chat.
            if (studentUsername.equals(userName, true)) {
                return@mapNotNull null
            }

            // Only show actual questions, not empty chats.
            val hasStudentQuestion = messages.any {
                it.sender == MessageSender.STUDENT
            }

            if (!hasStudentQuestion) {
                return@mapNotNull null
            }

            val displayUsername = demoUsernames.firstOrNull {
                it.equals(
                    studentUsername,
                    ignoreCase = true
                )
            } ?: studentUsername

            OwnerRentalEnquiry(
                rentalId = rentalId,
                studentUsername = displayUsername,
                messages = messages
            )

        }.sortedWith(
            compareBy(
                { it.rentalId },
                { it.studentUsername.lowercase() }
            )
        )
    }

    // Owner can read an individual enquiry,
    // but cannot send a manual reply.
    fun getOwnerEnquiryMessages(
        rentalId: Int,
        studentUsername: String
    ): List<ChatMessage> {

        val rental = getRental(rentalId)
            ?: return emptyList()

        if (!canManage(rental)) {
            return emptyList()
        }

        return chatHistory[
            studentUsername.lowercase() to rentalId
        ] ?: emptyList()
    }
}