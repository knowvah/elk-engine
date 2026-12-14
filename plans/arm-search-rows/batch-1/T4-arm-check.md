<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: prove the arms row by row

## Context

A row is only evidence for an arm if its own replay takes the arm. [D4](../decisions.md#d4) and [D6](../decisions.md#d6) apply.

## Task

1. Save the output of `node tools/vectors/compound-site-arms.mjs` (no arguments, from `packages/elk-engine`) before changing the tool.
2. Create `test/helpers/layered-order-search-arms.json` from the withheld patch with the two lines corrected (109 and 340).
3. Add to `LayeredOrderVectors.test.ts` the structural tests of that table, in the form of `LayeredCompoundSites.test.ts:57-70`: every id is a step row of
   the ref, the arm forms are known, and `missingArms` is empty with `movedArmHelp` as the message. Break one line number on purpose and see the test fail, then restore it.
   The existing tests and their titles do not change.
4. Port the three flags to `compound-site-arms.mjs` (the hunk still applies).
5. Run the check on the four compound ids, and on the order table:

   ```sh
   node tools/vectors/compound-site-arms.mjs --table test/helpers/layered-order-search-arms.json \
     --test src/alg/layered/LayeredOrderVectors.test.ts --title ': replays the recorded result$'
   ```

6. Run `bash tools/arm-search/coverage.sh`: 17 of the 25 arms have a count above 0, the eight proven dead have 0.

## Write-set

`tools/vectors/compound-site-arms.mjs`, `test/helpers/layered-order-search-arms.json`, `LayeredOrderVectors.test.ts`, the journal.

## Read-set

`record-rows.patch:90-164`, `:212-269`, `:310-381`; `test/helpers/source-arms.ts:14-60`, `:170-250`; `LayeredCompoundSites.test.ts:25-75`;
`tools/arm-search/arms.json`.

## Interface input

The ten row ids of T1 and T3.

## Acceptance criteria

- Given the ten rows, when the tool replays each alone, then it prints `every named arm is taken` and exits 0.
- Given no flags, when the tool runs over the compound table, then the lines of the earlier rows equal the saved output.
- Given a flag without a value, then the tool says so and exits 2.
- Given a table line moved by one, when the structural test runs, then it fails and names the entry.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/layered/LayeredOrderVectors.test.ts packages/elk-engine/test/architecture` is green.
- Commit: `test(layered): check the arms of the arm search rows`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
