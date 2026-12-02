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
- **Backend**: Python FastAPI (or Node.js) on AWS / Render / Railway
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
│   └── app/src/main/java/com/rizwan/aishorts/
│       ├── update/UpdateChecker.kt
│       └── ui/SettingsScreen.kt
├── backend/          # Coming
├── README.md
└── .gitignore
```

## Status
Auto-update feature added. Core AI video generation next.

## Next Steps
1. Complete Android project setup
2. Backend with Gemini Omni integration
3. YouTube OAuth + upload
4. Full automation flow

---
**Repo**: https://github.com/Rizwanami2/ai-youtube-shorts-app
