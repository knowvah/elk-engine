# shellcheck shell=bash
# SPDX-License-Identifier: EPL-2.0
# Result cache for the vector scripts (mission 4e, C4; decisions D1, D3, D4). Sourced, after their own definitions, by
# every tools/vectors/*-vectors.sh that runs its programs through vc_run (elkt-vectors.sh, elkj-vectors.sh and the
# recorder scripts); not executed. A program's results are reused only when everything they
# depend on is byte-identical, so a warm run proves the refs equal the cached outputs (a cold run or a miss proves
# they equal the oracle).
#   salt   = sha256 over the program's entry source, the calling script, this file, $ELK_ORACLE_DIR/oracle-build.json
#            without its "builtAt" member (issue #183, vector-cache-key D1: the commit, the patch list, the JDK line and
#            the jars map stay; oracle_manifest of tools/lib/oracle-identity.sh), the classpath string, `java -version`
#            output, every other source of a multi-file program (each framed with its repository path), java-program.sh,
#            which decides how a program is built and started, and oracle-identity.sh, which decides what is read of
#            the oracle (vc_run adds it to vc_salt's digest; oracle-identity-reader D3): a recorder edit, a new commit,
#            patch, JDK or jar (adopting a bundle for recorders) starts afresh; a `build.sh --record-only` or a rebuild
#            that leaves all of those as they were does not. The manifest names each patch by its file name and each jar
#            by its path, not by content: after a patch is edited in place under the same name, or the jars are rebuilt
#            at the same paths from other sources, run with ELK_VECTORS_CACHE=off or clear $ELK_ORACLE_DIR/vector-cache,
#            or a warm hit returns the old outputs.
#            The JVM's "Picked up JAVA_TOOL_OPTIONS: ..." banners are left out: heap and GC flags (the round-trip
#            recorder needs a large heap) do not change what is recorded, and must not turn a warm run cold.
#   inputs = per whole program (vector-cache-key D2): sha256 over the files under the paths its entry source declares
#            on lines `// vector-cache inputs: <path>...` (or `none`) starting in column 0, each relative to $ROOT, a
#            directory walked at any depth (sorted relative paths and bytes); a helper source of a multi-file program
#            carries no marker. An edit to another recorder or to an undeclared file leaves the entry warm.
#            Adding a recorder or a read: declare every in-package file or directory the program reads, in the same
#            change; the fitness test below sees only path literals, so a path built at run time is declared by its
#            parent directory. A whole program with no such line (an indented one is named), an empty one, or a
#            declared path that is absolute, has a `..` segment, ends in a slash, is `.`, is unnormalized or is missing
#            is refused before that program launches, cache on or off: one line "error: vector-cache: <Program>: <why>",
#            where <why> names the rule that failed, and a non-zero status (a script that loops over several programs
#            may already have run the ones before it). test/architecture/vector-cache-inputs.fitness.test.ts holds each
#            declaration to the program's path literals. Outside the package ($ELK_MODELS_DIR, the oracle) and the
#            environment are not keyed (issue #215): an evidence run that sets an output-changing variable sets
#            ELK_VECTORS_CACHE=off.
# Layout under $ELK_ORACLE_DIR/vector-cache/<elkt|elkj>/<Program>/<salt>/:
#   <inputs>/  whole-program entry: the program's output file(s) plus a .done marker written last (anything without
#              .done is discarded and recorded again).
#   rows/      per-row programs (VC_ROW_PROGRAMS): passed as the recorder's <cacheDir>; each row is keyed by
#              sha256(id NUL text) inside the recorder, so a new scenario records one row. They carry no marker.
# Old salts are never pruned; `rm -rf "$ELK_ORACLE_DIR/vector-cache"` clears everything.
# ELK_VECTORS_CACHE=off reads and writes no cache and passes no <cacheDir>.
# stderr, one line per program: "cache: <Program> hit" | "cache: <Program> recorded" |
#   "cache: <Program> rows <hit>/<recorded>" (the recorder's "cached"/"done" lines) | "cache: off".
# Every run passes the pinned ELK commit to the recorder as -Delk.commit, read by oracle_pin of oracle-identity.sh from
# $ROOT/tools/oracle/ELK_COMMIT (issue #96): the recorders stamp their vector file with it and hold no copy. It is not
# part of the salt: the caller has checked that oracle-build.json, which is, names the same commit.
# Every program starts through jp_run of java-program.sh (issue #50): a single-file program by the source launcher
# line written here, a multi-file one (a directory beside <Program>.java) compiled by javac first.
# Gives the caller oracle_pin and oracle_manifest: a script that sources this file does not source oracle-identity.sh.
# Expects from the caller: ROOT, ELK_ORACLE_DIR, VECTORS_DIR and die(). Callers run vc_run as `vc_run ... || rc=$?`,
# where errexit does not apply, so every step below that can fail returns its status explicitly.

