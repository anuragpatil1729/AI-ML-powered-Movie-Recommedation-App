# Movie App

A modern Android movie discovery application built with Kotlin and Jetpack Compose that leverages The Movie Database (TMDb) API to provide users with comprehensive movie information, personalized recommendations, and favorites management.

## Features

### 🏠 Home Screen
- Curated display of popular, top-rated, and upcoming movies
- Featured movie banner with backdrop imagery
- Horizontal scrollable movie lists by category
- Quick search access from the top bar

### 🔍 Search & Discovery
- Advanced search with multiple filters:
  - Title-based search
  - Release year range (1900-2024)
  - Rating range (0-10)
- Genre-based filtering
- Infinite scroll pagination for browsing results

### ⭐ Recommendations
- Personalized movie discovery based on:
  - Preferred genres
  - Year range preferences
  - Minimum rating threshold
- Curated results matching user criteria

### ❤️ Favorites
- Add/remove movies to favorites
- Persistent storage across app sessions
- Dedicated favorites screen for quick access
- Visual indicator on movie detail pages

### 🎬 Movie Details
- Comprehensive movie information including:
  - High-quality backdrop and poster images
  - Plot overview and synopsis
  - IMDb rating
  - Full cast list with profile images
  - Streaming availability (Where to Watch)
- Favorite toggle button

## Technical Stack

### Architecture
- **MVVM (Model-View-ViewModel)** pattern
- **Repository Pattern** for data management
- **Unidirectional Data Flow** with StateFlow

### UI Framework
- **Jetpack Compose** - Modern declarative UI
- **Material Design 3** - Contemporary design system
- **Navigation Component** - Type-safe navigation
- **Coil** - Efficient image loading

### Networking
- **Retrofit** - REST API client
- **Gson** - JSON serialization
- **Coroutines** - Asynchronous operations

### Data Persistence
- **DataStore** - Preferences storage
- **File-based storage** - Favorites management

### Key Libraries
```gradle
- androidx.compose (UI)
- androidx.lifecycle (ViewModels)
- androidx.navigation (Navigation)
- retrofit2 (Networking)
- coil-compose (Image loading)
- androidx.datastore (Settings)
- kotlinx.coroutines (Async operations)
```

## Project Structure

```
app/
├── data/
│   ├── FavoritesManager.kt      # Manages favorite movies persistence
│   └── SettingsManager.kt       # Handles app settings (theme, etc.)
├── network/
│   ├── TmdbApi.kt              # API interface definitions
│   ├── RetrofitInstance.kt     # Retrofit configuration
│   ├── MovieRepository.kt      # Data repository layer
│   └── Models (Movie, Genre, etc.)
├── ui/
│   ├── HomeScreen.kt           # Main landing page
│   ├── SearchScreen.kt         # Search interface
│   ├── MovieList.kt            # Results display
│   ├── MovieDetailScreen.kt    # Detailed movie view
│   ├── FavoritesScreen.kt      # Saved movies
│   ├── RecommendationScreen.kt # Personalized discovery
│   ├── MainScreen.kt           # Navigation container
│   └── theme/                  # App theming
└── viewmodel/
    ├── MovieViewModel.kt       # Movie data management
    ├── FavoriteMoviesViewModel.kt
    └── RecommendationViewModel.kt
```

## Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- Android SDK API 24+ (Android 7.0)
- TMDb API Key

### Installation

1. **Get TMDb API Key**
   - Visit [The Movie Database](https://www.themoviedb.org/)
   - Create a free account
   - Navigate to Settings → API
   - Generate an API key

3. **Configure API Key**
   
   Create or edit `local.properties` in the project root:
   ```properties
   TMDB_API_KEY=your_api_key_here
   ```

   Update `app/build.gradle.kts`:
   ```kotlin
   android {
       defaultConfig {
           buildConfigField("String", "TMDB_API_KEY", "\"${project.findProperty("TMDB_API_KEY")}\"")
       }
       buildFeatures {
           buildConfig = true
       }
   }
   ```

3. **Build and Run**
   - Open project in Android Studio
   - Sync Gradle files
   - Run on emulator or physical device

## API Integration

The app uses TMDb API v3 endpoints:

- `/discover/movie` - Movie discovery with filters
- `/search/movie` - Text-based search
- `/movie/top_rated` - Top rated movies
- `/movie/upcoming` - Upcoming releases
- `/movie/{id}` - Detailed movie information
- `/genre/movie/list` - Available genres

All API calls include:
- API key authentication
- Query parameter filtering
- Pagination support
- Error handling

## Features in Detail

### Infinite Scroll Implementation
Automatically loads more content as users scroll, using LazyGrid state monitoring to detect when additional pages should be fetched.

### Genre Filtering
Dynamic genre chips that filter results in real-time, with visual selection states and "All" option to clear filters.

### Favorites Persistence
File-based storage system that maintains favorite movie IDs across app sessions, with efficient add/remove operations.

### Image Caching
Coil library handles image loading with automatic caching, placeholder support, and optimized memory management.

### Dark Theme Support
DataStore-backed theme preference system with Material Design 3 color schemes for both light and dark modes.

## Building for Production

1. **Generate signed APK/Bundle**
   - Build → Generate Signed Bundle/APK
   - Create or use existing keystore
   - Select release build variant

2. **ProGuard/R8 Configuration**
   - Already configured in `build.gradle.kts`
   - Keeps necessary classes for Retrofit and Gson

3. **Version Management**
   Update in `app/build.gradle.kts`:
   ```kotlin
   versionCode 1
   versionName "1.0"
   ```

## Known Limitations

- Streaming availability limited to US region
- Requires active internet connection
- API rate limits apply (TMDb free tier)
- No offline caching of movie data

## Future Enhancements

- [ ] Offline mode with local database
- [ ] User authentication and cloud sync
- [ ] Watchlist functionality
- [ ] Movie reviews and ratings
- [ ] Trailer playback
- [ ] Social sharing features
- [ ] Multiple language support
- [ ] Advanced filtering (cast, director, etc.)

## License

This project is intended for educational purposes. Please ensure compliance with TMDb API terms of service when using their data.

## Acknowledgments

- [The Movie Database (TMDb)](https://www.themoviedb.org/) for providing the API
- Android Jetpack team for excellent libraries
- Material Design for UI/UX guidelines

## Support

For issues, questions, or suggestions, please reach out for assistance.

---

**Note:** Remember to never commit your API key to version control. Always use `local.properties` or environment variables for sensitive credentials.
