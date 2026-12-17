<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: convert the sites, each with an oracle row first

Two tasks, both after T1, with disjoint write-sets. Run them one after the other inline (the README's execution model):
each records a ref through the shared oracle and is short.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T2](T2-polyomino-successors.md) | `successors` section in `alg-common.json`; replay; three `Successor*` call `Int32.abs` | inline | `tools/vectors/AlgCommonVectors.java`, `test/golden/refs/java/alg-common.json`, `src/alg/common/polyomino/SuccessorVectors.test.ts`, `src/alg/common/polyomino/Successor{MaxNormWindingInMathPosSense,LineByLine,Jitter}.ts` | T1 | [x] |
| [T3](T3-wrapping-and-placer.md) | Loops site `BreakingPointInserter/absMinValueCut`; `absDiff` and `length` call `Int32.abs` | inline | `tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsSites.java`, `test/golden/refs/java/layered-loops.json`, `src/alg/layered/intermediate/wrapping/BreakingPointInserter.ts`, `src/alg/layered/p4nodes/NetworkSimplexPlacerStraightEdges.ts` | T1 | [x] |
