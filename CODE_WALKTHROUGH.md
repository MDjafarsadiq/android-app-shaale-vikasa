# 💻 Shaale-Vikas Code Walkthrough

## 📂 **Project Structure**

```
app/src/main/java/com/mindmatrix/shaalevikas/
├── MainActivity.kt                    # App entry point
├── data/
│   ├── SchoolRepository.kt           # Local data + CRUD operations
│   └── FirebaseRepository.kt         # Firebase integration (production-ready)
├── model/
│   └── SchoolModels.kt               # Data classes (Need, Donor, School)
├── ui/
│   ├── ShaaleVikasApp.kt             # Main navigation & app structure
│   ├── components/
│   │   └── ImagePickerButton.kt      # Reusable image picker components
│   ├── screens/
│   │   ├── NeedsDashboardScreen.kt   # Main dashboard with edit/delete
│   │   ├── EditNeedScreen.kt         # Add/Edit form
│   │   ├── DonorHallScreen.kt        # Donor rankings
│   │   └── ImpactPhotosScreen.kt     # Photo upload & management
│   └── theme/
│       ├── Color.kt                   # App colors
│       ├── Theme.kt                   # Material Design 3 theme
│       └── Type.kt                    # Typography
└── res/
    └── raw/
        └── school_data.json           # Sample data
```

---

## 🎯 **Key Components Explained**

### **1. Data Layer**

#### **SchoolModels.kt** - Data Classes
```kotlin
data class Need(
    val id: Int,
    val title: String,
    val description: String,
    val category: String,           // Infrastructure, Furniture, etc.
    val costEstimate: Double,
    val amountCollected: Double,
    val priority: String,           // High, Medium, Low
    val status: String,             // Open, InProgress, Completed
    val createdDate: String,
    val completedDate: String?
)

data class Donor(
    val id: Int,
    val name: String,
    val donationType: String,       // Funds or Items
    val amountOrItems: String,
    val needId: Int,
    val date: String
)
```

#### **SchoolRepository.kt** - Data Management
```kotlin
// CRUD Operations
fun getAllNeeds(): List<Need>
fun addNeed(need: Need)
fun updateNeed(need: Need)
fun deleteNeed(needId: Int)

// Calculations
fun getProgressPercentage(need: Need): Float
fun getOverallProgress(): Float
fun getTopDonors(limit: Int): List<Donor>
```

#### **FirebaseRepository.kt** - Cloud Integration
```kotlin
// Real-time sync with Firebase
fun getAllNeedsFlow(): Flow<List<Need>>
fun addNeed(need: Need)
fun uploadImage(uri: Uri, path: String, onProgress: (Int) -> Unit)

// Complete implementation ready for production
```

---

### **2. UI Layer**

#### **ShaaleVikasApp.kt** - Navigation
```kotlin
// Bottom navigation with 3 screens
NavigationBar {
    NavigationBarItem("Needs")     // Dashboard
    NavigationBarItem("Donors")    // Hall of Fame
    NavigationBarItem("Impact")    // Photos
}

// NavHost routes
composable(Screen.NeedsDashboard.route)
composable(Screen.DonorHall.route)
composable(Screen.ImpactPhotos.route)
```

#### **NeedsDashboardScreen.kt** - Main Dashboard
```kotlin
// Features:
// 1. Floating Action Button (FAB) for adding needs
floatingActionButton = {
    FloatingActionButton(onClick = { showEditDialog = true })
}

// 2. Need cards with Edit/Delete buttons
NeedCard(
    need = need,
    onEdit = { showEditDialog = true },
    onDelete = { showDeleteDialog = true }
)

// 3. Delete confirmation dialog
AlertDialog(
    title = "Delete Need?",
    confirmButton = { repository.deleteNeed(need.id) }
)

// 4. Progress tracking
LinearProgressIndicator(progress = progress / 100f)
```

#### **EditNeedScreen.kt** - Add/Edit Form
```kotlin
// Form fields with validation
OutlinedTextField(value = title, label = "Title *")
OutlinedTextField(value = description, label = "Description")

// Dropdown menus using ExposedDropdownMenuBox
ExposedDropdownMenuBox {
    categories.forEach { cat ->
        DropdownMenuItem(text = cat, onClick = { category = cat })
    }
}

// Save button
IconButton(onClick = {
    if (title.isNotBlank() && costEstimate.isNotBlank()) {
        val newNeed = Need(...)
        onSave(newNeed)
    }
})
```

