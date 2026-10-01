#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$repo_root/scripts/check-toolchain.sh" node
bash "$repo_root/scripts/check-obvious-secrets.sh"
cd "$repo_root/unm"
npm ci
npm run lint
npm run typecheck
npm run test
npm run build
npm run verify:dist
