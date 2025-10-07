# FinanceReal - Personal Finance Management App

A comprehensive Android app for managing personal finances built with Jetpack Compose and Firebase Firestore. Features user authentication, budget tracking, analytics, and data export capabilities.

## ✨ Features

### 🔐 **User Authentication**
- Secure login/signup with Firebase Authentication
- User profile management
- Session persistence

### 📊 **Financial Dashboard**
- Real-time balance overview
- Income and expense tracking
- Recent transactions display
- Visual financial summary

### 💰 **Transaction Management**
- Add, edit, and delete transactions
- Income and expense categorization
- Transaction history with filtering
- Cloud sync across devices

### 📂 **Category Management**
- Pre-configured categories with emojis
- Custom category creation
- Category-based spending analysis

### 🎯 **Budget Tracking**
- Set monthly/weekly/yearly budgets
- Track spending against budgets
- Visual progress indicators
- Budget alerts and notifications

### 📈 **Analytics & Insights**
- Expense category breakdown
- Income source analysis
- Monthly financial summaries
- Spending trends and patterns

### 📤 **Data Export**
- Export all data to CSV format
- Transaction-only exports
- Share data with other applications
- Backup and migration support

### 🎨 **Modern UI**
- Material Design 3 interface
- Dark mode support
- Responsive design
- Intuitive navigation

## 🛠️ Tech Stack

- **UI Framework**: Jetpack Compose
- **Database**: Firebase Firestore
- **Authentication**: Firebase Auth
- **Architecture**: MVVM with Repository pattern
- **Language**: Kotlin
- **Minimum SDK**: API 24 (Android 7.0)
- **Charts**: MPAndroidChart
- **Navigation**: Navigation Compose

## 🚀 Quick Start

### 1. Firebase Setup

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project named `FinanceReal`
3. Add an Android app:
   - Package name: `com.example.financereal`
   - App nickname: `FinanceReal`
4. Download `google-services.json` and replace the placeholder file in `app/`
5. Enable Firestore Database in test mode
6. Enable Authentication with Email/Password provider

### 2. Build and Run

```bash
# Clone or download the project
# Open in Android Studio
# Sync Gradle files
# Build and run on device/emulator
```

### 3. First Use

1. Launch the app
2. Sign up with your email or use demo credentials:
   - Email: `demo@financereal.com`
   - Password: `demo123`
3. Start adding transactions and setting budgets!

## 📱 App Screens

### 🔑 **Login Screen**
- Email/password authentication
- Sign up for new accounts
- Demo credentials for testing
- Secure session management

### 📊 **Dashboard**
- Financial overview cards
- Balance, income, and expense totals
- Recent transactions list
- Quick add transaction button

### 📝 **Transactions**
- Complete transaction history
- Add new transactions
- Edit existing entries
- Category-based filtering

### ➕ **Add Transaction**
- Amount and description input
- Category selection
- Income/expense type selection
- Date picker integration

### 📂 **Categories**
- View all categories
- Pre-loaded expense categories (Food, Transport, etc.)
- Pre-loaded income categories (Salary, Freelance, etc.)
- Category icons and colors

### 🎯 **Budgets**
- Set budget limits by category
- Track spending progress
- Visual progress bars
- Budget period selection (weekly/monthly/yearly)

### 📈 **Analytics**
- Expense category breakdown
- Income source analysis
- Monthly financial summaries
- Spending trend analysis

### 📤 **Export**
- Export all data to CSV
- Transaction-only exports
- Share functionality
- Backup capabilities

### ⚙️ **Settings**
- User profile information
- Dark mode toggle
- App information
- Sign out functionality

## 🗂️ Project Structure

```
app/src/main/java/com/example/financereal/
├── data/                    # Data models
│   ├── Transaction.kt
│   ├── Category.kt
│   ├── User.kt
│   └── Budget.kt
├── repository/              # Data access layer
│   └── FinanceRepository.kt
├── ui/
│   ├── theme/               # UI theme and styling
│   ├── viewmodel/           # ViewModels
│   │   ├── AuthViewModel.kt
│   │   ├── TransactionViewModel.kt
│   │   ├── CategoryViewModel.kt
│   │   └── BudgetViewModel.kt
│   └── screens/              # Compose screens
│       ├── LoginScreen.kt
│       ├── DashboardScreen.kt
│       ├── TransactionsScreen.kt
│       ├── AddTransactionScreen.kt
│       ├── CategoriesScreen.kt
│       ├── BudgetScreen.kt
│       ├── AnalyticsScreen.kt
│       ├── ExportScreen.kt
│       └── SettingsScreen.kt
└── MainActivity.kt           # Main activity
```

## 🔥 Firebase Configuration

### Firestore Collections

The app automatically creates these collections:

- **`transactions`** - User transaction data
- **`categories`** - Transaction categories
- **`budgets`** - Budget information
- **`users`** - User profile data

### Security Rules

For development (test mode):
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

For production:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == resource.data.userId;
    }
  }
}
```

## 📊 Default Categories

### Expense Categories
- 🍽️ Food
- 🚗 Transport
- 🛍️ Shopping
- 🎬 Entertainment
- 🏥 Healthcare

### Income Categories
- 💰 Salary
- 💼 Freelance
- 📈 Investment

## 🔧 Configuration

### Environment Variables
- Update `google-services.json` with your Firebase project configuration
- Configure Firebase Authentication providers in Firebase Console
- Set up Firestore security rules for production

### Customization
- Modify categories in `CategoryViewModel.kt`
- Adjust theme colors in `ui/theme/Color.kt`
- Update app name in `strings.xml`

## 🚀 Deployment

### Production Checklist
1. ✅ Update Firebase security rules
2. ✅ Configure proper authentication providers
3. ✅ Set up production Firestore database
4. ✅ Test all features thoroughly
5. ✅ Generate signed APK/AAB
6. ✅ Upload to Google Play Store

### Build Commands
```bash
# Debug build
./gradlew assembleDebug

# Release build
./gradlew assembleRelease

# Run tests
./gradlew test
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🆘 Support

- 📧 Email: support@financereal.com
- 🐛 Issues: [GitHub Issues](https://github.com/yourusername/financereal/issues)
- 📖 Documentation: [Wiki](https://github.com/yourusername/financereal/wiki)

## 🙏 Acknowledgments

- Firebase team for excellent backend services
- Jetpack Compose team for modern UI framework
- Material Design team for beautiful design system
- Open source community for various libraries

---

**Made with ❤️ for better financial management**