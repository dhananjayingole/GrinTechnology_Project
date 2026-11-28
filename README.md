# Users List – Grin Technologies Android Machine Test

An Android app that shows a paginated list of users from the ReqRes API, built with **Kotlin**, **Jetpack Compose** and **MVVM**.

## Features

- Paginated list: **5 records per page**, next page loads automatically as the user scrolls near the end
- **Progress indicator** at the bottom of the list while a new page is loading
- **Pull to refresh**: reloads from page 1
- User avatar loading and caching with **Glide**
- Loading, error and retry states (first load, next page, and refresh)
- End-of-list message when the last page is reached
- Light and dark theme support

## Screens

| Screen | Description |
|---|---|
| Users | Paginated list of users (avatar, name, email) with pull to refresh |

## Tech Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose (Material 3), `LazyColumn` (the Compose equivalent of RecyclerView) |
| Architecture | MVVM (Model, Repository, ViewModel, UI) |
| Networking | Retrofit + OkHttp (+ logging interceptor) |
| JSON | Gson |
| Image loading and caching | Glide |
| Async and state | Kotlin Coroutines, StateFlow |

## Architecture

```
UI (Compose)  ──►  ViewModel  ──►  Repository  ──►  Retrofit API  ──►  reqres.in
UserListScreen    UserListViewModel   UserRepository   ReqresApi
      ▲                 │
      └── StateFlow<UserListUiState> (single source of truth for the UI)
```

- **UI** only renders `UserListUiState` and forwards events (`loadNextPage`, `refresh`).
- **ViewModel** holds the state, tracks the current page and prevents duplicate requests.
- **Repository** calls the API and converts failures into readable error messages.
- **Data layer** contains the Retrofit interface, OkHttp client and models.

## Project Structure

```
app/src/main/java/eu/tutorials/grintechnology_project/
├── MainActivity.kt
├── data/
│   ├── model/
│   │   ├── User.kt
│   │   └── UsersResponse.kt
│   ├── remote/
│   │   ├── ReqresApi.kt
│   │   └── RetrofitClient.kt
│   └── repository/
│       └── UserRepository.kt
└── ui/
    ├── UserListViewModel.kt
    ├── UserListScreen.kt
    ├── components/
    │   └── UserItem.kt
    └── theme/
        └── Theme.kt
```

## API

```
GET https://reqres.in/api/users?page=1&per_page=5
```

The response contains `page`, `per_page`, `total`, `total_pages` and a `data` array of users.
The app stops requesting pages once `page >= total_pages`.

## Setup

ReqRes now requires a free API key for all `/api/*` requests.

1. Create a free key at https://app.reqres.in
2. Open (or create) `local.properties` in the project root and add:

   ```properties
   REQRES_API_KEY=your_key_here
   ```

   No quotes, no spaces. This file is git-ignored, so the key is never committed.
3. Sync Gradle and run the app (minSdk 26).

The key is read in `app/build.gradle.kts` and exposed as `BuildConfig.REQRES_API_KEY`.
`RetrofitClient` adds it to every request as the `x-api-key` header.

## Build the APK

```
./gradlew assembleDebug
```

Output: `app/build/outputs/apk/debug/app-debug.apk`

## Author

Dhananjay Ingole
GitHub: https://github.com/dhananjayingole
