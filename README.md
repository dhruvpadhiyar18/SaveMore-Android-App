# SaveMore

**A privacy-first, offline-only money discipline tool for Android, built with Modern Android Development best practices.**

SaveMore is a demonstration of a production-quality Android application built with a focus on clean architecture, user privacy, and a calm, non-judgmental user experience. The app helps users cultivate financial discipline by tracking income and expenses, setting savings goals, and providing clear, actionable insights into their spending habits—all without ever connecting to the internet.

## ✨ Key Features

- **100% Offline & Private**: All data lives and dies on the user's device. The app requires no internet permission.
- **Net Balance Tracking**: A clear, prominent display of your true financial position (`Total Income - Total Spending`).
- **Transaction Logging**: A frictionless interface for logging income and expenses with custom categories and notes.
- **Flexible Categories**: A default list of common categories with the ability for users to define their own via an "Other" option.
- **Goal-Oriented Savings**: Users can create savings goals and the app will automatically track progress as they log income.
- **Balance Reconciliation**: A non-judgmental tool that allows users to easily true-up their in-app balance with their real-world cash, ensuring the app remains a trusted source of truth.
- **Safe, Atomic Edits**: A robust system for editing past transactions. The app intelligently reverts old side-effects (like goal contributions) and applies new ones in a single, atomic operation to prevent data corruption.

## 🛠️ Technical Architecture

This project serves as a strong example of a modern, scalable Android architecture.

- **Language**: 100% **Kotlin**.
- **UI**: Fully built with **Jetpack Compose** and a custom **Material 3** theme.
- **Architecture**: A robust **MVVM (Model-View-ViewModel)** architecture that strictly follows the official [Android Guide to App Architecture](https://developer.android.com/topic/architecture).
    - **UI Layer (Compose)**: Composable screens that observe state from the ViewModel and are responsible only for displaying data and forwarding user events.
    - **ViewModel Layer**: Holds and processes UI-related state. It is the single source of truth for the UI.
    - **Repository Layer**: The business logic hub. It manages data from all sources and exposes it cleanly to the ViewModels. This is where crucial logic like atomic edits and balance calculations resides.
    - **Data Layer**: A completely separated persistence layer.
        - **Room Database**: For all relational data (transactions, goals).
        - **DataStore**: For simple key-value settings (e.g., notification preferences).
- **Data Integrity**: The architecture is built around a clean separation of data models (`data.model`) for the UI/domain and database entities (`data.local.entities`), with mappers to convert between them. This prevents database details from leaking into the business logic.
- **Concurrency**: **Kotlin Coroutines and Flow** are used exclusively for all asynchronous operations, ensuring a responsive, non-blocking UI.
- **Dependency Management**: A clean **Gradle Kotlin DSL** with a **Version Catalog (`libs.versions.toml`)** for maintainable and scalable dependency management.

## 🚀 Getting Started

1.  Clone this repository.
2.  Open the project in a recent version of Android Studio.
3.  Perform a Gradle Sync.
4.  Build and run the app.

