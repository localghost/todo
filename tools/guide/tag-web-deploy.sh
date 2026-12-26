#!/usr/bin/env bash
# Runs after `fly deploy` in `mise run fly:deploy`: tags the deployed commit
# web-<YYYYMMDD>-<HHMM> and pushes the tag. The push publishes the web part
# of the user guide on GitHub Pages (.github/workflows/guide.yml, ADR 13).
set -euo pipefail
cd "$(dirname "$0")/../.."

if ! git diff --quiet || ! git diff --cached --quiet; then
  echo "guide: not published. The work tree has uncommitted changes, so no tag matches what is live." >&2
  echo "guide: commit them and deploy again to publish the guide." >&2
  exit 0
fi
tag=web-$(date -u +%Y%m%d-%H%M)
if git rev-parse -q --verify "refs/tags/$tag" >/dev/null; then
  echo "guide: the tag $tag exists already; deploy again in a minute to publish the guide." >&2
  exit 0
fi
git tag -a "$tag" -m "Web deploy $(git rev-parse --short HEAD)"
git push -q origin "$tag"
echo "guide: pushed $tag; GitHub publishes the guide in a minute or two."
