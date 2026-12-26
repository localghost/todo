# Android local mode Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** The Android app works without an account: the list stays on the phone and the app sends no request (issue #21).

**Architecture:** A new interface `TodoSource` has two implementations: `ApiClient` (the server, as today) and `LocalStore` (one JSON file, held in memory). `SessionStore` says which mode is on. A guard in the shared `OkHttpClient` refuses every request in local mode.

**Tech Stack:** Kotlin, Jetpack Compose, kotlinx.serialization, DataStore, OkHttp, JUnit 4, MockWebServer, Paparazzi. No new library.

**Spec:** `docs/superpowers/specs/archived/2026-12-26-android-local-mode-design.md`

## Global Constraints

- Work in the worktree `../todo-worktrees/android-local-mode`, on the branch `android-local-mode`.
- Make one local commit after each task, when its tests pass. Do not push or open a PR unless the owner asks.
- No UI code (Task 6) before the owner chooses a design on the canvas (Task 5).
- The server code does not change. Account mode works as before.
- No copy of a local list to an account, no export, and no search, repeat or notes.
- Limits: 500 characters in a text, 5,000 items, 50 labels, 5 labels on an item, 30 characters in a label name.
- An all-day item is due at 09:00 local time.
- Local errors use `ApiException` with the status, code and message that `internal/web/api.go` gives, so the screens need no second kind of error.
- `K` below means `android/app/src/main/kotlin/com/codeleet/toodoo`, and `T` means `android/app/src/test/kotlin/com/codeleet/toodoo`.
- Test command: `mise run android:test`. For one class, in `android/`: `./gradlew testDebugUnitTest --tests 'com.codeleet.toodoo.<Class>'`.

## Review Focus

1. **The old list screen lives on after a mode change.** Android keeps its view model, and its midnight reload would replace the alarms of the other mode. It must stop when the user leaves. (Task 4)
2. **A background load of the account ends after the user has logged out and started local mode.** It must not set alarms for account items. (Task 4)
3. **"Done" on a reminder while the app is closed, at the same time as a change on the screen.** Both changes must stay. (Task 2, `changesAtTheSameTimeAllStay`)
4. **A second damaged file.** The first saved copy must stay. (Task 2, `secondDamagedFileKeepsTheFirstCopy`)
5. **The label of the current filter is gone.** The app shows the whole list, as the server does. (Task 2, `filterOnAMissingLabelShowsAll`)

---

### Task 1: The rules in Kotlin

**Files:**
- Create: `K/data/LocalRules.kt`
- Test: `T/LocalRulesTest.kt`

**Interfaces:**
- Consumes: `Item`, `ApiException` (`K/api`)
- Produces:

```kotlin
internal data class Due(val at: Instant, val allDay: Boolean)
internal fun cleanText(text: String): String
internal fun parseDue(date: String, clock: String, zone: ZoneId): Due?      // null: both empty
internal fun cleanLabelName(name: String): String
internal fun parseLabels(names: List<String>): List<String>                 // for a new item
internal fun cleanColor(color: String): String
internal fun isOverdue(item: Item, now: ZonedDateTime): Boolean
internal fun dueOrder(items: List<Item>, now: ZonedDateTime): List<Item>
internal fun moveAfter(ids: List<Long>, id: Long, after: Long): List<Long>? // null: an id is missing
internal fun postponedTo(item: Item, minutes: Int, now: Instant): Instant
internal val LABEL_COLORS: List<String>                                     // from internal/todo/label.go
```

Errors, as status, code and message:

| Case | Error |
|---|---|
| Empty text | 422 `bad_text` "Please type some text first." |
| Long text | 422 `bad_text` "The text is too long: at most 500 characters." |
| Time without a date | 422 `bad_due` "Pick a day for the due date." |
| Bad date or time | 422 `bad_due` "Please choose a valid date and time." |
| Label name | 422 `bad_label` "The name cannot be empty." / "A label name cannot contain a comma." / "A label can have at most 30 characters." |
| More than 5 labels | 422 `bad_label` "An item can have at most 5 labels." |
| Bad color | 422 `bad_label` "Pick a color." |
| Postpone other than 5, 10, 15, 30 | 400 `bad_postpone` "Unknown postpone amount." |
| Postpone a done item or one without a date | 409 `cannot_postpone` "Only open items with a due date can be postponed." |

