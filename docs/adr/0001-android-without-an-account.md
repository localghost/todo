# ADR 1: The Android app works without an account

- **Date:** 2026-12-26. Last change: 2026-12-26.
- **Status:** accepted
- **Issue:** [#21](https://github.com/localghost/todo/issues/21)
- **Design:** [2026-12-26-android-local-mode-design.md](../superpowers/specs/2026-12-26-android-local-mode-design.md)

## Context

Some users do not want to give their data to the administrator of the server. Their lists can be
sensitive or personal. They want the list only on their phone, offline, with no risk of a later
sync.

The owner uses the app with an account, on the phone and on the web. This must stay possible.

## Decisions

"Owner" means that the owner decided it. "Proposed" means that Claude proposed it and the owner
approved it with the design or the plan.

### 1. One app with two modes (owner)

The app has an account mode and a local mode.

- **Not chosen:** a separate app without the internet permission. Android itself would then block
  the network, and users could check that.
- **Why:** a second store page and a second upload for each release are too much work for now.
- **Result:** the app keeps the internet permission, so users must trust the app in local mode.
  Decision 6 makes a mistake less likely.

### 2. The app says clearly what local mode means (owner)

The app says that it makes no internet connection and that the data stays on the phone.

### 3. The start screen promotes the use without an account (owner)

The start screen is option E3: "Use without an account" is the main button, and "Log in or sign
up" is the second button. The log-in form is on a second screen. The owner expects that more users
want to use the app without an account.

- **Not chosen:** E1, a second button under "Log in". It kept the log-in as the main way.
- **Not chosen:** E2, two equal cards. It does not promote the use without an account.
- The drawings are on page "17 · Android app" of the design canvas.

### 4. A local list never goes to an account (proposed)

The app has no function to move or copy a local list to an account. Such a function would bring
back the risk that these users want to avoid.

### 5. No export and no backup for now (proposed)

If the user uninstalls the app or loses the phone, the list is gone. The app says this before the
start. Export is issue #2.

### 6. Two protections against network use (proposed)

- The local store has no network client.
- The shared network client refuses every request in local mode. A later mistake in the code then
  still cannot send data.

Links such as the privacy policy open in the browser, and only after a tap.

### 7. The list is one JSON file, and the rules are in Kotlin (owner)

The list is in memory. Each change goes to the file first and then to the memory.

- **Not chosen:** SQLite with Room. It is better for very large lists, but it adds a library,
  database migrations and harder tests.
- **Not chosen:** the server's Go code on the phone. The app would be much larger.
- **Result:** the same rules are now in Go (`internal/todo`) and in Kotlin
  (`data/LocalRules.kt`). A change of a rule needs both. The Kotlin tests use the cases of the Go
  tests.
- **Look at this again if** lists grow far above 5,000 items. The storage is behind the interface
  `TodoSource`, so the screens would not change.

### 8. When the user leaves local mode, the list stays on the phone (proposed)

Its reminders stop. If the user comes back, the list and the reminders return. To delete the list,
the user deletes the items or uninstalls the app.

### 9. A damaged file is kept (proposed)

If the app cannot read the file, it renames it, starts an empty list and tells the user.
