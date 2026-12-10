<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: unzipper-mutants (issue #125, 2026-11-26)

## Observation: the unzipper lives in `intermediate/unzipping/`, split over two files

- **Context**: #125 names `AlternatingLayerUnzipper.ts:168,172`.
- **Finding**: the file is `src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipper.ts` (221 lines), with
  `shiftNode` and `createDummyNode` in `AlternatingLayerUnzipperShift.ts` (155 lines). The ported JUnit suite is one
  directory up: `src/alg/layered/intermediate/AlternatingLayerUnzipperTest.test.ts` (12 cases). Today's `:168-175` is
  `getLayerSplitProperty` (initial value, guard, ternary), which matches 7f2's U3/U4 "minimum split" wording.
- **Impact**: the mutant table covers both files (D1); the JUnit file belongs in the kill suite.
- **Confidence**: High

## Observation: V2 is not in the unzipper at all

- **Context**: #125 "V2: the U-dead arm of `unreached.md:133`".
- **Finding**: `plans/layered-labels/unreached.md:133` (same line at the 7f2 commit `68894724` and now) is
  `InteractiveLayeredGraphVisitorLayers.ts :387 if[1]`, the skipped `!hasLayerChoice(node)` arm of `initialLayers`
  (`InteractiveLayeredGraphVisitor.java:454`); the TS line is `:394` at `9826cdd3`.
- **Impact**: V2 needs the visitor's kill suite, not the unzipper's.
- **Confidence**: High

## Observation: the JUnit port may already kill U3/U4's edits

- **Context**: reading the 12 JUnit specs for split values.
- **Finding**: `simpleThreeSplit` sets split 3 on `node2`; `mixedTwoThreeLayerSplit` sets 3 on `node1` and 2 on
  `node21`. An edit that makes the minimum default to 2 (initial value, guard, or `propertyUnset`) changes those
  layers. 7f2's T17b journal row does not say which files its kill suite ran.
- **Impact**: T1's baseline decides whether a min-split-3 row is needed at all; D4 adds rows only for survivors.
- **Confidence**: Medium (reading, not run)

## Observation: other recorders name the unzipper only to refuse it

- **Context**: looking for oracle evidence beyond the labels ref.
- **Finding**: `LayeredPlacementVectors.java:233`, `LayeredRoutingVectors.java:210`, `LayeredCompoundVectors.java:413`
  and `LayeredPipelineVectors.java:257` list `ALTERNATING_LAYER_UNZIPPER` among processors they do not record; only
  `layered-labels.json` holds unzipper rows (`full/unzipping/*`, `scenarios/AlternatingLayerUnzipper/*`, the
  `models/*/ALTERNATING_LAYER_UNZIPPER/alternating` rows, Sc15). `SplineEdgeRouter.sites.test.ts:300-310` builds
  graphs with `layerUnzipping.strategy` too.
- **Impact**: new rows go to the labels recorder; a throw-based reach run (D2) is the reliable way to list reachers.
- **Confidence**: High

## Observation: the two `sites:` literals are now inventories under R1

- **Context**: #48 halted on the second literal (#124).
- **Finding**: `src/alg/layered/LayeredLabelsVectors.test.ts:123` and `test/helpers/layered-labels-replay-rows.test.ts:96`
  both pin `sites: 44`; ruling R1 (2026-11-26) makes them inventories a mission may change with the evidence.
- **Impact**: appending rows needs no ruling; journal old → new as `ruling R1`.
- **Confidence**: High

## Observation: planning baseline at `9826cdd3`

- **Context**: Phase 8 pre-flight (load 2.2).
- **Finding**: `format:check`, `typecheck`, `complexity` clean; coverage run with the nine sweep dirs off: 1,254 files
  passed, 9 skipped; **52,008 passed, 92 skipped, 0 failed**, 158.3 s; 98.88 / 97.04 / 98.67 / 98.92.
- **Impact**: the executor's "no existing result changes" check compares against this count plus new tests.
- **Confidence**: High
