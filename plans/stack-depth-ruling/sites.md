<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: sites

Planning inventory at `803cccb0`. Paths are under `packages/elk-engine/src/`. Push lines are a guide only. T1 confirms
each row against the pinned Java, by method, and records the Java line; the owning track fills `Count`, `Test` and
`Outcome`. Outcomes: `checked` (call added, its test green), `out` (D2, with the reason), `stop-3` (the oracle completes),
`stop-4` (the call needs more than D3 allows).

## In scope (planning list)

| #   | Track | Site (Java method)                                                                 | Port file                                                     | Pushes at planning           | Count                                                     | Test                                                                                             | Outcome |
| --- | ----- | ---------------------------------------------------------------------------------- | ------------------------------------------------------------- | ---------------------------- | --------------------------------------------------------- | ------------------------------------------------------------------------------------------------ | ------- |
| 1   | T2    | `DepthFirstCycleBreaker.dfs`                                                       | `alg/layered/p1cycles/DepthFirstCycleBreaker.ts`              | 106, 163, 166                | `frames.length`, root and child push                      | `DepthFirstCycleBreaker.stack-depth.test.ts`, path                                               | checked |
| 2   | T2    | `DFSNodeOrderCycleBreaker.dfs`                                                     | `alg/layered/p1cycles/DFSNodeOrderCycleBreaker.ts`            | 125, 183, 186                | `frames.length`, root and child push                      | `DFSNodeOrderCycleBreaker.stack-depth.test.ts`, path                                             | checked |
| 3   | T2    | `InteractiveCycleBreaker.findCycles`                                               | `alg/layered/p1cycles/InteractiveCycleBreaker.ts`             | 100, 130, 133                | `frames.length`, root and child push                      | `InteractiveCycleBreaker.stack-depth.test.ts`, path                                              | checked |
| 4   | T2    | `CoffmanGrahamLayerer.dfs`                                                         | `alg/layered/p2layers/CoffmanGrahamLayerer.ts`                | 216, 229, 256, 335           | `stack.length`, root and child push                       | `CoffmanGrahamLayerer.stack-depth.test.ts`, path (`dfs` direct)                                  | checked |
| 5   | T2    | `LongestPathLayerer.visit`                                                         | `alg/layered/p2layers/LongestPathLayerer.ts`                  | 126                          | `stack.length`, root and child push                       | `LongestPathLayerer.stack-depth.test.ts`, path                                                   | checked |
| 6   | T2    | `LongestPathSourceLayerer.visit`                                                   | `alg/layered/p2layers/LongestPathSourceLayerer.ts`            | 126, 172                     | `stack.length`, root and child push                       | `LongestPathSourceLayerer.stack-depth.test.ts`, reversed path                                    | checked |
| 7   | T2    | `NetworkSimplexLayerer.connectedComponentsDFS`                                     | `alg/layered/p2layers/NetworkSimplexLayerer.ts`               | 126, 152, 162, 330           | `stack.length`, root and child push                       | `NetworkSimplexLayerer.stack-depth.test.ts`, path (`connectedComponents`)                        | checked |
| 8   | T3    | `NodePromotion` promotion cascade                                                  | `alg/layered/intermediate/NodePromotionHeuristic.ts`          | 130, 183, 184, 239, 251      | `stack.length`, root and child push                       | `NodePromotion.stack-depth.test.ts`, chain                                                       | checked |
| 9   | T3    | `HighDegreeNodeLayeringProcessor.isTreeRoot`                                       | `alg/layered/intermediate/HighDegreeNodeLayeringProcessor.ts` | 112, 159, 216, 244, 301, 413 | `stack.length` after the frame push (a leaf pushes none)  | `HighDegreeNodeLayeringProcessor.stack-depth.test.ts`, path                                      | checked |
| 10  | T3    | `HighDegreeNodeLayeringProcessor.moveTree`                                         | same file                                                     | (as above)                   | `depth + 1` at the pop (the stack holds pending children) | same file, path (`moveTree` direct)                                                              | checked |
| 11  | T3    | `Tarjan.stronglyConnected`                                                         | `alg/layered/graph/Tarjan.ts`                                 | 65, 75, 132                  | `frames.length`, root and child push                      | `Tarjan.stack-depth.test.ts`, path                                                               | checked |
| 12  | T3    | `ComponentsProcessor.dfs` (layered)                                                | `alg/layered/components/ComponentsProcessor.ts`               | 152, 156, 190, 207           | `stack.length`, root and child push                       | `ComponentsProcessor.stack-depth.test.ts`, path                                                  | checked |
| 13  | T3    | `HyperedgeDummyMerger.dfs`                                                         | `alg/layered/intermediate/HyperedgeDummyMerger.ts`            | 219, 247                     | `stack.length` in `enter` (root and child)                | `HyperedgeDummyMerger.stack-depth.test.ts`, port chain                                           | checked |
| 14  | T3    | `InteractiveLayeredGraphVisitor.shiftOtherNodes`                                   | `alg/layered/InteractiveLayeredGraphVisitorLayers.ts`         | (find the frame push)        | `stack.length`, root and child push                       | `InteractiveLayeredGraphVisitor.stack-depth.test.ts`, one self-loop node, empty layers (stop 10) | checked |
| 15  | T4    | `BarycenterHeuristic.calculateBarycenter`                                          | `alg/layered/p3order/BarycenterHeuristic.ts` (500 lines, D9)  | 291                          | `stack.length` after the push in `enterBarycenter`        | `BarycenterHeuristic.stack-depth.test.ts`, in-layer chain                                        | checked |
| 16  | T4    | `BKCompactor.placeBlock`                                                           | `alg/layered/p4nodes/bk/BKCompactor.ts` (494 lines, D9)       | 191, 207, 446, 473           | `stack.length`, root and child push                       | `BKCompactor.stack-depth.test.ts`, chain of waiting blocks                                       | checked |
| 17  | T4    | `LinearSegmentsNodePlacer` N6 tail-call loop (`LinearSegmentsNodePlacer.java:466`) | `alg/layered/p4nodes/LinearSegmentsNodePlacerCreation.ts`     | loop, no stack               | `++activations` per loop iteration                        | `LinearSegmentsNodePlacerCreation.stack-depth.test.ts`, long edge                                | checked |
| 18  | T4    | `HyperEdgeSegment.addPortPositions`                                                | `alg/layered/p5edges/orthogonal/HyperEdgeSegment.ts`          | 104, 112                     | `pending.length`, root and child push                     | `HyperEdgeSegment.stack-depth.test.ts`, port chain                                               | checked |
| 18a | T4    | `NetworkSimplexPlacer.follow` N6 tail-call loop (`NetworkSimplexPlacer.java:1248`) | `alg/layered/p4nodes/NetworkSimplexPlacerPaths.ts`            | loop, no stack               | `++activations` per loop iteration                        | `NetworkSimplexPlacerPaths.stack-depth.test.ts`, long edge                                       | checked |
| 19  | T5    | `NetworkSimplex.tightTreeDFS`                                                      | `alg/common/networksimplex/NetworkSimplexTree.ts`             | 95                           | `stack.length`, root and child push                       | `NetworkSimplexTree.stack-depth.test.ts`, path                                                   | checked |
| 20  | T5    | `NetworkSimplex.postorderTraversal`                                                | same file                                                     | 155                          | `stack.length`, root and child push                       | same file, path                                                                                  | checked |
| 21  | T5    | `DepthFirstCompaction.compactTree`                                                 | `alg/common/spore/DepthFirstCompaction.ts`                    | 79                           | `stack.length`, root and child push                       | `DepthFirstCompaction.stack-depth.test.ts`, tree path                                            | checked |
| 22  | T5    | `GrowTreePhase.growAt`                                                             | `alg/spore/p3execution/GrowTreePhase.ts`                      | 81                           | `stack.length`, root and child push                       | `GrowTreePhase.stack-depth.test.ts`, tree path                                                   | checked |

