# 📄 AuraFit 3D — Project Documentation Report

---

## 1. 📌 Project & Submission Details

* **App Name**: AuraFit 3D
* **Section**: BSCS / BSSE
* **Group Members**:
  1. **Usman Siddique** — SAP ID: `70144882`
  2. **Muhammad Mohsin** — SAP ID: `70148217`
* **Tech Stack**:
  * **Language**: Kotlin 2.0.21
  * **UI Framework**: Jetpack Compose (Material 3 BOM `2024.12.01`)
  * **Architecture**: MVVM (ViewModel + `StateFlow`)
  * **Navigation**: Navigation Compose (`2.8.5`)
  * **Persistence**: DataStore Preferences (`1.1.1`)
  * **Build System**: Gradle 8.10.2 + Kotlin DSL
  * **Target / Min SDK**: Target SDK 35 / Min SDK 26 (Android 8.0)
* **GitHub Repository Link**: `https://github.com/<YOUR_GITHUB_USERNAME>/AuraFit3D`
* **Branch Name**: `main`
* **Task Tag**: `task-1`
* **Exact Commit SHA**: `e80b688`

---

## 2. 🚀 What You Implemented

### Implemented Features & Screens

| Screen / Feature | Primary Class / File Name | Status | Functionality & Details |
|---|---|---|---|
| **Root Layout & Navigation** | `AppNavigation.kt`<br>`AuraFitDestination.kt` | ✅ Working | Material 3 `Scaffold` with TopAppBar (self-check status indicator), Bottom Navigation Bar with 5 tabs, and `NavHost`. |
| **Input Screen** | `InputScreen.kt`<br>`MeasurementSlider.kt` | ✅ Working | Unit converter (Metric/Imperial toggle), Biological Sex selection, Sliders and numeric input fields for Age, Height, Weight, Neck, Waist, and Hip. |
| **Biometric Calculation Engine** | `BiometricEngine.kt`<br>`BiometricTypes.kt` | ✅ Working | Pure Kotlin calculation engine (no Android dependencies) calculating **BMI**, **Body Fat %**, **FFMI**, **WHtR**, **BMR**, and **TDEE**. Includes strict input boundary validation. |
| **2D Silhouette & Results** | `ResultsScreen.kt`<br>`BodySilhouette.kt`<br>`MetricCard.kt` | ✅ Working | Dynamic 2D Canvas rendering of human silhouette with 3 view modes (**Skin**, **Muscle**, **Fat Distribution**), accompanied by metric status cards. |
| **Calorie & Macro Planner** | `PlannerScreen.kt`<br>`MacroPlanner.kt` | ✅ Working | Goal selection (**Fat Loss**, **Maintenance**, **Muscle Gain**) with automated daily calorie, protein, carbs, and fat calculation, plus target body fat timeline projections. |
| **History Log** | `HistoryScreen.kt` | ✅ Working (In-Memory) | Log list showing historical body fat and weight records. |
| **Settings** | `SettingsScreen.kt` | ✅ Working | Profile clearance and app configuration options. |
| **PDF Export (FR-6)** | `ResultsScreen.kt` | ⚠️ Stub / Placeholder | PDF generation stub using `android.graphics.pdf.PdfDocument` planned for full file export in v1.1. |
| **Room Database Persistence** | `AppViewModel.kt` | ⚠️ In-Memory | Data is managed via `StateFlow` and in-memory state; Room DB integration scheduled for v1.1. |

---

### 📷 Visual Layout & Screen Previews

#### 1. Input Screen
* **Description**: Allows users to enter measurements via interactive sliders or precise text boxes. Real-time metric/imperial unit conversion is active.
* **Key Components**: `Metric`/`Imperial` Segmented Button, `Biological Sex` Checkboxes, `SeekBar` Sliders + `EditText` input boxes.

