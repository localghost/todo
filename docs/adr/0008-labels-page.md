# ADR 8: The Labels page is back

- **Date:** 2026-10-29
- **Status:** accepted, released
- **Sources:** commits 3838cde, 2d0dda2, a316d37; canvas page 16
- **Written:** 2026-12-26, after the release, from the commits and the design canvas

## Context

On 2026-10-20 the Labels page was removed, and the label list of an item did everything. See the
[design of the label list](../superpowers/specs/archived/2026-10-20-label-list-manage-design.md). On
2026-10-29 the page came back.

## Decisions

1. **One page to create, color and delete labels.** It also shows how many items use each label.
2. **The link is in the header** (option E1), at the same place on every page.
   - Not chosen: E2, a button in the toolbar. The toolbar would get one more button.
3. **The label list of an item only picks and creates labels** (option P2). There is one place to
   change a color or delete a label, and the list is simpler.
   - Not chosen: P1, the list keeps everything. Two places would do the same.
4. **The field "New label" only creates.** Typing does not hide lines. An existing name gets an
   error message.
5. **The user cannot rename a label.**
