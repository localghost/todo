# Due dates

Under its text, an item without a date has a small calendar icon.

1. Click the calendar icon. A pop-up opens.
2. Pick a day.
3. If you want a time, type it in the second field. Type only the digits: `1430` becomes 14:30.
   The app uses the 24-hour clock.
4. Click **Save**.

![The due date pop-up](../images/due-popup.png)
/// caption
The due date pop-up of the item “Send the invoice”, with the day, the time 10:00 and Save.
///

- If you leave the time empty, the item is due all day.
- After Save, the chip shows the date, for example "Tomorrow, 10:00". It is red when the item is
  overdue.
- To change a date, click the chip.
- To remove a date, point at the chip and click the × that shows in it.
- Esc closes the pop-up and does not save.

The app shows the times in the time zone of your browser.

## Repeat an item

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

![A repeating item](../images/repeat.png)
/// caption
The item “Send the invoice” after a check: the date chip with ↻ shows the next date, and under it is the line “Done. Next time: …” with Undo.
///

## Overdue items

When the due time passes, the date text becomes red ("Overdue since …"), and the postpone buttons
show. In **Sort by hand** the item stays at its place. In **Sort by due date** it moves to the
top of the list.

## Show only the items for today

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

![The Today view](../images/today.png)
/// caption
The switch “All · Today” with “Today” chosen: only the overdue item shows, and under the add field the date “Today” is set for a new item.
///
