# SubWatch

SubWatch is an Android app that keeps all your recurring subscriptions in one place. You add Netflix, Spotify, ChatGPT or any plan you pay for, and the app shows what you spend every month, what renews next, where your money goes, and it reminds you a few days before you get charged.

Semester project for **Mobile Application Development**, BS Software Engineering, Section **7T**, Department of Software Engineering, The University of Lahore.
Instructor: **Muhammad Arslan**

| Team member | SAP ID |
|---|---|
| Muhammad Ibrahim | 70146002 |
| Syed Zaman Abbas | 70145163 |

Repository: https://github.com/zamin-naqvi/MAD-SubWatch-7T

---

## Screenshots

| Splash | Onboarding | Login | Sign up |
|---|---|---|---|
| ![](docs/screens/01_splash.webp) | ![](docs/screens/02_onboarding_1.webp) | ![](docs/screens/05_login.webp) | ![](docs/screens/06_signup.webp) |

| Home | Subscriptions | Wallet view | Details |
|---|---|---|---|
| ![](docs/screens/07_home.webp) | ![](docs/screens/09_subscriptions.webp) | ![](docs/screens/10_wallet.webp) | ![](docs/screens/11_detail.webp) |

| Add | Edit | Delete confirm | Analytics |
|---|---|---|---|
| ![](docs/screens/12_add.webp) | ![](docs/screens/13_edit.webp) | ![](docs/screens/15_delete_dialog.webp) | ![](docs/screens/16_analytics.webp) |

| Settings | Activity history | Renewing soon | More options |
|---|---|---|---|
| ![](docs/screens/17_settings.webp) | ![](docs/screens/18_activity.webp) | ![](docs/screens/08_notifications.webp) | ![](docs/screens/14_more_sheet.webp) |

---

## Main features

- Animated splash screen (the logo falls in and a wave slides up), three page onboarding, sign up and login with Firebase Authentication, forgot password, logout.
- Home dashboard: monthly total, active plans, upcoming renewals, 12 month spending chart, smart saving tip.
- Full CRUD on subscriptions stored in Cloud Firestore: add, view list, view details, edit, delete with a confirmation dialog.
- 24 popular services with real logos (Netflix, Spotify, YouTube, ChatGPT, Notion and more) that fill the form in one tap.
- Pause and resume plans, list view or wallet card view, search, sort, and All / Active / Paused filter run as a Firestore query.
- Analytics: spending line chart, yearly projection, category donut chart and category breakdown rings.
- Settings saved in SharedPreferences and Firestore: currency, monthly budget, reminders, reminder days.
- Activity history (every add, edit, pause and delete) and feedback saved in Firebase Realtime Database.
- Renewal reminder notifications with WorkManager.
- Toast after every operation, validation errors on every form, and a message when a list is empty.

---

## Lab coverage (Lab 1 to Lab 12)

