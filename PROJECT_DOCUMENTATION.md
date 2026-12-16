# 📱 AuraFit — Semester Project Documentation Report

**Course**: Mobile Application Development (CS02310)  
**Department**: Software Engineering, Faculty of Information Technology, The University of Lahore  
**Package Name**: `com.aurafit.bmicalculator`  
**Application Title**: **AuraFit**  

---

## 1. 📌 Group Members & Submission Metadata

| Role / Responsibility | Member Name | SAP ID |
|---|---|---|
| **Screens, UI & Navigation** | **Usman Siddique** | `70144882` |
| **Data, Database & Calculations** | **Muhammad Mohsin** | `70148217` |

* **GitHub Repository Link**: `https://github.com/Usman-S313/AuraFit3D`
* **Branch Name**: `main`
* **Target / Min SDK**: Target SDK 35 / Min SDK 26 (Android 8.0)
* **Build System**: AGP 8.7.0 + Gradle 8.10.2 + JDK 17
* **Primary Language**: 100% Pure Java

---

## 2. 🚀 Guideline Compliance Matrix (Section A1 & A2)

| # | Requirement | Implementation & File Mapping | Status |
|---|---|---|---|
| **1** | **Splash Screen, Logo, Launcher Icon** | `SplashActivity.java` with scaling logo animation, wave background (`bg_wave.xml`), adaptive launcher icon (`ic_launcher.xml`), and 2-second transition timer. | ✅ Complete |
| **2** | **Sign Up, Login, Validation & Logout** | `LoginActivity.java`, `SignUpActivity.java`, `SessionManager.java`. Input validation for email pattern, empty fields, and 6+ char password. Logout via `AlertDialog` confirmation in `ProfileFragment.java`. | ✅ Complete |
| **3** | **Home & Bottom Navigation (5 Fragments)** | `MainActivity.java` with `BottomNavigationView` (`bottom_nav_menu.xml`) managing 5 fragments:<br>1. `HomeFragment.java`<br>2. `BmiCalculatorFragment.java`<br>3. `PlanFragment.java`<br>4. `HistoryFragment.java`<br>5. `ProfileFragment.java` | ✅ Complete |
| **4** | **RecyclerView & CardView** | `HistoryFragment.java` (`BmiAdapter.java` + `item_bmi_record.xml`) and `PlanFragment.java` (`WorkoutAdapter.java` + `item_workout.xml`). | ✅ Complete |
| **5** | **Full CRUD Operations (SQLite)** | Database Helper (`DatabaseHelper.java`, DB: `aurafit_bmi.db`):<br>• **Create**: `AddBmiRecordActivity.java`, `BmiCalculatorFragment.java`, & `PlanFragment.java`<br>• **Read**: `HistoryFragment.java` & `BmiDetailActivity.java`<br>• **Update**: `EditBmiRecordActivity.java` (pre-filled data)<br>• **Delete**: `AlertDialog` confirmation in `BmiDetailActivity.java` & `PlanFragment.java`. | ✅ Complete |
| **6** | **User Preferences & SharedPreferences** | `ProfileFragment.java` & `SessionManager.java` saving user preferences, fitness targets, activity level, and session tokens via `SharedPreferences`. | ✅ Complete |
| **7** | **Intents & Data Passing** | Record IDs (`RECORD_ID`) and names (`RECORD_NAME`) passed across activities via `Intent.putExtra()`. | ✅ Complete |
| **8** | **Clear Feedback & Notifications** | `Toast` notifications on CRUD actions, `setError()` on inputs, and `AlertDialog` confirmations before deletions. | ✅ Complete |
| **9** | **UI Theme & Online Image** | Material 3 dark theme (`themes.xml`, `colors.xml`), local vector icons, and online image banner loaded via **Glide** (`4.16.0`) in `HomeFragment.java`. | ✅ Complete |
| **10** | **Minimum 8 Screens (Total 12)** | **7 Activities** + **5 Fragments** = **12 Screens Total** (Zero crashes). | ✅ Complete |

---

## 3. 📂 Screen & File Architecture (12 Screens Total)

### Activities (7)
1. **`SplashActivity.java`**: Animated splash screen with logo scale-in animation and session router.
2. **`LoginActivity.java`**: Auth screen with email/password validation and login logic.
3. **`SignUpActivity.java`**: Registration screen creating new accounts in `SessionManager`.
4. **`MainActivity.java`**: Central host activity managing fragment replacement and bottom bar selection.
5. **`AddBmiRecordActivity.java`**: Form activity to input and save new body check-ins into SQLite (Create).
6. **`BmiDetailActivity.java`**: Detailed record viewer displaying complete metrics, Edit button, and Delete option (Read & Delete).
7. **`EditBmiRecordActivity.java`**: Form activity pre-populated with existing record data to apply updates (Update).

