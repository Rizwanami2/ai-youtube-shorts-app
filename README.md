# AI YouTube Shorts App

Android app for auto-generating AI videos using Google Gemini Omni (image-to-video) and uploading to YouTube Shorts.

**Completely online / cloud-based.**

## Features (Planned)
- AI video generation with **Gemini Omni 1.2 Flash** (image-to-video + audio, 3-15s)
- Script generation with Gemini
- YouTube Shorts auto-upload
- Online backend (no local processing)
- Android app (Kotlin + Jetpack Compose)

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

## Project Structure (Coming)
```
/
├── android/          # Android app
├── backend/          # FastAPI backend
├── README.md
└── .gitignore
```

## Status
Initial repository created. Development starting.

## Next Steps
1. Setup Android project structure
2. Setup backend with Gemini Omni integration
3. YouTube OAuth + upload
4. Full automation flow

---
**Repo**: https://github.com/Rizwanami2/ai-youtube-shorts-app
