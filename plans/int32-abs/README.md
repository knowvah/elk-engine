<!-- SPDX-License-Identifier: EPL-2.0 -->

# int32-abs: mission brief (issue #192)

## Objective

Java's `Math.abs(int)` returns `Integer.MIN_VALUE` for `MIN_VALUE`; JavaScript's `Math.abs(-2147483648)` is
`2147483648`, not an `int`. `docs/translation-rules.md:252-253` names an `Int32.abs` for this, but
`src/java/lang/Int32.ts` exports none and no site calls one. #192 lists 12 calls in 6 Java files. This mission adds
`Int32.abs` from the Javadoc with JVM vectors first (D1, D2), converts five of the six port sites (D3), pins the
reachable divergences with oracle rows (D4 for the polyomino successors, D5 for `BreakingPointInserter`), and updates
rule § 1.9 (D6).

Exit:

- `Int32.abs` exists and replays every `lang.json` `i32` row, `abs` included (558 → 568 rows, R1).
- `SuccessorMaxNormWindingInMathPosSense`, `SuccessorLineByLine`, `SuccessorJitter`, `BreakingPointInserter.absDiff`
  and `NetworkSimplexPlacerStraightEdges.length` call `Int32.abs`; `CubicSplineInterpolator.ts:205` stays bare (D3).
- The new `alg-common.json` `successors` section and the new loops row `sites/BreakingPointInserter/absMinValueCut`
  were red against the unconverted port and are green now; every pre-existing ref row is byte-identical.
- Queue gates 1-7 are green and journaled; one squashed commit sits on the base; `plans/roadmap.md` gains
  `## Revision <date> (int32-abs)`; #192 has a hand-back comment.

