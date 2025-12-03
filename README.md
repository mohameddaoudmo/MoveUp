# MoveUp - Clean Architecture Android App

This is a modern Android application built with **Clean Architecture**, **Jetpack Compose**, **Hilt Dependency Injection**, **Room Database**, and **Retrofit** for networking.

## 🏗️ Architecture

The app follows **Clean Architecture** principles with three main layers:

### 1. **Domain Layer** (`domain/`)
- **Models**: Pure Kotlin data classes representing business entities
- **Repository Interfaces**: Contracts for data operations
- **Use Cases**: Business logic encapsulation

```
domain/
├── model/
│   └── User.kt
├── repository/
│   └── UserRepository.kt
└── usecase/
    └── GetUsersUseCase.kt
```

### 2. **Data Layer** (`data/`)
- **Local Data Source**: Room database for offline-first approach
- **Remote Data Source**: Retrofit API service
- **Repository Implementation**: Implements domain repository interfaces
- **DTOs & Entities**: Data transfer objects and database entities

```
data/
├── local/
│   ├── dao/
│   │   └── UserDao.kt
│   ├── entity/
│   │   └── UserEntity.kt
│   └── AppDatabase.kt
├── remote/
│   ├── api/
│   │   └── ApiService.kt
│   └── dto/
│       └── UserDto.kt
└── repository/
    └── UserRepositoryImpl.kt
```

### 3. **Presentation Layer** (`presentation/`)
- **ViewModels**: Manage UI state and business logic
- **UI Screens**: Jetpack Compose composables
- **Navigation**: Navigation Compose setup

```
presentation/
├── home/
│   └── HomeScreen.kt
├── users/
│   ├── UsersScreen.kt
│   ├── UsersViewModel.kt
│   └── UsersState.kt
└── navigation/
    ├── NavGraph.kt
    └── Screen.kt
```

## 🛠️ Tech Stack

- **UI**: Jetpack Compose
- **Dependency Injection**: Hilt
- **Database**: Room
- **Networking**: Retrofit + OkHttp
- **Async**: Kotlin Coroutines + Flow
- **Navigation**: Navigation Compose
- **Serialization**: Gson

## 📦 Dependencies

All dependencies are managed in `gradle/libs.versions.toml`:

- Hilt 2.52
- Room 2.6.1
- Retrofit 2.11.0
- OkHttp 4.12.0
- Coroutines 1.8.1
- Navigation Compose 2.8.5

## 🚀 Getting Started

1. **Clone the repository**
2. **Open in Android Studio**
3. **Sync Gradle**
4. **Run the app**

## 📱 Features

- ✅ Clean Architecture with separation of concerns
- ✅ Dependency Injection with Hilt
- ✅ Offline-first with Room database
- ✅ Network calls with Retrofit
- ✅ Reactive programming with Coroutines & Flow
- ✅ Type-safe navigation
- ✅ Material 3 Design
- ✅ Single source of truth pattern

## 🔄 Data Flow

```
UI (Composable)
    ↓
ViewModel
    ↓
Use Case
    ↓
Repository Interface (Domain)
    ↓
Repository Implementation (Data)
    ↓
    ├─→ Local Data Source (Room)
    └─→ Remote Data Source (Retrofit)
```

## 📝 How to Add a New Feature

1. **Create Domain Model** in `domain/model/`
2. **Create Repository Interface** in `domain/repository/`
3. **Create Use Case** in `domain/usecase/`
4. **Create Entity** in `data/local/entity/`
5. **Create DAO** in `data/local/dao/`
6. **Create DTO** in `data/remote/dto/`
7. **Update API Service** in `data/remote/api/`
8. **Implement Repository** in `data/repository/`
9. **Create ViewModel** in `presentation/`
10. **Create UI Screen** in `presentation/`
11. **Add Navigation Route** in `presentation/navigation/`

## 🎯 Best Practices

- ✅ Each layer is independent and testable
- ✅ Domain layer has no Android dependencies
- ✅ Data layer handles data mapping (DTO ↔ Domain ↔ Entity)
- ✅ ViewModels don't know about data sources
- ✅ UI only observes state from ViewModels
- ✅ Use sealed classes for UI states
- ✅ Use Resource wrapper for API responses

## 📄 License

This project is licensed under the MIT License.