# shellcheck source=tools/vectors/java-program.sh
. "$VECTORS_DIR/java-program.sh"
# shellcheck source=tools/lib/oracle-identity.sh
. "$VECTORS_DIR/../lib/oracle-identity.sh"

VC_ROW_PROGRAMS="ElkjRoundTripVectors ElkjWriteVectors"
VC_SELF="$VECTORS_DIR/vector-cache.sh"
VC_ROOT=""
VC_JAVA_VERSION=""
VC_PIN=""

# vc_digest (f:<path> | o:<text> | s:<string>)...; sha256 of each part framed as "<kind> <length>\n<bytes>"
vc_digest() {
  # o: is the text of oracle_manifest as $(...) returns it, so without its final newline: it is framed as f, as the file
  # with that newline would be.
  node -e '
    const fs = require("fs");
    const h = require("crypto").createHash("sha256");
    for (const arg of process.argv.slice(1)) {
      const kind = arg.slice(0, 1);
      const text = arg.slice(2);
      const bytes = kind === "f" ? fs.readFileSync(text) : Buffer.from(kind === "o" ? `${text}\n` : text, "utf8");
      h.update(`${kind === "o" ? "f" : kind} ${bytes.length}\n`);
      h.update(bytes);
    }
    console.log(h.digest("hex"));
  ' "$@"
}

# vc_inputs_digest <path>...; sha256 over the sorted relative paths and bytes of the files under them
vc_inputs_digest() {
  node -e '
    const fs = require("fs");
    const path = require("path");
    const root = process.argv[1];
    const files = new Set();
    const walk = (rel) => {
      if (!fs.statSync(path.join(root, rel)).isDirectory()) return void files.add(rel);
      for (const e of fs.readdirSync(path.join(root, rel), { withFileTypes: true })) {
        const child = path.posix.join(rel, e.name);
        if (e.isDirectory()) walk(child);
        else if (e.isFile()) files.add(child);
      }
    };
    for (const rel of process.argv.slice(2)) walk(rel);
    const h = require("crypto").createHash("sha256");
    for (const rel of [...files].sort((a, b) => (a < b ? -1 : a > b ? 1 : 0))) {
      const bytes = fs.readFileSync(path.join(root, rel));
      h.update(`${rel}\0${bytes.length}\n`);
      h.update(bytes);
    }
    console.log(h.digest("hex"));
  ' "$ROOT" "$@"
}

# vc_declared_inputs <program>; its marker's paths, one per line, or a refusal and status 1 (vector-cache-key D2)
vc_declared_inputs() {
  node -e '
    const fs = require("fs");
    const path = require("path");
    const [root, program] = process.argv.slice(1);
    const marker = "// vector-cache inputs:";
    const refuse = (why) => {
      console.error(`error: vector-cache: ${path.basename(program, ".java")}: ${why}`);
      process.exit(1);
    };
    const all = fs.readFileSync(program, "utf8").split("\n");
    const lines = all.filter((l) => l.startsWith(marker));
    if (lines.length === 0) {
      const indented = all.findIndex((l) => l.trimStart().startsWith(marker));
      refuse(`no "${marker}" line` + (indented < 0 ? "" : ` in column 0 (line ${indented + 1} is indented)`));
    }
    const paths = lines.flatMap((l) => l.slice(marker.length).trim().split(/\s+/).filter((w) => w !== ""));
    if (paths.length === 0) refuse(`empty "${marker}" line`);
    if (paths.includes("none") && paths.length > 1) refuse("\"none\" beside other inputs");
    for (const p of paths.filter((w) => w !== "none")) {
      // One reason per rule, checked in this order; the fitness test pathProblem gives the same reasons.
      if (path.posix.isAbsolute(p)) refuse(`declared input ${p} is absolute`);
      if (p.split("/").includes("..")) refuse(`declared input ${p} has a .. segment`);
      if (p.endsWith("/")) refuse(`declared input ${p} ends in a slash`);
      if (p === ".") refuse("declared input . names the whole package");
      const normal = path.posix.normalize(p);
      if (normal !== p) refuse(`declared input ${p} is not normalized (write ${normal})`);
      if (!fs.existsSync(path.join(root, p))) refuse(`declared input ${p} does not exist`);
      console.log(p);
    }
  ' "$ROOT" "$1"
}

vc_program_inputs() { # vc_program_inputs <program>; the <inputs> key of a whole program: the digest of what it declares
  local listed paths=() p
  listed="$(vc_declared_inputs "$1")" || return
  while IFS= read -r p; do
    [ -z "$p" ] || paths+=("$p")
  done <<<"$listed"
  vc_inputs_digest ${paths[@]+"${paths[@]}"}
}

vc_enabled() {
  case "${ELK_VECTORS_CACHE:-}" in
    "") return 0 ;;
    off) return 1 ;;
    *) die "ELK_VECTORS_CACHE must be unset or off, not '$ELK_VECTORS_CACHE'" ;;
  esac
}

