<!-- SPDX-License-Identifier: EPL-2.0 -->

# alg-common-hashcode-compile: mission brief (issue #135)

## Objective

`tools/vectors/AlgCommonVectors.java` does not compile when its JVM runs with
`-XX:+UnlockExperimentalVMOptions -XX:hashCode=2`. javac then infers `Entry<Object,Object>` for
`List.of(Map.entry(EUCLIDEAN, EUCLIDEAN_COST), Map.entry(CONSTANT, CONSTANT_COST))` at `:363-364`. Fix it with an
explicit type witness, so that the recorder compiles under the flag. Then prove that `alg-common.json` stays
byte-identical, with the flag and without it.

Exit (#135 "Done when", plus [D1](decisions.md#d1)):

- `tools/vectors/AlgCommonVectors.java:363` reads `List.<Map.Entry<String, ICostFunction>>of(` ([D2](decisions.md#d2)),
  with one `//` line above the `for` saying why the witness is there (#135). No other code line changes.
- From the edited tree, `tools/vectors/alg-common-vectors.sh "$T"` with `ELK_VECTORS_CACHE=off` writes
  `alg-common.json` `cmp`-identical to `test/golden/refs/java/alg-common.json`. It does so both without the flag and
  with `JAVA_TOOL_OPTIONS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2"`. A cached run (`vc_run`, cold once
  because of the new digest) also matches. A changed byte is an AD-13 STOP (stop 4).
- `alg-common-vectors.sh` is **not** edited: the flag stays unpinned ([D1](decisions.md#d1)).
- Queue gates 1-7 are green and journaled. The mission lands as one squashed commit on the base, with footer
  `Refs: #135`. `plans/roadmap.md` gains `## Revision <date> (alg-common-hashcode-compile)`.

**Not in this mission:** pinning `-XX:hashCode=2` in `alg-common-vectors.sh` or any other script (#135 says "if the
flag is ever pinned"); the vector-cache key (#183, `needs-ruling`); the multi-file `javac` build of #50 for this
recorder; splitting the recorder (#143); the stale comment `src/alg/common/TriangulationVectors.test.ts:36`, which cites
`AlgCommonVectors.java:130-131` for lines that are at `:139-140` (it predates this mission, and the edit does not move
those lines); and reporting the javac behaviour to anyone (AD-9 keeps the JDK source closed).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md), `.agent-notes/alg-common-hashcode-compile-planning.md` and
   `.agent-notes/recorder-identity-hash.md`. Then run `gh issue view 135 --comments`. If a maintainer comment there
   asks for something other than [D1](decisions.md#d1) (for example "pin the flag" or "do nothing"), halt and quote it.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/alg-common-hashcode-compile .agent-notes/alg-common-hashcode-compile-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add alg-common-hashcode-compile mission brief"`. Record the
   squash base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`5031acbe` at
   planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004. At planning it did, built 2026-11-25T00:05:58Z with JDK 21.0.1. `alg-common-vectors.sh` refuses
   to run otherwise. Run `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.common`;
   it was empty at planning. Journal both checks.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. `alg-common.json` is the evidence, and it stays byte for byte.
- **API contracts.** None. The recorder keeps its arguments and its output. The script is not touched.
- **Service dependencies.** None new. The recorder runs on the reference JDK (21.0.1), the oracle jars and five p2
  bundles. `vc_inputs_digest` (`tools/vectors/vector-cache.sh`) hashes every file under `VC_INPUT_DIRS`
  (`tools/vectors` and two curated corpora), so every cached `vc_run` namespace goes cold once
  ([D3](decisions.md#d3)).

| File | Action | Task |
| ---- | ---- | ---- |
| `tools/vectors/AlgCommonVectors.java` (`:363`, plus one comment line above it) | Modify | T2 |
| `plans/alg-common-hashcode-compile/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), this README (summary), `.agent-notes/alg-common-hashcode-compile.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

Read-only: `tools/vectors/alg-common-vectors.sh`, `tools/vectors/vector-cache.sh`, `tools/vectors/java-program.sh`,
`test/golden/refs/java/alg-common.json`, and the four `src/alg/common/**/*Vectors.test.ts` files that replay it.

## Quality gates

After T2: the three `cmp` runs (T2 step 3), `git diff --exit-code -- test/golden/refs/`, and
`npx vitest run src/alg/common test/architecture`. T3 runs queue gates 1-7 and journals each one:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count against the base
npm run codeql                                                    # the Java suite scans tools/vectors: fix or accept
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: no ref changes at all
```

Baseline at planning (`5031acbe`): `format:check` and `typecheck` were green. Unedited recorder run cold:
`alg-common.json` `cmp`-identical. `npm test` passed 1,264 files and 52,026 tests (83 skipped, 0 failed), and
`complexity` was clean. Detail: [decisions.md § Baseline](decisions.md#baseline).

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`), and poll each one in the
foreground for at most 9 minutes at a time. Check `uptime` before the full suite and before the JVM runs. Above 12,
wait, and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 4: the edited recorder does not reproduce
its ref.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Baseline proof on the unedited recorder | T1 | — | [x] |
| [2](batch-2/overview.md) | Type witness, three-way cold proof | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, roadmap, notes, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: one two-line edit and a few
JVM runs of about 4 s each. It owns every commit, every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 45 min. T1 5 min, T2 10 min, T3 30 min (most of it the coverage run).

## Landing

Subject: `fix(vectors): compile the alg-common recorder with identity hashes pinned` (≤ 72 characters, lowercase; the
subject avoids the flag's mixed case). The body gives
the why: under `-XX:hashCode=2`, javac 21.0.1 infers `Entry<Object,Object>` for the nested `List.of(Map.entry(…))`
(a 12-line JDK-only program reproduces it, so it is javac's behaviour, not ELK's or the launcher's); the explicit
witness removes the inference; the three `cmp` runs; no ref change; the flag is still not pinned (D1); the one-time
cold vector cache (D3). Footer: `Refs: #135`, with no attribution lines (queue rule). Tag
`alg-common-hashcode-compile/pre-squash`, run `git reset --soft <base>`, then make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-27)

- **Tasks:** 3 of 3 done (T1 baseline, T2 witness and proof, T3 close-out). No stop condition fired, and no ruling
  was needed.
- **The change:** `tools/vectors/AlgCommonVectors.java:363-365`, one comment line and the witness
  `List.<Map.Entry<String, ICostFunction>>of(…)` (D2). The file is one line longer. `alg-common-vectors.sh` is
  untouched, and the flag is not pinned (D1).
- **Proof:** unedited, the recorder fails to compile under `-XX:hashCode=2` and reproduces the ref without it. Edited,
  it compiles both ways, and `alg-common.json` is `cmp`-identical to the ref in four script runs: cache off without
  the flag, cache off with it, cached cold, cached hit. No ref changed.
- **Decisions:** D1-D5 applied as planned. Two push-forward choices, both journaled: the comment line sits at `:363`,
  so the witness is at `:364`; both `Map.entry` arguments share one continuation line.
- **Gates:** 1-7 green. 1,255 test files and 52,016 tests passed, 9 files and 92 tests skipped, 0 failed; coverage
  98.92 / 97.04 / 98.67 / 98.88 (lines / branches / functions / statements); `docs:build` with 200 typedoc warnings;
  CodeQL with no new accepted entry; no diff under `test/golden/refs/`. All equal to the base's figures.
- **Side effects:** `vc_inputs_digest` moved from `3705b8c4…` to `87b7c242…`, so every `vc_run` recorder is cold once
  (D3; #183 owns the key).
- **Filed:** #201 (`follow-up`, `cause:stale-doc`): 11 of 32 line citations into `tools/**/*.java` have drifted,
  `TriangulationVectors.test.ts:36` among them. One comment on #183: a caller's `JAVA_TOOL_OPTIONS` is not in the
  cache key, so a flag experiment needs `ELK_VECTORS_CACHE=off`.
- **Left for the maintainer:** whether to pin `-XX:hashCode=2` in `alg-common-vectors.sh` (it would need no
  re-record), and closing #135.