- [ ] **Step 1: Write the failing tests.** Port the cases and expected values of these Go tests, one Kotlin test for each:

| Kotlin test | Go cases in `internal/todo` |
|---|---|
| `badDue`, `badTimes`, `shortTimes`, `dueReadsTheZone` | `due_test.go`: `TestAddBadDue`, `TestAddRejectsOutOfRangeTime`, `TestAddAcceptsShortTimes`, `TestAddInAndSetDueReadTheGivenZone` |
| `overdueRule`, `overdueWithoutMidnight` | `overdue_test.go`: `TestOverdueRule`, `TestOverdueAllDayWithoutMidnight` |
| `dueOrderCases` | `sort_test.go`: `TestDueOrder` |
| `postponeCases` | all of `postpone_test.go`, except the other-user case |
| `labelNames`, `textLimits` | `label_test.go`, `limits_test.go` |

  Add these, because the Go code counts characters and not UTF-16 units:

```kotlin
@Test fun textCountsCharacters() {
    assertEquals(500, cleanText("😀".repeat(500)).codePointCount(0, 1000))
    assertThrows(ApiException::class.java) { cleanText("😀".repeat(501)) }
    assertEquals("a b", cleanText("  a \u00a0\n b "))
}
@Test fun moveCases() {
    assertEquals(listOf(3L, 1L, 2L), moveAfter(listOf(1, 2, 3), 3, 0))
    assertEquals(listOf(2L, 1L, 3L), moveAfter(listOf(1, 2, 3), 1, 2))
    assertEquals(listOf(1L, 2L), moveAfter(listOf(1, 2), 1, 1))
    assertNull(moveAfter(listOf(1, 2), 1, 9))
}
```

- [ ] **Step 2: Run `LocalRulesTest`.** Expected: it does not compile, "Unresolved reference".
- [ ] **Step 3: Write `LocalRules.kt`** with the signatures above. An all-day item is overdue from `atStartOfDay(zone)` of the next day. `postponedTo` cuts the result to whole seconds, as the server does. `parseLabels` also splits on commas and drops empty and repeated names.
- [ ] **Step 4: Run `LocalRulesTest`.** Expected: PASS.

### Task 2: TodoSource and LocalStore

**Files:**
- Create: `K/data/TodoSource.kt`, `K/data/LocalStore.kt`
- Modify: `K/api/ApiClient.kt` (implements the interface; no change in behavior)
- Test: `T/LocalStoreTest.kt`

**Interfaces:**
- Consumes: all of Task 1, and `inToday` from `K/ui/TodayView.kt`
- Produces:

```kotlin
interface TodoSource {
    suspend fun items(labelId: Long? = null, today: Boolean = false): ItemList
    suspend fun item(id: Long): Item
    suspend fun addItem(text: String, labels: List<String> = emptyList(), dueDate: String? = null, dueTime: String = ""): Item
    suspend fun setDone(id: Long, done: Boolean): Item
    suspend fun setText(id: Long, text: String): Item
    suspend fun setDue(id: Long, date: String, time: String): Item
    suspend fun postpone(id: Long, minutes: Int): Item
    suspend fun deleteItem(id: Long)
    suspend fun clearDone(labelId: Long? = null, today: Boolean = false): Int
    suspend fun move(id: Long, after: Long)
    suspend fun setHideDone(hide: Boolean)
    suspend fun setSortDue(on: Boolean)
    suspend fun addLabel(id: Long, name: String): Item
    suspend fun removeLabel(id: Long, labelId: Long): Item
    suspend fun labels(): List<Label>
    suspend fun createLabel(name: String): Label
    suspend fun setLabelColor(labelId: Long, color: String)
    suspend fun deleteLabel(labelId: Long)
}

class LocalStore(
    private val dir: File,
    private val now: () -> Instant = Instant::now,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) : TodoSource {
    /** True once, if the file could not be read and a new list was started. */
    suspend fun takeDamaged(): Boolean
}
```

