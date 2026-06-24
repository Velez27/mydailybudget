# My Daily Budget

A personal finance Android app built natively with **Kotlin** and **Jetpack Compose**. Track daily expenses and income, visualize spending patterns, manage budgets, and export PDF reports.

## Screenshots

> *Coming soon*

## Features

- **Transaction Tracking** — Register income and expenses with a single tap
- **Categorization** — 14 built-in categories + create your own with custom icons and colors
- **Calendar View** — Visual monthly calendar with transaction indicators per day
- **Statistics & Charts** — Donut chart (category breakdown), Line chart (spending trends), Budget comparison
- **Budget Management** — Set monthly budgets per category and track progress
- **PDF Reports** — Generate and share financial reports for any date range
- **Bilingual** — Full English and Spanish support (toggle in-app)
- **Dark/Light Theme** — System default, light, or dark mode
- **Offline First** — All data stored locally on device with Room database

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin 2.2.10 |
| UI | Jetpack Compose (Material 3) |
| Architecture | MVVM |
| Database | Room 2.8.4 |
| Preferences | DataStore |
| Charts | Canvas API (native) |
| PDF | PdfDocument (native) |
| Navigation | Navigation Compose |
| Build | Gradle Kotlin DSL + Version Catalogs |

**No third-party libraries** for charts, calendar, or PDF generation — everything is built with native Android APIs.

## Requirements

- Android Studio Quail 1 (2026.1.1) or later
- JDK 11+
- Android SDK 36
- Min SDK 26 (Android 8.0)

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/mydailybudget.git
   ```

2. Open in Android Studio

3. Sync Gradle and wait for dependencies to download

4. Run on a device or emulator:
   ```bash
   ./gradlew assembleDebug
   ```

## Project Structure

```
app/src/main/java/com/mydailybudget/
├── data/           # Room entities, DAOs, repositories, DataStore
├── domain/         # Domain models
├── ui/
│   ├── theme/      # Material 3 theming
│   ├── navigation/ # App navigation
│   ├── screens/    # Home, Calendar, Statistics, Export, Splash
│   └── components/ # Reusable UI (charts, bottom sheets, nav bar)
└── util/           # Currency formatting, icon mapping, PDF generation
```

## Architecture

The app follows **MVVM** (Model-View-ViewModel) architecture:

- **Model**: Room database with 3 tables (transactions, categories, budgets)
- **View**: Jetpack Compose screens and components
- **ViewModel**: AndroidViewModel instances managing UI state via StateFlow

Data flows reactively from Room → Repository → ViewModel → Compose UI.

## Currency

All amounts are displayed in **MXN (Mexican Peso)** format (`$1,000.00`). The currency format is independent of the language setting.

## License

This project is for personal use. All rights reserved.
