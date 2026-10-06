#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
qsp_resolve_java
qsp_check_docker
cd "$repo_root/unx"
application_version="$(sed -n '/<groupId>com.qsp<\/groupId>/,/<\/project>/s/^[[:space:]]*<version>\([^<]*\)<\/version>.*/\1/p' pom.xml | head -n 1)"
[[ -n "$application_version" ]] || { echo 'Cannot determine application version from pom.xml' >&2; exit 1; }
bash "$repo_root/scripts/generate-backend-build-info.sh" "$application_version" "$repo_root/unx/target"
"$repo_root/scripts/mvnw25.sh" verify
"$repo_root/scripts/mvnw25.sh" org.apache.maven.plugins:maven-dependency-plugin:3.10.0:tree -DoutputFile=target/qsp-dependency-tree.txt
pom_hash="$(sha256sum pom.xml | cut -d ' ' -f 1)"
tree_hash="$(sha256sum target/qsp-dependency-tree.txt | cut -d ' ' -f 1)"
cat > target/qsp-dependency-evidence.json <<EOF
{
  "pomHash": "$pom_hash",
  "dependencyTree": "qsp-dependency-tree.txt",
  "dependencyTreeHash": "$tree_hash"
}
EOF
