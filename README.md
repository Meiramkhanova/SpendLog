# SpendLog — End-term (Kotlin + Jetpack Compose)

Personal expense & income tracker with **Firebase Authentication**, **Guest / Authenticated roles**, **Retrofit + Room offline cache** for exchange rates, **WorkManager** background sync, and **notifications**.

## Purpose

Keep a money diary on device: wallets, transactions, budgets, and KZT exchange rates — with offline access to cached rates and role-based editing.

## Features

### Core finance (midterm +)
1. **Entries** — search / filter; add, edit, delete; undo on delete (authenticated).
2. **Overview** — month summary, 6-month history, category budgets.
3. **Accounts** — Cash / Card / Savings; CRUD with money rules.
4. **Room** — accounts, transactions, budgets; UI via `Flow`.

### End-term
5. **Auth (Firebase)** — sign-up, sign-in, logout; session survives restart.
6. **Roles**
   - **Guest** — browse Entries / Overview / Accounts / Rates (read-only); no add/edit/delete.
   - **Authenticated** — full CRUD.
7. **Profile** — remote Firebase `email` + `uid`; logout or sign-in from guest.
8. **Rates (Retrofit)** — live FX vs KZT; cached in Room; Refresh; offline shows last cache.
9. **Migration** — Room DB v1 → v2 adds `rates` table without wiping finance data.
10. **WorkManager** — daily rates sync when network is available (`RatesSyncWorker`).
11. **Notifications** — channel `rates_sync`; `POST_NOTIFICATIONS` requested on Android 13+.

## How to test roles

1. **Continue as guest** → open Accounts / Overview → no Add/Edit/Delete.
2. Profile → **Sign in** / create account.
3. Full CRUD works; Profile shows email + uid.
4. Kill app → reopen → still signed in.
5. **Log out** → auth screen again.

## How to test rates + offline

1. Open **Rates** with internet → list appears; tap **Refresh**.
2. Enable airplane mode → reopen Rates → previous rates still shown.
3. (Optional) After a successful background sync you may see notification *Exchange rates updated* (daily; needs notification permission).

## Firebase setup

1. Firebase project with Android app `com.adina.spendlog`.
2. `app/google-services.json` present.
3. Authentication → Email/Password enabled.

## Architecture

```
UI (Compose)
  → ViewModels (StateFlow, collectAsStateWithLifecycle)
    → Repositories
      → Room (local)  |  Retrofit / Firebase (remote)
WorkManager → RatesRepository.refresh() → Notification
```

- **MVVM + Repository**; manual DI: `SpendLogApplication` → `AppContainer` → ViewModel factory.
- Network DTO (`ExchangeRatesResponse`) → `RateEntity` → domain `Rate`.
- Finance: Entity ↔ domain via `Mappers.kt`.

## Screens

| Route | Screen |
|---|---|
| auth | Sign in / Sign up / Continue as guest |
| `transactions` | Entries |
| `overview` | Overview + budgets |
| `accounts` | Wallets |
| `rates` | Exchange rates (cached) |
| `profile` | User info / guest CTA |
| `transaction/{id}` | Detail |
| `transaction_form` | New / edit entry |
| `category/{category}` | Category history |

## Tech stack

- Kotlin, Jetpack Compose, Material 3, Navigation
- ViewModel, StateFlow, Coroutines, Flow
- Room + KSP (schema export + Migration 1→2)
- Retrofit + Gson
- Firebase Auth
- WorkManager
- Gradle / AGP — see project files; JDK 17

## How to run

1. Open folder in **Android Studio** → Gradle Sync.
2. Emulator or device → Run `app`.
3. Allow notifications when prompted (Android 13+).

```bash
gradlew.bat assembleDebug
gradlew.bat installDebug
```

## Project structure

```
app/src/main/java/com/adina/spendlog/
├── MainActivity.kt
├── SpendLogApplication.kt
├── data/
│   ├── AppContainer.kt
│   ├── Mappers.kt
│   ├── auth/AuthRepository.kt
│   ├── local/ (Entities, Daos, SpendLogDatabase)
│   ├── remote/ (RatesApi, DTOs)
│   └── repository/ (Finance, Rates)
├── model/
├── work/RatesSyncWorker.kt
└── ui/ (screens, auth, components, viewmodel, theme)
```

## Screenshots

See `screenshots/` for midterm UI captures (budgets, entries, overview, accounts).
