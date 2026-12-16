# AuraFit

AuraFit is an on-device Android fitness app. It covers sign-up and login, body check-ins, calorie and macro targets, a daily training plan, water tracking, and a workout log. Everything is stored locally.

## Features

- Splash, sign-up, login, and logout. The account password is checked on this device.
- Body check: BMI, category, healthy weight range, ideal weight, estimated body fat, BMR, and TDEE.
- Daily plan from the latest check-in: calorie target, protein, carbs, fat, water, and a suggested session.
- Target weight with an estimated number of weeks.
- Workout log with intensity, estimated calories, and a 7-day summary.
- History with search, detail, edit, and delete.
- Profile for goal, activity level, and target weight.

## Team

- Usman Siddique — SAP ID 70144882
- Muhammad Mohsin — SAP ID 70148217

The file `GUIDED_DOCUMENTATION.md` maps every CS02310 requirement to the class or layout that implements it, and it lists Labs 9–12 (Firebase) as not built yet.

## Lab coverage

| Labs | Where |
|---|---|
| 1–2 | `BmiRecord`, `WorkoutLog`, `ArrayList`, try-catch in `DatabaseHelper` |
| 3 | XML layouts, buttons, Toasts |
| 4 | Local logo, Glide banner on Home, `onResume` refresh, `bg_wave.xml` |
| 5 | Animated splash, launcher icon, login and sign-up, `getStringExtra("RECORD_NAME")` |
| 6 | Bottom navigation and five fragments, vector icons in `res/drawable/ic_nav_*.xml` |
| 7 | `BmiAdapter` / `WorkoutAdapter`, CardView items, ScrollView forms |
| 8 | Intent extras into detail and edit, `SessionManager` |
| 9–12 | Not in the project yet. Firebase is still required. |

## Stack

- Java, Activities, Fragments, and ViewBinding
- Material Components
- SQLite (`SQLiteOpenHelper`) and `SharedPreferences`
- Min SDK 26, target SDK 35

## Build

Open the project in Android Studio, or from this folder:

```bash
./gradlew test
./gradlew app:assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/`.
