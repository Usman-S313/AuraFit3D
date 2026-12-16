# AuraFit — Guided Documentation (CS02310)

Course: Mobile Application Development (CS02310)  
University of Lahore, Faculty of Information Technology, Department of Software Engineering  
Team:

1. Usman Siddique — SAP ID 70144882
2. Muhammad Mohsin — SAP ID 70148217

App name: **AuraFit**  
Package: `com.aurafit.bmicalculator`  
GitHub: add the public link here before submission. The required repository name is `CS02310-AuraFit-<Section>`.

This file is the map of the project. It says what the guidelines ask for, whether AuraFit does it, and the exact file where that work lives. Use it for the viva and as the source for the PDF document and the slides.

---

## 1. Does the app fully meet the guidelines?

**Not yet.** The product flow, SQLite CRUD, screens, and Labs 1–8 are in the project. **Labs 9, 10, 11 and 12 are not.** The guidelines say that if the main records use SQLite, Firebase is still required: Realtime Database, Firestore with a live listener, Firebase Authentication, and Firestore create/read/update/delete with a search or filter.

Do not tell the examiner that Firebase is done. It is not in this code.

| Area | Result |
|---|---|
| A1 items 1–8 and 10 | Done |
| A1 item 9, online image | Done on the home screen with Glide. Needs a network connection to load. |
| A2 SQLite CRUD | Done for body check-ins |
| A2 Firebase, because SQLite is the main database | **Missing** |
| Lab 1–8 | Done. Locations are in section 4. |
| Lab 9 Realtime Database | **Missing** |
| Lab 10 Firestore + `addSnapshotListener` | **Missing** |
| Lab 11 Firebase Authentication | **Missing.** Login is local `SharedPreferences`, not Firebase Auth. |
| Lab 12 Firestore CRUD + query | **Missing** |
| README with screenshots, public GitHub, commits from both members | **Not finished** |
| PDF with 8 sections and PPTX with 18 slides | **Not created yet.** This file is the written source for both. |

---

## 2. How a user moves through the app

1. `SplashActivity` opens, plays the logo animation, then checks the session.
2. If nobody is logged in, `LoginActivity` opens. Sign-up is `SignUpActivity`.
3. After login, `MainActivity` shows the bottom bar and `HomeFragment`.
4. Bottom bar: Home, Body, Plan, History, Profile.
5. Body check or Add check-in saves a row in SQLite.
6. History lists those rows. A tap opens `BmiDetailActivity`. Edit and delete are on that screen.
7. Profile can change the goal or log out. Logout returns to login and does not delete the account or the database.

---

## 3. A1 — where each required feature is

### 1. Splash, logo, launcher icon

- Screen: `app/src/main/java/com/aurafit/bmicalculator/SplashActivity.java`
- Layout: `app/src/main/res/layout/activity_splash.xml`
- Logo: `app/src/main/res/drawable/ic_aurafit_logo.xml`
- Launcher icon: `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`
- The logo fades and scales in for 900 ms, then the app waits 2 seconds and opens login or home.
- Manifest launcher filter is on `SplashActivity` in `AndroidManifest.xml`.

### 2. Sign up, login, validation, logout

- Login: `LoginActivity.java` and `activity_login.xml`
- Sign up: `SignUpActivity.java` and `activity_sign_up.xml`
- Session: `app/src/main/java/com/aurafit/bmicalculator/db/SessionManager.java`
- Validation: empty fields, email pattern, password length of at least 6. Errors are set with `setError`.
- `registerAccount()` stores name, email and password. `login()` rejects a wrong email or password.
- Logout: `ProfileFragment.performLogout()` asks with an `AlertDialog`, then `sessionManager.logoutUser()` and opens `LoginActivity` with the back stack cleared.

### 3. Home and bottom navigation, at least 3 fragments

- Host: `MainActivity.java` and `activity_main.xml`
- Menu: `app/src/main/res/menu/bottom_nav_menu.xml`
- Fragments, five of them:
  - `fragment/HomeFragment.java` — `fragment_home.xml`
  - `fragment/BmiCalculatorFragment.java` — `fragment_bmi_calculator.xml`
  - `fragment/PlanFragment.java` — `fragment_plan.xml`
  - `fragment/HistoryFragment.java` — `fragment_history.xml`
  - `fragment/ProfileFragment.java` — `fragment_profile.xml`
