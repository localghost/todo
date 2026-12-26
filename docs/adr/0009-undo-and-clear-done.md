# ADR 9: Undo after one delete, a question before many

- **Date:** 2026-10-16 ("Clear done"), 2026-10-30 (Undo). Last change: 2026-10-31.
- **Status:** accepted, released
- **Sources:** commits da97d84, eb9c613, 332573e, db2f951; canvas pages 2 and 3
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **A deleted item can come back with "Undo" or Ctrl+Z.** There is no question before the delete.
   The page sends the delete to the server only when the time for Undo ends.
2. **Undo shows for 5 seconds.** First it was 8 seconds. This is the same for a deleted item, removed
   notes and a repeating item. I found no written reason for the change.
3. **"Clear done" asks first,** because it deletes many items. It works only on the items that the
   label filter or the Today view shows.
4. **"Clear done" sends the number that the question showed** (2026-10-21). If the number has changed, the server
   deletes nothing and the page asks again.
