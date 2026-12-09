#!/usr/bin/env bash
# SPDX-License-Identifier: EPL-2.0
# Regenerates the committed oracle golden refs (AD-5) from the pinned
# elk-models corpus. Output is byte-stable: no timestamps.
# Usage: regen-goldens.sh [--set default|algorithms|layered|trees|force-disco|packing|examples]
#   default     test/corpus/manifest.json  -> test/golden/refs/elk
#   algorithms  test/golden/algorithms.json -> test/golden/refs/elk-algorithms
#   layered     test/golden/layered.json   -> test/golden/refs/elk-layered
#   trees       test/golden/trees.json     -> test/golden/refs/elk-trees
#   force-disco test/golden/force-disco.json -> test/golden/refs/elk-force-disco
#   packing     test/golden/packing.json   -> test/golden/refs/elk-packing
#   examples    test/golden/examples.json  -> test/golden/refs/elk-examples
# All sets take the pinned models commit from test/corpus/manifest.json.
# The layered, trees, force-disco, packing and examples sets run the oracle JVM with -XX:hashCode=2 (H4),
# recorded as "jvmFlags" in their _meta.json; the other sets run without it.
# The trees set reads its designed inputs from test/golden/trees-inputs/ in
# the repository (TR2), not from the elk-models checkout; the force-disco set
# likewise from test/golden/force-disco-inputs/ (FD2), and the packing set from
# test/golden/packing-inputs/ (PK2). The examples set reads the input twins of
# the documentation examples (test/docs/examples/) from
# test/golden/examples-inputs/ (docs-publish-prep DP4).
# In the sets that read the elk-models checkout, a manifest path beginning
# "generated/" names a repository file instead: it is read from test/corpus/
# (the generated corpus, absent from elk-models), and its vendored copy is
# compared with that file (#68: the three generated tree inputs of the layered
# set). Every other path is read from elk-models as before.
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
# shellcheck source=tools/lib/repo-root.sh
. "$ROOT/tools/lib/repo-root.sh"
CORPUS_MANIFEST="$ROOT/test/corpus/manifest.json"
MANIFEST="$CORPUS_MANIFEST"
REFS_PARENT="$ROOT/test/golden/refs"
REFS_NAME="elk"
REFS_DIR="$REFS_PARENT/$REFS_NAME"
VENDORED_DIR=""
INPUTS_DIR=""
NEEDS_MODELS=1
ELK_ORACLE_DIR="${ELK_ORACLE_DIR:-$REPO_ROOT/../elk-oracle}"
MODELS_DIR="${ELK_MODELS_DIR:-$REPO_ROOT/../../eclipse-elk/elk-models}"
GENERATED_BY="tools/oracle/regen-goldens.sh"
META_FILE="_meta.json"
JVM_FLAGS=""
LAYERED_JVM_FLAGS="-XX:hashCode=2"
GENERATED_PREFIX="generated/"
GENERATED_ROOT="$ROOT/test/corpus"

die() {
  echo "error: $1" >&2
  exit 1
}

