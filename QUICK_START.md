# Quick Start Guide - MoveUp

## ✅ Setup Complete!

Your Android app has been successfully initialized with **Clean Architecture**, **Hilt DI**, **Room**, **Retrofit**, and **Navigation Compose**.

## 🏗️ What's Been Set Up

### 1. **Dependencies** ✅
- ✅ Hilt 2.52 (Dependency Injection)
- ✅ Room 2.6.1 (Local Database)
- ✅ Retrofit 2.11.0 (Networking)
- ✅ Navigation Compose 2.8.5
- ✅ Coroutines & Flow
- ✅ Material 3

### 2. **Architecture Layers** ✅

#### **Domain Layer** (Business Logic)
```
domain/
├── model/User.kt              # Domain models
├── repository/UserRepository.kt   # Repository interface
└── usecase/GetUsersUseCase.kt    # Use case
```

#### **Data Layer** (Data Management)
```
data/
├── local/
│   ├── AppDatabase.kt         # Room database
│   ├── dao/UserDao.kt         # Data Access Object
│   └── entity/UserEntity.kt   # Room entity
├── remote/
│   ├── api/ApiService.kt      # Retrofit API
│   └── dto/UserDto.kt         # Data Transfer Object
└── repository/
    └── UserRepositoryImpl.kt  # Repository implementation
```

#### **Presentation Layer** (UI)
```
presentation/
├── home/HomeScreen.kt         # Home screen
├── users/
│   ├── UsersScreen.kt         # Users list screen
│   ├── UsersViewModel.kt      # ViewModel
│   └── UsersState.kt          # UI state
└── navigation/
    ├── NavGraph.kt            # Navigation setup
    └── Screen.kt              # Routes
```

#### **DI Layer** (Dependency Injection)
```
di/
├── DatabaseModule.kt          # Room DI
├── NetworkModule.kt           # Retrofit DI
└── RepositoryModule.kt        # Repository DI
```

### 3. **Core Components** ✅
- ✅ `MoveUpApplication.kt` - Hilt application
- ✅ `MainActivity.kt` - Navigation setup
- ✅ `Resource.kt` - API response wrapper
- ✅ AndroidManifest with internet permissions

## 🚀 How to Run

1. **Open Android Studio**
2. **Sync Gradle** (if not already done)
3. **Run the app** on an emulator or device

## 📱 Current Features

The app currently includes:
- **Home Screen**: Welcome screen with navigation button
- **Users Screen**: Fetches and displays users from API
- **Offline Support**: Caches data in Room database
- **Error Handling**: Displays loading, success, and error states

## 🔧 How to Add New Features

### Example: Adding a "Product" Feature

#### 1. **Create Domain Model**
```kotlin
// domain/model/Product.kt
data class Product(
    val id: Int,
    val name: String,
    val price: Double
)
```

#### 2. **Create Repository Interface**
```kotlin
// domain/repository/ProductRepository.kt
interface ProductRepository {
    suspend fun getProducts(): Flow<Resource<List<Product>>>
}
```

#### 3. **Create Use Case**
```kotlin
// domain/usecase/GetProductsUseCase.kt
class GetProductsUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(): Flow<Resource<List<Product>>> {
        return repository.getProducts()
    }
}
```

#### 4. **Create Room Entity**
```kotlin
// data/local/entity/ProductEntity.kt
@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val price: Double
)
```

#### 5. **Create DAO**
```kotlin
// data/local/dao/ProductDao.kt
@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<ProductEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)
}
```

#### 6. **Update Database**
```kotlin
// data/local/AppDatabase.kt
@Database(
    entities = [UserEntity::class, ProductEntity::class],
    version = 2  // Increment version!
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun productDao(): ProductDao
}
```

#### 7. **Create API DTO**
```kotlin
// data/remote/dto/ProductDto.kt
data class ProductDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("price") val price: Double
)
```

#### 8. **Update API Service**
```kotlin
// data/remote/api/ApiService.kt
interface ApiService {
    @GET("products")
    suspend fun getProducts(): List<ProductDto>
}
```

#### 9. **Implement Repository**
```kotlin
// data/repository/ProductRepositoryImpl.kt
class ProductRepositoryImpl @Inject constructor(
    private val api: ApiService,
    private val dao: ProductDao
) : ProductRepository {
    // Implementation similar to UserRepositoryImpl
}
```

#### 10. **Create ViewModel**
```kotlin
// presentation/products/ProductsViewModel.kt
@HiltViewModel
class ProductsViewModel @Inject constructor(
    private val getProductsUseCase: GetProductsUseCase
) : ViewModel() {
    // Implementation similar to UsersViewModel
}
```

#### 11. **Create UI Screen**
```kotlin
// presentation/products/ProductsScreen.kt
@Composable
fun ProductsScreen(
    viewModel: ProductsViewModel = hiltViewModel()
) {
    // UI implementation
}
```

#### 12. **Add Navigation**
```kotlin
// presentation/navigation/Screen.kt
sealed class Screen(val route: String) {
    object Products : Screen("products_screen")
}

// presentation/navigation/NavGraph.kt
composable(route = Screen.Products.route) {
    ProductsScreen()
}
```

## 📚 Resources

- **README.md** - Full documentation
- **PROJECT_STRUCTURE.md** - Detailed structure
- [Hilt Documentation](https://developer.android.com/training/dependency-injection/hilt-android)
- [Room Documentation](https://developer.android.com/training/data-storage/room)
- [Retrofit Documentation](https://square.github.io/retrofit/)
- [Jetpack Compose](https://developer.android.com/jetpack/compose)

## 🎯 Next Steps

1. **Customize the API endpoint** in `ApiService.kt`
2. **Add your own features** following the pattern above
3. **Implement authentication** if needed
4. **Add more screens** and navigation
5. **Write tests** for your use cases and repositories

## 💡 Tips

- Always follow the **dependency rule**: Domain ← Data, Domain ← Presentation
- Use **mappers** to convert between DTOs, Entities, and Domain models
- Keep **ViewModels** thin - business logic goes in Use Cases
- Use **sealed classes** for UI states
- Leverage **Flow** for reactive data streams

## 🐛 Troubleshooting

### Build Issues
```bash
./gradlew clean build
```

### Sync Issues
- File → Invalidate Caches / Restart
- Sync Project with Gradle Files

### Database Migration
When changing Room entities, increment the database version and provide a migration strategy.

---

**Happy Coding! 🚀**
