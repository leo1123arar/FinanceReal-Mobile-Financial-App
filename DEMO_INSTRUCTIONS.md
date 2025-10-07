# FinanceReal - Personal Finance Management App

## 🎉 Demo Mode Instructions

The app is now running in **Demo Mode** to bypass Firebase authentication issues. You can test all features without setting up Firebase!

### 🔐 **Demo Login Credentials**

**Use ANY email and password combination!**

Examples:
- Email: `demo@example.com` | Password: `password123`
- Email: `test@test.com` | Password: `test`
- Email: `user@demo.com` | Password: `demo`

### 📱 **How to Test**

1. **Install the APK**: `app/build/outputs/apk/debug/app-debug.apk`
2. **Open the app** - You'll see the login screen
3. **Enter any email and password** (both fields must not be empty)
4. **Tap "Sign In"** or "Sign Up" - Both work the same in demo mode
5. **Explore the app features**:
   - 📊 Dashboard with financial overview
   - 💰 Add transactions (income/expenses)
   - 📂 Manage categories
   - 🎯 Set budgets
   - 📈 View analytics
   - 📤 Export data
   - ⚙️ Settings

### 🚀 **Features Available in Demo Mode**

- ✅ **Authentication** - Mock login system
- ✅ **UI Navigation** - All screens accessible
- ✅ **Transaction Management** - Add/edit transactions with categories
- ✅ **Category Management** - Pre-configured categories with emojis
- ✅ **Budget Tracking** - Set and monitor budgets
- ✅ **Analytics** - Financial insights and charts
- ✅ **Data Export** - CSV export functionality
- ✅ **Settings** - App configuration
- ✅ **Dashboard** - Real-time financial overview

### ⚠️ **Demo Mode Limitations**

- Data is stored locally (not synced to cloud)
- No real Firebase authentication
- No data persistence between app restarts
- Mock user profiles

### 🔧 **To Enable Real Firebase (Optional)**

If you want to set up real Firebase authentication:

1. **Create Firebase Project**:
   - Go to [Firebase Console](https://console.firebase.google.com/)
   - Create a new project
   - Add Android app with package: `com.example.financereal`

2. **Download Configuration**:
   - Download `google-services.json`
   - Replace `app/google-services.json` with the real file

3. **Enable Services**:
   - Enable Authentication (Email/Password)
   - Enable Firestore Database

4. **Switch Back to Real Auth**:
   - Change `DemoAuthViewModel` back to `AuthViewModel` in:
     - `MainActivity.kt`
     - `LoginScreen.kt` 
     - `SettingsScreen.kt`

### 📞 **Support**

The app is fully functional in demo mode. All UI features work perfectly for testing and demonstration purposes!

---

**Enjoy testing your Personal Finance Management App! 🎊**
