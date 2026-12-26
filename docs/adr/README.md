# Decisions

This folder has the decisions about TooDoo: what was decided, why, and what was not chosen. An older
decision is often in a design document, so the second table links those. The designs are archived: they
show the original thinking and can be out of date.

The numbers are not in time order: records 2 to 12 were written later, on 2026-12-26. Small choices
about the look are only in the commits and on the design canvas.

## Records

| | Decision | Date |
|---|---|---|
| [1](0001-android-without-an-account.md) | The Android app works without an account | 2026-12-26 |
| [2](0002-order-of-the-list.md) | Two orders: by hand and by due date | 2026-10-29 |
| [3](0003-search.md) | Search in the browser, with a fuzzy match | 2026-10-30 |
| [4](0004-repeating-items.md) | A repeating item stays one item | 2026-10-30 |
| [5](0005-notes.md) | Notes open in a pop-up | 2026-10-31 |
| [6](0006-today-view.md) | The Today view is a switch above the list | 2026-10-31 |
| [7](0007-typed-due-date.md) | A due date at the end of the text, after "due" or "@" | 2026-10-31 |
| [8](0008-labels-page.md) | The Labels page is back | 2026-10-29 |
| [9](0009-undo-and-clear-done.md) | Undo after one delete, a question before many | 2026-10-30 |
| [10](0010-time-zone-of-the-browser.md) | Due dates use the time zone of the browser | 2026-10-02 |
| [11](0011-hide-done-per-user.md) | "Hide done" is a setting of the user | 2026-10-02 |
| [12](0012-settings-file.md) | The settings are in `config.yaml`, and the shortest password has 8 characters | 2026-10-02 |
| [13](0013-user-guide-on-github-pages.md) | The user guide is on GitHub Pages, built with Zensical | 2026-12-26 |

## Decisions in design documents

| Subject | Design | Changed later |
|---|---|---|
| Go, SQLite, htmx | [2026-10-01](../superpowers/specs/archived/2026-10-01-todo-app-design.md) | The JSON API came with the Android app |
| Due dates, browser notifications | [2026-10-01](../superpowers/specs/archived/2026-10-01-due-dates-design.md) | The [due date pop-up](../superpowers/specs/archived/2026-10-15-due-popup-design.md) replaced the field in edit mode |
| Accounts without email, sign-up protection | [2026-10-01](../superpowers/specs/archived/2026-10-01-users-design.md) | |
| Hosting on Fly.io | [2026-10-02](../superpowers/specs/archived/2026-10-02-hosting-design.md) | |
| Drag to change the order | [2026-10-12](../superpowers/specs/archived/2026-10-12-drag-order-design.md) | Record 2: overdue items are not at the top in the hand order |
| Labels | [2026-10-14](../superpowers/specs/archived/2026-10-14-labels-design.md), [the +](../superpowers/specs/archived/2026-10-14-label-plus-design.md) | [Color wheel](../superpowers/specs/archived/2026-10-20-label-color-wheel-design.md) in place of 8 colors; record 8 |
| Native Android app, in this repo | [2026-10-21](../superpowers/specs/archived/2026-10-21-android-app-design.md) | It is on Google Play; record 1: it works without an account |
| Android gestures | [2026-10-22](../superpowers/specs/archived/2026-10-22-android-gestures-design.md) | |
| Android: date for a new item | [2026-11-19](../superpowers/specs/archived/2026-11-19-android-add-due-design.md) | |
| Android: sort by due date | [2026-11-19](../superpowers/specs/archived/2026-11-19-android-sort-due-design.md) | |
| Android: reminders like an alarm | [2026-11-29](../superpowers/specs/archived/2026-11-29-android-alarm-reminders-design.md) | |
| User guide on GitHub Pages | [2026-12-26](../superpowers/specs/archived/2026-12-26-guide-on-github-pages-design.md) | Record 13 |

## How to add a record

The rules are in `CLAUDE.md`. Use the next number. Write the context, the decision, the reason, and what was not chosen. If the
reason is not known, say so. If a decision changes, update its record with the date.
