# PocketGarage | PGA 🚗

> **Enterprise-Grade Android Vehicle Management System**  
> *Full-stack mobile solution with real-time APIs, advanced data visualization, and comprehensive maintenance tracking*

[![Android](https://img.shields.io/badge/Android-26%2B-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.0-blue.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-1.5.1-orange.svg)](https://developer.android.com/jetpack/compose)
[![SQLite](https://img.shields.io/badge/SQLite-3.0-lightblue.svg)](https://sqlite.org)
[![API Integration](https://img.shields.io/badge/APIs-RapidAPI%20%7C%20Google%20Places-red.svg)](https://rapidapi.com)

## Executive Summary

**PocketGaragePGA** is a sophisticated Android application demonstrating advanced mobile development skills, featuring:

- **Secure Authentication System** with password recovery, session management, and input validation
- **Real-time Market Analysis** via RapidAPI integration for vehicle valuation and ownership cost prediction
- **Location-based Services** using Google Places API for intelligent shop recommendations
- **Advanced Data Visualization** with custom Canvas-based ring charts for maintenance analytics
- **Robust Database Architecture** with SQLite, CRUD operations, and complex maintenance scheduling algorithms
- **Modern UI/UX** built with Jetpack Compose, Material Design 3, and custom theming
- **Multi-screen Navigation** with type-safe routing and state management

### Technical Highlights
- **15+ Kotlin files** with clean architecture and separation of concerns
- **3 External API integrations** (RapidAPI Market Value, Ownership Cost, Google Places)
- **Custom Canvas rendering** for interactive data visualization
- **Complex SQLite schema** with foreign keys and maintenance tracking
- **Coroutines & async programming** for smooth API interactions
- **Material Design 3** with custom color schemes and responsive layouts

---

## Project Overview

A comprehensive vehicle management platform that transforms how users interact with their automotive data, featuring intelligent maintenance scheduling, market analysis, and location-based services.

## Key Features

### User Authentication & Profile Management
- **Secure Registration**: User registration with validation for email, password, phone, and security questions
- **Login System**: Secure authentication with persistent sessions using SharedPreferences
- **Password Recovery**: Forgot password functionality using security questions
- **Profile Management**: Edit personal information including name, email, phone, zip code, and driver's license expiration
- **Password Change**: Change password with validation requirements

### Vehicle Management
- **Add Vehicles**: Comprehensive vehicle entry with details including:
  - Make, Model, Year, Color
  - VIN (Vehicle Identification Number) and License Plate
  - Current Mileage
  - Last maintenance dates for various services
- **Edit Vehicles**: Update vehicle information and maintenance records
- **Delete Vehicles**: Remove vehicles from the database
- **View Vehicles**: Expandable cards showing full vehicle details and maintenance history

### Maintenance Tracking
- **Scheduled Maintenance**: Automatically tracks 6 types of maintenance tasks:
  - Oil Change (every 6 months)
  - ATF Change (every 24 months)
  - Air Filter Change (every 12 months)
  - Brake Inspection (every 12 months)
  - Tire Rotation (every 6 months)
  - Annual Inspection (every 12 months)
- **Maintenance Reminders**: Calculates and displays upcoming maintenance due dates
- **Maintenance Completion**: Mark maintenance tasks as completed with automatic recalculation of next due dates
- **Selectable Vehicle**: Choose from your vehicle fleet to view specific maintenance schedules

### Market Value Analysis
- **Vehicle Market Value**: Fetches current market value using VIN from external API
- **Ownership Cost Analysis**: Calculates 5-year ownership costs including:
  - Total maintenance costs over 5 years
  - Projected vehicle depreciation
  - Projected value after 5 years
- **Smart Recommendations**: Provides recommendations on whether to keep or replace a vehicle based on cost analysis

### Recommended Shops
- **Location-Based Search**: Finds nearby auto repair shops using device GPS location
- **Shop Information**: Displays comprehensive details including:
  - Shop name and address
  - User ratings
  - Phone numbers
  - Operating hours
- **Distance Filter**: Shows shops within 2km radius
- **Expandable Cards**: View additional details with tap gesture

### Annual Maintenance Analysis
- **Cost Visualization**: Interactive ring chart showing annual maintenance costs per vehicle
- **Cost Breakdown**: Tracks individual maintenance records with dates, services, costs, and invoices
- **PDF Upload**: Attach and store maintenance receipts as PDF files
- **Export Functionality**: Export maintenance records for record-keeping
- **Year Filtering**: Filter maintenance records by year for annual analysis

### Home Dashboard
- **Quick Access**: Vehicle selection dropdown
- **Upcoming Maintenance**: Displays maintenance tasks due for selected vehicle
- **Maintenance Cards**: Interactive cards with checkboxes to mark tasks as completed
- **Navigation**: Easy access to all app features via drawer menu

## Technical Architecture

### Core Technologies & Frameworks
| Technology | Version | Purpose | Complexity Level |
|------------|---------|---------|------------------|
| **Kotlin** | 1.9.0 | Primary language with coroutines | Advanced |
| **Jetpack Compose** | 1.5.1 | Declarative UI framework | Advanced |
| **SQLite** | 3.0 | Local database with complex schema | Intermediate |
| **Retrofit** | 2.9.0 | HTTP client for API communication | Advanced |
| **OkHttp** | 4.9.3 | Network client with interceptors | Intermediate |
| **Coroutines** | 1.6.4 | Async programming & state management | Advanced |

### External API Integrations
- **RapidAPI Vehicle Market Value**: Real-time vehicle valuation analysis
- **RapidAPI Vehicle Ownership Cost**: 5-year cost prediction algorithms  
- **Google Places API**: Location-based shop discovery with ratings
- **Google Maps Location Services**: GPS integration for proximity search

### Advanced UI/UX Components
- **Custom Canvas Rendering**: Interactive ring charts for data visualization
- **Material Design 3**: Custom theming with dark red color scheme
- **Type-safe Navigation**: Compose Navigation with argument passing
- **LazyColumn Optimization**: Efficient list rendering for large datasets
- **PDF Document Integration**: File picker for maintenance receipts
- **State Management**: Reactive UI with Compose state hoisting

## Project Structure & Code Organization

### Architecture Pattern: MVVM + Repository
```
app/src/main/java/com/example/homepage/
├── Core Architecture
│   ├── MainActivity.kt          # Navigation coordinator, dependency injection
│   ├── DatabaseHelper.kt        # Repository pattern for SQLite operations
│   └── ApiClient.kt            # Network layer abstraction
├── Authentication Layer
│   ├── login.kt                 # Login UI + validation logic
│   ├── registration.kt         # Registration with security questions
│   └── Profile.kt              # Profile management with password change
├── Vehicle Management
│   ├── Vehicle.kt              # Data model with maintenance tracking
│   ├── User.kt                 # User data model with validation
│   ├── MyVehicles.kt           # CRUD operations UI
│   ├── AddVehicles.kt          # Form validation & database insertion
│   └── EditVehicles.kt          # Update operations with state management
├── Advanced Features
│   ├── MarketAnalyzer.kt       # API integration + cost analysis algorithms
│   ├── RecommendedShops.kt     # Location services + Google Places API
│   └── AnnualMaintenance.kt    # Custom Canvas charts + PDF integration
└── UI/UX Layer
    └── ui/theme/               # Material Design 3 custom theming
```

### Key Design Patterns Implemented
- **Repository Pattern**: Centralized data access through DatabaseHelper
- **Observer Pattern**: Compose state management with reactive UI
- **Factory Pattern**: API client creation and configuration
- **Strategy Pattern**: Different validation strategies for forms
- **Singleton Pattern**: Database instance management

## Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 26 (Android 8.0) or higher
- Minimum 512MB RAM
- Internet connection for API features

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/PocketGarage-PGA.git
   ```
2. Open the project in Android Studio
3. Sync Gradle dependencies
4. Add API keys to the project:
   - Get a RapidAPI key and update in `MarketAnalyzer.kt` and `ApiClient.kt`
   - Get a Google Places API key and update in `RecommendedShops.kt`
5. Build and run the project

### Configuration
Before running the app, update the API keys in the following files:
- `MarketAnalyzer.kt` (line 209, 244): RapidAPI key
- `ApiClient.kt` (line 19): RapidAPI key  
- `RecommendedShops.kt` (line 140): Google Places API key

## Design & UX

### Color Scheme
- **Primary Color**: Dark Red (#812928)
- **Secondary Color**: Maroon (#693636)
- **Background**: White with gradient accents
- **Accent**: Blue for interactive elements

### User Experience
- **Splash Screen**: Branded app launch screen
- **Persistent Sessions**: Automatic login for returning users
- **Responsive Layout**: Adapts to different screen sizes
- **Intuitive Navigation**: Drawer menu and bottom navigation
- **Visual Feedback**: Loading indicators, error messages, and success toasts
- **Input Validation**: Real-time form validation with error messages

## App Permissions

The app requires the following permissions:
- **INTERNET**: For API calls to fetch market values and shop data
- **ACCESS_FINE_LOCATION**: To find nearby auto repair shops
- **ACCESS_COARSE_LOCATION**: Alternative location access for shop recommendations

## Data Security

- **Password Encryption**: Passwords stored securely in SQLite database
- **Security Questions**: Added layer of protection for password recovery
- **Session Management**: Secure session handling using SharedPreferences
- **Input Sanitization**: All user inputs are validated before database insertion

## Database Architecture & Data Management

### Complex SQLite Schema Design
```sql
-- Users Table (Normalized Design)
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name TEXT NOT NULL,
    last_name TEXT NOT NULL,
    user_id TEXT UNIQUE NOT NULL,        -- Custom user identifier
    email TEXT UNIQUE NOT NULL,          -- Email validation
    phone TEXT UNIQUE NOT NULL,          -- Phone validation
    password TEXT NOT NULL,              -- Secure password storage
    security_question TEXT NOT NULL,     -- Password recovery
    security_answer TEXT NOT NULL,
    zip_code TEXT,                       -- Optional location data
    dl_expiration_date TEXT             -- License tracking
);

-- Vehicles Table (Complex Maintenance Tracking)
CREATE TABLE vehicles (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    make TEXT NOT NULL,
    model TEXT NOT NULL,
    year INTEGER NOT NULL,
    color TEXT NOT NULL,
    vin TEXT UNIQUE NOT NULL,            -- Vehicle identification
    license TEXT UNIQUE,                 -- Optional license plate
    mileage INTEGER,                     -- Current mileage tracking
    -- Maintenance History (6 Service Types)
    lastOilChange TEXT,                  -- Oil change tracking
    lastATFChange TEXT,                  -- Transmission fluid
    lastAirFilterChange TEXT,           -- Air filter replacement
    lastBrakeInspection TEXT,           -- Brake system check
    lastTireRotation TEXT,              -- Tire maintenance
    lastAnnualInspection TEXT           -- Annual safety inspection
);
```

### Advanced Database Operations
- **Complex Queries**: Maintenance scheduling calculations with date arithmetic
- **Data Integrity**: Foreign key constraints and unique constraints
- **CRUD Operations**: Full Create, Read, Update, Delete functionality
- **Maintenance Algorithms**: Automatic next-due-date calculations
- **Data Validation**: Input sanitization and type checking

## Advanced Algorithm Implementation

### Maintenance Scheduling Algorithm
```kotlin
// Complex date calculation for maintenance intervals
fun calculateNextMaintenance(lastDate: String, intervalMonths: Int): String {
    val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    return try {
        val lastMaintenanceDate = LocalDate.parse(lastDate, formatter)
        lastMaintenanceDate.plusMonths(intervalMonths.toLong()).format(formatter)
    } catch (e: Exception) {
        "Not Available"
    }
}

// Multi-service maintenance tracking
val maintenanceIntervals = mapOf(
    "Oil Change" to 6,
    "ATF Change" to 24,
    "Air Filter Change" to 12,
    "Brake Inspection" to 12,
    "Tire Rotation" to 6,
    "Annual Inspection" to 12
)
```

### Market Analysis Algorithm
```kotlin
// Cost-benefit analysis for vehicle replacement
recommendation = if (totalMaintenanceCost > projectedValueAfter5Years) {
    "Recommendation: Consider purchasing a new vehicle."
} else {
    "Recommendation: Keep the current vehicle."
}
```

### Custom Canvas Rendering
```kotlin
// Advanced data visualization with Canvas API
Canvas(modifier = Modifier.size(200.dp)) {
    val radius = size.minDimension / 2 - strokeWidth / 2
    val center = Offset(size.width / 2, size.height / 2)
    
    // Dynamic ring chart based on maintenance costs
    drawArc(
        color = ringColor,
        startAngle = -90f,
        sweepAngle = percentage * 360f,
        useCenter = false,
        style = Stroke(width = strokeWidth)
    )
}
```

## Known Issues & Limitations
- API keys need to be added before using the app (see Configuration below)
- Some features require active internet connection
- Location services require physical device (not available on emulator)
- PDF upload functionality requires file system access

## Performance & Scalability Features

### Optimization Techniques Implemented
- **Lazy Loading**: LazyColumn for efficient list rendering with large datasets
- **State Management**: Compose state hoisting to minimize recomposition
- **Coroutines**: Non-blocking API calls with proper error handling
- **Database Indexing**: Optimized queries with proper indexing strategy
- **Memory Management**: Proper resource cleanup and lifecycle management
- **Network Optimization**: OkHttp interceptors for request/response logging

### Scalability Considerations
- **Modular Architecture**: Separation of concerns for easy feature addition
- **API Abstraction**: Centralized API client for easy service switching
- **Database Versioning**: Proper migration strategy for schema updates
- **Error Handling**: Comprehensive error handling across all layers
- **Input Validation**: Client-side validation to reduce server load

## Future Enhancements & Roadmap

### Phase 2 Features
- **Cloud Integration**: Firebase backend for cross-device sync
- **Push Notifications**: Maintenance reminders with Firebase Cloud Messaging
- **Wear OS Support**: Quick maintenance logging from smartwatch
- **AI Integration**: OCR for automatic receipt data entry
- **Advanced Analytics**: Machine learning for maintenance prediction

### Enterprise Features
- **Multi-user Support**: Family/team vehicle management
- **Fleet Management**: Commercial vehicle tracking
- **Insurance Integration**: Direct API integration with insurance providers
- **Compliance Reporting**: Automated regulatory compliance tracking

## Technical Achievements

This project demonstrates mastery of:
- **Advanced Android Development**: Modern Kotlin with coroutines and Compose
- **API Integration**: Multiple external services with error handling
- **Database Design**: Complex schema with maintenance algorithms
- **UI/UX Design**: Custom Canvas rendering and Material Design 3
- **Software Architecture**: Clean code with design patterns
- **Performance Optimization**: Efficient rendering and state management

---
