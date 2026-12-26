# ADR 5: Notes open in a pop-up

- **Date:** 2026-10-31
- **Status:** accepted, released
- **Sources:** commits 74f4dc6, 37c8e4a, db2f951; canvas page 21; issue #4
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **A notes icon or a "notes" chip on the row opens a pop-up** (option N2). The rows stay short.
   - Not chosen: N1, the first line of the notes under the title. It was the recommended option,
     because the user sees the text at once. I found no written reason for the choice of N2.
2. **Plain text with links.** Only `http://` and `https://` links work. There is no other format.
3. **At most 2,000 characters.**
4. **The add form has no field for notes.** The user adds them later.
5. **The × on the chip removes the notes at once, with "Undo"** (option X1). Notes can be long, so a
   click by mistake must not lose them.
   - Not chosen: X2, no Undo. A click by mistake would lose the notes.
   - Not chosen: X3, a question first. It needs two clicks each time.

The Android app does not show notes yet.