**Not in this mission:** any other `int` construct (#122 closed those operators; #220 is null unboxing), any oracle
patch or pin move (#248), `plans/int32-wrap-audit/` (append-only, never edited), `CubicSplineInterpolator.ts`.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md) and
   [decision-journal.md](decision-journal.md). Run `gh issue view 192 --comments`. If #192 carries `queue:subsumed`, or
   an open `queue:umbrella` lists it in `Subsumes:`, halt before any edit and ask which to run (none did at planning).
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/int32-abs` and `git -c commit.gpgsign=false commit -m "docs(plans): add int32-abs mission brief"`.
   Journal the squash base: the driver's base if the prompt names one, otherwise that commit's parent (`538a7524` at
   planning).
4. **Oracle (stop 6).** Journal that `~/git/knowvah/elk-oracle/oracle-build.json` names `8bca22f4…` with patches
   0001-0004 (built 2026-12-16T19:44:23Z at planning). Journal
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.common plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.core`.
   At planning it listed the upstream PRs #248 carries; of the touched Java files only `BreakingPointInserter.java`
   changed (`dd144ab9`, #1245), and not at `:279-281`. Re-check that with
   `git -C ~/git/knowvah/elk diff 8bca22f4 HEAD -- <that file> | grep abs`.
5. **Re-verify the site list.** Run `IntCalls.java` from `.agent-notes/int32-wrap-audit.md` (the program is in the
   note) over the 18 in-scope bundles at the pin, into `$TMPDIR`. Expect 12 `Math.abs(int)` calls in 6 files. Another
   count is a fact to journal and act on (R1: lists of evidence change with the evidence), not a stop.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

- **Data model.** Three committed JVM refs gain rows: `lang.json` (+10 `i32` rows), `alg-common.json` (new last section
  `successors`, 243 rows), `layered-loops.json` (+1 `sites` row; header `rowCounts.sites` 79 → 80). No row changes.
- **API contracts.** None public: `src/java/*` is internal and `src/index.ts` is untouched. Layout results change only
  for inputs that reach `MIN_VALUE` inside these `abs` calls (a manual cut index near `MIN_VALUE` under `MULTI_EDGE`
  wrapping), where the port now matches the JVM instead of throwing a `TypeError`.
- **Service dependencies.** The oracle JVM through three recorders (seconds each). `gh`: one comment on #192, any
  follow-up issue.

| File (under `packages/elk-engine/` unless rooted) | Action | Task |
| ---- | ---- | ---- |
| `tools/vectors/JavaVectors.java` (`OPS`, `ABS_INTS`, `i32Rows`, `apply`) | Modify | T1 |
| `test/golden/refs/java/lang.json` (by `tools/vectors/java-vectors.sh` only) | Regenerate | T1 |
| `src/java/lang/Int32.ts`, `src/java/lang/Int32.test.ts` | Modify | T1 |
| `tools/vectors/AlgCommonVectors.java` (header comment, `main`, new `successorRows`) | Modify | T2 |
| `test/golden/refs/java/alg-common.json` (by `tools/vectors/alg-common-vectors.sh` only) | Regenerate | T2 |
| `src/alg/common/polyomino/SuccessorVectors.test.ts` | Create | T2 |
| `src/alg/common/polyomino/Successor{MaxNormWindingInMathPosSense,LineByLine,Jitter}.ts` | Modify | T2 |
| `tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsSites.java` (one `stopSite` call) | Modify | T3 |
| `test/golden/refs/java/layered-loops.json` (by `tools/vectors/layered-loops-vectors.sh` only) | Regenerate | T3 |
| `src/alg/layered/intermediate/wrapping/BreakingPointInserter.ts` (`absDiff` and its comment) | Modify | T3 |
| `src/alg/layered/p4nodes/NetworkSimplexPlacerStraightEdges.ts` (`length`) | Modify | T3 |
| `docs/translation-rules.md` (repo root; § 1.9 bullet) | Modify | T4 |
| `plans/int32-abs/decision-journal.md` | Append | T1-T4 |
| `plans/roadmap.md` (append), this README (summary), `.agent-notes/int32-abs.md` | Modify / Create | T4 |
| `tools/codeql/accepted.json` | Only for an accepted finding, journaled | T4 |

**Docs versus code.** `docs/translation-rules.md:252-253` names `Int32.abs`, which `Int32.ts` does not export (the
issue). `docs/architecture/alg-common.md:156` says grid indices go through "`Int32.shr/and`"; `Int32.ts` exports no
`and`. Out of scope: search, then file one `follow-up` with `cause:stale-doc` (T4).

## Quality gates

**Per task:** `npm run typecheck`; `npx prettier --check <changed files>`; from the package,
`npx tsx tools/complexity/check.ts <touched dirs>` and `npx vitest run <touched test files>`; then the regen check of
the task (each task file says which ref and which byte-identity check).

**T4** runs queue gates 1-7 from the repository root and journals each:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite; detached
npm run docs:build                                                # journal the typedoc warning count
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --stat <base> -- packages/elk-engine/test/golden/refs/   # only lang, alg-common, layered-loops (gate 7)
```

**Baseline at planning** (`538a7524`, 2026-12-17): `npm run format:check` 0, `npm run typecheck` 0, `npm run coverage`
0 ("coverage gate: ok"; 1,326 files, 53,754 passed, 82 skipped; statements 98.94 %, branches 97.16 %, functions
98.69 %, lines 98.98 %). Row "planning" of the journal has the detail.

**Long runs.** Start `coverage`, `docs:build` and `codeql` detached
(`nohup nice -n 10 bash -c '…; echo "exit $?"' > "$TMPDIR/<name>.log" 2>&1 &`), poll at most 9 minutes at a time, and
check `uptime` before every JVM recorder (above 12, wait).

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). Likeliest to fire: stop 2 (a JVM row that disagrees with the planning
derivation in D4 or D5, or a recorder that drops the new row as "oracle throws").

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | `Int32.abs` with JVM vectors | T1 | — | [x] |
| [2](batch-2/overview.md) | Convert the sites with oracle rows | T2, T3 | 1 | [x] |
| [3](batch-3/overview.md) | Rule § 1.9, gates, records, squash | T4 | 2 | [x] |

## Execution model

Recommended executor: `fable`. The orchestrator does everything inline, with no subagent: T2 and T3 have disjoint
write-sets but are about 20 minutes each, and each regenerates a ref through the shared oracle, so parallel agents buy
nothing the justification test accepts. One temporary commit per task; the orchestrator owns every commit, every `gh`
call, `plans/` and `.agent-notes/`. **Time:** about 2 h (T1 25 min, T2 30 min, T3 30 min, T4 45 min, most of it gates).

## Landing

Subject: `fix(java): port math.abs(int) as int32.abs and apply it` (≤ 72 characters, lowercase). The body gives the
why: JavaScript's `Math.abs(MIN_VALUE)` is 2^31, not Java's `MIN_VALUE`; at `findBestCut` that flips which cut wins
and makes the port throw where the JVM places a cut; rule § 1.9 named a shim that did not exist. Footer `Refs: #192`,
no attribution lines (queue rule). Tag `int32-abs/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-17)

- **Tasks:** 4 of 4 planned (T1-T4), all done; no blocked task, no `needs-ruling`.
- **Landed:** `Int32.abs` from the Javadoc with ten JVM rows; five port files call it (three `Successor*`,
  `BreakingPointInserter.absDiff`, `NetworkSimplexPlacerStraightEdges.length`); `CubicSplineInterpolator` stays bare
  (D3); rule § 1.9 updated.
- **Evidence:** `lang.json` +10 `i32` rows; `alg-common.json` `successors` (243 rows, 37 red before the fix, all at a
  `MIN_VALUE` coordinate); loops row `sites/BreakingPointInserter/absMinValueCut` (red `TypeError` before the fix).
  Every pre-existing ref row byte-identical. The JVM matched both planning derivations (D4, D5).
- **Decisions:** D1-D6 as planned; R1 applied twice (558 → 568, `rowCounts.sites` 79 → 80). No decision flagged.
- **Gates:** 1-7 green. Gate 4 failed once on the repository line-citation fitness test (the new § 1.9 text cited
  `CubicSplineInterpolator.ts` by line), fixed by citing the method; the rerun is green.
- **Follow-ups:** #252 (`cause:stale-doc`, `alg-common.md` names `Int32.and`).
- **Review:** `/code-review` of the commit, verdict APPROVE (16 Suggestions, 3 Notes); all 19 fixed and amended into
  the mission commit, none refuted. The derived NPE of `.agent-notes/int32-abs.md` reproduces on the oracle and in the
  port (a manual cut of `MIN_VALUE + 2`): filed as knowvah/elk#63 under R2. Every ref still byte-identical.
