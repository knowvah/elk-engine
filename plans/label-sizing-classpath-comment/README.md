<!-- SPDX-License-Identifier: EPL-2.0 -->

# label-sizing-classpath-comment: mission brief (issue #136)

## Objective

`packages/elk-engine/tools/vectors/label-sizing-vectors.sh:11` says "The classpath is the one of
tools/oracle/java-tests.sh." Since #97 that is no longer exact. `java-tests.sh` carries thirteen test bundles in
`TEST_BUNDLES`, and the recorder keeps its own two (`:35`, `org.eclipse.elk.alg.layered.test` and
`org.eclipse.elk.alg.test`). Reword the sentence so it claims only what the two scripts share, fix the one other
present-tense description of the old two-bundle list ([D5](decisions.md#d5)), and prove that the script's three
outputs still reproduce byte for byte.

Paths below without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18).

Exit (#136's suggested fix, plus [D2](decisions.md#d2) and [D5](decisions.md#d5)):

- `tools/vectors/label-sizing-vectors.sh:11` (one comment sentence, rewrapped within `:10-12` if needed) says that the
  classpath is built as `java-tests.sh` builds it, with only the layered and alg test bundles. No code line changes.
  `:27` ("Same list as …") and `:108` ("as tools/oracle/java-tests.sh does") stay as they are; both are still true.
- `docs/architecture/alg-layered.md:486` (the `java-tests.sh exits before any class` row) no longer says "both test
  bundles' `target/classes`".
- Run cold from the edited tree into fresh directories, the three modes give `cmp`-identical output
  ([D3](decisions.md#d3)): the default mode against `test/golden/refs/java/label-sizing.json`, `--remeasure-awt` against
  `test/golden/refs/java/layered-label-metrics.json`, and `--corpus` against the oracle's local sweep file
  `~/git/knowvah/elk-oracle/sweep/label-sizing/label-sizing-corpus.json` (read only). No file under
  `test/golden/refs/` differs from the base. A changed byte is an AD-13 STOP ([D4](decisions.md#d4)).
- Queue gates 1-7 are green and journaled. The mission lands as one squashed commit on the base, with footer
  `Refs: #136`. `plans/roadmap.md` gains `## Revision <date> (label-sizing-classpath-comment)`.

**Not in this mission:** the vector-cache key (#179, #183); the shell pin reader (#199, which also touches this
script's `check_oracle`); the recorder's two-bundle `TEST_BUNDLES` (it stays as it is); `docs/conformance.md:2656`
(a past-tense record); any code change to a script or recorder; any ref.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/label-sizing-classpath-comment-planning.md`. Then run
   `gh issue view 136 --comments` and `gh issue view 183`. **If #136 carries `queue:subsumed`, or #183 has lost
   `needs-ruling` (it is approved), halt before any edit and ask whether to run #136 alone or under #183.**
   [D1](decisions.md#d1) explains why.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/label-sizing-classpath-comment .agent-notes/label-sizing-classpath-comment-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add label-sizing-classpath-comment mission brief"`. Record the
   squash base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`74e98b4a`
   at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004 (the script refuses to run without 0003). At planning it did, built 2026-11-25T00:05:58Z. Run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.core plugins/org.eclipse.elk.alg.layered test/org.eclipse.elk.alg.test test/org.eclipse.elk.alg.layered.test`;
   it was empty at planning. Journal both checks.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. Comments and prose only. The three outputs are the evidence, and they stay byte for byte.
- **API contracts.** None. The script keeps its arguments, flags, classpath and outputs.
- **Service dependencies.** None. The script runs on the reference platform (Darwin arm64, JDK 21.0.1) against the
  oracle, the p2 cache and `~/.m2`. `tools/vectors/vector-cache.sh` hashes the whole `tools/vectors/` tree, so every
  cached `vc_run` namespace goes cold once ([D3](decisions.md#d3)); `vc_inputs_digest` was `cacfded5…` at planning.

| File | Action | Task |
| ---- | ------ | ---- |
| `packages/elk-engine/tools/vectors/label-sizing-vectors.sh` (line 11, a comment; `:10-12` if rewrapped) | Modify | T2 |
| `docs/architecture/alg-layered.md` (line 486, the third cell of one table row) | Modify | T2 |
| `plans/label-sizing-classpath-comment/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), this README (summary), `.agent-notes/label-sizing-classpath-comment.md` | Modify / Create | T3 |
| `packages/elk-engine/tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

Read-only: `tools/oracle/java-tests.sh:1-41` (its `THIRD_PARTY` and `TEST_BUNDLES`) and `:95-110` (its JVM flags);
`tools/vectors/LabelSizingVectors.java:1-40`; `docs/architecture/elk-upgrade.md:290-340` (it names the script's modes
and the `cmp` of `--remeasure-awt`; no classpath claim, so it stays); `test/corpus/label-sizing-sweep.test.ts:1-45`.

## Quality gates

After T2: `npx prettier --check docs/architecture/alg-layered.md`, `bash -n` on the script (prettier has no `.sh`
parser), the cold `cmp` proof (T2 step 3), and `npx vitest run test/architecture` from `packages/elk-engine/`. T3 runs
queue gates 1-7 from the repository root and journals each one:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count against the base
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: no ref changes at all
```

Baseline at planning (`74e98b4a`): `format:check`, `typecheck` and `complexity` green; `npm test` (sweep dirs off)
passed 1,257 files and 52,025 tests (9 files, 92 tests skipped, 0 failed; 143 s). All three modes of the unedited
script `cmp`-identical, each under 4 s. Detail: [decisions.md § Baseline](decisions.md#baseline).

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`), and poll each one in the
foreground for at most 9 minutes at a time. Check `uptime` before the full suite and before each JVM run. Above 12,
wait, and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 2: the unedited script no longer
reproduces an output on the executor's machine state (oracle rebuilt, corpus moved).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Baseline proof on the unedited script | T1 | — | [x] |
| [2](batch-2/overview.md) | Edit the comment and the doc row, cold proof | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, roadmap, notes, squash | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent: two prose edits and six JVM
runs of under 4 s each. It owns every commit, every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 40 min. T1 5 min, T2 10 min, T3 25 min (most of it the coverage run).

## Landing

Subject: `docs(vectors): say which classpath label-sizing-vectors.sh shares` (≤ 72 characters, lowercase; the wording
is push-forward). The body gives the why: since #97 `java-tests.sh` carries thirteen test bundles and the recorder
two, so "the one of" was no longer exact; the new sentence claims only the shared parts ([D2](decisions.md#d2)); the
`alg-layered.md` row described the same old list ([D5](decisions.md#d5)); the three-mode cold proof and no ref change;
the one-time cold vector cache ([D3](decisions.md#d3)). Footer: `Refs: #136`, with no attribution lines (queue rule).
Tag `label-sizing-classpath-comment/pre-squash`, run `git reset --soft <base>`, then make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-09)

- **Tasks:** 3 of 3 done (T1 baseline proof, T2 edits and cold proof, T3 close-out). No task blocked.
- **Edits:** `packages/elk-engine/tools/vectors/label-sizing-vectors.sh:11-13` (comment only, D2) and the
  `java-tests.sh exits before any class` row of `docs/architecture/alg-layered.md` (D5). `:29` and `:113` unchanged;
  the code review added a `# Code review:` comment at `:30-32` (no fitness test ties the two `THIRD_PARTY` lists).
- **Proof:** nine of nine outputs `cmp`-identical (three modes on the unedited tree, three modes twice on the edited
  tree); no file under `test/golden/refs/` differs from the base. `vc_inputs_digest` `cacfded5…` → `fc57dc54…` (D3;
  `e9a7a656…` before the review's comment). Only the whole-program `vc_run` entries go cold once; the row programs
  (`VC_ROW_PROGRAMS`) keep their `rows/` cache, which the digest does not key (`vector-cache.sh` `vc_run`). The
  blast-radius line above, "every cached `vc_run` namespace goes cold once", overstates this.
- **Line numbers:** the Objective, Exit and file table cite the base `74e98b4a`; after the edits the recorder's header
  sentence is `:11-13`, `TEST_BUNDLES` `:40`, the "Same list" comment `:29` and the identity-hash comment `:113`. The
  read-only range `tools/oracle/java-tests.sh:1-41` should read `:1-42` (`TEST_BUNDLES` closes at `:42`).
- **Decisions:** D1-D5 applied as written; push-forward choices journaled (sentence wrap ≤ 120 columns; one
  "Superseded" line in `.agent-notes/java-tests-bundles.md`). None flagged for review.
- **Gates:** 1-7 green: 1,257 files / 52,025 tests passed, 0 failed; coverage 98.92 / 97.04 / 98.67 / 98.88; typedoc
  200 warnings (as the base); CodeQL every finding accepted, `accepted.json` unchanged; gate 7 empty.
- **Filed:** nothing. #136 stays open for the maintainer; #183 gets a comment that its #136 item is done.
