# AI Shorts

Android application for generating vertical short AI videos (text-to-video and image-to-video with audio) using **Google Gemini Omni (`gemini-omni-1.2-flash`)** and uploading them to **YouTube Shorts**, backed by an online **Python FastAPI** service and equipped with GitHub Releases auto-updates.

## Tech Stack
- **Android**: Kotlin, Jetpack Compose, Material 3, Navigation Compose (`minSdk = 26`, `targetSdk = 34`, `compileSdk = 34`)
- **Networking**: Retrofit2 + OkHttp3 (`GsonConverterFactory`)
- **Backend**: Python FastAPI + Uvicorn + `google-genai`
- **AI Model**: `gemini-omni-1.2-flash`
- **Build System**: Gradle Kotlin DSL

---

## Project Structure

```text
.
├── android/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   ├── gradle.properties
│   ├── gradle/wrapper/gradle-wrapper.properties
│   └── app/
│       ├── build.gradle.kts
│       ├── proguard-rules.pro
│       └── src/main/
│           ├── AndroidManifest.xml
│           ├── res/
│           │   ├── drawable/ic_launcher_foreground.xml
│           │   ├── mipmap-anydpi-v26/
│           │   ├── values/ (colors.xml, strings.xml, themes.xml)
│           │   └── xml/ (file_paths.xml, network_security_config.xml)
│           └── java/com/rizwan/aishorts/
│               ├── MainActivity.kt
│               ├── data/AppPreferences.kt
│               ├── network/ApiService.kt
│               ├── update/UpdateChecker.kt
│               ├── util/VideoStorageHelper.kt
│               └── ui/
│                   ├── AppNavigation.kt
│                   ├── HomeScreen.kt
│                   ├── CreateVideoScreen.kt
│                   ├── SettingsScreen.kt
│                   └── theme/Theme.kt
├── backend/
│   ├── main.py
│   ├── gemini_video.py
│   ├── requirements.txt
│   └── .env.example
├── .gitignore
└── README.md
```

---

## 1. Setting `GEMINI_API_KEY`

1. Obtain a Gemini API key from [Google AI Studio](https://aistudio.google.com/).
2. Copy `backend/.env.example` to `backend/.env`:
   ```bash
   cd backend
   cp .env.example .env
   ```
3. Set your API key in `backend/.env`:
   ```env
   GEMINI_API_KEY=your_actual_gemini_api_key
   GEMINI_MODEL=gemini-omni-1.2-flash
   ```

---

## 2. Running & Deploying the Backend

### Local Development
```bash
cd backend
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
uvicorn main:app --host 0.0.0.0 --port 8000 --reload
```

Endpoints:
- `GET /` — Health check (`message`, `gemini`, `model`)
- `POST /generate` — Text-to-video (`{"topic": "...", "language": "en"}`) returning base64 MP4
- `POST /generate-from-image` — Image-to-video (`{"image_base64": "...", "prompt": "..."}`) returning base64 MP4

### Cloud Deployment (Render / Railway / Fly.io / VPS)
1. Push the repository to GitHub (keep `.env` excluded; `.gitignore` already ignores `.env`).
2. Set the service root/working directory to `backend/` (or run `uvicorn main:app --host 0.0.0.0 --port $PORT`).
3. Configure the environment variable `GEMINI_API_KEY` in your hosting provider's dashboard.
4. Copy your deployed HTTPS URL (e.g., `https://ai-shorts-backend.onrender.com/`).

---

## 3. Building the APK in Android Studio

1. Open **Android Studio** and select **Open** → choose the `android/` directory.
2. Wait for Gradle Sync to finish (AGP `8.2.2`, Kotlin `1.9.22`, Gradle `8.2`).
3. To test on an emulator or device:
   - Click **Run** (`Shift + F10`) to install the debug APK directly.
4. To build a shareable APK for GitHub Releases:
   - Go to **Build → Build Bundle(s) / APK(s) → Build APK(s)** (or **Build → Generate Signed Bundle / APK** for release builds).
   - Locate the generated `.apk` under `android/app/build/outputs/apk/`.

---

### Cloud APK Build (GitHub Actions)
This repository includes [.github/workflows/build-apk.yml](.github/workflows/build-apk.yml):
1. Push your commits to `main` (or trigger **Build Android APK** manually from the **Actions** tab).
2. Download `ai-shorts-debug-apk` from the workflow run's **Artifacts** section.
3. Pushing a tag like `v1` or `v2` automatically publishes a GitHub Release with the `.apk` asset attached for the in-app auto-updater.

## 4. Updating the Backend URL in the App

You do **not** need to recompile the APK to change the backend URL:
1. Open the **AI Shorts** app and tap the **Settings** icon in the top-right bar.
2. Under **Backend Server Configuration**, enter your deployed HTTPS backend URL (or `http://10.0.2.2:8000/` for Android Emulator testing).
3. Tap **Save URL**, then tap **Test** to verify `GET /` responds with `AI Shorts Backend is running`.

*(The default URL in `AppPreferences.kt` is `http://10.0.2.2:8000/`.)*

---

## 5. How Auto-Update Works

`UpdateChecker.kt` checks the GitHub Releases API:
1. Opens `https://api.github.com/repos/Rizwanami2/ai-youtube-shorts-app/releases/latest`.
2. Compares the release `tag_name` (e.g. `v2`) or an explicit `versionCode: N` line in release notes against the installed `BuildConfig.VERSION_NAME` / `BuildConfig.VERSION_CODE`.
3. If a newer version is available, it locates the `.apk` file in the release `assets` array.
4. Checks `REQUEST_INSTALL_PACKAGES` permission (`canRequestPackageInstalls()`), prompts the user to enable **Install unknown apps** if needed, downloads the APK to `cacheDir/update.apk`, and launches Android's package installer safely via `FileProvider` (`${applicationId}.fileprovider`).

To publish an update:
1. Increment `versionCode` and `versionName` in `android/app/build.gradle.kts` (e.g. `versionCode = 2`, `versionName = "v2"`).
2. Build the signed APK (or push tag `v2` to let GitHub Actions build and attach the APK automatically).
3. Create a GitHub Release tagged `v2` and attach the `.apk` file as a release asset.
