# RadioApp
## 📱 Screenshots

<p align="center">
  <img width="250" alt="Screenshot 1" src="https://github.com/user-attachments/assets/d4d8d1b1-1a73-497a-af46-a03d00606e13" />
  &nbsp;&nbsp;
  <img width="250" alt="Screenshot 2" src="https://github.com/user-attachments/assets/f8476712-af1b-4735-9ccc-2bb3c66f3b26" />
  &nbsp;&nbsp;
  <img width="250" alt="Screenshot 3" src="https://github.com/user-attachments/assets/bf80ae7f-994b-47d0-91f1-30c1cec36f91" />
</p>

A modern, highly resilient, and beautifully designed Android Radio application built with the latest Android development standards. Enjoy thousands of live radio stations worldwide, smoothly integrated with dynamic Material 3 components and robust background playback.

## 🚀 Features

* **Global Radio Access**: Browse, search, and discover live radio stations by genre, popularity, and votes using the community-driven Radio Browser API.
* **Modern UI/UX**: Built entirely with Jetpack Compose featuring an edge-to-edge design, Material 3 dynamic theming, and an interactive draggable Expandable Player.
* **Intelligent Audio Engine**: Powered by AndroidX Media3 (ExoPlayer). Features an intelligent auto-skip mechanism that automatically detects dead streams/broken URLs and skips to the next available station in your playlist without hanging the UI.
* **Background Playback**: Seamless background listening via `MediaSessionService`.
* **Favorites System**: Save your favorite stations locally for quick access and play them as a continuous playlist.

## 🏗️ Architecture & System Design

The application follows the **MVVM (Model-View-ViewModel)** architecture pattern, leveraging Unidirectional Data Flow (UDF) to keep the UI perfectly synchronized with the underlying audio state.

### Block Diagram

```mermaid
graph TD
    subgraph Presentation Layer
        UI["Jetpack Compose UI (Activities & Screens)"]
        VM["ViewModels (Home, Browse, Favorites)"]
    end

    subgraph Audio Engine Layer
        RPM["RadioPlayerManager (Playback State & Logic)"]
        Exo["Media3 ExoPlayer"]
        Service["RadioPlayerService (MediaSessionService)"]
    end

    subgraph Data Layer
        Repo["Repository (Data Management)"]
        API["Radio-Browser API (Remote Source)"]
        DB["Local Database (Favorites)"]
    end

    UI -- "Observes StateFlow / Triggers Actions" --> VM
    VM -- "Controls" --> RPM
    VM -- "Fetches Data" --> Repo
    
    RPM -- "Commands (Play/Pause/Skip)" --> Exo
    RPM -- "Binds" --> Service
    
    Repo -- "HTTP Requests" --> API
    Repo -- "Read/Write" --> DB
    
    Exo -. "Streams Audio" .-> API
```

### Core Components

1. **Jetpack Compose UI**: 
   - `MainActivity.kt`: Hosts the `NavHost` and the global `ExpandablePlayer`.
   - Screens (`HomeScreen`, `BrowseScreen`, `GenreDetailScreen`, `FavoritesScreen`): Stateless composables that react to `UiState` and `PlayerState`.
2. **RadioPlayerManager**: 
   - A Singleton class injected via Hilt that acts as the bridge between the UI and ExoPlayer.
   - Handles intelligent error recovery, queue management, and exposes the current playing state as Kotlin `StateFlow`s.
3. **MediaSessionService**: 
   - `RadioPlayerService` runs the media session, allowing the app to be controlled via Bluetooth devices, Android Auto, and lock screen media controls.

## 🛠️ Tech Stack

* **Language**: [Kotlin](https://kotlinlang.org/)
* **UI Toolkit**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material 3)
* **Architecture**: MVVM + Clean Architecture principles
* **Dependency Injection**: [Dagger Hilt](https://dagger.dev/hilt/)
* **Media Playback**: [AndroidX Media3 ExoPlayer](https://developer.android.com/media/media3)
* **Asynchronous Programming**: Kotlin Coroutines & Flow
* **Image Loading**: [Coil](https://coil-kt.github.io/coil/compose/)
* **Networking**: Retrofit / OkHttp
* **Local Persistence**: Room Database

## 🔧 Setup & Installation

1. Clone the repository.
2. Open the project in **Android Studio**.
3. Sync Gradle files.
4. Build and run on an Android emulator or physical device running Android 8.0 (API 26) or higher.

*(Note: The app requires an active internet connection to stream audio and fetch station metadata).*
