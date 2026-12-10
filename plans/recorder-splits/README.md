<!-- SPDX-License-Identifier: EPL-2.0 -->

# recorder-splits: mission brief (issue #143)

## Objective

#50 added a multi-file build for the JVM recorders (`tools/vectors/java-program.sh`: a directory `tools/vectors/<P>/`
beside `<P>.java` makes the program multi-file, compiled by `javac`) and split one recorder, `LayeredLoopsVectors`,
as the proof. #143 asks for the 14 other recorders of 1,800 lines or more (1,819 to 4,753 at planning) to be split
the same way, or declined with a journaled reason, with every ref and sweep result byte-identical.

Planning found facts the issue does not state ([decisions.md](decisions.md) D1, D4):

- `layered-pipeline-vectors.sh` has no `--sweep/--dump`; its header has a direct `java … --plan-dump` recipe instead.
- `tools/oracle/routing-sweep.sh` compiles the routing recorder with `javac` beside a second program,
  `LayeredRoutingSweep.java`.
- `tools/arm-search/instrument.sh` runs `LayeredOrderVectors.java` single-file, and
  `tools/arm-search/model-order/order-recorder-candidates.patch` patches it.
- The runbook calls `LayeredLoopsVectors` "the one multi-file recorder", but `DotExportVectors`, `DotImportVectors`
  and `DotWriteVectors` are multi-file too.

