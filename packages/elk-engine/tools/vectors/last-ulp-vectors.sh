#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Records the JVM evidence of the last-ulp Math.* entries of docs/conformance.md (mission last-ulp-bar, issue #74, T3, D4; AD-4
# amendment, AD-13): HotSpot Math.sin and Math.cos against StrictMath on the inputs of tools/vectors/last-ulp-inputs.txt, and the
# oracle's radial layout of tests/layered/splines/sloppy_overlaps_2, cold and warm. Runs tools/vectors/LastUlpVectors.java as a
# single-file source program against the source-built oracle jars (AD-3) plus the third-party bundles the ELK text format needs
# (the list of tools/oracle/run.sh). The program is invoked as
#   java -cp <classpath> LastUlpVectors.java <outDir> <tools/vectors dir>
# and writes <outDir>/last-ulp.json itself (the landed copy lives in test/golden/refs/java/last-ulp.json).
# Usage: last-ulp-vectors.sh <outDir>   the pinned recording (cached by salted input hash, vector-cache.sh)
# Honours ELK_ORACLE_DIR (default <repo>/../elk-oracle), P2_BUNDLES and ELK_VECTORS_CACHE=off. The cache key covers the model the
# program lays out (test/golden/inputs/tests/layered/splines/sloppy_overlaps_2.elkt) through the program's "// vector-cache inputs:"
# line, and before every run this script also checks the SHA-256 table embedded in the program against the file on disk. The
# recorded bits are those of the reference platform (macOS arm64, JDK 21.0.1): never re-record on another one.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
VECTORS_DIR="$ROOT/tools/vectors"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
PROGRAM="$VECTORS_DIR/LastUlpVectors.java"
# The bundles of tools/oracle/run.sh: the ELK text format needs Xtext's standalone setup (Guice, ANTLR, log4j).
THIRD_PARTY=(com.google.gson com.google.guava com.google.guava.failureaccess
  org.eclipse.emf.common org.eclipse.emf.ecore org.eclipse.emf.ecore.xmi
  org.eclipse.xtext.xbase.lib org.eclipse.xtend.lib org.eclipse.xtend.lib.macro
  org.eclipse.xtext org.eclipse.xtext.xbase org.eclipse.xtext.util org.antlr.runtime
  com.google.inject jakarta.inject.jakarta.inject-api org.aopalliance
  org.apache.log4j org.eclipse.equinox.common)

die() {
  echo "error: $1" >&2
  exit 1
}

# shellcheck source=tools/vectors/vector-cache.sh
. "$VECTORS_DIR/vector-cache.sh"

oracle_field() { # oracle_field <commit|jars>; jars = every oracle jar, one per line
  node -e '
    const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
    console.log(process.argv[2] === "commit" ? m.commit : Object.values(m.jars).join("\n"));
  ' "$ELK_ORACLE_DIR/oracle-build.json" "$1"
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
    cp="$cp:$jar"
  done
  printf '%s' "$cp"
}

check_inputs() { # every "// <sha256>  repo:<path>" line of the program's table must match the file on disk
  local sha key path actual bad=""
  while read -r sha key; do
    path="$ROOT/${key#repo:}"
    if [ ! -f "$path" ]; then
      bad="$bad missing:$path"
      continue
    fi
    actual="$(shasum -a 256 "$path" | cut -d' ' -f1)"
    [ "$actual" = "$sha" ] || bad="$bad changed:$path"
  done < <(grep -E '^[[:space:]]*//[[:space:]]+[0-9a-f]{64}  repo:' "$PROGRAM" | sed -E 's#^[[:space:]]*//[[:space:]]+##' | tr -s ' ')
  [ -z "$bad" ] || die "input files do not match the table in $(basename "$PROGRAM"):$bad"
}

main() {
  [ "$#" -eq 1 ] || die "usage: last-ulp-vectors.sh <outDir>"
  check_inputs
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  local pinned built cp rc=0
  pinned="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")"
  built="$(oracle_field commit)"
  [ "$pinned" = "$built" ] || die "oracle built from $built, pinned commit is $pinned"
  cp="$(build_classpath)"
  mkdir -p "$1"
  # The flags of the other layout recorders: a constant identity hash makes identity-hashed collections iterate in insertion
  # order (the AD-10 convention), and the program refuses to run without it. They are not part of the cache salt, but this
  # script is.
  export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -XX:-OmitStackTraceInFastThrow"
  vc_init last-ulp
  vc_run "$VECTORS_DIR/last-ulp-vectors.sh" "$cp" "$PROGRAM" "$1" || rc=$?
  [ "$rc" -eq 0 ] || die "$(basename "$PROGRAM") failed (exit $rc)"
}

main "$@"
