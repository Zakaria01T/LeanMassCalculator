# LeanMass Calculator

An Android app that estimates **Lean Body Mass (LBM)** with the Boer formula and keeps a per-user history in the cloud. Academic mini-project, ENSA Agadir (IT Security and Digital Trust), 2025-2026.

<p>
  <img src="screenshots/splash.png" width="200" alt="Splash screen">
  <img src="screenshots/login.png" width="200" alt="Login screen">
  <img src="screenshots/calculator.png" width="200" alt="Calculator screen">
  <img src="screenshots/history.png" width="200" alt="History screen">
</p>

## Features

- Sign up and sign in with Firebase Authentication (email and password)
- Input validation: required fields, 8-character minimum password, password confirmation
- LBM calculation from gender, weight and height
- Colored status: *Satisfactory* or *To monitor*
- History stored in Cloud Firestore, with single and full deletion

## Formula (Boer)

| Gender | Formula (weight in kg, height in cm) | Satisfactory if |
|---|---|---|
| Male | `0.407 × weight + 0.267 × height − 19.2` | ≥ 38 kg |
| Female | `0.252 × weight + 0.473 × height − 48.3` | ≥ 24 kg |

The thresholds are indicative and configurable in an XML resource file. This app is not a medical tool.

## Tech stack

Kotlin 1.9+, Android (API 24+), Firebase Authentication, Cloud Firestore, ViewBinding, RecyclerView.

## Project structure

```
com.example.leanmasscalculator/
├── SplashScreenActivity.kt   # Splash screen and session check
├── LoginActivity.kt          # Sign in
├── RegisterActivity.kt       # Sign up and user profile creation
├── MainActivity.kt           # LBM calculator
├── HistoryActivity.kt        # History display and deletion
├── HistoryAdapter.kt         # RecyclerView adapter
└── LBMHistory.kt             # Data model
```

## Data model

```
users/{uid}
├── fullName, email, createdAt
└── lbmHistory/{id}
    └── weight, height, lbm, gender, isSatisfait, date
```

## Getting started

1. Clone the repository and open it in Android Studio:
   ```bash
   git clone https://github.com/Zakaria01T/LeanMassCalculator.git
   ```
2. Create a project in the [Firebase console](https://console.firebase.google.com).
3. Add an Android app with the package name `com.example.leanmasscalculator`.
4. Download `google-services.json` into the `app/` folder.
5. Enable **Email/Password** authentication and create a **Firestore** database.
6. Set these Firestore security rules so each user can only access their own data:
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{userId}/{document=**} {
         allow read, write: if request.auth != null && request.auth.uid == userId;
       }
     }
   }
   ```
7. Sync Gradle and run the app.

## Future improvements

- LBM evolution charts
- PDF export of the history
- French, English and Arabic support
- Offline mode with automatic sync
- Realistic range checks on weight and height

## Author

**Zakaryae Tiki** ([@Zakaria01T](https://github.com/Zakaria01T))
Supervised by Pr. Abderrazak Iazzi.
