# Simple Login App (Android / Kotlin)

A minimal Android app with:

1. **Login screen** (`LoginActivity`) — username + password, calls `POST /controller/login/`.
2. **Dashboard screen** (`DashboardActivity`), shown after a successful login:
   - `Id` textbox
   - `Check Mobile Number` button → calls `GET /controller/GetMobileNumber?id=<id>`
   - `Unlock` button → calls `GET /controller/Unlock?id=<id>`
   - `Reset Password` button → calls `GET /controller/ResetPassword?id=<id>`
   - `message` label — filled from the `message` field of whichever call was just made

No token/session handling is done after login, as requested — the app simply navigates to the dashboard on `success: true`.

## Before you run it

Open:
```
app/src/main/java/com/example/ZikrAdmin/Constants.kt
```
and set your real API base URL:
```kotlin
const val BASE_URL = "https://your-domain.com"
```
(no trailing slash). The endpoint paths themselves (`/controller/login/`, `/controller/GetMobileNumber`, etc.) are defined at the top of `ApiHelper.kt` — edit them there if your routes differ.

If your API is plain `http://` (not `https://`) for local testing, that's already allowed (`usesCleartextTraffic="true"` is set in the manifest).

## Opening the project

1. Unzip this project.
2. Open **Android Studio** → `Open` → select the unzipped `ZikrAdminApp` folder.
3. Android Studio will prompt to sync Gradle / generate the Gradle wrapper jar automatically the first time — allow it (it needs an internet connection to download Gradle and dependencies once).
4. Run on an emulator or device (minSdk 23 / Android 6.0+).

## API contract assumed

**POST** `{{BASE_URL}}/controller/login/`
```json
// request
{ "username": "admin", "password": "123456" }
// response
{ "success": true, "message": "some message" }
```

**GET** `{{BASE_URL}}/controller/GetMobileNumber?id=<id>`
**GET** `{{BASE_URL}}/controller/Unlock?id=<id>`
**GET** `{{BASE_URL}}/controller/ResetPassword?id=<id>`
```json
// response (all three)
{ "message": "some message" }
```

## Project structure

```
app/src/main/java/com/example/ZikrAdmin/
  Constants.kt          - BASE_URL config
  ApiHelper.kt           - all HTTP calls (plain HttpURLConnection, background thread)
  LoginActivity.kt       - login screen logic
  DashboardActivity.kt   - dashboard screen logic
app/src/main/res/layout/
  activity_login.xml
  activity_dashboard.xml
```

No third-party networking library is used (just `HttpURLConnection` + the built-in `org.json`), so there are no extra dependencies to worry about beyond standard AndroidX/Material libraries.
