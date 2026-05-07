# 🚨 HazardAlert

> Road safety Android app that continuously tracks your location and automatically alerts your emergency contacts when an accident is detected.

---

## 📱 Features

| | Feature | Details |
|---|---|---|
| 📡 | **Continuous GPS tracking** | FusedLocationProvider foreground service, updates every 2–5 s, survives reboot |
| 💥 | **Crash detection** | Accelerometer two-stage filter; configurable sensitivity (low / medium / high) |
| ⏳ | **SOS countdown screen** | 30 s (configurable) with cancel button; shows above lock screen + plays alarm |
| 📲 | **Three-channel alerts** | Device SMS (offline) + Twilio SMS + SendGrid email simultaneously |
| 🗺️ | **Google Maps link** | Every alert includes a clickable Maps URL with the exact coordinates |
| 👥 | **Emergency contacts** | Per-contact SMS / email / call toggles; swipe-to-delete |
| 📊 | **Reports & history** | Statistics dashboard + full scrollable alert log |
| ⚙️ | **Settings** | Name, phone, sensitivity, countdown length, auto-call toggle |
| 🔐 | **Firebase Auth** | Email/password registration and login |
| 🔔 | **Push notifications** | Firebase FCM confirms dispatch back to the user |

---

## 🏗️ Project Structure

```
HazardAlert/
├── app/                                   ← Android (Kotlin + Jetpack Compose)
│   └── src/main/java/com/lewis/hazardalert/
│       ├── HazardAlertApp.kt              ← Application class, notification channels
│       ├── MainActivity.kt               ← Single-activity Compose host
│       ├── ui/
│       │   ├── navigation/               ← NavGraph + route constants
│       │   ├── theme/Theme.kt            ← Dark red/black brand colours
│       │   └── screens/
│       │       ├── splash/               ← Animated splash
│       │       ├── onboarding/           ← 3-page onboarding
│       │       ├── auth/                 ← Login + Register (Firebase)
│       │       ├── home/                 ← Dashboard: map, status, SOS button
│       │       ├── contacts/             ← Emergency contacts CRUD
│       │       ├── reports/              ← Stats + bar charts
│       │       ├── history/              ← Full alert log
│       │       ├── settings/             ← User prefs + logout
│       │       └── sos/SOSActivity.kt    ← Full-screen countdown overlay
│       ├── services/
│       │   ├── Services.kt               ← LocationTrackingService + AccidentDetectionService
│       │   └── HazardFirebaseMessagingService.kt
│       ├── utils/
│       │   ├── Constants.kt + PreferencesManager.kt
│       │   └── AlertManager.kt           ← Dispatches SMS + API call
│       ├── api/ApiService.kt             ← Retrofit interface + client
│       ├── database/AppDatabase.kt       ← Room DB (contacts, alerts, locations)
│       ├── models/Models.kt
│       └── receivers/BootReceiver.kt
│
└── backend/                              ← Node.js + Express API
    ├── server.js
    ├── routes/
    │   ├── alerts.js                     ← POST /dispatch (Twilio + SendGrid + Firebase)
    │   ├── users.js
    │   ├── location.js                   ← Reverse geocoding + nearby services
    │   └── health.js
    ├── utils/
    │   ├── twilioService.js
    │   ├── emailService.js
    │   ├── pushService.js
    │   └── geocodeService.js
    └── models/Alert.js
```

---

## 🛠️ Android Setup

### 1. Prerequisites
- Android Studio Ladybug (2024.2) or later
- Android SDK 26+

