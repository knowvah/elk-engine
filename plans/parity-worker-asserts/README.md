<!-- SPDX-License-Identifier: EPL-2.0 -->

# parity-worker-asserts: mission brief (issue #137)

## Objective

`tools/corpus/ts-layout-compare.ts` lays out the whole corpus, every algorithm and variant, in forked workers. None of
those workers enables the restored Java asserts, so the widest run of the port never checks one (#137). This mission:

- adds an opt-in switch, `--assertions on|off`, off by default;
- records an assertions run in its summary, so the parity report can refuse it;
- applies #127's end-label rule in the pipeline;
- runs the first corpus sweep with assertions on, and triages every site that fires.

Exit:

- The flag, the worker switch, the summary key, the report's refusal and the rule are in place as
  [D1](decisions.md#d1)-[D4](decisions.md#d4) and [D6](decisions.md#d6) give them, with new tests.
- An off-run after T1 equals the base off-run case by case ([D5](decisions.md#d5), stop 3).
- Every case that the on-run changes is attributed to a site, and each distinct site has one outcome: an R2 fork issue,
  a fix, or a `follow-up` ([D5](decisions.md#d5)).
- Three docs describe the switch. #138 has the rule's selection count as evidence.
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (parity-worker-asserts)`.

**Not in this mission:**

- #138: narrowing the end-label rule. This mission only reports its count.
- #139: the stale sweep cache. Do not refresh it; the on/off delta does not depend on it.
- #181: the loops and compound sweeps' throw pairing.
- A new outcome category ([D2](decisions.md#d2)).
- Showing an assertions run on the dashboard.
- Any oracle patch, ref, vector or golden.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/parity-worker-asserts-planning.md`. Then run `gh issue view 137 --comments`.
   - If #137 carries `queue:subsumed`, or an umbrella lists it in `Subsumes:`, halt before any edit and ask which to
     run. At planning, none of #183-#186 and #205-#207 listed it.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/parity-worker-asserts .agent-notes/parity-worker-asserts-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add parity-worker-asserts mission brief"`.
   - Record the squash base in the journal: the driver's base if the prompt names one, otherwise that commit's parent
     (`f49395a2` at planning).
4. **Oracle (stop 8).**
   - Journal that `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` and patches 0001-0004. It did at
     planning (built 2026-11-25).
   - Journal the output of `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins`, which was empty at
     planning.
   - The oracle is used in T2, under `-ea`, for one case.
5. **Baseline before the first edit.** Journal the counts. At planning: 20 files and 373 tests.

   ```bash
   cd packages/elk-engine && npx vitest run test/corpus/ts-layout-compare.test.ts test/corpus/ts-layout-shards.test.ts \
     test/corpus/parity-report-ts.test.ts test/corpus/parity-report.test.ts test/architecture
   ```

6. **Base off-run before the first edit** (D5). Check `uptime` first. From `packages/elk-engine`, run it detached under
   `nice -n 10`:

   ```bash
   npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/pwa-base-off.json"
   ```

   Exit 1 is expected while findings exist. Journal the per-algorithm lines and `findings=`. At planning: 18,930 cases,
   `findings=611`, 96 s.
7. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** `TsSweepSummary` gains an optional `assertions: true`, written only by an `--assertions on` run.
  Existing summaries parse as before ([D3](decisions.md#d3)). No ref, vector, golden or stamp changes.
- **API contracts.** None public: `src/index.ts` and the npm `files` list (`dist`, `src`) are untouched. Internal
  changes:
  - the CLI gains one flag;
  - `ts-layout-protocol.ts` gains four exports;
  - `parseTsSummary` refuses one key.
- **Service dependencies.**
  - The oracle: read only, one `-ea` run in T2, output to `$TMPDIR`.
  - `gh`: comments on #137 and #138, and an R2 issue on `knowvah/elk` when T2's triage takes that arm.
  - No new package, and no environment variable read by `src/`.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `tools/corpus/{ts-layout-protocol,ts-layout-worker,ts-layout-compare,ts-layout-classify,ts-layout-pipeline,parity-report-ts}.ts` | Modify | T1 |
| `test/helpers/ts-layout-worker-deps.ts` | Modify (add `ASSERT_MARK`) | T1 |
| `test/corpus/{ts-layout-compare,ts-layout-shards,parity-report-ts}.test.ts` | Modify (new `it`s only) | T1 |
| The firing site's `src/…/<Name>.ts` and colocated test | Modify, only for a port fix (D5) | T2 |
| `docs/architecture/parity-dashboard.md`, `docs/conformance.md`, `docs/translation-rules.md` (repo root) | Modify | T2 |
| `plans/parity-worker-asserts/decision-journal.md` | Modify (append) | T1-T3 |
| `plans/roadmap.md` (append), `plans/parity-worker-asserts/README.md` (summary), `.agent-notes/parity-worker-asserts.md` | Modify / Create | T3 |
| `tools/codeql/accepted.json` | Modify only for an accepted finding, journaled | T3 |

No conflict between docs and code was found at planning. `docs/architecture/parity-dashboard.md` § 2 and § 7 match the
CLI as it is.

## Quality gates

**After T1:**

- `npm run typecheck`;
- `npx prettier --check <changed files>`;
- `npx tsx tools/complexity/check.ts tools/corpus test/helpers/ts-layout-worker-deps.ts`;
- step 5's vitest command: the counts equal the baseline plus T1's new tests (R1, journaled).

**T3** runs queue gates 1-7 and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage                                      # 90/90/90/90, the full suite
npm run docs:build                                                # typedoc warnings: journal the count (200 at the last base)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/tools/vectors/   # gate 7
```

**Baseline at planning** (`f49395a2`, sweep dirs off, 2026-12-09):

- the full suite gave 1,250 files passed and 9 skipped, and 51,255 tests passed and 92 skipped, with 0 failed (145 s);
- `npm run typecheck` and `npm run format:check` exited 0;
- step 5's command gave 20 files and 373 tests.

Coverage figures at that base were not rerun at planning. T3 compares them against the coverage figures that the last
journal on the branch records.

**Long runs.** Start `npm run coverage`, `docs:build`, `codeql` and every sweep detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`). Poll each for at most 9 minutes at a
time. Check `uptime` before each; above 12, wait.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire is stop 5 (a port defect out of reach), if the
`-ea` oracle does not fire at `LGraphUtil.java:907`. It is partial: file it and finish.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | The switch, the summary key, the report's refusal, the rule | T1 | — | [x] |
| [2](batch-2/overview.md) | First run with assertions on: delta, sites, triage, docs | T2 | 1 | [x] |
| [3](batch-3/overview.md) | Close-out: gates, roadmap, notes, squash, issue comment | T3 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything itself, with no subagent. T1 is about 60 lines of tool
code plus tests that must agree on one constant set. T2 is sequential: run, compare, probe, triage. T3 depends on T2.
None of them has independent parallel work. The orchestrator owns every commit (one temporary commit per task), every
`gh` call, `plans/` and `.agent-notes/`.

**Time:** about 2 h.

- T1: 45 min.
- T2: 50 min. Two sweeps at about 2 min each, one oracle case, then the triage, of which the R2 shrink is the longest
  part.
- T3: 25 min, most of it the coverage, docs and CodeQL runs.

## Landing

[D7](decisions.md#d7). Subject: `feat(corpus): add an opt-in assertions run to the parity sweep` (≤ 72 characters,
lowercase), or `fix(<scope>): …` if T2 fixes a port site.

The body gives the why:

- no corpus run checked a restored assert (#137);
- the switch is off by default, and the parent always hands it to its workers, so a plain run is unchanged (the off-run
  equality);
- the report refuses an assertions summary;
- the first run fired N sites, each with its outcome.

Footer `Refs: #137`, no attribution lines (queue rule). Tag `parity-worker-asserts/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md) ·
`.agent-notes/parity-worker-asserts-planning.md`

## Mission summary (2026-12-09)

- **Tasks.** T1-T3 of 3 done; nothing blocked.
- **Outcome.** `--assertions on|off` (default off) is in the sharded sweep; the parent always sets the workers' switch;
  an `on` summary records `assertions: true` and `parseTsSummary` refuses it; `layoutToJson` applies #127's rule. Six
  new tests. A post-T1 off-run equals the base off-run in all 18,930 cases (`findings=611`).
- **First run with assertions on.** One case changed (`findings=612`):
  `native/layered/hierarchy-include/tests/core/label_placement/port_labels/variants` at `LGraphUtil.java:907`. The
  oracle under `-ea` fires at the same line: R2, `devAssert` kept, knowvah/elk#32 filed with a 6-line repro.
- **#138.** The rule selects 587 runnable rows; 94 (all layered) fire at `:377` without it. Commented on #138.
- **Decisions.** D1-D7 applied as written; journal rows for the D4 fixture, the probe's `.mts` name and the two files
  beyond the write-set. No stop condition fired; no `needs-ruling`, no `follow-up`.
- **Gates.** 1-7 green: 52,031 tests passed, coverage 98.92 / 97.04 / 98.67 / 98.88, 200 typedoc warnings, CodeQL
  accepted with no new entry, gate 7 empty.
