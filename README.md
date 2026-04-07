# MineSweeper

[中文说明](README.zh-CN.md)

An Android Minesweeper app built with Kotlin and Jetpack Compose. This project goes beyond a basic clone by combining classic grid-based gameplay with account-based progression, a coin economy, purchasable power-ups, local match history, multilingual UI, audio controls, and online leaderboards.

## Overview

MineSweeper is structured as a modern Android app with a clear separation between presentation, domain, and data layers. The core game loop is fully local and playable offline, while optional authenticated features use a remote API for login, progression sync, inventory sync, and leaderboard submissions.

The app supports:

- Classic Minesweeper gameplay with beginner, intermediate, and expert boards
- First-click-safe board generation
- Long-press flagging and auto-reveal behavior for empty zones
- Shield and Scanner power-ups
- Local Room-backed match history
- Account login and registration
- Daily check-in rewards and a coin economy
- Synced inventory and economy data for logged-in users
- Global leaderboard viewing and score submission
- English, Spanish, and Chinese UI strings
- Background music and sound effects with in-app toggles
- Responsive Compose layouts validated with screenshot tests

## Screenshots

### Game

![Game Screen](app/src/test/snapshots/images/GameScreen_PhonePortrait_BEGINNER.png)

### Settings

![Settings Screen](app/src/test/snapshots/images/SettingsScreen.png)

### Leaderboard

![Leaderboard Screen](app/src/test/snapshots/images/LeaderboardScreen.png)

## Gameplay Features

### Core rules

- `Beginner`: `9 x 9` board with `10` mines
- `Intermediate`: `16 x 16` board with `40` mines
- `Expert`: `30 x 16` board with `99` mines
- The first tapped cell is guaranteed not to be a mine
- Long press toggles flags on unrevealed cells
- Revealing an empty cell floods neighboring empty cells using breadth-first expansion
- The game ends in a win when all safe cells are revealed
- The game ends in a loss when a mine is revealed

### Power-ups

The in-game item system adds a light progression layer on top of standard Minesweeper:

- `Scanner` (`10` coins): safely reveals a cell or disarms a mine by flagging it
- `Shield` (`20` coins): prevents one mine-triggered loss and converts that mine interaction into a flagged cell

Using any item marks the current match as non-ranked, so item-assisted wins are not submitted to the global leaderboard.

### Progression and social features

- Daily check-ins reward coins and maintain a streak
- Coins can be spent in the store on power-ups
- Logged-in players sync coins and inventory with the backend
- Clean wins can be submitted to the leaderboard
- Guests can still play the full local game loop without an account

## User Flow

1. Launch the app and start immediately on the game screen
2. Play as a guest or open the settings menu to log in or register
3. Choose a difficulty and play a round
4. Review match history locally
5. Claim daily rewards and buy power-ups from the store
6. Submit leaderboard-eligible wins when logged in and not using items

## Tech Stack

- `Kotlin`
- `Jetpack Compose` + `Material 3`
- `Navigation Compose`
- `Hilt` for dependency injection
- `Room` for local match history
- `DataStore Preferences` for user/session/economy/inventory/audio settings
- `Retrofit` + `OkHttp` + `kotlinx.serialization` for network access
- `Media3` for background music and sound effects
- `JUnit`, `MockK`, `Truth`, `Turbine`, `Robolectric`
- `RoBorazzi` for Compose screenshot testing

## Architecture

The project follows a layered structure:

- `presentation`: Compose screens, navigation, UI state, and ViewModels
- `domain`: models, repository contracts, and use cases
- `data`: Room DAO/database, DataStore wrappers, Retrofit API, DTOs, and repository implementations
- `di`: Hilt modules for dependency wiring

### High-level flow

```text
Compose UI
  -> ViewModel
  -> Use Case
  -> Repository Interface
  -> Repository Implementation
  -> Local storage / Remote API
```

### Local persistence

