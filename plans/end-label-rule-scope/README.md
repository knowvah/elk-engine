<!-- SPDX-License-Identifier: EPL-2.0 -->

# end-label-rule-scope: mission brief (issue #138)

## Objective

#127's end-label rule (`withEndLabelRule`, `test/helpers/unsized-end-labels.ts`) runs a whole replay with every
`devAssert` off when the model has an unsized end label. Only one assert needs that: `EndLabelPreprocessor.java:377`.
The rule selects 572 unit tests, 145 sweep cases and 587 corpus rows; only 176 tests, 72 sweep cases and 94 corpus rows
reach `:377`. All of them lose every other assert (#138). This mission takes #138's option 2. The switch is scoped to
the one processor: assertions are off while `EndLabelPreprocessor` runs, and live for the rest of the layout.

Exit:

- A processor-scoped helper is in place, as [D2](decisions.md#d2) gives it, with new tests ([D6](decisions.md#d6)).
  The existing `withEndLabelRule` and its three tests stay unchanged ([D2](decisions.md#d2), AD-13).
- The five runner sites use it as [D3](decisions.md#d3) gives them. Unselected models run exactly as before.
- The evidence runs of [D4](decisions.md#d4) are green and journaled: the full suite in both assertion modes, the
  labels, compound and loops sweeps, and corpus off-runs and on-runs that equal their base runs.
- Every assert that fires once it is live has one outcome ([D5](decisions.md#d5)).
- Two docs describe the narrowed rule. #138 gets a closing-evidence comment.
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (end-label-rule-scope)`.

**Not in this mission:**

- Option 3 of #138 (a predicate on label cells). It needs a hook in `src/` (dev-assert-restore D2).
- Narrowing `hasUnsizedEndLabel` itself. The selection count stays 572; only what each selected run loses changes.
- #139 (the stale sweep cache), #137 follow-ups, and any oracle patch, ref, vector or golden.
- Any change under `packages/elk-engine/src/`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md) and
   [decision-journal.md](decision-journal.md). Then run `gh issue view 138 --comments`.
   - If #138 carries `queue:subsumed`, or an open `queue:umbrella` lists it in `Subsumes:`, halt before any edit and ask
     which to run. At planning, none did.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/end-label-rule-scope` and then
   `git -c commit.gpgsign=false commit -m "docs(plans): add end-label-rule-scope mission brief"`.
   Journal the squash base: the driver's base if the prompt names one, otherwise that commit's parent (`07d73bea` at
   planning).
4. **Oracle (stop 7).** Journal that `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` and patches
   0001-0004 (built 2026-11-25). Also journal `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins`; it
   was empty at planning. The oracle is used read-only, and only under D5.
5. **Base runs before the first edit** ([D4](decisions.md#d4)). Check `uptime` first. From `packages/elk-engine`,
   start each run detached under `nice -n 10`, and journal the per-algorithm lines and `findings=`:

   ```bash
   npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/erl-base-off.json"
   npx tsx tools/corpus/ts-layout-compare.ts --assertions on --out "$TMPDIR/erl-base-on.json"
   ```

   Exit 1 is expected while findings exist. After #137 these gave `findings=611` (off) and `findings=612` (on, the one
   `LGraphUtil.java:907` case).
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** None. No ref, vector, golden, stamp or summary format changes.
- **API contracts.** None public: `src/index.ts` and the npm `files` list are untouched. The internal change: test
  helpers gain exports, and the full-layout runners pass a `TestController` (a ported Java API) for selected models
  only.
- **Service dependencies.** The oracle, read-only, for D5 only. `gh`: a comment on #138; R2 issues on `knowvah/elk` or
  `follow-up`s only under D5.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `test/helpers/unsized-end-labels.ts` | Modify (add exports; `withEndLabelRule` unchanged) | T1 |
| `test/helpers/unsized-end-labels.test.ts` | Modify (new `it`s only) | T1 |
| `test/helpers/{layered-routing-replay-ops,layered-compound-replay-run,layered-labels-sweep,layered-labels-replay-full}.ts` | Modify | T2 |
| `tools/corpus/ts-layout-pipeline.ts` | Modify | T2 |
| `docs/translation-rules.md` § 6.8, `docs/architecture/parity-dashboard.md` (repo root) | Modify | T3 |
| `plans/end-label-rule-scope/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), this README (summary), `.agent-notes/end-label-rule-scope.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

There is one conflict between docs and code, and it is the subject of this mission. `docs/architecture/parity-dashboard.md:89-95`
says the rule lays a graph out "with every assert off", which matches the code today. T3 updates it.

## Quality gates

**After T1 and T2:**

- `npm run typecheck`;
- `npx prettier --check <changed files>`;
- `npx tsx tools/complexity/check.ts test/helpers tools/corpus`;
- T2's affected-file runs ([T2](batch-2/T2-rewire.md)).

**T3** runs queue gates 1-7 from the repository root, and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # journal the typedoc warning count (200 at the last base)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/   # gate 7
```

**Baseline at planning** (`07d73bea`, sweep dirs off, 2026-12-09):

- `npx vitest run` gave 1,257 files passed and 9 skipped, and 52,036 tests passed and 92 skipped, with 0 failed (101 s);
- `npm run typecheck` and `npm run format:check` exited 0.

**Long runs.** Start the full suite, `coverage`, `docs:build`, `codeql`, the sweeps and the corpus runs detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`). Poll each for at most 9 minutes at a
time. Check `uptime` before each; above 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 5, where a newly live assert fires in a
selected run. It is partial: those rows keep the whole-layout rule (D5), and the rest of the mission goes on.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The processor-scoped helper and its tests | T1 | — | [x] |
| [2](batch-2/overview.md) | Rewire the five runner sites; evidence runs; triage | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Docs, gates, roadmap, notes, squash, issue comment | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent. T1 is one helper file and its
tests. T2 is sequential: rewire, run, compare, triage. T3 depends on T2. No step has independent parallel work. The
orchestrator owns every commit (one temporary commit per task), every `gh` call, `plans/` and `.agent-notes/`.

**Time:** about 2 h. T1 takes about 35 min. T2 takes about 55 min: the suite twice (2 min each), three sweep suites, two
corpus runs (2 min each), and the triage. T3 takes about 30 min, most of it coverage, docs and CodeQL.

## Landing

[D7](decisions.md#d7). Subject: `test(layered): scope the end-label rule to its one processor` (≤ 72 characters,
lowercase).

The body gives the why:

- #127's rule switched every assert off for the whole layout of 572 tests, 145 sweep cases and 587 corpus rows, though
  only `EndLabelPreprocessor.java:377` needs it;
- the switch is now off only while that processor runs, through the ported `TestController` listener;
- unselected models run exactly as before, and the off-runs equal their base runs;
- the asserts that came live fired N times, with each outcome named (or none fired).

Footer `Refs: #138`, no attribution lines (queue rule). Tag `end-label-rule-scope/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-09)

Done on `chore/issue-queue`, squashed onto `07d73bea` with `Refs: #138` (per-task history under the tag
`end-label-rule-scope/pre-squash`).

- **T1.** `endLabelRuleListener`, `withEndLabelProcessorRule` and `layoutWithEndLabelRule` in
  `test/helpers/unsized-end-labels.ts`, with seven new tests written first (D6; D6.2 split in two). `withEndLabelRule`
  and its three tests are unchanged. The listener matches by `instanceof`, with no TDZ.
- **T2.** The five sites use the scoped rule (D3). Off mode: the suite counts and all 18,930 corpus cases equal their
  base. On mode: the suite is green, the three sweeps pass at stride 1, and the corpus on-run equals its base
  (`findings=612`). Counts (R1): 145 sweep cases and 587 corpus rows (223 run the processor) now switch the asserts off
  only inside `EndLabelPreprocessor`; in the suite 607 tests are selected, 523 switch off only inside the processor and
  84 never switch off.
- **D5.** No assert that came live fired. No fallback rows, R2 issue or `follow-up`.
- **T3.** Both docs describe the processor scope. Queue gates 1-7 are green (journal). The roadmap gained its revision,
  and `.agent-notes/end-label-rule-scope.md` holds the notes.
- **Departures.** None from the write-set. #127's 572 is not reconciled test by test with this count of 607 over the
  whole suite (journal, D4.5).
- **Review.** `/code-review` found 17 Suggestions and 2 Notes, all fixed and amended in (journal, review rows); its
  recount corrects 524 to 523 above.
