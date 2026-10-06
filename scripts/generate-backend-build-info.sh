#!/usr/bin/env bash
set -euo pipefail

application_version="${1:?application version required}"
output_dir="${2:?output directory required}"
repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
qsp_resolve_java
cd "$repo_root"

source_revision="$(git rev-parse --verify HEAD 2>/dev/null || true)"
[[ "$source_revision" =~ ^[0-9a-f]{40}$ ]] || source_revision=UNKNOWN
source_tree_state=UNKNOWN
if git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  if git status --porcelain=v1 --untracked-files=normal >/dev/null 2>&1; then
    if [[ -z "$(git status --porcelain=v1 --untracked-files=normal)" ]]; then
      source_tree_state=CLEAN
    else
      source_tree_state=DIRTY
    fi
  fi
fi

java_version="$(java -version 2>&1 | head -n 1 | sed -n 's/.*version "\([^"]*\)".*/\1/p')"
maven_version="$("$repo_root/scripts/mvnw25.sh" --version | sed -n 's/^Apache Maven \([^ ]*\).*/\1/p' | head -n 1)"
[[ -n "$java_version" && -n "$maven_version" ]] || { echo 'Cannot determine Java/Maven version' >&2; exit 1; }
pom_hash="$(sha256sum unx/pom.xml | cut -d ' ' -f 1)"

# NUL-delimited ordered UTF-8 fields form the deterministic identity input.
# builtAt is observation metadata and is deliberately excluded.
build_identity_hash="$(printf '%s\0' backend-v1 "$source_revision" "$source_tree_state" "$java_version" "$maven_version" "$application_version" "$pom_hash" | sha256sum | cut -d ' ' -f 1)"
built_at="$(date -u +'%Y-%m-%dT%H:%M:%SZ')"
mkdir -p "$output_dir/classes/META-INF"
cat > "$output_dir/qsp-build-info.json" <<EOF
{
  "sourceRevision": "$source_revision",
  "sourceTreeState": "$source_tree_state",
  "javaVersion": "$java_version",
  "mavenVersion": "$maven_version",
  "applicationVersion": "$application_version",
  "builtAt": "$built_at",
  "pomHash": "$pom_hash",
  "buildIdentityHash": "$build_identity_hash"
}
EOF
cat > "$output_dir/classes/META-INF/qsp-build-info.properties" <<EOF
applicationVersion=$application_version
sourceRevision=$source_revision
buildIdentityHash=$build_identity_hash
EOF
