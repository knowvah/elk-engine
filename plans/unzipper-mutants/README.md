<!-- SPDX-License-Identifier: EPL-2.0 -->

# unzipper-mutants: mission brief (issue #125)

## Objective

Mission 7f2 (T17b row of `plans/layered-labels/decision-journal.md`) called three mutation survivors "equivalent":
U3/U4 in `AlternatingLayerUnzipper.ts` ("the row's minimum split equals the default 2") and V2 ("the U-dead arm of
`unreached.md:133`"). U3/U4 were only equivalent **on the row** `sites/AlternatingLayerUnzipper/mixedSplit`, and the
mutant lists are lost. #48 showed that such survivors are usually killable once the right row exists
(`.agent-notes/label-switcher-mutants.md`). This mission does for the unzipper what #48 did for the space-efficient
label switcher:

1. a reproducible mutant table for the Java class `AlternatingLayerUnzipper` (both port files,
   [D1](decisions.md#d1)) in [mutants.md](mutants.md), with a baseline against a kill suite derived from evidence
   ([D2](decisions.md#d2));
2. oracle site rows for every survivor a graph can tell apart ([D4](decisions.md#d4)), with anchored cases
   ([D5](decisions.md#d5));
3. a proof for V2 and for every other `equivalent` verdict ([D6](decisions.md#d6));
4. the decision #125 asks for on the other T17a/T17b classes ([D8](decisions.md#d8)): no table in this mission, one
   `follow-up` issue that lists them.

Exit (#125's suggested scope, read through D1-D8):

- Every mutant in [mutants.md](mutants.md) (A-rows, S-rows, V2, and any rows T1 adds) is `killed` by the kill suite,
  or `equivalent` with a D6 proof, or `open` under stop 6 with a `needs-ruling` issue. "No row tells them apart" is
  not a proof.
- New rows, if any, are recorded by `tools/vectors/layered-labels-vectors.sh` from the oracle (AD-13). Every row
  already in `test/golden/refs/java/layered-labels.json` stays byte-identical (D4). Each new row replays green and has
  an anchored case with literals copied from the row.
- The follow-up issue of D8 is filed. Queue gates 1-7 are green and journaled. One squashed commit sits on the base.
  `plans/roadmap.md` gains `## Revision <date> (unzipper-mutants)`, and `.agent-notes/unzipper-mutants.md` is written
  if anything is novel.

**Not in this mission:** a mutant table for any other class (D8 files it); any oracle patch; a mutation-tool
dependency; any `src/` change other than a diagnosed port defect inside the two unzipper files (D7, stop 5); a change
to `unreached.md` or any earlier `plans/` line; the `Int32` question for `AlternatingLayerUnzipperShift.ts`'s plain
`+`/`-` (#122's audit owns that; file a `follow-up` only if T1 finds it unclassified there).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [mutants.md](mutants.md),
   [decision-journal.md](decision-journal.md), `.agent-notes/unzipper-mutants-planning.md`,
   `.agent-notes/label-switcher-mutants.md`, `plans/label-switcher-mutants/{decisions,mutants}.md` (the precedent),
   and `plans/layered-labels/unreached.md` rows Sc15 (`:94`) and `:133`. Then `gh issue view 125 --comments`. If #125
   carries `queue:subsumed` or an umbrella lists it in `Subsumes:`, halt before any edit and ask which to run.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/unzipper-mutants .agent-notes/unzipper-mutants-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add unzipper-mutants mission brief"`. Record the squash base
   in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`9826cdd3` at planning).
4. Oracle: check that `~/git/knowvah/elk-oracle/oracle-build.json` names `tools/oracle/ELK_COMMIT` (`8bca22f4…`) and
   patches 0001-0004 (it did at planning, built 2026-11-25), and run
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`
   (empty at planning). Journal both.
5. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** At most: rows appended to `test/golden/refs/java/layered-labels.json` (append-only, D4) and the two
  `rowCounts.sites` inventory literals that count them (ruling R1). No format change.
- **API contracts.** None. The public surface (`src/index.ts`) is untouched.
- **Service dependencies.** The oracle is read: the labels recorder (T2) and at most one probe (T1). No patch.

| File | Action | Task |
| ---- | ---- | ---- |
| `plans/unzipper-mutants/{mutants,decision-journal}.md` | Modify | T1-T4 |
| `tools/vectors/LayeredLabelsVectors.java` (`site(...)` calls after Sc15 in `labelSites()`) | Modify | T2 |
| `test/golden/refs/java/layered-labels.json` (by script only) | Modify | T2 |
| `src/alg/layered/LayeredLabelsVectors.test.ts:123`, `test/helpers/layered-labels-replay-rows.test.ts:96` (`sites:` only) | Modify | T2 |
| `src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipperSites.test.ts` (new `describe` blocks only) | Modify | T3 |
| `plans/roadmap.md` (append), `plans/unzipper-mutants/README.md` (summary), `.agent-notes/unzipper-mutants.md` | Modify / Create | T4 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T4 |

If no mutant survives the baseline except equivalents, T2 records nothing and the ref, recorder and literals stay
untouched (push-forward; journal it).

## Quality gates

After each task: its own tests, `npm run typecheck`, `npx prettier --check <changed files>`, `npm run complexity`.
T4 runs queue gates 1-7 and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --stat <base> -- test/golden/refs/                       # gate 7: nothing, or only layered-labels.json, append-only (D4)
```

Start `npm run coverage`, `docs:build` and `codeql` detached (`nohup … ; echo "exit $?"`) and poll each for at most 9
minutes at a time. **JVM use**: T1's reach check runs no JVM; T1 may run one oracle probe (D6). T2 runs the labels
recorder cold (`ELK_VECTORS_CACHE=off`), then warm for a byte-identical second run. Check `uptime` first (above 12,
wait) and run under `nice -n 10`, detached.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 4 (an existing row changes bytes after
the recorder edit) and stop 6 (a heuristic mutant that neither a graph nor a proof settles).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Reach check, kill suite, mutant baseline | T1 | — | [x] |
| [2](batch-2/overview.md) | Design and record discriminating site rows | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Anchored cases, rerun, verdicts and proofs | T3 | 2 | [x] |
| [4](batch-4/overview.md) | Close-out: D8 issue, gates, roadmap, notes, squash | T4 | 3 | [x] |

## Execution model

Recommended executor: `fable`. The chain is sequential: each task needs the previous one's output. The orchestrator
owns every commit, every `gh` call, every JVM run, `plans/` and `.agent-notes/`. T3's anchored cases may go to a
`test-automator` or `typescript-pro` subagent (sonnet) with the T3 file as its brief. Subagents never commit, never
run `npm run coverage` (shared `coverage/`), and never start a JVM. Mutation runs happen only in a scratch copy under
`$TMPDIR/alu-mutants/` (D3), never in the worktree.

**Time:** 2-3 h. T1 40 min (one full-suite reach run of about 4 min plus about 60 mutants at 10-15 s); T2 45 min;
T3 30 min; T4 45 min, most of it the coverage run.

## Landing

Subject `test(layered): settle the alternating layer unzipper mutants` (≤ 72, lowercase), or `fix(layered): …` if
stop 5 led to a port fix. The body gives the why: 7f2's U3/U4/V2 were equivalent only on their row and the lists were
lost; the table and kill suite of D1/D2; the rows added and what each discriminates; the counts (killed / equivalent /
open); the ref change (append-only, `rowCounts.sites` old → new, ruling R1) or that there is none; the D8 decision and
every issue filed. Footer `Refs: #125`, no attribution lines (queue rule). Tag `unzipper-mutants/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [mutants.md](mutants.md) ·
[decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-11-26)

- **Tasks:** 4 of 4 (T1-T4), one session, about 1 h 45 min. Per-task history: tag `unzipper-mutants/pre-squash`.
- **Result:** 89 one-edit mutants (87 of the Java class `AlternatingLayerUnzipper` in its two port files, 2 of the
  visitor's `initialLayers` guard). Baseline: 66 killed, 23 survived. Final: **78 killed, 11 equivalent with proofs, 0
  open** ([mutants.md](mutants.md)). 7f2's U3/U4 were already killed by its own `full/unzipping` rows; V2 is equivalent
  (proof P6).
- **Rows:** three site rows recorded from the oracle, `sites/AlternatingLayerUnzipper/heuristicEdgeNode`,
  `…/heuristicSpacings`, `…/lastNode`; the ref is append-only (`sites` 44 → 47, 1,307 → 1,310 rows, ruling R1 for the
  two literals); three anchored cases. No `src/` change, no oracle patch.
- **Decisions:** D1-D8 applied as planned. Journaled judgment calls: 27 added mutants; three rows instead of the
  minimum two; `unzipperSites()` as its own recorder method; edges compared by path in the new cases (T3 diagnosis);
  two documents under `docs/` updated outside the file table; `LabelDummyRemover` and `LabelSideSelector` added to D8's
  list. None is flagged for review beyond the morning report's usual look at the edited tests and the ref.
- **Gates:** 1-7 green on the final tree: 52,014 tests passed, 92 skipped, 0 failed; coverage 98.88 / 97.04 / 98.67 /
  98.92; `docs:build` with 200 typedoc warnings as at the base; CodeQL with no new accepted entry; gate 7 lists
  `layered-labels.json` only, append-only, and a cold rerun is byte-identical.
- **Issues:** #194 (`follow-up`, `cause:evidence-gap`): mutant tables for the remaining T17a/T17b classes. No
  `needs-ruling`, no `knowvah/elk` issue.
- **Slips, journaled:** one full run started above load 12 (T1, the second reach run), one `cd` into the pinned Java
  checkout for reads only.
