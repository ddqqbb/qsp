#!/usr/bin/env bash
set -euo pipefail
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
qsp_resolve_node
cd "$repo_root/unm"
exec "$QSP_RESOLVED_NPM_BIN" "$@"
