# Plan: the user guide on GitHub Pages

Design: [2026-12-26-guide-on-github-pages-design.md](../specs/2026-12-26-guide-on-github-pages-design.md).
Decision: [ADR 13](../../adr/0013-user-guide-on-github-pages.md).

1. Split `docs/user-guide.md` into `docs/guide/` (index, `web/*.md`, `android/index.md`); move the
   images to `docs/guide/images/` and `docs/guide/android/images/`; screenshot titles become
   captions; links between sections become links between pages.
2. `zensical.toml` in the repo root; `site/` in `.gitignore`; mise tools `pipx:zensical` (pinned),
   tasks `guide:build` (strict) and `guide:serve`.
3. `.github/workflows/guide.yml`: on `web-*` and `android-v*` tags and by hand; assemble the newest
   web tag with `docs/guide/android/` from the newest Android tag; build strict; deploy to Pages.
4. `fly:deploy` pushes a `web-<YYYYMMDD>-<HHMM>` tag after a deploy that worked, unless the work
   tree is dirty.
5. Web app: `guide_url` in `config.yaml` (default `https://localghost.github.io/todo/`); `/guide`
   and `/guide-images/` answer 301 to it; links point to it; empty means no links and 404. Remove
   the guide rendering; `/privacy` stays. Tests.
6. Screenshot tasks write to the new folders.
7. Privacy policy, `play-release`, `CLAUDE.md`, `README.md`, `docs/deploy.md`, `docs/android.md`,
   `docs/future-work.md`.
8. Before the merge: archive the design, delete this plan.
