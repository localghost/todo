# ADR 7: A due date at the end of the text, after "due" or "@"

- **Date:** 2026-10-31. Last change: 2026-11-19.
- **Status:** accepted, released
- **Sources:** commits 5695cad, 0eebbae; canvas page 10; issues #6, #13
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **The app finds a date only after the word "due" or the sign "@", and only at the end of the
   text.** Other text then never becomes a date by mistake.
2. **Only strict forms count:** today, tomorrow, a weekday, a date, a time, or a day with a time.
3. **A blue dotted line marks the words** (option H2). It is quieter than a background.
   - Not chosen: a blue background. It is easier to see.
   - Not chosen: only another text color. It is weak for some color-blind users.
4. **The × on the date button says no.** The words then stay in the text.
5. **The last action wins** if the user types a date and also picks one in the calendar.
6. **A date of this year that has passed is overdue,** not a date of the next year.
7. **The test cases are in one JSON file,** and the Android app uses the same cases (since 2026-11-19).

On Android the words are blue and underlined, because Compose cannot draw a dotted line there. The
app also has a "Date" chip with quick choices, see the
[design](../superpowers/specs/archived/2026-11-19-android-add-due-design.md).
