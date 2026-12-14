# SpendLog

## 1. Application name, purpose, and description

**SpendLog** is an Android personal finance app built with **Kotlin** and **Jetpack Compose**.

**Purpose:** track income and expenses by wallet (Cash / Card / Savings), set monthly category budgets, and view exchange rates against KZT — with offline support and role-based access.

**Description:** finance data lives in Room on device. Users sign up / sign in with Firebase Authentication. Exchange rates are loaded from a free REST API (Retrofit), cached in Room, refreshed on screen open or via **Refresh**, and synced daily in the background with WorkManager. A notification is shown after a successful background sync.

---

## 2. Implemented features

### Finance

- **Entries** — list, search, filter; add / edit / delete; undo after delete
- **New / edit entry** form — type, amount, note, category, account; validation
- **Overview** — month summary, 6-month history, category budgets (over-limit highlight)
- **Accounts** — Cash / Card / Savings; create / edit / delete with money rules
- **Entry detail** and **category history**
- Loading, empty, success, and error states; snackbar feedback

### Authentication & profile

- Firebase **sign-up**, **sign-in**, **logout**
- Session preserved across app restarts
- **Profile** shows remotely retrieved Firebase `email` and `uid`

### Roles

- **Guest** and **Authenticated** (see section 3)
- Restricted actions hidden in UI and blocked in ViewModels

### Network & cache

- Rates from `open.er-api.com` (base KZT) via Retrofit + Coroutines
- Cached in Room; UI observes rates through Flow
- Auto-refresh when opening Rates; manual **Refresh**
- Loading / error / **Retry** when cache is empty

### Offline, sync, background, notifications

- Full finance CRUD offline (Room)
- Offline access to previously fetched rates
- Room Migration 1→2 (`rates` table) without wiping finance data
- **WorkManager** (`RatesSyncWorker`): daily sync when network is available; `Result.retry()` on failure
- Notification channel + runtime `POST_NOTIFICATIONS` (Android 13+)
- Notification after successful background sync: _Exchange rates updated_

---

## 3. Guest and authenticated user functionality

| Capability                                | Guest                   | Authenticated         |
| ----------------------------------------- | ----------------------- | --------------------- |
| Browse Entries, Overview, Accounts, Rates | ✅                      | ✅                    |
| Profile                                   | Guest message + Sign in | Email + UID + Log out |
| Log entry / edit / delete / undo          | ❌                      | ✅                    |
| Manage accounts & budgets                 | ❌                      | ✅                    |

Guest sees browse-only UI (no Add / Log entry). Authenticated users get full CRUD. Auth errors are shown on the sign-in / sign-up screen.

---

## 4. Screenshots

### Auth

<p>
  <img src="screenshots/signIn.jpg" width="240" alt="Sign in" />
  <img src="screenshots/signUp.jpg" width="240" alt="Sign up" />
</p>

### Guest vs authenticated (Entries)

<p>
  <img src="screenshots/NoEntriesForQuest.jpg" width="240" alt="Entries as guest — no Log entry" />
  <img src="screenshots/EntryForAuthenticated.jpg" width="240" alt="Entries authenticated — Log entry available" />
</p>

### New entry & detail

<p>
  <img src="screenshots/newEntry.jpg" width="240" alt="New entry form" />
  <img src="screenshots/entryDetails.jpeg" width="240" alt="Entry detail" />
</p>

### Accounts

<p>
  <img src="screenshots/accountForQuest.jpg" width="240" alt="Accounts as guest — browse only" />
  <img src="screenshots/accounts.jpg" width="240" alt="Accounts authenticated" />
</p>

### Overview & category history

<p>
  <img src="screenshots/overview.jpg" width="240" alt="Overview" />
  <img src="screenshots/overviewOverConsumption.jpeg" width="240" alt="Overview over budget" />
  <img src="screenshots/categoryHistory.jpeg" width="240" alt="Category history" />
</p>

### Rates

<p>
  <img src="screenshots/Rates.jpg" width="240" alt="Exchange rates with Refresh" />
</p>

### Notification (after WorkManager rates sync)

<p>
  <img src="screenshots/notification.jpg" width="280" alt="SpendLog notification — Exchange rates updated" />
</p>

### Profile

<p>
  <img src="screenshots/ProfileAsGuest.jpg" width="240" alt="Profile as guest" />
  <img src="screenshots/Profile.jpg" width="240" alt="Profile authenticated" />
</p>

### Entries with data

<p>
  <img src="screenshots/spendlog.jpg" width="240" alt="Entries list" />
</p>

---

## 5. Offline functionality, network, notifications, and background tasks

### Network

- **Endpoint:** `GET https://open.er-api.com/v6/latest/KZT`
- **Stack:** Retrofit + Gson + Coroutines
- DTO `ExchangeRatesResponse` → Room `RateEntity` → domain `Rate`
- Currencies shown: USD, EUR, RUB, CNY, GBP, KGS, UZS
- Failure + empty cache → error + Retry; failure + cache → keep cached list

### Offline

- Accounts, transactions, budgets work without internet
- Last successful rates remain available offline from Room

### Notifications

- Channel: `rates_sync` (“Rates sync”)
- Trigger: successful `RatesSyncWorker` run
- Permission requested at runtime on Android 13+

### Background tasks

- Unique periodic work `rates_sync` (1 day)
- Constraint: `NetworkType.CONNECTED`
- Success → update Room → notification; failure → retry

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
UI (Compose)
  → ViewModels (StateFlow)
    → Repositories
      → Local: Room
      → Remote: Retrofit / Firebase Auth
WorkManager → RatesRepository.refresh() → Notification
```

- Manual DI: `SpendLogApplication` → `AppContainer` → `AppViewModelProvider`
- Network DTOs, database entities, and domain models are separated (`Mappers.kt`)

### Project structure

```
app/src/main/java/com/adina/spendlog/
├── MainActivity.kt
├── SpendLogApplication.kt
├── data/
│   ├── AppContainer.kt
│   ├── Mappers.kt
│   ├── auth/
│   ├── local/
│   ├── remote/
│   └── repository/
├── model/
├── work/RatesSyncWorker.kt
└── ui/
```

---

## 7. Installation and configuration

### Requirements

- Android Studio, JDK 17
- Emulator or device (API 26+)
- Internet for Firebase auth and first rates fetch

### Firebase

1. Firebase project with Android app package `com.adina.spendlog`
2. Enable **Authentication → Email/Password**
3. Keep `app/google-services.json` in the project

### Run

1. Open the project in Android Studio → Gradle Sync
2. Run `app`
3. Allow notifications when prompted (Android 13+)

```bash
gradlew.bat assembleDebug
gradlew.bat installDebug
```

### Quick demo flow

1. **Continue as guest** → Entries/Accounts without add actions
2. **Sign up / Sign in** → Log entry, manage accounts & budgets
3. Kill app → reopen → still signed in
4. **Rates** online → list + Refresh; airplane mode → cached rates remain
5. **Log out** → auth screen again