select_set() { # select_set <default|algorithms|layered>
  case "$1" in
    default) ;;
    algorithms)
      MANIFEST="$ROOT/test/golden/algorithms.json"
      REFS_NAME="elk-algorithms"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      VENDORED_DIR="$ROOT/test/golden/inputs"
      ;;
    layered)
      MANIFEST="$ROOT/test/golden/layered.json"
      REFS_NAME="elk-layered"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      VENDORED_DIR="$ROOT/test/golden/inputs/pipeline"
      JVM_FLAGS="$LAYERED_JVM_FLAGS"
      export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions $JVM_FLAGS"
      ;;
    trees)
      MANIFEST="$ROOT/test/golden/trees.json"
      REFS_NAME="elk-trees"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      INPUTS_DIR="$ROOT/test/golden/trees-inputs"
      NEEDS_MODELS=0
      JVM_FLAGS="$LAYERED_JVM_FLAGS"
      export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions $JVM_FLAGS"
      ;;
    force-disco)
      MANIFEST="$ROOT/test/golden/force-disco.json"
      REFS_NAME="elk-force-disco"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      INPUTS_DIR="$ROOT/test/golden/force-disco-inputs"
      NEEDS_MODELS=0
      JVM_FLAGS="$LAYERED_JVM_FLAGS"
      export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions $JVM_FLAGS"
      ;;
    packing)
      MANIFEST="$ROOT/test/golden/packing.json"
      REFS_NAME="elk-packing"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      INPUTS_DIR="$ROOT/test/golden/packing-inputs"
      NEEDS_MODELS=0
      JVM_FLAGS="$LAYERED_JVM_FLAGS"
      export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions $JVM_FLAGS"
      ;;
    examples)
      MANIFEST="$ROOT/test/golden/examples.json"
      REFS_NAME="elk-examples"
      REFS_DIR="$REFS_PARENT/$REFS_NAME"
      INPUTS_DIR="$ROOT/test/golden/examples-inputs"
      NEEDS_MODELS=0
      JVM_FLAGS="$LAYERED_JVM_FLAGS"
      export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:+$JAVA_TOOL_OPTIONS }-XX:+UnlockExperimentalVMOptions $JVM_FLAGS"
      ;;
    *) die "unknown set '$1' (expected default, algorithms, layered, trees, force-disco, packing or examples)" ;;
  esac
}

parse_args() {
  local set_name="default"
  while [ $# -gt 0 ]; do
    case "$1" in
      --set)
        [ $# -ge 2 ] || die "--set needs a value"
        set_name="$2"
        shift 2
        ;;
      *) die "unknown argument '$1'" ;;
    esac
  done
  select_set "$set_name"
}

manifest_commit() {
  node -e 'console.log(JSON.parse(require("fs").readFileSync(process.argv[1], "utf8")).commit)' "$CORPUS_MANIFEST"
}

golden_ids() { # prints one golden id per line
  node -e '
    const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
    for (const g of m.golden) console.log(g.id);
  ' "$MANIFEST"
}

golden_paths() { # prints one golden input path per line
  node -e '
    const m = JSON.parse(require("fs").readFileSync(process.argv[1], "utf8"));
    for (const g of m.golden) console.log(g.path);
  ' "$MANIFEST"
}

# Prints one oracle case per golden entry (JSON Lines). `variant` is always
# sent; `algorithm` only when the entry carries `retarget` (D2). With a
# generated root, a path under GENERATED_PREFIX is read from that root (#68).
write_cases() { # write_cases <input dir> <dest file> [<generated root>]
  node -e '
    const fs = require("fs");
    const [manifest, inputDir, dest, generatedPrefix, generatedRoot] = process.argv.slice(1, 6);
    const m = JSON.parse(fs.readFileSync(manifest, "utf8"));
    const rootOf = (p) => (generatedRoot !== "" && p.startsWith(generatedPrefix) ? generatedRoot : inputDir);
    const lines = m.golden.map((g) => {
      const c = { id: g.id, input: rootOf(g.path) + "/" + g.path, mode: "layout" };
      if (g.retarget !== undefined) c.algorithm = g.algorithm;
      c.variant = g.variant;
      return JSON.stringify(c);
    });
    fs.writeFileSync(dest, lines.join("\n") + "\n");
  ' "$MANIFEST" "$1" "$2" "$GENERATED_PREFIX" "${3:-}"
}

require_models_commit() {
  local expected actual
  expected="$(manifest_commit)"
  [ -d "$MODELS_DIR" ] || die "elk-models not found at $MODELS_DIR (run test/corpus/fetch.sh)"
  actual="$(git -C "$MODELS_DIR" rev-parse HEAD 2>/dev/null)" ||
    die "$MODELS_DIR is not a git repository"
  [ "$actual" = "$expected" ] ||
    die "elk-models at $actual, expected pinned $expected"
}

