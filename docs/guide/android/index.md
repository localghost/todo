# Android app

There is also an app for Android phones (Android 8.0 and newer). Get it from Google Play:
https://play.google.com/store/apps/details?id=com.codeleet.toodoo

You can use the app in two ways:

- **Without an account:** your list stays on your phone. See
  [Use the app without an account](#use-the-app-without-an-account).
- **With an account:** the app shows the same list as the web, so a change on the phone shows in the
  browser and the other way round. See [Log in](#log-in).

## Start the app

The first time you open the app, the start screen asks how you want to use it. **Privacy policy** at
the bottom opens https://toodoo.fly.dev/privacy in the browser. The login screen and the menu (⋮) have
the same link.

![The start screen](images/android-start.png){ width="280" }
/// caption
The start screen of the Android app. “Use without an account” is the main button, and “Log in or sign up” is below it.
///

### Log in

1. On the start screen, tap **Log in or sign up**.
2. Type your username and password.

You stay logged in while you open the app at least every two weeks. Sign-up, the password change and
deleting the account are on the web. **Account (web)** in the menu (⋮) opens that page.

## Use the app without an account

On the start screen, tap **Use without an account**. The app shows what this means:

- **Your list stays on your phone.** The app makes no internet connection, and nobody else gets your
  list. It also works in airplane mode.
- **There is no copy of the list.** If you uninstall the app or lose the phone, the list is gone.
- **You cannot move the list to an account later.**

Tap **Start**, and your list opens.

![The question before the list without an account](images/android-startLocalDialog.png){ width="280" }
/// caption
“Keep your list only on this phone?” tells you what the use without an account means. “Start” opens the list.
///

The line under "TooDoo" says **on this phone**. Items, due dates, labels, the Today view, the sort
button and the reminders work as this page describes. You do not see the list on the web, and nothing
in the app needs a connection. You cannot set a repeat.

![The list without an account](images/android-listLocal.png){ width="280" }
/// caption
The list in the Android app without an account. The line at the top says “5 open · 1 done · on this phone”.
///

To change to an account, open the menu (⋮) and tap **Use with an account…**, then **Go to log-in**. Your
list stays on the phone, but its reminders stop, and the account does not get a copy.

To open the list again, log out if you are logged in. Then tap the back arrow on the login screen
and tap **Use without an account**. The list and its reminders come back.

## The list

The list shows your items with their due dates and labels. The field to add an item is at the bottom.
With an account, pull down to load the list again.

Some things are only on the web for now:

- You can set a repeat only on the web. A repeating item that you mark done in the app comes back with
  its next date.
- The app has no search.
- The app does not show the notes of an item. A change in the app keeps them.

![The list in the Android app](images/android-list.png){ width="280" }
/// caption
The list in the Android app, with five open items and one done item. The tag button at the top opens the label list.
///

### Mark done, delete and move

- **Mark an item done:** swipe its row to the right. On a done row, the same swipe marks it not done
  again.
- **Delete an item:** swipe its row to the left.
- **Move an item:** hold its row still for half a second until it lifts, then drag it. This also works
  for an overdue row.

After a swipe, **Undo** shows for a few seconds. The change is saved when Undo goes away.

You can also work without swiping. The [item sheet](#change-an-item) has the button **Mark as done**.
With TalkBack, each row has the actions Mark as done, Move up, Move down and Delete.

The first time, a blue hint above the list explains the swipes. **Got it** closes it.

![The hint about swiping](images/android-listHint.png){ width="280" }
/// caption
The blue hint “Swipe and hold” above the list, with “Got it” at its right.
///

## Add an item

Type the text in the field at the bottom and tap **+**. When you tap the field, a row of chips shows
between the field and the keyboard. The first chip is for the due date, and the others are your labels.

### Pick a due date

1. Tap the chip **Date**.
2. Choose **Today**, **Tomorrow** or **Pick a date and time…**. Today and Tomorrow set the day at once,
   all day.
3. "Pick a date and time…" opens the calendar and then the clock. If the item needs no time, tap
   **All day** on the clock.

The chip then shows the date in blue, for example "Tomorrow, 10:00". A date that has passed shows in
red. Tap the chip again to change the date, or choose **Set a time…** to change only the time. The × on
the chip removes the date.

![The clock for the time](images/android-timePicker.png){ width="280" }
/// caption
The 24-hour clock with 14:30. The keyboard icon at the bottom left lets you type the time, and “All day” sets no time.
///

### Type a due date

You can also type the date at the end of the text, as on the web: "Call the dentist due tomorrow 10:00"
or "Pay the rent @fri". The app knows the same forms as the web: see
[Type the due date](../web/items.md#type-the-due-date).

The date words turn blue and underlined, and the chip shows the date. The item gets the date, and its
text does not have these words. If the words must stay text, tap the × on the chip.

![A due date typed in the add field](images/android-addDueKeyboard.png){ width="280" }
/// caption
The add field with the text “Call the dentist due tomorrow 10:00”. The words “due tomorrow 10:00” are blue and underlined, and the first chip shows “Tomorrow, 10:00 ×”.
///

### Choose labels

Your labels are in the same row, after the date chip. The labels with the most items come first. Swipe
the row to see more.

Tap a label to select it, and tap it again to clear it. **+** gives the new item the selected labels,
then the row clears. If the list shows only one label, that label is already selected.

To create a new label, use [the label list](#find-create-and-delete-labels).

![Adding an item with labels](images/android-addLabelsKeyboard.png){ width="280" }
/// caption
The Android app while you add an item. The keyboard is open, and the row of chips is between the add field and the keyboard: first “Date”, then the labels. “home” and “health” are selected.
///

## Change an item

Tap an item to open its sheet. The sheet has the text, the due date, Postpone, the labels, **Mark as
done** and **Delete**.

- **Due date:** tap **Date** to pick the day. Then tap the time button to pick the time on a 24-hour
  clock. The keyboard icon in the time picker lets you type the time instead. **All day** removes the
  time.
- **Save** sends the text and the due date.
- **Labels:** the row shows all your labels. The labels of the item come first and are selected. The
  others follow, most used first. Tap a label to put it on the item or take it off. This works at once,
  without Save. The order stays while the sheet is open.

![The item sheet](images/android-itemSheet.png){ width="280" }
/// caption
The item sheet of “Send invoice to Kowalski”. The labels “money” and “work” are selected, and the others follow.
///

## Labels

### Find, create and delete labels

**All labels** in the item sheet and the tag button at the top of the list open the same list,
"Labels".

- **Find:** type in the field "Search or create…".
- **Create:** if no label has the name that you typed, tap **Create**. From the tag button you can
  create a label before any item has it.
- **Change the color:** tap the color dot for the color wheel.
- **Delete:** tap the ×.

If you open the list from the item sheet, a tap on a label adds it to the item or removes it.

![The label list from the item sheet](images/android-labelPicker.png){ width="280" }
/// caption
The label list from “All labels” in the item sheet. The search “he” finds two labels, and “Create” can make “he”.
///

### Show only the items of one label

Open "Labels" with the tag button at the top. The text under the field says "Tap a label to show only
its items."

![The label list from the top bar](images/android-labelPickerFilter.png){ width="280" }
/// caption
The label list from the tag button at the top. A tap on a label shows only its items.
///

Tap a label. The list then shows only its items, and the name of the label is above them. To see all
items again, tap the × next to the name.

![The list with one label](images/android-listFiltered.png){ width="280" }
/// caption
The list with only the items of the label “home”. “Label: home ×” is above the items.
///

## Show only the items for today

Under the top bar is the switch **All · Today**. Tap **Today** to see only these items:

- the items that are overdue,
- the items that are due today,
- the done items that were due today, unless you hide done items.

The other items stay in your list. Tap **All** to see all items again.

![The Today view in the Android app](images/android-listToday.png){ width="280" }
/// caption
The switch “All · Today” under the top bar, with “Today” chosen: only the overdue item and the item due today show.
///

More about the Today view:

- The app keeps your choice when you close it. At midnight, the view changes by itself.
- The counter and "Clear done items" work on the items of the view. "Clear done items" deletes only the
  done items that the view shows.
- If you also show only one label, you see the items with that label that are overdue or due today.
- A new item that you add here gets today, all day. The first chip above the keyboard is "Today ×". Tap
  its × if the new item must not have a date, or tap the chip to pick another day.
- If you give the new item a later day, the item is added but does not show in the view. A short message
  says so.
- Without a connection, the view uses the last list that the app loaded.

## Sort by due date

Right of the switch **All · Today** is the button **By hand**. Tap it to sort the list by due date, in
the same order as **Sort by due date** on the web: the overdue items first, then the nearest date, then
the items without a date. The button then says **By due date** on light blue. Tap it again for your order
by hand.

![The list sorted by due date in the Android app](images/android-listSortDue.png){ width="280" }
/// caption
The button “By due date” on light blue, right of the switch “All · Today”. The overdue item is first, then the items by date, then the items without a date.
///

More about this order:

- With an account, the choice is the same as on the web: change it on the phone, and the web shows the
  same order, and the other way round.
- You cannot hold a row to move it; the app says so. A new item, or an item with a new due date, goes to
  its place at once.
- It works with the Today view and with the items of one label.

## Reminders

The phone reminds you when an item is due, also when the app is closed. The app asks for permission to
notify when you set your first due date.

The reminder has three buttons:

- **Done** marks the item done.
- **15 min** is the quick snooze: the reminder comes again after 15 minutes.
- **Snooze…** opens a sheet over the lock screen with more times.

A snooze changes the due time, so the web shows it too if you use an account.

![The snooze sheet](images/android-snoozeSheet.png){ width="280" }
/// caption
The sheet that “Snooze…” opens: 10 min, 30 min, 1 hour, 3 hours, 6 hours, Tomorrow 9:00, and “Pick a time…” across the bottom.
///

If you use an account and the phone has no connection, the app shows the last list it loaded. Changes
need the connection. A snooze without a connection rings on the phone at the new time and reaches the
server when you are back online.

### Ring like an alarm

A reminder can ring with the alarm sound, on the alarm volume, also when the phone is on silent. It
rings and vibrates until you tap it, swipe it away or open the notifications.

This is off until you switch it on: open the menu (⋮), tap **Reminders** and switch on **Ring like an
alarm**. You can choose:

- which items ring: the items with a time, or all items with a due date (all-day items at 09:00);
- the sound, the volume (alarm or notification volume) and the vibration;
- how long it rings, from 15 sec to "Until I stop it". Then it stays in the notifications, quiet;
- whether it rings again after 5 or 10 minutes if you do not answer (at most 3 times);
- the time of the quick snooze button (5, 10, 15 or 30 minutes) and the times in the snooze sheet;
- whether the lock screen shows the item text.

The screen also shows whether Do Not Disturb lets the alarms ring (**Open settings** goes to "Override
Do Not Disturb"), and the exact reminders permission. The **Test** button rings after five seconds. The
settings belong to the phone; the web does not have them.

![The Reminders screen](images/android-remindersOn.png){ width="280" }
/// caption
The Reminders screen with “Ring like an alarm” on: which items, sound, volume, vibrate, ring for and ring again; then the quick snooze button, 15 min, and the snooze choices.
///
