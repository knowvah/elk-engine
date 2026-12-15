<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: `docs/architecture/` prose

**Context.** [D1](../decisions.md#d1); method in [the batch overview](overview.md). None of these files feeds a locale
`sourceHash` (only `overview.md` and `component-map.md` do), so no locale page goes stale.

**Read.** Each site's paragraph or table row only; the cited TypeScript at the cited line (today or at the blame sha).

**Write.** The 11 files below. Prose only.

## Sites

Lines at `3f01d0f7`. "Stale" from #222 or planning; the rest were right then.

| File | Line | Cites | State |
| ---- | ---- | ----- | ----- |
| `alg-common.md` | 89 | `test/melk/emit.test.ts:110-119` | right |
| `alg-force-disco.md` | 336 | `EadesModel.ts:15` | error report: name the statement (`extends AbstractForceModel`?) |
| `alg-layered-compound.md` | 80, 81 | `ElkLayered.ts:114`, bare `:146` | right |
| `alg-layered-compound.md` | 278 | `NetworkSimplexCompaction.ts:189-191` | stale: the `LinkedHashMultimap.create` |
| `alg-layered-compound.md` | near `CompoundGraphPreprocessorSegments.ts` (#222 `:382`) | bare `:95`, `:122`; `CompoundGraphPostprocessorSections.ts` `:239`, `:245`, `:259` | first two stale (`:96`, `:123`), rest right |
| `alg-layered-compound.md` | 427 | `SplineSegment.ts:294` | right |
| `alg-layered-loops.md` | 212 | `LGraphToCGraphTransformerSplines.ts:33` | right |
| `alg-layered-loops.md` | 279 | `NetworkSimplexCompaction.ts:83` | stale: the `if` on `cGroup` |
| `alg-layered-loops.md` | 280, 281 | `EndLabelPreprocessor.ts:145`, `DotDebugUtil.ts:211`, `JsonDebugUtilGraph.ts:191` | right |
| `alg-layered-loops.md` | 285 | the two routing strategies, bare `:38 if[0]`, `:58 if[1]`, `:78 if[0]` | right |
| `alg-layered-loops.md` | 288 | `SplineEdgeRouterSegments.ts:137` | right |
| `alg-layered-loops.md` | 295 | `PortSideAssigner.ts:141` | stale: `secondHalfStartIndex` |
| `alg-layered-loops.md` | 297 | `ComponentsCompactor.ts:95,96,169`; `ComponentsToCGraphTransformer.ts:263`; `SplineEdgeRouterSegments.ts:137` | first stale (`:96`, `:97`, `:170`), rest right |
| `alg-layered-routing.md` | 164-166 | "Arm (TS / Java)" column: TS `:220`, `:400`, `:406` of `HyperEdgeSegmentSplitter` | stale (`:221`, `:403`, `:409`); keep the Java lines |
| `alg-packing.md` | 457 | `ElkGraphImporter.ts:209` | right |
| `alg-trees.md` | 49 | `test/melk/model-algorithms.test.ts:121-123` | right |
| `complexity.md` | 60 | `src/java/lang/DoubleCompare.ts:9` in sample output | use a made-up path (`src/a.ts:9`), D1 |
| `deferred-bundles-adr.md` | 108 | `tools/bundle-deps.ts:30-49` | stale: `IN_SCOPE_SUFFIXES` |
| `deferred-bundles-adr.md` | near 128 (#222 `:129-131`) | `module-boundaries.fitness.test.ts` bare `:333`, `:317`, `:360` | stale (`:344`, `:326`, `:371`) |
| `deferred-bundles-adr.md` | 159 | `module-boundaries.fitness.test.ts:323` | stale: test `has no unmapped directories` |
| `melk-codegen.md` | 175 | `CoreOptions.ts:1504` | error report: name the getter of the constant |
| `public-api.md` | 168 | `tools/corpus/ts-layout-pipeline.ts:6-7` | right |

Not in scope: `alg-trees.md`'s `EdgeRouter*.ts` table (`:113`, `:164`, … are `EdgeRouter.java` lines), and the other
bare `:<n>` of these files that mean ELK Java (#196).

## Acceptance

- Given T3's files, when the fitness test runs, then none of them is listed.
- Given each stale row, when a reviewer reads the new text, then it names the construct of #222's "Now" column.
- Given `complexity.md`, when the sample is read, then it still shows the tool's `file:line  name  CCN` format.

**Quality bar.** `npm run format:check`; sentences stay true. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
