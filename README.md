# WeatherApp

A native Android weather app written in Kotlin and Jetpack Compose.

It shows the current weather for your location: temperature, condition, the day's high and low, and details
such as feels-like temperature, humidity, wind, pressure, visibility and UV index. Units follow the device
locale, and the last downloaded weather stays available offline.

## Requirements

- Android Studio with Android SDK Platform 37.2 installed
- A device or emulator running Android 8.0 (API 26) or higher
- An [OpenWeatherMap](https://openweathermap.org/api) API key (the free plan is enough)

Gradle downloads a JDK 21 toolchain for the build automatically.

## Setup

Add your OpenWeatherMap key to `local.properties` in the project root. The file is not committed.

```properties
WEATHER_API_KEY=your_openweathermap_key
```

The build stops with an error if the key is missing.

## Building and checking

| Task | Command |
| --- | --- |
| Debug build | `./gradlew assembleDebug` |
| Release build (minified) | `./gradlew assembleRelease` |
| Formatting check / fix | `./gradlew spotlessCheck` / `./gradlew spotlessApply` |
| Static analysis | `./gradlew detekt` |
| Android Lint | `./gradlew lint` |
| JVM unit tests | `./gradlew testDebugUnitTest :core:model:test :core:domain:test` |
| Instrumented tests (device needed) | `./gradlew connectedDebugAndroidTest` |
| Screenshot tests | `./gradlew validateDebugScreenshotTest` |
| Update screenshot references | `./gradlew updateDebugScreenshotTest` |

Lint warnings fail the build and there are no lint baselines. Add `-PwarningsAsErrors=true` to also fail on
Kotlin compiler warnings.

## Architecture

The app follows the [Android architecture guidelines](https://developer.android.com/topic/architecture):
a UI layer with Compose and ViewModels, a domain layer with use cases, and an offline-first data layer
where the local database is the single source of truth.

| Module | Responsibility |
| --- | --- |
| `:app` | Application, activity and the Navigation 3 host |
| `:feature:home` | Weather for the device location, with saved cities as swipeable pages |
| `:feature:search` | City search with recent cities |
| `:feature:city` | A city's weather, and saving it |
| `:feature:settings` | Settings: saved cities, notifications, theme, units, about and open-source licenses |
| `:core:designsystem` | Theme (Material 3 Expressive, brand colors, Roboto Flex), icons, shared components |
| `:core:ui` | Compose helpers shared by features: unit formatting, condition icons and labels |
| `:core:domain` | Repository interfaces and use cases (pure Kotlin) |
| `:core:model` | Domain models, units and typed results (pure Kotlin) |
| `:core:data` | Repository implementations: offline-first weather, device location, chosen and locale-based units |
| `:core:network` | Ktor client for OpenWeatherMap and currentuvindex.com |
| `:core:notifications` | Weather notifications: channels, WorkManager workers and their scheduling |
| `:core:database` | Room cache of downloaded weather |
| `:core:datastore` | Saved cities and settings, stored as JSON and included in backups |
| `:core:testing` | Helpers shared by the unit tests |

Shared Gradle configuration lives in the convention plugins in `build-logic`, and every dependency version
is in `gradle/libs.versions.toml`.

## Tech stack

- Kotlin, Coroutines and Flow
- Jetpack Compose with Material 3 Expressive
- Navigation 3
- Hilt
- Ktor with kotlinx.serialization
- Room
- Fused Location Provider
- Tests: JUnit, Turbine, Compose UI tests and Compose Preview Screenshot Testing
- Code quality: Spotless with ktlint, Detekt with Compose rules, Android Lint
