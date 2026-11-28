# Grin Technology – Users Android App

An Android application that displays a paginated community of users retrieved from the ReqRes API.

The project demonstrates Kotlin, Jetpack Compose, MVVM architecture, Retrofit networking, StateFlow, pagination, pull-to-refresh, Glide image loading, and Material 3 theming.

## Features

- Loads five users per API request
- Automatically requests the next page while scrolling
- Pull-to-refresh support
- Loading, refresh, pagination, error, and retry states
- Circular avatar loading with Glide
- End-of-list indicator
- Light and dark themes
- Edge-to-edge Android UI
- Material 3 design

## Technology Stack

| Area | Technology |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose and Material 3 |
| Architecture | MVVM |
| State management | StateFlow |
| Networking | Retrofit and OkHttp |
| JSON parsing | Gson |
| Images | Glide Compose |
| Async operations | Kotlin Coroutines |
| Build system | Gradle Kotlin DSL |
| Minimum SDK | API 26 |
| Target SDK | API 36 |

## Architecture

```text
MainActivity
    │
    ▼
UserListScreen (Compose UI)
    │
    ├── Observes StateFlow<UserListUiState>
    └── Sends refresh/load actions
              │
              ▼
       UserListViewModel
              │
              ▼
          UserRepository
              │
              ▼
        Retrofit ReqresApi
              │
              ▼
          Reqres REST API
