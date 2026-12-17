#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Records the JVM behaviour of the Graphviz layouter (mission graphviz-layouter, D6 items 2-4, AD-13): runs
# tools/vectors/GraphvizLayouterVectors.java (multi-file, helpers in tools/vectors/GraphvizLayouterVectors/) against the
# source-built oracle jars (AD-3) plus the Xtext standalone third-party bundles, org.eclipse.core.runtime and
# org.eclipse.osgi (GraphvizLayoutProvider calls Platform.isRunning()), through vc_run of vector-cache.sh, started as
#   jp_run java -cp <classpath> GraphvizLayouterVectors.java <outDir> <tools/vectors dir>
# It writes <outDir>/graphviz-layouter.json.
# Usage: graphviz-layouter-vectors.sh <outDir>
# Honours ELK_ORACLE_DIR (default <repo>/../elk-oracle) and P2_BUNDLES.
# The Graphviz process is a fake: a scratch directory holds an executable `dot` that execs
# tools/vectors/graphviz-fake-dot.mjs with an absolute node, and the JVM starts with
# PATH=<that directory>:<scratch tools>:/usr/bin:/bin (GraphvizTool scans PATH once, in a static initializer, so the
# fake must be first when the JVM starts; <scratch tools> links node, java and javac, so no real dot is on that PATH)
# and GRAPHVIZ_FAKE_DIR=<scratch control directory>, which the recorder and the fake share. The scratch directory is
# removed on exit.
# GRAPHVIZ_LAYOUTER_CAPTURE=1 (tools/vectors/graphviz-layouter-fixtures.sh only; needs ELK_VECTORS_CACHE=off): the fake
# forwards each layout row's request to the real Graphviz (`command -v dot` on the caller's PATH, passed as
# GRAPHVIZ_FAKE_REAL_DOT) and saves its answer under tools/vectors/graphviz-layouter-output/.
# Refuses to run unless oracle-build.json names tools/oracle/ELK_COMMIT and records the alg.graphviz.layouter jar.
# The program stamps its ref with the pin, which vc_run passes as -Delk.commit (issue #173).
# Results are cached by salted input hash under $ELK_ORACLE_DIR/vector-cache/graphviz-layouter/ (vector-cache.sh); the
# fake and the fixtures are declared inputs of the program. ELK_VECTORS_CACHE=off runs cold and touches no cache.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
VECTORS_DIR="$ROOT/tools/vectors"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
PROGRAM="$VECTORS_DIR/GraphvizLayouterVectors.java"
FAKE="$VECTORS_DIR/graphviz-fake-dot.mjs"
XTEXT_BUNDLE=org.eclipse.xtext
XTEXT_VERSION=2.36.0
LAYOUTER_BUNDLE=org.eclipse.elk.alg.graphviz.layouter
# dot-vectors.sh's list (tools/oracle/run.sh THIRD_PARTY) plus the two bundles GraphvizLayoutProvider needs at run time.
THIRD_PARTY=(com.google.gson com.google.guava com.google.guava.failureaccess
  org.eclipse.emf.common org.eclipse.emf.ecore org.eclipse.emf.ecore.xmi
  org.eclipse.xtext.xbase.lib org.eclipse.xtend.lib org.eclipse.xtend.lib.macro
  org.eclipse.xtext org.eclipse.xtext.xbase org.eclipse.xtext.util org.antlr.runtime
  com.google.inject jakarta.inject.jakarta.inject-api org.aopalliance
  org.apache.log4j org.eclipse.equinox.common
  org.eclipse.core.runtime org.eclipse.osgi)

die() {
  echo "error: $1" >&2
  exit 1
}

# shellcheck source=tools/vectors/vector-cache.sh
. "$VECTORS_DIR/vector-cache.sh"

oracle_field() { # oracle_field <commit|jars|layouter>; jars = every oracle jar, one per line; layouter = its jar or ""
  node -e '
    const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
    const field = process.argv[2];
    if (field === "commit") console.log(m.commit);
    else if (field === "jars") console.log(Object.values(m.jars).join("\n"));
    else console.log(m.jars[process.argv[3]] ?? "");
  ' "$ELK_ORACLE_DIR/oracle-build.json" "$1" "$LAYOUTER_BUNDLE"
}

