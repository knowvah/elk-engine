<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: unzipper-mutants (issue #125, 2026-11-26)

Planning-time notes are in `unzipper-mutants-planning.md`. Journal: `plans/unzipper-mutants/decision-journal.md`. The
mutant table with verdicts, the lemma and the proofs is `plans/unzipper-mutants/mutants.md`.

## Observation: a throw finds the kill suite, and it is wider than anyone guessed

- **Context**: T1, decision D2: which test files reach `AlternatingLayerUnzipper`.
- **Finding**: with `throw new Error('ALU-REACH')` planted in `process` and `shiftNode` of a scratch copy, one full run
  (about 2 minutes, 52,100 tests) fails in seven files, every failure carrying the marker. Besides the four expected
  files it lists `src/alg/layered/DebugUtilLogged.test.ts` and `test/helpers/layered-loops-replay-rows.test.ts`. The
  mutants 7f2 most likely called U3/U4 (`getLayerSplitProperty`'s initial value, guard and `propertyUnset`) die on
  7f2's own `full/unzipping/*/split-3` rows: its check ran too few files.
- **Impact**: find a mutation kill suite by a planted throw, not by a list of file names. A positional vitest filter
  such as `src/alg/layered test` matches every file, because each name holds `test`.
- **Confidence**: High

## Observation: the unzipper's placeholders only keep an index in step

- **Context**: T1, seven survivors in `AlternatingLayerUnzipperShift.ts` that no graph told apart.
- **Finding**: every node `shiftNode` handles leaves as many nodes in the first sub-layer as the loop's index then
  steps, and at most that many in every other sub-layer (Lemma L in `mutants.md`). So a dummy placed "at
  `nodeIndex + edgeCount`" in a later sub-layer always lands at its end, and the guard
  `nodeIndex + edgeCount > size` (`AlternatingLayerUnzipper.java:234,251,278`) never decides an order there. A mutant
  that changes only a placeholder or `edgeCount` is equivalent whenever the index still steps by the number of nodes
  left. The one that breaks it is deleting `extraEdge = true` (no placeholder and no count): it needs a split into
  three, a kept node with two outgoing edges, then a moved node, then a node moved twice with an incoming edge.
- **Impact**: do not look for graphs that tell `>` from `>=` in those guards, or that show a fill placeholder's type.
  A mutation table for a bookkeeping loop needs one invariant, not a proof per mutant.
- **Confidence**: High (proof from the code; 189,044 hand-built layers and 7,000 pipeline graphs show no difference)

## Observation: two processes separate "needs a row" from "needs a proof" without a JVM

- **Context**: T1 and T2, 23 survivors of 89 mutants.
- **Finding**: (1) a scratch test that runs a file of ELK JSON graphs through `layout()` and dumps the layers right
  after `AlternatingLayerUnzipper.process`, once unmutated and once per mutant (about 11 s per mutant for 3,000 seeded
  random graphs), named a differing graph for 12 survivors and none for 11. (2) For those 11, mutated copies of the
  two modules under other file names, imported beside the original in one test, compared on every small hand-built
  layer. The oracle was then asked only for the three graphs chosen, and recorded what the port predicted.
- **Impact**: the search selects graphs; the oracle still supplies every expected value. Budget the exhaustive check:
  eleven mutated copies over 189,044 layers took 8 minutes, and a first, larger plan had to be stopped.
- **Confidence**: High

## Observation: the edge-length heuristic's equality is reachable

- **Context**: T2, mutant A19 (`>=` against `>` at `AlternatingLayerUnzipper.java:97`), which planning thought might be
  unreachable with doubles.
- **Finding**: four nodes of 30 × 90 with `spacing.edgeNodeBetweenLayers` 40 give (30 + 80) / (90 + 20) = 1.0 = 4 / 4.0
  exactly. The terms: width = widest node + max(2 · edgeNodeBetweenLayers, n · edgeEdgeBetweenLayers,
  nodeNodeBetweenLayers); height = average height + max(nodeNode, edgeNode). With default spacings and four nodes the
  width term is n · 10 = 40, so every recorded `minimize-true` layer (30 × 30 nodes) was one the heuristic skips; no
  row split a layer that asked for the heuristic until `sites/AlternatingLayerUnzipper/heuristicEdgeNode`.
- **Impact**: to make a layer with `minimizeEdgeLength` split, make its nodes tall. Two of the three width terms are
  graph-wide and exclude each other, so the heuristic needs two graphs.
- **Confidence**: High (recorded rows)

## Observation: a replay dump lists edges in another order than the recorded row

- **Context**: T3, anchored cases; two of three first drafts failed on the edge list while the rows replayed clean.
- **Finding**: `phaseDump` sorts edges by registration ordinal, imported edges by index and then new edges
  (`test/helpers/layered-phase-replay-dump.ts:259-270`); the recorder lists them in the order of the current layers
  (`tools/vectors/LayeredLabelsVectors.java:1266-1276`); `compareEdges` keys them by path
  (`layered-phase-replay-compare.ts:36-41`). The Sc15 case compares `actual.edges` as a list in the row's order and
  passes because on that row every imported edge precedes the one new edge in both orders.
- **Impact**: in an anchored case compare edges by path (the helper `edgesByPath` in
  `AlternatingLayerUnzipperSites.test.ts`), with the row's triples. An ordered comparison is right only when no new
  edge precedes an imported one in layer order.
- **Confidence**: High

## Observation: prose that states the labels ref's counts

- **Context**: T2, after the ref grew by three rows.
- **Finding**: besides the two `sites:` literals (ruling R1), `docs/architecture/alg-layered-labels.md` § 2 states the
  ref's byte size, the recorder's line count and the `sites` count, and has one results row per mission;
  `docs/conformance.md` lists each mission's appended rows in the 7f2 entry. No test reads them.
- **Impact**: a brief that appends rows to `layered-labels.json` should name both documents in its file table.
- **Confidence**: High
