<!-- SPDX-License-Identifier: EPL-2.0 -->

# full-dump-runtime-props: mission brief (issue #219)

## Objective

`compareFullDump` drops the graph-level properties `processors`, `random` and `spacings` from both sides before it compares a
replayed layered graph with a recorded one. Since #184 `dumpLGraph` writes `random` and `spacings` in the recorder's form, so
a replay whose graph has no `random`, or a `spacings` bound to another graph, is a difference the comparison hides. This
mission makes the comparison read every graph-level property and pins that with unit cases.

Exit:

- `compareFullDump` ignores no property id (D1); `ignoredProperties()` stays as it is for `changed` (D2).
- Unit cases pin a missing `random`, a `random` of another class, a missing `spacings`, a `spacings` bound to another graph,
  and an extra `processors` (D3). No existing test line and no expected value changes.
- The two controls of T1 are repeated, journaled and reverted.
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` has
  `## Revision <date> (full-dump-runtime-props)`; #219 has a hand-back comment.

**Not in this mission:** any change in `src/`, `tools/`, a ref or a recorder; what `changed` or the compound tree dump leaves
out; comparing the state of a `Random` or the contents of the `Spacings` tables, which no recording holds.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md) and [decision-journal.md](decision-journal.md), and run `gh issue view 219 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/full-dump-runtime-props` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add full-dump-runtime-props mission brief"`. Journal the squash base:
   the driver's base if the prompt names one, otherwise that commit's parent (`bef66381` at planning).
4. Find the first batch below marked `[ ]` and resume at its first incomplete task.

The oracle is not used: no recorder, sweep or JVM runs.

## Blast radius

- **Data model, API contracts, service dependencies, `src/`, refs:** none.
- **Test tooling:** one comparer, reached through `compareFullDump` and its wrappers `compareOrderFullDump`,
  `comparePlacementFullDump` and `compareRoutingFullDump`, by suites under `src/alg/layered` and `test/helpers` only.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ------ | ---- |
| `test/helpers/layered-phase-replay-compare.test.ts` | Modify (added lines only) | T1 |
| `test/helpers/layered-phase-replay-compare.ts` | Modify | T1 |
| `test/helpers/layered-phase-replay-dump.ts` | Modify (one doc comment) | T1 |
| `test/helpers/layered-routing-replay-rows.ts` | Modify (one doc comment) | T1 |
| `.agent-notes/replay-dump-fallbacks.md` (root) | Modify (one observation superseded) | T2 |
| `plans/full-dump-runtime-props/`, `plans/roadmap.md` (append) | Modify | T1, T2 |
| `.agent-notes/full-dump-runtime-props.md` (root), only if novel | Create | T2 |

**Comment versus code,** checked at planning on `bef66381`: the doc comment of `IGNORED_ROUTE_START_ID`
(`layered-routing-replay-rows.ts:27-31`) reads as if the recorder left `processors`, `random` and `spacings` out of the full
dump. It leaves them out of `changed` only: `Dump.properties` of the seven recorders filters `splines.route.start` and the
self-loop holder at most. T1 corrects it.

## Quality gates

**T1,** from the repository root: `npm run typecheck`; `npx prettier --check <changed files>`; and
`npx vitest run packages/elk-engine/src/alg/layered packages/elk-engine/test/helpers`.

**T2,** from the repository root, each journaled:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/ packages/elk-engine/src packages/elk-engine/tools  # gate 7
```

Gate 7 must print nothing.

**Baseline at planning:** the "planning" rows of the journal.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`) and poll at most 9 minutes at a time.

## Stop conditions

Halts:

1. **A recorded row fails with the new comparison.** None did at planning. Diagnose it (mechanism, origin, causal chain, ruled
   out); never put an ignore back, loosen the comparer or touch a ref to get green (AD-13). File the rows as `needs-ruling`.
2. **An existing test line has to change.** The diff of the test file must hold added lines only.
3. A file outside the write-set needs a change, D1 turns out to be wrong, or the same gate fails twice after a diagnosed fix.

Waits: 1-minute load above 12 before `coverage`. A `phase-sweep.test.ts` time limit under load is #236; rerun with
`VITEST_MAX_WORKERS=4`.

**Push forward** (decide and journal): test names and layout, the wording of comments, where the comparer's helpers sit.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Compare the two properties | T1 | — | [x] |
| [2](batch-2/overview.md) | Gates, records, squash | T2 | 1 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator works inline with no subagent: two small sequential tasks, one temporary
commit each. **Time:** the edit is small and the gates set the length. The T1 suites took 55 s and `coverage` 526 s at planning.

## Landing

Subject: `test(layered): compare random and spacings in full dumps` (≤ 72 characters, lowercase). The body gives the why: the
comparison dropped both because a TypeScript dump could not write the recorded form, which #184 ended, so a graph without a
`random` or with the `spacings` of another graph passed; `processors` needs no exception either, since neither side ever holds
it. Footer `Refs: #219`, no attribution lines (queue rule). Tag `full-dump-runtime-props/pre-squash`, run
`git reset --soft <base>`, and make one commit with `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [decision-journal.md](decision-journal.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
[diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-18)

- **Tasks:** 2 of 2 done, nothing blocked.
- **Result:** `compareFullDump` ignores no property id; every recorded row passes; nine new unit cases (two of them of the
  helper `recordedPhaseDump`, added in the review); both controls failed 2,640 tests and are reverted.
- **Decisions:** D1-D3 carried out as planned. For review: D1 compares `processors` too, one step past #219.
- **Gates:** 1-7 green (journal). No ref, expected value, `src/` or `tools/` change.
- **Follow-ups:** none filed.
