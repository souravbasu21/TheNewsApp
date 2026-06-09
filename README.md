# The News App

An Android news application written in Kotlin. The app fetches headlines and search results from NewsAPI, lets users save favorite articles locally, and displays full articles in an in-app WebView.

## Architecture

The project follows Clean Architecture with Gradle modules for each layer:

- `:domain`: pure Kotlin module with business models, repository contract, and use cases.
- `:data`: Android library module with Retrofit API, DTOs, Room database, entities, mappers, and repository implementation.
- `:presentation`: Android library module with Jetpack Compose UI, navigation, theme, screen state helpers, and ViewModel.
- `:app`: Android application module with the launcher activity, app resources, and dependency wiring.

Dependency direction:

```text
:domain
:data -> :domain
:presentation -> :domain
:app -> :data + :domain + :presentation
```

This keeps framework and data-source details out of the domain layer while allowing the presentation layer to depend on domain use cases instead of concrete data implementations.

## UI

The UI is built with Jetpack Compose and Material 3. XML layouts, fragments, RecyclerView adapters, Safe Args, and XML navigation have been replaced with Compose screens and Navigation Compose.

Main screens:

- Headlines
- Search
- Favorites
- Article detail WebView

## Tech Stack

- Kotlin
- Jetpack Compose
- Material 3
- Navigation Compose
- ViewModel and StateFlow
- Coroutines
- Retrofit and Gson
- Room
- Glide
- KSP

## Setup

1. Clone the repository.
2. Open the project in Android Studio.
3. Add your NewsAPI key in:

```text
data/src/main/java/com/example/thenewsapp/data/remote/ApiConstants.kt
```

4. Build and run the app on an emulator or physical device.

## Build

```powershell
.\gradlew.bat assembleDebug
```

## Notes

The app currently uses a lightweight manual dependency setup inside `NewsActivity`. A future improvement would be adding dependency injection with Hilt or Koin.
