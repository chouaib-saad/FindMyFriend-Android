# 📱 FindMyFriend - Technical Documentation & Cheat Sheet

> **Complete guide for understanding the project structure, architecture, and code logic**

---

## 📋 Table of Contents

1. [Project Overview](#-project-overview)
2. [Architecture & Design Pattern](#-architecture--design-pattern)
3. [Project Structure](#-project-structure)
4. [Core Components](#-core-components)
5. [Key Java Classes Explained](#-key-java-classes-explained)
6. [Data Flow & Communication](#-data-flow--communication)
7. [Authentication System](#-authentication-system)
8. [SMS & Location System](#-sms--location-system)
9. [Database Operations](#-database-operations)
10. [Navigation System](#-navigation-system)
11. [Interview Q&A Cheat Sheet](#-interview-qa-cheat-sheet)

---

## 🎯 Project Overview

**FindMyFriend** is an Android location-sharing application that allows users to:
- 📍 Save friend locations in a local SQLite database
- 📲 Request friend locations via SMS
- 🗺️ View locations on Google Maps
- 👤 Manage user authentication (login/register)
- 🔔 Receive notifications when location is received

### Tech Stack
| Technology | Purpose |
|------------|---------|
| Java | Primary programming language |
| Android SDK | Mobile framework |
| SQLite | Local database storage |
| PHP/MySQL | Backend authentication |
| Google Maps API | Map display |
| SMS Manager | Send/receive location requests |
| SharedPreferences | Session management |

---

## 🏗️ Architecture & Design Pattern

### **MVVM-like Architecture with Fragments**

```
┌─────────────────────────────────────────────────────────────┐
│                        MainActivity                          │
│  ┌───────────────────────────────────────────────────────┐  │
│  │              Navigation Component                      │  │
│  │  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐  │  │
│  │  │  Home    │ │Dashboard │ │   Map    │ │ Profile  │  │  │
│  │  │ Fragment │ │ Fragment │ │ Fragment │ │ Fragment │  │  │
│  │  └────┬─────┘ └────┬─────┘ └────┬─────┘ └────┬─────┘  │  │
│  └───────┼────────────┼────────────┼────────────┼────────┘  │
└──────────┼────────────┼────────────┼────────────┼───────────┘
           │            │            │            │
     ┌─────▼─────┐ ┌────▼────┐ ┌────▼────┐ ┌─────▼─────┐
     │ Database  │ │   SMS   │ │ Google  │ │  Session  │
     │  Helper   │ │ Manager │ │  Maps   │ │  Manager  │
     └───────────┘ └─────────┘ └─────────┘ └───────────┘
```

### Key Design Patterns Used:

| Pattern | Where Used | Purpose |
|---------|------------|---------|
| **Singleton** | DatabaseHelper, SessionManager | Single instance across app |
| **Adapter** | LocationAdapter, RecentVisitsAdapter | RecyclerView data binding |
| **Observer** | BroadcastReceiver | Listen for SMS events |
| **Builder** | AlertDialog, NotificationCompat | Construct complex objects |
| **MVC** | Fragments + Layouts + Data | Separation of concerns |

---

## 📁 Project Structure

```
app/src/main/
├── java/com/chouaibsaad/findmyfreind/
│   │
│   ├── 🚀 ACTIVITIES (Entry Points)
│   │   ├── SplashActivity.java      # App launch, animations, auth check
│   │   ├── LoginActivity.java       # User login
│   │   ├── SignupActivity.java      # User registration
│   │   ├── MainActivity.java        # Main container with navigation
│   │   └── MapsActivity.java        # Standalone map (legacy)
│   │
│   ├── 📱 FRAGMENTS (UI Screens)
│   │   ├── ui/home/HomeFragment.java        # Saved locations list
│   │   ├── ui/dashboard/DashboardFragment.java  # SMS request
│   │   ├── ui/notifications/NotificationsFragment.java  # Add location
│   │   ├── ui/map/MapFragment.java          # Map view
│   │   └── ui/profile/ProfileFragment.java  # User profile
│   │
│   ├── 🔧 HELPERS & UTILITIES
│   │   ├── DatabaseHelper.java      # SQLite operations
│   │   ├── SessionManager.java      # Login state (SharedPreferences)
│   │   ├── Config.java              # Server URLs, constants
│   │   ├── JSONParser.java          # HTTP requests to PHP
│   │   └── RecentVisitsManager.java # Recent visits storage
│   │
│   ├── 📡 SERVICES & RECEIVERS
│   │   ├── MySMSReceiver.java       # BroadcastReceiver for SMS
│   │   └── MyGpsLocationService.java # Background location service
│   │
│   └── 🎨 ADAPTERS
│       └── LocationAdapter.java     # RecyclerView adapter
│
└── res/
    ├── layout/          # XML layouts
    ├── drawable/        # Icons, backgrounds
    ├── values/          # Colors, strings, themes
    ├── menu/            # Navigation menus
    └── navigation/      # Navigation graph
```

---

## 🔑 Core Components

### 1. **Activity Lifecycle Flow**

```
App Launch
    │
    ▼
┌─────────────────┐
│ SplashActivity  │ ─── Check SessionManager.isLoggedIn()
└────────┬────────┘
         │
    ┌────┴────┐
    │         │
    ▼         ▼
Logged In   Not Logged In
    │             │
    ▼             ▼
MainActivity  LoginActivity
    │             │
    │             ▼
    │        SignupActivity
    │             │
    └─────────────┘
```

### 2. **Fragment Navigation**

```java
// Bottom Navigation with 5 tabs
┌──────────┬──────────┬──────────┬──────────┬──────────┐
│ Locations│ Request  │   Map    │   Add    │ Profile  │
│  (Home)  │(Dashboard)│         │(Notif.)  │          │
└──────────┴──────────┴──────────┴──────────┴──────────┘
```

---

## 📚 Key Java Classes Explained

### 1. **DatabaseHelper.java** - SQLite Manager

```java
public class DatabaseHelper extends SQLiteOpenHelper {
    
    // 🔹 Database info
    private static final String DATABASE_NAME = "Location.db";
    private static final int DATABASE_VERSION = 1;
    
    // 🔹 Table structure
    // Table: locations
    // Columns: id, pseudo, numéro, latitude, longitude
    
    // 🔹 Key Methods:
    
    // CREATE - Insert new location
    public boolean insertLocation(String pseudo, String numero, 
                                  String latitude, String longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("pseudo", pseudo);
        values.put("numéro", numero);
        values.put("latitude", latitude);
        values.put("longitude", longitude);
        long result = db.insert("locations", null, values);
        return result != -1; // Returns true if successful
    }
    
    // READ - Get all locations
    public Cursor afficherLocation() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM locations", null);
    }
    
    // UPDATE - Modify existing location
    public boolean updateLocation(int id, String pseudo, String numero,
                                  String latitude, String longitude) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // ... set values
        return db.update("locations", values, "id=?", 
                        new String[]{String.valueOf(id)}) > 0;
    }
    
    // DELETE - Remove location
    public boolean deleteLocation(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete("locations", "id=?", 
                        new String[]{String.valueOf(id)}) > 0;
    }
}
```

**💡 Key Concept:** `SQLiteOpenHelper` handles database creation and version management. `getWritableDatabase()` for INSERT/UPDATE/DELETE, `getReadableDatabase()` for SELECT.

---

### 2. **SessionManager.java** - User Session Handler

```java
public class SessionManager {
    
    // 🔹 SharedPreferences for persistent storage
    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;
    
    private static final String PREF_NAME = "FindMyFriendSession";
    private static final String KEY_IS_LOGGED_IN = "isLoggedIn";
    private static final String KEY_USER_ID = "userId";
    private static final String KEY_USERNAME = "username";
    
    // 🔹 Create login session
    public void createLoginSession(int userId, String username, String email) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putInt(KEY_USER_ID, userId);
        editor.putString(KEY_USERNAME, username);
        editor.apply(); // Save asynchronously
    }
    
    // 🔹 Check login status
    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }
    
    // 🔹 Logout - Clear session
    public void logout() {
        editor.clear();
        editor.apply();
    }
}
```

**💡 Key Concept:** `SharedPreferences` stores key-value pairs persistently. Use `editor.apply()` (async) vs `editor.commit()` (sync).

---

### 3. **MySMSReceiver.java** - SMS Broadcast Receiver

```java
public class MySMSReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context context, Intent intent) {
        // 🔹 Step 1: Check if it's an SMS received event
        if (intent.getAction().equals("android.provider.Telephony.SMS_RECEIVED")) {
            
            // 🔹 Step 2: Extract SMS data from PDUs
            Bundle bundle = intent.getExtras();
            Object[] pdus = (Object[]) bundle.get("pdus");
            SmsMessage[] messages = new SmsMessage[pdus.length];
            
            for (int i = 0; i < pdus.length; i++) {
                messages[i] = SmsMessage.createFromPdu((byte[]) pdus[i]);
            }
            
            String messageBody = messages[0].getMessageBody();
            String phoneNumber = messages[0].getDisplayOriginatingAddress();
            
            // 🔹 Step 3: Check message type and act accordingly
            
            // Case A: Someone requesting MY location
            if (messageBody.startsWith("FindMyFreinds: Envoyer moi votre position")) {
                // Start GPS service to send back location
                Intent i = new Intent(context, MyGpsLocationService.class);
                i.putExtra("sender", phoneNumber);
                context.startService(i);
            }
            
            // Case B: Receiving someone's location
            if (messageBody.startsWith("FindMyFreinds: Ma position est")) {
                // Parse: "FindMyFreinds: Ma position est#35.812#10.637"
                String[] parts = messageBody.split("#");
                String latitude = parts[1];
                String longitude = parts[2];
                
                // Show notification
                showLocationNotification(context, latitude, longitude);
            }
        }
    }
}
```

**💡 Key Concept:** `BroadcastReceiver` listens for system events. Registered in `AndroidManifest.xml` with `<receiver>` tag.

---

### 4. **MyGpsLocationService.java** - Background Location Service

```java
public class MyGpsLocationService extends Service {
    
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String phoneNumber = intent.getStringExtra("sender");
        
        // 🔹 Get location using FusedLocationProvider
        FusedLocationProviderClient locationClient = 
            LocationServices.getFusedLocationProviderClient(this);
        
        locationClient.getLastLocation()
            .addOnSuccessListener(location -> {
                if (location != null) {
                    double lat = location.getLatitude();
                    double lng = location.getLongitude();
                    
                    // 🔹 Send location via SMS
                    String message = "FindMyFreinds: Ma position est#" 
                                   + lat + "#" + lng;
                    SmsManager.getDefault()
                        .sendTextMessage(phoneNumber, null, message, null, null);
                }
                stopSelf(); // Stop service when done
            });
        
        return START_NOT_STICKY; // Don't restart if killed
    }
}
```

**💡 Key Concept:** `Service` runs in background. `START_NOT_STICKY` means don't restart after being killed. `FusedLocationProviderClient` is Google's recommended location API.

---

### 5. **LocationAdapter.java** - RecyclerView Adapter

```java
public class LocationAdapter extends RecyclerView.Adapter<LocationAdapter.ViewHolder> {
    
    private List<Location> locationList;
    private OnItemClickListener listener;
    
    // 🔹 ViewHolder - Holds references to views
    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCoordinates;
        View avatarBg;
        
        public ViewHolder(View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvCoordinates = itemView.findViewById(R.id.tvCoordinates);
        }
    }
    
    // 🔹 Create new views
    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_location_card, parent, false);
        return new ViewHolder(view);
    }
    
    // 🔹 Bind data to views
    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Location location = locationList.get(position);
        holder.tvName.setText(location.getPseudo());
        holder.tvCoordinates.setText(location.getLatitude() + ", " 
                                   + location.getLongitude());
        
        // Click listener
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(location);
            }
        });
    }
    
    // 🔹 Return total items
    @Override
    public int getItemCount() {
        return locationList.size();
    }
}
```

**💡 Key Concept:** RecyclerView Adapter has 3 main methods:
1. `onCreateViewHolder()` - Inflate layout
2. `onBindViewHolder()` - Bind data to position
3. `getItemCount()` - Total items count

---

## 🔄 Data Flow & Communication

### SMS Location Request Flow

```
┌─────────────┐         SMS Request          ┌─────────────┐
│   User A    │ ─────────────────────────▶  │   User B    │
│  (Sender)   │  "Envoyer moi votre         │ (Receiver)  │
└─────────────┘   position"                  └──────┬──────┘
                                                    │
                                                    ▼
                                           MySMSReceiver
                                           detects message
                                                    │
                                                    ▼
                                           MyGpsLocationService
                                           gets GPS location
                                                    │
                                                    ▼
┌─────────────┐         SMS Response         ┌─────────────┐
│   User A    │ ◀─────────────────────────  │   User B    │
│  (Sender)   │  "Ma position est#35.8#10.6" │ (Receiver)  │
└──────┬──────┘                              └─────────────┘
       │
       ▼
MySMSReceiver
parses location
       │
       ▼
Shows Notification
       │
       ▼
Opens MapsActivity
```

---

## 🔐 Authentication System

### Login Flow

```java
// LoginActivity.java

// 1️⃣ User enters credentials
String username = etUsername.getText().toString();
String password = etPassword.getText().toString();

// 2️⃣ Send to PHP backend (AsyncTask)
JSONParser parser = new JSONParser();
HashMap<String, String> params = new HashMap<>();
params.put("username", username);
params.put("password", password);

JSONObject response = parser.makeHttpRequest(Config.URL_Login, "POST", params);

// 3️⃣ Handle response
if (response.getInt("success") == 1) {
    JSONObject user = response.getJSONObject("user");
    
    // 4️⃣ Save to SessionManager
    sessionManager.createLoginSession(
        user.getInt("id"),
        user.getString("username"),
        user.optString("email", "")
    );
    
    // 5️⃣ Navigate to MainActivity
    startActivity(new Intent(this, MainActivity.class));
}
```

### PHP Backend (login.php)

```php
<?php
// Connect to database
$conn = mysqli_connect($server, $user, $pass, $db);

// Get POST data
$username = $_POST['username'];
$password = $_POST['password'];

// Query database
$query = "SELECT * FROM users WHERE username='$username' AND password='$password'";
$result = mysqli_query($conn, $query);

if (mysqli_num_rows($result) > 0) {
    $row = mysqli_fetch_assoc($result);
    echo json_encode([
        "success" => 1,
        "message" => "Login successful",
        "user" => $row
    ]);
} else {
    echo json_encode([
        "success" => 0,
        "message" => "Invalid credentials"
    ]);
}
?>
```

---

## 🗺️ Navigation System

### How Navigation Works

```java
// MainActivity.java

// 1️⃣ Get NavController
NavController navController = Navigation.findNavController(
    this, R.id.nav_host_fragment_activity_main);

// 2️⃣ Setup with BottomNavigationView
NavigationUI.setupWithNavController(binding.navView, navController);

// 3️⃣ Custom item selection
navView.setOnItemSelectedListener(item -> {
    NavOptions navOptions = new NavOptions.Builder()
        .setPopUpTo(R.id.navigation_home, false)  // Pop to home
        .setLaunchSingleTop(true)                 // Single instance
        .build();
    
    navController.navigate(item.getItemId(), null, navOptions);
    return true;
});
```

### Navigation Graph (mobile_navigation.xml)

```xml
<navigation app:startDestination="@id/navigation_home">
    
    <fragment android:id="@+id/navigation_home"
              android:name="...HomeFragment"/>
    
    <fragment android:id="@+id/navigation_dashboard"
              android:name="...DashboardFragment"/>
    
    <fragment android:id="@+id/navigation_map"
              android:name="...MapFragment"/>
    
    <fragment android:id="@+id/navigation_profile"
              android:name="...ProfileFragment"/>
              
</navigation>
```

---

## 📝 Interview Q&A Cheat Sheet

### **Q1: What is the difference between Activity and Fragment?**

| Activity | Fragment |
|----------|----------|
| Full screen component | Portion of UI inside Activity |
| Has its own lifecycle | Lifecycle tied to parent Activity |
| Declared in Manifest | No manifest declaration |
| `startActivity()` to launch | `FragmentManager` to manage |
| Heavier, more resources | Lightweight, reusable |

---

### **Q2: Explain RecyclerView vs ListView**

| RecyclerView | ListView |
|--------------|----------|
| ViewHolder pattern required | Optional |
| Better performance | Less efficient |
| Flexible layouts (Grid, Linear) | Only vertical list |
| Item animations built-in | Manual implementation |
| `RecyclerView.Adapter` | `BaseAdapter` |

---

### **Q3: What is a BroadcastReceiver?**

```
A component that listens for system-wide events (Intents).

Types:
1. Static (Manifest) - Works even when app is closed
2. Dynamic (Code) - Only while registered

Example uses:
- SMS received
- Battery low
- Network change
- Boot completed
```

---

### **Q4: Explain SharedPreferences**

```
Key-value storage for primitive data types.

Usage:
- Store: editor.putString("key", "value"); editor.apply();
- Read:  prefs.getString("key", "default");

Best for:
- User preferences
- Login state
- Small configuration data

NOT for:
- Large data (use SQLite/Room)
- Complex objects (use JSON serialization)
```

---

### **Q5: What is AsyncTask? Why deprecated?**

```java
// Old way (deprecated in API 30)
class MyTask extends AsyncTask<Void, Integer, String> {
    doInBackground()    // Background thread
    onProgressUpdate()  // UI thread
    onPostExecute()     // UI thread
}

// Modern alternatives:
1. Kotlin Coroutines
2. RxJava
3. Executors + Handler
4. WorkManager (for persistent work)
```

---

### **Q6: Explain the Activity Lifecycle**

```
onCreate()  → Activity created (initialize UI)
    ↓
onStart()   → Activity visible
    ↓
onResume()  → Activity in foreground (user can interact)
    ↓
[RUNNING]
    ↓
onPause()   → Another activity in front (partially visible)
    ↓
onStop()    → Activity not visible
    ↓
onDestroy() → Activity destroyed

Key method pairs:
- onCreate/onDestroy (lifetime)
- onStart/onStop (visibility)
- onResume/onPause (foreground)
```

---

### **Q7: How does Google Maps integration work?**

```java
// 1. Add dependency in build.gradle
implementation 'com.google.android.gms:play-services-maps:18.x.x'

// 2. Add API key in AndroidManifest.xml
<meta-data android:name="com.google.android.geo.API_KEY"
           android:value="YOUR_API_KEY"/>

// 3. Implement OnMapReadyCallback
public class MapFragment implements OnMapReadyCallback {
    
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        
        // Add marker
        LatLng position = new LatLng(35.8, 10.6);
        mMap.addMarker(new MarkerOptions()
            .position(position)
            .title("Friend"));
        
        // Move camera
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, 15f));
    }
}
```

---

### **Q8: What is FusedLocationProviderClient?**

```
Google's recommended way to get location.

Benefits:
- Battery efficient
- Combines GPS, WiFi, Cell
- Automatic best provider selection

Key methods:
- getLastLocation() - Quick, cached location
- requestLocationUpdates() - Continuous updates
```

---

### **Q9: Explain ContentValues in SQLite**

```java
// ContentValues = Map for database columns

ContentValues values = new ContentValues();
values.put("pseudo", "John");        // Column: pseudo, Value: John
values.put("latitude", "35.812");    // Column: latitude, Value: 35.812

// Insert
db.insert("locations", null, values);

// Update
db.update("locations", values, "id=?", new String[]{"1"});
```

---

### **Q10: What is the purpose of AndroidManifest.xml?**

```xml
Essential app information:

1. App package name
2. Components (Activities, Services, Receivers)
3. Permissions (SMS, Location, Internet)
4. API keys
5. App theme and icon
6. Hardware features required

Key elements:
<uses-permission> - Request permissions
<activity>        - Declare activities
<service>         - Declare services
<receiver>        - Declare broadcast receivers
<meta-data>       - API keys, configuration
```

---

## 🎯 Quick Reference Card

### Important Android Classes

| Class | Purpose |
|-------|---------|
| `Intent` | Communication between components |
| `Bundle` | Pass data between Activities/Fragments |
| `Handler` | Post tasks to main thread |
| `Cursor` | Database query results |
| `LayoutInflater` | Create View from XML |
| `Context` | Access to app resources |

### Key Interfaces

| Interface | Purpose |
|-----------|---------|
| `OnClickListener` | Handle click events |
| `OnMapReadyCallback` | Map ready callback |
| `OnSuccessListener` | Async success callback |
| `TextWatcher` | EditText change listener |

### Common Intents

```java
// Start Activity
Intent intent = new Intent(this, TargetActivity.class);
intent.putExtra("key", "value");
startActivity(intent);

// Send SMS
SmsManager.getDefault().sendTextMessage(phone, null, message, null, null);

// Open Map
Uri gmmIntentUri = Uri.parse("geo:35.8,10.6");
Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
startActivity(mapIntent);
```

---

## ✅ Summary

This app demonstrates:

1. **Multi-screen navigation** using Navigation Component
2. **Local data storage** with SQLite
3. **Remote authentication** with PHP/MySQL
4. **Background processing** with Services
5. **Event handling** with BroadcastReceiver
6. **Location services** with Google Maps
7. **User session management** with SharedPreferences
8. **Modern UI** with Material Design Components

---

## 🆕 New Features Added

### 1. **Show Friends Toggle Button** (MapFragment)

A toggle button on the map that shows/hides all saved friends.

#### How it works:

```java
// Toggle button click listener
btnShowFriends.setOnClickListener(v -> toggleShowFriends());

private void toggleShowFriends() {
    showingAllFriends = !showingAllFriends;
    
    if (showingAllFriends) {
        btnShowFriends.setText("Hide Friends");
        // Fetch all friends from PHP server
        new LoadFriendsTask(this).execute();
    } else {
        btnShowFriends.setText("Show Friends");
        hideAllFriendsFromMap();
    }
}
```

#### Data Flow:

```
┌─────────────────┐
│ Click "Show     │
│   Friends"      │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ LoadFriendsTask │ ── AsyncTask background thread
│   .execute()    │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ JSONParser      │
│ .makeRequest()  │ ── HTTP GET to PHP server
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Parse JSON      │
│ to Position[]   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│ Add markers     │
│ to GoogleMap    │
└─────────────────┘
```

#### Colored Markers by Name:

```java
private float getHueForName(String name) {
    int hash = name.hashCode();
    float[] hues = {
        HUE_RED, HUE_ORANGE, HUE_YELLOW, HUE_GREEN,
        HUE_CYAN, HUE_AZURE, HUE_BLUE, HUE_VIOLET
    };
    return hues[Math.abs(hash) % hues.length];
}
```

---

### 2. **Styled Logout Dialog**

Custom dialog matching app theme instead of default Android AlertDialog.

```java
// Create custom dialog
View dialogView = LayoutInflater.from(this)
    .inflate(R.layout.dialog_logout_confirm, null);

AlertDialog dialog = new AlertDialog.Builder(this)
    .setView(dialogView)
    .setCancelable(true)
    .create();

// Transparent background for rounded corners
dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
```

---

### 3. **Fixed Bottom Navigation**

Navigation properly handles back stack when switching tabs:

```java
navView.setOnItemSelectedListener(item -> {
    NavOptions navOptions = new NavOptions.Builder()
        .setPopUpTo(R.id.navigation_home, false)  // Clear back stack
        .setLaunchSingleTop(true)                 // Single instance
        .build();
    
    navController.navigate(item.getItemId(), null, navOptions);
    return true;
});
```

---

## 📏 Simple Polyline Route Approach

### Why Simple Polyline Instead of Directions API?

| Approach | Pros | Cons |
|----------|------|------|
| **Simple Polyline** | Free, no API key needed, instant | Straight line (not real roads) |
| **Directions API** | Real road routes | Paid, requires billing, complex |

### Our Implementation (Simple Polyline):

We draw a **straight geodesic line** between user and friend locations. This is simple, free, and visually indicates direction without needing the Google Directions API.

```java
// In MapFragment.java - setupMapMarkers()

// Draw polyline route between user and friend
mMap.addPolyline(new PolylineOptions()
    .add(userPos, friendPos)     // Two points: start → end
    .width(8f)                   // Line thickness in pixels
    .color(Color.parseColor("#1E88E5"))  // Blue color
    .geodesic(true));            // Follow earth's curvature
```

### What is `.geodesic(true)`?

```
geodesic(false) - Draws straight line on flat projection
geodesic(true)  - Follows Earth's curvature (great circle)

For short distances: Almost no visual difference
For long distances: geodesic(true) is more accurate
```

### Visual Representation:

```
┌─────────────────────────────────────────────────────┐
│                     MAP VIEW                         │
│                                                      │
│           📍 User Location (Blue marker)             │
│              \                                       │
│               \  ← Blue polyline (8px width)         │
│                \                                     │
│                 \                                    │
│                  \                                   │
│                   📍 Friend Location (Red marker)    │
│                                                      │
└─────────────────────────────────────────────────────┘
```

### Distance Calculation:

```java
// Calculate distance between two GPS coordinates
float[] results = new float[1];
Location.distanceBetween(
    userLatitude, userLongitude,    // Point A
    friendLatitude, friendLongitude, // Point B
    results                          // Output array
);

float distanceKm = results[0] / 1000;  // Convert meters → km
tvDistance.setText(String.format("%.1f km", distanceKm));
```

### Why This Approach Works for Our Use Case:

1. **Simplicity** - No additional API calls or billing setup
2. **Speed** - Instant rendering, no network delay
3. **Cost** - 100% free, no API quotas
4. **Visual Clarity** - User can see direction to friend
5. **Sufficient Precision** - For location sharing, exact road isn't critical

### Alternative: Google Directions API (Not Used)

```java
// This would require:
// 1. Enable Directions API in Google Cloud Console
// 2. Set up billing ($$$)
// 3. Make HTTP request to: 
//    https://maps.googleapis.com/maps/api/directions/json
// 4. Parse JSON response with waypoints
// 5. Decode polyline string to LatLng points

// Too complex and costly for this simple use case!
```

---

## 🔧 Profile Fragment Features

### User Information Display:

```java
private void loadUserData() {
    // Get from SessionManager
    String username = sessionManager.getUsername();
    String email = sessionManager.getEmail();
    int userId = sessionManager.getUserId();
    
    // Set avatar initial (first letter of name)
    tvAvatarInitial.setText(username.substring(0, 1).toUpperCase());
    
    // Display user info
    tvUsername.setText(username);
    tvEmail.setText(email);
    tvUserId.setText("#" + userId);
}
```

---

## 📱 Complete App Flow Diagram

```
┌──────────────────────────────────────────────────────────────────┐
│                        APP STARTUP                                │
└────────────────────────────┬─────────────────────────────────────┘
                             │
                             ▼
┌──────────────────────────────────────────────────────────────────┐
│                      SplashActivity                               │
│  • Animation (fade in logo)                                      │
│  • Check SessionManager.isLoggedIn()                             │
└────────────────────────────┬─────────────────────────────────────┘
                             │
              ┌──────────────┴──────────────┐
              │                             │
              ▼                             ▼
      ┌───────────────┐            ┌───────────────┐
      │ LoginActivity │◀──────────▶│ SignupActivity│
      │               │  Navigate  │               │
      │ • Username    │            │ • Username    │
      │ • Password    │            │ • Email       │
      │ • Sign In     │            │ • Password    │
      └───────┬───────┘            │ • Create      │
              │                    └───────────────┘
              │ Success
              ▼
┌──────────────────────────────────────────────────────────────────┐
│                      MainActivity                                 │
│  ┌────────────────────────────────────────────────────────────┐  │
│  │              BottomNavigationView (5 tabs)                  │  │
│  └────────────────────────────────────────────────────────────┘  │
│                                                                   │
│  ┌──────────────────────────────────────────────────────────┐    │
│  │                NavHostFragment                            │    │
│  │  Displays one fragment at a time based on selected tab    │    │
│  └──────────────────────────────────────────────────────────┘    │
└──────────────────────────────────────────────────────────────────┘
              │
              ├── Tab 1: HomeFragment (Locations List)
              │   └── Click item → Navigate to MapFragment with args
              │
              ├── Tab 2: DashboardFragment (Request Location)
              │   └── Send SMS → "Envoyer moi votre position"
              │
              ├── Tab 3: MapFragment (Google Maps)
              │   ├── Show selected friend marker
              │   ├── Show user location
              │   ├── Draw polyline route
              │   └── Toggle: Show/Hide all friends
              │
              ├── Tab 4: NotificationsFragment (Add Location)
              │   └── Form: pseudo, numero, lat, lng → Save to server
              │
              └── Tab 5: ProfileFragment (User Profile)
                  ├── Display user info (from SessionManager)
                  └── Logout button → Clear session → LoginActivity
```

---

> 📌 **Good luck with your interview!** 🚀
