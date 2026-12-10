<!-- SPDX-License-Identifier: EPL-2.0 -->

# Sites: staging-text-cleanup (issue #130)

Line numbers are at planning (`7e79e7b2`); find each site by its text if a line moved. "Rewrite" means: read the code
the comment describes, then state what is true now ([D1](decisions.md#d1)). "Check" means: read it, and rewrite it only
if it makes a present-tense claim of a staged state that has ended. Every row ends in the journal as `rewritten`,
`kept (reason)` or `follow-up #N`.

Facts already verified at planning (reuse, do not re-derive): `test/architecture/staged-classes.json` is `[]`; no
`// @staged` marker remains in `src/`; `IntermediateProcessorStrategyCreate.ts` throws only the
`IllegalArgumentException` of an unknown constant (59 ported arms, 0 pending, `docs/architecture/alg-layered-compound.md:456-459`);
`CompoundGraphPreprocessor.process` delegates to `processCompoundGraphPreprocessor` (`CompoundGraphPreprocessor.ts:53-55`);
`DebugUtil.logDebugGraphHyperedges` is implemented (`DebugUtil.ts:81-90` per #130); `ElkLayered.prepareLayoutTest` is
ported (`ElkLayered.ts:244`); the refs `layered-compound.json` and `layered-loops.json` exist under
`test/golden/refs/java/`. The tests named in group B still inject their classes through an `INJECTED` map or a patched
`create` (for example `HypernodesProcessor.test.ts:44`, `LabelSideSelector.test.ts:82-85`): the injection is still
there, only the reason the comment gives ("the enum arm stays staged") is stale.

## A. Listed by #130 as checked and stale (task in brackets)

| # | Site | Stale text |
| -- | ---- | ---------- |
| A1 | `src/alg/layered/ElkLayeredTestExecutionState.ts:6` [T1] | `prepareLayoutTest` "is staged until 7f" |
| A2 | `src/alg/layered/p5edges/orthogonal/OrthogonalRoutingGenerator.ts:257` [T1] | `logDebugGraphHyperedges` "throws until mission 7f" |
| A3 | `src/alg/layered/DebugUtil.ts:11-13` [T1] | "The header marker `@staged 7f2` stays until …" |
| A4 | `docs/architecture/alg-layered.md:394-396` [T1] | nested-graph paths "are U until 7h's nested rows" |
| A5 | `tools/vectors/LayeredOrderVectors.java:26-27` [T3] | the parenthetical "(… are U until 7h)" only; "Flat levels only (C3)" stays true |

A4 and A5 must not claim more than #130's measurement: the `layered-compound.json` rows reach every function and branch
of `LayerSweepCrossingMinimizerSweep.ts` and every function of `LayerSweepTypeDecider.ts`, but not
`GraphInfoHolder.parentGraphData` / `portPositions` nor the `crossMinDeterministic()` arm of
`LayerSweepTypeDecider.useBottomUp` (`LayerSweepTypeDecider.ts:66`), which only the ported suites reach. A5 is about
this recorder (`layered-order.json`), which still records flat levels only; the nested paths are recorded by
`LayeredCompoundVectors.java` (`layered-compound.json`).

## B. Listed by #130 as candidates, and by its comment (rewrite after the read)

| # | Site | Stale text |
| -- | ---- | ---------- |
| B1-B10 | header comments of `src/alg/layered/intermediate/{HypernodesProcessor,ConstraintsPostprocessor,EndLabelSorter,EndLabelPreprocessor,CommentPreprocessor,CommentPostprocessor,CommentNodeMarginCalculator,LabelSideSelector,LabelManagementProcessor,LabelDummyInserterReplay}.test.ts` (lines 3-4; `LabelSideSelector` also `:76`; `LabelDummyInserterReplay` has four hits) [T2] | "the enum arm(s) stay(s) staged until T8 / T11" |
| B11 | `test/helpers/layered-pipeline-replay-ops.ts:6-7` [T2] | "`ElkLayered` is staged until T8, the tests inject a fake" |
| B12 | `docs/architecture/alg-layered-placement.md:83-84` [T1] | `HYPEREDGE_DUMMY_MERGER` "refuses most ptolemy P4 rows until 7e" |
| B13 | `src/alg/layered/p3order/LayerSweepTypeDecider.test.ts:2-4` [T2] | "the other branches … are proven by the `layered-compound.json` rows (7h)": all but `crossMinDeterministic()` |
| B14 | `src/alg/layered/p3order/GraphInfoHolder.test.ts:3-4` [T2] | "the nested graphs are proven by the … rows (7h)": `childGraphs` yes, `parentGraphData` no |

For B13 and B14 use the wording of #62's titles, quoted in #130's comment ("… the layered-compound.json rows reach it,
the deterministic arm only the ported suites, 7h"; "… parentGraphData only the ported suites, 7h").

## C. Same class, found at planning outside #130's list (queue rule "fix the class")

| # | Site | Stale text |
| -- | ---- | ---------- |
| C1 | `src/alg/layered/intermediate/IntermediateProcessorStrategy.ts:266-268` [T1] | "until its mission (L1, B9) lands, every other arm throws" |
| C2 | `src/alg/layered/compound/CompoundGraphPreprocessorSections.ts:34-35` [T1] | "The facade's `process` keeps throwing until T8" |
| C3 | `src/alg/layered/p4nodes/bk/BKNodePlacer.test.ts:4-5`, `:188` [T2] | arms "throw until T8"; "stays throwing until T8 wires it" |
| C4 | `src/alg/layered/intermediate/HierarchicalPortOrthogonalEdgeRouter.test.ts:5-7`, `:46` [T2] | "still throwing until T8", "arms still throw" |
| C5 | `src/alg/layered/intermediate/LabelDummyRemover.test.ts:3-5` [T2] | "stays staged until T11"; rows "skipped … when that arm is wired" |
| C6 | `src/alg/layered/intermediate/LabelDummySwitcher.test.ts:3-4`, `:45`, `:107` [T2] | "stays staged until T11"; "enum arms are staged"; "still throws" (`:107` documents a detector function: see D3) |
| C7 | `src/alg/layered/intermediate/LabelDummyInserter.test.ts:3-4` [T2] | "stays staged until T11" |
| C8 | `src/alg/layered/intermediate/GraphTransformer.test.ts:44` [T2] | "whose enum arm still throws" (`:141` is history: keep) |
| C9 | `src/alg/layered/intermediate/compaction/HorizontalGraphCompactor.test.ts:4` [T2] | "keeps throwing until a later task wires it" |
| C10 | `src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipper.test.ts:4` [T2] | "the staged enum arm (T11 wires it)" |
| C11 | `test/helpers/layered-labels-replay-full.test.ts:2-3` [T2] | "every real row hold[s] a staged 7f2 arm" |
| C12 | `test/helpers/layered-loops-replay-rows.ts:5`, `:101`, `:181` [T2] | "until T1's recording lands … skip"; "absent until T1"; "a still-staged arm" |
| C13 | `test/helpers/layered-compound-replay-rows.ts:103` [T2] | "absent until T1's recording has run" |
| C14 | `test/helpers/layered-labels-replay-rows.ts:29` [T2] | "absent until the recorder has produced it" |
| C15 | `test/helpers/layered-replay-factories.ts:174` [T2] | "a staged arm throws at `create()`" |
| C16 | `test/helpers/layered-loops-replay-ops.ts:13`, `:62` [T2] | "an enum arm that still throws"; "a staged arm throws" |
| C17 | `test/helpers/layered-compound-replay-dump.ts:122` [T2] | `HAS_PORTED_COMPARATOR` "false until T4 lands" (code: D3) |
| C18 | "What still throws" sections of `docs/architecture/alg-layered-labels.md:167`, `alg-layered-loops.md:348`, and the runbook row of `alg-layered-pipeline.md` [T1] | check: keep if they describe Java-faithful throws |

The executor reruns the planning grep (README, "Mission start" step 6) and adds any hit the table lacks as a row
`C19+`, in the same task as its file's group (src/docs → T1, tests/helpers → T2).

## D. Read at planning and not stale (no edit; list in the journal as `kept`)

`src/graph/ElkGraphPackage.test.ts:188` and `test/melk/recorder.test.ts:55` (titles of real behaviour);
`test/helpers/layout-test-runner.test.ts:280` (an `Error` built as test input; #130 cited it at `:182`);
`GraphTransformer.test.ts:141` and `ComponentsCompactor.test.ts:45` (history, already true);
`docs/architecture/alg-layered.md:60` (a Java-faithful NPE); `alg-layered-compound.md:60` and `:456`,
`alg-layered-loops.md:57`, `alg-trees.md:51`, `alg-layered-pipeline.md:76,119`, `tools/melk/config.ts:8` (past tense);
`docs/architecture/elk-json.md:156` (already rewritten when #63 closed); `docs/conformance.md` (dated bullets are a
record: no edit, [D5](decisions.md#d5)).