`ApiClient.setHideDone` and `setSortDue` return `User` today and nobody uses the result, so they change to return nothing. Update their tests in `ApiClientTest`.

File `local.json` (private `@Serializable` classes in `LocalStore.kt`):

```json
{"version":1,"next_item":3,"next_label":2,"hide_done":false,"sort_due":false,
 "items":[{"id":1,"text":"Pay rent","done":false,"due_at":"2026-12-28T08:00:00Z","due_all_day":true,"labels":[1]}],
 "labels":[{"id":1,"name":"home","color":"#868279"}]}
```

More errors: 404 `not_found` "This item no longer exists." or "This label no longer exists."; 422 `bad_text` "You have 5,000 items. Delete some first."; 422 `bad_label` "You have 50 labels. Delete one on the Labels page first."; 409 `sort_due` "The list is sorted by due date."; for a failed write 507 `not_saved` "The change could not be saved. Is the phone's storage full?".

- [ ] **Step 1: Write the failing tests** with JUnit's `TemporaryFolder` and a fixed clock and zone (Europe/Warsaw):

| Test | Asserts |
|---|---|
| `addAndReopen` | Text, due date, labels, order and both settings are the same in a new `LocalStore` on the same folder |
| `idsAreNeverUsedAgain` | Add, delete, reopen, add: the new id is larger. The same for labels |
| `listAsTheServer` | Hide done removes done items, but `open` and `done` still count them. A label or Today counts only its own items. Sort by due date uses `dueOrder` |
| `filterOnAMissingLabelShowsAll` | `items(labelId = 99)` gives all items, and `label` is null |
| `clearDoneInTheView` | Only the done items of the label or of Today go. The result is their number |
| `moveRules` | The order stays after a reopen. 409 `sort_due` when sorted. 404 for a missing id |
| `labelRules` | "Home" finds "home". Colors come in turn. Deleting a label keeps its items. Label list by name, with counts. 6th label on an item and 51st label are refused |
| `tooManyItems` | Item 5,001 is refused |
| `failedWriteChangesNothing` | With a folder named `local.json.tmp` in the way: `not_saved`, and `items()` is as before |
| `damagedFileIsKept` | `local.json` with "{oops": empty list, `local-damaged.json` holds "{oops", `takeDamaged()` is true and then false |
| `secondDamagedFileKeepsTheFirstCopy` | The second copy is `local-damaged-2.json` |
| `changesAtTheSameTimeAllStay` | 50 `addItem` calls at once on `Dispatchers.IO`: 50 items, 50 different ids, the same after a reopen |
| `fiveThousandItems` | A file with 5,000 items of 200 characters: one `setDone` takes less than 2 s. The test prints the time |

- [ ] **Step 2: Run `LocalStoreTest`.** Expected: it does not compile.
- [ ] **Step 3: Write `TodoSource`, and make `ApiClient` implement it.** Kotlin does not allow default values on an `override`, so they stay only in the interface.
- [ ] **Step 4: Write `LocalStore`.** One `Mutex` around each call, on `Dispatchers.IO`. A change makes a new immutable data object, writes `local.json.tmp`, calls `FileOutputStream.fd.sync()`, renames it, and only then replaces the object in memory. A `false` from `renameTo` is a failed write. If the damaged file cannot be renamed, every call fails with `not_saved`, so nothing overwrites it.
- [ ] **Step 5: Run `mise run android:test`.** Expected: PASS, with `ApiClientTest`.

### Task 3: The mode and the network guard

**Files:**
- Create: `K/data/Mode.kt`, `K/api/NetworkGuard.kt`
- Modify: `K/data/SessionStore.kt`, `K/TooDooApp.kt`
- Test: `T/ModeTest.kt`, `T/NetworkGuardTest.kt`

