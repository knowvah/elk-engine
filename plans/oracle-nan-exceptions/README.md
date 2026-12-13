<!-- SPDX-License-Identifier: EPL-2.0 -->

# oracle-nan-exceptions: mission brief (issue #147)

## Objective

Under the wrapping and compaction options, ELK gives `NaN` coordinates on some corpus graphs and throws on others. The
port copies both. #147 asks for one diagnosis per mechanism on the oracle: origin, causal chain, what was ruled out, and
a minimal `.elkt` repro. Ruling R2 then sends each ELK defect that has no report yet to the fork queue.

Planning already narrowed the work (measured on the oracle, see [decisions.md](decisions.md#measured-at-planning)).
The `NaN` cases sampled and 20 of the 76 throws go away with fixes that are already filed. The rest is open.

Exit: every case of #147 is in one mechanism of the table below; each mechanism has its diagnosis file; each unreported
one is filed on `knowvah/elk`; #147 has a closing comment; queue gates 1-7 are green; one squashed commit carries
`Refs: #147`; #147 stays open (the queue's `--branch` rule).

**Not in this mission:** any change to `src/`, tests, vectors, goldens or recorders (#147's boundary); any write to
`~/git/knowvah/elk`; anything filed or commented on `eclipse-elk/*`; writing a fix; diagnosing #148.

## Mechanisms

| Id | Symptom (rows at the pin)                                                        | Known report                                   | Task |
| -- | -------------------------------------------------------------------------------- | ---------------------------------------------- | ---- |
| M1 | `NaN` with post-compaction (18); "Invalid hitboxes" on ptolemy models (20)       | knowvah/elk#29, eclipse-elk/elk#1270, PR #1271 | T2   |
| M2 | `NaN` in `213_componentsCompaction` (5)                                          | perhaps eclipse-elk/elk#1249, PR #1253         | T2   |
| M3 | "Invalid hitboxes", `ScanlineConstraintCalculator.java:177`, self loops (8)      | eclipse-elk/elk#542, no mechanism              | T3   |
| M4 | `NetworkSimplexCompaction.java:250` NPE, comment boxes (7 recorder rows)         | none found                                     | T4   |
| M5 | `BreakingPointRemover.java:116` (2), `LabelDummySwitcher.java:705,723` (3 recorder rows) | eclipse-elk/elk#1079, fixed by PR #1245 | T5   |
| M6 | `LongEdgeJoiner.java:125`, `SINGLE_EDGE` (23; 31 with PR #1245; 3 recorder rows) | perhaps eclipse-elk/elk#874, no mechanism      | T6   |
| M7 | `LayerSweepTypeDecider.java:226`, `MULTI_EDGE` (9)                               | none found (#1084 is another frame)            | T7   |
| M8 | `MapPropertyHolder.java:67` NPE, `MULTI_EDGE` (13)                               | none found                                     | T8   |
| M9 | `FinalSplineBendpointsCalculator.java:617` NPE, `MULTI_EDGE` with splines (1)    | none found                                     | T9   |

The rows are grouped by symptom until a task proves the cause. Split or merge groups as the evidence says, and journal it.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md),
   `gh issue view 147 --comments` and `.agent-notes/threshold-space-diagnosis.md` (how to instrument and shrink).
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add oracle-nan-exceptions mission brief`, `git -c commit.gpgsign=false`). Journal the squash base: the
   driver's base if the prompt names one, else that commit's parent (`30bab714` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning).
   If not, rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it.
5. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `30bab714`.

## Batches

| Batch                            | Tasks                                                         | Status |
| -------------------------------- | ------------------------------------------------------------- | ------ |
| [batch-1](batch-1/overview.md)   | T1 measure every case, T2 the `NaN` cases                     | [x]    |
| [batch-2a](batch-2a/overview.md) | T3 self-loop hitboxes, T4 comment boxes, T5 cuts at labels    | [x]    |
| [batch-2b](batch-2b/overview.md) | T6 `SINGLE_EDGE`, T7 empty layer, T8 spacing NPE, T9 splines  | [x]    |
| [batch-3](batch-3/overview.md)   | T10 file the fork issues, T11 docs, comment, gates and squash | [x]    |

All tasks run inline, in sequence. They share one scratch harness and one JVM-heavy machine, and T6 to T9 may turn out
to share a cause, which separate agents would not see.

## Blast radius

No data model, API or service change; the published package does not change.

| File                                                           | Action | Task     |
| -------------------------------------------------------------- | ------ | -------- |
| `plans/oracle-nan-exceptions/measurement.md`                   | Create | T1       |
| `plans/oracle-nan-exceptions/mechanisms/M<n>-<slug>.md`        | Create | T2-T10   |
| GitHub: `knowvah/elk` issues (`queue:ready`), comments there   | Create | T10      |
| GitHub: comments on #147 and #148; at most one `follow-up`     | Create | T2, T11  |
| `docs/architecture/alg-layered-loops.md` (items 5 and 6)       | Modify | T11      |
| `plans/roadmap.md`, `.agent-notes/oracle-nan-exceptions.md`    | Append/Create | T11 |
| this brief and its journal                                     | Append | all      |

Scratch (probes, patched classes, shrinkers, dumps) lives in `$TMPDIR`; nothing there is committed. Everything a reader
needs to repeat a claim (repro, trace lines, command) is pasted into the mechanism file.

Doc conflict found at planning: #147 says its drafts go to the issue as comments and the maintainer files them. Ruling R2
is newer and says the queue files them ([D1](decisions.md#d1)).

## Operational readiness

Observability, scalability and on-call: N/A (prose and issues only). Rollback: reversible by reverting the commit. Fork
issues are outward-facing: `queue:ready` there starts a fix session, so file only a diagnosed defect; close a wrong one
with a comment, never delete it. Backwards compatibility: unaffected.

## Quality gates

After each task: `npx prettier --check <changed files>`. T11 runs queue gates 1-7 from the repository root:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
git diff --exit-code <base> -- packages/elk-engine/   # must be empty; covers gate 7
```

Before `coverage` or a sweep check `uptime`; above 12, wait. Never raise a timeout to get green.

## Landing

Subject: `docs(layered): diagnose the nan and exception cases of the oracle` (65 characters). The body says why: the port
copies ELK defects nobody had diagnosed; each now has a mechanism and a report. Footer `Refs: #147`, no attribution
lines (queue rule). Tag `oracle-nan-exceptions/pre-squash`, `git reset --soft <base>`, one
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary

Done 2026-12-13. All 11 tasks finished, none blocked.

- **Result:** 76 throws, 49 `NaN` rows and the recorder rows of #147 are in 12 mechanisms ([measurement.md](measurement.md)), each traced
  on the oracle. The port behaves like the oracle on every repro.
- **The table above** is the planning state: M1 to M9, and 18 `NaN` rows for M1. The measured count for M1 is 44. M10 to M12 were found on
  the way and cover no row of #147 ([measurement.md](measurement.md#found-on-the-way), `mechanisms/`).
- **Filed:** knowvah/elk#45 to #54 (`queue:ready`). Comments on knowvah/elk#38, knowvah/elk#47 (the correction), #147 and #148. #235 for the
  missing pins.
- **Decisions for review:** the six recorder rows dropped as by design (M5, M6), and the description of knowvah/elk#47, corrected six minutes
  after filing (journal, `correction`).
- **Gates:** 1 to 7 green on the first run.
- **Review** (same day, journal rows `review`): 45 more `NaN` rows in the `level` cases, all the known knowvah/elk#44; M5 corrected, its
  `LabelDummySwitcher` lines are eclipse-elk/elk#1079 under default options.
- **Left open:** the "Not checked" section of each fork issue.
