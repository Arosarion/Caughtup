# Caughtup

Caughtup is a TV and movie tracker app built on Android. Search for what to watch, keep a watchlist, check off episodes as you go, rate what you've seen, and build a profile of your favorites. 

This project is based on a pre-existing app named Bingers. 

Built with Kotlin and Jetpack Compose. Title data comes form [The Movie Database (TMDB)](https://www.themoviedb.org/), and your tracking data is stored on-device in a Room database.

---
<p align="center">
  <img src="docs/screenshots/shows.png" width="220" />
  <img src="docs/screenshots/show-detail.png" width="220" />
  <img src="docs/screenshots/profile.png" width="220" />
</p>

## Features
---
# Caughtup

Caughtup is a TV and movie tracker app built on Android. Search for what to watch, keep a watchlist, check off episodes as you go, rate what you've seen, and build a profile of your favorites.

This project is based on a pre-existing app named Bingers.

Built with Kotlin and Jetpack Compose. Title data comes from [The Movie Database (TMDB)](https://www.themoviedb.org/), and your tracking data is stored on-device in a Room database.

---
<p align="center">
  <img src="docs/screenshots/shows.png" width="220" />
  <img src="docs/screenshots/show-detail.png" width="220" />
  <img src="docs/screenshots/profile.png" width="220" />
</p>

## Features
---

- **Shows home:** each tracked show appears as an episode card, with _Watch Next_ and _Last Seen_ sections, so you always see the exact episode to watch next.
- **Episode tracking:** check off individual episodes, or mark a whole show watched. A show moves between Watchlist, Watching and Completed automatically, and can only be in one at a time.
- **Skipped-episode prompt:** if you check an episode while earlier ones are unchecked, a dialog offers to mark the earlier ones too (or to stop asking for that show). "Next Up" always moves past the furthest episode you've watched.
- **Movies:** add movies to your watchlist or mark them watched.
- **Explore:** browse new, popular, trending and anticipated shows and movies, and search by title.
- **Ratings:** rate episodes and movies from 1 to 5. A show's score is the average of its rated episodes.
- **Favorites:** heart any show or movie to add it to your All-Time Favorites on your profile.
- **Profile:** edit your name, username, profile photo and banner (with input validation), see live counts for your list and completed titles, and open My List, Completed Titles and My Ratings.
- **User feedback:** toasts for actions and connection problems (with separate messages for "no internet" and "TMDB unavailable"), and confirmation dialogs before anything is removed.
- **Release calendar:** see upcoming movie releases and show premieres by month.
- **Rotation:** works in portrait and landscape, and keeps your place when the screen rotates.

## Tech stack
---

|Area|Library / approach|
|---|---|
|Language & UI|Kotlin, Jetpack Compose, Material 3|
|Navigation|Navigation Compose (typed route arguments)|
|Architecture|ViewModel + StateFlow, repositories for network data|
|Local storage|Room (entities, DAOs, Flow queries, transactions), SharedPreferences for small settings|
|Networking|Retrofit with a TMDB API service|
|Images|Coil, system photo picker for profile images|
|Code generation|KSP (Room compiler)|

## Project structure
---

```
app/src/main/java/com/example/caughtup/
├── data/            # TMDB API service, DTOs, Show/Movie/Search repositories
│   └── local/       # Room: AppDatabase, entity/, Dao/
└── ui/
    ├── components/  # Reusable composables, dialogs, toasts and UI models
    ├── navigation/  # Routes and route helpers
    ├── screens/     # Screens and their ViewModels
    └── theme/
```

## Getting started
---

### Prerequisites

- Android Studio (latest stable)
- A free TMDB API key: create an account at [themoviedb.org](https://www.themoviedb.org/) and request a key under **Settings → API**

### Setup

1. Clone the repository:

    ```
    git clone https://github.com/Arosarion/Caughtup.git
    ```

2. Open the project in Android Studio and let Gradle sync.
3. Add your TMDB key to `local.properties` in the project root. This file is git-ignored, so your key is never committed:

    ```
    TMDB_API_KEY=your_key_here
    ```

4. Run the app on an emulator or a device.

The app reads the key through `build.gradle.kts` at build time. Without a key it still launches, but no data loads.

> **Course submission:** the submitted zip already includes a `local.properties` with a key, plus a prebuilt APK. See `README_SUBMISSION.md` for run instructions and where each assignment requirement is implemented.

## Data model
---

A single local user is stored in Room with these tables:

- `users`
- `tracked_titles` (one row per show or movie, with a status of Watchlist, Watching or Completed, plus a rating)
- `episode_progress` (one row per watched episode, with an optional rating)
- `favorites`
- `follows`

## Roadmap
---

Not implemented yet (scoped out of the first version):

- Follow other users and view their profiles and ratings (the Followers/Following lists are wired to the database but empty)
- Episode and show comments
- Direct messages
- Cast screen
- Spoiler protection
- Show year and poster artwork on tracked shows
- Tests for the repository and ViewModel layers

## Acknowledgements
---

This product uses the TMDB API but is not endorsed or certified by TMDB. All title data and images are provided by [The Movie Database](https://www.themoviedb.org/).
- **Shows home:** each tracked show appears as an episode card, with _Watch Next_ and _Last Seen_ sections, so you always see the exact episode to watch next.
- **Episode tracking:** check off individual episodes, or mark a whole show watched. A show moves between Watchlist, Watching and Completed automatically, and can only be in one at a time.
- **Movies:** add movies to your watchlist or mark them watched.
- **Explore:** browse new, popular, trending and anticipated shows and movies, and search by title.
- **Ratings:** rate episodes and movies from 1 to 5. A show's score is the average of its rated episodes.
- **Favorites:** heart any show or movie to add it to your All-Time Favorites on your profile.
- **Profile:** live counts for your list and completed titles, favorites row, and quick access to My List, Completed Titles and My Ratings.
- **Release calendar:** see upcoming movie releases and show premieres by month.

## Tech stack
---

|Area|Library / approach|
|---|---|
|Language & UI|Kotlin, Jetpack Compose, Material 3|
|Navigation|Navigation Compose (typed route arguments)|
|Architecture|ViewModel + StateFlow, repositories for network data|
|Local storage|Room (entities, DAOs, Flow queries, transactions)|
|Networking|Retrofit with a TMDB API service|
|Images|Coil|
|Code generation|KSP (Room compiler)|

## Project structure
---

```
app/src/main/java/com/example/caughtup/
├── data/            # TMDB API service, DTOs, Show/Movie/Search repositories
│   └── local/       # Room: AppDatabase, entity/, Dao/
└── ui/
    ├── components/  # Reusable composables and UI models
    ├── navigation/  # Routes and route helpers
    ├── screens/     # Screens and their ViewModels
    └── theme/
```

## Getting started
---

### Prerequisites

- Android Studio (latest stable)
- A free TMDB API key: create an account at [themoviedb.org](https://www.themoviedb.org/) and request a key under **Settings → API**

### Setup

1. Clone the repository:
    
    ```
    git clone https://github.com/<your-username>/Caughtup.git
    ```
    
2. Open the project in Android Studio and let Gradle sync.
3. Add your TMDB key to `local.properties` in the project root. This file is git-ignored, so your key is never committed:
    
    ```
    TMDB_API_KEY=your_key_here
    ```
    
4. Run the app on an emulator or a device.

The app reads the key through `build.gradle.kts` at build time. Without a key it still launches, but no data loads.

## Data model
---

A single local user is stored in Room with these tables:

- `users`
- `tracked_titles` (one row per show or movie, with a status of Watchlist, Watching or Completed, plus a rating)
- `episode_progress` (one row per watched episode, with an optional rating)
- `favorites`
- `follows`

## Roadmap
---

- Follow other users and view their profiles and ratings
- Episode comments
- Edit profile (name, avatar, banner)
- Show year and poster artwork on tracked shows
- Tests for the repository and ViewModel layers

## Acknowledgements
---

This product uses the TMDB API but is not endorsed or certified by TMDB. All title data and images are provided by [The Movie Database](https://www.themoviedb.org/).