```
+----------------------------------------------------+
|  AuraFit 3D    v3.0 · 2D-First                  ✔  |
+----------------------------------------------------+
|  Capture Measurements                              |
|  [ Metric  |  Imperial ]                           |
|                                                    |
|  Biological Sex:  [✓ Male]  [  Female]             |
|  Age:             25.0 yrs                         |
|  [======|-----------------------]  [ 25.0 ]        |
|  Height:          180.0 cm                         |
|  [============|-----------------]  [ 180.0 ]       |
|  Weight:          80.0 kg                          |
|  [========|---------------------]  [ 80.0 ]        |
|                                                    |
|                   [ COMPUTE RESULTS ]              |
+----------------------------------------------------+
|  [Input]  [Results]  [Planner]  [History] [Settings|
+----------------------------------------------------+
```

#### 2. Results Screen
* **Description**: Displays body fat percentage, BMI, BMR, TDEE, and FFMI using formatted cards alongside the interactive 2D body silhouette.
* **Key Components**: `MetricCard`, `BodySilhouette` Canvas view, View Mode selector chips (Skin / Muscle / Fat).

#### 3. Calorie & Macro Planner Screen
* **Description**: Shows daily macronutrient targets (Protein, Fat, Carbs) based on fitness goals and projects estimated weeks to reach goal weight.
* **Key Components**: `MacroGoal` radio buttons, Macro progress indicators, Target timeline cards.

---

## 3. 🛠️ Activities Performed & Work Breakdown

### Step-by-Step Development Process

1. **Planning & Requirements Analysis**:
   - Reviewed SRS v3.0 requirements and specified five functional areas: Input, Results, Planner, History, Settings.
   - Adopted MVVM architecture with unidirectional state flow using Kotlin `StateFlow`.

2. **UI Design & Compose Implementation**:
   - Built custom Material 3 Dark Theme palette (`AuraAccent`, `AuraBackground`, `AuraCard`, `AuraTextPrimary`).
   - Created reusable components (`MetricCard`, `MeasurementSlider`, `BodySilhouette`).
   - Configured Compose Navigation with single-top navigation and state preservation.

3. **Domain & Biometric Engine Coding**:
   - Developed `BiometricEngine` in pure Kotlin without Android SDK dependencies to facilitate fast JVM unit testing.
   - Implemented Navy Tape Body Fat formulas, Mifflin-St Jeor BMR, and TDEE calculations.
   - Built `MacroPlanner` for goal-oriented macronutrient distribution and `GoalProjection` for timeline estimates.

4. **Testing & Integration**:
   - Built a suite of 13 JVM Unit Tests (`BiometricEngineTest.kt`) matching Appendix A reference fixtures.
   - Integrated top bar self-check indicator executing math sanity checks at startup.

---

### Member Roles & Task Division

* 👤 **Usman Siddique (70144882)** — *UI Architecture & System Integration Lead*:
  * Designed overall MVVM architecture, `AppViewModel`, and `AppUiState`.
  * Implemented Compose Navigation (`AppNavigation.kt`, `AuraFitDestination.kt`) and `Scaffold` layout.
  * Developed `InputScreen.kt`, `ResultsScreen.kt`, `PlannerScreen.kt`, `HistoryScreen.kt`, and `SettingsScreen.kt`.
  * Configured build dependencies (`build.gradle.kts`), solved resource linking and icon package bugs, and performed app deployment & emulator testing.

* 👤 **Muhammad Mohsin (70148217)** — *Biometric Engine & Graphics Specialist*:
  * Implemented pure Kotlin `BiometricEngine.kt`, `BiometricTypes.kt`, `MacroPlanner.kt`, and validation logic.
  * Designed and coded the 2D Canvas body silhouette visualization (`BodySilhouette.kt`).
  * Created the JVM Unit Test suite (`BiometricEngineTest.kt`) ensuring 100% test passage against SRS reference values.
  * Handled unit conversion logic (Metric $\leftrightarrow$ Imperial) and input validation bounds.

---

## 4. 🐞 Issues Faced & Tackled

