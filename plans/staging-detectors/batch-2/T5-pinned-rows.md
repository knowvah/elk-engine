<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: the empty pin maps

**Context.** [D1](../decisions.md#d1). `PINNED_PIPELINE_ROWS` and `PINNED_PHASE_ROWS` held the rows that threw a later
mission's message. Both have been empty since 7g, so each test's "pinned" arm is unreachable.

**Read and write.** `test/helpers/layered-pipeline-pinned-rows.ts` (delete); `src/alg/layered/LayeredPipelineVectors.test.ts:1-15,
99-130`; `LayeredPipelineReplay.test.ts:1-12, 140-160`; `LayeredLoopsVectors.test.ts:1-25, 69-75, 86-109`;
`docs/conformance.md:1535-1536, 1694-1695`; `docs/architecture/alg-layered-pipeline.md:78-84`;
`docs/architecture/alg-layered-loops.md:255-258`. `docs/architecture/alg-layered-labels.md:83` is dated history: leave it.

## Steps

1. Replace each branch on `pinned` by its replay arm. Remove the count tests, the import of `UnsupportedOperationException`
   where it is unused, and the helper file.
2. Docs: say that the pins of 7f are gone since 7g and that every row replays. Name no deleted file or constant as present.

## Acceptance

- Given `git grep -n 'PINNED_PIPELINE_ROWS\|PINNED_PHASE_ROWS\|layered-pipeline-pinned-rows' -- packages docs`, then the only
  hits are dated history.
- Given the three files, then every replay title of the base still runs.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
