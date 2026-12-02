# AI YouTube Shorts App

Android app for auto-generating AI videos using Google Gemini Omni (image-to-video) and uploading to YouTube Shorts.

**Completely online / cloud-based.**

## Features
- AI video generation with **Gemini Omni 1.2 Flash** (image-to-video + audio, 3-15s)
- Script generation with Gemini
- YouTube Shorts auto-upload
- **Auto Update** from GitHub Releases (Settings → Check for Update)
- Online backend (no local processing)
- Android app (Kotlin + Jetpack Compose)

## Auto Update Feature
- Settings-e "Check for Update" button
- GitHub Releases theke latest version check kore
- Naya version thakle APK download + install prompt
- Manual download lagbe na

## Tech Stack
- **Android**: Kotlin, Jetpack Compose, Firebase Authentication
- **Backend**: Python FastAPI on AWS / Render / Railway
- **AI**: Google Gemini API (`gemini-omni-1.2-flash`)
- **Upload**: YouTube Data API v3
- **Storage**: Firebase Storage
- **Database**: Firebase Firestore

## Architecture
```
Android App 
    ↓
Backend API (Online)
    ↓
Gemini Omni (Image-to-Video)
    ↓
Final Video → YouTube Shorts Upload
```

## Project Structure
```
/
├── android/
│   └── app/src/main/
│       ├── AndroidManifest.xml
│       └── java/com/rizwan/aishorts/
│           ├── MainActivity.kt
│           ├── update/UpdateChecker.kt
│           └── ui/
│               ├── AppNavigation.kt
│               ├── HomeScreen.kt
│               ├── SettingsScreen.kt
│               └── CreateVideoScreen.kt
├── backend/
│   ├── main.py
│   ├── gemini_video.py
│   └── requirements.txt
├── README.md
└── .gitignore
```

## Status
Gemini Omni video generation integrated in backend. Core structure ready.

## Next Steps
1. YouTube OAuth + upload
2. Connect Android app to backend
3. Complete UI flow
4. Build & Release APK

---
**Repo**: https://github.com/Rizwanami2/ai-youtube-shorts-app