- `loadFragment()` uses `getSupportFragmentManager().beginTransaction().replace(...)`.

### 4. RecyclerView and CardView

- Check-ins: `adapter/BmiAdapter.java` with `layout/item_bmi_record.xml` (`MaterialCardView`)
- List host: `HistoryFragment.java`, `RecyclerView` id `rvHistory`
- Workouts: `adapter/WorkoutAdapter.java` with `layout/item_workout.xml`

### 5 and A2. Add, view, edit, delete

| Operation | Screen | What it does |
|---|---|---|
| Create | `AddBmiRecordActivity.java`, `activity_add_bmi.xml` | Validates height, weight and age, then `DatabaseHelper.insertRecord()` |
| Create | `BmiCalculatorFragment.saveBmiRecord()` | Saves the body-check result the same way |
| Read | `HistoryFragment.loadHistoryData()` | `getAllRecords()`, search box filters the list |
| Read | `BmiDetailActivity.java` | `getRecordById()`, opened from a card tap |
| Update | `EditBmiRecordActivity.java`, `activity_edit_bmi.xml` | Form is filled in `loadExistingRecord()`, then `updateRecord()` |
| Delete | `BmiDetailActivity.confirmDelete()` | `AlertDialog` first, then `deleteRecord()` |

Database file: `db/DatabaseHelper.java`  
Database name: `aurafit_bmi.db`  
Main table: `bmi_records`  
Also stored: `workouts`, `water_logs`  
Model: `model/BmiRecord.java` (name, date, height, weight, bmi, category, gender, age, activity, goal, waist, bmr, tdee, calories, body fat, water, protein, ideal weight). This is more than the required 4 fields.

Data remains after the app closes because it is SQLite, not only memory.

Empty history: `fragment_history.xml` id `layoutEmpty`, shown when the filtered list is empty.  
Toasts: save, update, delete, login, sign-up, workout save, and validation failures.

### 6. Profile and SharedPreferences

- Screen: `ProfileFragment.java`, `fragment_profile.xml`
- Dialog: `layout/dialog_fitness_profile.xml`
- Saved keys in `SessionManager`: login flag, name, email, password, gender, age, height, activity, goal, target weight.
- `SharedPreferences` name: `AuraFitSession`
- This is not the CRUD database. Records are in SQLite.

### 7. Intents

- History to detail: `RECORD_ID` (`putExtra` long) and `RECORD_NAME` (`putExtra` String) in `HistoryFragment`
- Detail reads the name with `getStringExtra("RECORD_NAME")` in `BmiDetailActivity`
- Detail to edit: same two extras
- Home opens add with `startActivity(new Intent(..., AddBmiRecordActivity.class))`
- Logout opens `LoginActivity` with `FLAG_ACTIVITY_NEW_TASK | FLAG_ACTIVITY_CLEAR_TASK`

### 8. Feedback

- `setError` on empty or invalid inputs in login, sign-up, add, edit, body check, and workout title
- `Toast` after create, update, delete, login, and sign-up
- `AlertDialog` before deleting a check-in and before deleting a workout (`PlanFragment`)
- `AlertDialog` before clearing check-ins, clearing workouts, and logging out

### 9. UI, theme, local image, online image

- Theme: `res/values/themes.xml` (`Theme.AuraFit`)
- Colours: `res/values/colors.xml`
- Material buttons, cards, and text fields are used on the form screens
- Local image: `@drawable/ic_aurafit_logo` on splash, login, and profile
- Online image: `HomeFragment.loadOnlineBanner()` uses Glide into `ivHomeBanner` in `fragment_home.xml`
- Dependency: `com.github.bumptech.glide:glide:4.16.0` in `app/build.gradle.kts`
- Permission: `INTERNET` in `AndroidManifest.xml`
- Wave: `res/drawable/bg_wave.xml` on the splash screen (Lab 4)

