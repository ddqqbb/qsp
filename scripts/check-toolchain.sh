#!/usr/bin/env bash
set -euo pipefail

repo_root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
source "$repo_root/scripts/lib/qsp-toolchain.sh"
mode="${1:-all}"
[[ "$mode" == all || "$mode" == java || "$mode" == node || "$mode" == docker ]] || {
  echo 'Usage: scripts/check-toolchain.sh [all|java|node|docker]' >&2
  exit 2
}

if [[ "$mode" == all ]]; then
  git_bin="$(command -v git || true)"
  [[ -n "$git_bin" && "$(git -C "$repo_root" rev-parse --is-inside-work-tree 2>/dev/null)" == true ]] || {
    echo 'QSP_TOOLCHAIN_ERROR=GIT_REPOSITORY_UNAVAILABLE' >&2
    exit 1
  }
  echo "Git: $git_bin; repository: valid"
fi

if [[ "$mode" == all || "$mode" == java ]]; then
  qsp_resolve_java
  echo "Java: $JAVA_HOME/bin/java; JAVA_HOME=$JAVA_HOME; version=$($JAVA_HOME/bin/java -version 2>&1 | head -n 1); major=25; expected=25"
  [[ -x "$repo_root/unx/mvnw" ]] || { echo 'QSP_TOOLCHAIN_ERROR=MAVEN_WRAPPER_MISSING' >&2; exit 1; }
  echo "Maven Wrapper: $repo_root/unx/mvnw (executable)"
fi

if [[ "$mode" == all || "$mode" == node ]]; then
  qsp_resolve_node
  echo "Node: method=$QSP_NODE_METHOD; executable=$QSP_RESOLVED_NODE_BIN; version=$($QSP_RESOLVED_NODE_BIN --version); major=24; expected=24"
  echo "npm: $QSP_RESOLVED_NPM_BIN; version=$($QSP_RESOLVED_NPM_BIN --version)"
  [[ -f "$repo_root/unm/package.json" && -f "$repo_root/unm/package-lock.json" ]] || {
    echo 'QSP_TOOLCHAIN_ERROR=FRONTEND_MANIFEST_MISSING' >&2
    exit 1
  }
  echo 'Frontend: package.json and package-lock.json present'
fi

if [[ "$mode" == all || "$mode" == docker ]]; then
  if command -v docker >/dev/null 2>&1; then
    echo "Docker CLI: $(command -v docker)"
  else
    echo 'Docker CLI: missing'
  fi
  qsp_check_docker
fi
