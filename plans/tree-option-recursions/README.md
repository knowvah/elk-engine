<!-- SPDX-License-Identifier: EPL-2.0 -->

# tree-option-recursions: mission brief (issue #166)

## Objective

Issue #67 converted 18 tree recursions to explicit-stack loops, but only those the six default-option shapes overflowed
in. #166 lists the recursions it left verbatim, and the option that reaches each one. The maintainer queued #166 on
2026-12-12, under #67's ruling "yes, so long as results are the same"
([D0](decisions.md#d0-the-ruling-this-mission-executes)).

This mission measures the oracle's depth for each of 17 configurations (an algorithm, an option and a shape,
[D1](decisions.md#d1-the-configurations-and-the-bar)). It converts, in probe order, the sites that keep the port below
that depth. That includes one site #166 does not list: the core progress-monitor recursion that the mrtree weighting
configurations reach ([D8](decisions.md#d8-basicprogressmonitorinternalworked-the-core-site)). Each conversion is proven
twice: against a verbatim recursive twin, and with whole layouts equal to the oracle (1e-6) and byte-identical to the
unconverted port on a raised stack. The lead list, with the outcome column the mission fills, is [sites.md](sites.md).

Exit (#166):

- Every configuration of D1 completes in TS on the default stack at `D_oracle(config)`. Each matches the oracle at 1e-6
  and is byte-identical to its D5 reference
  ([D5](decisions.md#d5-whole-pipeline-equality-against-the-unconverted-port)). A configuration that misses this is a
  partial, named in the close-out follow-up (stops 2, 7 and 8).
- Every converted site has a `*.explicit-stack.test.ts` with a verbatim twin, at least 60 seeded trees, a 15,000-deep
  case and a depth-check case ([D4](decisions.md#d4-the-proof-per-site)). Every landed test, replay and ref is
  unchanged.
- [sites.md](sites.md) has an outcome on every row. `docs/architecture/alg-trees.md` § 7 and `docs/conformance.md` are
  current, and one closing row is appended to `plans/alg-trees/decision-journal.md`.
- Queue gates 1-7 are green and journaled. There is one squashed commit on the base. `plans/roadmap.md` gains
  `## Revision <date> (tree-option-recursions)`, and `.agent-notes/tree-option-recursions.md` is written.

**Not in this mission:**

- #167 (the depth check's model, and Q3: whether bounded loops call it). New loops follow the landed call
  ([D7](decisions.md#d7-the-depth-check)).
- The uncalled recursions (`OrderBalance.orderLevel`; `TreeUtil.depth`, `rootDistance` and `getSubtree`) and the
  non-depth ones #166 lists ([D2](decisions.md#d2-convert-in-probe-order-only-what-the-bar-needs)).
- Option combinations, and speed at depth (#168).
- Any change to algorithm behaviour, ordering, signatures or options; any landed ref, golden or expected value; any
  oracle patch, `ELK_COMMIT` change or write to `~/git/knowvah/elk`.
- `--jitless` depth beyond the unit tests, and the translated `docs-site/` pages (#133).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt override it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [sites.md](sites.md),
   [decision-journal.md](decision-journal.md) and `.agent-notes/tree-option-recursions-planning.md`. Then read
   `.agent-notes/tree-recursion-depth.md`, `.agent-notes/component-dfs-depth.md` and
   `.agent-notes/spore-recursion-depth.md`, which apply whole. Then run `gh issue view 166` and
   `gh issue view 167 --comments`.
3. Check that `git branch --show-current` prints `chore/issue-queue`. If the brief is not committed, run
   `git add plans/tree-option-recursions .agent-notes/tree-option-recursions-planning.md`, then
   `git -c commit.gpgsign=false commit -m "docs(plans): add tree-option-recursions mission brief"`. Record the squash
   base in the journal: the driver's base if the prompt names one, otherwise that commit's parent (`caa9e037` at
   planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004. That held at
   planning (`builtAt` 2026-11-25T00:05:58Z). Otherwise rebuild with `packages/elk-engine/tools/oracle/build.sh` and
   journal it (stop 9).
5. Baseline: see the journal's `plan` rows. Rerun it only if the base sha differs from `caa9e037`.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first incomplete task.

## Blast radius

There is no data model, API contract or service dependency change. The public ElkGraph contract and every layout result
stay the same; only stack use falls. Paths are under `packages/elk-engine/` unless they start with `docs/` or `plans/`.
Each file is owned by one task:

| File | Action | Task |
| ---- | ---- | ---- |
| The journal, the README batch table | Modify | T1, T6, T7 (orchestrator) |
| `src/alg/vertiflex/p2relative/RelativeXPlacer.ts`, `p4edgerouting/BendEdgeRouter.ts`, their new twin tests, `test/helpers/vertiflex-tree-fixtures.ts` | Modify / Create | T2 |
| `src/alg/radial/RadialUtil.ts`, `sorting/PolarCoordinateSorter.ts`, `intermediate/compaction/{RadialCompaction,AnnulusWedgeCompaction}.ts`, their new twin tests, `test/helpers/radial-tree-fixtures.ts` | Modify / Create | T3 |
| `src/alg/mrtree/p2order/NodeOrderer.ts`, `TreeUtil.ts` (optional `TreeUtilLeftMost.ts`), their new twin tests, `test/helpers/mrtree-tree-fixtures.ts` | Modify / Create | T4 |
| `src/core/util/BasicProgressMonitor.ts`, new `BasicProgressMonitor.explicit-stack.test.ts` (only if T1 says `go`) | Modify / Create | T5 |
| `docs/architecture/alg-trees.md` § 7-8, `docs/conformance.md` (`:2056-2060`), `docs/architecture/core-engine.md` (if T5 ran), `plans/alg-trees/decision-journal.md` (one appended row), [sites.md](sites.md), a stop-8 site (only if converted) | Modify | T6 |
| `plans/roadmap.md` (appended section), `.agent-notes/tree-option-recursions.md` | Modify / Create | T7 |

There is no new package, env var or database change. The probe harness and references live under
`$TMPDIR/tree-option-recursions/` and are never committed
([D6](decisions.md#d6-the-probe-harness-is-scratch-journaled-verbatim)).

## Quality gates

After each site, run:

- its tests;
- `npx vitest run packages/elk-engine/src/alg/<bundle> packages/elk-engine/test/helpers/<bundle>-*.test.ts` (the landed
  replays included), or for T5 the monitor users listed in its task;
- `npm run typecheck`;
- `npx prettier --check <changed files>`;
- `npm run complexity` (read the report, not the exit code).

T7 runs queue gates 1-7 ([T7](batch-3/T7-close-out.md)). Before a JVM or deep run, check `uptime`; wait while it is
above 12, and run under `nice -n 10`. Start long runs detached with `nohup ... ; echo "exit $?"`, as the queue rules
show, and poll for at most 9 minutes at a time.

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). The likeliest to fire are stop 7 (mrtree's time at depth), stop 8 (a frame
in EMF, guava or graph code once the bundle sites are loops), and the D1 push-forward for a configuration whose oracle
overflows early.

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Mission start, probe harness, oracle ladders, base probes, D5 references | T1 | — | [x] |
| [2](batch-2/overview.md) | Conversions: vertiflex, radial, mrtree, core monitor (parallel) | T2, T3, T4, T5 | 1 | [x] |
| [3](batch-3/overview.md) | Evidence and docs; close-out and squash | T6, T7 | 2 | [x] |

## Execution model

Recommended executor: `fable`.

- The orchestrator owns T1, T6 and T7, every commit, every `gh` call, `plans/` and `.agent-notes/`.
- T2 to T5 have disjoint write-sets. Run them as parallel subagents (`claude`, opus, with the Opus scope compensation of
  `~/.claude/rules/model-routing.md`). Prompt each with its task file and the common rules of
  [batch 2](batch-2/overview.md#common-rules-include-in-every-subagent-prompt). A track may start once T1 has `D_oracle`
  for its configurations; the mrtree D5 references may still be running, detached.
- Track each budget from the subagent's spawn time, and check in at least every 9 minutes.
- Commit after each track. T7 squashes the commits.

**Time:** about 6 h of wall time, most of it detached JVM and mrtree runs. T1 takes up to 120 min. T2 to T5 take up to
120 min in parallel. T6 takes up to 150 min. T7 takes 75 min.

## Landing

1. Tag the tip `tree-option-recursions/pre-squash`.
2. Run `git reset --soft <base>`, then make one `git -c commit.gpgsign=false commit -F <file>` with the message of T7
   step 7. The footer is `Refs: #166`, with no attribution lines.
3. Never push.

## Reference

- [decisions.md](decisions.md): D0 to D9 and the auto-confirmed record.
- [sites.md](sites.md), [stop-conditions.md](stop-conditions.md), [diagrams/component-map.md](diagrams/component-map.md)
  and [diagrams/data-flow.md](diagrams/data-flow.md).
- Precedents: `plans/tree-recursion-depth/` (#67, the same bundles and harness), `plans/spore-recursion-depth/` (#76,
  the time cap), `plans/component-dfs-depth/` (#70). The landed loops `RelativeXPlacer.recursiveStraightlinePlacement`,
  `StraightEdgeRouter.routeEdges`, `RadiusExtensionOverlapRemoval.extend` and `LevelProcessor.setLevel`, with their
  tests.

## Mission summary (2026-12-15)

Completed 2026-12-15: 7 of 7 tasks. No halt and no partial configuration. One stop 6 on D1 was pushed forward (the
R-POLAR caterpillar) and is journaled; stop 8 never fired.

- **Result.** All 17 configurations are done: at the oracle's measured depth (`D_oracle`: 10,000, except the R-POLAR
  path at 9,000 and the M-LEAN lean tree at 6,000, its time cap), on Node's default stack, the port completes, equals
  the oracle at 1e-6 and is byte-identical to the unconverted port on a raised stack
  ([decision-journal.md](decision-journal.md), T6 `evidence` and `decision`). The R-POLAR caterpillar throws at every
  depth, in the oracle and the port alike; an added `caterpillarpos` shape with positions set reaches 10,000. 10 sites
  are explicit-stack loops ([sites.md](sites.md)), each with a verbatim-twin `*.explicit-stack.test.ts`.
- **Landed.** The conversions in `src/alg/{mrtree,radial,vertiflex}` and `src/core/util/BasicProgressMonitor.ts`; nine
  test files; additive radial and vertiflex fixtures under `test/helpers/`; the docs (`alg-trees.md` § 7,
  `conformance.md`, `core-engine.md`); the closing row in `plans/alg-trees/decision-journal.md`; the roadmap revision;
  `.agent-notes/tree-option-recursions.md`. No landed ref, vector, golden or assertion changed.
- **Not as planned.**
  - The core monitor chain was a real overflow (the base port's `subTask` chain overflowed at 7,000; the oracle
    completed an mrtree caterpillar at 8,000), so T5 ran (T1 `decision`).
  - A cold JVM failed from 2,000 on several configurations; 500-step warm ladders set `D_oracle` (T1 `measure`).
  - T3's twin test found an ELK hang (radial compaction when a node lands on the root's center) that the port copies (T3
    `divergence`).
  - T3's line shifts broke the landed fitness test on `conformance.md`'s math call sites; three citations were updated
    (T3 `fix`).
  - The four subagents were first spawned in the background and idled; they were resumed and finished in the foreground
    (batch 2 `plan`).
- **Decisions.** D0 and D2 to D9 as planned; D1 kept, its grid refined in steps of 500 and the `caterpillarpos` shape
  added (push-forwards, T1). `findRootOfNode` was not needed; the D2 `verbatim` sites stay verbatim.
- **Gates.** Queue gates 1-7 green on the final tree (T7 `gate`): coverage 1,289 files, 53,219 tests, 98.93 / 97.14 /
  98.67 / 98.97; refs against the base untouched; CodeQL with no new accepted entry. Extra evidence: all 2,718 tree
  sweep cases classify as before.
- **Issues.** Fork queue under R2: knowvah/elk#59 (the compaction hang), knowvah/elk#60 (the `POLAR_COORDINATE`
  `NullPointerException`). No elk-engine follow-up. #166 and #167 carry comments; #167 lists the new depth-check sites.
