#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Mission 7d, T10 (N10, B6): runs the oracle's node placers (P4 stop, once per NodePlacementStrategy) over
# every hierarchy level of every realworld/ptolemy model under $ELK_MODELS_DIR and writes one line per case to
# test/corpus/.placement-sweep/results.jsonl (gitignored): the SHA-256 of the canonical placement dump, or a refused /
# throws / timeout status. test/corpus/placement-sweep.test.ts replays the cases through the port. Line format: see
# the "Sweep and dump modes" comment of tools/vectors/LayeredPlacementVectors/LayeredPlacementVectorsSweep.java. The
# recorder's --sweep mode runs through jp_run of tools/vectors/java-program.sh: a multi-file program since issue #143.
# Skipped when the sweep dir is fresh: same oracle manifest without builtAt (oracle_manifest),
# same recorder sources (every file jp_sources lists) and java-program.sh,
# which decides how they are built, same models commit, same input hash.
# Uses the classpath and JVM flags of tools/vectors/layered-placement-vectors.sh (constant identity hash, see its header).
# Usage: placement-sweep.sh [--force] | --dump <case id> <outDir>   (PLACEMENT_SWEEP_DIR overrides the output directory)
# Diagnosis of one case: placement-sweep.sh --dump <case id> <outDir>  (the recorder's --dump mode, with the classpath and
#   JVM flags of the sweep)
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
# shellcheck source=tools/lib/oracle-identity.sh
. "$ROOT/tools/lib/oracle-identity.sh"
ELK_MODELS_DIR="${ELK_MODELS_DIR:-$REPO_ROOT/../../eclipse-elk/elk-models}"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
SWEEP_DIR="${PLACEMENT_SWEEP_DIR:-$ROOT/test/corpus/.placement-sweep}"
STAMP_FILE="$SWEEP_DIR/.stamp"
PROGRAM="$ROOT/tools/vectors/LayeredPlacementVectors.java"
PTOLEMY_DIR="realworld/ptolemy"
# The JVM flags of layered-placement-vectors.sh: a constant identity hash makes HashSet<LNode> iterate in insertion order.
SWEEP_JVM_FLAGS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2"
# Same list as layered-placement-vectors.sh.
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

# shellcheck source=tools/vectors/java-program.sh
. "$ROOT/tools/vectors/java-program.sh"

oracle_jars() { # every oracle jar, one per line
  node -e '
    const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
    console.log(Object.values(m.jars).join("\n"));
  ' "$ELK_ORACLE_DIR/oracle-build.json"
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
  done < <(oracle_jars)
  [ -n "$cp" ] || die "no jars in $ELK_ORACLE_DIR/oracle-build.json"
  for bsn in "${THIRD_PARTY[@]}"; do
    jar="$(newest_jar "$bsn")" || die "bundle $bsn not in p2 cache $P2_BUNDLES"
    cp="$cp:$jar"
  done
  printf '%s' "$cp"
}

model_files() { # one model path (relative to the models dir) per line, C-locale order
  (cd "$ELK_MODELS_DIR" && find "$PTOLEMY_DIR" -type f -name '*.json' | LC_ALL=C sort)
}

compute_stamp() { # oracle build + recorder sources + the build helper + models commit + hash of every input
  {
    oracle_manifest || exit
    jp_cat_sources "$PROGRAM"
    cat "$VC_JAVA_PROGRAM"
    git -C "$ELK_MODELS_DIR" rev-parse HEAD
    model_files | while IFS= read -r f; do
      echo "$f $(shasum -a 256 "$ELK_MODELS_DIR/$f" | cut -d' ' -f1)"
    done
  } | shasum -a 256 | cut -d' ' -f1
}

dump_case() { # dump_case <case id> <outDir>: the recorder's --dump mode, as the sweep runs the recorder
  local cp
  [ -d "$ELK_MODELS_DIR/$PTOLEMY_DIR" ] || die "$ELK_MODELS_DIR/$PTOLEMY_DIR missing; run test/corpus/fetch.sh"
  cp="$(build_classpath)"
  JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }$SWEEP_JVM_FLAGS" \
    jp_run java -cp "$cp" "$PROGRAM" --dump "$1" "$ELK_MODELS_DIR" "$2" ||
    die "$(basename "$PROGRAM") build or --dump failed (javac's messages, if any, are above)"
}

main() {
  local force=0 stamp cp
  if [ "${1:-}" = "--dump" ]; then
    [ "$#" -eq 3 ] || die "usage: placement-sweep.sh --dump <case id> <outDir>"
    dump_case "$2" "$3"
    return 0
  fi
  [ "${1:-}" = "--force" ] && force=1
  [ -d "$ELK_MODELS_DIR/$PTOLEMY_DIR" ] || die "$ELK_MODELS_DIR/$PTOLEMY_DIR missing; run test/corpus/fetch.sh"
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  stamp="$(compute_stamp)"
  if [ "$force" -eq 0 ] && [ -f "$STAMP_FILE" ] && [ "$(cat "$STAMP_FILE")" = "$stamp" ]; then
    echo "placement sweep fresh in ${SWEEP_DIR#"$ROOT"/} (use --force to rerun)" >&2
    return 0
  fi
  cp="$(build_classpath)"
  rm -rf "$SWEEP_DIR"
  mkdir -p "$SWEEP_DIR"
  JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }$SWEEP_JVM_FLAGS" \
    jp_run java -cp "$cp" "$PROGRAM" --sweep "$ELK_MODELS_DIR" "$SWEEP_DIR" ||
    die "$(basename "$PROGRAM") build or --sweep failed (javac's messages, if any, are above)"
  [ -s "$SWEEP_DIR/results.jsonl" ] || die "the sweep produced no results"
  echo "$stamp" >"$STAMP_FILE"
  echo "wrote $(wc -l <"$SWEEP_DIR/results.jsonl" | tr -d ' ') results to ${SWEEP_DIR#"$ROOT"/}" >&2
}

main "$@"