Not every push listed is a frame push: some files push to result lists. The track decides from the code and the Java.

## Out of scope (D2)

| Site                                                                                          | Reason                                                                     |
| --------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------- |
| `NetworkSimplexSubtrees.ts` (`removeSubtrees`)                                                | iterative in the Java (`subtreeNodesStack`, `NetworkSimplex.java:330-377`) |
| `NetworkSimplexPlacerStraightEdges.ts`                                                        | iterative in the Java (`Stack<Path>`, `NetworkSimplexPlacer.java:1088`)    |
| `CompoundGraphPreprocessorSections.ts` (`transformHierarchyEdges`)                            | kept recursive (hierarchy depth); V8 throws `RangeError` itself            |
| `LayerConstraintPreprocessor.hide`                                                            | not recursive in the Java                                                  |
| `BasicCycleBreakerTest.test.ts`'s `dfs`                                                       | test code                                                                  |
| Every file that already calls `checkStackDepth` (29 outside `src/java`, 93 calls at planning) | done by #67, #70, #76, #166                                                |

## Scan

T1 runs these from `packages/elk-engine/` and journals the output and the classification of every new hit:

```sh
grep -rlE --include=*.ts --exclude=*.test.ts \
  'verbatim recursive|recursive (twin|reference)|explicit[- ]stack|tail call|needs no stack|N6' src | xargs grep -L checkStackDepth
grep -rlE --include=*.test.ts 'verbatim recursive|recursive (twin|reference)|recursiveTwin|verbatim twin' src \
  | sed -E 's/\.(explicit-stack\.|sites\.|walks\.explicit-stack\.|bent\.explicit-stack\.)?test\.ts$/.ts/' | sort -u \
  | while read f; do [ -f "$f" ] && ! grep -q checkStackDepth "$f" && echo "$f"; done
```

