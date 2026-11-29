# SongWiki: The Crowdsourced Music Encyclopedia

SongWiki is an Android application built with Kotlin and Jetpack Compose for music enthusiasts. It acts as a localized, crowdsourced encyclopedia for songs, allowing users to store lyrics, historical context, authors, and translations.

This project was developed as part of the Mobile Software Design module (CA 2026).




## Features

- Full CRUD Operations: Users can Create, Read, Update, and Delete songs using a local Room Database.
- User Authentication: Secure Login and Registration system (checks credentials against the Room DB). Includes "Foolproofing" (Input Validation) to prevent nonsense data.
- Online Lyrics Search (Network): Integrates Retrofit to fetch real-time song lyrics from the lyrics.ovh API.
- Shake to Discover (Sensors): Uses the device's Accelerometer (ShakeDetector). Shaking the phone opens a random song from the database.
- Multilingual Support: Fully localized UI supporting English, Irish (Gaeilge), and Spanish (Español).
- Accessibility First:
    - High-contrast color palette (WCAG compliant).
    - Large touch targets (>= 48dp) and scalable typography.
    - Vector Assets (XML) for crisp icons on any screen size.
    - contentDescription added for TalkBack screen readers.

## Architecture (MVVM)

The app follows the Model-View-ViewModel (MVVM) architecture with Clean Architecture principles:

- Model (Data Layer): Room Database (Entities, DAOs), Retrofit API, and Repository.
- View (UI Layer): Jetpack Compose screens.
- ViewModel (Presentation Layer): Holds the UI state (StateFlow) and handles business logic.

Note: The ViewModel acts as the "Pitcher" (prepares data), and the UI is the "Catcher" (displays it). The Repository acts as the "Manager" bridging the DB and UI.

## Tech Stack

- Language: Kotlin 2.2.10
- UI Framework: Jetpack Compose (Material 3)
- Local Database: Room 2.8.4 (with KSP)
- Network: Retrofit 2.11.0 & Gson
- Navigation: Jetpack Navigation Compose
- Architecture Components: ViewModel, StateFlow, Coroutines

## How to Run

1. Clone the repository.
2. Open the project in Android Studio (Quail 2026.1.1 Patch 2 or newer).
3. Build the project using ./gradlew assembleDebug.
4. Run on an emulator or physical device with Minimum SDK 33 (Target SDK 37).