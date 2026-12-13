# SpendLog

## 1. Application name, purpose, and description

**SpendLog** is an Android personal finance app built with **Kotlin** and **Jetpack Compose**.

**Purpose:** help the user track income and expenses by wallet (Cash / Card / Savings), set monthly category budgets, and check exchange rates against KZT — with offline access and role-based editing.

**Description:** the app stores finance data locally in Room, authenticates users with Firebase, loads live FX rates via Retrofit, caches rates in Room, syncs rates in the background with WorkManager, and notifies when a background sync succeeds.

---

## 2. Implemented features

### Finance

- **Entries** — list, search, filter by kind; add / edit / delete; undo after delete
- **Overview** — current month income/expense/net, 6-month history chart, category budgets with over-limit highlighting
- **Accounts** — Cash / Card / Savings wallets; create / edit / delete with money rules
- **Entry detail** & **category history** screens
- Input validation, loading / empty / success / error feedback (snackbars, form errors)

### Authentication & roles

- Firebase **sign-up**, **sign-in**, **logout**
- Session preserved across app restarts
- **Profile** with remotely retrieved Firebase `email` and `uid`
- **Guest** and **Authenticated** roles (see section 3)

### Network & cache

- Exchange rates from a free REST API (`open.er-api.com`, base KZT) via Retrofit + Coroutines
- Rates cached in Room; UI reads from Room via Flow
- Automatic refresh when opening Rates; manual **Refresh** button
- Loading, network error, and **Retry** handling

### Offline, sync, background

- Finance CRUD works fully offline (Room)
- Previously fetched rates remain available offline
- Room Migration 1→2 adds `rates` without wiping finance data
- **WorkManager** daily rates sync when network is connected; retries on failure
- Notification _Exchange rates updated_ after successful background sync
- Notification channel + runtime `POST_NOTIFICATIONS` (Android 13+)

---

## 3. Guest and authenticated user functionality

|                                                | Guest                   | Authenticated |
| ---------------------------------------------- | ----------------------- | ------------- |
| Browse Entries / Overview / Accounts / Rates   | ✅                      | ✅            |
| View Profile                                   | Guest message + Sign in | Email + UID   |
| Add / edit / delete entries, accounts, budgets | ❌                      | ✅            |
| Undo delete                                    | ❌                      | ✅            |
| Log out                                        | —                       | ✅            |

Restricted actions are hidden in the UI and blocked in ViewModels (`requireAuth` / `currentUser` check). Auth errors (wrong password, weak password, etc.) are shown on the auth screen.

---

## 4. Screenshots

### Auth

<p>
  <img src="screenshots/signIn.jpg" width="240" alt="Sign in" />
  <img src="screenshots/signUp.jpg" width="240" alt="Sign up" />
</p>

### Profile

<p>
  <img src="screenshots/Profile.jpg" width="240" alt="Profile (authenticated)" />
  <img src="screenshots/ProfileAsGuest.jpg" width="240" alt="Profile (guest)" />
</p>

### Rates

<p>
  <img src="screenshots/rates.jpg" width="240" alt="Exchange rates" />
</p>

### Entries

<p>
  <img src="screenshots/spendlog.jpg" width="240" alt="Entries" />
  <img src="screenshots/entryDetails.jpeg" width="240" alt="Entry detail" />
</p>

### Overview & category history

<p>
  <img src="screenshots/overview.jpg" width="240" alt="Overview" />
  <img src="screenshots/overviewOverConsumption.jpeg" width="240" alt="Overview over budget" />
  <img src="screenshots/categoryHistory.jpeg" width="240" alt="Category history" />
</p>

### Accounts

<p>
  <img src="screenshots/accounts.jpg" width="240" alt="Accounts" />
</p>

---

## 5. Offline, network, notifications, and background tasks

### Network integration

- **API:** `GET https://open.er-api.com/v6/latest/KZT`
- **Stack:** Retrofit + Gson + Coroutines
- Response DTO (`ExchangeRatesResponse`) → `RateEntity` (Room) → domain `Rate` for UI
- On failure with empty cache → error + Retry; with cache → keep showing cached rates

### Offline functionality

- **Finance:** accounts, transactions, budgets stored in Room; app usable without internet
- **Rates:** last successful fetch stored in Room; visible offline until a new refresh succeeds

### Notifications

- Channel id: `rates_sync` (“Rates sync”)
- Shown after a successful `RatesSyncWorker` run: title _SpendLog_, text _Exchange rates updated_
- `POST_NOTIFICATIONS` declared in the manifest and requested at runtime on API 33+

### Background tasks

- `RatesSyncWorker` (WorkManager): periodic (1 day), constraint `NetworkType.CONNECTED`
- On success → refresh rates into Room → show notification
- On failure → `Result.retry()`

---

## 6. Technologies and architecture

### Technologies

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- ViewModel, StateFlow, `collectAsStateWithLifecycle`, Coroutines, Flow
- Room (+ KSP, schema export, Migration 1→2)
- Retrofit, Gson
- Firebase Authentication
- WorkManager

### Architecture (MVVM + Repository)

```
UI (Compose screens)
  → ViewModels (StateFlow)
    → Repositories
      → Local: Room DAOs
      → Remote: Retrofit RatesApi / Firebase Auth
WorkManager → RatesRepository.refresh() → Notification
```

- Manual DI: `SpendLogApplication` → `AppContainer` → `AppViewModelProvider`
- Separation: network DTOs, Room entities, domain models (`Mappers.kt`)
- UI observes Room via Flow so lists update automatically after writes

### Project structure

```
app/src/main/java/com/adina/spendlog/
├── MainActivity.kt
├── SpendLogApplication.kt
├── data/
│   ├── AppContainer.kt
│   ├── Mappers.kt
│   ├── auth/
│   ├── local/          # Entities, DAOs, Database
│   ├── remote/         # RatesApi, DTOs
│   └── repository/
├── model/
├── work/RatesSyncWorker.kt
└── ui/                 # screens, auth, components, viewmodel, theme
```

---

## 7. Installation and configuration

### Requirements

- Android Studio (recent stable)
- JDK 17
- Emulator or device (API 26+)
- Internet for first rates fetch and Firebase auth

### Firebase

1. Firebase Console → project with Android app package `com.adina.spendlog`
2. Enable **Authentication → Email/Password**
3. Place `app/google-services.json` in the project (already included for this app)

### Run

1. Open the project folder in Android Studio
2. Gradle Sync
3. Run the `app` configuration
4. Allow notifications when prompted (Android 13+)

```bash
gradlew.bat assembleDebug
gradlew.bat installDebug
```

### Quick test checklist

1. Continue as guest → browse only (no Add/Edit/Delete)
2. Sign up / Sign in → Profile shows email + uid → CRUD works
3. Kill app → reopen → still signed in
4. Rates online → Refresh; airplane mode → cached rates still shown
5. Log out → auth screen again