At planning the two commands gave the rows above plus `NodePromotion.ts`, `InteractiveLayeredGraphVisitor.ts` and
`LinearSegmentsNodePlacer.ts` / `NetworkSimplexPlacer.ts` (facades whose loops live in the sibling files listed), and
the D2 rows. The second found row 18a, which the first planning pass missed. A twin test names its subject class, not
always the file that holds the loop: follow the import. `DepthFirstCompaction.ts` and `GrowTreePhase.ts` do not show up
(they already call the check at other sites); rows 21 and 22 are found by reading `alg-packing.md` § 3.4.

A hit outside `alg/layered`, `alg/common` and `alg/spore` goes to the orchestrator: it adds the row to T5 if it is
one file that no track writes, and otherwise to a `follow-up` issue.

## T1 confirmation (Java at the pin `8bca22f4`; D5 probe)

Probe ids are the journal's (T1 `probe` row); "bound" is the MEDIUM frame bound of the T1 `bound` row.

| #   | Java method / self-call                                          | D5 evidence at 100,002                    |
| --- | ---------------------------------------------------------------- | ----------------------------------------- |
| 1   | `DepthFirstCycleBreaker.java:133` / `:155`                       | P2, `StackOverflowError` in `dfs:155`     |
| 2   | `DFSNodeOrderCycleBreaker.java:146` / `:205`                     | P3, `dfs:205`                             |
| 3   | `InteractiveCycleBreaker.java:107` / `:119`                      | P4, `findCycles:119`                      |
| 4   | `CoffmanGrahamLayerer.java:279` / `:291`                         | P7, `dfs:291`                             |
| 5   | `LongestPathLayerer.java:99` / `:112`                            | P5, `visit:112`                           |
| 6   | `LongestPathSourceLayerer.java:102` / `:115`                     | P6r (reversed path), `visit:115`          |
| 7   | `NetworkSimplexLayerer.java:153` / `:165`                        | P1, P3b, `connectedComponentsDFS:165`     |
| 8   | `NodePromotion.java:629` `promoteNode` / `:677`                  | P12, `promoteNode:677`                    |
| 9   | `HighDegreeNodeLayeringProcessor.java:330` `isTreeRoot` / `:355` | P13b, `isTreeRoot:355`                    |
| 10  | same file `:252` `moveTree` / `:263`                             | bound (behind row 9)                      |
| 11  | `Tarjan.java:56` / `:76`                                         | P8, `stronglyConnected:76`                |
| 12  | `ComponentsProcessor.java:185` / `:212`                          | P0, `dfs:212`                             |
| 13  | `HyperedgeDummyMerger.java:238` / `:243`, `:250`                 | P17, P18, `dfs:243`/`:250`                |
| 14  | `InteractiveLayeredGraphVisitor.java:363` / `:415`, `:416`       | bound (no caller in the engine)           |
| 15  | `BarycenterHeuristic.java:218` / `:243`, `:264`                  | bound                                     |
| 16  | `BKCompactor.java:167` / `:208`                                  | bound (P11, P15, P16 complete at depth 1) |
| 17  | `LinearSegmentsNodePlacer.java:466` `fillSegment` / `:498`       | P9, `fillSegment:498`                     |
| 18  | `HyperEdgeSegment.java:123` / `:141`                             | bound (behind row 13, P18)                |
| 18a | `NetworkSimplexPlacer.java:1248` `follow` / `:1265`              | P10, `follow:1265`                        |
| 19  | `NetworkSimplex.java:520` `tightTreeDFS` / `:530`, `:537`        | bound (behind P1, P10, P14)               |
| 20  | `NetworkSimplex.java:586` `postorderTraversal` / `:591`          | bound                                     |
| 21  | `DepthFirstCompaction.java:68` `compactTree` / `:70` (`forEach`) | bound (#76 limits)                        |
| 22  | `GrowTreePhase.java:68` `growAt` / `:86`                         | bound (#76 limits)                        |

No row is iterative in the Java, no probe completed at a depth it reached (no `stop-3`), and the scan found no new row.
`NGraph.dfs` (`NGraph.java:132`, P14) is a further recursion the port keeps verbatim: `out` under D2.
