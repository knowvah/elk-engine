<!-- SPDX-License-Identifier: EPL-2.0 -->

# layered-null-unboxing: mission brief (issue #205, umbrella of #189 #190)

## Objective

Java auto-unboxes an `Integer`, `Double` or `Boolean` that can be null and throws a `NullPointerException`. At the sites
below the port lets JavaScript coerce the null (0, `false`) and completes a layout the oracle rejects. Port each unboxing
in `alg.layered` through `src/java/lang/Unbox.ts`, with HotSpot's message. Then write the rule down, audit the other
bundles once, and file what the audit finds.

Paths without a leading `docs/` or `plans/` are relative to `packages/elk-engine/` (AD-18). Java paths are relative to the
`alg.layered` source root. Row ids (B2, C7, …) are those of `plans/forster-null-barycenter/unboxing-audit.md`.

Exit:

- Every row of the [site table](sites.md) throws the JVM's exception, with a test whose expected value comes from a JVM run.
- The 16 tests of #189 pass with changed fixtures and no changed expected value ([D2](decisions.md#d2)).
- The oracle and the port agree on all of `probes/graphs/*.elkt`.
- `docs/translation-rules.md` has the rule ([D9](decisions.md#d9)). One new audit issue lists the sites of the other bundles.
- The ELK defects the port now reproduces are on `knowvah/elk` (R2, [D8](decisions.md#d8)).
- Queue gates 1-7 are green and journaled. One squashed commit on the base: `Refs: #205`, `Subsumes: #189 #190`.

## Start-up

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [sites.md](sites.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/forster-null-barycenter.md`. Run `gh issue view 205
   --comments`, and journal any comment newer than this brief.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/layered-null-unboxing .agent-notes/layered-null-unboxing-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add layered-null-unboxing mission brief"`. Journal the squash base:
   the driver's base if the prompt names one, otherwise that commit's parent (`c20f9b02` at planning).
4. Check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and patches
   0001-0004. **Read Java from that worktree.** `~/git/knowvah/elk` is now at `7da82fb1`, seven commits past the pin, and
   one of them (`dd144ab9`) changes `BreakingPointInserter.java`. Journal the log; keep porting the pin (AD-2).
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model:** none. **Services:** none.
- **Public behaviour:** `layout()` now throws where ELK throws, for `MEDIAN_LAYER_SWEEP` with `INCLUDE_CHILDREN` and for the
  null-valued options of [sites.md](sites.md). ELK JSON cannot hold a null option value, but it can reach the median
  case. No signature, export or successful result changes. The maintainer chose this in #189 ("option a") and #205.

| File | Action | Task |
| ---- | ------ | ---- |
| `src/alg/layered/LayeredUnboxSources.ts` | Create (the shared message sources, [D1](decisions.md#d1)) | T1 |
| `src/alg/layered/p3order/{MedianHeuristic,ModelOrderBarycenterHeuristic}.ts`, `src/alg/layered/intermediate/preserveorder/ModelOrderNodeComparator.ts` | Modify | T1 |
| `LayerSweepCrossingMinimizerSweep.test.ts`, `LayerSweepCrossingMinimizerCounting.test.ts`, `ModelOrderBarycenterHeuristic.test.ts`, `ModelOrderNodeComparator.test.ts` | Modify (fixtures; new cases) | T1 |
| `src/alg/layered/LayeredNullUnboxing.test.ts` | Create (the graph-text cases) | T1, T3 |
| `src/alg/layered/p1cycles/{GreedyModelOrder,SCCModelOrder,BFSNodeOrder,DFSNodeOrder,ModelOrder}CycleBreaker.ts`, `…/preserveorder/ModelOrderPortComparatorOutgoing.ts`, `src/alg/layered/p4nodes/{bk/BKNodePlacer,NetworkSimplexPlacer}.ts` and their tests | Modify | T2 |
| `src/java/lang/JavaInteger.ts` and its test | Modify (`compareTo`, [D4](decisions.md#d4)) | T3 |
| `src/alg/layered/graph/transform/{ElkGraphImporter,ElkGraphImporterHierarchical}.ts`, `src/alg/layered/graph/LGraphUtilExternalPorts.ts`, `src/alg/layered/intermediate/Partition{Preprocessor,Midprocessor}.ts`, `src/alg/layered/InteractiveLayeredGraphVisitorPositions.ts`, `InteractiveLayeredGraphVisitorUnboxing.test.ts` | Modify | T3 |
| `src/alg/layered/options/Spacings.test.ts` | Modify (the C1 proof) | T3 |
| `src/alg/layered/intermediate/wrapping/{SingleEdgeGraphWrapper,BreakingPointInserter}.ts`, `src/alg/layered/p4nodes/bk/BKCompactor.ts` and their tests | Modify | T4 |
| `tools/arm-search/arms.json`, `tools/arm-search/barycenter/README.md`, `docs/conformance.md` (the TS column of § Non-strict Math call sites and the arm lists) | Modify (line numbers only, where an import moved them) | T1-T4 |
| `plans/layered-null-unboxing/unboxing-audit-bundles.md` | Create | T5 |
| `docs/translation-rules.md`, `docs/conformance.md`, `docs/architecture/alg-trees.md` § 5 (a pointer) | Modify | T6 |
| `plans/layered-null-unboxing/**`, `plans/roadmap.md` (append), `.agent-notes/layered-null-unboxing.md` | Modify / Create | T1-T8 |

**Issue against code** (the code wins). (1) #205 cites `ModelOrderBarycenterHeuristic.ts:111`-style lines at `f49395a2`; they
still hold at `c20f9b02`. (2) #205 does not name `PartitionMidprocessor.java:79-81`, which throws on a null partition ID and
is in scope here ([D3](decisions.md#d3)). (3) C7 is eight unboxings, not one ([D5](decisions.md#d5)).

## Quality gates

Per task, from `packages/elk-engine/`: `npx tsc --noEmit`, the test files the task names, and `npx vitest run
test/architecture`. Batch 4, from the repository root, journaled with numbers:

| Command | Pass | On fail |
| ------- | ---- | ------- |
| `npm run format:check` | exit 0 | fix and rerun |
| `npm run typecheck` | exit 0 | fix and rerun |
| `npm run complexity` | no violation printed (never trust the exit code alone) | fix and rerun |
| `env $SWEEPS npm run coverage` | exit 0, 90/90/90/90 | diagnose, then fix |
| `env ELK_DEV_ASSERTIONS=off npx vitest run packages/elk-engine/src/alg/layered` | exit 0 | diagnose |
| `npm run docs:build` | exit 0 | fix and rerun |
| `npm run codeql` | exit 0 | fix the finding |
| `nice -n 10 npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-205.json"` (in the package; about a minute; cached oracle) | exit 1 with `findings=1` (`sloppy_overlaps_2`), verdict counts as in `docs/parity-report.md` | stop 4 |
| `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/` | empty | stop 1 |

```bash
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
```

Baseline at planning (`c20f9b02`): format, typecheck and complexity clean; coverage exit 0, 1,264 files / 52,229 tests, 98.88 /
97.04 / 98.67 / 98.92. Planning did not run `docs:build`, `codeql` or the corpus sweep. Start long runs detached (`nohup nice
-n 10 bash -c '…; echo "exit $?"'`), poll in the foreground for at most 9 minutes at a time, and never end a turn while one
runs. Above load 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 1: a frozen expected value.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | #189 and the direct-call rows | T1, T2 | — | [x] |
| [2](batch-2/overview.md) | Null-valued options; cuts and `BKCompactor` | T3, T4 | 1 | [x] |
| [3](batch-3/overview.md) | Audit of the other bundles; the rule | T5, T6 | 2 | [x] |
| [4](batch-4/overview.md) | Fork issues, gates, squash | T7, T8 | 1-3 | [x] |

## Execution model

Recommended executor: `fable`; no subagents (the tasks share the two line-anchored tables and one test file). About 3.5 h:
T1 35 min, T2 30, T3 40, T4 30, T5 40, T6 15, T7 25, T8 40.

## Landing

Subject: `fix(layered): throw where the java unboxes a null` (wording is push-forward, ≤ 72 characters). Body: why the
port must throw (the oracle rejects the graph), what a caller sees, why the 16 fixtures changed. Footer: `Refs: #205` and
`Subsumes: #189 #190`; no attribution lines (queue rule). Tag `layered-null-unboxing/pre-squash`, run
`git reset --soft <base>`, then one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [sites.md](sites.md) · [stop-conditions.md](stop-conditions.md) ·
[decision-journal.md](decision-journal.md) · [probes/README.md](probes/README.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-12)

Eight of eight tasks done, none blocked, all gates green. Every row of [sites.md](sites.md) throws as the JVM does, or is listed as kept in
the journal's status table. 98 tests added, five of them by the review; no expected value, ref or vector changed. Filed: #220 (other bundles), knowvah/elk#41,
knowvah/elk#42 and knowvah/elk#43. Open for the maintainer: whether #220 joins the queue.