# The algorithms and layered sets vendor their inputs; they must equal the
# pinned corpus, or the generated corpus for a path under GENERATED_PREFIX.
require_vendored_inputs() {
  local rel
  [ -n "$VENDORED_DIR" ] || return 0
  while IFS= read -r rel; do
    case "$rel" in
      "$GENERATED_PREFIX"*)
        cmp -s "$VENDORED_DIR/$rel" "$GENERATED_ROOT/$rel" ||
          die "vendored input $rel differs from test/corpus/$rel"
        ;;
      *)
        cmp -s "$VENDORED_DIR/$rel" "$MODELS_DIR/$rel" ||
          die "vendored input $rel differs from the pinned corpus"
        ;;
    esac
  done < <(golden_paths)
}

write_meta() { # write_meta <dest file>
  node -e '
    const fs = require("fs");
    const [build, corpusManifest, generatedBy, jvmFlags] = process.argv.slice(1, 5);
    const b = JSON.parse(fs.readFileSync(build, "utf8"));
    const m = JSON.parse(fs.readFileSync(corpusManifest, "utf8"));
    const meta = {
      elkCommit: b.commit,
      patches: b.patches,
      jdk: b.jdk,
      modelsCommit: m.commit,
      generatedBy,
    };
    if (jvmFlags !== "") meta.jvmFlags = jvmFlags;
    fs.writeFileSync(process.argv[5], JSON.stringify(meta, null, 2) + "\n");
  ' "$ELK_ORACLE_DIR/oracle-build.json" "$CORPUS_MANIFEST" "$GENERATED_BY" "$JVM_FLAGS" "$1"
}

run_harness() { # run_harness <outDir> <casesFile>
  if [ -n "$INPUTS_DIR" ]; then
    write_cases "$INPUTS_DIR" "$2"
  else
    write_cases "$MODELS_DIR" "$2" "$GENERATED_ROOT"
  fi
  "$ROOT/tools/oracle/run.sh" --cases "$2" "$1"
}

stage_refs() { # stage_refs <harnessOut> <stagingDir>; returns count via stdout
  local out="$1" stage="$2" id count=0
  while IFS= read -r id; do
    cp "$out/$id.json" "$stage/$id.json"
    count=$((count + 1))
  done < <(golden_ids)
  write_meta "$stage/$META_FILE"
  echo "$count"
}

swap_dirs() { # swap_dirs <stagingDir>; replaces REFS_DIR in two renames
  local stage="$1" old="$1.old"
  chmod 755 "$stage"
  if [ -d "$REFS_DIR" ]; then
    mv "$REFS_DIR" "$old"
  fi
  mv "$stage" "$REFS_DIR"
  rm -rf "$old"
}

cleanup() {
  rm -rf "${OUT_DIR:-}" "${STAGE_DIR:-}" "${CASES_FILE:-}"
}

main() {
  local count start elapsed
  parse_args "$@"
  if [ "$NEEDS_MODELS" = 1 ]; then
    require_models_commit
    require_vendored_inputs
  fi
  mkdir -p "$REFS_PARENT"
  OUT_DIR="$(mktemp -d)"
  STAGE_DIR="$(mktemp -d "$REFS_PARENT/.$REFS_NAME-staging.XXXXXX")"
  CASES_FILE="$(mktemp)"
  trap cleanup EXIT
  start=$SECONDS
  run_harness "$OUT_DIR" "$CASES_FILE"
  elapsed=$((SECONDS - start))
  count="$(stage_refs "$OUT_DIR" "$STAGE_DIR")"
  swap_dirs "$STAGE_DIR"
  echo "wrote $count refs + $META_FILE to test/golden/refs/$REFS_NAME (harness ${elapsed}s)" >&2
}

main "$@"