vc_init() { # vc_init <lang>; once per script run, before the first vc_run
  vc_enabled || return 0
  VC_ROOT="$ELK_ORACLE_DIR/vector-cache/$1"
  VC_JAVA_VERSION="$(java -version 2>&1 | grep -v '^Picked up ')"
}

# Code review: the split changes every recorder source, so caches and stamps invalidate once and the first run is cold.
# Revisit if a cold-run time budget is enforced in CI.
vc_salt() { # vc_salt <callingScript> <classpath> <program>
  local helpers=() source manifest listed
  # On lines of their own: inside vc_digest's arguments or < <(...) a failed read would go unnoticed.
  manifest="$(oracle_manifest)" || return
  listed="$(jp_sources "$3")" || return
  while IFS= read -r source; do
    helpers+=("s:${source#"$ROOT"/}" "f:$source")
  done < <(tail -n +2 <<<"$listed")
  vc_digest "f:$3" "f:$1" "f:$VC_SELF" "o:$manifest" "s:$2" "s:$VC_JAVA_VERSION" \
    ${helpers[@]+"${helpers[@]}"} "f:$VC_JAVA_PROGRAM"
}

vc_is_row_program() { # vc_is_row_program <Program>
  case " $VC_ROW_PROGRAMS " in *" $1 "*) return 0 ;; *) return 1 ;; esac
}

vc_run() { # vc_run <callingScript> <classpath> <program> <outDir>; runs (or reuses) one vector program
  local script="$1" cp="$2" program="$3" out="$4" name salt inputs=""
  name="$(basename "$program" .java)"
  # A whole program without a usable marker is refused in both modes, before it launches (vector-cache-key D2: fail
  # closed).
  if ! vc_is_row_program "$name"; then
    inputs="$(vc_program_inputs "$program")" || return
  fi
  # Read once, on a line of its own: inside a launch's arguments a failed read would go unnoticed.
  VC_PIN="$(oracle_pin)" || return
  if ! vc_enabled; then
    echo "cache: off" >&2
    jp_run java -Delk.commit="$VC_PIN" -cp "$cp" "$program" "$out" "$VECTORS_DIR"
    return
  fi
  salt="$(vc_salt "$script" "$cp" "$program")" || return
  salt="$(vc_digest "s:$salt" "f:$ORACLE_IDENTITY")" || return
  if vc_is_row_program "$name"; then
    vc_run_rows "$cp" "$program" "$out" "$name" "$VC_ROOT/$name/$salt/rows"
  else
    vc_run_whole "$cp" "$program" "$out" "$name" "$VC_ROOT/$name/$salt/$inputs"
  fi
}

vc_run_whole() { # vc_run_whole <classpath> <program> <outDir> <Program> <entryDir>
  local cp="$1" program="$2" out="$3" name="$4" entry="$5" stage rc f
  # Code review: vector cache hits are not digest-verified. Revisit if the cache directory is ever shared across
  # machines or CI jobs.
  if [ -f "$entry/.done" ]; then
    for f in "$entry"/*; do
      cp "$f" "$out/" || return
    done
    echo "cache: $name hit" >&2
    return 0
  fi
  rm -rf "$entry" && mkdir -p "$(dirname "$entry")" || return
  stage="$(mktemp -d "$(dirname "$entry")/.stage.XXXXXX")" || return
  rc=0
  jp_run java -Delk.commit="$VC_PIN" -cp "$cp" "$program" "$stage" "$VECTORS_DIR" || rc=$?
  if [ "$rc" -ne 0 ]; then
    rm -rf "$stage"
    return "$rc"
  fi
  for f in "$stage"/*; do
    cp "$f" "$out/" || return
  done
  mv "$stage" "$entry" && : >"$entry/.done" || return
  echo "cache: $name recorded" >&2
}

vc_run_rows() { # vc_run_rows <classpath> <program> <outDir> <Program> <rowsDir>
  local cp="$1" program="$2" out="$3" name="$4" rows="$5" log rc hit recorded
  mkdir -p "$rows" || return
  log="$(mktemp "${TMPDIR:-/tmp}/vector-cache.XXXXXX")" || return
  rc=0
  # The recorder's stderr stays live (tee) and is kept for the hit/recorded counts; its stdout passes through on fd 3.
  {
    jp_run java -Delk.commit="$VC_PIN" -cp "$cp" "$program" "$out" "$VECTORS_DIR" "$rows" 2>&1 >&3 3>&- |
      tee "$log" >&2
  } 3>&1 || rc=$?
  hit="$(grep -c '^cached ' "$log" || true)"
  recorded="$(grep -c '^done ' "$log" || true)"
  rm -f "$log"
  [ "$rc" -eq 0 ] || return "$rc"
  echo "cache: $name rows $hit/$recorded" >&2
}
