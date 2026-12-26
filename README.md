# TDM-Insight

TDM-Insight is an Android application project (repository description: "Vancomycin Therapeutic Drug Monitoring Android App - CDE2313"). The in-app name is **TDM Insight** (`app/src/main/res/values/strings.xml`), and the Android package/namespace is `com.example.tdminsight`.

## Status

This repository contains an early/student project codebase (CDE2313 context per repository description). The repository is provided as-is.

## Related repository

This repository and [mohammedsaadabdalla-svg/MobileAppProject](https://github.com/mohammedsaadabdalla-svg/MobileAppProject) are related **vancomycin/TDM CDE2313 student-app** repositories, but they are **separate snapshots/codebases** (not a merged history).

- **MobileAppProject** is the more complete app snapshot (it includes additional `docs/` materials, a `screenshots/` folder, and an `ai/` module/log). Its default branch is `master`.
- **TDM-Insight** (this repository) is another snapshot of the same project line and currently tracks some local/build/IDE files as-is (for example `.gradle/`, `build/`, and `local.properties`).

*Documentation recommendation (non-destructive):* keep both repositories, but treat **MobileAppProject** as the fuller submission snapshot unless you decide otherwise. This README does not merge, delete, or replace either codebase.

## What this repository contains (evident from source)

- A native Android app module (`app/`) built with Kotlin and Jetpack Compose.
- A single-activity entry point (`MainActivity`) that sets up Compose navigation and a shared `CalculationViewModel`.
- Navigation/screens for a TDM-style workflow, including:
  - Home
  - Patient input
  - Calculation input
  - Review
  - Result
  - Explanation
- Data models for patient/calculation input and results (`app/src/main/java/com/example/tdminsight/data/model/`), including workflow types: `PRE` (Pre-Dose), `POST` (Post-Dose), and `PRE_POST` (Pre + Post).
- A `TDMCalculator` engine (`app/src/main/java/com/example/tdminsight/engine/TDMCalculator.kt`) that computes values such as creatinine clearance (CrCl), elimination rate constant (Ke), half-life, volume of distribution (Vd), clearance, Cmax/Cmin, and AUC24 based on the inputs provided in code.
- Basic input validation and Compose theme/UI components.

This README is intentionally limited to what is visible in the repository; it does not make clinical performance or treatment claims.

## Build / open notes

- Android Gradle project (Kotlin DSL): `build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`.
- Android config (from `app/build.gradle.kts`): `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, Java/Kotlin target 17, Compose enabled.
- Gradle wrapper files are present (`gradle/wrapper/`, `gradlew.bat`). (A Unix `gradlew` script is not present in the repository root.)
- Typical way to work with this project: open the repository in Android Studio and let it sync Gradle dependencies.

No build or clinical validation was performed as part of this tidy pass.

## Repository structure

- `app/` — Android application module (source, resources, manifest, module Gradle config)
- `gradle/` — Gradle wrapper files
- `build.gradle.kts`, `settings.gradle.kts`, `gradle.properties` — Gradle/project configuration
- `docs/README.md` — index of documentation in this repository
- `docs/STRUCTURE.md` — brief factual structure notes
- `.idea/`, `.gradle/`, `build/`, `local.properties` — IDE/Gradle/local files currently present in the repository (see note below)

## Note about tracked local/build files

This repository currently tracks some local/build/IDE-generated files and directories (including `.gradle/`, `build/` artifacts under `app/build/`, and `local.properties`) as they exist in the repository history/state. This tidy pass does **not** delete or untrack them.

A root `.gitignore` has been added for future hygiene, but it does not retroactively untrack files that are already tracked.

## License

Licensed under the Apache License, Version 2.0. See [LICENSE](LICENSE).
