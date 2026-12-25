#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Mission 7h, T13 (H5). ORIGIN: tools/oracle/compound-sweep.sh (7g, T19), copied. Runs the oracle's recursive engine on three families of
# hierarchical cases and writes one line per case to test/corpus/.compound-sweep/results.jsonl (gitignored): the SHA-256 of the canonical
# laid-out graph, or a throws / timeout status.
#   a  the label sweep's models (label- or comment-bearing .elkt of tests/layered, tickets/layered, examples) that set INCLUDE_CHILDREN
#      x default + 4 directions
#   b  every .elkt/.json of the same directories that sets INCLUDE_CHILDREN x default + 4 directions
#   c  every realworld/ptolemy/hierarchical/*.json x 4 directions, hierarchyHandling INCLUDE_CHILDREN set on the root (no file holds it)
# A model naming an unregistered algorithm (elk.stress) is out of scope, counted per part on stderr. test/corpus/compound-sweep.test.ts
# replays the cases through the port. Line format and case ids: the "--sweep / --dump" section of
# tools/vectors/LayeredCompoundVectors/LayeredCompoundVectorsSweep.java (a multi-file program since issue #143, run through jp_run of
# tools/vectors/java-program.sh from the repo root).
# Skipped when the sweep dir is fresh: same oracle manifest without builtAt (oracle_manifest),
# same recorder sources (every file jp_sources lists) and java-program.sh, which
# decides how they are built, same models commit, same input hash. The stamp does
# not cover diagnosis-aid environment variables (COMPOUND_SWEEP_ONLY, COMPOUND_SWEEP_DUMP_DIR): run --force after a run that set one.
# Uses the classpath and JVM flags of tools/vectors/layered-compound-vectors.sh (constant identity hash).
# Usage: compound-sweep.sh [--force]   (COMPOUND_SWEEP_DIR overrides the output directory)
# Diagnosis of cases: compound-sweep.sh --dump <case id>... <outDir>  (writes the canonical form the hash is taken over)
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
# shellcheck source=tools/lib/oracle-identity.sh
. "$ROOT/tools/lib/oracle-identity.sh"
ELK_MODELS_DIR="${ELK_MODELS_DIR:-$REPO_ROOT/../../eclipse-elk/elk-models}"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
SWEEP_DIR="${COMPOUND_SWEEP_DIR:-$ROOT/test/corpus/.compound-sweep}"
STAMP_FILE="$SWEEP_DIR/.stamp"
PROGRAM="$ROOT/tools/vectors/LayeredCompoundVectors.java"
SWEEP_DIRS=(tests/layered tickets/layered examples)
PTOLEMY_DIR="realworld/ptolemy/hierarchical"
# Same list as layered-compound-vectors.sh.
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

model_files() { # one path (relative to the models dir) per line, C-locale order, of every model any part reads
  (
    cd "$ELK_MODELS_DIR"
    find "${SWEEP_DIRS[@]}" -type f \( -name '*.elkt' -o -name '*.json' \) -print0 | xargs -0 grep -l 'INCLUDE_CHILDREN' || true
    find "$PTOLEMY_DIR" -type f -name '*.json'
  ) | LC_ALL=C sort -u
}

models_present() { # every directory a part reads exists
  local d
  for d in "${SWEEP_DIRS[@]}" "$PTOLEMY_DIR"; do
    [ -d "$ELK_MODELS_DIR/$d" ] || return 1
  done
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

# The same JVM flags as layered-compound-vectors.sh: a constant identity hash makes identity-hashed collections iterate in
# insertion order; the top frame of a repeated NullPointerException stays in the trace.
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -XX:-OmitStackTraceInFastThrow"

run_program() { # run_program <mode args>...; the recorder's sweep and dump modes, through jp_run from the repo root
  local cp
  cp="$(build_classpath)"
  (cd "$ROOT" && jp_run java -cp "$cp" "$PROGRAM" "$@")
}

dump_cases() { # dump_cases <outDir> <case id>...
  local out="$1"
  shift
  models_present || die "sweep inputs missing under $ELK_MODELS_DIR; run test/corpus/fetch.sh"
  run_program --dump "$@" "$ELK_MODELS_DIR" "$out" || die "$(basename "$PROGRAM") --dump failed"
}

main() {
  local force=0 stamp
  if [ "${1:-}" = "--dump" ]; then
    [ "$#" -ge 3 ] || die "usage: compound-sweep.sh --dump <case id>... <outDir>"
    dump_cases "${!#}" "${@:2:$#-2}"
    return 0
  fi
  [ "${1:-}" = "--force" ] && force=1
  models_present || die "sweep inputs missing under $ELK_MODELS_DIR; run test/corpus/fetch.sh"
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  stamp="$(compute_stamp)"
  if [ "$force" -eq 0 ] && [ -f "$STAMP_FILE" ] && [ "$(cat "$STAMP_FILE")" = "$stamp" ]; then
    echo "compound sweep fresh in ${SWEEP_DIR#"$ROOT"/} (use --force to rerun)" >&2
    return 0
  fi
  rm -rf "$SWEEP_DIR"
  mkdir -p "$SWEEP_DIR"
  run_program --sweep "$ELK_MODELS_DIR" "$SWEEP_DIR" ||
    die "$(basename "$PROGRAM") build or --sweep failed (javac's messages, if any, are above)"
  [ -s "$SWEEP_DIR/results.jsonl" ] || die "the sweep produced no results"
  echo "$stamp" >"$STAMP_FILE"
  echo "wrote $(wc -l <"$SWEEP_DIR/results.jsonl" | tr -d ' ') results to ${SWEEP_DIR#"$ROOT"/}" >&2
}

main "$@"
