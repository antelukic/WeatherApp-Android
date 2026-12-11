# WeatherApp

A native Android weather app written in Kotlin and Jetpack Compose. It shows the weather where you are and in
the cities you save, with a 24-hour and next-days forecast, weather notifications and a home screen widget.

<p align="center">
  <img src="docs/screenshots/01-home.png" alt="Home screen with the current weather in Zagreb" width="360">
</p>

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/02-forecast.png" alt="Next 24 hours, next days and details" width="180"><br><sub>Forecast</sub></td>
    <td align="center"><img src="docs/screenshots/03-search.png" alt="City search results for Barcelona" width="180"><br><sub>City search</sub></td>
    <td align="center"><img src="docs/screenshots/04-city.png" alt="Barcelona's weather page" width="180"><br><sub>City page</sub></td>
    <td align="center"><img src="docs/screenshots/05-saved.png" alt="A saved city's page on home" width="180"><br><sub>Saved cities</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/06-settings.png" alt="Settings with notifications and units" width="180"><br><sub>Settings</sub></td>
    <td align="center"><img src="docs/screenshots/07-dark.png" alt="The app in its dark theme" width="180"><br><sub>Dark theme</sub></td>
    <td align="center"><img src="docs/screenshots/08-widget.png" alt="The weather widget on the home screen" width="180"><br><sub>Widget</sub></td>
    <td></td>
  </tr>
</table>

## Features

- **Weather where you are.** The current temperature and condition on an animated card, the day's high and low,
  and details: feels like, humidity, wind, pressure, visibility and UV index.
- **Forecast.** The next 24 hours in 3-hour steps with the chance of rain, and the next four full days.
- **City search.** Results appear as you type, and the last five cities you opened are kept as recents.
- **Saved cities.** Save up to 10 cities from a city's page. They follow your location as swipeable pages on
  home, and can be reordered (drag, or "Move up" / "Move down" with a screen reader) and removed with undo.
- **Notifications**, all off until you turn them on:
  - *Morning summary* at a time you choose, with the day's range and chance of rain.
  - *Rain soon*, when rain or snow is likely in the next few hours. Quiet at night.
  - *Severe weather*: thunderstorms, heavy rain or snow, and strong wind in the next 12 hours.
- **Home screen widget.** One resizable widget (2×2, 4×2, 4×3 and up) for your location, refreshed every
  30 minutes and whenever the app loads new weather.
- **Units.** Temperature, wind speed, distance and pressure, each following the device or chosen on its own
  (°C/°F; km/h, mph, m/s, knots; km, mi; hPa, inHg, mmHg).
- **Theme.** System, light or dark.
- **Languages.** English, Croatian, German, Spanish, Italian and French, including place names. On Android 13+
  the app's language can be set on its own in system settings.
- **Works offline.** The last downloaded weather stays available without a connection.
- **About.** Data credits for OpenWeatherMap and currentuvindex.com, and the open-source licenses.

## Contents

