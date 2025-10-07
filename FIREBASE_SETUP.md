# Firebase Setup Guide for FinanceReal

## Step-by-Step Firebase Configuration

### 1. Create Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Click "Create a project" or "Add project"
3. Enter project name: `FinanceReal` (or your preferred name)
4. Enable Google Analytics (recommended)
5. Choose Analytics account or create new one
6. Click "Create project"

### 2. Add Android App to Firebase Project

1. In your Firebase project dashboard, click the Android icon
2. Fill in the app details:
   - **Android package name**: `com.example.financereal`
   - **App nickname**: `FinanceReal`
   - **Debug signing certificate SHA-1**: (Optional for now)
3. Click "Register app"

### 3. Download Configuration File

1. Download the `google-services.json` file
2. **IMPORTANT**: Replace the placeholder file in your project:
   - Delete: `app/google-services.json` (the placeholder file)
   - Add: Your downloaded `google-services.json` file to `app/` directory

### 4. Enable Firebase Services

#### A. Firestore Database
1. In Firebase Console, go to "Firestore Database"
2. Click "Create database"
3. Choose "Start in test mode" (for development)
4. Select a location (choose closest to your users)
5. Click "Done"

#### B. Authentication (Optional - for user accounts)
1. Go to "Authentication" in Firebase Console
2. Click "Get started"
3. Go to "Sign-in method" tab
4. Enable "Email/Password" provider
5. Click "Save"

### 5. Firestore Security Rules

For development, use these rules (in Firestore > Rules):

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Allow read/write access to all users (for development only)
    match /{document=**} {
      allow read, write: if true;
    }
  }
}
```

**⚠️ IMPORTANT**: For production, update rules to:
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

### 6. Test Your Setup

1. Build and run your app
2. Try adding a transaction
3. Check Firebase Console > Firestore Database to see if data appears

## Troubleshooting

### Common Issues:

1. **"google-services.json not found"**
   - Make sure the file is in `app/google-services.json`
   - Check that package name matches exactly

2. **"Firebase not initialized"**
   - Ensure you have the Google Services plugin in `build.gradle.kts`
   - Sync project after adding the file

3. **"Permission denied"**
   - Check Firestore security rules
   - Make sure you're using test mode rules for development

### Getting SHA-1 Fingerprint (for production):

```bash
# For debug keystore
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# For release keystore
keytool -list -v -keystore your-release-key.keystore -alias your-key-alias
```

## Next Steps

After Firebase setup:
1. Test the app by adding transactions
2. Check Firestore Console to verify data is being saved
3. Consider enabling Authentication for user accounts
4. Set up proper security rules for production
