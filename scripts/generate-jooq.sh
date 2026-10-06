#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
# This test migrates a disposable PostgreSQL 18 container before generating.
"$repo_root/scripts/mvnw25.sh" -Dtest=JooqGenerationIT -Dqsp.jooq.write=true test
