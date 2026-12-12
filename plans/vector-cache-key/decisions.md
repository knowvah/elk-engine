<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: vector-cache-key (issue #183, umbrella of #134 #136 #179)

Pre-made at planning, in an unattended run on 2026-12-10. Each one binds the executor; contradicting one is stop 3.
Rulings checked: R1 applies to one inventory (the count of programs that carry a marker, 42, in the new fitness test);
R2 does not apply (no ELK defect).

Paths without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18). Line numbers cite the
base `2ab3cbb3`.

## Auto-confirmed (unattended)

### D1. The salt covers `oracle-build.json` without `builtAt` {#d1}

#183 leaves the choice to the maintainer at approval. The approval comment (2026-12-10) says: "For now, adopting a
bundle for recorders costs a cold run of every recorder and is acceptable." So the cache does not have to survive a new
`BUNDLES` entry, only a re-record that changes nothing a recorder can observe.

- **Chosen:** #179 option 2 without the per-script jar filter. `vc_salt` (`tools/vectors/vector-cache.sh:98-105`)
  keeps every part it has, in the same order, but the `oracle-build.json` part becomes that file's bytes with the
  member `"builtAt":"<value>",` removed. That is the exact form `tools/oracle/build.sh:156` writes. The part stays framed
  as `f <byte length>\n<bytes>`. Implementation: a new part kind in `vc_digest` (for example `o:<path>`) that reads the
  file, deletes the first match of `/"builtAt":"[^"]*",/`, and frames the rest with the letter `f`. The commit, the
  patch list, the JDK line and the `jars` map stay in the salt, and the classpath string stays too.
- **Consequences:** `build.sh --record-only` with unchanged jars keeps every entry warm, and so does a full rebuild at
  the same commit, patches, JDK and jar paths. A new patch, a new commit, a new JDK or a new bundle (a new `jars` entry
  and one more classpath jar) still colds every recorder. That is what the runbook line says (D5).
- **Why the textual strip and not `JSON.parse`:** `test/vectors/java-program.test.ts:262` writes the fixture
  `{"commit":"0"}\n` and `:297-320` expects the raw bytes framed as `f`. That test is frozen (AD-13). A file without
  `builtAt` hashes exactly as before only if the strip is textual and the framing stays `f`. A file whose `builtAt` is
  not in `build.sh`'s form keeps its bytes. That is conservative: the entry goes cold, it is never wrongly warm.
- **Rejected: #179 option 3** (`build.sh --record-only` keeps `builtAt` when nothing else changed). It fixes only
  `--record-only` and leaves a same-identity rebuild cold. It makes `builtAt` mean something other than "when this file
  was written". It also edits `build.sh`, which `test/architecture/oracle-build.test.ts` exercises, for no gain over D1.
- **Rejected: the per-script jar filter** of #179 option 2 ("not jars the script does not load"). The maintainer's
  comment makes it unnecessary. It is also not statically sound: oracle jars register
  `META-INF/services/org.eclipse.elk.core.data.ILayoutMetaDataProvider` (checked with `unzip -l` on the `alg.layered`
  and `graph.text` jars at planning). So a jar can change the algorithms and options any recorder sees without the
  recorder naming one of its classes.
- **Rejected: #179 option 1** (leave it). #183 is approved to change it.

### D2. Each whole-program recorder declares its data inputs in its entry source {#d2}

Today `vc_inputs_digest` (`:56-79`) hashes every file under `VC_INPUT_DIRS` (`:38`), once per script (`vc_init`,
`:89-94`), into every whole-program entry path (`vc_run`, `:127`). This is the self-assessment case, with four
significantly different approaches:

- **A (chosen): a marker in the program's entry `.java`.** One or more comment lines `// vector-cache inputs: <path>…`,
  where each path is relative to the package root (`$ROOT`). A directory is walked recursively; a file is read as is. A
  program that reads no data file says `// vector-cache inputs: none`. `vc_run` reads the marker of a whole program,
  hashes exactly those paths with today's framing (sorted relative paths, `<rel>\0<length>\n<bytes>`), and uses the
  result as the `<inputs>` directory, so the entry layout `<salt>/<inputs>/` is unchanged. Why A: the declaration sits
  beside the code that reads the files. Editing it is an edit to the program source, which is already in that
  program's salt, so it colds only that program. The four looping scripts (`elkt`, `elkj`, `elkr`, `dot`) need no
  per-program table. A fitness test can check the declaration against the same file's string literals (D3).
- **B (rejected): extra `vc_run` arguments in the calling script.** The looping scripts would need a
  program-to-paths `case` table. The declaration would sit away from the reads. The fitness test would have to parse
  shell.
- **C (rejected): a central table in `vector-cache.sh`.** That file is in every salt, so any edit to the table colds
  every program: the defect #183 removes.
- **D (rejected): the program's own sources only, with no data.** That is wrong. The lexer cases (`*-cases.txt`), the
  scenario directories and `test/corpus/generated/*.json` decide the output.

Rules for A:

- **What to declare:** every path inside the package that the program, or a helper source under
  `tools/vectors/<Program>/`, reads at runtime. Declare a directory when the program lists or walks it, or reads a table
  of files under a prefix literal. Declare a file when the program reads a fixed name. The planning survey, a read-only
  agent over all 44 programs, is in `.agent-notes/vector-cache-key-planning.md`. It is a starting point and must be
  checked against source: the fitness test is the bar. It found that most programs read paths that today's digest never
  covered: `test/golden/inputs/**` (the ten layered recorders, `LastUlpVectors`) and `test/corpus/generated/*.json`
  (disco, force, mrtree, radial, spore, topdownpacking, vertiflex). Declaring them widens those keys on purpose. The
  issue asks for "the files each program reads", and today a warm hit returns before the program's own sha-256 table
  check (`vc_run_whole`, `:135-141`), so a changed golden input goes unnoticed on a warm run.
- **Not declared:** anything outside the package. That covers `$ELK_MODELS_DIR` (pinned by
  `test/corpus/manifest.json` and by the recorders' `models:` sha tables), the oracle, and `~/.m2`. It also covers the
  program's own `.java` sources, which are in the salt (`LastUlpVectors` and `RadialVectors` read their own source as
  data: covered).
- **Row programs** (`VC_ROW_PROGRAMS`: `ElkjRoundTripVectors`, `ElkjWriteVectors`) carry no marker. Their rows are
  keyed inside the recorder by `sha256(id NUL text)` and they never used the inputs digest. Keep it so.
- **Fail closed:** `vc_run` of a whole program with no marker, with an empty marker, or with a declared path that is
  absolute, contains `..`, or does not exist returns non-zero with one stderr line naming the program and the reason.
  It never falls back to a broad digest.
- `VC_INPUT_DIRS` and the global `VC_INPUTS` go. `vc_init` keeps `VC_ROOT` and `VC_JAVA_VERSION`. The digest function
  takes paths as arguments (for example `vc_inputs_digest <path>…`). The trick in
  `.agent-notes/run-lines-name-scripts.md` (print the digest without a JVM) keeps working with explicit paths.

### D3. Tests: two new files, written first; every existing test stays byte-identical {#d3}

