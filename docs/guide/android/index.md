# Android app

There is also an app for Android phones (Android 8.0 and newer). You can use it in two ways:

- **Without an account:** your list stays on your phone. See
  [Use the app without an account](#use-the-app-without-an-account).
- **With an account:** the app shows the same list as the web, so a change on the phone shows in the
  browser and the other way round.

This is how the app works:

- **Install:** get the app from Google Play:
  https://play.google.com/store/apps/details?id=com.codeleet.toodoo
- **Log in:** on the start screen, tap **Log in or sign up**. Then type your username and password. You stay logged in while you open the app at
  least every two weeks. Sign-up, the password change and deleting the account are on the web;
  the menu's "Account (web)" opens that page.
- **Privacy policy:** "Privacy policy" on the start screen, on the login screen and in the menu (⋮) opens
  https://toodoo.fly.dev/privacy in the browser.
- **The list:** swipe a row to the right to mark it done (on a done row, the same swipe marks it
  not done again). Swipe a row to the left to delete it. Both show Undo for a few seconds, and
  the change is saved when Undo goes away. Hold a row still for half a second until it lifts,
  then drag it to change the order, also an overdue row. A
  repeating item that you mark done in the app comes back with its next date; for now, you can
  set the repeat only on the web, and the app has no search. The app does not show the notes of
  an item yet; a change in the app keeps them. Pull
  down to load the list again. The first time, a blue hint above the list explains this; "Got
  it" closes it.
- **Without swiping:** the item sheet has a "Mark as done" button. With TalkBack, each row has
  the actions Mark as done, Move up, Move down and Delete.
- **An item:** tap it. The sheet has the text, the due date, Postpone, the labels, "Mark as
  done", and Delete. Tap "Date" to pick the day. Then tap the time button to pick the time on a 24-hour
  clock. The keyboard icon in the time picker lets you type the time instead. "All day" removes
  the time. Save sends the text and the due date.
- **A due date for a new item:** when you tap the add field, a row of chips shows between the
  field and the keyboard. The first chip is "Date". Tap it and choose **Today**, **Tomorrow** or
  **Pick a date and time…**. Today and Tomorrow set the day at once, all day. "Pick a date and
  time…" opens the calendar and then the clock; tap **All day** on the clock if the item needs
  no time. The chip then shows the date in blue, for example "Tomorrow, 10:00". Tap the chip
  again to change the date, or choose **Set a time…** to change only the time. The × on the chip removes the date. A date that has passed shows in red.
  - You can also type the date at the end of the text, as on the web: "Call the dentist due
    tomorrow 10:00" or "Pay the rent @fri". The app knows the same forms as the web (see "Type
    the due date"). The date words turn blue and underlined, and the chip shows the date. The
    item gets the date, and its text does not have these words. If the words must stay text, tap
    the × on the chip.
  - In the Today view a new item starts with "Today". If you give it a later day, the item is
    added but does not show in the view, and a short message says so.
- **Labels for a new item:** when you tap the add field, a row of your labels shows between the
  field and the keyboard, after the date chip. The labels with the most items come first; swipe the row to see more.
  Tap a label to select it, and tap it again to clear it. "Add" gives the new item the selected
  labels, then the row clears. With the label filter on, its label is already selected. To
  create a new label, use "All labels" in the item sheet or the label list from the top bar.
- **Labels of an item:** the sheet shows a row of all your labels. The labels of the item come
  first and are selected; the others follow, most used first. Tap a label to put it on the item
  or take it off, at once (no Save). The order stays while the sheet is open.
- **Labels:** "All labels" in the sheet and the tag button at the top open the same list,
  "Labels". Type in the field "Search or create…" to find a label. If no label has that name,
  "Create" makes it. From the top bar you can create a label before any item has it. Tap a color
  dot for the color wheel. The × deletes a label.
- **Show only the items of one label:** open "Labels" with the tag button at the top. The text
  under the field says "Tap a label to show only its items." Tap a label to do that. From "All
  labels" in the sheet, a tap on a label adds it to the item or removes it.
- **Show only the items for today:** under the top bar is the switch **All · Today**. Tap
  **Today** to see only the items that are overdue, the items that are due today, and the done
  items that were due today (unless you hide done items). The other items stay in your list. Tap
  **All** to see all items again.
  - The app keeps your choice when you close it. At midnight, the view changes by itself.
  - The counter and "Clear done items" work on the items of the view. "Clear done items" deletes
    only the done items that the view shows.
  - The view works with the label filter: the list shows the items with that label that are
    overdue or due today.
  - A new item that you add here gets today, all day. When you tap the add field, "Today ×" is the
    first chip in the row above the keyboard. Tap its × if the new item must not have a date, or
    tap the chip to pick another day.
  - Without a connection, the view uses the last list that the app loaded.
- **Sort by due date:** right of the switch **All · Today** is the button **By hand**. Tap it to
  sort the list by due date, in the same order as **Sort by due date** on the web: the overdue
  items first, then the nearest date, then the items without a date. The button then says **By
  due date** on light blue; tap it again for your order by hand.
  - The choice is the same as on the web: change it on the phone, and the web shows the same
    order, and the other way round.
  - In this order you cannot hold a row to move it; the app says so. A new item, or an item with
    a new due date, goes to its place at once.
  - It works with the Today view and the label filter.
- **Reminders:** the phone reminds you when an item is due, also when the app is closed. The
  reminder has three buttons: **Done**, the quick snooze (**15 min**) and **Snooze…**. "Snooze…"
  opens a sheet over the lock screen with more times: 10 min, 30 min, 1 hour, 3 hours, 6 hours,
  Tomorrow 9:00 and Pick a time…. A snooze changes the due time, so the web shows it too. The app
  asks for permission to notify when you set your first due date. Without a connection the app
  shows the last list it loaded; changes need the connection. A snooze without a connection
  rings on the phone at the new time and reaches the server when you are back online.
- **Ring like an alarm:** in the ⋮ menu, **Reminders** opens the reminder settings. Switch on
  **Ring like an alarm** and a reminder rings with the alarm sound, on the alarm volume (also
  when the phone is on silent), and vibrates until you tap it, swipe it away or open the
  notifications. It is off until you switch it on. You can choose:
  - which items ring: the items with a time, or all items with a due date (all-day items at 09:00);
  - the sound, the volume (alarm or notification volume) and the vibration;
  - how long it rings (from 15 sec to "Until I stop it"; then it stays in the notifications,
    quiet), and whether it rings again after 5 or 10 minutes if you do not answer (at most 3 times);
  - the time of the quick snooze button (5, 10, 15 or 30 minutes) and the times in the snooze sheet;
  - whether the lock screen shows the item text.

  The screen also shows whether Do Not Disturb lets the alarms ring (**Open settings** goes to
  "Override Do Not Disturb"), the exact reminders permission, and a **Test** button that rings after
  five seconds. The settings belong to the phone; the web does not have them.

![The list in the Android app](images/android-list.png)
/// caption
The list in the Android app, with five open items and one done item. The tag button at the top opens the label list.
///

![The Today view in the Android app](images/android-listToday.png)
/// caption
The switch “All · Today” under the top bar, with “Today” chosen: only the overdue item and the item due today show.
///

![The list sorted by due date in the Android app](images/android-listSortDue.png)
/// caption
The button “By due date” on light blue, right of the switch “All · Today”. The overdue item is first, then the items by date, then the items without a date.
///

![The item sheet](images/android-itemSheet.png)
/// caption
The item sheet of “Send invoice to Kowalski”. The labels “money” and “work” are selected, and the others follow.
///

![The label list from the item sheet](images/android-labelPicker.png)
/// caption
The label list from “All labels” in the item sheet. The search “he” finds two labels, and “Create” can make “he”.
///

![The label list from the top bar](images/android-labelPickerFilter.png)
/// caption
The label list from the tag button at the top. A tap on a label shows only its items.
///

![Adding an item with labels](images/android-addLabelsKeyboard.png)
/// caption
The Android app while you add an item. The keyboard is open, and the row of chips is between the add field and the keyboard: first “Date”, then the labels. “home” and “health” are selected.
///

![A due date typed in the add field](images/android-addDueKeyboard.png)
/// caption
The add field with the text “Call the dentist due tomorrow 10:00”. The words “due tomorrow 10:00” are blue and underlined, and the first chip shows “Tomorrow, 10:00 ×”.
///

![The Reminders screen](images/android-remindersOn.png)
/// caption
The Reminders screen with “Ring like an alarm” on: which items, sound, volume, vibrate, ring for and ring again; then the quick snooze button, 15 min, and the snooze choices.
///

![The snooze sheet](images/android-snoozeSheet.png)
/// caption
The sheet that “Snooze…” opens: 10 min, 30 min, 1 hour, 3 hours, 6 hours, Tomorrow 9:00, and “Pick a time…” across the bottom.
///

## Use the app without an account

On the start screen, tap **Use without an account**. The app shows what this means. Tap **Start**, and
your list opens.

![The start screen](images/android-start.png)
/// caption
The start screen of the Android app. “Use without an account” is the main button, and “Log in or sign up” is below it.
///

- **Your list stays on your phone.** The app makes no internet connection, and nobody else gets your
  list. It also works in airplane mode.
- **There is no copy of the list.** If you uninstall the app or lose the phone, the list is gone.
- **You cannot move the list to an account later.**
- Items, due dates, labels, the Today view, the sort button and the reminders work as described
  above. You do not see the list on the web, and nothing in the app needs a connection. You cannot
  set a repeat.
- The line under "TooDoo" says **on this phone**.

![The list without an account](images/android-listLocal.png)
/// caption
The list in the Android app without an account. The line at the top says “5 open · 1 done · on this phone”.
///

To change to an account, open the ⋮ menu and tap **Use with an account…**, then **Go to log-in**. Your
list stays on the phone, but its reminders stop, and the account does not get a copy.

To open the list again, log out if you are logged in. Then tap the back arrow on the login screen
and tap **Use without an account**. The list and its reminders come back.
