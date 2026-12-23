# StayMate — Project 2

A cloud-connected Android application designed to help university students discover suitable rental accommodation, communicate with rental representatives, and manage shared living arrangements.

## Student Information

| Item | Details |
|---|---|
| Name | Nur Aina Nabiha |
| Matric Number | A212411 |
| University | Universiti Kebangsaan Malaysia (UKM) |
| Course | TM2213 Mobile Application Programming |
| Project | Project 2: Advanced Data, APIs & Sensor Integration |
| SDG | SDG 11 – Sustainable Cities and Communities |

## 1. Project Overview

StayMate is an Android rental management application developed using Kotlin and Jetpack Compose.

This project extends the existing StayMate application developed in Lab 5 by integrating cloud services, external REST APIs and GPS-based location services while retaining local database functionality.

Previously simulated features have been enhanced to support real-time interactions between authenticated users through Firebase.

## 2. Problem Statement

University students may face difficulties finding suitable rental accommodation due to fragmented rental information, limited knowledge of surrounding facilities, and inefficient communication with rental representatives.

Managing room occupancy, tenant invitations and shared living arrangements can also be challenging without a centralized platform.

StayMate addresses these challenges by providing an integrated platform for rental discovery, communication and tenancy management.

## 3. Sustainable Development Goal

### SDG 11 – Sustainable Cities and Communities

StayMate supports SDG 11 by improving access to rental accommodation information and helping students make informed housing decisions.

The application enables students to compare rental properties based on location, rental price, room availability and nearby facilities.

## 4. Key Features

### User Authentication
- Email and password registration.
- Login and logout using Firebase Authentication.
- Persistent authentication sessions.
- User profiles with username, email and tenant preference.

### Rental Discovery
- Browse available rental listings.
- Search and filter rental properties.
- View detailed rental information.
- View room capacity and availability.
- Calculate distance to the nearest UKM campus.
- Calculate distance from the user's current location.

### Rental Management
- Create, edit and delete rental listings.
- Enter property addresses manually.
- Search property addresses using geocoding.
- Detect property locations using GPS.
- Configure multiple rooms and their maximum occupancy.
- Manage published rental listings.

### Wishlist and Offline Access
- Save and remove favourite rental properties.
- Account-specific wishlist.
- Persistent local storage using Room Database.
- Access previously saved rental information offline.

### Real-Time Messaging
- Send and receive rental enquiries.
- Real-time communication between tenants and rental representatives.
- Quick Questions.
- Message timestamps and conversation previews.
- Unread message indicators.
- Starred and archived conversations.
- Direct navigation to rental details.

### Tenant and Room Management
- Send and receive tenant invitations.
- Accept, decline or cancel invitations.
- Manage accepted tenants.
- Monitor room occupancy and remaining capacity.
- View active rental tenancy.
- Submit and manage leave requests.
- Approve or reject tenant leave requests.

### Nearby Facilities
- Retrieve real nearby facilities using the Overpass API.
- Search facilities within 500 m, 1 km or 2 km.
- Filter facilities by category:
  - Food and Drinks
  - Shopping
  - Healthcare
  - Transport
  - Banking
  - Laundry
- Display facilities sorted by distance from the rental property.

## 5. Technical Requirements

All four technical pillars of Project 2 are implemented.

| Requirement | Implementation |
|---|---|
| Local Persistence | Room Database and SQLite |
| Cloud Integration | Firebase Authentication and Cloud Firestore |
| External REST API | Nominatim API and Overpass API |
| Hardware Sensor | GPS / Location Services |

### Local Persistence

Room Database stores account-specific saved rental information, enabling persistent wishlist functionality and offline access.

### Cloud Integration

Firebase Authentication manages user accounts, while Cloud Firestore stores shared rental information, conversations, invitations, tenancies and leave requests.

### REST API Integration

Retrofit is used to communicate with external REST APIs.

- Nominatim API: Address search, forward geocoding and reverse geocoding.
- Overpass API: Retrieval of nearby facilities using OpenStreetMap data.

### Sensor Integration

Android location services retrieve latitude and longitude coordinates from the device.

The coordinates are used for property location detection, distance calculation and identifying the nearest UKM campus.

## 6. Application Screens

StayMate exceeds the minimum requirement of seven screens.

1. Home / Nearby Rentals
2. Rental Details
3. Wishlist
4. My Rental
5. Messages
6. Chat Conversation
7. Profile
8. Add Rental Listing
9. Edit Rental Listing
10. Nearby Facilities

Additional interfaces include login, registration, invitation dialogs and confirmation dialogs.

## 7. Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | Declarative user interface |
| Material 3 | UI components and design |
| Navigation Compose | Multi-screen navigation |
| ViewModel | Application state management |
| Room Database | Local data persistence |
| SQLite | Local database engine |
| Firebase Authentication | User authentication |
| Cloud Firestore | Cloud data storage and synchronization |
| Retrofit | REST API integration |
| Kotlin Coroutines | Asynchronous operations |
| Kotlin Flow | Reactive data streams |
| Android Location Services | GPS-based location retrieval |
| OpenStreetMap | Geographic and facility data |
| Git and GitHub | Version control |

## 8. Application Architecture

The application follows a layered architecture that separates the user interface, application state and data access.

