#!/usr/bin/env bash
# Puts the published user guide together in the work tree (ADR 13): the
# newest web-* tag, with docs/guide/android/ from the newest android-v* tag.
# The workflow .github/workflows/guide.yml runs it; it changes the checkout.
set -euo pipefail
cd "$(dirname "$0")/../.."

web=$(git tag --list 'web-*' --sort=-refname | head -1)
android=$(git tag --list 'android-v*' --sort=-v:refname | head -1)
if [ -z "$web" ]; then
  echo "::error::No web-* tag yet. The first 'mise run fly:deploy' after this change publishes the guide."
  exit 1
fi

git checkout -q --detach "$web"
echo "web part: $web ($(git rev-parse --short HEAD))"

# Releases before the guide moved to docs/guide/ have no android folder: keep
# the one of the web tag until the next release.
if [ -n "$android" ] && git cat-file -e "$android:docs/guide/android" 2>/dev/null; then
  rm -rf docs/guide/android
  git restore --source="$android" --worktree -- docs/guide/android
  echo "Android part: $android"
else
  echo "::notice::No Android release with docs/guide/android yet; the Android page comes from $web."
fi
