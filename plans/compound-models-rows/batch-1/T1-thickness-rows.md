<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the six thickness rows

## Context

`CompoundGraphPreprocessor.java:792-794` gives a merged dummy edge the larger thickness of its original edges. The postprocessor removes the dummy edge,
so only the stops before it show the value. [D1](../decisions.md#d1), [D2](../decisions.md#d2) and [D3](../decisions.md#d3) apply.

## Task

1. From `plans/compound-mutant-rows/withheld/models-rows.patch` take `EVIDENCE_MODEL_0`, `EVIDENCE_MODEL_ROWS` with its first row only, `EVIDENCE_MODEL` and
   `evidenceModelSpecs` into `LayeredCompoundVectorsFamilies.java`, between `modelSpecs` and the comment "Group scenarios". Copy the graph byte for byte.
   The patch does not apply as it is: the recorder was split and moved.
2. Call `evidenceModelSpecs(specs)` right after `modelSpecs(specs, files)` in `buildAll` (`LayeredCompoundVectorsSites.java:299`).
3. Describe the run in the "Group models" part of the header of `LayeredCompoundVectors.java` (after "the stops of one run share them"): the patch's text for
   `thickness`, without the two resizer runs.
4. Record cold (`ELK_VECTORS_CACHE=off`, `nice -n 10`) into scratch with `tools/vectors/layered-compound-vectors.sh`. Compare with the committed ref by row id, and
   with the predicted SHA-256 ([decisions.md](../decisions.md#measured-at-planning), item 2). Copy the file over the ref.
5. See the two inventories fail, and nothing else. Then change them as [D2](../decisions.md#d2) says, with a comment at the twins id that gives the reason (two original
   edges share `xp`) and names #165.
6. In a scratch copy or by a temporary edit that you revert, set `Math.min` for `Math.max` at `CompoundGraphPreprocessorDummies.ts:171` and run
   `LayeredCompoundVectors.test.ts`. Journal the rows that fail.

## Write-set

The two recorder helpers, `LayeredCompoundVectors.java` (comment), `layered-compound.json`, `CompoundGraphPreprocessorSections.test.ts`,
`LayeredCompoundTwins.test.ts`, the journal.

## Read-set

`models-rows.patch`; `LayeredCompoundVectors.java:103-167`; `LayeredCompoundVectorsFamilies.java:261-302`; `LayeredCompoundVectorsSites.java:285-303`;
`CompoundGraphPreprocessorSections.test.ts:110-125`; `LayeredCompoundTwins.test.ts:125-170`.

## Interface output

Six row ids, `models/evidence/{0-root-CompoundGraphPreprocessor, 1-root-LayerSweepCrossingMinimizer, 2-root/c/d-HierarchicalNodeResizingProcessor,
3-root/c-HierarchicalNodeResizingProcessor, 4-root-HierarchicalNodeResizingProcessor, 5-root-CompoundGraphPostprocessor}/thickness`, and the new size, used by T2.

## Acceptance criteria

- Given the new ref, when its rows are compared with the base by id, then 561 are byte-identical and in their order, the six new rows stand between the
  ptolemy `models` rows and `scenarios/CompoundGraphPreprocessor/parent-to-child/RIGHT`, and `rowCounts` is the only other changed line.
- Given the rows of stops 0 to 4, then `g1/e0` and `g2/e0` have `org.eclipse.elk.edge.thickness` 3.0.
- Given the mutant of step 6, then those five rows fail.
- Given `git diff` of the two tests, then no existing id changed and the only other changes are 10 → 11 (title and count).
- Given `layered-compound-replay-ref.test.ts`, then it is unchanged and green.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/layered packages/elk-engine/test/helpers packages/elk-engine/test/architecture packages/elk-engine/test/vectors` is green.
- Commit: `test(layered): record the thickness stops of the compound ref`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
