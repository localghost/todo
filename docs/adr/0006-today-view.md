# ADR 6: The Today view is a switch above the list

- **Date:** 2026-10-31 (web), 2026-11-06 (Android)
- **Status:** accepted, released
- **Sources:** commits da3fc5f, 153abc6; canvas page 22; issues #7, #15
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **The view shows open items that are overdue or due today,** and done items due today if done
   items show.
2. **"Today" is the day in the time zone of the browser or the phone,** not of the server.
3. **On the web, a switch "All · Today" above the buttons** (option V1). It is easy to find, and "Next
   7 days" (#14) can be a third part later.
   - Not chosen: V2, one more button in the toolbar. On a phone the toolbar would take two lines.
   - Not chosen: V3, a link in the header. It is far from the list.
4. **On Android, the same switch under the top bar** (option A1). It costs about 50 dp of height.
   - Not chosen: A2, a calendar icon. Its meaning is less clear than the word "Today".
   - Not chosen: A3, a line in the menu. It needs two taps.
5. **On the web, the view is in the address,** so a reload or a bookmark keeps it. The Android app
   saves the choice on the phone.
6. **The counter and "Clear done" work only on the items of the view.**
7. **A new item in the view gets today as its date, all day.** The user can remove the date.
8. **Without a connection, the Android app filters the saved list on the phone.**
