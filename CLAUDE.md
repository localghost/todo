# Project rules for coding agents

## README

- Keep `README.md` up to date. When a change adds, removes, or changes a feature that a user
  can see, update the "What it does" list in the same branch, before the merge.
- When a change affects how to run or deploy the app (flags, `config.yaml`, Go version, Fly
  app name or address), update "Run it yourself" and the app link too.
- Keep the README short: a summary, the link to the deployed app, and short sections. Details
  belong in `docs/`.

## User guide

- The user guide is in `docs/guide/` (web pages in `web/`, the Android page in `android/`). It is
  a site on GitHub Pages, built with Zensical (`zensical.toml`, ADR 13). When a change adds,
  removes, or changes a feature that a user can see, update the guide in the same branch, before
  the merge. Run `mise run guide:build`: it stops on a broken link or image.
- If the change alters a screen that a guide screenshot shows, run `mise run guide:shots` (web,
  into `docs/guide/images/`) or `mise run android:shots` (into `docs/guide/android/images/`) and
  commit the new images. Do not edit the images by hand.
- The guide goes live only with a web deploy (tag `web-*`, pushed by `mise run fly:deploy`) or an
  Android release (tag `android-v*`, pushed by `play-release`), not with a merge.

## Order of the work

1. **Design:** the owner approves it.
2. **ADRs:** if the design makes or changes a real choice, add or update the records.
3. **Plan:** it follows the design and the ADRs, and links to them.
4. **Implementation:** it starts only when the necessary ADRs are up to date. If a decision changes
   during the work, or a new one is needed, update the ADR first and then the code.
5. **Before the merge:** archive the design and delete the plan.

A design without a real choice needs no ADR. A small fix needs no design, ADR or plan.

## Designs

- Write each new design in `docs/superpowers/specs/`.
- Start each design with 2 or 3 user stories, so that it is clear what we build and for whom. Use the
  form "As a <kind of user>, I want <what>, so that <why>."
- When a design is implemented, move it to `docs/superpowers/specs/archived/` in the same branch,
  before the merge. Update the links to it.
- Do not update an archived design when a later feature changes the app. It shows the original
  thinking and can be out of date. For the current state, read the code, the guide and the ADRs.

## Plans

- Write an implementation plan in `docs/superpowers/plans/` and commit it while the work is running.
- When the plan is implemented, delete it in the same branch, before the merge. It stays in the git
  history. If a decision is only in the plan, it is missing in an ADR: add it before you write the
  code for it.

## Decisions (ADRs)

- Keep the decisions in `docs/adr/`, one file for each subject. `docs/adr/README.md` is the index.
- When a feature or a change needs a real choice, add or update a record before the implementation
  starts. Write the context, the decision, the reason, and the options that were not chosen.
- Say who decided: the owner, or the agent with the owner's approval. If the reason is not known, say
  so. Do not invent one.
- When a later change replaces a decision, update its record with the date and the new decision,
  before the code changes.
