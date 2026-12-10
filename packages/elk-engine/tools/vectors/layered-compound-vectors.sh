#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Records the JVM behaviour of the compound graph layout of org.eclipse.elk.alg.layered (mission 7h, T1, H2, AD-13):
# CompoundGraphPreprocessor, CompoundGraphPostprocessor, CrossHierarchyEdge(Comparator), HierarchicalNodeResizingProcessor and the
# hierarchical driver (ElkLayered.doCompoundLayout / hierarchicalLayout). Runs tools/vectors/LayeredCompoundVectors.java and its helper
# sources in tools/vectors/LayeredCompoundVectors/ (a multi-file program, issue #143) against the source-built oracle jars (AD-3) plus
# the third-party bundles graph.text needs (Xtext standalone). The program is started by jp_run of java-program.sh, which compiles a
# multi-file program with javac and runs its class, from the line
#   jp_run java -cp <classpath> LayeredCompoundVectors.java <outDir> <tools/vectors dir>
# and writes <outDir>/layered-compound.json itself. A plan member outside the ported sets makes the program exit 1 naming the row.
# Usage: layered-compound-vectors.sh <outDir>   (the landed output lives in test/golden/refs/java)
#        layered-compound-vectors.sh --sweep <modelsDir> <outDir> | --dump <case id> <modelsDir> <outDir>   (T13: passed to the program as is)
#        layered-compound-vectors.sh --plan-dump <tools/vectors dir> <modelsDir> <path>...   (diagnosis: passed to the program as is,
#        never cached, after the input check below)
# Honours ELK_ORACLE_DIR (default <repo>/../elk-oracle), P2_BUNDLES and ELK_MODELS_DIR (default <repo>/../../eclipse-elk/elk-models; when
# present, the program audits on stderr that every INCLUDE_CHILDREN input of the models repository is vendored or out of scope). The
# cache key covers the vendored inputs the program reads (under test/golden/inputs) through the program's "// vector-cache inputs:"
# line, and before every run (warm or cold) this script also checks the SHA-256 table embedded in the program against the files on
# disk and fails naming each missing or changed file. Results are cached by salted input hash under
# $ELK_ORACLE_DIR/vector-cache/layered-compound/ (vector-cache.sh) and the run prints one "cache: ..." line. ELK_VECTORS_CACHE=off
# runs it cold, touching no cache.
# Diagnosis aids (environment): COMPOUND_FILTER, COMPOUND_MARKERS, COMPOUND_STATS, COMPOUND_CAP_MB (see the program header);
# the plan dump is the --plan-dump mode above (the program is multi-file: `java ... LayeredCompoundVectors.java` does not compile).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
VECTORS_DIR="$ROOT/tools/vectors"
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
P2_BUNDLES="${P2_BUNDLES:-$HOME/.m2/repository/p2/osgi/bundle}"
PROGRAM="$VECTORS_DIR/LayeredCompoundVectors.java"
# Same list as elkt-vectors.sh (the .elkt loader needs the Xtext standalone setup and Guice).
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
# Why the flag: the "Identity hashes" paragraph in the header of LayeredCompoundVectors.java.
# -XX:-OmitStackTraceInFastThrow keeps the top frame of a NullPointerException the oracle throws repeatedly (the
# recorder prints it with COMPOUND_DISCOVER=1).
ELK_MODELS_DIR="${ELK_MODELS_DIR:-$REPO_ROOT/../../eclipse-elk/elk-models}"
if [ -d "$ELK_MODELS_DIR/tests/layered" ]; then
  export COMPOUND_MODELS_DIR="$ELK_MODELS_DIR"
fi
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions -XX:hashCode=2 -XX:-OmitStackTraceInFastThrow"

main() {
  case "${1:-}" in
    --sweep | --dump | --plan-dump) # T19's modes and the plan dump: the program decides; never cached
      check_models
      local cp
      cp="$(build_classpath)"
      jp_run java -cp "$cp" "$PROGRAM" "$@"
      exit # with the status of the program (a failed compile: javac's)
      ;;
  esac
  [ "$#" -eq 1 ] || die "usage: layered-compound-vectors.sh <outDir>"
  check_models
  [ -f "$ELK_ORACLE_DIR/oracle-build.json" ] ||
    die "$ELK_ORACLE_DIR/oracle-build.json missing; run tools/oracle/build.sh"
  local pinned built cp rc=0
  pinned="$(tr -d '[:space:]' <"$ROOT/tools/oracle/ELK_COMMIT")"
  built="$(oracle_field commit)"
  [ "$pinned" = "$built" ] || die "oracle built from $built, pinned commit is $pinned"
  cp="$(build_classpath)"
  mkdir -p "$1"
  vc_init layered-compound
  vc_run "$VECTORS_DIR/layered-compound-vectors.sh" "$cp" "$PROGRAM" "$1" || rc=$?
  [ "$rc" -eq 0 ] || die "$(basename "$PROGRAM") failed (exit $rc)"
}

main "$@"
