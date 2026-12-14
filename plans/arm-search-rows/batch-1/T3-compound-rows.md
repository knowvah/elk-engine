<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the four compound rows

## Context

Four rows show arms 1-6 of #59, the north/south routing strategies. [D1](../decisions.md#d1) and [D2](../decisions.md#d2) apply.

## Task

1. Add `SITE_19`…`SITE_22` and their four `run` entries from the withheld patch (its second file) to `LayeredCompoundVectorsSiteRows.java`, at the end of
   `SITE_ROWS`, byte for byte.
2. Describe the four rows in the "Group sites" part of the header of `LayeredCompoundVectors.java`.
3. Record cold into scratch with `packages/elk-engine/tools/vectors/layered-compound-vectors.sh`, compare as in T1, and copy the file over the ref.
4. See `LayeredCompoundTwins.test.ts` fail on its list only. Add the four ids to `DIFFERING_ROWS['post crossHierarchyMap.keySet() (:89)']` between
   `sites/JsonDebugUtil/loggedCompound` and the comment of #60, with a comment that says why they differ (a north/south port that several original
   edges share) and names #156.
5. Append the four rows of the withheld patch to `test/helpers/layered-compound-site-arms.json`. Their lines (38, 58, 78) are still right.

## Write-set

`LayeredCompoundVectorsSiteRows.java`, `LayeredCompoundVectors.java` (comments), `layered-compound.json`, `LayeredCompoundTwins.test.ts`,
`layered-compound-site-arms.json`, the journal.

## Read-set

`record-rows.patch:58-89`, `:165-211`, `:296-309`; `LayeredCompoundVectors.java:195-262`; `LayeredCompoundTwins.test.ts:125-160`, `:265-310`.

## Interface output

Four compound row ids: `sites/HierarchicalPortOrthogonalEdgeRouter/{splitSegment,straightEdge}/{north,south}`, used by T4.

## Acceptance criteria

- Given the new ref, when its rows are compared with the base by id, then 557 are byte-identical and in their order, and the four new rows stand
  between `sites/HierarchicalNodeResizingProcessor/fixedGraphSize` and the row that followed it.
- Given each new row, when the vectors, sites and twins suites replay it, then the Java order equals the oracle, the reversed order differs, and
  the exported layout of both runs is identical.
- Given `git diff` of the twins test and the arm table, then no existing id or entry changed.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/layered packages/elk-engine/test/helpers` is green.
- Commit: `test(layered): record the four north/south rows of the arm search`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