### 10. At least 8 screens

7 activities + 5 fragments = 12 screens.

| # | Screen | File |
|---|---|---|
| 1 | Splash | `SplashActivity.java` |
| 2 | Login | `LoginActivity.java` |
| 3 | Sign up | `SignUpActivity.java` |
| 4 | Main / home host | `MainActivity.java` |
| 5 | Add check-in | `AddBmiRecordActivity.java` |
| 6 | Check-in detail | `BmiDetailActivity.java` |
| 7 | Edit check-in | `EditBmiRecordActivity.java` |
| 8 | Home fragment | `HomeFragment.java` |
| 9 | Body check fragment | `BmiCalculatorFragment.java` |
| 10 | Plan fragment | `PlanFragment.java` |
| 11 | History fragment | `HistoryFragment.java` |
| 12 | Profile fragment | `ProfileFragment.java` |

---

## 4. A3 — Lab 1 to Lab 12, and where each one is used

| Lab | What the lab asks to show | Where it is in AuraFit | Status |
|---|---|---|---|
| 1 and 2 | Model classes, getters and setters, `ArrayList`, try-catch around database and network | `model/BmiRecord.java`, `model/WorkoutLog.java`. Lists in `HistoryFragment`, `DatabaseHelper.getAllRecords()`, `PlanFragment`. try-catch in `DatabaseHelper.insertRecord()`, `getAllRecords()`, and `HomeFragment.loadOnlineBanner()`. | Done |
| 3 | XML with TextView, EditText, Button; click listeners; Toast | Every layout under `res/layout`. View binding is used instead of `findViewById` on most screens. `SplashActivity` and the fitness dialog still call `findViewById`. Toasts are in the activities listed above. | Done |
| 4 | Local image, Glide online image, Intent back stack, `onResume` refresh, wave background | Logo drawables. Glide in `HomeFragment`. System back still works because activities are not the root. `HistoryFragment.onResume()`, `HomeFragment.onResume()`, `PlanFragment.onResume()`, `BmiDetailActivity.onResume()` reload data. Wave is `bg_wave.xml` on the splash layout. | Done |
| 5 | Animated splash, custom launcher icon, sign-up and sign-in, `putExtra` / `getStringExtra` | `SplashActivity` animation. `ic_launcher`. Login and sign-up. `RECORD_NAME` is written with `putExtra` and read with `getStringExtra`. | Done |
| 6 | `BottomNavigationView`, vector icons, at least 3 fragments | `activity_main.xml`, `bottom_nav_menu.xml`. Icons: `ic_nav_home.xml`, `ic_nav_body.xml`, `ic_nav_plan.xml`, `ic_nav_history.xml`, `ic_nav_profile.xml`. Five fragments in `MainActivity`. | Done |
| 7 | RecyclerView, Adapter, ViewHolder, CardView, item click, ScrollView | `BmiAdapter`, `WorkoutAdapter`, card layouts, click opens detail. ScrollView wraps add, edit, detail, body check, plan, profile, login, and sign-up. | Done |
| 8 | Selected record passed by Intent; session in SharedPreferences | `HistoryFragment` to `BmiDetailActivity`. `SessionManager`. | Done |
| 9 | Firebase Realtime Database, `google-services.json`, INTERNET | INTERNET permission is present for Glide. There is no Realtime Database code and no `google-services.json`. | **Not done** |
| 10 | Save EditText data to Firestore and listen with `addSnapshotListener` | No Firestore code. | **Not done** |
| 11 | Firebase email/password auth, auth-state check, logout, profile in Firestore | Login is local only. Splash checks `SessionManager.isLoggedIn()`, not `FirebaseAuth`. | **Not done** |
| 12 | Firestore CRUD, confirm delete, one query or filter | SQLite has CRUD, confirm delete, and history search. That does **not** replace the Firestore requirement. | **Not done** |

### What still has to be added for Labs 9–12

Create a Firebase project, download `google-services.json` into the `app` folder, and add the Google services plugin. Then:

