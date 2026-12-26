# ADR 10: Due dates use the time zone of the browser

- **Date:** 2026-10-02
- **Status:** accepted, released
- **Sources:** commits e451c19, 2108193
- **Written:** 2026-12-26, after the release, from the implementation plan and the commits

## Context

The server stores due dates in UTC. Before, it read and showed them in its own time zone. The owner
wanted the local time of the browser.

## Decisions

1. **The browser sends its time zone in the cookie `todo_tz`** (owner). A due date shows the same moment
   in each time zone.
2. **Without a valid cookie, the server uses its own time zone.** A wrong value never gives an error
   page.
3. **An all-day item is due at 09:00 in the time zone where the user saved it.** The app stores this as
   a moment in UTC. In a time zone far to the west, the item can show the day before. This was
   accepted.
4. **If the time zone has changed, the list page loads again once.** It never loads in a loop.
