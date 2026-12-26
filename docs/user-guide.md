# User guide

TooDoo is a small to-do list for the browser and for Android phones. This guide shows how to use
it: items, their order, due dates, reminders and labels. Open the app at https://toodoo.fly.dev.

## Get started

You can use TooDoo with an account, in the browser and on your phone. On an Android phone you can
also [use it without an account](#use-the-app-without-an-account).

### Create an account

1. Open https://toodoo.fly.dev and click **Sign up**.
2. Type a username: 3 to 32 letters, digits, `-` or `_`.
3. Type a password. The page shows the shortest length that it accepts.
4. Click **Create account**. Your list opens.

There is no email address. If you forget your password, ask the admin of the app.

### Log in and log out

1. Type your username and password. **Show** next to the password shows what you typed.
2. If you use your own computer, select **Keep me logged in**. Then you stay logged in for 30
   days. You can be logged in on at most 20 devices or browsers at the same time. A new login
   ends the oldest one.
3. Click **Log in**.

![The login page](guide-images/login.png "the login page with the fields Username and Password, the box “Keep me logged in”, the link to Sign up, and the links to the user guide and the privacy policy.")

To log out, click **Log out** at the top right of your list. On a phone, **Log out** is on the
**Account** page.

The top right of your list also has the links **Labels** (see "The Labels page"), **Help** (this
guide) and **Account**.

### Your account

Click **Account** at the top right of your list. On the Account page you can:

- Change your password. You must type your current password first. After the change, the app
  logs you out on your other devices. After 5 wrong current passwords, wait 15 minutes before
  you try again.
- Delete your account. Type your username to confirm. This deletes your username, your
  password, all your items and labels, and all your logins at once. You cannot undo it. The
  daily backups of the server keep this data for up to 5 more days. After that, it is gone.

If you use only the Android app, delete your toodoo account on the web: log in at
https://toodoo.fly.dev, click **Account**, and type your username to confirm. The Android app
has no delete button.

The privacy policy at https://toodoo.fly.dev/privacy tells you which data the app stores, why,
and for how long. The login, sign-up and Account pages link to it.

## Items

![The list with items, due dates and labels](guide-images/list.png "the list with five items. The first item is overdue and has the postpone buttons. The last item is done.")

### Add an item

1. Type the task in the field "What needs to be done?".
2. If you want a due date, click the calendar icon under the field. Pick the day and, if you
   want, the time, then click **Save**. In place of the icon, a button shows the date. To remove
   the date, point at that button and click the × that shows in it.
3. If you want labels, click the **+** under the field. Click a label name to select it, or type
   a new name to create a label. The selected labels show before the +, each with an ×.
4. Press Enter or click **Add**. The item goes to the end of the list, also if its due date has
   already passed. If the list is sorted by due date, the item goes to its place in that order.
   The date and the labels under the field then clear.

![The add field with a due date and two labels](guide-images/add-form.png "the add field with the text “Pay the rent”. Under it, the due date button shows “Tomorrow, 10:00”, then the selected labels “home” and “urgent”, then the +.")

#### Type the due date

You can also type the due date at the end of the text, after the word "due" or the sign "@".
For example: "Call the dentist due tomorrow 10:00" or "Pay the rent @12 Nov".

- A blue dotted line marks the words that give the date. The due date button under the field
  shows the date.
- Press Enter or click **Add**. The item gets the date, and its text does not have these words.
- If the words must stay text, click the × in the due date button. The app does not take the
  same words again. A date that you then pick with the calendar icon also counts in place of
  the typed one.
- If the date has passed, the due date button is red.

![A due date typed in the add field](guide-images/typed-due.png "the add field with the text “Call the dentist due tomorrow 10:00”. A dotted line is under “due tomorrow 10:00”, and the due date button shows “Tomorrow, 10:00”.")

After "due" or "@", the app knows these forms. Upper and lower case are the same.

| Form | Examples |
|---|---|
| A day | today, tomorrow, a weekday (friday or fri: the next Friday) |
| A date | 12 Nov, Nov 12, 12.11, 12.11.2027, 12 Nov 2027 |
| A time | 10:00, 9:30 (alone it means today) |
| A day or a date with a time | tomorrow 10:00, fri 9:30, 12 Nov 14:00 |

The date words must be at the end of the text, with no word after them. A number without a dot
or a colon ("due 10") is not a date. If the app is not sure, it keeps the words as text.

An item text has at most 500 characters. You can have at most 5,000 items, done or not.

If nothing on the page has the focus, you can start to type at once. The text goes into the
add field.

### Edit an item

1. Click the text of the item. The text becomes a field.
2. Change the text.
3. Press Enter to save, or Esc to cancel. If you click somewhere else, the app saves the text.

![An item in edit mode](guide-images/edit.png "the item “Water the plants” in edit mode. Under the field is the hint “Enter to save · Esc to cancel”.")

### Notes on an item

An item can have notes: a longer text, for example an address, a phone number or a link.

1. Click the notes icon (three short lines) next to the calendar icon of the item. A pop-up
   with a field opens.
2. Type the notes. Enter makes a new line.
3. Click **Save**, or press Ctrl+Enter (⌘+Enter on a Mac). Esc closes the pop-up without
   saving.

An item with notes shows a gray **notes** chip in place of the icon. Click it to read the
notes. A link that starts with http:// or https:// opens in a new tab. To change the notes,
click **Edit**.

To remove the notes, point at the **notes** chip and click the × that shows in it. "Notes
removed." with **Undo** shows at the end of the row. To get the notes back, click **Undo** or
press Ctrl+Z. After 5 seconds, **Undo** goes away.

![The notes of an item](guide-images/notes.png "the notes of “Call the dentist”: a name, a phone number and a link, with the button Edit under them.")

The notes have at most 2,000 characters. The app keeps the line breaks, but no other
formatting (for example, no bold text). The notes stay with the item when you change its
text, its date or its labels, and when a repeating item moves to its next date.

### Check off and delete

- Click the box on the left of an item to mark it done. Click it again to mark it not done.
- Click the × on the right of an item to delete it. A gray line with **Undo** shows in its
  place. To get the item back, click **Undo** or press Ctrl+Z. The app deletes the item after 5
  seconds, or before your next change.

### Done items

Above the list, the app shows how many items are open and how many are done, for example
"4 open · 1 done". Before your first item, the counter and the buttons do not show.

- **Hide done** hides the done items. **Show done** shows them again. The app remembers your
  choice.
- **Clear done** deletes all done items. The app asks first, because you cannot undo it. If the
  number of done items changes before you click **Delete** (for example in another tab), the
  app deletes nothing and asks again with the new number. If the list shows only the items of
  one label, **Clear done** deletes only the done items with that label.

![The question of Clear done](guide-images/clear-done.png "the question after a click on Clear done. “Delete 1 item” deletes the done items. Cancel keeps them.")

### Search the items

1. Click the magnifying glass (⌕) left of **Sort by due date**, or press `/`. A search field
   opens above the list.
2. Type a part of a word, for example "pl". The list shows only the items that match, and the
   matching letters are yellow. The counter says how many items match, for example "2 of 5
   items match".
3. To see all items again, press Esc or click the × in the field.

- The letters that you type must come in this order in the text, but other letters can be
  between them. So "jul" finds "Julek", and also "January telephone bill".
- Upper and lower case do not matter, and neither do Polish letters: "zolw" finds "żółw".
- The search also looks at the label names and the notes of the items. If the match is in the
  notes, the **notes** chip of the item gets a yellow edge.
- The search covers the items that the list shows. With **Hide done** on, it does not find
  done items. With a label filter, it finds only the items with that label.
- While the search is open, you cannot drag the items. A new item that you add shows in the
  list, also if it does not match.

![Search](guide-images/search.png "the search field with “pl”: the list shows “Water the plants” and “Plan the team meeting”, and the matching letters are yellow.")

## Order of the items

You put the items in order by hand:

- Drag an item by its grip (⋮⋮) on the left to a new place.
- With the keyboard: press Tab until the grip has the focus, then press the up arrow or the down
  arrow.

An overdue item stays where you put it, and you can move it like any other item. To see the
overdue items at the top, use **Sort by due date**.

### Sort by due date

Click **Sort by due date** above the list. The rows slide to their new places, so you can see
where each item goes. The order is then:

1. The overdue items, the most overdue first.
2. The other items with a due date, the earliest date first. An item that is due all day comes
   after the items with a time on that day.
3. The items without a due date.

Items with the same due date, and the items without a due date, keep your order. Done items keep
their place in this order too.

In this order the grips go away, and you cannot drag items. The rows move to the left, so no
empty space stays. A gray hint under the buttons says "Sorted by due date. To drag items, click
“Sort by hand”". A new item, or an item with a new due date, goes to its place at once.

Click **Sort by hand** to go back. Your order by hand is still there. The app remembers your
choice, also on your other computers.

![The list sorted by due date](guide-images/sort-due.png "the list sorted by due date. The item due in 3 days is now above the item without a date, and the rows have no grips.")

## Due dates

Under its text, an item without a date has a small calendar icon.

1. Click the calendar icon. A pop-up opens.
2. Pick a day.
3. If you want a time, type it in the second field. Type only the digits: `1430` becomes 14:30.
   The app uses the 24-hour clock.
4. Click **Save**.

![The due date pop-up](guide-images/due-popup.png "the due date pop-up of the item “Send the invoice”, with the day, the time 10:00 and Save.")

- If you leave the time empty, the item is due all day.
- After Save, the chip shows the date, for example "Tomorrow, 10:00". It is red when the item is
  overdue.
- To change a date, click the chip.
- To remove a date, point at the chip and click the × that shows in it.
- Esc closes the pop-up and does not save.

The app shows the times in the time zone of your browser.

### Repeat an item

An item with a due date can repeat: every day, every week, every month or every year.

1. Click the calendar icon or the date chip of the item.
2. In the pop-up, choose the rule in the list **Repeat**, for example "Every week".
3. Click **Save**. The date chip shows ↻.

When you check off a repeating item, it stays open, and its date moves to the next time. A
gray line under the item says "Done. Next time: …". To put the old date back, click **Undo**
in this line within 5 seconds.

- The next date is always after today. If you check off an item late, the app skips the times
  that you missed. If you check it off early, the next time comes after the date that it had.
- The time of the item stays.
- "Every month" on the 31st uses the last day of a shorter month, for example 28 February, and
  then the 31st again. "Every year" on 29 February uses 28 February in other years.
- To stop the repeat, choose "Never". If you remove the date, the repeat goes too.
- You can also choose the repeat for a new item, in the pop-up of the calendar icon under the
  add field.

![A repeating item](guide-images/repeat.png "the item “Send the invoice” after a check: the date chip with ↻ shows the next date, and under it is the line “Done. Next time: …” with Undo.")

### Overdue items

When the due time passes, the date text becomes red ("Overdue since …"), and the postpone buttons
show. In **Sort by hand** the item stays at its place. In **Sort by due date** it moves to the
top of the list.

### Show only the items for today

Above the buttons over the list is the switch **All · Today**. Click **Today** to see only these
items:

- the items that are overdue,
- the items that are due today, at any time,
- the done items that were due today, while "Show done" is on.

The other items do not show, but they stay in your list. Click **All** to see all items again.

- Under the add field, the date "Today" is already set. So a new item that you add here shows in
  the view. Click its × if the new item must not have a date.
- The counter, "Clear done" and "Sort by due date" work on the items of the view. "Clear done"
  deletes only the done items that the view shows.
- The view works with a label. Click a label on an item, and the list shows the items with that
  label that are overdue or due today.
- At midnight, the view changes by itself.
- The address of the view is `/?due=today`, so you can bookmark it.

![The Today view](guide-images/today.png "the switch “All · Today” with “Today” chosen: only the overdue item shows, and under the add field the date “Today” is set for a new item.")

## Reminders

The browser can show a notification when an item is due.

1. When you have an item with a due date, the list shows **Turn on notifications**. Click it.
2. The browser asks for permission. Click **Allow**.

The app shows each notification only one time, also if you have more than one tab open. If the
list says "Notifications are blocked in your browser settings", allow notifications for this
site in your browser settings.

### Postpone

An overdue item shows the buttons **+5 min**, **+10 min**, **+15 min** and **+30 min**. Click one
to move the due time to that many minutes from now.

![An overdue item with the postpone buttons](guide-images/overdue.png "an overdue item. The red chip shows since when it is overdue. Under it are the four postpone buttons.")

## Labels

Labels such as "work" or "home" put your items into groups. Each label has a color.

### Add and remove labels

1. Click the small **+** under the text of an item. The label list opens.
2. Click a label name to add it to the item. A check shows on its line.
3. Click a name with a check to remove that label from the item.
4. The list stays open, so you can click more names. Press Esc or click outside the list to close
   it.

![The label list](guide-images/label-list.png "the label list of the item “Send the invoice”. The item has the label “work”, so “work” has a check.")

To find a label, type a part of its name in the search field at the top of the list. The last
line, **Manage labels…**, opens the Labels page.

You can also remove a label from an item without the list: point at the label on the item and
click its ×. On a phone the × always shows.

### Create a label for an item

1. In the label list, type the name of the new label.
2. The last label line shows **Create “name”**. Its color circle shows the color that the label
   will get. To pick another color, click the circle first, then use the color wheel (see below).
3. Click **Create “name”**. The app makes the label and adds it to the item.

### The Labels page

Click **Labels** at the top right of your list, or **Manage labels…** in a label list. The
Labels page shows all your labels. Each line has the color circle, the name, the number of items
with the label, and an ×. Click a name to show only the items with that label.

![The Labels page](guide-images/labels-page.png "the Labels page with the field “New label”, the button Create, and the labels “home”, “urgent” and “work”, each with its color circle, the number of items and an ×.")

- **Create a label:** type its name in the field "New label" and click **Create**, or press
  Enter. To pick its color first, click the color circle at the start of the field. If you have
  a label with this name already, the page says so.
- **Change a color:** click the color circle of a label. A pop-up with a color wheel opens under
  the circle. Click or drag on the wheel. The angle sets the color, and the distance from the middle sets how
  strong it is. You can also use the arrow keys. Click **Done** to save the color, or **Cancel**
  to keep the old color. Esc or a click outside the pop-up also keeps the old color.
- **Delete a label:** click the × of its line. The page asks "Delete “name”?" and shows how many
  items use the label. Click **Delete**. The app removes the label from all items. The items stay.

![The color wheel](guide-images/color-wheel.png "the color wheel of the label “work” on the Labels page. The small circle is the current color. Preview shows the label with it.")

![The question before a label is deleted](guide-images/label-delete.png "the question before the label “urgent” is deleted. One item has this label. The item stays.")

### Show only the items of one label

Click a label on an item. The list shows only the items with that label, and the top of the list
shows "Label: name". Under the add field this label is already selected, so a new item that you
add here gets it. Click its × if the new item must not have this label.

To see all items again, click the × next to "Label: name".

![The list with only the items of one label](guide-images/filter.png "only the items with the label “work”. “Label: work” has an × that shows all items again.")

### Limits

- A label name has at most 30 characters and no comma.
- An item has at most 5 labels.
- You can have at most 50 labels.

## On a phone

The app works in the browser of a phone. On a narrow screen:

- The top of the list shows only the links **Labels**, **Help** and **Account**. **Log out** is
  on the Account page.
- In the due date pop-up, the time field is under the date field.

On a touch screen:

- The calendar icon, the notes icon and the + of an item are larger, and the × on a date, a
  label or the **notes** chip always shows.
- The calendar icon and the + under the add field are larger, and the × in the due date button
  always shows.
- In the label list, the due date pop-up and the notes pop-up, the lines, the fields and the
  buttons are larger.
- On the Labels page, the × of a label and the color circles are larger.

![The list on a phone](guide-images/phone.png "the list in the browser of a phone, 375 pixels wide. The × on each label always shows.")

## Android app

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

![The list in the Android app](guide-images/android-list.png "the list in the Android app, with five open items and one done item. The tag button at the top opens the label list.")

![The Today view in the Android app](guide-images/android-listToday.png "the switch “All · Today” under the top bar, with “Today” chosen: only the overdue item and the item due today show.")

![The list sorted by due date in the Android app](guide-images/android-listSortDue.png "the button “By due date” on light blue, right of the switch “All · Today”. The overdue item is first, then the items by date, then the items without a date.")

![The item sheet](guide-images/android-itemSheet.png "the item sheet of “Send invoice to Kowalski”. The labels “money” and “work” are selected, and the others follow.")

![The label list from the item sheet](guide-images/android-labelPicker.png "the label list from “All labels” in the item sheet. The search “he” finds two labels, and “Create” can make “he”.")

![The label list from the top bar](guide-images/android-labelPickerFilter.png "the label list from the tag button at the top. A tap on a label shows only its items.")

![Adding an item with labels](guide-images/android-addLabelsKeyboard.png "the Android app while you add an item. The keyboard is open, and the row of chips is between the add field and the keyboard: first “Date”, then the labels. “home” and “health” are selected.")

![A due date typed in the add field](guide-images/android-addDueKeyboard.png "the add field with the text “Call the dentist due tomorrow 10:00”. The words “due tomorrow 10:00” are blue and underlined, and the first chip shows “Tomorrow, 10:00 ×”.")

![The Reminders screen](guide-images/android-remindersOn.png "the Reminders screen with “Ring like an alarm” on: which items, sound, volume, vibrate, ring for and ring again; then the quick snooze button, 15 min, and the snooze choices.")

![The snooze sheet](guide-images/android-snoozeSheet.png "the sheet that “Snooze…” opens: 10 min, 30 min, 1 hour, 3 hours, 6 hours, Tomorrow 9:00, and “Pick a time…” across the bottom.")

### Use the app without an account

On the start screen, tap **Use without an account**. The app shows what this means. Tap **Start**, and
your list opens.

![The start screen](guide-images/android-start.png "the start screen of the Android app. “Use without an account” is the main button, and “Log in or sign up” is below it.")

- **Your list stays on your phone.** The app makes no internet connection, and nobody else gets your
  list. It also works in airplane mode.
- **There is no copy of the list.** If you uninstall the app or lose the phone, the list is gone.
- **You cannot move the list to an account later.**
- Items, due dates, labels, the Today view, the sort button and the reminders work as described
  above. You do not see the list on the web, and nothing in the app needs a connection. You cannot
  set a repeat.
- The line under "TooDoo" says **on this phone**.

![The list without an account](guide-images/android-listLocal.png "the list in the Android app without an account. The line at the top says “5 open · 1 done · on this phone”.")

To change to an account, open the ⋮ menu and tap **Use with an account…**, then **Go to log-in**. Your
list stays on the phone, but its reminders stop, and the account does not get a copy.

To open the list again, log out if you are logged in. Then tap the back arrow on the login screen
and tap **Use without an account**. The list and its reminders come back.

## Keys

| Where | Key | What it does |
| --- | --- | --- |
| Anywhere in the list | A letter or a digit | Starts a new item in the add field |
| Add field | Enter | Adds the item |
| Item in edit mode | Enter | Saves the text |
| Item in edit mode | Esc | Cancels the change |
| Anywhere in the list | / | Opens the search |
| Search field | Esc | Closes the search and shows all items |
| Grip (⋮⋮) | Up arrow, down arrow | Moves the item |
| List, after a delete | Ctrl+Z | Brings the deleted item back (while **Undo** shows) |
| List, after the notes are removed | Ctrl+Z | Brings the notes back (while **Undo** shows) |
| Due date pop-up | Enter | Saves the date |
| Due date pop-up | Esc | Closes the pop-up |
| Repeat list of the due date pop-up | ↓ or ↑ | Opens the list, then moves between the rules |
| Repeat list of the due date pop-up | Enter or Space | Chooses the rule |
| Repeat list of the due date pop-up | Esc | Closes the list; the pop-up stays open |
| Notes pop-up, field | Enter | Makes a new line |
| Notes pop-up, field | Ctrl+Enter (⌘+Enter on a Mac) | Saves the notes |
| Notes pop-up | Esc | Closes the pop-up without saving |
| Label list, search field | Down arrow | Goes to the first label name |
| Label list | Up arrow, down arrow | Moves between the label names |
| Label list, search field | Enter | Adds or removes the first label, or creates the typed label |
| Label list | Esc | Closes the list |
| Color wheel | Arrow keys | Changes the color |
| Color wheel | Enter | Done |
| Color wheel | Esc | Cancel |