### 2. Firebase
1. Create a project at [console.firebase.google.com](https://console.firebase.google.com)
2. Add Android app — package name: `com.lewis.hazardalert`
3. Download **google-services.json** → place in `app/`
4. Enable **Email/Password** under Authentication → Sign-in providers
5. Enable **Cloud Messaging**

### 3. Google Maps
1. Enable **Maps SDK for Android** at [console.cloud.google.com](https://console.cloud.google.com)
2. Add the API key to `local.properties`:
```properties
MAPS_API_KEY=AIza...your_key...
```

### 4. Build & Run
Open the project in Android Studio → Sync Gradle → Run on a device (API 26+).

---

## 🖥️ Backend Setup

### 1. Install
```bash
cd backend
npm install
cp .env.example .env
# Fill in .env with your real API keys
```

### 2. Required .env values

| Key | Where to get it |
|---|---|
| `MONGODB_URI` | [mongodb.com/atlas](https://mongodb.com/atlas) — free M0 cluster |
| `TWILIO_ACCOUNT_SID` + `AUTH_TOKEN` + `PHONE_NUMBER` | [twilio.com/console](https://twilio.com/console) |
| `SENDGRID_API_KEY` + `FROM_EMAIL` | [app.sendgrid.com](https://app.sendgrid.com) |
| `FIREBASE_*` | Firebase Console → Project settings → Service accounts → Generate key |
| `GOOGLE_MAPS_API_KEY` | Google Cloud Console (same key as Android, or a separate server key) |

### 3. Run locally
```bash
npm run dev      # nodemon hot-reload
npm start        # production
```

### 4. Deploy (pick any)
```bash
# Railway (easiest)
npm install -g railway
railway login && railway up

# Render — connect GitHub repo → auto-deploy on push

# Heroku
heroku create hazard-alert-api
heroku config:set KEY=value ...
git push heroku main
```

### 5. Point the app at your server
In `app/src/main/java/com/lewis/hazardalert/utils/Constants.kt`:
```kotlin
const val API_BASE_URL = "https://your-api-url.com/api/v1/"
```

---

## 🔌 API Reference

### `POST /api/v1/alerts/dispatch`
```json
{
  "userName": "Jane Doe",
  "userPhone": "+254712345678",
  "latitude": -1.2921,
  "longitude": 36.8219,
  "address": "Uhuru Highway, Nairobi",
  "alertType": "ACCIDENT_AUTO",
  "impactForce": 21.4,
  "timestamp": 1704067200000,
  "contacts": [
    { "name": "John", "phone": "+254798765432", "email": "john@email.com",
      "notifyViaSms": true, "notifyViaEmail": true }
  ],
  "fcmToken": "firebase_token"
}
```
**Response:**
```json
{
  "success": true,
  "alertId": "65a1b2c3d4e5f678",
  "message": "Alert sent to 2 via SMS, 1 via email",
  "smsDelivered": 2,
  "emailsDelivered": 1,
  "timestamp": 1704067203000
}
```

### `GET /api/v1/location/reverse-geocode?lat=-1.29&lng=36.82`
### `GET /api/v1/location/nearby-services?lat=-1.29&lng=36.82`
### `GET /api/v1/alerts/history/:phone`
### `GET /api/v1/health`

---

## ⚙️ Crash Detection

The `AccidentDetectionService` applies a two-stage digital filter to raw accelerometer data:

1. **Low-pass filter** — isolates gravity component
2. **High-pass filter** — isolates linear acceleration (removes gravity)
3. Computes 3D vector magnitude — if it exceeds the threshold → crash

| Sensitivity | Threshold | Use case |
|---|---|---|
| High | 12 m/s² | Detect minor impacts (more false positives) |
| Medium | 18 m/s² | Default — balanced |
| Low | 25 m/s² | Only severe crashes |

A 10-second cooldown prevents duplicate triggers.

---

## 🔐 Permissions Required

| Permission | Purpose |
|---|---|
| `ACCESS_FINE_LOCATION` | Precise GPS |
| `ACCESS_BACKGROUND_LOCATION` | Track when screen is off |
| `SEND_SMS` | Direct device SMS to contacts |
| `CALL_PHONE` | Auto-call primary contact (optional) |
| `POST_NOTIFICATIONS` | Foreground service status bar notification |
| `RECEIVE_BOOT_COMPLETED` | Restart services after reboot |
