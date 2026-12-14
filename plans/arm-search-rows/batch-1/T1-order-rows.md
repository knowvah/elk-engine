<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the six order rows

## Context

Six rows show arms 7-11, 13-17 and 24 of #59. [D1](../decisions.md#d1), [D2](../decisions.md#d2) and [D3](../decisions.md#d3) apply. The expected
values come from the oracle through the recorder; the assertions that replay them exist already.

## Task

1. Create `LayeredOrderVectorsArmSearch.java` with the six graphs, `armPlanPrefix` and `armSearchScenarios` of the withheld patch (its first hunk),
   copied byte for byte. Give it the header form of its siblings.
2. `LayeredOrderVectorsSweep` extends the new class and calls `armSearchScenarios()` right after `scenarioSpecs(specs)`.
3. Correct the comments that count or list the helpers ("Helper k of 5", the chain in `LayeredOrderVectors.java:13-14`), and add the six rows to the
   row description of that header. `:29-30` there says rows are ordered by group; the two new `scenarios` rows come after the `sites` rows, so say so.
4. Record cold into scratch: `ELK_VECTORS_CACHE=off packages/elk-engine/tools/vectors/layered-order-vectors.sh <scratch>` (about 15 s; `uptime` first,
   `nice -n 10`). Compare with the base ref by row id and with the predicted size and hash. Then copy the file over the ref.
5. Run the two tests and see them fail on their lists only. Add the ids, at the end of each list, with a comment that names #59 and #156:
   - `SortByInputModelProcessor.test.ts`, `ROW_NAMES`: `scenarios/ModelOrderPortComparator/noModelOrderPorts`,
     `sites/ModelOrderNodeComparator/sourceThenTargetFeedback`, `sites/ModelOrderNodeComparator/targetFeedbackPair`,
     `sites/ModelOrderPortComparator/westLongEdgeSources`, `sites/ModelOrderPortComparator/edgesWithoutModelOrder`
   - `LayerSweepCrossingMinimizer.test.ts`, `LAYER_SWEEP_ROWS`: `scenarios/ForsterConstraintResolver/equalFloatBarycenter`

## Write-set

The order recorder files, `layered-order.json`, `SortByInputModelProcessor.test.ts`, `LayerSweepCrossingMinimizer.test.ts`, the journal.

## Read-set

`record-rows.patch:1-56`, `:270-295`; `LayeredOrderVectors/LayeredOrderVectorsScenarios.java:1-12`, `:142-230`, `:655-664`;
`LayeredOrderVectorsSweep.java:1-30`, `:375-395`; `LayeredOrderVectors.java:8-30`, `:127-153`.

## Interface output

Six order row ids (above), used by T4's table.

## Acceptance criteria

- Given the new ref, when its rows are compared with the base by id, then 820 are byte-identical and in their order, and six follow them.
- Given the header, then `rowCounts` is `{models 669, scenarios 91, sites 66}` and nothing else in it changed.
- Given each new row, when `LayeredOrderVectors.test.ts` and `LayeredPipelineReplay.test.ts` replay it, then it equals the oracle at the AD-4 bar.
- Given `git diff` of the two list tests, then it only adds lines.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/layered packages/elk-engine/test/architecture` is green.
- Commit: `test(layered): record the six order rows of the arm search`.
- Journal: size, hash, row comparison, and whether they equal the prediction.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
