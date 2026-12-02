# AI YouTube Shorts App

Android app for auto-generating AI videos using Google Gemini Omni (image-to-video) and uploading to YouTube Shorts.

**Completely online / cloud-based.**

## Features
- AI video generation with **Gemini Omni 1.2 Flash** (image-to-video + audio)
- Android app connected to backend
- **Auto Update** from GitHub Releases
- Settings screen
- Online backend (FastAPI)

## Tech Stack
- **Android**: Kotlin + Jetpack Compose
- **Backend**: Python FastAPI
- **AI**: Google Gemini Omni (`gemini-omni-1.2-flash`)
- **Networking**: Retrofit

## Project Structure
```
/
├── android/                 # Full Android project
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── app/
│       ├── build.gradle.kts
│       └── src/main/
│           ├── AndroidManifest.xml
│           └── java/com/rizwan/aishorts/
│               ├── MainActivity.kt
│               ├── network/ApiService.kt
│               ├── update/UpdateChecker.kt
│               └── ui/ (Home, Settings, CreateVideo)
├── backend/
│   ├── main.py
│   ├── gemini_video.py
│   └── requirements.txt
├── .gitignore
└── README.md
```

## Status
**Core app structure complete.**

### How to use:
1. Deploy backend (set `GEMINI_API_KEY`)
2. Update backend URL in `CreateVideoScreen.kt`
3. Open `android/` folder in Android Studio
4. Build & run

### Release:
- Create GitHub Release with APK
- App will auto-detect update from Settings

---
**Repo**: https://github.com/Rizwanami2/ai-youtube-shorts-app
