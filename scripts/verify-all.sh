#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
"$repo_root/scripts/check-toolchain.sh"
"$repo_root/scripts/verify-backend.sh"
"$repo_root/scripts/verify-frontend.sh"
