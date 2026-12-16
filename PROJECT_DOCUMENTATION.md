# 📱 AuraFit - BMI Calculator — Semester Project Documentation Report

---

## 1. 📌 Project & Submission Details

* **App Name**: AuraFit - BMI Calculator
* **Course Code & Name**: CS02310 Mobile Application Development
* **Group Members**:
  1. **Usman Siddique** — SAP ID: `70144882`
  2. **Muhammad Mohsin** — SAP ID: `70148217`
* **Tech Stack**:
  * **Language**: 100% Java
  * **Architecture**: Android Activities + Fragments + ViewBinding
  * **Database (CRUD)**: SQLite (`SQLiteOpenHelper`)
  * **Preferences**: `SharedPreferences` (`SessionManager`)
  * **UI Framework**: Material Components (Material Design 3 Theme)
  * **List View**: `RecyclerView` + `CardView` items
  * **Build System**: Gradle 8.10.2 + AGP 8.7.0
  * **Target / Min SDK**: Target SDK 35 / Min SDK 26 (Android 8.0)
* **GitHub Repository Link**: `https://github.com/<YOUR_GITHUB_USERNAME>/AuraFit3D`
* **Branch Name**: `main`
* **Latest Commit SHA**: `c0116d1`

---

## 2. 🚀 Semester Project Guidelines Compliance Checklist (A1 & A2)

| Requirement | Implementation Detail | Status |
|---|---|---|
| **1. Splash Screen & Logo** | `SplashActivity.java` with logo (`ic_aurafit_logo.xml`), launcher icon, auto-session check. | ✅ Implemented |
| **2. Auth (Login/SignUp/Logout)** | `LoginActivity.java`, `SignUpActivity.java` with full input validation, `SharedPreferences` session, and Logout option. | ✅ Implemented |
| **3. Home Screen & Bottom Nav** | `MainActivity.java` with `BottomNavigationView` holding 4 Fragments (`HomeFragment`, `BmiCalculatorFragment`, `HistoryFragment`, `ProfileFragment`). | ✅ Implemented |
| **4. RecyclerView + CardView** | `HistoryFragment.java`, `BmiAdapter.java`, `item_bmi_record.xml` rendering record cards with category status colors. | ✅ Implemented |
| **5. Full CRUD Operations** | SQLite database helper (`DatabaseHelper.java`):<br>• **Create**: `AddBmiRecordActivity.java`<br>• **Read**: `HistoryFragment.java` & `BmiDetailActivity.java`<br>• **Update**: `EditBmiRecordActivity.java` (pre-filled data)<br>• **Delete**: `AlertDialog` confirmation in `BmiDetailActivity.java`. | ✅ Implemented |
| **6. User Preferences & Profile** | `ProfileFragment.java` saving user preferences & session via `SharedPreferences`. | ✅ Implemented |
| **7. Data Passed with Intents** | Record IDs and extra data passed across screens using `Intent.putExtra()`. | ✅ Implemented |
| **8. Clear Feedback** | `Toast` notifications after every CRUD action, input error messages on EditTexts, and `AlertDialog` confirmation before deletion. | ✅ Implemented |
| **9. Clean UI & Material Components** | Material 3 dark theme, unified color palette (`colors.xml`), vector icons. | ✅ Implemented |
| **10. Minimum 8 Screens (Total 11)** | **7 Activities** + **4 Fragments** = **11 Screens Total** (Zero crashes). | ✅ Implemented |

---

## 3. 📂 Complete Java File Structure & Screen Inventory

### Activities (7 total)
1. `SplashActivity.java` — App launcher screen with branding logo and 2-second transition timer.
2. `LoginActivity.java` — User login screen with email & password input validation.
3. `SignUpActivity.java` — New user registration screen with full name, email, and password validation.
4. `MainActivity.java` — Core dashboard activity containing the `BottomNavigationView`.
5. `AddBmiRecordActivity.java` — Form screen with validation to create a new BMI entry in SQLite (Create).
6. `BmiDetailActivity.java` — Detailed view screen for a selected record with Edit and Delete actions (Read & Delete).
7. `EditBmiRecordActivity.java` — Form screen pre-filled with existing record data to update SQLite (Update).

