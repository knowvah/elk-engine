<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: mission brief (issue #167)

## Objective

#67 put a fixed depth check, `checkStackDepth` (`MAX_STACK_DEPTH` = 100,000), on its explicit-stack loops to stand in
for Java's `StackOverflowError`. #167 asked whether that model, that value, and the earlier loops are right. The
maintainer ruled on 2026-11-24: keep the fixed limit and 100,000, and put the reasoning in a comment by the constant
([D0](decisions.md#d0-the-ruling-this-mission-executes)). The mission settles Q3 as the queue's decision: every
explicit-stack loop that stands in for a Java recursion calls the check
([D1](decisions.md#d1-q3-every-loop-that-stands-in-for-a-java-recursion-checks)). That adds the call to the 23 sites
that predate #67 ([sites.md](sites.md)), each with a new depth case. Before any call, oracle probes at 100,002 show
that the JVM overflows first ([D5](decisions.md#d5-oracle-evidence-at-100002)).

Exit (#167):

- Every row of [sites.md](sites.md) has an outcome. Every `checked` site calls `checkStackDepth` per D3 and has a
  `<Name>.stack-depth.test.ts` case at `MAX_STACK_DEPTH + 2` ([D4](decisions.md#d4-the-proof-per-site)). Every landed
  test, replay, vector and ref is unchanged.
- `MAX_STACK_DEPTH`'s JSDoc carries the ruling's reasoning ([D6](decisions.md#d6-the-constants-comment)). The docs of
  [D8](decisions.md#d8-docs) are current. A `follow-up` holds the draft translation rule
  ([D7](decisions.md#d7-the-translation-rule-is-drafted-not-adopted)).
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (stack-depth-ruling)`, and `.agent-notes/stack-depth-ruling.md` is written if anything is novel.

**Not in this mission:**

- Any change to `MAX_STACK_DEPTH`, `STACK_OVERFLOW_MESSAGE` or `checkStackDepth`'s behaviour, or to the 93 landed calls.
- Converting any verbatim recursion to a loop. Speed at depth (#168, #170, #175).
- Adopting a rule into `docs/translation-rules.md` (D7), or editing CLAUDE.md.
- Any landed ref, golden, vector or expected value; any oracle patch, `ELK_COMMIT` change or write to `~/git/knowvah/elk`.
- The translated `docs-site/` pages (#133).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [sites.md](sites.md) and
   [decision-journal.md](decision-journal.md). Then read `.agent-notes/tree-recursion-depth.md`,
   `.agent-notes/component-dfs-depth.md` and `.agent-notes/spore-recursion-depth.md`. Then run
   `gh issue view 167 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/stack-depth-ruling`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add stack-depth-ruling mission brief"`. Record the squash base
   in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`803cccb0` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004. That held at
   planning (`builtAt` 2026-11-25T00:05:58Z). Otherwise follow stop 7.
5. Baseline: see the journal's `plan` rows. Rerun it only if the base sha differs from `803cccb0`.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

There is no data model, API contract or service dependency change. No result changes below 100,000 activations. Above
it, an input the port used to lay out now throws `RangeError`, where the oracle throws `StackOverflowError` sooner (D5).
Paths are under `packages/elk-engine/` unless they start with `docs/` or `plans/`. Each file is owned by one task:

| File | Action | Task |
| ---- | ------ | ---- |
| The journal, [sites.md](sites.md), the README batch table | Modify | T1, T6, T7 (orchestrator) |
| Rows 1-7 of sites.md (`src/alg/layered/p1cycles/`, `p2layers/`), a new `<Name>.stack-depth.test.ts` per site, optional `test/helpers/stack-depth-t2.ts` | Modify / Create | T2 |
| Rows 8-14 (`src/alg/layered/{intermediate,graph,components}/`, `InteractiveLayeredGraphVisitorLayers.ts`), their new tests, optional `test/helpers/stack-depth-t3.ts` | Modify / Create | T3 |
| Rows 15-18a (`src/alg/layered/{p3order,p4nodes,p5edges}/`, D9 sibling files), their new tests, optional `test/helpers/stack-depth-t4.ts` | Modify / Create | T4 |
| Rows 19-22 (`src/alg/common/{networksimplex,spore}/`, `src/alg/spore/p3execution/`), their new tests, optional `test/helpers/stack-depth-t5.ts` | Modify / Create | T5 |
| `src/java/lang/StackDepth.ts` (JSDoc only), the D8 docs | Modify | T6 |
| `plans/roadmap.md` (appended section), `.agent-notes/stack-depth-ruling.md` | Modify / Create | T7 |

There is no new package, env var or database change. The probe inputs and logs live under `$TMPDIR/stack-depth-ruling/`
and are never committed.

## Quality gates

After each site, run its new test, the landed tests of its file and directory
(`npx vitest run packages/elk-engine/src/alg/<bundle>/<dir>`), `npm run typecheck`,
`npx prettier --check <changed files>` and `npm run complexity` (read the report, not the exit code). After each
track, run `npx vitest run packages/elk-engine/src/alg/<bundle>` once, replays included.

T7 runs queue gates 1-7 ([T7](batch-3/T7-close-out.md)). Before a JVM run, check `uptime`; wait while it is above 12,
and run under `nice -n 10`. Start long runs detached with `nohup ... ; echo "exit $?"`, as the queue rules show, and
poll for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 2 (a count that differs from the
activations, at a site that pushes iterators), stop 10 (a 100,002-node layered graph too slow to build in a unit test),
and stop 5 (scan hits).

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Mission start, site confirmation, scan, oracle probes | T1 | — | [x] |
| [2](batch-2/overview.md) | The calls: layered cycles and layerers, layered intermediate, layered order/place/route, common and spore (parallel) | T2, T3, T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | Constant comment, docs and rule draft; close-out and squash | T6, T7 | 2 | [x] |

## Execution model

Recommended executor: `fable`.

- The orchestrator owns T1, T6 and T7, every commit, every `gh` call, `plans/` and `.agent-notes/`.
- T2 to T5 have disjoint write-sets. Run them as parallel subagents (`claude`, sonnet at `high` effort: each site is a
  two-line call and one test). Prompt each with its task file and the common rules of
  [batch 2](batch-2/overview.md#common-rules-include-in-every-subagent-prompt). Run them in the foreground, or check
  in at least every 9 minutes: #166's background subagents idled.
- Commit after each track. T7 squashes the commits.

**Time:** about 4 h. T1 takes up to 90 min (the oracle probes, detached). T2 to T5 take up to 75 min in parallel. T6
takes 45 min. T7 takes 60 min (coverage).

## Landing

1. Tag the tip `stack-depth-ruling/pre-squash`.
2. Run `git reset --soft <base>`, then make one `git -c commit.gpgsign=false commit -F <file>` with the message of T7
   step 7. The footer is `Refs: #167`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0 to D9 and the auto-confirmed record.
- [sites.md](sites.md), [stop-conditions.md](stop-conditions.md), [diagrams/component-map.md](diagrams/component-map.md)
  and [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedent calls: `src/alg/force/ComponentsProcessor.ts` (`openDfs`) and its test's
  `a path of MAX_STACK_DEPTH + 2 nodes throws …` case; `src/alg/mrtree/TreeUtil.ts` (`getLeftMost`, a tail-call
  count); `src/alg/common/spore/DepthFirstCompaction.ts` (root and child frames).
- Precedent missions: `plans/tree-recursion-depth/` (#67), `plans/component-dfs-depth/` (#70),
  `plans/spore-recursion-depth/` (#76), `plans/tree-option-recursions/` (#166).

## Mission summary (2026-12-16)

Completed 2026-12-16: 7 of 7 tasks. No halt and no partial. Stop 10 was pushed forward once (row 14's input) and is
journaled; no other stop fired.

- **Result.** All 23 sites of [sites.md](sites.md) are `checked`. Each calls `checkStackDepth` per D3 and has a
  `<Name>.stack-depth.test.ts` case at `MAX_STACK_DEPTH + 2` that failed before the call. Each also has a boundary case
  that completes at the limit. `MAX_STACK_DEPTH`'s JSDoc carries the ruling's reasoning (D6). The D8 docs state the
  ruling, and #246 holds the draft rule (D7).
- **Landed.**
  - the calls in 21 port files under `src/alg/{layered,common,spore}`, and `BarycenterHeuristicPortTypeFor.ts` (D9);
  - 21 new test files;
  - the comment-only change to `src/java/lang/StackDepth.ts`;
  - `docs/conformance.md` and nine `docs/architecture/` pages;
  - the roadmap revision and `.agent-notes/stack-depth-ruling.md`.

  No landed test, ref, vector, golden or expected value changed.
- **Evidence (D5).** Oracle probes at 100,002 activations threw `StackOverflowError` in the site's own recursion at 14
  sites. The other 9 rest on the frame bound (T1 `bound`). Two probes that completed (`LONGEST_PATH_SOURCE` on a
  forward path, and BK on paths, ladders and zigzags) never drove their site deep, so they are not stop 3.
- **Not as planned.**
  - Probe shapes were added beyond D5's list: a reversed path, a long edge, a high-degree node, a hyperedge port, port
    chains, a ladder and a zigzag (T1 `probe`).
  - `moveTree` checks at the pop, because its stack holds pending children (T3).
  - Row 14 uses a self-loop node over empty layers, because a node chain is quadratic (stop 10, T3).
  - A side finding: the SCC cycle breakers hang from 129 nodes on, in the oracle and the port alike. Filed under R2 as
    knowvah/elk#61.
- **Decisions.** D0 to D9 as planned. The count wording of D3 was applied per site, and four sites do not count
  `stack.length` (T3 and T4 `result`).
- **Gates.** Queue gates 1-7 are green on the final tree (T7 `gate`):
  - coverage: 1,317 files and 53,505 tests, 98.93 / 97.14 / 98.67 / 98.98;
  - refs untouched against the base;
  - CodeQL: no new accepted entry.
- **Issues.**
  - #246 (`follow-up`, `cause:platform`): the draft § 6.11.
  - knowvah/elk#61 (fork queue, R2).
  - #167 carries the closing comment. The squash says `Refs: #167`, not `Closes`.
