# My Daily Budget

A personal finance Android app built natively with **Kotlin** and **Jetpack Compose**. Track daily expenses and income, visualize spending patterns, manage budgets, and export PDF reports.

## Screenshots

> *Coming soon*

## Features

- **Transaction Tracking** — Register income and expenses with a single tap, edit or delete via swipe or long-press
- **Categorization** — 10 built-in categories (8 expense, 2 income) + create your own with custom icons and colors; rename any category in place
- **Calendar View** — Visual monthly calendar with transaction indicators per day
- **Statistics & Charts** — Donut chart (category breakdown), Line chart (income vs. expense trends), Budget comparison with progress bars
- **Budget Management** — Set monthly budgets per expense category and track progress
- **PDF Reports** — Generate and share bank-statement-style financial reports for any date range, fully localized
- **Daily Reminders** — Configurable notification time and custom message to log expenses
- **Bilingual** — Full English and Spanish support (toggle in-app; category names are user data and unaffected by the toggle)
- **Dynamic Color & Themes** — Material You dynamic color on Android 12+, with System/Light/Dark theme modes
- **Polished Interactions** — Animated numbers and charts, staggered list entrances, swipe-to-delete with Undo, pull-to-refresh, press feedback on primary actions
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
│   ├── theme/      # Material 3 theming + dynamic color
│   ├── navigation/ # App navigation
│   ├── screens/    # Home, Calendar, Statistics, Export, Splash
│   └── components/ # Reusable UI (charts, bottom sheets, nav bar,
│                    # animated list items, press feedback)
└── util/           # Currency formatting, icon mapping, PDF generation,
                     # daily reminder scheduling
```

## Architecture

The app follows **MVVM** (Model-View-ViewModel) architecture:

- **Model**: Room database (v5) with 3 tables (transactions, categories, budgets)
- **View**: Jetpack Compose screens and components
- **ViewModel**: AndroidViewModel instances managing UI state via StateFlow

Data flows reactively from Room → Repository → ViewModel → Compose UI.

## Project Status

Core functionality (transactions, categories, calendar, statistics, budgets, PDF export,
daily reminders) is complete and running on a physical device. A visual/UX polish pass
(Material You dynamic color, swipe-to-delete with Undo, animated numbers and charts,
staggered list entrances, adaptive filter chips) has been merged into `main`.

Known follow-ups (not yet addressed): a technical-debt cleanup pass covering blocking
calls in the reminder receiver, destructive DB migration fallback, and a few leftover
debug logs.

## Currency

All amounts are displayed in **MXN (Mexican Peso)** format (`$1,000.00`). The currency format is independent of the language setting.

## License

This project is for personal use. All rights reserved.
