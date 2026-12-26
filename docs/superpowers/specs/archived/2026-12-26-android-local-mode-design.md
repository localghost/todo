# Design: use the Android app without an account (issue #21)

## User stories

1. As a person with private lists, I want to use the app without an account, so that nobody else gets
   my data.
2. As a person who is often offline, I want the list and the reminders to work without a connection, so
   that I can always use them.
3. As a user with an account, I want the app to work as before, so that I see the same list on the
   phone and on the web.

## Context

Some users do not want to keep sensitive or personal lists on someone else's server. They want the
list only on their phone, fully offline, with no risk of a later sync.

The Android app gets a second mode for them: **local mode**. The account mode stays as it is,
because it is how the owner uses the app on the phone and on the web.

**Success:** a new user installs the app, chooses local mode and uses the whole app with no
network. The app says clearly that it makes no internet connection and that the data stays on the
phone.

**Failure, even if all else works:** the app sends a request in local mode, or a local list
reaches a server.

## Decisions

The reasons and the options not chosen are in `docs/adr/0001-android-without-an-account.md`.

Decided by the owner:

- One app with two modes. A separate app without the internet permission is too much release work for now.
- Clear text about no connection and data on the phone.
- Storage is approach A below.

Proposed by Claude, approved with this design:

1. No move or copy of a local list to an account.
2. No export or backup. The app says that the list is lost with the phone or after an uninstall.
3. When the user leaves local mode, the list stays on the phone and its reminders stop. If the
   user comes back, both return.
4. Links such as the privacy policy still open in the browser, only after a tap.

Not included: search, repeat and notes. The Android app does not have them yet (#10, #11).

## Approaches

| | Good | Bad |
|---|---|---|
| **A. JSON file, rules in plain Kotlin (chosen)** | No new library, simple unit tests, least code | Writes the whole file on each change |
| B. SQLite with Room | Better for very large lists | New library, build step, migrations, harder tests |
| C. The server's Go code on the phone | Identical rules | Much larger app, harder build |

## What the user sees

The start screen promotes the use without an account (option E3, owner's decision, 2026-12-26):

- "Use without an account" is the main button. Its text is "Your list stays on this phone. The app
  makes no internet connection."
- "Log in or sign up" is the second button. Its text is "Your list is on the server. You can use
  it on this phone and on the web." It opens the log-in form, which has a back arrow.
- After a log-out, and after "Go to log-in", the app shows the log-in form.

A tap on "Use without an account" opens a dialog:

    Keep your list only on this phone?
    - The app makes no internet connection.
    - Nobody else gets your list.
    - If you uninstall the app or lose the phone, the list is gone.
    - You cannot move the list to an account later.
                              [ Cancel ]  [ Start ]

List screen in local mode:

- The line under the title says "3 open · 1 done · on this phone".
- The menu does not have "Account (web)" and "Log out". It has "Use with an account…".
- That item opens a dialog: the list stays on this phone, it is not copied to the account, and its
  reminders stop. The buttons are "Cancel" and "Go to log-in".
- "No connection" messages never show.

Before any UI code, these screens go on the design canvas "Todo app UI proposal", on the page of
the Android app. The owner chooses there. The texts above are the first proposal.

## How it works

**Mode.** `SessionStore` keeps the mode: none (start screen), account (has a session), or local.
`MainActivity` shows the screen for the mode. An update keeps existing users logged in.

**One interface.** `TodoSource` has the list, item, label and settings calls that `ApiClient` has
today, without log-in and log-out. `ApiClient` and the new `LocalStore` implement it.
`ListViewModel` and `ReminderReceiver` use the interface.

**LocalStore.**

- One instance for the whole app. Changes run one at a time behind a lock.
- It reads `local.json` once and then answers from memory.
- A change writes a temporary file, flushes it to disk, renames it, and then updates the memory.
  If the write fails, nothing changes and the user sees an error.
- The file has a format version, the items in hand order, the labels, "hide done", "sort by due
  date", and the next item and label ids. An id is never used twice, because reminders use it.
- If the file cannot be read, the app renames it to `local-damaged.json`, starts an empty list and
  tells the user. It never overwrites the damaged file without a copy.

**Rules in Kotlin**, with the same results and messages as `internal/todo` and `internal/web/api.go`:

- due date and time, all-day items at 09:00, overdue, time changes at midnight
- hand order, due date order, move, Today, counts, clear done in the current view
- postpone from the later of the due time and now
- limits: 500 characters, 5,000 items, 50 labels, 5 labels on an item, 30 characters in a label
- label names ignore upper and lower case, and new labels get the fixed colors in turn

`inToday` in `TodayView.kt` already exists and is used again.

**Reminders.**

- After each load or change, `Reminders.sync` gets the whole local list, also when a filter is on.
- "Done", the quick snooze and the snooze sheet change `LocalStore`, also when the app is closed.
- `snoozes.json`, `ListCache` and `SyncWorker` are not used. After a restart, the existing
  `restore()` sets the alarms.
- When the user changes the mode, open reminders and their alarms close. Otherwise "Done" on an old
  reminder could change an item with the same id in the other list.
- If an Undo message is open when the user leaves, the app saves that change first.

**No network, in two layers.**

1. `LocalStore` has no network client.
2. The shared `OkHttpClient` gets a guard that refuses every request while the mode is local. So a
   later mistake in the code still cannot send data.

## Main files

- Change (`android/app/src/main/kotlin/com/codeleet/toodoo/`): `TooDooApp.kt`, `MainActivity.kt`,
  `api/ApiClient.kt`, `data/SessionStore.kt`, `reminders/` (`Reminders.kt`, `ReminderReceiver.kt`,
  `BootReceiver.kt`, `SyncWorker.kt`), `ui/` (`ListViewModel.kt`, `ListScreen.kt`,
  `LoginScreen.kt`, `LoginViewModel.kt`)
- New: `data/TodoSource.kt`, `data/LocalStore.kt`, `data/LocalRules.kt`, and their tests
- Docs: `docs/privacy-policy.md` (new date), `docs/user-guide.md`, `docs/android.md`, `README.md`,
  and new screenshots with `mise run android:shots`
- The server does not change. The owner checks the data safety form and the store page in the
  Play Console.

## Verification

1. **Rules:** Kotlin tests use the cases of the Go tests for due dates, overdue, sort, Today,
   postpone, move, labels and limits.
2. **Storage:** tests for reopen, failed write, damaged file, changes at the same time, and ids. One
   test measures a change with 5,000 items.
3. **No network:** with a `MockWebServer`, the guarded client sends 0 requests in local mode and
   works in account mode.
4. **Account mode:** all existing tests pass (`mise run android:test`).
5. **On an emulator or phone, in airplane mode:** go through the "Done when" list of issue #21,
   with a phone restart and the reminder buttons while the app is closed. Then, with the network
   on, check that Android shows 0 bytes of data use for the app after a new install in local mode.

## Steps after approval

1. Make the worktree `../todo-worktrees/android-local-mode`.
2. Save this design as `docs/superpowers/specs/archived/2026-12-26-android-local-mode-design.md`.
3. Write the detailed implementation plan (superpowers:writing-plans) and show it to the owner.
4. Put the screens on the canvas and wait for the owner's choice before the UI code.
5. Build it with tests first. Commit, push and open a PR only when the owner asks.