#### **ImpactPhotosScreen.kt** - Photo Management
```kotlin
// Persistent photo storage
val photoStorage = remember { mutableStateMapOf<Int, Pair<Uri?, Uri?>>() }

// Custom image picker component
ImagePickerWithRemove(
    label = "Before Photo",
    imageUri = beforeImageUri,
    onImageSelected = { beforeImageUri = it },
    onRemove = { beforeImageUri = null }
)

// Persistence across navigation
LaunchedEffect(beforeImageUri, afterImageUri) {
    photoStorage[need.id] = Pair(beforeImageUri, afterImageUri)
}
```

---

## 🔧 **Key Technical Concepts**

### **1. Jetpack Compose - Declarative UI**
```kotlin
@Composable
fun MyScreen() {
    Column {
        Text("Hello")
        Button(onClick = { }) { Text("Click") }
    }
}
```
- UI as code
- State-driven updates
- No XML layouts

### **2. Material Design 3**
```kotlin
MaterialTheme.colorScheme.primary        // Adaptive colors
MaterialTheme.typography.headlineMedium  // Typography scale
Card { }                                 // Elevated surfaces
Button { }                               // Material components
```

### **3. State Management**
```kotlin
var needs by remember { mutableStateOf(listOf<Need>()) }

// When needs changes, UI automatically updates
needs = repository.getAllNeeds()  // Triggers recomposition
```

### **4. Repository Pattern**
```
UI (Screen) → ViewModel/State → Repository → Data Source
                                     ↓
                              ├─ Local JSON
                              └─ Firebase
```

### **5. Activity Result API - Image Picker**
```kotlin
val imagePickerLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.GetContent()
) { uri: Uri? ->
    uri?.let { onImageSelected(it) }
}

// Launch picker
imagePickerLauncher.launch("image/*")
```

---

## 🎨 **Design Patterns Used**

### **1. Repository Pattern**
- Separates data logic from UI
- Single source of truth
- Easy to switch data sources

### **2. Single Responsibility**
- Each screen has one purpose
- Components are reusable
- Clean code organization

### **3. Composition over Inheritance**
- Jetpack Compose uses function composition
- Reusable components
- Flexible and maintainable

---

## 🔥 **Firebase Integration**

### **Setup (when ready for production):**
```kotlin
// 1. Uncomment in build.gradle.kts
id("com.google.gms.google-services")

// 2. Add real google-services.json

// 3. Use FirebaseRepository
val repository = FirebaseRepository()
```

### **Features:**
- Real-time Database for needs/donors
- Cloud Storage for images
- Offline persistence
- Automatic synchronization

---

## 📊 **Data Flow Example**

### **Adding a Need:**
```
User clicks FAB
    ↓
EditNeedScreen shows
    ↓
User fills form
    ↓
Clicks Save (✓)
    ↓
Creates Need object
    ↓
repository.addNeed(need)
    ↓
Mutable list updated
    ↓
UI automatically refreshes
    ↓
New need appears in dashboard
```

### **Photo Upload:**
```
User taps "Before Photo"
    ↓
Gallery opens (ActivityResult)
    ↓
User selects image
    ↓
URI returned to app
    ↓
beforeImageUri = uri
    ↓
State change triggers recomposition
    ↓
Image displays
    ↓
Photo saved in photoStorage map
    ↓
Persists across navigation
```

---

## ✅ **Code Quality Features**

### **1. Type Safety**
- Kotlin's null safety
- No NullPointerExceptions
- Compile-time checks

### **2. Immutability**
- Data classes are immutable
- State changes create new objects
- Predictable behavior

### **3. Reactive Programming**
- State changes trigger UI updates
- Firebase uses Flow/LiveData
- Automatic data binding

### **4. Material Design 3**
- Adaptive color system
- Accessibility built-in
- Consistent user experience

---

## 🎯 **Extension Points**

### **Easy to Add:**
1. **User Authentication** - Firebase Auth integration point ready
2. **Push Notifications** - Firebase Cloud Messaging
3. **Analytics** - Firebase Analytics hooks
4. **Multi-School Support** - Add schoolId to models
5. **Export Reports** - PDF generation from data

---

## 📚 **Libraries Used**

```kotlin
// Core
implementation("androidx.compose.material3:material3")
implementation("androidx.navigation:navigation-compose")

// Firebase
implementation("com.google.firebase:firebase-database-ktx")
implementation("com.google.firebase:firebase-storage-ktx")

// Image Loading
implementation("io.coil-kt:coil-compose:2.5.0")

// JSON Parsing
implementation("com.google.code.gson:gson:2.10.1")
```

---

**This architecture supports growth from prototype to production-scale application!** 🚀