**Interfaces:**
- Consumes: `TodoSource`, `LocalStore`
- Produces:

```kotlin
sealed interface Mode {
    data object None : Mode
    data class Account(val session: Session) : Mode
    /** [since]: when the user started local mode (epoch ms); a new start gets a new list screen. */
    data class Local(val since: Long) : Mode
}
internal fun modeOf(session: Session?, localSince: Long?): Mode

// SessionStore
val mode: Flow<Mode>
suspend fun startLocal()   // keeps the last server and username
suspend fun leaveLocal()   // also removes the Today choice, as log-out does

class NetworkGuard(private val isLocal: () -> Boolean) : Interceptor

// TooDooApp
val local: LocalStore                    // one for the app, in filesDir
fun source(mode: Mode): TodoSource?      // null for None
```

- [ ] **Step 1: Write the failing tests.**

```kotlin
@Test fun modes() {
    val s = Session("https://toodoo.fly.dev", "tok", "ann")
    assertEquals(Mode.None, modeOf(null, null))
    assertEquals(Mode.Account(s), modeOf(s, null)) // an update keeps the log-in
    assertEquals(Mode.Local(5), modeOf(null, 5))
    assertEquals(Mode.Local(5), modeOf(s, 5))      // if both are set, nothing is sent
}
```

  In `NetworkGuardTest`, with a `MockWebServer`: with `isLocal = { true }`, each of `login`, `items`, `addItem` and `logout` throws `OfflineException`, and `server.requestCount` is 0. With `{ false }`, `items()` works and the count is 1.

- [ ] **Step 2: Run both classes.** Expected: they do not compile.
- [ ] **Step 3: Write the code.** The guard throws an `IOException` before `chain.proceed`. In `TooDooApp`, `isLocal` reads the current mode from `sessions.mode` with `runBlocking`. This is safe, because OkHttp calls run on `Dispatchers.IO`. `session` stays null when local mode is on.
- [ ] **Step 4: Run both classes.** Expected: PASS.

### Task 4: The list and the reminders use the mode

**Files:**
- Modify: `K/MainActivity.kt`, `K/ui/ListViewModel.kt`, `K/reminders/Reminders.kt`, `K/reminders/ReminderReceiver.kt`, `K/reminders/BootReceiver.kt`, `K/reminders/SyncWorker.kt`, `T/ScreenshotTest.kt` (the fake)

**Interfaces:**
- Consumes: `Mode`, `TooDooApp.source`, `TooDooApp.local`
- Produces: `ListViewModel(app: TooDooApp, mode: Mode)`; in `ListActions`: `val local: Boolean` and `fun leaveLocal()`

There are no unit tests for these Android classes today. The existing tests and the checks in Task 8 cover them.

- [ ] **Step 1: `MainActivity`** picks the screen from `sessions.mode`. The view model key is the token, or `"local-$since"`.
- [ ] **Step 2: `ListViewModel`** calls the `TodoSource` of its mode. In local mode it:
  - does not call `startBackgroundLoads`, `sendSnoozes`, `syncSoon` or `ListCache`
  - calls `reminders.sync(source.items().items)` after each load, also with a filter or Today
  - shows "The saved list could not be read. The app kept a copy and started a new list." if `takeDamaged()` is true
  - has `username` and `server` as ""
- [ ] **Step 3: `leaveLocal()`** does this, in order: saves the open Undo change, calls `reminders.clear()`, calls `sessions.leaveLocal()`, cancels `viewModelScope`. `endSession()` also cancels the scope at its end (Review Focus 1).
- [ ] **Step 4: `Reminders.clear()`** also closes each shown reminder with `ReminderReceiver.close`, which stops its follow-up alarms.
- [ ] **Step 5: `ReminderReceiver`** uses `app.source(app.sessions.mode.first()) ?: return` in `setDone` and `snooze`.
- [ ] **Step 6: `BootReceiver`** always calls `restore()`, and calls `syncSoon()` only in account mode. It reads the mode with `goAsync()`.
- [ ] **Step 7: `SyncWorker`** checks after the load that the session still has the same token. If not, it returns success and changes nothing (Review Focus 2).
- [ ] **Step 8: Run `mise run android:test`.** Expected: PASS, and no screenshot changes.

