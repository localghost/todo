# ADR 3: Search in the browser, with a fuzzy match

- **Date:** 2026-10-30
- **Status:** accepted, released
- **Sources:** commit 88b0936; canvas page 19
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **The search button is next to the buttons above the list, and the field opens there** (option A).
   The add field then stays at its place. The key "/" also opens it.
   - Not chosen: B, a button in the header. Two similar fields would be above the list.
2. **The match is fuzzy** (option M2). The typed letters must come in this order, but other letters
   can be between them. The search ignores upper and lower case, and Polish letters match plain
   ones.
   - Not chosen: M1, each word must be in the text. It was the recommended option, because its
     result is easier to predict. I found no written reason for the choice of M2.
3. **The search runs only in the browser.** It does not change items, so it needs no request.
4. **The search is not saved.** After a reload, the list shows all items.
5. It looks in the text, the label names and, since 2026-10-31, the notes.

The Android app has no search yet.
