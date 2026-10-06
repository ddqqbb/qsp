#!/usr/bin/env bash
set -euo pipefail
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
qsp_resolve_java
export MAVEN_SKIP_RC=1
cd "$repo_root/unx"
exec ./mvnw "$@"
