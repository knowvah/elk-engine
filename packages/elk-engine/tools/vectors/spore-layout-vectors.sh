#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Records the JVM behaviour of org.eclipse.elk.alg.spore (mission 8c alg-packing, T2, PK1, PK4, PK5, PK6, AD-13): sporeOverlap
# (OverlapRemovalLayoutProvider) and sporeCompaction (ShrinkTreeLayoutProvider) stop by stop (underlying, import, scanline,
# triangulation, tree, grow, update, compaction, end), the full run, every throw path an input reaches, the NaiveMinST tie order
# (minst), the jitter invariants (jitter) and the same scenarios exact, since the centre shift is seeded (shift, issue #106).
# Runs tools/vectors/SporeLayoutVectors.java and its helper sources in tools/vectors/SporeLayoutVectors/ (a multi-file program,
# issue #143) against the source-built oracle jars (AD-3) plus the third-party bundles. The program is started by jp_run of
# java-program.sh, which compiles a multi-file program with javac and runs its class, from the line
#   jp_run java -cp <classpath> SporeLayoutVectors.java <outDir> <tools/vectors dir>
# and writes <outDir>/spore-layout.json itself (the repository copy lives in test/golden/refs/java/spore-layout.json). The row format,
# the scenarios and the seeds are documented in the program header. After the run the output is parsed again by node's strict
# JSON.parse. ORIGIN: tools/vectors/disco-vectors.sh.
# Usage: spore-layout-vectors.sh <outDir>
# Honours ELK_ORACLE_DIR (default <repo>/../elk-oracle), P2_BUNDLES. The SHA-256 of the vendored corpus inputs in the program's table
# is checked before every run (the cache key covers them too, through the program's "// vector-cache inputs:" line). Results are
# cached by salted input hash under $ELK_ORACLE_DIR/vector-cache/spore/ (vector-cache.sh); ELK_VECTORS_CACHE=off runs cold.
# SPORE_UNPINNED=1 drops -XX:hashCode=2 (an evidence run; never for the committed ref; use with ELK_VECTORS_CACHE=off).
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
VECTORS_DIR="$ROOT/tools/vectors"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
PROGRAM="$VECTORS_DIR/SporeLayoutVectors.java"
# Same list as disco-vectors.sh (graph.json needs Gson and EMF, alg.common Guava; the rest keeps the classpath identical).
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
    echo "using $bsn $(basename "$(dirname "$jar")")" >&2
    cp="$cp:$jar"
  done
  printf '%s' "$cp"
}

check_models() { # every "<sha256>  repo:<path>" line of the program's table must match the file on disk
  local sha key path actual bad=""
  while read -r sha key; do
    path="$ROOT/${key#repo:}"
    if [ ! -f "$path" ]; then
      bad="$bad missing:$path"
      continue
    fi
    actual="$(shasum -a 256 "$path" | cut -d' ' -f1)"
    [ "$actual" = "$sha" ] || bad="$bad changed:$path"
  done < <(grep -E '^[[:space:]]*[0-9a-f]{64}  repo:' "$PROGRAM" | tr -s ' ')
  [ -z "$bad" ] || die "model files do not match the table in $(basename "$PROGRAM"):$bad"
}

# ELK iterates identity-hashed collections in a run-dependent order; a constant identity hash makes them iterate in
# insertion order (the AD-10 convention). The program refuses to run without it. The flag is not part of the cache
# salt, but this script is.
# Why the flag: the "Identity hashes" paragraph in the header of SporeLayoutVectors.java.
# -XX:-OmitStackTraceInFastThrow keeps the frames of an exception the oracle throws repeatedly (the throws rows record the
# first ELK frame of the NullPointerException of throws/compaction/minRootDistanceNoRoot, thrown at the same site in every run of that row).
if [ "${SPORE_UNPINNED:-}" = "1" ]; then
  export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:-OmitStackTraceInFastThrow"
else
  export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -XX:-OmitStackTraceInFastThrow"
fi

main() {
  [ "$#" -eq 1 ] || die "usage: spore-layout-vectors.sh <outDir>"
  check_models
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  local pinned built cp rc=0
  pinned="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")"
  built="$(oracle_field commit)"
  [ "$pinned" = "$built" ] || die "oracle built from $built, pinned commit is $pinned"
  cp="$(build_classpath)"
  cp="${SPORE_CP_PREPEND:+$SPORE_CP_PREPEND:}$cp" # diagnosis aid: classes ahead of the oracle jars
  mkdir -p "$1"
  vc_init spore
  vc_run "$VECTORS_DIR/spore-layout-vectors.sh" "$cp" "$PROGRAM" "$1" || rc=$?
  [ "$rc" -eq 0 ] || die "$(basename "$PROGRAM") failed (exit $rc)"
  node -e 'JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"))' "$1/spore-layout.json" ||
    die "$1/spore-layout.json is not strict JSON"
}

main "$@"
