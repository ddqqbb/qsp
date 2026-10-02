#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_root/unx"

# This test migrates a disposable PostgreSQL 18 container before generating.
./mvnw -Dtest=JooqGenerationIT -Dqsp.jooq.write=true test
