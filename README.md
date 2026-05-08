# AgentHub Android

Mobile dashboard to monitor and control Python agents / bots in real time.

![Screenshot](screenshots/AgentHub.jpg)

## Overview

AgentHub is a native Android app built with Kotlin and Jetpack Compose. It provides a dark-themed, production-ready dashboard for tracking agent KPIs, viewing agent lists, inspecting individual agent details, and managing settings.

## Features

- **Dashboard** – KPI cards + live agent list with status indicators
- **Agent Details** – Deep-dive into a single agent’s metrics and logs
- **Settings** – Configuration screen for app preferences
- **Splash / Login mock** – Branded entry flow (UI-ready for backend integration)
- **Dark shadcn/ui-inspired theme** – `#09090B` background, `#18181B` cards, subtle borders

## Tech Stack

| Layer | Libraries |
|-------|-----------|
| Language | Kotlin |
| UI Toolkit | Jetpack Compose (BOM 2024.02.00) |
| Design | Material3 + custom dark theme |
| Architecture | MVVM + ViewModel + StateFlow |
| Navigation | `androidx.navigation:navigation-compose:2.7.7` |
| Networking | Retrofit 2.9.0 + OkHttp Logging Interceptor |
| Serialization | Kotlinx Serialization JSON |
| Images | Coil Compose 2.5.0 |
| Icons | Material Icons Extended |
| Charts | MPAndroidChart |

## Requirements

- Android Studio Hedgehog or newer
- compileSdk 34
- minSdk 26
- Java 17

## Build

```bash
./gradlew assembleDebug
```

## Project Structure

```
app/src/main/java/com/cauaalves/agenthub/
├── presentation/
│   ├── navigation/      # NavHost & routes
│   ├── screens/         # Dashboard, Details, Settings, Splash
│   ├── theme/           # Colors, Typography, Theme
│   └── components/      # Reusable UI components
├── data/
│   ├── model/           # Data classes
│   ├── repository/      # Repository pattern
│   └── remote/          # API interface
└── MainActivity.kt
```

## Author

**Cauã Alves** – AI Solutions Developer | Kotlin · Jetpack Compose | Python · LLMs

- [LinkedIn](https://www.linkedin.com/in/cau%C3%A3-alves-0975a129b/)
- [Portfolio](https://cauadev-portfolio.vercel.app/)
- [Freelancer](https://www.freelancer.com/u/CauaAlves)