| Lab | Lab manual topic | Where it is used in SubWatch |
|---|---|---|
| Lab 1, 2 | Theory and Concepts of Java | Model classes `Subscription`, `UserProfile` and `ActivityLog.Entry` with constructors, getters and setters. `ArrayList` and `HashMap` in `SubscriptionRepository` and `Insights`. Exception handling (try-catch) around every Firestore and Realtime Database call. A background `Thread` and lambda expressions in `SplashActivity`. |
| Lab 3 | Setup Android Studio & First Android App | Standard project structure, XML layouts with `TextView`, `EditText` and `Button`, `findViewById()` and `setOnClickListener()` in `SplashActivity` and `ActivityLogActivity`, Toast messages after every action. |
| Lab 4 | ImageView, Intent, Activity Lifecycle & Wave UI | `ImageView` with local images (Galaxy S25 mockups on onboarding) and an online profile picture loaded with **Glide**. Intent navigation with back navigation. Lifecycle: `onResume()` in `SettingsFragment` reloads the user, `onDestroy()` removes listeners. Wave UI: `wave_bottom` at the bottom of the splash screen. |
| Lab 5 | Splash Screen, App Icon, Intent Data, SignUp & SignIn | Splash screen with animation and a `Thread` that opens the next screen. Custom `ic_launcher` icon. SignUp and SignIn screens with validation. Intent data sent with `putExtra()` and read with `getStringExtra()`. |
| Lab 6 | Bottom Navigation Bar & Fragments | `BottomNavigationView` with vector icons (`bottom_nav_menu.xml`, `nav_color_selector.xml`) in `MainActivity`, loading `HomeFragment`, `SubscriptionsFragment`, `AnalyticsFragment` and `SettingsFragment` with the `FragmentManager`. |
| Lab 7 | RecyclerView, ListView & ScrollView | RecyclerView with model, Adapter and ViewHolder (`SubscriptionAdapter`, `UpcomingAdapter`), item clicks and `MaterialCardView` items. ListView with an `ArrayAdapter` in Activity history. ScrollView (`NestedScrollView`) on the long forms and the detail screen. |
| Lab 8 | Intent Data Passing & SharedPreferences | The selected subscription id and name are passed to `DetailActivity` and `EditActivity` with an Intent. The `Prefs` class saves the login session data (onboarding seen, last email) and user settings (currency, budget, reminders, list view) in SharedPreferences. |
| Lab 9 | Firebase Realtime Database | Firebase connected with Gradle, `google-services.json` and the INTERNET permission. `ActivityLog` writes every add, edit, pause and delete to `activity/{uid}` and feedback to `feedback/{uid}`. `ActivityLogActivity` reads it with a `ValueEventListener`. |
| Lab 10 | Firebase Firestore: Setup, Integration & Data Management | Data from the `EditText` fields is saved to Firestore, read back and shown. Live updates with `addSnapshotListener()` in `SubscriptionRepository`. Firestore security rules in `firestore.rules`. |
| Lab 11 | Firebase Authentication: Setup, Register & Login | Register and login with email and password, input validation before the Firebase call, auth state check when the app starts, logout, reset password, user profile stored in Firestore `users/{uid}`. |
| Lab 12 | Firebase Firestore CRUD Operations | Create, read, update and delete on `users/{uid}/subscriptions`. AlertDialog before every delete. Queries and filters: `whereEqualTo("active", ...)` for the Active and Paused tabs, `orderBy("createdAt")`, plus search and sort. |

---

## Database design

**Cloud Firestore**

- `users/{uid}`: name, email, currency, budget, reminders, defaultRemindDays, createdAt
- `users/{uid}/subscriptions/{id}`: name, plan, price, cycle, startDate, category, color, preset, payment, cardLast4, notes, active, remind, remindDays, createdAt, updatedAt

**Realtime Database**

- `activity/{uid}/{pushId}`: action, name, amount, time
- `feedback/{uid}/{pushId}`: text, email, time

**SharedPreferences** (`subwatch_prefs`): onboarding_seen, last_email, currency, budget, reminders, remind_days, wallet_view

Security rules: `firestore.rules` and `database.rules.json` (each user can only read and write their own data).

---

## Tools and technologies

- Android Studio, Java, XML layouts, Material Components
- Firebase Authentication, Cloud Firestore, Firebase Realtime Database
- Glide (online images), WorkManager (reminders), BlurView (glass blur), AndroidX SplashScreen
- Phosphor icons, Simple Icons brand logos, Urbanist font
- Git and GitHub

Min SDK 28 (Android 9), target SDK 37.

---

## How to run

1. Install Android Studio (latest) and clone this repository.
2. Open the project folder in Android Studio and wait for Gradle sync to finish.
3. `app/google-services.json` is already included, so the app connects to our Firebase project.
4. Run the `app` configuration on an emulator or a phone with Android 9 or newer.
5. Create an account, or log in with the demo account `zaman.demo@subwatch.app` / `Demo@1234`.
6. On a new account, tap **Load demo data** on Home to fill every screen with sample subscriptions.

---

## Project structure

```
app/src/main/java/com/subwatch/app
  data/       Subscription, UserProfile, Category, Presets, SubscriptionRepository, Insights, Money, Prefs, ActivityLog
  ui/         SplashActivity, InputSheet, OptionSheet, NotificationsSheet, SubBinder
  ui/auth/    OnboardingActivity, LoginActivity, SignupActivity, AuthBase
  ui/main/    MainActivity, HomeFragment, SubscriptionsFragment, AnalyticsFragment, SettingsFragment
  ui/detail/  DetailActivity
  ui/edit/    EditActivity
  ui/activity ActivityLogActivity
  ui/adapter/ SubscriptionAdapter, UpcomingAdapter
  ui/view/    charts, LogoView, SegmentedTabs, EdgeBlurLayout
  work/       ReminderWorker
docs/         diagrams (draw.io files and PNG) and screenshots
```

---

## Credits

- Galaxy S25 device render: Wikimedia Commons, "Galaxy S25 Black (front).png", CC BY-SA 4.0.
- Brand logos: Simple Icons (CC0). Interface icons: Phosphor Icons (MIT).
- Blur: BlurView by Dimezis (Apache 2.0).