```mermaid
flowchart TD
    UI[Jetpack Compose UI]
    VM[StayMate ViewModel]
    REPO[Repository Layer]

    UI <--> VM
    VM <--> REPO

    REPO <--> ROOM[Room Database]
    REPO <--> AUTH[Firebase Authentication]
    REPO <--> FIRESTORE[Cloud Firestore]
    REPO <--> API[REST APIs]
    REPO <--> GPS[Android Location Services]

    API <--> NOMINATIM[Nominatim API]
    API <--> OVERPASS[Overpass API]
```

## 9. Project Structure

```text
app/
└── src/
    └── main/
        ├── java/
        │   ├── data/
        │   │   ├── dao/
        │   │   ├── database/
        │   │   ├── entity/
        │   │   ├── mapper/
        │   │   ├── remote/
        │   │   └── repository/
        │   ├── navigation/
        │   ├── screens/
        │   ├── viewmodel/
        │   └── com/example/
        │       └── a212411_nurainanabiha_norizal_Project2/
        │           ├── MainActivity.kt
        │           └── ui/
        │               ├── components/
        │               └── theme/
        ├── res/
        └── AndroidManifest.xml
```

## 10. Firebase Collections

| Collection | Purpose |
|---|---|
| users | Registered user profiles |
| rentals | Rental properties and room information |
| conversations | Conversation information |
| invitations | Tenant invitation records |
| tenancies | Active tenancy records |
| leaveRequests | Tenant leave request records |

Conversation documents also contain the following subcollections:

- `messages` — Individual chat messages.
- `participantStates` — Participant-specific conversation states, including starred, archived and unread status.

## 11. Security and Validation

The application implements security and validation mechanisms to protect user and rental information.

- Firebase Authentication.
- Firestore Security Rules.
- User identity and rental ownership verification.
- Conversation participant authorization.
- Room capacity validation.
- Tenant preference validation.
- Invitation and tenancy validation.
- Leave request authorization.
- Firestore transactions for related data updates.

## 12. Installation and Setup

### Prerequisites

- Android Studio.
- Android SDK compatible with the project configuration.
- Android emulator or physical Android device.
- Internet connection for cloud services and REST APIs.
- Firebase project with Authentication and Cloud Firestore enabled.

### Step 1: Clone the Repository

```bash
git clone https://github.com/ainanabihaa/A212411_NurAinaNabiha_Norizal_Project2.git
```

### Step 2: Open the Project

Open the cloned repository in Android Studio and allow Gradle synchronization to complete.

### Step 3: Configure Firebase

1. Create or select a Firebase project.
2. Register an Android application using the application ID defined in the project's Gradle configuration.
3. Enable Email/Password authentication.
4. Create a Cloud Firestore database.
5. Download the corresponding `google-services.json` configuration file.
6. Place the configuration file inside the `app/` directory.
7. Configure Firestore Security Rules to match the application's security requirements.

### Step 4: Run the Application

1. Start an Android emulator or connect a physical Android device.
2. Build and run the application from Android Studio.
3. Register a user account or log in with an existing account.
4. Grant location permission when prompted.

## 13. Testing

The application was tested using an Android emulator, including the Pixel 8 Pro.

Functional testing covered:

- User registration and authentication.
- Rental listing creation, modification and deletion.
- GPS location detection.
- Address geocoding.
- Nearby facility retrieval and filtering.
- Wishlist persistence and offline access.
- Real-time messaging.
- Tenant invitation workflows.
- Room occupancy management.
- Leave request submission and approval.
- Navigation and user interface consistency.

## 14. Limitations and Future Enhancements

Current limitations:

- Rental property images are illustrative placeholders.
- Distance calculations represent straight-line distances rather than actual travel routes.
- External API results depend on internet connectivity and available OpenStreetMap data.
- Cloud operations require an internet connection.

Potential future enhancements:

- Rental property image upload.
- Route-based distance and estimated travel time.
- Improved property verification.
- Push notifications.

## 15. E-Portfolio

View the complete learning journey, lab submissions and project demonstrations:

[E-Portfolio](https://ainanabihaa.github.io/tm2213-staymate-eportfolio/)

## 16. Resources and References

- [Android Developers](https://developer.android.com/)
- [Jetpack Compose](https://developer.android.com/compose)
- [Room Database](https://developer.android.com/training/data-storage/room)
- [Firebase Authentication](https://firebase.google.com/docs/auth)
- [Cloud Firestore](https://firebase.google.com/docs/firestore)
- [Retrofit](https://square.github.io/retrofit/)
- [Nominatim Documentation](https://nominatim.org/release-docs/latest/)
- [Overpass API](https://wiki.openstreetmap.org/wiki/Overpass_API)
- [OpenStreetMap Attribution](https://www.openstreetmap.org/copyright)
- [United Nations Sustainable Development Goal 11](https://sdgs.un.org/goals/goal11)

## 17. Generative AI Acknowledgement

ChatGPT was used as a development and learning assistant throughout this project, including implementation guidance, debugging, code refinement, UI design suggestions and documentation support.

The application was integrated, reviewed and tested by the student.

---

Developed by Nur Aina Nabiha (A212411).

Universiti Kebangsaan Malaysia | 2026