Exit (#143 "Done when"):

- Each of the 14 recorders is split (D2) or journaled as declined with the reason (D1, D3).
- Every ref is byte-identical (cold runs and gate 7), and every sweep's `results.jsonl` and sampled `--dump` files equal
  their before-sides taken at the base (D6).
- Runbook § 7.1 names every multi-file program (D8). One `follow-up` tracks the shared `Dump` (D5).
- Queue gates 1-7 green and journaled; one squashed commit on the base with `Refs: #143`;
  `plans/roadmap.md` gains `## Revision <date> (recorder-splits)`; `.agent-notes/recorder-splits.md` written.

**Not in this mission:** sharing one `Dump`/`Encoder` (D5); any `-XX:hashCode` pin change (D3); any recorded value,
oracle patch, `ELK_COMMIT` or rebuild beyond stop 5; splitting `LayeredRoutingSweep.java`, `MrTreeVectors` (1,760) or
any recorder under 1,800 lines; `docs-site/` translations.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md`. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [split-procedure.md](split-procedure.md),
   [decision-journal.md](decision-journal.md), `gh issue view 143`, and `.agent-notes/vector-recorder-debts.md`,
   `.agent-notes/recorder-identity-hash.md`, `.agent-notes/recorder-pin-source.md` (load gate, cold times).
3. `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, commit it with
   `git add plans/recorder-splits` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add recorder-splits mission brief"`. Journal the squash base:
   the driver's base if the prompt names one, else that commit's parent (`512e9bde` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning,
   built 2026-11-25T00:05:58Z); else stop 5. Journal `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD --
   plugins/` (empty at planning). `$ELK_MODELS_DIR` at the commit in `test/corpus/manifest.json`: journal it.
5. The planning baseline is journal row `planning`; rerun it only if the base differs from `512e9bde`.
6. Find the first batch below not marked done, read its `overview.md`, and resume at its first open task.

## Batches

| Batch | Tasks | Status |
| ----- | ----- | ------ |
| [batch-1](batch-1/overview.md) | T1 controls + before-sides, T2 tools + pilot (`LayeredLabelsVectors`) | [x] |
| [batch-2a](batch-2a/overview.md) | T3 pipeline, T4 compound, T5 routing, T6 order (+ arm-search), T7 placement | [x] |
| [batch-2b](batch-2b/overview.md) | T8 phase, T9 site, T10 framework, T11 spore, T12 disco | [x] |
| [batch-2c](batch-2c/overview.md) | T13 rectpacking, T14 force, T15 java | [x] |
| [batch-3](batch-3/overview.md) | T16 docs + follow-up, T17 proof, T18 gates + close-out + squash | [x] |

## Execution model (D7)

Recommended executor: `fable`. T1, T2 and batch 3 inline. T3-T15 have disjoint write-sets: at most three run at once
as subagents (`general-purpose`, `sonnet`, effort `high`) under batch 2a's brief; the orchestrator audits, commits
each task alone, and runs every sweep, one at a time, the phase sweep last. Log this plan in the journal at start
(parallelism rule, autonomous form).

**Time:** about 5-6 h. T1 about 30 min of JVM runs (controls ~5 min, sweep before-sides ~12 min, phase 8 min);
T2 about 1-1.5 h (the tools); each later split about 20-30 min; T17 about 15 min; coverage about 15 min. Every JVM run
starts below load 12 under `nice -n 10`. Long runs go detached as the queue rules show; poll at most 9 minutes at a
time; never end a turn while one runs.

## Blast radius

No data model, API contract or service dependency changes; the published package does not change (no `src/` file, no
export). Engine paths are relative to `packages/elk-engine/`.

| File | Action | Task |
| ---- | ------ | ---- |
| `tools/vectors/<P>.java` (14 entries) | Modify (code moves out; header) | T2-T15 |
| `tools/vectors/<P>/<P><Section>.java` | Create | T2-T15 |
| `tools/vectors/layered-{labels,compound,pipeline}-vectors.sh`, `tools/vectors/java-vectors.sh` | Modify (`jp_run`) | T2, T4, T3, T15 |
| `tools/oracle/{labels,pipeline,compound,routing,order,placement,phase}-sweep.sh` | Modify (`jp_run`, stamp) | T2-T8 |
| `tools/arm-search/instrument.sh`, its three READMEs, `model-order/order-recorder-candidates.patch`; `north-south/README.md` | Modify | T6; T4 |
| `docs/architecture/elk-upgrade.md` and eight `alg-*.md` docs; `tools/vectors/dot-vectors.sh` header | Modify (prose) | T16 |
| `test/helpers/layered-phase-replay-{ops,rows}{,.test}.ts` | Modify (comment line citations only) | T16 |
| GitHub: one `follow-up` issue; a comment on #143 | Create | T16, T18 |
| `plans/roadmap.md`, `.agent-notes/recorder-splits.md`, this brief, the journal | Append/Create | T2, T18 |

## Quality gates

Each split runs [split-procedure.md](split-procedure.md) steps 4-7 and 10. T18 runs queue gates 1-7 from the root:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite (T17 ran the sweep tests)
npm run docs:build                                                # journal the typedoc warning count (200 last time)
npm run codeql                                                    # the Java suite scans every new helper file
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: empty
```

## Landing

Tag `recorder-splits/pre-squash`, `git reset --soft <base>`, one `git -c commit.gpgsign=false commit -F <file>`
(T18 step 5 has the message). Footer `Refs: #143`; no attribution lines (queue rule). Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [split-procedure.md](split-procedure.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/component-map.md](diagrams/component-map.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md)

## Mission summary (2026-12-10)

- Tasks: 18 of 18 closed (T1-T18): 13 recorders split (T2-T14), `JavaVectors` declined (T15: 214 `private` members a
  subclass cannot reach, so no pure move splits it), docs and proof done. Follow-up #211 (shared `Dump`/`Encoder`, D5);
  #201 has a comment naming the seven citations this mission moved.
- Proof: a `javac` control per recorder; per split an insert-only check, a static-initializer check, an overload and
  capture review and a cold run with `cmp`-equal refs; seven sweeps `cmp`-equal to before-sides at the base; every
  cached script once and `java-vectors.sh`, then `git diff <base> -- packages/elk-engine/test/golden/refs/` empty.
- Decisions: D1-D8 held, with journaled departures: `parseLongArg` moved beside its `MAX_BYTES` initializer in five
  recorders (D2 section boundaries); `ForceVectors` redone inline after the subagent's cut moved `CORPUS_TABLE` out of
  the entry (audit failure, stop 8, caught before commit); the cached-script count is 28, not 26 (R1); no planner note
  existed to commit.
- Gates 1-7 green: coverage 98.92 / 97.04 / 98.67 / 98.88, 52,125 tests passed and 92
  skipped (sweep dirs off; the sweep tests passed on the real dirs); 200 typedoc warnings; CodeQL clean with no new
  acceptance; refs unchanged.
- Seen, not this mission's: elkj's row cache went cold with `a1c71a98` (the AD-18 move edited `elkj-vectors.sh`).
