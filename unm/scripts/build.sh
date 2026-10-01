#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

source_revision=UNKNOWN
source_tree_state=UNKNOWN
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  source_revision="$(git rev-parse --verify HEAD 2>/dev/null || true)"
  [[ "$source_revision" =~ ^[0-9a-f]{40}$ ]] || source_revision=UNKNOWN
  if git status --porcelain=v1 --untracked-files=normal >/dev/null 2>&1; then
    source_tree_state=CLEAN
    [[ -n "$(git status --porcelain=v1 --untracked-files=normal)" ]] && source_tree_state=DIRTY
  fi
  committed_lock_hash="$(git show HEAD:unm/package-lock.json | sha256sum | cut -d ' ' -f 1)"
  current_lock_hash="$(sha256sum package-lock.json | cut -d ' ' -f 1)"
  [[ "$committed_lock_hash" == "$current_lock_hash" ]] || { echo 'package-lock.json differs from committed lockfile' >&2; exit 1; }
fi
export QSP_SOURCE_REVISION="$source_revision"
export QSP_SOURCE_TREE_STATE="$source_tree_state"
export QSP_PACKAGE_MANAGER="npm@$(npm --version)"
vue-tsc --noEmit
vite build
node scripts/generate-build-info.mjs
