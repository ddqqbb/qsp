#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
qsp_resolve_node
bash "$repo_root/scripts/check-obvious-secrets.sh"
cd "$repo_root/unm"
"$repo_root/scripts/npm24.sh" ci
"$repo_root/scripts/npm24.sh" run lint
"$repo_root/scripts/npm24.sh" run typecheck
"$repo_root/scripts/npm24.sh" run test
"$repo_root/scripts/npm24.sh" run build
"$repo_root/scripts/npm24.sh" run verify:dist
