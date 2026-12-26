# ADR 11: "Hide done" is a setting of the user

- **Date:** 2026-10-02
- **Status:** accepted, released
- **Sources:** commits 6d07fe9, 489b393
- **Written:** 2026-12-26, after the release, from the implementation plan and the commits

## Context

Before, the state was in the address (`?hide_done=1`). It was lost after a log-in, on another device
and with a bookmark of the plain address. A request that did not send it got a wrong answer.

## Decisions

1. **The server stores the state for each user** (owner). It is the same in each tab and on each
   device.
   - Not chosen: keep it in the address, for the reasons above.
2. **An old bookmark with `?hide_done=1` still opens the list.** The saved state wins.

The label filter and the Today view are different: they stay in the address, so a bookmark keeps
them. See the [design of the labels](../superpowers/specs/archived/2026-10-14-labels-design.md) and
[ADR 6](0006-today-view.md).