- Lab 9: one Realtime Database path, for example `feedback` or a notice board, written from Profile and read on Home.
- Lab 10: save a short note from an EditText into Firestore and show it with `addSnapshotListener`.
- Lab 11: register, login, logout and the splash auth check must use `FirebaseAuth`. Store the profile document in Firestore.
- Lab 12: create, read, update and delete that Firestore data, keep the delete `AlertDialog`, and add one `whereEqualTo` or `orderBy` query.

Until that exists, the lab-coverage mark for 9–12 is open.

---

## 5. Who wrote which part

Use this split in the slides and in the viva. Both people must be able to explain the whole app.

**Usman Siddique (70144882)** — screens and navigation

- `SplashActivity`, `LoginActivity`, `SignUpActivity`, `MainActivity`
- `SessionManager`
- `HomeFragment`, `ProfileFragment`
- Layouts: splash, login, sign-up, main, home, profile
- Launcher icon and logo

**Muhammad Mohsin (70148217)** — data and calculations

- `DatabaseHelper`, `BmiRecord`, `WorkoutLog`
- `AddBmiRecordActivity`, `BmiDetailActivity`, `EditBmiRecordActivity`
- `HistoryFragment`, `BmiAdapter`, `BmiCalculator`, `BodyMetrics`
- `PlanFragment`, `WorkoutAdapter`

---

## 6. Text you can paste into the official 8-section PDF

Fill the section number, instructor name, and GitHub URL before export. Export this to PDF. The guidelines also want a table of contents and page numbers, which Word or Google Docs will add. Screenshots must be taken from a running emulator. This file cannot invent those images.

### Title page

AuraFit  
Mobile Application Development (CS02310)  
BS Software Engineering, Fall 2026  
Department of Software Engineering, Faculty of Information Technology, The University of Lahore  
Team: Usman Siddique (70144882), Muhammad Mohsin (70148217)  
Instructor: add the name  
Section: add the section  
GitHub: add the public URL

### Introduction

People who train often lose track of weight, calories and workouts across different notes. AuraFit keeps that on one phone. The user is a student or beginner who wants a private log without creating a cloud account for the body records. A phone app is the right place because the check-in happens where the person is, and SQLite keeps the history when the app is closed. The app opens with a splash screen, creates a local account, then offers a home dashboard, a body check, a daily plan, a history list, and a profile.

### Aim

AuraFit lets a logged-in user record body check-ins, see BMI and daily calorie targets, and review or correct that history on the same device.

### Objectives

- Develop a splash, login, and sign-up flow with validation.
- Implement five fragments inside one bottom navigation host.
- Store body check-ins in SQLite with create, read, update, and delete.
- Display the records in a RecyclerView of cards and open a detail screen from a tap.
- Calculate BMI, BMR, TDEE, protein, carbs, fat, and water from the latest check-in.
- Save the goal, activity, and target weight in SharedPreferences.
- Show a Toast after each database change and an AlertDialog before delete.

### Scope

In scope: local account, body check-ins, plan, water, workouts, history search, profile, Material dark theme.  
Out of scope today: Firebase Authentication, Firestore, and Realtime Database. These are required by Labs 9–12 and are not built yet.  
Users: one person on their own phone.  
Android: minimum SDK 26, target SDK 35.  
Database: SQLite `aurafit_bmi.db`. Preferences: `AuraFitSession`.  
Limitation: the password is stored on the device in SharedPreferences. There is no server account.

### Use cases

Actors: User. There is no admin and no Firebase actor until Labs 9–12 are added.

**Register**  
Actor: new user. Precondition: app is on the login screen. Main flow: open sign up, enter name, email and password, app validates, `SessionManager.registerAccount()` saves them, Toast, home opens. Alternate: invalid input stays on the form. Postcondition: the user is logged in.

**Login**  
Actor: registered user. Precondition: an account exists. Main flow: enter email and password, `SessionManager.login()` checks them, home opens. Alternate: wrong password shows a Toast and does not enter. Postcondition: `isLoggedIn` is true.

