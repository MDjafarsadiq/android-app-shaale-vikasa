# 🚀 Shaale-Vikas - Setup & Run Guide

## 📋 Quick Start Guide

**Shaale-Vikas** is a School-Alumni Bridge app that connects rural schools with their alumni network for transparent infrastructure development.

---

## ✅ Prerequisites

- **Android Studio:** Latest version (Hedgehog or newer recommended)
- **JDK:** Version 8 or higher
- **Android SDK:** API Level 24 (Android 7.0) minimum
- **Kotlin Plugin:** Enabled (comes with Android Studio)

---

## 📦 Step-by-Step Setup

### **Step 1: Open Project**
1. Launch Android Studio
2. Click **"Open"** or **"Open an existing Android Studio project"**
3. Navigate to the project folder: `project-college-Shashi-frnd`
4. Click **"OK"**

### **Step 2: Sync Gradle**
1. Android Studio will automatically start syncing Gradle
2. Wait for "Gradle sync finished" message (usually 1-3 minutes)
3. If prompted, click **"Sync Now"**

### **Step 3: Resolve Dependencies**
All dependencies are already in `app/build.gradle.kts`:
- Jetpack Compose
- Material Design 3
- Navigation Compose
- Gson for JSON parsing

### **Step 4: Build Project**
1. Go to **Build** menu
2. Click **"Make Project"** or press `Ctrl+F9` (Windows/Linux) or `Cmd+F9` (Mac)
3. Wait for build to complete
4. Check "Build" tab at bottom - should say "BUILD SUCCESSFUL"

### **Step 5: Run the App**

#### **Option A: On Emulator (Recommended for Demo)**
1. Click the device dropdown (top toolbar)
2. Select **"Device Manager"**
3. Create a new virtual device if you don't have one:
   - Choose a device (e.g., Pixel 5)
   - Select system image (API 34 recommended)
   - Click "Finish"
4. Start the emulator
5. Click the green **"Run"** button ▶️
6. App will install and launch automatically

#### **Option B: On Physical Device**
1. Enable **Developer Options** on your phone:
   - Go to Settings → About Phone
   - Tap "Build Number" 7 times
2. Enable **USB Debugging**:
   - Settings → Developer Options → USB Debugging
3. Connect phone via USB
4. Allow USB debugging when prompted
5. Select your device from dropdown
6. Click **"Run"** button ▶️

---

## 🎯 Testing the App

### **Screen 1: Needs Dashboard**
- Shows 10 school needs with progress bars
- Different priority levels (High/Medium/Low)
- Cost estimates and amounts collected
- Overall school progress indicator

**Things to Test:**
- Scroll through all needs
- Notice color-coded priority badges
- Check progress percentages
- View donor counts

### **Screen 2: Donor Hall of Fame**
- List of 15 donors with rankings
- Top 3 donors have special badges
- Shows contribution amounts/items
- Displays donor messages

**Things to Test:**
- See ranking badges (star for #1)
- Read donor messages
- Check what each donor contributed to
- Notice different contribution types (Funds vs Items)

### **Screen 3: Impact Photos**
- Statistics: Completed vs In Progress
- Before/After photo placeholders
- Only shows completed projects (4 total)
- Completion dates and costs

**Things to Test:**
- Check completion statistics
- View completed project details
- See before/after placeholders
- Notice only completed items appear

### **Navigation:**
- Bottom navigation bar with 3 tabs
- Smooth transitions between screens
- Tab highlights active screen

---

## 🔧 Modifying the App

### **To Change School Data:**

Edit `app/src/main/res/raw/school_data.json`

```json
{
  "school": {
    "name": "YOUR SCHOOL NAME",
    "location": "YOUR LOCATION",
    ...
  },
  "needs": [...],
  "donors": [...]
}
```

After editing:
1. **Build** → **Rebuild Project**
2. Run app again

### **To Add New Needs:**
Add to the `needs` array in JSON:
```json
{
  "id": 11,
  "title": "New Computers",
  "description": "Need 10 computers for lab",
  "category": "Electronics",
  "costEstimate": 200000.0,
  "amountCollected": 50000.0,
  "priority": "High",
  "status": "Open",
  "createdDate": "2024-05-01",
  "completedDate": null
}
```

### **To Add New Donors:**
Add to the `donors` array:
```json
{
  "id": 16,
  "name": "Your Name",
  "donationType": "Funds",
  "amountOrItems": "₹10,000",
  "needId": 1,
  "date": "2024-05-05",
  "message": "Happy to help!"
}
```

---

## 🐛 Troubleshooting

### **Issue:** Gradle Sync Failed
**Solution:**
- Check internet connection
- File → Invalidate Caches → Invalidate and Restart
- Sync again

### **Issue:** App Crashes on Launch
**Solution:**
- Check `school_data.json` syntax (use JSON validator)
- Rebuild project: Build → Rebuild Project
- Clear app data and run again

### **Issue:** JSON Parse Error
**Solution:**
- Validate JSON at jsonlint.com
- Ensure all commas are correct
- Check for missing quotes
- Make sure numbers don't have quotes

### **Issue:** Build Takes Too Long
**Solution:**
- Enable Gradle offline mode (if dependencies already downloaded)
- Close other apps to free up memory
- Increase Gradle memory in `gradle.properties`

---

## 📱 Presentation Guide

### **Demonstration Flow:**
1. **Needs Dashboard** - Primary feature showcasing infrastructure requirements
2. **Progress Visualization** - Real-time funding status with visual indicators
3. **Donor Recognition** - Community engagement and transparency
4. **Impact Documentation** - Evidence of completed transformations
5. **Technical Architecture** - Scalable design with Firebase-ready structure

### **Core Features:**
- ✅ Dynamic progress tracking with visual feedback
- ✅ Priority-based need classification system
- ✅ Contributor recognition and gamification
- ✅ Transparency through photographic evidence
- ✅ Modern Material Design 3 implementation
- ✅ Repository pattern architecture
- ✅ JSON-based data management with upgrade path