| # | Issue Description | Root Cause | Resolution / Solution |
|---|---|---|---|
| **1** | **AAPT Resource Linking Error**: `Theme.Material3.Dark.NoActionBar not found` during Gradle assemble task. | Missing Material Design components dependency in `app/build.gradle.kts`. | Added `implementation("com.google.android.material:material:1.12.0")` to `app/build.gradle.kts`. |
| **2** | **Unresolved Vector Icon & API Compiler Errors**: Errors on `Icons.Verified`, `collectAsState`, and `TopAppBar`. | Package import mismatch (`.verified` instead of `.filled`) and missing `@OptIn(ExperimentalMaterial3Api::class)`. | Corrected imports to `Icons.Filled.Verified`, `androidx.compose.runtime.collectAsState`, and annotated composables with `@OptIn(ExperimentalMaterial3Api::class)`. |
| **3** | **Unit Test Assertion Type Mismatch**: JUnit compiler errors in `BiometricEngineTest.kt`. | `assertEquals(expected, actual, delta)` expects 3 `Double` values, but `Int` values were passed. | Cast integer result values to `Double` using `.toDouble()` (e.g., `plan.calories.toDouble()`). |
| **4** | **Project File Structure Clutter**: Gradle sync found 0 subprojects and loose files at root. | Zip archive extraction dumped flat loose source files directly into root alongside nested module folder. | Cleaned up redundant flat files at root, normalized project layout under `app/src/main/`, updated `settings.gradle.kts`, and ran `gradle_sync`. |

---

## 5. 🧪 Testing & Individual Contributions

### Testing Results

* **Test Suite**: `com.aurafit3d.data.biometric.BiometricEngineTest`
* **Test Runner**: JUnit 4 on JVM
* **Result Summary**: **13 Passed, 0 Failed, 0 Skipped**

```
> Task :app:testDebugUnitTest
BiometricEngineTest > case1_male_moderate_matchesAppendixA PASSED
BiometricEngineTest > case2_female_light_matchesAppendixA PASSED
BiometricEngineTest > case3_male_sedentary_matchesAppendixA PASSED
BiometricEngineTest > case4_female_active_matchesAppendixA PASSED
BiometricEngineTest > macro_case1_loss PASSED
BiometricEngineTest > macro_case1_gain PASSED
BiometricEngineTest > macro_case2_loss PASSED
BiometricEngineTest > macro_case3_loss PASSED
BiometricEngineTest > macro_case4_gain PASSED
BiometricEngineTest > projection_case1_target12pct PASSED
BiometricEngineTest > validation_rejectsWaistNotExceedingNeckForMale PASSED
BiometricEngineTest > validation_rejectsMissingHipForFemale PASSED
BiometricEngineTest > validation_acceptsValidInput PASSED
```

---

### Individual Contributions Summary

| Group Member | Primary Files Worked On | Specific Tasks Completed |
|---|---|---|
| **Usman Siddique**<br>(`70144882`) | `AppNavigation.kt`<br>`AuraFitDestination.kt`<br>`InputScreen.kt`<br>`ResultsScreen.kt`<br>`PlannerScreen.kt`<br>`HistoryScreen.kt`<br>`SettingsScreen.kt`<br>`AppViewModel.kt`<br>`app/build.gradle.kts` | - App architecture & MVVM setup<br>- Navigation Compose graph & scaffold<br>- UI screens & Material 3 Dark theme<br>- Build config, Material 3 dependency fixes<br>- App deployment & emulator runtime testing |
| **Muhammad Mohsin**<br>(`70148217`) | `BiometricEngine.kt`<br>`BiometricTypes.kt`<br>`MacroPlanner.kt`<br>`BodySilhouette.kt`<br>`MeasurementSlider.kt`<br>`MetricCard.kt`<br>`BiometricEngineTest.kt` | - Biometric calculations & Navy Tape formulas<br>- Macro planner & Goal projection algorithms<br>- 2D Canvas body silhouette graphics<br>- Reusable UI sliders & metric cards<br>- JVM Unit test suite implementation & verification |

---

### Git Commit Log

* **Commit SHA**: `e80b688`
* **Branch**: `main`
* **Commit Message**: `Initial commit: AuraFit 3D Android app (Kotlin + Jetpack Compose)`
* **Repository URL**: `https://github.com/<YOUR_GITHUB_USERNAME>/AuraFit3D`
