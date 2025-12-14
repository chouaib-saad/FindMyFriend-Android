# FindMyFriend - Real-Time Location Sharing Android Application

## Project Overview

**FindMyFriend** is a sophisticated Android mobile application designed for real-time location sharing between users. The application enables seamless location tracking and sharing through SMS-based communication, integrated with Google Maps for visual representation. This project demonstrates advanced Android development concepts including background services, broadcast receivers, RESTful API integration, and modern Material Design principles.

This is an academic project developed to showcase expertise in mobile application development, combining multiple Android components and external services to create a comprehensive location-sharing solution.

---

## Table of Contents

- [Features](#features)
- [Technologies Used](#technologies-used)
- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Technical Implementation](#technical-implementation)
- [Security Features](#security-features)
- [Installation](#installation)
- [Configuration](#configuration)
- [Screenshots](#screenshots)
- [API Endpoints](#api-endpoints)
- [Contributing](#contributing)
- [License](#license)
- [Contact](#contact)

---

## Features

### Core Functionality

- **Real-Time Location Sharing**: Request and receive location updates from friends via SMS protocol
- **Google Maps Integration**: Interactive map display with custom markers, polyline routes, and geodesic distance calculations
- **Friend Management**: Add, edit, delete, and organize friend locations with persistent storage
- **User Authentication**: Secure login and registration system with PHP/MySQL backend integration
- **Session Management**: Persistent user sessions using SharedPreferences for seamless user experience

### Advanced Features

- **Background Location Service**: Automatic location response when receiving SMS requests, even when the app is not active
- **SMS Broadcast Receiver**: Real-time detection and processing of incoming location requests
- **Custom Notification System**: Push notifications for received location updates with direct map navigation
- **Show All Friends Toggle**: Display all saved friends on the map simultaneously with color-coded markers
- **Distance Calculation**: Accurate geodesic distance calculation between user and friend locations
- **Polyline Route Visualization**: Visual path representation between current location and friend position

### User Interface

- **Modern Material Design**: Clean, intuitive interface following Google Material Design guidelines
- **Bottom Navigation**: Smooth navigation between five main sections (Home, Request, Map, Add, Profile)
- **Custom Dialogs**: Styled confirmation dialogs for logout, delete, and edit operations
- **Animated Splash Screen**: Professional app launch experience with fade animations
- **RecyclerView with Cards**: Efficient list rendering with modern card-based layout
- **Avatar System**: Dynamic color-coded avatars based on friend names

---

## Technologies Used

### Programming Languages

| Language | Purpose |
|----------|---------|
| Java | Primary Android development language |
| PHP | Backend API development |
| SQL | Database queries and management |
| XML | Android layouts and resources |

### Android SDK Components

| Component | Usage |
|-----------|-------|
| Activities | SplashActivity, LoginActivity, SignupActivity, MainActivity, MapsActivity |
| Fragments | HomeFragment, DashboardFragment, MapFragment, NotificationsFragment, ProfileFragment |
| Services | MyGpsLocationService for background location processing |
| BroadcastReceiver | MySMSReceiver for SMS event handling |
| ContentProvider | SQLite database operations |

### Libraries and APIs

| Library/API | Version | Purpose |
|-------------|---------|---------|
| Google Maps SDK | Latest | Interactive map display and markers |
| Google Play Services Location | Latest | FusedLocationProviderClient for GPS |
| AndroidX Navigation | Latest | Fragment navigation and back stack management |
| AndroidX Lifecycle | Latest | ViewModel and LiveData components |
| Material Components | Latest | Modern UI widgets and theming |
| ViewBinding | Enabled | Type-safe view access |

### Backend Technologies

| Technology | Purpose |
|------------|---------|
| PHP | RESTful API endpoints |
| MySQL | User data and location storage |
| JSON | API response format |

---

## Architecture

The application follows an **MVVM-like architecture** with Fragment-based navigation:

```
+------------------------------------------------------------------+
|                          MainActivity                             |
|  +------------------------------------------------------------+  |
|  |                   Navigation Component                      |  |
|  |  +----------+ +----------+ +----------+ +----------+ +----+ |  |
|  |  |   Home   | |Dashboard | |   Map    | |   Add    | |Prof| |  |
|  |  | Fragment | | Fragment | | Fragment | | Fragment | |ile | |  |
|  |  +----+-----+ +----+-----+ +----+-----+ +----+-----+ +--+-+ |  |
|  +-------|----------|----------|----------|---------------|----+  |
+---------+----------+----------+----------+-----------------+------+
          |          |          |          |                 |
    +-----+----+ +---+---+ +----+----+ +---+----+    +-------+-------+
    | Database | |  SMS  | | Google  | |  HTTP  |    |    Session    |
    |  Helper  | |Manager| |  Maps   | | Client |    |    Manager    |
    +----------+ +-------+ +---------+ +--------+    +---------------+
```

### Design Patterns Implemented

| Pattern | Implementation | Purpose |
|---------|----------------|---------|
| Singleton | DatabaseHelper, SessionManager | Single instance management |
| Adapter | LocationAdapter, RecentVisitsAdapter | RecyclerView data binding |
| Observer | BroadcastReceiver | System event listening |
| Builder | AlertDialog, NotificationCompat | Complex object construction |
| MVC/MVVM | Fragments + Layouts + Data | Separation of concerns |

---

## Project Structure

```
app/src/main/
├── java/com/chouaibsaad/findmyfreind/
│   │
│   ├── Activities
│   │   ├── SplashActivity.java          # App launch with animations
│   │   ├── LoginActivity.java           # User authentication
│   │   ├── SignupActivity.java          # New user registration
│   │   ├── MainActivity.java            # Main container with navigation
│   │   └── MapsActivity.java            # Standalone map activity
│   │
│   ├── Fragments (UI Screens)
│   │   ├── ui/home/HomeFragment.java           # Saved locations list
│   │   ├── ui/dashboard/DashboardFragment.java # SMS location request
│   │   ├── ui/map/MapFragment.java             # Google Maps view
│   │   ├── ui/notifications/NotificationsFragment.java  # Add location
│   │   └── ui/profile/ProfileFragment.java     # User profile management
│   │
│   ├── Services and Receivers
│   │   ├── MySMSReceiver.java           # SMS BroadcastReceiver
│   │   └── MyGpsLocationService.java    # Background GPS service
│   │
│   ├── Helpers and Utilities
│   │   ├── DatabaseHelper.java          # SQLite CRUD operations
│   │   ├── SessionManager.java          # SharedPreferences session
│   │   ├── Config.java                  # Server URLs and constants
│   │   ├── JSONParser.java              # HTTP request handler
│   │   └── RecentVisitsManager.java     # Recent visits tracking
│   │
│   ├── Adapters
│   │   └── LocationAdapter.java         # RecyclerView adapter
│   │
│   └── Models
│       └── Position.java                # Location data model
│
└── res/
    ├── layout/                          # XML layout files
    │   ├── activity_*.xml               # Activity layouts
    │   ├── fragment_*.xml               # Fragment layouts
    │   ├── item_*.xml                   # RecyclerView items
    │   └── dialog_*.xml                 # Custom dialog layouts
    ├── drawable/                        # Icons and backgrounds
    ├── values/                          # Colors, strings, themes
    ├── menu/                            # Navigation menus
    └── navigation/                      # Navigation graph
```

---

## Technical Implementation

### SMS-Based Location Protocol

The application implements a custom SMS protocol for location sharing:

**Request Format:**
```
FindMyFreinds: Envoyer moi votre position
```

**Response Format:**
```
FindMyFreinds: Ma position est#[LATITUDE]#[LONGITUDE]
```

### Location Request Flow

```
User A (Requester)                    User B (Responder)
       |                                      |
       |  SMS: "Envoyer moi votre position"   |
       |------------------------------------->|
       |                                      |
       |                            MySMSReceiver detects
       |                            MyGpsLocationService starts
       |                            Gets GPS coordinates
       |                                      |
       |  SMS: "Ma position est#35.8#10.6"    |
       |<-------------------------------------|
       |                                      |
MySMSReceiver parses                          |
Shows notification                            |
Opens MapFragment                             |
```

### Google Maps Integration

- **FusedLocationProviderClient**: Battery-efficient location updates
- **Custom Markers**: Color-coded markers based on friend names using hash-based hue assignment
- **Polyline Routes**: Geodesic lines showing direction to friends
- **Camera Animations**: Smooth transitions to marker locations

### Database Schema

**SQLite Local Database (Location.db):**

| Column | Type | Description |
|--------|------|-------------|
| id | INTEGER | Primary key, auto-increment |
| pseudo | TEXT | Friend's display name |
| numero | TEXT | Phone number |
| latitude | TEXT | GPS latitude coordinate |
| longitude | TEXT | GPS longitude coordinate |

---

## Security Features

| Feature | Implementation |
|---------|----------------|
| Session Management | Encrypted SharedPreferences with login state |
| Permission Handling | Runtime permission requests for SMS and Location |
| Input Validation | Server-side and client-side validation |
| Secure Communication | HTTPS endpoints for API calls |
| Data Encryption | Password hashing on server side |

---

## Installation

### Prerequisites

- Android Studio Arctic Fox or later
- Android SDK 28 (minimum) - 36 (target)
- Java Development Kit (JDK) 11
- Google Maps API Key
- PHP server with MySQL database

### Setup Steps

1. **Clone the Repository**
   ```bash
   git clone https://github.com/chouaib-saad/Glaucoma-Detection-UNet.git
   cd Glaucoma-Detection-UNet
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an existing project"
   - Navigate to the cloned directory

3. **Configure Google Maps API Key**
   - Obtain an API key from Google Cloud Console
   - Replace the API key in `AndroidManifest.xml`:
   ```xml
   <meta-data
       android:name="com.google.android.geo.API_KEY"
       android:value="YOUR_API_KEY_HERE" />
   ```

4. **Configure Backend Server**
   - Update server URLs in `Config.java`
   - Deploy PHP files to your web server
   - Configure MySQL database

5. **Build and Run**
   - Sync Gradle files
   - Build the project
   - Run on emulator or physical device

---

## Configuration

### Config.java

```java
public class Config {
    public static final String URL_LOGIN = "https://your-server.com/api/login.php";
    public static final String URL_REGISTER = "https://your-server.com/api/register.php";
    public static final String URL_GET_FRIENDS = "https://your-server.com/api/get_friends.php";
    public static final String URL_ADD_LOCATION = "https://your-server.com/api/add_location.php";
}
```

### Required Permissions

```xml
<uses-permission android:name="android.permission.SEND_SMS" />
<uses-permission android:name="android.permission.READ_SMS" />
<uses-permission android:name="android.permission.RECEIVE_SMS" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.INTERNET" />
```

---

## API Endpoints

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/login.php` | POST | User authentication |
| `/api/register.php` | POST | New user registration |
| `/api/get_friends.php` | GET | Retrieve all friends |
| `/api/add_location.php` | POST | Add new friend location |
| `/api/update_location.php` | POST | Update existing location |
| `/api/delete_location.php` | POST | Remove friend location |

---

## Contributing

This project is open for collaboration. If you are interested in contributing to enhance this application, please consider the following areas:

- Implementation of real-time location tracking using WebSockets
- Integration with Firebase Cloud Messaging for push notifications
- Addition of end-to-end encryption for location data
- Development of iOS version using Flutter or React Native
- Enhancement of the backend with Node.js or Django
- Implementation of geofencing features
- Addition of group location sharing functionality

### How to Contribute

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## License

Copyright (c) 2024 Chouaib Saad. All Rights Reserved.

This project is developed for academic and educational purposes. Unauthorized reproduction, distribution, or commercial use without explicit permission is prohibited.

---

## Contact

**Chouaib Saad**

- Email: choiyebsaad2000@gmail.com
- Portfolio: [https://chouaib-saad.vercel.app/](https://chouaib-saad.vercel.app/)
- GitHub: [https://github.com/chouaib-saad](https://github.com/chouaib-saad)

---

## Acknowledgments

- Google Maps Platform for mapping services
- Android Open Source Project
- Material Design Components library
- All contributors and testers who helped improve this application

---

**Note:** This is an academic project developed to demonstrate proficiency in Android mobile application development. The project showcases various Android components, design patterns, and integration with external services.