### Task 5: The design on the canvas (the owner decides)

- [ ] **Step 1:** Read the live canvas "Todo app UI proposal" (https://claude.ai/artifact/7mnRhC4Jd8jbnbAhjN7Woq). Add artboards on the existing page of the Android app. Do not add a page.
- [ ] **Step 2:** Show the start screen (light, dark, small phone), the start dialog, the list with "on this phone", the open menu, and the leave dialog. Use the texts of the spec. Give 2 options for the start screen. The use without an account comes first, or both ways are equal (ADR 1, decision 3).
- [ ] **Step 3:** Stop and ask the owner to choose. If a text changes, update the spec.

### Task 6: The screens

**Files:**
- Modify: `K/ui/LoginScreen.kt`, `K/ui/LoginViewModel.kt`, `K/ui/ListScreen.kt`, `T/ScreenshotTest.kt`

**Interfaces:**
- Consumes: `SessionStore.startLocal`, `ListActions.local`, `ListActions.leaveLocal`
- Produces: `fun startLocal()` in `LoginActions`

- [ ] **Step 1: Write the screenshot tests** `start`, `startLocalDialog`, `login` (now the second screen, with a back arrow), `listLocal`, `listLocalMenu`, `leaveLocalDialog`. If Paparazzi cannot show a menu or dialog, move its content to its own composable and render that.
- [ ] **Step 2: Build the chosen design.** In local mode, the menu has no "Account (web)" and no "Log out". It has "Use with an account…".
- [ ] **Step 3: Run `./gradlew recordPaparazziDebug` in `android/`.** Compare the new images with the canvas. The other images do not change.
- [ ] **Step 4: Run `mise run android:test`.** Expected: PASS.

### Task 7: The documents

**Files:**
- Modify: `docs/privacy-policy.md`, `docs/user-guide.md`, `docs/android.md`, `README.md`, `mise.toml` (`android:shots`)
- Create: `docs/guide-images/android-start.png`, `docs/guide-images/android-listLocal.png` (made by the task)

- [ ] **Step 1: Privacy policy:** in local mode the app sends nothing, and the list is only on the phone until the user uninstalls the app. The items stay on the phone after the user leaves local mode. Set the date at the top to the day of the merge.
- [ ] **Step 2: User guide:** a part "Use the app without an account" with the start, what stays on the phone, the data loss, how to leave, and that reminders stop then.
- [ ] **Step 3: `docs/android.md`:** the two modes, `local.json`, the damaged copy, the guard. In section 5, say that background loads are only for account mode.
- [ ] **Step 4: `README.md`:** one sentence in the Android point. Update ADR 1 if a decision changed.
- [ ] **Step 5:** Add `start` and `listLocal` to the list in `android:shots`, and run `mise run android:shots`.
- [ ] **Step 6: Run `go test ./...`,** because the app serves the guide and the policy. Expected: PASS.

### Task 8: Check the whole app

- [ ] **Step 1:** Run `mise run android:test` and `mise run android:build`. Expected: PASS, and a signed release APK. The release build also removes unused code, so it can fail when the tests pass.
- [ ] **Step 2:** On an emulator or phone, in airplane mode, go through "Done when" of issue #21, with a phone restart. Use "Done", the quick snooze and "Snooze…" while the app is closed.
- [ ] **Step 3:** Check the changes of mode: local → account → local keeps the list and brings the reminders back. An old reminder closes. An open Undo change is saved.
- [ ] **Step 4:** With the network on and a new install in local mode, check that Android shows 0 bytes of data use for the app.
- [ ] **Step 5:** Install 1.4.0, log in, then update to the new build. The user stays logged in.
- [ ] **Step 6:** Report the results to the owner, with each check that was not possible. The owner checks the data safety form and the store page in the Play Console.
