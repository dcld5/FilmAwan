# FilmAwan

FilmAwan is a modification of **themoviedbAwan**, a movie browsing project created in 2022. This project continues that work by converting the original XML-based UI design to **Jetpack Compose** and updating the app structure around Compose screens.

The app uses [The Movie Database (TMDB)](https://www.themoviedb.org/) to show movie and genre information.

## Features

- Browse movie genres and filter the genre list.
- Find movies by selected genres.
- View movie details, ratings, reviews, and available trailers.
- Navigate between screens using Jetpack Compose Navigation.

## Tech Stack

- Kotlin and Jetpack Compose with Material 3
- AndroidX Lifecycle and Navigation Compose
- Hilt for dependency injection
- Retrofit and OkHttp for TMDB API requests
- Kotlin serialization
- Glide Compose for image loading
- YouTube Player for trailer playback

## Requirements

- Android Studio with Android SDK support for the project's configured compile SDK.
- JDK 17.
- A TMDB API access token.

## Setup

1. Clone or open this project in Android Studio.
2. Add your TMDB API access token to the root `local.properties` file:

   ```properties
   TMDB_ACCESS_TOKEN=your_tmdb_access_token
   ```

   The app reads this value during the build and uses it for TMDB requests. Do not commit your token.
3. Sync Gradle, then run the `app` configuration on an Android device or emulator. The minimum supported Android version is API 24.

## Build

On Windows:

```bat
gradlew.bat assembleDebug
```

On macOS or Linux:

```sh
./gradlew assembleDebug
```

## Project Structure

- `data/` - TMDB API, DTOs, mappers, and repository implementations.
- `domain/` - Movie and genre models, repository contracts, and use cases.
- `presentation/` - Compose screens, UI state, ViewModels, navigation, and theme.
- `di/` - Hilt network and repository modules.

## Attribution

This project uses TMDB data and images. This product uses the TMDB API but is not endorsed or certified by TMDB. See [TMDB's terms of use](https://www.themoviedb.org/terms-of-use) for applicable requirements.

And yes, AI wrote the readme and helped converting the old XML to Compose
