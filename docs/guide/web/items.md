# Items

![The list with items, due dates and labels](../images/list.png)
/// caption
The list with five items. The first item is overdue and has the postpone buttons. The last item is done.
///

## Add an item

1. Type the task in the field "What needs to be done?".
2. If you want a due date, click the calendar icon under the field. Pick the day and, if you
   want, the time, then click **Save**. In place of the icon, a button shows the date. To remove
   the date, point at that button and click the × that shows in it.
3. If you want labels, click the **+** under the field. Click a label name to select it, or type
   a new name to create a label. The selected labels show before the +, each with an ×.
4. Press Enter or click **Add**. The item goes to the end of the list, also if its due date has
   already passed. If the list is sorted by due date, the item goes to its place in that order.
   The date and the labels under the field then clear.

![The add field with a due date and two labels](../images/add-form.png)
/// caption
The add field with the text “Pay the rent”. Under it, the due date button shows “Tomorrow, 10:00”, then the selected labels “home” and “urgent”, then the +.
///

### Type the due date

You can also type the due date at the end of the text, after the word "due" or the sign "@".
For example: "Call the dentist due tomorrow 10:00" or "Pay the rent @12 Nov".

- A blue dotted line marks the words that give the date. The due date button under the field
  shows the date.
- Press Enter or click **Add**. The item gets the date, and its text does not have these words.
- If the words must stay text, click the × in the due date button. The app does not take the
  same words again. A date that you then pick with the calendar icon also counts in place of
  the typed one.
- If the date has passed, the due date button is red.

![A due date typed in the add field](../images/typed-due.png)
/// caption
The add field with the text “Call the dentist due tomorrow 10:00”. A dotted line is under “due tomorrow 10:00”, and the due date button shows “Tomorrow, 10:00”.
///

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

## Edit an item

1. Click the text of the item. The text becomes a field.
2. Change the text.
3. Press Enter to save, or Esc to cancel. If you click somewhere else, the app saves the text.

![An item in edit mode](../images/edit.png)
/// caption
The item “Water the plants” in edit mode. Under the field is the hint “Enter to save · Esc to cancel”.
///

## Notes on an item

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

![The notes of an item](../images/notes.png)
/// caption
The notes of “Call the dentist”: a name, a phone number and a link, with the button Edit under them.
///

The notes have at most 2,000 characters. The app keeps the line breaks, but no other
formatting (for example, no bold text). The notes stay with the item when you change its
text, its date or its labels, and when a repeating item moves to its next date.

## Check off and delete

- Click the box on the left of an item to mark it done. Click it again to mark it not done.
- Click the × on the right of an item to delete it. A gray line with **Undo** shows in its
  place. To get the item back, click **Undo** or press Ctrl+Z. The app deletes the item after 5
  seconds, or before your next change.

## Done items

Above the list, the app shows how many items are open and how many are done, for example
"4 open · 1 done". Before your first item, the counter and the buttons do not show.

- **Hide done** hides the done items. **Show done** shows them again. The app remembers your
  choice.
- **Clear done** deletes all done items. The app asks first, because you cannot undo it. If the
  number of done items changes before you click **Delete** (for example in another tab), the
  app deletes nothing and asks again with the new number. If the list shows only the items of
  one label, **Clear done** deletes only the done items with that label.

![The question of Clear done](../images/clear-done.png)
/// caption
The question after a click on Clear done. “Delete 1 item” deletes the done items. Cancel keeps them.
///

## Search the items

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

![Search](../images/search.png)
/// caption
The search field with “pl”: the list shows “Water the plants” and “Plan the team meeting”, and the matching letters are yellow.
///