### Fragments (5)
1. **`HomeFragment.java`**: Main dashboard featuring Glide online banner image (`ivHomeBanner`), quick stats, and quick calculation launcher.
2. **`BmiCalculatorFragment.java`**: Interactive body check-in tool calculating BMI, BMR, TDEE, category, and healthy weight range with database saving option.
3. **`PlanFragment.java`**: Workout tracker and water intake counter with SQLite workout CRUD operations (`WorkoutAdapter.java`).
4. **`HistoryFragment.java`**: Check-in history list rendered via `RecyclerView` with live search filtering and empty state handling.
5. **`ProfileFragment.java`**: User profile card, fitness goals config dialog (`dialog_fitness_profile.xml`), history clearing tool, and Logout action.

### Data & Helper Classes
- **`model/BmiRecord.java`**: Data model containing 19 metric fields.
- **`model/WorkoutLog.java`**: Data model for workout tracking.
- **`db/DatabaseHelper.java`**: SQLite helper managing `bmi_records`, `workouts`, and `water_logs` tables.
- **`db/SessionManager.java`**: `SharedPreferences` session wrapper.
- **`util/BmiCalculator.java`**: Pure Java BMI math utility.
- **`util/BodyMetrics.java`**: Pure Java engine for BMR, TDEE, target calories, macros, and water requirements.
- **`adapter/BmiAdapter.java`**: `RecyclerView.Adapter` binding `BmiRecord` to `MaterialCardView`.
- **`adapter/WorkoutAdapter.java`**: `RecyclerView.Adapter` binding `WorkoutLog` to `MaterialCardView`.

---

## 4. 🗄️ Database Schema & CRUD Operations

* **Database File**: `aurafit_bmi.db`
* **Table 1 (`bmi_records`)**: `id`, `name`, `date`, `height`, `weight`, `bmi`, `category`, `gender`, `age`, `activity`, `goal`, `waist`, `bmr`, `tdee`, `calorie_target`, `body_fat`, `water_ml`, `protein_g`, `ideal_weight`.
* **Table 2 (`workouts`)**: `id`, `title`, `date`, `minutes`, `intensity`, `calories`, `notes`.
* **Table 3 (`water_logs`)**: `day`, `glasses`.

---

## 5. 👥 Task Division & Member Roles

### 👤 Usman Siddique (`70144882`) — *UI & Navigation Lead*
- Developed `SplashActivity.java`, `LoginActivity.java`, `SignUpActivity.java`, and `MainActivity.java`.
- Configured `SessionManager.java` and `SharedPreferences` logic.
- Built `HomeFragment.java` (including Glide online banner integration) and `ProfileFragment.java`.
- Designed layout XMLs, bottom navigation menu (`bottom_nav_menu.xml`), and custom vector icons.

### 👤 Muhammad Mohsin (`70148217`) — *Database & Calculations Specialist*
- Developed `DatabaseHelper.java` (`SQLiteOpenHelper`) for multi-table CRUD (`bmi_records`, `workouts`, `water_logs`).
- Implemented `AddBmiRecordActivity.java`, `BmiDetailActivity.java`, `EditBmiRecordActivity.java`, and `PlanFragment.java`.
- Created `HistoryFragment.java`, `BmiAdapter.java`, and `WorkoutAdapter.java`.
- Authored pure Java math utilities (`BmiCalculator.java`, `BodyMetrics.java`).

---

## 6. 🐞 Issues Faced & Solutions

| # | Issue Description | Root Cause | Solution |
|---|---|---|---|
| **1** | **Online Banner Exception**: App exception when loading home screen banner offline. | Missing network try-catch block during Glide image fetch. | Wrapped Glide loading call in try-catch block inside `HomeFragment.java`. |
| **2** | **RecyclerView Refresh Lag**: History list not updating immediately after editing or adding a record. | Data loading was restricted to `onCreateView`. | Moved data fetch logic to `onResume()` lifecycle callback in `HistoryFragment.java`. |
| **3** | **Accidental Record Deletes**: Tapping delete immediately removed records without prompt. | Missing user confirmation step. | Integrated `AlertDialog` builder before calling `databaseHelper.deleteRecord()`. |

---

## 7. 🧪 Testing Summary

- **JVM Unit Tests**: Passed 4/4 core biometric calculations unit tests (`app:testDebugUnitTest`).
- **Emulator Verification**: Tested cold startup, session persistence, CRUD operations, list search filter, Glide image loading, and logout flow on Android 14 (API 34/35).