**Add check-in**  
Actor: logged-in user. Precondition: user is on Home or History. Main flow: open Add, fill name, height, weight, age and optional waist, choose gender, Save. App validates, calculates BMI, `insertRecord()`, Toast, screen closes. Alternate: missing numbers show `setError` and nothing is saved. Postcondition: the new card is in History after `onResume`.

**Edit check-in**  
Actor: logged-in user. Precondition: a record exists. Main flow: open the card, tap Edit, form is pre-filled, change values, Update. Alternate: invalid numbers are rejected. Postcondition: detail and history show the new values.

**Delete check-in**  
Actor: logged-in user. Precondition: detail screen is open. Main flow: tap Delete, confirm the AlertDialog, `deleteRecord()`, Toast, screen closes. Alternate: Cancel leaves the row in the database. Postcondition: the card is gone.

### Architecture

```text
SplashActivity
    -> SessionManager.isLoggedIn()
        -> LoginActivity / SignUpActivity
        -> MainActivity
              HomeFragment --------+
              BmiCalculatorFragment +--> DatabaseHelper --> aurafit_bmi.db
              PlanFragment --------+         (bmi_records, workouts, water_logs)
              HistoryFragment -----+--> BmiAdapter / WorkoutAdapter
              ProfileFragment -----+--> SessionManager --> SharedPreferences
HistoryFragment -- Intent RECORD_ID + RECORD_NAME --> BmiDetailActivity
BmiDetailActivity -- Intent --> EditBmiRecordActivity
HomeFragment -- Glide --> online image
BodyMetrics and BmiCalculator are pure Java. They do not touch the database.
```

Screens call the database helper. The helper reads and writes SQLite. The adapter only draws rows. Preferences never replace the check-in table.

### Screenshots for the PDF

Run the app and capture these, in this order. Caption each one.

1. Splash with logo and wave  
2. Sign up  
3. Login with a validation error  
4. Home with the banner and the four numbers  
5. Body check result  
6. Plan with water and a workout  
7. History list, and the empty state  
8. Check-in detail  
9. Edit form, already filled  
10. Delete confirmation dialog  
11. Profile and the fitness dialog  
12. Logout confirmation  

### Database design

`bmi_records`: id, name, date, height, weight, bmi, category, gender, age, activity, goal, waist, bmr, tdee, calorie_target, body_fat, water_ml, protein_g, ideal_weight  

`workouts`: id, title, date, minutes, intensity, calories, notes  

`water_logs`: day, glasses  

---

## 7. What you still upload

The guidelines want exactly three SLATE files plus a public GitHub repo.

1. `CS02310_MAD_<Section>_AuraFit_Project.zip` — the Android project, the debug APK from `app/build/outputs/apk/debug/`, and `README.md`. Run Clean Project before zipping. Do not zip `build/`, `.gradle/`, or `local.properties` if you can avoid it. `.gitignore` already excludes the usual build folders.
2. `CS02310_MAD_<Section>_AuraFit_Slides.pptx` — at least 18 slides: title, outline, introduction, aim, objectives, scope, use case diagram, use case text, architecture, tools, lab table, database, CRUD, four screenshot slides, GitHub, challenges, conclusion.
3. `CS02310_MAD_<Section>_AuraFit_Document.pdf` — the eight sections in section 6 of this file, with a contents page, page numbers, and the real screenshots.

Put the GitHub link on the PDF title page and on slide 1. Both names and both SAP IDs must be on all three files.

---

## 8. Viva answers in one line each

- Where is login stored? `SessionManager`, SharedPreferences file `AuraFitSession`.
- Where is a check-in stored? `DatabaseHelper.insertRecord()`, table `bmi_records`.
- Why does history update after edit? `HistoryFragment.onResume()` calls `loadHistoryData()`.
- Where is the delete confirmation? `BmiDetailActivity.confirmDelete()`.
- Where is the record id passed? `HistoryFragment` `putExtra("RECORD_ID")`, detail `getLongExtra`. The name uses `getStringExtra("RECORD_NAME")`.
- Where is BMI calculated? `util/BmiCalculator.java`. Energy and macros are `util/BodyMetrics.java`.
- What is not done? Firebase Realtime Database, Firestore, and Firebase Authentication.