- [Technology and architecture](#technology-and-architecture)
  - [Overview](#overview)
  - [Modules](#modules)
  - [Layers and data flow](#layers-and-data-flow)
  - [How the features work](#how-the-features-work)
  - [Technologies](#technologies)
  - [Build setup](#build-setup)
  - [Testing and code quality](#testing-and-code-quality)
  - [Performance](#performance)
- [Getting started](#getting-started)
  - [Requirements](#requirements)
  - [Setup](#setup)
  - [Building and checking](#building-and-checking)
  - [Release builds](#release-builds)

## Technology and architecture

### Overview

The app follows the [Android architecture guidelines](https://developer.android.com/topic/architecture):

- a **UI layer** of Compose screens, each driven by a ViewModel that exposes one immutable UI state;
- a **domain layer** of use cases and repository interfaces in pure Kotlin;
- an **offline-first data layer**, where the local database is the single source of truth and the network only
  refreshes it.

The code is split into feature and core modules in the style of
[Now in Android](https://github.com/android/nowinandroid). Features meet in `:app`, which owns navigation. The
one exception is `:feature:home`, which shows each saved city with `:feature:city`'s page and ViewModel.

```mermaid
graph TD
    app[":app"] --> home[":feature:home"]
    app --> search[":feature:search"]
    app --> city[":feature:city"]
    app --> settings[":feature:settings"]
    app --> widget[":feature:widget"]
    app --> notifications[":core:notifications"]
    home --> city
    settings --> notifications
    home & search & city & settings & widget & notifications --> ui[":core:ui"]
    ui --> designsystem[":core:designsystem"]
    home & search & city & settings & widget & notifications --> domain[":core:domain"]
    domain --> model[":core:model"]
    app --> data[":core:data"]
    data --> domain
    data --> network[":core:network"]
    data --> database[":core:database"]
    data --> datastore[":core:datastore"]
```

### Modules

| Module | Responsibility |
| --- | --- |
| `:app` | Application, the single activity, the Navigation 3 host and screen transitions, the theme choice |
| `:feature:home` | Your location's weather, with saved cities as pages; the collapsing header with search and settings |
| `:feature:search` | City search as you type, and recent cities |
| `:feature:city` | A city's weather with a collapsing top bar, and saving it |
| `:feature:settings` | Saved cities, notifications, theme, units, about and open-source licenses |
| `:feature:widget` | The Glance home screen widget and its periodic refresh |
| `:core:designsystem` | Material 3 Expressive theme, colors, Roboto Flex typography, dimension tokens, icons, shared components |
| `:core:ui` | Compose pieces shared by features: the weather content, the animated weather card, unit formatting, condition icons and labels |
| `:core:domain` | Repository interfaces and use cases (pure Kotlin) |
| `:core:model` | Domain models, units and typed results (pure Kotlin) |
| `:core:data` | Repository implementations: offline-first weather, location, cities, units, theme and notification state |
| `:core:network` | Ktor client for OpenWeatherMap and currentuvindex.com |
| `:core:database` | Room: the cache of downloaded weather and forecasts, and recent cities |
| `:core:datastore` | DataStore: saved cities, settings, the last known position and notification history |
| `:core:notifications` | Notification channels, WorkManager workers and their scheduling |
| `:core:common` | Coroutine dispatchers and the application scope, provided by Hilt |
| `:core:testing` | Test rules and fakes shared by the unit tests |
| `:baselineprofile` | Generates the baseline profile and runs the startup benchmark |

### Layers and data flow

**UI.** Each screen has a ViewModel exposing a `StateFlow` of an immutable UI state (for the weather screens, a
sealed loading / content / error state) and taking the user's events. Screens collect state with `collectAsStateWithLifecycle` and stay
stateless below the route, so they can be previewed and screenshot-tested.

**Domain.** Use cases wrap one repository call each (`ObserveWeatherUseCase`, `RefreshWeatherUseCase`,
`ToggleSavedCityUseCase`, …), so ViewModels depend only on small, testable pieces. Errors are typed results
rather than exceptions.

**Data.** Weather is offline-first:

1. The UI observes the Room cache for a place.
2. A refresh downloads the current weather, forecast, UV index and place name in parallel, and writes them to
   Room. The UI updates from the cache.
3. Weather younger than 10 minutes, in the app's current language, isn't downloaded again. Rows older than
   24 hours are deleted on the next successful refresh.
4. Without a connection the last cached weather stays on screen, with its update time.

Settings and saved cities live in DataStore as JSON (kotlinx.serialization), and recent cities in Room. Saved cities, units and
theme are included in Android backups and device transfer; the weather cache and the last known position
aren't.

### How the features work

- **Location.** Fused Location Provider with approximate location only (`ACCESS_COARSE_LOCATION`), falling
  back to a position from the last hour. Place names come from OpenWeatherMap's reverse geocoding in the app's
  language.
- **Home.** A `HorizontalPager` of your location plus saved cities, each page with its own ViewModel. The
  header collapses with the list and snaps fully open or closed; the page dot slides with the swipe.
- **Navigation.** Navigation 3 with typed keys. Every screen slides in with a parallax effect, the back gesture
  follows the finger (predictive back), and a search result's name is a shared element into the city page.
- **Notifications.** WorkManager runs a weather check every 3 hours and the morning summary at the chosen time,
  for the last position the app saw while open (no background location). Rain and severe weather are derived
  from the forecast's condition codes, chance of precipitation and gusts, and each event is announced once.
  Channel names are renamed as soon as the app's language changes.
- **Widget.** Built with Glance. It reads the same cache as the app, refreshes every 30 minutes through
  WorkManager, and adapts its layout to its size.
- **Languages.** Per-app language via a generated locale config, with translations for all user-facing text.
- **Accessibility.** Content descriptions, custom actions for reordering, touch targets and contrast checked by
  the Accessibility Test Framework in UI tests.

### Technologies

| Area | Libraries |
| --- | --- |
| Language | Kotlin 2.4, Coroutines and Flow, kotlinx.serialization, kotlinx.collections.immutable |
| UI | Jetpack Compose (BOM 2026.12), Material 3 Expressive, Navigation 3, Lifecycle |
| Dependency injection | Hilt, with assisted injection for per-city ViewModels and Hilt workers |
| Networking | Ktor client (OkHttp engine) with content negotiation and logging |
| Storage | Room (with exported schemas and auto migrations), DataStore |
| Background work | WorkManager |
| Widget | Jetpack Glance |
| Location | Google Play services Fused Location Provider |
| Licenses | AboutLibraries (Gradle plugin and core library, own Compose UI) |
| Performance | Baseline Profiles, Macrobenchmark, R8 with resource shrinking |
| Distribution | Firebase App Distribution |

Weather data comes from the [OpenWeatherMap](https://openweathermap.org/api) free API (current weather,
5-day / 3-hour forecast, direct and reverse geocoding) and the UV index from
[currentuvindex.com](https://currentuvindex.com).

Android 8.0 (API 26) and up is supported; the app targets API 36 and compiles against API 37.

### Build setup

- Shared Gradle configuration lives in convention plugins in `build-logic` (application, library, feature,
  Compose, Hilt, Room, Detekt, JVM library and test modules).
- Every dependency version is in the version catalog, `gradle/libs.versions.toml`.
- Type-safe project accessors and a Gradle JDK 21 toolchain.

### Testing and code quality

- **Unit tests** (JUnit, MockK, Turbine, coroutines test) for use cases, repositories, mappers, ViewModels and
  notification rules.
- **Instrumented tests** for Room (DAOs and migrations), DataStore, workers and their scheduling, the widget,
  and Compose UI tests with accessibility checks.
- **Screenshot tests** with Compose Preview Screenshot Testing.
- **Static analysis**: Spotless with ktlint and Compose rules, Detekt with Compose rules, and Android Lint with
  warnings as errors and no baselines.

### Performance

- A baseline profile generated from a startup and scrolling journey, with dex layout optimization.
- A startup macrobenchmark in `:baselineprofile`.
- Scroll-driven UI (the collapsing headers, the pager dot) reads its state in the layout and draw phases, so
  scrolling doesn't recompose.

## Getting started

### Requirements

- Android Studio with Android SDK Platform 37.2 installed
- A device or emulator running Android 8.0 (API 26) or higher
- An [OpenWeatherMap](https://openweathermap.org/api) API key (the free plan is enough)

Gradle downloads the JDK 21 toolchain automatically.

### Setup

Add your OpenWeatherMap key to `local.properties` in the project root. The file isn't committed.

```properties
WEATHER_API_KEY=your_openweathermap_key
```

The build stops with an error if the key is missing.

### Building and checking

| Task | Command |
| --- | --- |
| Debug build | `./gradlew assembleDebug` |
| Release build (minified) | `./gradlew assembleRelease` |
| Formatting check / fix | `./gradlew spotlessCheck` / `./gradlew spotlessApply` |
| Static analysis | `./gradlew detekt` |
| Android Lint | `./gradlew lint` |
| JVM unit tests | `./gradlew test` |
| Instrumented tests (device needed) | `./gradlew connectedDebugAndroidTest` |
| Screenshot tests | `./gradlew validateDebugScreenshotTest` |
| Update screenshot references | `./gradlew updateDebugScreenshotTest` |
| Baseline profile (device needed) | `./gradlew :app:generateReleaseBaselineProfile` |

Add `-PwarningsAsErrors=true` to also fail on Kotlin compiler warnings.

### Release builds

Release builds are signed with the key described in `keystore.properties` in the project root (`storeFile`,
`storePassword`, `keyAlias`, `keyPassword`), which isn't committed. Without it, release builds are unsigned.

To send a build to testers through Firebase App Distribution, add `FIREBASE_APP_ID` to `local.properties`,
raise `versionCode` in `app/build.gradle.kts`, update `firebase/release-notes.txt`, and run:

```bash
./gradlew distributeRelease
```
