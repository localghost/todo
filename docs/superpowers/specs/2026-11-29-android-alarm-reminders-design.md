# Android: reminders that ring like an alarm, with snooze

Date: 2026-11-29
Status: proposal, waiting for review
Issue: #12
Builds on: `2026-10-21-android-app-design.md` (section 4.2, reminders)
Mockup: canvas "Todo app UI proposal", page "26 · Android alarm reminders".

## 1. Goal

Today a due item shows a normal notification. It plays the default sound once and is easy to
miss. With this change a reminder can **ring like an alarm**: it uses the alarm sound and the
alarm volume, it vibrates, and it keeps ringing until you act on it or a time limit ends. You
can snooze it with one tap, or pick another snooze time with two taps.

Nothing is forced on you. The loud reminder is an option, and a **Reminders** screen lets you
set how it rings. The settings belong to the phone and are not shared with the web.

## 2. Why a loud notification and not a full-screen alarm

Android has two ways to ring loudly:

1. **A full-screen alarm**, like the Clock app. A screen opens over the lock screen, and a
   service plays the sound. Since Android 14, Google Play gives the `USE_FULL_SCREEN_INTENT`
   permission by default only to apps whose main job is alarms or calls. TooDoo would have to
   send the user to a settings page, and without the permission Android shows a heads-up
   notification instead. It also needs a foreground service and a lock-screen activity.
2. **A loud notification** (chosen). It goes on its own "Alarms" channel with the alarm sound,
   `AudioAttributes.USAGE_ALARM` (so it rings on the alarm volume, also when the ringer is
   silent), a vibration pattern, `CATEGORY_ALARM` (Do Not Disturb lets alarms through by
   default) and `FLAG_INSISTENT` (the sound loops). No special permission is needed.

A full-screen alarm can be added later on top of option 2, as one more setting, if the loud
notification is not enough.

## 3. The notification

A loud reminder looks like today's reminder, with other buttons:

- Title "Due now: 14:30", the item text, and a small alarm-bell mark next to "TooDoo".
- Buttons: **Done** · **15 min** · **Snooze…**. Android allows at most three buttons. The
  middle button is the quick snooze, and its time is a setting (section 5).
- The sound loops until one of these happens: a tap on a button, a tap on the notification,
  a swipe away, opening the notification shade, or the end of "Ring for" (section 5).
  When "Ring for" ends, the notification goes quiet and stays in the shade, so you still see
  the reminder.
- On the lock screen it shows the item text (`VISIBILITY_PUBLIC`), because an alarm you cannot
  read is no use. A setting can hide the text (section 5).

A quiet reminder (the option is off, or the item is not chosen in "Which items") stays as it
is today, but with the same three buttons, so snoozing works the same everywhere.

## 4. Snooze

- **15 min** (the quick snooze) moves the due time at once, without opening the app. The
  notification goes away and rings again at the new time.
- **Snooze…** opens a small sheet over the lock screen (an activity with `showWhenLocked`),
  without unlocking the phone. It shows the item text and the snooze choices as large buttons,
  by default **10 min · 30 min · 1 hour · 3 hours · 6 hours · Tomorrow 9:00**,
  plus **Pick a time…** (the time picker of the item sheet). One tap snoozes and closes the sheet.
  The back key or a tap outside closes it without a snooze; the reminder then stays quiet in
  the shade.
- A snooze changes the due time on the server, so the web shows the new time too. 10, 15 and
  30 minutes use `POST /items/{id}/postpone`, as the button "Postpone 10 min" does now.
  The other choices set the new date and time with `PUT /items/{id}/due` (the phone computes
  them in its own time zone). That call keeps the repeat rule, so no server change is needed.
- Without a connection the snooze cannot reach the server. The app then sets the alarm again
  on the phone for the snooze time, and shows "Snoozed on this phone only. The due time will
  change when you are back online." The change is sent at the next load of the list. If the item
  changed on the server in the meantime, the server's version wins.

## 5. The Reminders screen

A new line **Reminders** in the ⋮ menu, above "Account (web)", opens a full-screen settings page.
The menu line "Allow exact reminders" moves to this screen. Rows, top to bottom:

