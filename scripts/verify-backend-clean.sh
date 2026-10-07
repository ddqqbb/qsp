#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
backend_output="$repo_root/unx/target"
verify_script="$repo_root/scripts/verify-backend.sh"

rm -rf -- "$backend_output"
if [[ -e "$backend_output" || -L "$backend_output" ]]; then
  echo "Stale backend output remains: $backend_output" >&2
  exit 1
fi
exec "$verify_script"