- Match history is stored in Room as `game_records`
- Session state, language, coins, check-in streak, audio toggles, and inventory are stored with DataStore
- The app is designed to keep local gameplay responsive even if the network is unavailable

### Remote integration

The app talks to a hosted backend for:

- `POST /login`
- `POST /register`
- `GET /leaderboard`
- `POST /leaderboard`
- `GET /economy`
- `POST /economy`
- `GET /inventory`
- `POST /inventory`

Current base URL in source:

`https://minesweeperfastifyapi-production.up.railway.app/`

Backend repository:

[Minesweeper_Fastify_API](https://github.com/yeweijiehust/Minesweeper_Fastify_API)

## Project Structure

```text
MineSweeper/
├─ app/
│  ├─ src/main/java/com/example/minesweeper/
│  │  ├─ data/
│  │  ├─ di/
│  │  ├─ domain/
│  │  ├─ presentation/
│  │  ├─ ui/theme/
│  │  ├─ MainActivity.kt
│  │  ├─ MainViewModel.kt
│  │  └─ MinesweeperApplication.kt
│  ├─ src/main/res/
│  │  ├─ raw/                # music and sound effects
│  │  └─ values/
│  ├─ src/test/              # unit and screenshot tests
│  └─ src/androidTest/       # instrumentation and Compose UI tests
├─ gradle/
├─ build.gradle.kts
└─ settings.gradle.kts
```

## Notable Implementation Details

### Game logic

- Board generation is deferred until the first click so the initial move is safe
- Reveal propagation uses a queue-based flood-fill style expansion
- Game status is derived from board state instead of being manually tracked
- The expert board is reoriented in portrait mode so large layouts fit smaller screens more gracefully

### State management

- Each major feature has its own `ViewModel`
- UI is driven by `StateFlow` and Compose state collection
- Repositories expose reactive flows for coins, inventory, language, and current user

### Audio

- Background music starts when the activity resumes and pauses when it loses focus
- Sound effects are played for clicks, flags, wins, and explosions
- Users can independently toggle BGM and SFX in settings

## Testing

The project includes several layers of test coverage:

- Domain use case tests
- Repository tests
- ViewModel tests
- Room DAO instrumentation tests
- Compose UI interaction tests
- Snapshot-based UI regression tests with RoBorazzi

Useful commands:

```bash
./gradlew test
./gradlew connectedAndroidTest
```

On Windows:

```powershell
.\gradlew.bat test
.\gradlew.bat connectedAndroidTest
```

## Getting Started

### Prerequisites

- Android Studio with recent Android SDKs installed
- JDK `17`
- Android SDK matching the project configuration
- Internet access if you want to use authentication, synced economy data, or leaderboards

### Run locally

1. Clone the repository
2. Open the project in Android Studio
3. Let Gradle sync dependencies
4. Run the `app` configuration on an emulator or Android device

### Build configuration

- `minSdk`: `26`
- `targetSdk`: `36`
- Java/Kotlin target: `17`
- Compose is enabled in the app module

## Feature Summary by Screen

### Game screen

- Board rendering
- Timer, status, and flag counter
- Difficulty selector
- Restart action
- Power-up controls
- Game-over dialog

### Settings screen

- Login/logout entry point
- Language switching
- Audio toggles
- Daily check-in
- Navigation to help, store, history, and leaderboard

### Store screen

- Coin balance display
- Purchase flow for Scanner and Shield
- Inventory count display

### History screen

- Local record list
- Win/loss status
- Difficulty and time metadata
- Timestamped entries sorted by newest first

### Leaderboard screen

- Difficulty-based leaderboard filtering
- Remote loading/error states
- Ranked results sorted and displayed with timestamps

## Why This Project Is Interesting

This app is a nice example of how to take a familiar game and turn it into a fuller product experience. It combines deterministic game logic, local persistence, remote synchronization, responsive Compose UI, DI, and multiple testing strategies in a compact codebase that is approachable but still feature complete.