newest_jar() { # newest_jar <bsn>; highest version dir by version sort
  local dir="$P2_BUNDLES/$1" ver jar
  ver="$(find "$dir" -mindepth 1 -maxdepth 1 -type d -exec basename {} \; 2>/dev/null | sort -V | tail -n1)"
  [ -n "$ver" ] || return 1
  for jar in "$dir/$ver"/*.jar; do
    case "$jar" in *-sources.jar) continue ;; esac
    [ -f "$jar" ] && { echo "$jar"; return 0; }
  done
  return 1
}

build_classpath() {
  local cp="" jar bsn
  while IFS= read -r jar; do
    [ -f "$jar" ] || die "oracle jar missing: $jar (run tools/oracle/build.sh)"
    cp="${cp:+$cp:}$jar"
  done < <(oracle_field jars)
  [ -n "$cp" ] || die "no jars in $ELK_ORACLE_DIR/oracle-build.json"
  for bsn in "${THIRD_PARTY[@]}"; do
    jar="$(newest_jar "$bsn")" || die "bundle $bsn not in p2 cache $P2_BUNDLES"
    echo "using $bsn $(basename "$(dirname "$jar")")" >&2
    cp="$cp:$jar"
  done
  printf '%s' "$cp"
}

check_xtext_version() {
  local jar dir
  jar="$(newest_jar "$XTEXT_BUNDLE")" || die "bundle $XTEXT_BUNDLE not in p2 cache $P2_BUNDLES"
  dir="$(basename "$(dirname "$jar")")"
  case "$dir" in
    "$XTEXT_VERSION" | "$XTEXT_VERSION".*) ;;
    *) die "xtext $dir in the p2 cache, expected $XTEXT_VERSION" ;;
  esac
}

install_fake() { # install_fake <scratch>; <scratch>/bin/dot (the fake), <scratch>/tools (node, java, javac), control/
  # The wrapper is fixed text: it takes the node binary and the fake's path from the environment (exported here and
  # inherited by the JVM and its process), so no path is ever spliced into shell code.
  local node_bin tool
  node_bin="$(node -p process.execPath)"
  mkdir -p "$1/bin" "$1/tools" "$1/control"
  # shellcheck disable=SC2016 # the wrapper expands these at its own run time
  printf '%s\n' '#!/bin/sh' 'exec "$GRAPHVIZ_FAKE_NODE" "$GRAPHVIZ_FAKE_SCRIPT" "$@"' >"$1/bin/dot"
  chmod +x "$1/bin/dot"
  export GRAPHVIZ_FAKE_NODE="$node_bin" GRAPHVIZ_FAKE_SCRIPT="$FAKE"
  ln -s "$node_bin" "$1/tools/node"
  for tool in java javac; do
    ln -s "$(command -v "$tool")" "$1/tools/$tool" || die "$tool not on PATH"
  done
}

main() {
  [ "$#" -eq 1 ] || die "usage: graphviz-layouter-vectors.sh <outDir>"
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  local pinned built cp scratch rc
  pinned="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")"
  built="$(oracle_field commit)"
  [ "$pinned" = "$built" ] || die "oracle built from $built, pinned commit is $pinned"
  [ -n "$(oracle_field layouter)" ] ||
    die "oracle-build.json records no $LAYOUTER_BUNDLE jar; run tools/oracle/build.sh --record-only"
  if [ "${GRAPHVIZ_LAYOUTER_CAPTURE:-}" = 1 ]; then
    [ "${ELK_VECTORS_CACHE:-}" = off ] || die "GRAPHVIZ_LAYOUTER_CAPTURE=1 needs ELK_VECTORS_CACHE=off"
    GRAPHVIZ_FAKE_REAL_DOT="$(command -v dot)" || die "capture mode: no dot on PATH"
    export GRAPHVIZ_FAKE_REAL_DOT
  fi
  check_xtext_version
  cp="$(build_classpath)"
  mkdir -p "$1"
  scratch="$(mktemp -d "${TMPDIR:-/tmp}/graphviz-layouter.XXXXXX")"
  # shellcheck disable=SC2064 # expand now: scratch is local
  trap "rm -rf '$scratch'" EXIT
  install_fake "$scratch"
  export GRAPHVIZ_FAKE_DIR="$scratch/control"
  export PATH="$scratch/bin:$scratch/tools:/usr/bin:/bin"
  vc_init graphviz-layouter
  rc=0
  vc_run "$VECTORS_DIR/graphviz-layouter-vectors.sh" "$cp" "$PROGRAM" "$1" || rc=$?
  [ "$rc" -eq 0 ] || die "$(basename "$PROGRAM") failed (exit $rc)"
}

main "$@"
