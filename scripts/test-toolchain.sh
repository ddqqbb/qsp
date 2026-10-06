#!/usr/bin/env bash
set -euo pipefail
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
scratch="$(mktemp -d)"
trap 'rm -rf "$scratch"' EXIT
mkdir -p "$scratch/java25/bin" "$scratch/java21/bin" "$scratch/node24" "$scratch/node22" "$scratch/docker"

cat > "$scratch/java25/bin/java" <<'EOF'
#!/usr/bin/env bash
echo 'openjdk version "25.0.3"' >&2
EOF
cat > "$scratch/java25/bin/javac" <<'EOF'
#!/usr/bin/env bash
echo 'javac 25.0.3'
EOF
cat > "$scratch/java21/bin/java" <<'EOF'
#!/usr/bin/env bash
echo 'openjdk version "21.0.8"' >&2
EOF
cat > "$scratch/java21/bin/javac" <<'EOF'
#!/usr/bin/env bash
echo 'javac 21.0.8'
EOF
cat > "$scratch/node24/node" <<'EOF'
#!/usr/bin/env bash
echo 'v24.21.0'
EOF
cat > "$scratch/node22/node" <<'EOF'
#!/usr/bin/env bash
echo 'v22.22.2'
EOF
cat > "$scratch/node24/npm" <<'EOF'
#!/usr/bin/env bash
if [[ "${1:-}" == --version ]]; then echo '11.19.0'; exit 0; fi
echo call >> "$QSP_TEST_CALLS"
exit 37
EOF
cp "$scratch/node24/npm" "$scratch/node22/npm"
cat > "$scratch/docker/docker" <<'EOF'
#!/usr/bin/env bash
exit 1
EOF
chmod +x "$scratch"/{java25,java21}/bin/* "$scratch"/{node24,node22}/* "$scratch/docker/docker"

qsp_try_java_home "$scratch/java25"
if qsp_try_java_home "$scratch/java21"; then echo 'Java 21 accepted' >&2; exit 1; fi
qsp_try_node "$scratch/node24/node"
if qsp_try_node "$scratch/node22/node"; then echo 'Node 22 accepted' >&2; exit 1; fi
if PATH="$scratch/docker:$PATH" qsp_check_docker >"$scratch/docker.out" 2>&1; then
  echo 'Inaccessible Docker accepted' >&2; exit 1
fi
grep -q 'QSP_ENVIRONMENT_FAILURE=DOCKER_SOCKET_UNAVAILABLE' "$scratch/docker.out"
mkdir -p "$scratch/no-tools"
if PATH="$scratch/no-tools" qsp_check_docker >"$scratch/missing.out" 2>&1; then
  echo 'Missing Docker CLI accepted' >&2; exit 1
fi
grep -q 'QSP_ENVIRONMENT_FAILURE=DOCKER_CLI_MISSING' "$scratch/missing.out"

if HOME="$scratch" QSP_NODE_BIN="$scratch/node22/node" PATH="$scratch/node22:/usr/bin" qsp_resolve_node >"$scratch/node.out" 2>&1; then
  echo 'Node 22 resolution accepted' >&2; exit 1
fi
grep -q 'QSP_TOOLCHAIN_ERROR=NODE_24_NOT_FOUND' "$scratch/node.out"

export QSP_TEST_CALLS="$scratch/calls" QSP_NODE_BIN="$scratch/node24/node"
if PATH="$scratch/node22:$PATH" "$repo_root/scripts/npm24.sh" example; then
  echo 'Failed child accepted' >&2; exit 1
else
  result=$?
  [[ "$result" == 37 ]] || { echo "Wrong child status: $result" >&2; exit 1; }
fi
[[ "$(wc -l < "$scratch/calls")" == 1 ]] || { echo 'Child was retried' >&2; exit 1; }

for script in "$repo_root"/scripts/*.sh "$repo_root"/scripts/lib/*.sh; do bash -n "$script"; done
echo 'Toolchain shell self-tests: PASS'
