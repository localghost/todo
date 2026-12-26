# ADR 4: A repeating item stays one item

- **Date:** 2026-10-30. Last change: 2026-10-31.
- **Status:** accepted, released
- **Sources:** commits 88b0936, 3dfdb34; canvas page 20
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **When the user checks off a repeating item, it stays open and its date moves** (option R1). The
   list does not fill with done copies.
   - Not chosen: R2, the item becomes done and a copy gets the next date. It would show when the
     user did it.
2. **Four rules: every day, week, month or year.** A repeat needs a due date. If the user removes the
   date, the repeat goes too.
3. **The next date is always after today.** Missed days are skipped.
4. **A monthly or yearly rule keeps its day.** After 31 January comes the last day of February, and
   then 31 March.
5. **The server calculates the next date,** so all clients get the same result.
6. **The page draws the "Repeat" list itself** (2026-10-31). Firefox draws a `<select>` in the style
   of the system, and CSS cannot change it.

The Android app does not show or set the rule yet, but a repeating item works there.