### Fragments (4 total)
1. `HomeFragment.java` — Dashboard overview showing total record counts, latest BMI score, and quick calculation shortcuts.
2. `BmiCalculatorFragment.java` — Interactive BMI, BMR, Category & Healthy Weight Range calculator with save option.
3. `HistoryFragment.java` — `RecyclerView` list screen displaying all SQLite records with empty state indicator.
4. `ProfileFragment.java` — User profile details, `SharedPreferences` management, database clear option, and Logout.

### Data & Utility Classes
1. `model/BmiRecord.java` — Model class containing 9 fields (`id`, `name`, `date`, `height`, `weight`, `bmi`, `category`, `gender`, `age`).
2. `db/DatabaseHelper.java` — `SQLiteOpenHelper` handling full CRUD operations on `bmi_records` table.
3. `db/SessionManager.java` — `SharedPreferences` helper managing user login state and credentials.
4. `util/BmiCalculator.java` — Calculation engine for BMI, category determination, and healthy weight ranges.
5. `adapter/BmiAdapter.java` — Custom `RecyclerView.Adapter` binding `BmiRecord` objects to `CardView` items.

---

## 4. 🗄️ Database & CRUD Architecture (A2)

* **Database Name**: `aurafit_bmi.db`
* **Table Name**: `bmi_records`
* **Fields**:
  1. `id` (INTEGER PRIMARY KEY AUTOINCREMENT)
  2. `name` (TEXT)
  3. `date` (TEXT)
  4. `height` (REAL)
  5. `weight` (REAL)
  6. `bmi` (REAL)
  7. `category` (TEXT)
  8. `gender` (TEXT)
  9. `age` (INTEGER)

---

## 5. 🛠️ Work Breakdown & Group Member Roles

* 👤 **Usman Siddique (70144882)** — *Lead App Architecture & System Integration*:
  * Created project structure, Java Activities (`SplashActivity`, `LoginActivity`, `SignUpActivity`, `MainActivity`), and Navigation logic.
  * Implemented `SessionManager` (`SharedPreferences`), `BottomNavigationView`, and `ProfileFragment`.
  * Designed layout XML files (`activity_login.xml`, `activity_main.xml`, `fragment_home.xml`, `fragment_profile.xml`).
  * Performed APK compilation, build verification, and deployment on emulator.

* 👤 **Muhammad Mohsin (70148217)** — *Database Specialist & CRUD Logic*:
  * Developed `DatabaseHelper.java` (`SQLiteOpenHelper`) managing full SQLite CRUD operations.
  * Implemented `AddBmiRecordActivity`, `BmiDetailActivity`, and `EditBmiRecordActivity` with `Intent` data passing.
  * Created `BmiAdapter.java` and `item_bmi_record.xml` for `RecyclerView` list display in `HistoryFragment`.
  * Built `BmiCalculator.java` utility and input validation rules.

---

## 6. 🐞 Issues Faced & Tackled

| # | Issue Description | Root Cause | Solution |
|---|---|---|---|
| **1** | **Kotlin to Java Migration Compiler Mismatch**: Errors during Compose to ViewBinding transition. | Residual Kotlin plugins and Compose references in Gradle files. | Removed Kotlin DSL plugins from `build.gradle.kts`, enabled `viewBinding = true`, and added Material Components. |
| **2** | **RecyclerView Null Cursor Crashes**: Crashes when database has 0 records. | Missing empty state check in `HistoryFragment`. | Added `layoutEmpty` view toggle and checked `list.isEmpty()` before updating adapter. |
| **3** | **Unwanted Record Deletion**: Accidentally deleting records on tap. | Direct deletion without confirmation prompt. | Added `AlertDialog` confirmation dialog before executing `dbHelper.deleteRecord()`. |
| **4** | **Un-updated List After Record Edit**: History list not refreshing after returning from edit screen. | Database fetch was only executed inside `onCreate`. | Moved `loadHistoryData()` into `onResume()` lifecycle method of `HistoryFragment`. |
