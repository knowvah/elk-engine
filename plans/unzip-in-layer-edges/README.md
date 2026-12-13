<!-- SPDX-License-Identifier: EPL-2.0 -->

# unzip-in-layer-edges: mission brief (issue #148)

## Objective

#148 reports two ELK behaviours that the port copies. The maintainer asked (2026-11-23) to diagnose further: read the source and the pull
requests that introduced the behaviour, and say what should happen and whether it is a bug.

1. `edgeRouting=SPLINES` with `layerUnzipping.strategy=ALTERNATING` throws a `NullPointerException` when an inverted port has an edge
   inside its layer. Not diagnosed yet. **This is the mission's main work.**
2. Components compaction gives `NaN` for a tiny bottom padding. Mission `oracle-nan-exceptions` found it to be the cyclic case of
   eclipse-elk/elk#1249. What is left is to check that result, record it and pin the behaviour.

Exit: item 1 has a mechanism traced on the oracle, with an answer to "what should happen", and is filed on `knowvah/elk` (ruling R2);
item 2 has its record and a pin; #148 has a closing comment; queue gates 1-7 are green; one squashed commit carries `Refs: #148`. #148
stays open (the queue's `--branch` rule).

**Not in this mission:** any change to non-test `src/` files, recorders, vector refs or goldens; a fix in ELK; any write to
`~/git/knowvah/elk` or `~/git/knowvah/elk-fixes`; anything filed or commented on `eclipse-elk/*`; the pins that #235 lists.

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md),
   `gh issue view 148 --comments`, `.agent-notes/oracle-nan-exceptions.md` and `.agent-notes/threshold-space-diagnosis.md`
   (how to run shadow classes ahead of the oracle jars).
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add unzip-in-layer-edges mission brief`, `git -c commit.gpgsign=false`). Journal the squash base: the driver's base if
   the prompt names one, else that commit's parent (`38b28b09` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning). If not, rebuild
   with `packages/elk-engine/tools/oracle/build.sh` and journal it.
5. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `38b28b09`.

Do not `cd` into `~/git/knowvah/elk`: the shell stays there. Use absolute paths and `git -C`.

## Batches

| Batch                          | Tasks                                                                | Status |
| ------------------------------ | -------------------------------------------------------------------- | ------ |
| [batch-1](batch-1/overview.md) | T1 trace item 1, T2 reach and expected behaviour, T3 confirm item 2  | [x]    |
| [batch-2](batch-2/overview.md) | T4 fork issue, T5 the pin for item 2, T6 docs, comment, gates, squash | [x]    |

All tasks run inline, in sequence: they share one scratch harness, and each builds on the trace before it.

## Blast radius

No data model, API or service change; the published package does not change.

| File                                                                                            | Action        | Task   |
| ----------------------------------------------------------------------------------------------- | ------------- | ------ |
| `plans/unzip-in-layer-edges/diagnosis.md`                                                       | Create        | T1, T2, T4 |
| `plans/unzip-in-layer-edges/components-nan.md`                                                  | Create        | T3     |
| `packages/elk-engine/src/alg/layered/components/ComponentsCompactorAnchored.test.ts`            | Modify (add)  | T5     |
| `docs/conformance.md` (the item "An oracle throw the port reproduces, without a row", `:1692-1696`) | Modify    | T6     |
| `docs/architecture/alg-layered-labels.md` (the unzipper's part)                                 | Modify        | T6     |
| `docs/architecture/alg-layered-loops.md` (the "Copied ELK oddities" table)                      | Modify        | T6     |
| `plans/roadmap.md`, `.agent-notes/unzip-in-layer-edges.md`                                      | Append/Create | T6     |
| this brief and its journal                                                                      | Append        | all    |
| GitHub: one `knowvah/elk` issue (`queue:ready`); one comment on #148                            | Create        | T4, T6 |

Scratch (probes, patched classes, dumps) lives in `$TMPDIR`; nothing there is committed. Everything a reader needs to repeat a claim
(repro, trace lines, command) is pasted into the diagnosis files.

Conflicts between prose and evidence, found at planning:

- `docs/conformance.md:1693` says the throw needs an inverted port "inside a cycle". The two-node repro in
  [decisions.md](decisions.md#measured-at-planning) has no cycle. T6 corrects the sentence.
- The same sentence calls #148 `needs-ruling`. The issue is `queue:ready` since, and R2 answers it.

## Operational readiness

Observability, scalability and on-call: N/A (prose, one test and one issue). Rollback: reversible by reverting the commit. The fork issue
is outward-facing: `queue:ready` there starts a fix session, so file only a traced defect, and close a wrong one with a comment.
Backwards compatibility: unaffected.

## Quality gates

After each task: `npx prettier --check <changed files>`. T5 adds `npx vitest run <the test file>` and `npm run typecheck`. T6 runs queue
gates 1-7 from the repository root:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
git diff --exit-code <base> -- packages/elk-engine/test packages/elk-engine/tools   # must be empty; covers gate 7
```

Before `coverage` or a JVM batch check `uptime`; above 12, wait. Never raise a timeout to get green.

## Landing

Subject: `docs(layered): diagnose the spline exception of layer unzipping` (63 characters). The body says why: the port copies the
exception, nobody had traced it, and it is now an ELK defect with a report; item 2 has an open upstream fix. Footer `Refs: #148`, no
attribution lines (queue rule). Tag `unzip-in-layer-edges/pre-squash`, `git reset --soft <base>`, one
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-13)

- **Tasks:** 6 of 6 done. Nothing is blocked.
- **Item 1** is an ELK bug: three defects, knowvah/elk#55 (in-layer edges, the report), knowvah/elk#56 (north/south dummies) and knowvah/elk#57 (sub-layers of
  dummies only). **Item 2** has an origin of its own, knowvah/elk#58.
- **Departures**, all in the journal: four fork issues instead of one (one per mechanism); D2 was turned around by its own condition; five tests in
  `AlternatingLayerUnzipperSites.test.ts` besides the one planned pin.
- **Process slips:** two JVM batches were started above the load limit of 12 and are journaled.
- **Gates:** 1 to 7 green, again after the review (journal).
- **Open:** the fixes on the fork. The pins change when one reaches the port.

## Review (2026-12-13)

- **Files besides the table above:** `AlternatingLayerUnzipperSites.test.ts` (journal, T5 `departure`), comments in `SplineEdgeRouter.sites.test.ts`, two older notes in `.agent-notes/`, an addendum in
  `plans/layered-loops-evidence/unreached.md`, and [review-drafts.md](review-drafts.md).
- **Tests:** the seven tests became 17 cases. Every expected value of the first version is kept; new ones are the oracle's.
- **Corrected claims:** NORTH edges give the `NaN` of item 2 only with `direction: DOWN`, and the experiment is not a complete fix there ([components-nan.md](components-nan.md#north-edges)); the wrapped chain of U1 needs a second
  edge; the dummy-only sub-layer of U3 holds three dummies.
- **Open for the maintainer:** three texts in [review-drafts.md](review-drafts.md) were not posted.
