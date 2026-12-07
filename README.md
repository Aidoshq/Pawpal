# PawPal

Android Development Final Project — Fall 2026
Kazakh-British Technical University (KBTU)

## About

PawPal is a pet care management application that helps
pet owners organize pet profiles, care tasks, reminders,
and pet care recommendations.

## Features

- Firebase authentication
- User-specific pet profiles
- Create, read, update and delete pets
- Care task management
- Completed tasks and task restoration
- Reminder notifications
- Search, filtering and sorting
- Persistent sorting preferences
- Pet care tips from a remote JSON API
- Offline caching with Room
- Location and nearby veterinary clinic search
- Light and dark themes
- Form validation and error handling

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Programming language |
| Jetpack Compose | Declarative UI |
| Material 3 | Design system |
| Navigation Compose | Screen navigation |
| MVVM | Presentation architecture |
| Clean Architecture | Separation of responsibilities |
| Koin | Dependency injection |
| Room | Local database and caching |
| SharedPreferences | User preferences |
| Retrofit | HTTP requests |
| Gson | JSON deserialization |
| Firebase Auth | Authentication |
| Cloud Firestore | Cloud database |
| Firebase Messaging | Push notifications |
| WorkManager | Scheduled reminders |
| Coroutines | Asynchronous operations |
| Flow and StateFlow | Reactive data and UI state |
| Google Location Services | Device location |

## Architecture

```mermaid
flowchart TD
    UI[Compose UI] --> VM[ViewModel]
    VM --> UC[Use Cases]
    VM --> RI[Repository Interfaces]
    UC --> RI
    RI -. implemented by .-> REPO[Repository Implementations]
    REPO --> ROOM[Room Database]
    REPO --> FIREBASE[Firebase Firestore]
    REPO --> API[Retrofit API]
    REPO --> PREF[SharedPreferences]
    KOIN[Koin DI] -. provides dependencies .-> VM
    KOIN -. provides dependencies .-> UC
    KOIN -. provides dependencies .-> REPO
```

## Package Structure

```text
com.example.pawpal/
├── presentation/
│   ├── screen/
│   ├── viewmodel/
│   ├── state/
│   ├── components/
│   ├── navigation/
│   └── theme/
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
├── data/
│   ├── local/
│   │   ├── entity/
│   │   ├── dao/
│   │   └── database/
│   ├── remote/
│   ├── repository/
│   └── mapper/
├── di/
├── MainActivity.kt
└── PawPalApplication.kt
```

## Database

Room stores three tables:

- pets
- care_tasks
- tips

Pet and care task records are associated with the
authenticated user's ID.

Cloud Firestore stores user-specific data under:

```text
users/{uid}/pets/{petId}
users/{uid}/tasks/{taskId}
```

Room migration from version 1 to version 2 adds
the tips cache without deleting existing records.

## Remote API

Pet care recommendations are retrieved using Retrofit
from a static JSON resource hosted on GitHub.

https://raw.githubusercontent.com/Aidoshq/Pawpal/final-project/api/pet-tips.json

Successfully retrieved recommendations are cached
in Room and can be accessed without an internet connection.

No separate API key is required for this JSON resource.

## Setup Instructions

1. Clone the repository and select the final-project branch.
2. Open the project in Android Studio.
3. Configure the Gradle JDK and sync dependencies.
4. Create or configure a Firebase project.
5. Register an Android app with package com.example.pawpal.
6. Place the Firebase google-services.json file in app/.
7. Enable Email/Password authentication.
8. Enable Cloud Firestore and configure owner-only rules.
9. Run the application on an emulator or Android device.

Minimum Android SDK: 24.

## Skills and Implementation

| Requirement | Implementation |
|---|---|
| AR-1 Layered architecture | presentation, domain, data, di packages |
| AR-2 Clean domain | domain/model and domain/repository |
| AR-3 Repository pattern | PetRepository and PetRepositoryImpl |
| AR-4 Use cases | AddPetUseCase, UpdatePetUseCase |
| AR-5 MVVM and StateFlow | HomeViewModel, TasksViewModel, TipsViewModel, LoginViewModel |
| AR-6 UDF | Screen callbacks and ViewModel state |
| AR-7 Dependency injection | AppModule, DatabaseModule, NetworkModule, FirebaseModule |
| AR-8 Mappers | FirestoreMappers, TipMappers |
| AR-9 Single Activity | MainActivity.kt |
| AR-10 Service | PawPalMessagingService.kt |
| FN-2 CRUD | PetRepositoryImpl.kt |
| FN-3 Navigation | MainActivity.kt |
| FN-4 Networking | ApiService.kt, NetworkModule.kt |
| FN-5 UI states | HomeUiState, TasksUiState, TipsUiState |
| FN-6 Room | PawPalDatabase, PetDao, CareTaskDao |
| FN-7 Preferences | SettingsRepositoryImpl.kt |
| FN-8 Offline caching | TipDao, TipsRepositoryImpl |
| FN-9 Rotation | ViewModels, rememberSaveable |
| FN-10 Coroutines | viewModelScope |
| FN-11 Flow | Room DAO, stateIn |
| FN-12 Device features | NearMeScreen, notifications |
| FN-13 Authentication | LoginViewModel, AuthRepositoryImpl |
| FN-14 Cloud data | PetRepositoryImpl and Firestore rules |
| UI-1 Compose | presentation/screen |
| UI-2 Lazy lists | HomeScreen, DetailScreen, TipsScreen |
| UI-3 Custom theme | presentation/theme |
| UI-8 Validation | LoginScreen, CareTaskScreen |
| UI-10 Compose state | Screen state and ViewModels |
| CQ-1 Kotlin | Data classes, sealed interfaces |
| CQ-2 Null safety | Nullable types and safe operators |

## APK

The debug APK can be downloaded from GitHub Releases.

https://github.com/Aidoshq/Pawpal/releases

## Screenshots

Application screenshots will be added here.

## Author

Aidoshq

Android Development — Final Project
KBTU, 2026