| Setting | Choices | Default |
|---|---|---|
| **Ring like an alarm** (switch) | on / off | off. The rows below are only shown when it is on |
| Which items | Items with a time · All items with a due date (all-day items ring at 09:00) | Items with a time |
| Sound | The phone's alarm sounds (Android's sound picker), or Silent | The phone's default alarm sound |
| Volume | Alarm volume (rings when the phone is on silent) · Notification volume | Alarm volume |
| Vibrate | Off · Short · Long, like an alarm | Long, like an alarm |
| Ring for | 15 sec · 30 sec · 1 min · 2 min · 5 min · Until I stop it | 1 min |
| Ring again if I don't answer | Off · After 5 min · After 10 min (at most 3 times) | Off |
| Quick snooze button | 5 min · 10 min · 15 min · 30 min | 15 min |
| Snooze choices | Checkboxes: 10 min, 15 min, 30 min, 1 hour, 2 hours, 3 hours, 6 hours, Tomorrow 9:00, Pick a time… | 10 min, 30 min, 1 hour, 3 hours, 6 hours, Tomorrow 9:00, Pick a time… |
| Show the text on the lock screen | on / off | on |
| Do Not Disturb | A status line and **Open settings** (see below) | |
| Exact reminders | A status line and **Allow** (only when not allowed) | |
| **Test** (button) | Rings a test reminder in 5 seconds with the current settings | |

- Each choice row opens a small dialog with radio buttons, as Android's own settings do. A
  change is saved at once (no Save button).
- "Do Not Disturb" shows "Alarms ring in Do Not Disturb." when the phone lets alarms through,
  and otherwise "Do Not Disturb blocks alarms. Allow alarms, or let TooDoo ring through." with
  **Open settings** (the channel's settings page, where "Override Do Not Disturb" is).
- "Ring again" repeats an unanswered reminder: one that went quiet after "Ring for" without a
  tap. A swipe away counts as an answer.
- The Quick snooze time is left out of the "Snooze choices" list, because its button is
  already there.

**First start after the update:** a one-time card above the list: "Reminders can now ring like
an alarm." with **Set up** (opens the Reminders screen) and **Not now**.

## 6. Answers to the questions in the issue

1. *Which items ring?* The "Which items" setting decides (items with a time, or all items).
   A per-item switch would need a field in the API and the web, so it is left for later.
2. *Sound and length?* The phone's alarm sound by default, any alarm sound by choice, for 1
   minute by default ("Ring for").
3. *Snooze options?* A quick snooze button in the notification, and a sheet with the chosen
   values behind "Snooze…".
4. *Done?* It marks the item done on the server, as now.
5. *Repeating items?* Done moves the item to its next date (on the server, as now), and the
   alarm is set for that date. A snooze moves only this time.
6. *Web and server?* No change. The settings are per phone.

## 7. How it works

- **Channels.** Android does not let an app change a channel's sound or vibration after it is
  made. So the loud channel's id carries a number ("alarms-3"): when Sound, Volume or Vibrate
  change, the app deletes the old channel and makes a new one. The quiet "Reminders" channel
  stays as it is.
- **Ring for.** When the loud notification is posted, the app also sets an exact alarm for
  "Ring for" later. When it goes off and the reminder is still there, the app cancels it (this
  stops the sound) and posts it again, silent, on the quiet channel. "Until I stop it" sets no
  such alarm. "Ring again" sets one more alarm at the end, at most 3 times.
- **Snooze sheet.** `SnoozeActivity`, dialog theme, `setShowWhenLocked(true)`, opened by the
  "Snooze…" button. Opening it cancels the sound.
- **Settings.** A new DataStore file "reminders" (the session stays in "session"). Logging
  out keeps the settings.
- The existing alarm scheduling (`setExactAndAllowWhileIdle`, `alarms.json`, the background
  load every 30 minutes) is not changed.
- **Permissions.** No new permission. `VIBRATE` is added if the manifest does not have it.
  `USE_FULL_SCREEN_INTENT` is not used.

## 8. Tests and docs

- Unit tests: the choice of channel and buttons for an alarm (all settings combinations that
  matter), the snooze times (including "Tomorrow 9:00" and the change of day), postpone or
  set-due for each choice, and the "Ring again" count.
- Paparazzi shots: the Reminders screen (switch off and on), a choice dialog, the snooze sheet,
  and the one-time card.
- User guide (Android part) and the README feature list. Android screenshots with
  `mise run android:shots`.
- The sound, vibration, Do Not Disturb and lock screen must be tried on a real phone. The
  cloud cannot run an emulator.
