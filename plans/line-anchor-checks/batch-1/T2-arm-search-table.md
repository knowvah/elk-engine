<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: `tools/arm-search/arms.json` and the audit

**Context.** [D3](../decisions.md#d3), [D4](../decisions.md#d4), [D6](../decisions.md#d6).

**Read.** `tools/arm-search/arm-counts.mjs`; `tools/arm-search/README.md:9-14`;
`src/alg/layered/p3order/ForsterConstraintResolver.ts:329-350`; `test/architecture/java-tests-bundles.fitness.test.ts` for
the local form of a fitness test. **Interface input:** `missingArms` from [T1](T1-compound-arm-table.md).

## Steps

1. **Red.** `test/architecture/arm-search-arms.fitness.test.ts`: every entry of `arms.json` (an object of groups, each a
   list of `{ n, file, line, arm }`) names an arm that exists. Also assert that the list is not empty. It must fail with
   exactly `ForsterConstraintResolver.ts:323 if[0]`.
2. **Green.** Arm 24: `323 → 340`, not 339 (D3). Correct its three other citations (D6).
3. Run `nice -n 10 bash tools/arm-search/coverage.sh` with the nine sweep variables set (about 45 s). Expected: exit 0,
   "untaken: 25, not found: 0".
4. `tools/arm-search/README.md` § The arms: one sentence that names the test and the steps for a moved arm.
5. **Audit.** Repeat D4's two searches. Journal any place that is not in D4's table, with its check or its reason.

## Acceptance

- Given the uncorrected file, when the new test runs, then it fails and names only arm 24.
- Given the corrected file, when `coverage.sh` runs, then it finds all 25 arms, and arm 24 has count 0.
- Given D4's searches on the result, then every table that cites `src/` lines as data has a check or a recorded reason.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run test/architecture`. **Observability:** N/A, no new observable
operations. **Rollback:** Reversible.
