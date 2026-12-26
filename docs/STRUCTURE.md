# Repository Structure (factual)

This document summarizes the visible structure of the repository at the time of this tidy pass.

## Top-level files/directories

- `app/` — Android application module.
- `docs/` — Repository documentation added for clarity.
- `gradle/` — Gradle wrapper directory (wrapper JAR/properties present).
- `.gradle/` — Gradle cache/metadata directory currently present in the repository.
- `.idea/` — IDE project metadata currently present in the repository.
- `build/` — Build output directory currently present in the repository.
- `build.gradle.kts` — Root Gradle build script (Kotlin DSL).
- `settings.gradle.kts` — Gradle settings (root project name: `CalculatorApp`, includes `:app`).
- `gradle.properties` — Gradle properties.
- `gradlew.bat` — Gradle wrapper script for Windows.
- `local.properties` — Local machine/SDK configuration file currently present in the repository.
- `LICENSE` — Apache License 2.0.
- `README.md` — Repository overview.

## `app/` module (observed)

- `app/build.gradle.kts` — Android app module config (namespace `com.example.tdminsight`, Compose enabled, minSdk 26, targetSdk/compileSdk 35).
- `app/proguard-rules.pro` — ProGuard rules file.
- `app/src/main/AndroidManifest.xml` — Manifest (main activity: `.MainActivity`).
- `app/src/main/java/com/example/tdminsight/` — Kotlin source code:
  - `MainActivity.kt` — Activity entry point (Compose + navigation setup).
  - `data/model/` — Input/result/model types (e.g., `WorkflowType`, `PatientData`, `CalculationInput`, `CalculationResult`).
  - `engine/` — `TDMCalculator.kt` calculation logic.
  - `ui/navigation/` — Navigation graph/screen definitions.
  - `ui/screens/` — Compose screens (Home, Patient Input, Calculation Input, Review, Result, Explanation).
  - `ui/theme/` — Compose theme/color definitions.
  - `validation/` — Input validation.
  - `viewmodel/` — `CalculationViewModel`.
- `app/src/main/res/` — Android resources (strings, theme, launcher icons).
- `app/build/` — Build/intermediate outputs currently present in the repository.

## Notes

- Some local/build/IDE-generated files are currently tracked in this repository (including `.gradle/`, `build/`, `app/build/`, and `local.properties`). They were left as-is intentionally.
- No source files were moved, renamed, or deleted during this tidy pass.
