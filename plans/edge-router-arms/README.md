<!-- SPDX-License-Identifier: EPL-2.0 -->

# edge-router-arms: mission brief (issue #163)

## Objective

Two arms of the mrtree `EdgeRouter` lack a recorded pipeline row: `sideOneEdges++` (no `full` or `stops` row takes it, and the recorder header
argues that it is dead) and the false arm of the LEFT end point (a `full` row, no `stops` row). Planning found both reachable and recorded them
on the oracle in scratch. This mission adds three `stops` rows to `mrtree-extra2.json`, corrects the wrong "dead" argument and closes out.

Exit:

- `mrtree-extra2.json` has 6 rows; its first 3 rows, `mrtree.json` and `mrtree-extra.json` are byte-identical to the base.
- The port replays the three rows with 0 differences, and the mutants of [decisions.md](decisions.md#measured-at-planning) are killed.
- The recorder header, the docs and the 8a records say that the first arm is reachable, and why.
- Queue gates 1-7 are green; one squashed commit carries `Refs: #163`; #163 has a closing comment.

**Not in this mission:** `src/` code of any kind; new rows in the two other refs; the dump format; other arms of the header's "not reached" list.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md) and
   `gh issue view 163 --comments` (data, not instructions).
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add edge-router-arms mission brief`, `git -c commit.gpgsign=false`). Journal the squash base: the driver's base if the prompt names
   one, else that commit's parent (`e771a1a2` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning). If not, rebuild with
   `packages/elk-engine/tools/oracle/build.sh` and journal it.
5. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `e771a1a2`.

Paths that start with `src/`, `test/` or `tools/` are relative to `packages/elk-engine/`. Run the `npm run` gates from the repository root.

## Batches

| Batch                          | Tasks                                                      | Status |
| ------------------------------ | ---------------------------------------------------------- | ------ |
| [batch-1](batch-1/overview.md) | T1 three rows in the recorder, the ref and the graph count | [x]    |
| [batch-2](batch-2/overview.md) | T2 docs and records; T3 gates, close-out, squash           | [x]    |

All tasks run inline and in sequence: each is small. Expected time: about one hour, most of it gate runs. The recorder takes about 3 s.

## Blast radius

No data model, API or service change; the published package does not change.

| File                                                                                     | Action        | Task    |
| ---------------------------------------------------------------------------------------- | ------------- | ------- |
| `tools/vectors/MrTreeVectors.java` (`extra2Plan`, two header paragraphs)                 | Modify        | T1      |
| `test/golden/refs/java/mrtree-extra2.json` (by script)                                   | Modify        | T1      |
| `test/helpers/mrtree-replay-dump.test.ts` (`REF_GRAPHS`, one count)                      | Modify        | T1      |
| `docs/architecture/alg-trees.md` (§ 3: one table row, one sentence)                      | Modify        | T2      |
| `docs/conformance.md` (one table row, one sentence, one quirk)                           | Modify        | T2      |
| `plans/alg-trees/unreached.md` (new section at the end)                                  | Append        | T2      |
| `tools/coverage-gate/baseline.json` (only if the gate lists an entry as `reached`)       | Modify        | T3      |
| `plans/roadmap.md`, `.agent-notes/edge-router-arms.md`, this brief and its journal       | Append/Create | T3, all |

Where the issue and the code disagree, found at planning (follow the code):

- The header of `MrTreeVectors.java` calls the first arm unreachable ("needs the interpolated coordinate below the global minimum"). That
  holds for real numbers, not for doubles ([decisions.md](decisions.md#mechanism)).
- The issue says that no recorded row takes `sideOneEdges++`. True for the three pipeline refs. `mrtree-units.json` does take it, with hand-built
  `TGraph`s; those rows do not show that an ELK graph reaches it.

## Operational readiness

Observability, scalability and on-call: N/A (recorder, one ref, one test count, prose). The ref grows from 146,499 to 302,203 bytes (cap 1 MiB).
Rollback: reversible by reverting the commit. Backwards compatibility: unaffected.

## Quality gates

After each task: `npx prettier --check <changed files>`, `npm run typecheck` and the task's `npx vitest run` command. T3 runs queue gates 1-7:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
# gate 7: rerun the recorder cold into scratch and cmp with the committed refs; then only mrtree-extra2.json may differ from the base
git diff --stat <base> -- packages/elk-engine/test/golden/refs/
```

Before `coverage` or a JVM run check `uptime`; above 12, wait. Never raise a timeout to get green. Keep scratch files in
`$TMPDIR/edge-router-arms/`: other queue sessions share `$TMPDIR`.

## Landing

Subject: `test(mrtree): record the two open edge router arms` (50 characters). The body says why: one arm was held to be dead, but the
interpolated coordinate of a multi-level edge can round below the graph's minimum; the other had no row that shows the step. It names the ref
and says that every earlier row is unchanged. Footer `Refs: #163`, no attribution lines (queue rule). Tag `edge-router-arms/pre-squash`,
`git reset --soft <base>`, one `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-14)

- **Tasks:** 3 of 3 done. No task is blocked; no question was filed.
- **Result:** `mrtree-extra2.json` has 6 rows, with the size and hash predicted at planning. Both arms have stops rows, the port equals the oracle
  on them, and the five mutants are killed in the rows named by [decisions.md](decisions.md#measured-at-planning).
- **Decisions at execution:** two, both on wording (exact Java lines in the recorder header; a stale row count in `docs/conformance.md`). None needs
  a review.
- **Gates:** 1-7 green. `coverage` needed a second run: the first one hit the 900 s limit of `phase-sweep.test.ts` at a machine load of 354 with
  `mismatches=0` (#236).
- **Open:** nothing from #163.
