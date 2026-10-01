#!/usr/bin/env bash
set -euo pipefail

check_java() {
  command -v java >/dev/null || { echo 'Java 25 is required' >&2; exit 1; }
  command -v javac >/dev/null || { echo 'Java 25 JDK is required' >&2; exit 1; }
  local version compiler
  version="$(java -version 2>&1 | head -n 1)"
  compiler="$(javac -version 2>&1)"
  [[ "$version" == *'version "25.'* ]] || { echo "Expected Java 25: $version" >&2; exit 1; }
  [[ "$compiler" == 'javac 25.'* ]] || { echo "Expected javac 25: $compiler" >&2; exit 1; }
  echo "$version"
  echo "$compiler"
}

check_node() {
  command -v node >/dev/null || { echo 'Node 24 is required' >&2; exit 1; }
  command -v npm >/dev/null || { echo 'npm 11 is required' >&2; exit 1; }
  local version npm_version
  version="$(node --version)"
  npm_version="$(npm --version)"
  [[ "$version" =~ ^v24\. ]] || { echo "Expected Node 24: $version" >&2; exit 1; }
  [[ "$npm_version" =~ ^11\. ]] || { echo "Expected npm 11: $npm_version" >&2; exit 1; }
  echo "Node $version; npm $npm_version"
}

case "${1:-}" in
  java) check_java ;;
  node) check_node ;;
  docker)
    command -v docker >/dev/null || { echo 'Docker and Compose are required' >&2; exit 1; }
    docker info >/dev/null
    docker compose version
    ;;
  *) echo 'Usage: scripts/check-toolchain.sh {java|node|docker}' >&2; exit 2 ;;
esac
