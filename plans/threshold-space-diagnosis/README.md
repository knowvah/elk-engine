<!-- SPDX-License-Identifier: EPL-2.0 -->

# threshold-space-diagnosis: mission brief (issue #128)

## Objective

`ThresholdStrategy.java:395` (`assert DoubleMath.fuzzyEquals(availableSpace, 0, EPSILON) || availableSpace >= 0`)
fails under `-ea` on the JVM and in the port, on one loops sweep case:
`c/model/realworld/ptolemy/hierarchical/tdl_activerearsteeringct_ActiveRearSteeringCT.json/org.eclipse.elk.layered.compaction.postCompaction.strategy=LEFT_RIGHT_CONNECTION_LOCKING`.
Both sites (`:395` and its twin `:403` on the space below) are comments naming #112 in
`src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts:236-248`. The maintainer ruled on #112
(2026-11-20) that they stay comments until the mechanism is known. This mission finds the mechanism. It is a
diagnosis mission: the port's behaviour does not change.

1. Instrument the oracle on the failing case without writing to it ([D1](decisions.md#d1)). Record what
   [D2](decisions.md#d2) lists at the failing call and before it.
2. Write the diagnosis artifact: mechanism, origin `file:line`, causal chain, ruled out ([D3](decisions.md#d3)).
3. Check which cases reach `:395` and `:403` over every layered sweep at stride 1, one site live at a time
   ([D4](decisions.md#d4)).
4. Route the outcome ([D5](decisions.md#d5)). A defect in the pinned Java, including an assert that is wrong on valid
   input, goes to the fork queue under ruling R2: a minimal `.elkt` repro that fails under `-ea` on the oracle, and one
   `knowvah/elk` issue ([D6](decisions.md#d6)).
5. Make the comments and docs that say "waits for a diagnosis" state the result ([D7](decisions.md#d7)).

Exit:

- `plans/threshold-space-diagnosis/diagnosis.md` holds the artifact. Each hypothesis in #128 (an overlap that exists
  before post-processing, a floating-point residue, something else) is confirmed or ruled out with probe numbers.
- `diagnosis.md` lists every (sweep, case, site) the reach check hit, for both sites, with its JVM confirmation.
- One `knowvah/elk` issue to the fork-issue standard (or a comment on an existing report), or the stated reason R2
  does not apply.
- No `src/` change other than the comment text at the two sites. No test, ref or golden changes. Queue gates 1-7 are
  green and journaled. One squashed commit sits on the base, with `Refs: #128`. `plans/roadmap.md` gains
  `## Revision <date> (threshold-space-diagnosis)`. `.agent-notes/threshold-space-diagnosis.md` is written if anything
  is novel.

**Not in this mission:** making either site a live `devAssert` (the #112 ruling: comments until an upstream fix is
carried as an oracle patch); a fix in the port or in `../elk`; an oracle patch; a new test, row or ref
([D8](decisions.md#d8)); any other assert of #112 (#4, #5, #114, #32); #137 and #138.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/threshold-space-diagnosis-planning.md`. Then run
   `gh issue view 128 --comments` and read #112's comments of 2026-11-20 (the evidence and the ruling). If #128
   carries `queue:subsumed`, or an umbrella lists it in `Subsumes:`, halt before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/threshold-space-diagnosis .agent-notes/threshold-space-diagnosis-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add threshold-space-diagnosis mission brief"`. Record the
   squash base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`0569fc8f`
   at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004 (it did at planning, built 2026-11-25). Run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`
   (empty at planning). Journal both.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. No ref, golden, vector or cache format changes. The sweep caches under `test/corpus/.*-sweep/`
  are read, never rewritten (T2 runs the vitest replays only).
- **API contracts.** None. `src/index.ts` is untouched.
- **Service dependencies.** The oracle is read through probes on a shadow classpath under `$TMPDIR` (D1). GitHub:
  one `knowvah/elk` issue (R2), and comments on #128.

| File | Action | Task |
| ---- | ---- | ---- |
| `plans/threshold-space-diagnosis/diagnosis.md` | Create | T1-T3 |
| `plans/threshold-space-diagnosis/decision-journal.md` | Modify | T1-T4 |
| `src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts` | Modify (T2: scratch only, restored; T4: comment text at `:236-239`, `:246-248` and the header note at `:20`) | T2, T4 |
| `docs/translation-rules.md:517-518`, `docs/architecture/alg-layered-placement.md:108-110` | Modify (prose naming #128) | T4 |
| `plans/roadmap.md` (append), `plans/threshold-space-diagnosis/README.md` (summary), `.agent-notes/threshold-space-diagnosis.md` | Modify / Create | T4 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T4 |

Scratch files (never committed): `$TMPDIR/p128/` (shadow sources, classes, probe output, the shrink series of the
repro, sweep reports).

## Quality gates

After each task: `git status --short` shows only the write-set. After T2: `git diff --exit-code 0569fc8f --
src/` is empty (the scratch edit is gone). T4 runs queue gates 1-7 and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- test/golden/refs/                  # gate 7: nothing (no recorder input changed)
```

Planning baseline at `0569fc8f`: see `.agent-notes/threshold-space-diagnosis-planning.md`. Start `coverage`,
`docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`) and poll each for at most 9 minutes at a time.
**JVM use:** T1 and T3 run single-case probes (seconds each). T2 runs no JVM except its confirmation probes. Check
`uptime` first (above 12, wait) and run under `nice -n 10`.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 4 (the probe does not yield a mechanism)
and stop 6 (no shrink of the model keeps the assert firing under `-ea`).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Probe the oracle, state the mechanism | T1 | — | [x] |
| [2](batch-2/overview.md) | Reach check of both sites over the layered sweeps | T2 | — | [x] |
| [3](batch-3/overview.md) | Minimal repro and fork issue (R2) | T3 | 1 | [x] |
| [4](batch-4/overview.md) | Close-out: comments, docs, gates, roadmap, squash | T4 | 1, 2, 3 | [x] |

T1 and T2 do not depend on each other. Run them in order in one session; T2's vitest runs can go detached while T1's
probes run. T2 runs even when T1 halts under stop 4: its result belongs in the halt report.

## Execution model

Recommended executor: `fable`. The orchestrator owns every commit, every `gh` call, every JVM run, `plans/` and
`.agent-notes/`. A `debugger` subagent (sonnet) may help read the probe output against the Java. Give it the probe log
path, D2 and the Java paths, and keep it read-only. Subagents never commit, never edit `src/`, never run
`npm run coverage` (shared `coverage/`), and never start a JVM.

**Time:** 2-3 h. T1 60 min (shadow build about 10 min, then probe rounds); T2 40 min (two passes over nine sweeps,
the phase sweep is about 9 min at stride 1); T3 45 min (the shrink); T4 40 min, most of it the coverage run.

## Landing

Subject `docs(layered): diagnose the negative space at threshold strategy asserts` (≤ 72, lowercase). The body gives
the why: #112's ruling waited on a mechanism; the mechanism in two sentences with its origin; the reach-check result
for both sites; the R2 routing and the `knowvah/elk` issue number (or why there is none); that the port's behaviour is
unchanged and the sites stay comments. Footer `Refs: #128`, no attribution lines (queue rule). Tag
`threshold-space-diagnosis/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-26)

- **Tasks:** 4 of 4 (T1-T4). No halt, no stop condition fired, no `needs-ruling` issue.
- **Result:** the failing value at `ThresholdStrategy.java:395` is NaN, not a negative space. Origin:
  `EdgeAwareScanlineConstraintCalculation.java:167` (an infinite minimum spacing for a compaction graph of external
  port dummies only; `Infinity - Infinity` at `:252-253`). An ELK layout defect: [diagnosis.md](diagnosis.md).
- **Reach:** `:395` fails on 2 loops sweep cases (both JVM-confirmed); `:403` on none. The origin itself hits 30 of 256
  hierarchical ptolemy models (19 NaN layouts, 10 `IllegalStateException`, 1 assert).
- **Routing:** ruling R2; fork issue knowvah/elk#29 with a 9-line and a 30-line `.elkt`.
- **Changes:** comment text at the two sites and the `EPSILON` note, two doc sentences, `plans/`, `.agent-notes/`. No
  behaviour, test, ref or golden change.
- **Decisions:** 9 journaled (`decision` rows), none flagged for review beyond the routine audit of D1-D8; 1 ruling
  applied (R2). Departures from the brief, all push-forward: the scratch `devAssert` carries a marker message; the
  shrink was mechanical, not hand-built from the trace; the origin's reach was measured (not asked for).
- **Gates:** 1-7 green. 52,014 tests passed, 92 skipped, 0 failed (equal to the planning baseline); coverage 98.88 /
  97.04 / 98.67 / 98.92; `docs:build` 200 typedoc warnings; CodeQL no new entry; `test/golden/refs/` unchanged.
- **Follow-ups:** #195 (`layout()` and NaN results). The `LEFT_RIGHT_CONNECTION_LOCKING` half of the origin series was
  not run (inferred). Why a NaN hitbox ends in the scanline `IllegalStateException` is a hypothesis.
