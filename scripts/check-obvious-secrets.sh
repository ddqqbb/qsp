#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root"
# Auxiliary guard only; full credential scanning and policy belong to later governance.
set +e
git grep -n -I -E -e '-----BEGIN (RSA |EC |OPENSSH )?PRIVATE KEY-----|AKIA[0-9A-Z]{16}' -- . ':!scripts/check-obvious-secrets.sh'
result=$?
set -e
if [[ "$result" -eq 0 ]]; then
  echo 'Obvious credential material found in tracked source/config' >&2
  exit 1
fi
[[ "$result" -eq 1 ]] || exit "$result"
