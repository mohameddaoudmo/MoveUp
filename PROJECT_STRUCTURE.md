# MoveUp Project Structure

```
MoveUp/
│
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/moveup/
│   │   │   │   │
│   │   │   │   ├── MoveUpApplication.kt          # Hilt Application
│   │   │   │   ├── MainActivity.kt                # Main Activity with Navigation
│   │   │   │   │
│   │   │   │   ├── core/                          # Core utilities
│   │   │   │   │   └── util/
│   │   │   │   │       └── Resource.kt            # API response wrapper
│   │   │   │   │
│   │   │   │   ├── domain/                        # Domain Layer (Business Logic)
│   │   │   │   │   ├── model/
│   │   │   │   │   │   └── User.kt                # Domain models
│   │   │   │   │   ├── repository/
│   │   │   │   │   │   └── UserRepository.kt      # Repository interfaces
│   │   │   │   │   └── usecase/
│   │   │   │   │       └── GetUsersUseCase.kt     # Use cases
│   │   │   │   │
│   │   │   │   ├── data/                          # Data Layer
│   │   │   │   │   ├── local/                     # Local data source (Room)
│   │   │   │   │   │   ├── dao/
│   │   │   │   │   │   │   └── UserDao.kt         # Room DAOs
│   │   │   │   │   │   ├── entity/
│   │   │   │   │   │   │   └── UserEntity.kt      # Room entities
│   │   │   │   │   │   └── AppDatabase.kt         # Room database
│   │   │   │   │   │
│   │   │   │   │   ├── remote/                    # Remote data source (Retrofit)
│   │   │   │   │   │   ├── api/
│   │   │   │   │   │   │   └── ApiService.kt      # Retrofit API service
│   │   │   │   │   │   └── dto/
│   │   │   │   │   │       └── UserDto.kt         # Data transfer objects
│   │   │   │   │   │
│   │   │   │   │   └── repository/
│   │   │   │   │       └── UserRepositoryImpl.kt  # Repository implementations
│   │   │   │   │
│   │   │   │   ├── di/                            # Dependency Injection (Hilt)
│   │   │   │   │   ├── DatabaseModule.kt          # Room DI module
│   │   │   │   │   ├── NetworkModule.kt           # Retrofit DI module
│   │   │   │   │   └── RepositoryModule.kt        # Repository DI module
│   │   │   │   │
│   │   │   │   ├── presentation/                  # Presentation Layer (UI)
│   │   │   │   │   ├── home/
│   │   │   │   │   │   └── HomeScreen.kt          # Home screen
│   │   │   │   │   │
│   │   │   │   │   ├── users/
│   │   │   │   │   │   ├── UsersScreen.kt         # Users screen
│   │   │   │   │   │   ├── UsersViewModel.kt      # Users ViewModel
│   │   │   │   │   │   └── UsersState.kt          # Users UI state
│   │   │   │   │   │
│   │   │   │   │   └── navigation/
│   │   │   │   │       ├── NavGraph.kt            # Navigation graph
│   │   │   │   │       └── Screen.kt              # Navigation routes
│   │   │   │   │
│   │   │   │   └── ui/
│   │   │   │       └── theme/                     # Compose theme
│   │   │   │           ├── Color.kt
│   │   │   │           ├── Theme.kt
│   │   │   │           └── Type.kt
│   │   │   │
│   │   │   ├── AndroidManifest.xml
│   │   │   └── res/                               # Resources
│   │   │
│   │   ├── test/                                  # Unit tests
│   │   └── androidTest/                           # Instrumentation tests
│   │
│   └── build.gradle.kts                           # App-level Gradle
│
├── gradle/
│   └── libs.versions.toml                         # Version catalog
│
├── build.gradle.kts                               # Project-level Gradle
├── settings.gradle.kts
├── gradle.properties
└── README.md                                      # Documentation
```

## 📋 Layer Responsibilities

### **Domain Layer** (Pure Kotlin - No Android Dependencies)
- **Purpose**: Contains business logic and entities
- **Components**:
  - `model/`: Business entities
  - `repository/`: Repository interfaces (contracts)
  - `usecase/`: Business logic operations

### **Data Layer** (Data Management)
- **Purpose**: Handles data operations and sources
- **Components**:
  - `local/`: Room database (offline storage)
  - `remote/`: Retrofit API (network calls)
  - `repository/`: Repository implementations

### **Presentation Layer** (UI & User Interaction)
- **Purpose**: Displays data and handles user interactions
- **Components**:
  - `ViewModels`: Manage UI state
  - `Screens`: Jetpack Compose UI
  - `Navigation`: Screen navigation

### **DI Layer** (Dependency Injection)
- **Purpose**: Provides dependencies throughout the app
- **Components**:
  - `DatabaseModule`: Room dependencies
  - `NetworkModule`: Retrofit dependencies
  - `RepositoryModule`: Repository bindings

## 🔄 Dependency Rule

```
Presentation → Domain ← Data
     ↓           ↑         ↑
     └───────────┴─────────┘
              DI Layer
```

- **Domain** doesn't depend on anything
- **Data** depends on Domain
- **Presentation** depends on Domain
- **DI** wires everything together

## 📦 Key Files

| File | Purpose |
|------|---------|
| `MoveUpApplication.kt` | Hilt application entry point |
| `MainActivity.kt` | Main activity with navigation setup |
| `Resource.kt` | Wrapper for API responses (Success/Error/Loading) |
| `AppDatabase.kt` | Room database configuration |
| `ApiService.kt` | Retrofit API endpoints |
| `NavGraph.kt` | Navigation routes and destinations |

## 🎯 Development Workflow

1. **Define Domain Model** → Business entity
2. **Create Repository Interface** → Data contract
3. **Create Use Case** → Business logic
4. **Implement Data Sources** → Room + Retrofit
5. **Implement Repository** → Data operations
6. **Create ViewModel** → UI state management
7. **Build UI Screen** → Compose UI
8. **Wire with DI** → Hilt modules
9. **Add Navigation** → Routes and navigation
