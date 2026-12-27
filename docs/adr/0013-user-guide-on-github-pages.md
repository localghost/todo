# ADR 13: The user guide is on GitHub Pages, built with Zensical

- **Date:** 2026-12-26
- **Status:** accepted
- **Design:** [2026-12-26-guide-on-github-pages-design.md](../superpowers/specs/archived/2026-12-26-guide-on-github-pages-design.md)

## Context

The app rendered one Markdown file, `docs/user-guide.md` (about 6,000 words), at `/guide`. The text went
live only with a web deploy, so the Android part that `play-release` wrote waited for the next web deploy.
The page had no search, and one long page is hard to read.

## Decisions

1. **The guide is on GitHub Pages, at `https://localghost.github.io/todo/`, and the web app does not serve
   it** (owner). The repository is public, so Pages is free.
2. **The guide is published on a web deploy and on an Android release, not for each pull request**
   (owner).
3. **Zensical builds the site** (agent, approved by the owner with the design). It gives search, a side
   menu, dark mode, and a check of the links and anchors in each build. The version is pinned in
   `mise.toml`, because Zensical is still at 0.x.
4. **Two kinds of tags start the publish** (agent, approved with the design). `mise run fly:deploy` pushes
   `web-<YYYYMMDD>-<HHMM>` after a deploy that worked; `play-release` pushes `android-v<version>`. A GitHub
   Actions workflow builds `docs/guide/android/` from the newest `android-v*` tag and everything else from
   the newest `web-*` tag. So neither part publishes text that the other has not released.
5. **`/guide` and `/guide-images/...` answer 301 to the guide address** (agent, approved with the design),
   so old links keep working. The address is `guide_url` in `config.yaml`; empty means no links and no
   redirect.
6. **`/privacy` stays in the app** (agent, approved with the design). The Android app and the Google Play
   listing link to it.
7. **The guide loads no Google Fonts** (agent, approved with the design), so a reader of the guide sends
   nothing to Google. GitHub sees the reader's IP address; the privacy policy says so.

## Not chosen

- **Material for MkDocs.** Mature, but its makers promised fixes only until 2026-11-05 and now work on
  Zensical. Zensical reads the same Markdown, so a change back is small.
- **Jekyll** (built into Pages): no search without a plugin. **Hugo:** needs a third-party theme and
  more setup for the same result.
- **MkDocs served by the app at `/guide/`** (the old idea in `docs/future-work.md`): the guide would still
  wait for a web deploy, and the app's Content Security Policy blocks the theme's inline scripts.
- **Build from `main` on each deploy and release:** a web deploy would publish Android text that is not
  released, and the other way round.
- **Publish on each push to `main`:** the owner does not want this.
- **A `gh-pages` branch built on the owner's computer:** needs Python for each deploy and release.
