# ADR 2: Two orders: by hand and by due date

- **Date:** 2026-10-29. Last change: 2026-11-19.
- **Status:** accepted, released
- **Sources:** commits a5021bb, ea45790, 84d8980, 5961ecb; canvas page 14; issues #1, #17
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Decisions

1. **The user can switch between the hand order and the due date order.** The due date order is:
   overdue items, then the nearest date, then items without a date. Equal items keep the hand
   order.
2. **One button in the toolbar, with no highlight** (option A). Its text says what a click does. The
   gray line under the toolbar already says that the list is sorted.
   - Not chosen: B, a switch with two parts. It takes more space, and two lines on a phone.
   - Not chosen: C, an icon with a menu. It takes two clicks and is less clear than text.
3. **The server keeps the choice for each account.** Since 2026-11-19 the Android app uses the same
   setting, so both show the same order.
4. **In the due date order, the user cannot move items.** The server refuses a move.
5. **In the hand order, an overdue item stays at its place** (2026-10-30). This replaces the rule of
   the [drag order design](../superpowers/specs/archived/2026-10-12-drag-order-design.md), where overdue
   items were always at the top. The due date order now does that.
6. **The rows slide to their new places in 0.7 seconds.** First it was 0.3 seconds. The slower slide
   is easier to follow. With "reduce motion", the list changes at once.
