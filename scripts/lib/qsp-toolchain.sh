#!/usr/bin/env bash
set -euo pipefail

qsp_java_major() {
  local version
  version="$("$1" -version 2>&1 | head -n 1)" || return 1
  [[ "$version" =~ \"([0-9]+) ]] || return 1
  printf '%s\n' "${BASH_REMATCH[1]}"
}

qsp_try_java_home() {
  local home="$1" major compiler
  [[ -x "$home/bin/java" && -x "$home/bin/javac" ]] || return 1
  major="$(qsp_java_major "$home/bin/java")" || return 1
  compiler="$("$home/bin/javac" -version 2>&1)" || return 1
  [[ "$major" == 25 && "$compiler" =~ ^javac\ 25([.\ ]|$) ]] || return 1
  QSP_RESOLVED_JAVA_HOME="$(cd "$home" && pwd -P)"
}

qsp_resolve_java() {
  local candidate path_java
  QSP_RESOLVED_JAVA_HOME=''
  if [[ -n "${QSP_JAVA_HOME:-}" ]] && qsp_try_java_home "$QSP_JAVA_HOME"; then
    QSP_JAVA_METHOD=QSP_JAVA_HOME
  elif [[ -n "${JAVA_HOME:-}" ]] && qsp_try_java_home "$JAVA_HOME"; then
    QSP_JAVA_METHOD=JAVA_HOME
  elif path_java="$(command -v java 2>/dev/null)" && qsp_try_java_home "$(dirname "$(dirname "$(readlink -f "$path_java")")")"; then
    QSP_JAVA_METHOD=PATH
  else
    for candidate in /usr/lib/jvm/java-25 /usr/lib/jvm/*25* "${HOME:-/nonexistent}"/.sdkman/candidates/java/*25*; do
      if qsp_try_java_home "$candidate"; then
        QSP_JAVA_METHOD=INSTALLED
        break
      fi
    done
  fi
  if [[ -z "${QSP_RESOLVED_JAVA_HOME:-}" ]]; then
    echo 'QSP_TOOLCHAIN_ERROR=JAVA_25_NOT_FOUND' >&2
    return 1
  fi
  export JAVA_HOME="$QSP_RESOLVED_JAVA_HOME"
  export PATH="$JAVA_HOME/bin:$PATH"
}

qsp_node_major() {
  local version
  version="$("$1" --version 2>/dev/null)" || return 1
  [[ "$version" =~ ^v([0-9]+)\. ]] || return 1
  printf '%s\n' "${BASH_REMATCH[1]}"
}

qsp_try_node() {
  local node_bin="$1" npm_bin major npm_version
  [[ -x "$node_bin" ]] || return 1
  major="$(qsp_node_major "$node_bin")" || return 1
  [[ "$major" == 24 ]] || return 1
  npm_bin="$(dirname "$node_bin")/npm"
  [[ -x "$npm_bin" ]] || return 1
  npm_version="$(PATH="$(dirname "$node_bin"):$PATH" "$npm_bin" --version 2>/dev/null)" || return 1
  [[ "$npm_version" =~ ^11\. ]] || return 1
  QSP_RESOLVED_NODE_BIN="$(cd "$(dirname "$node_bin")" && pwd -P)/$(basename "$node_bin")"
  QSP_RESOLVED_NPM_BIN="$(cd "$(dirname "$npm_bin")" && pwd -P)/npm"
}

qsp_resolve_node() {
  local path_node fnm_bin candidate
  QSP_RESOLVED_NODE_BIN=''
  if path_node="$(command -v node 2>/dev/null)" && qsp_try_node "$path_node"; then
    QSP_NODE_METHOD=PATH
  elif [[ -n "${QSP_NODE_BIN:-}" ]] && qsp_try_node "$QSP_NODE_BIN"; then
    QSP_NODE_METHOD=QSP_NODE_BIN
  else
    fnm_bin="$(command -v fnm 2>/dev/null || true)"
    if [[ -z "$fnm_bin" && -x "${HOME:-/nonexistent}/.local/share/fnm/fnm" ]]; then
      fnm_bin="$HOME/.local/share/fnm/fnm"
    fi
    if [[ -n "$fnm_bin" ]]; then
      candidate="$("$fnm_bin" exec --using=24 -- node -p 'process.execPath' 2>/dev/null)" || candidate=''
      if [[ -n "$candidate" ]] && qsp_try_node "$candidate"; then
        QSP_NODE_METHOD=FNM_INSTALLED
      fi
    fi
  fi
  if [[ -z "${QSP_RESOLVED_NODE_BIN:-}" ]]; then
    echo 'QSP_TOOLCHAIN_ERROR=NODE_24_NOT_FOUND' >&2
    return 1
  fi
  export PATH="$(dirname "$QSP_RESOLVED_NODE_BIN"):$PATH"
}

qsp_check_docker() {
  if ! command -v docker >/dev/null 2>&1; then
    echo 'QSP_ENVIRONMENT_FAILURE=DOCKER_CLI_MISSING' >&2
    return 1
  fi
  if docker compose version >/dev/null 2>&1; then
    echo 'Docker Compose: available'
  else
    echo 'Docker Compose: unavailable' >&2
  fi
  if ! docker info >/dev/null 2>&1; then
    echo 'QSP_ENVIRONMENT_FAILURE=DOCKER_SOCKET_UNAVAILABLE' >&2
    echo 'Restricted execution context cannot access Docker/Testcontainers.' >&2
    echo 'Request CURRENT-USER rerun/approval. Do not retry the same Maven command repeatedly in this sandbox.' >&2
    return 1
  fi
  echo 'Docker daemon: accessible'
}
