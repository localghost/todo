# Design: the user guide on GitHub Pages

## User stories

1. As a TooDoo user, I want a guide with a search box and one page for each topic, so that I find
   the answer quickly.
2. As an Android user, I want the guide to describe the app that is on Google Play as soon as it is
   released, so that I do not wait for a web deploy.
3. As the owner, I want the guide to go live only when I deploy the web app or release the Android
   app, so that it never describes a feature that users do not have yet.

## Context

Today the app renders one Markdown file, `docs/user-guide.md` (about 6,000 words), and serves it at
`/guide`, with the screenshots at `/guide-images/`. The text goes live only with a web deploy
(`mise run fly:deploy`). The `play-release` skill updates the Android section, but that text waits
for the next web deploy.

The owner decided (2026-12-26):

- Publish the guide on GitHub Pages and remove it from the web app.
- Do not publish the guide for each pull request. Publish the web part on a web deploy and the
  Android part on an Android release.

The repository is public, so Pages works on the free plan.

**Success:** the guide is at `https://localghost.github.io/todo/`, has a search box and one page
for each topic, and changes only on a deploy or a release. Old `/guide` links still work.

**Failure, even if all else works:** the guide shows a feature that is on `main` but not deployed
or released.

## What it looks like

A static site with a side menu of the pages, a menu of the sections on the right, a search box
(Ctrl+K), and light and dark mode. On a phone the menu folds into a button. These screenshots are
from a test build of today's guide, split at the `##` headings:

- [The Labels page](/mnt/project-files/design/guide-pages/labels-page.png)
- [Search](/mnt/project-files/design/guide-pages/search.png)
- [On a phone](/mnt/project-files/design/guide-pages/phone.png)

## Decisions

Proposed by Claude, for the owner to approve with this design. The ADR
`docs/adr/0013-user-guide-on-github-pages.md` records them after the approval.

### 1. Generator: Zensical

Zensical is the new static site generator from the team that made Material for MkDocs. It has the
same look and features (search, side menu, dark mode, notes) and checks the links and the anchors
in each build. The test build of today's guide took 0.2 seconds and found one broken anchor.

Not chosen:

- **Material for MkDocs.** Mature, but in maintenance mode: its makers promised fixes only until
  2026-11-05, and new work goes into Zensical. A later move to Zensical would be easy, because
  Zensical reads the same Markdown.
- **Jekyll** (built into Pages). No search box without a plugin, and the themes are older.
- **Hugo.** Good, but needs a theme from a third party and more setup for the same result.

Zensical is still at version 0.x, so the version is pinned in `mise.toml`. The guide uses no
plugins, so a change of the generator later touches only the config file.

### 2. Pages and files

`docs/user-guide.md` becomes the folder `docs/guide/`, one page for each `##` section of today:

| Page | File |
|------|------|
| Home (what TooDoo is, links to the web app and Google Play) | `index.md` |
| Get started, Items, Order of the items, Due dates, Reminders, Labels, On a phone, Keys | `web/*.md` |
| Android app (with its section "Use the app without an account") | `android/index.md` |

The screenshots move from `docs/guide-images/` to `docs/guide/images/` (web) and
`docs/guide/android/images/` (Android). `mise run guide:shots` and `mise run android:shots` write
to the new folders. The text stays as it is, apart from links between pages.

The config file `zensical.toml` is in the repository root. The site loads no Google Fonts (it uses
the system fonts), so the guide sends nothing to Google.

### 3. Publishing: two tags, one site

A GitHub Actions workflow (`.github/workflows/guide.yml`) builds the site and publishes it to
Pages. It runs when a tag is pushed:

- `web-<date>-<time>` (for example `web-20261226-2130`): the web part changed. `mise run fly:deploy`
  makes and pushes this tag after a deploy that worked.
- `android-v<version>`: the Android part changed. `play-release` already makes and pushes this tag.

The workflow can also run by hand (button "Run workflow"), for example after a fix of the workflow.

Each run takes the newest tag of each kind and builds the site from both:

- `docs/guide/android/` from the newest `android-v*` tag,
- everything else (the home page, the web pages, `zensical.toml`) from the newest `web-*` tag.

So a web deploy never publishes unreleased Android text, and an Android release never publishes
undeployed web text. The menu comes from `zensical.toml` (web side) and lists `android/index.md`.
A new Android page goes live with its release, linked from the Android page, and gets its own
menu line with the next web deploy. (Found during the work: Zensical cannot list a folder in the
menu.)

If no `web-*` tag exists yet (before the first deploy after this change), the workflow stops with a
clear error. The first `fly:deploy` after the merge publishes the first site.

`fly:deploy` tags the commit that it deploys (`HEAD`). If the work tree has uncommitted changes,
the deploy goes on, but the task does not make a tag and says why, because the tag would not match
what is live.

Not chosen:

- **Build from `main` on each deploy and release.** Simpler, but a web deploy would publish Android
  text that is not released yet, and the other way round.
- **Publish on each push to `main`.** The owner does not want the guide to change for each pull
  request.
- **A `gh-pages` branch built on the owner's computer.** Needs Python on the computer for each
  deploy and release.

### 4. What the web app keeps and loses

- `/guide` and `/guide-images/...` answer **301** to `https://localghost.github.io/todo/`. Old
  bookmarks and links keep working. (The released Android versions do not link to `/guide`.)
- The links **Help** (main page), **Read the user guide** (log-in and sign-up pages) and
  **User guide** (account page) go to the Pages address.
- The address is a setting, `guide_url` in `config.yaml`, with
  `https://localghost.github.io/todo/` as the default. Someone who runs their own copy can point it
  at their own guide. An empty value removes the links and the redirect.
- **`/privacy` stays in the app.** The Android app and the Google Play listing link to it. The
  renderer stays for this one page; `docs/embed.go` embeds only `privacy-policy.md`.
- The guide code and its tests go: the guide part of `internal/web/guide.go`, the table of contents
  in `guide.html`, the image handler, and `guide_test.go` (link checks move to the Zensical build).

### 5. Privacy policy

GitHub hosts the guide, so GitHub sees the IP address of a reader. The privacy policy gets a line
about this, and the line "the user guide loads fonts from Google" goes, because the guide loads no
Google Fonts now.

### 6. Other changes

- `play-release`: the guide paths change to `docs/guide/android/`. The skill no longer says that
  the guide waits for a web deploy: the pushed tag publishes it. `finish` builds the guide
  (`mise run guide:build`) instead of `go test ./internal/web/`.
- New mise tasks: `guide:serve` (preview on the computer) and `guide:build` (the same check as the
  workflow). Zensical comes from mise (`pipx:zensical`), so no manual Python setup.
- `CLAUDE.md`, `README.md`, `docs/deploy.md` and `docs/android.md` describe the new place and the
  tags. `docs/future-work.md` loses the MkDocs section.

## One step for the owner

Pages must be turned on once: **Settings → Pages → Build and deployment → Source: GitHub
Actions**. A cloud session cannot change this setting.

## Out of scope

- A custom domain (for example `guide.toodoo...`). Pages supports it later with one DNS record.
- A Help link in the Android app.
- More than one language.