- **`test/vectors/vector-cache.test.ts`** (new; TDD, red before T1's code). It drives the real `vc_run` with a stub
  `java` first on `PATH`, in the style of `test/vectors/java-program.test.ts:49-60`. The stub writes one output file
  and logs its argv. It runs in a scratch `ROOT` with two programs, `AVectors.java` and `BVectors.java`, each with a
  marker. It proves #183's (a)-(c) and the edges D1 and D2 add:
  (a) a `builtAt`-only rewrite of `oracle-build.json` → `cache: AVectors hit`, and the stub not called;
  (b) an edit to `AVectors.java` → `AVectors recorded`;
  (c) an edit to `BVectors.java` → `AVectors hit`;
  (d) an edit to a file `AVectors` declares → `recorded`; an edit to an undeclared file under `tools/vectors/` → `hit`;
  (e) a change to `commit`, to `patches` or to the `jars` map → `recorded`;
  (f) no marker, and a declared path that is missing, each → non-zero exit, a named stderr line, and no stub call.
  Assert the exact stderr lines and the stub call log, not truthiness.
- **`test/architecture/vector-cache-inputs.fitness.test.ts`** (new). It computes the whole-program set statically:
  the `PROGRAM="$VECTORS_DIR/<Name>.java"` lines of every `tools/vectors/*.sh` that calls `vc_run`, plus the
  `-name '<glob>'` patterns in the `programs()` of the looping scripts, minus `VC_ROW_PROGRAMS`. It then asserts:
  1. the set is exactly the set of entry files that carry a marker: 42 at planning. This is an inventory (R1), so
     journal any change with its reason;
  2. every declared path exists, is relative, and has no `..`;
  3. coverage: in each program's sources (the entry plus `tools/vectors/<Name>/**/*.java`), every string literal naming
     a non-`.java`, non-`.sh` entry directly under `tools/vectors/` (other than the program's own helper directory),
     every literal starting `test/` or `../../test/`, and every `repo:<path>` table token, is equal to or under a
     declared path. A prefix literal such as `"test/golden/inputs/"` therefore needs `test/golden/inputs` declared:
     coarse, but never too narrow;
  4. the checker names each gap: a negative case on synthetic text.
- **Frozen (AD-13):** `test/vectors/java-program.test.ts` (including the two salt tests at `:308-320`) and
  `test/architecture/elk-pin.fitness.test.ts` stay byte-identical. D1's framing exists so that they still pass. If one
  can pass only by changing an expected value, that is stop 4.

### D4. The proof: a full cold run, then a live warm run after `--record-only` {#d4}

- **Cold (queue gate 7, #183's last item):** after every edit that can move a salt (T1-T3), run every one of the 28
  `vc_run` scripts into `test/golden/refs/java`. The 27 short ones go one at a time under the load gate. `elkj` runs
  detached: about 3 h 20 min (12,054 s on 2026-12-10 in recorder-splits, row 130), and its row caches go cold too,
  because `vector-cache.sh` is in every salt. Then `git diff --exit-code 2ab3cbb3 -- packages/elk-engine/test/golden/refs/`
  must be empty, and `git status --porcelain` there must be empty. Every program prints `recorded` (or
  `rows 0/<n>`).
- **Live (a):** then run `tools/oracle/build.sh --record-only`, the writer the queue allows for `elk-oracle`. First
  check that its output differs from the old file only in `builtAt` (save a copy under `$TMPDIR`, `diff` both). Then
  rerun all 28 scripts into a fresh `$TMPDIR` directory. Every whole program must print `hit`, every row program
  `rows <n>/0`, and every output must be `cmp`-identical to its ref. If `--record-only` changes anything besides
  `builtAt`, stop 5 applies.
- **Live (b), (c):** add a temporary comment line to `tools/vectors/ElktLexerVectors.java` and run
  `tools/vectors/elkt-vectors.sh` into `$TMPDIR`. `ElktLexerVectors` must print `recorded` and the other three
  `hit`. Then revert the edit (no commit) and confirm `git diff --quiet`.
- Journal the old and new salts and digests that the cache prints: the `<salt>/<inputs>` directory names of one entry
  before and after.
- **Rejected:** proving with unit tests only. #183 asks for the cold run, and the live run is the scenario #179 reports.
  **Rejected:** `ELK_VECTORS_CACHE=off` for the cold run. It would leave the cache empty and the live warm proof
  impossible.

### D5. Docs: every present-tense description of the key, plus the runbook line {#d5}

- `tools/oracle/README.md:40-42` (after the `--record-only` paragraph): add the runbook line #179 asks for, in the
  maintainer's terms. Adopting a bundle for recorders (a new `BUNDLES` entry, so a new `jars` entry) costs a cold run
  of every recorder, which is accepted. A `--record-only`, or a rebuild that leaves the commit, patches, JDK and jars as
  they were, keeps the vector cache warm, since `builtAt` is not in its salt. This file is English-only.
- Update each present-tense claim about the salt or the inputs digest:
  - the header of `tools/vectors/vector-cache.sh:3-34`;
  - `docs/architecture/grandom.md:202-208` (the "must not be edited casually" paragraph);
  - `docs/architecture/elk-json-text.md:273-285`, the **Cache** paragraph and its evidence rule: a warm run is now also
    valid after a change outside the program's salt and declared inputs;
  - `docs/architecture/alg-common.md:299-300` (now: the digest does not cover `$ELK_MODELS_DIR`; `test/golden/inputs/`
    is covered where declared);
  - `docs/architecture/core-engine.md:362-363` (adding a file under `tools/vectors/` no longer colds every recorder);
  - `docs/architecture/elk-upgrade.md:210-211` (the hazard is now "cold after a build that changes the commit, patches,
    JDK or jars").
- Run `grep -rn "inputs digest\|vector-cache.sh\|every file under tools/vectors" docs packages/elk-engine/tools` again
  at T3 and fix any other present-tense claim. Past-tense records (`plans/`, dated history in `docs/conformance.md`)
  stay. `docs/conformance.md:471-473` stays as it is: a new patch still changes `patches`, so it is still true.
- Prettier-format the markdown. `docs/conformance.md` is not edited, so no translated page goes stale.

### D6. Out of scope, and one follow-up {#d6}

- Env-driven output is not in the key: `JAVA_TOOL_OPTIONS` from the caller (the #135 comment on #183), and `*_FILTER`,
  `MRTREE_ONLY`, `MRTREE_FILE`, `*_CAP_MB` and `DISCO_UNPINNED` (the planning survey). Neither are the contents of
  `$ELK_MODELS_DIR`. Each script's header tells the user to pair the evidence modes with `ELK_VECTORS_CACHE=off`. At
  T5, after `gh issue list --state open --search "vector-cache"`, file one `follow-up` with `cause:tooling` (not
  `queue:ready`) that lists them, so the evidence outlives #183. If an open issue already covers it, comment there.
- #139 (the sweep cache), #130 row 5, #135, #143, #199 (the shell pin reader, which also touches `vc_elk_commit`): not
  touched.
- No ref changes. A changed byte under `test/golden/refs/` is an AD-13 STOP (stop 4).

## Baseline {#baseline}

On the base `2ab3cbb3` (`chore/issue-queue`, clean tree), during planning:

- `npm run format:check` and `npm run typecheck` exit 0. `npm run complexity` printed no violation, and the two
  AST-only functions are as before.
- `npm test`, with the nine sweep dirs set to `/nonexistent`: 1,260 files passed, 9 skipped; 52,136 tests passed, 92
  skipped, 0 failed (200 s).
- Oracle: `oracle-build.json` names `8bca22f4`, patches 0001-0004, `builtAt` 2026-11-25T00:05:58Z, JDK 21.0.1.
  `git -C ~/git/knowvah/elk log 8bca22f4..HEAD` is not empty (`7da82fb1` and older). It is to be journaled as earlier
  missions did. This mission changes no ELK-facing code, and the cold run is against the pinned oracle.
- 28 namespaces under `~/git/knowvah/elk-oracle/vector-cache/`.
