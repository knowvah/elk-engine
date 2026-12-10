<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: oracle identity in the sweep summary

One task. It adds the pure check and its tests, and wires it into the one writer and the two readers. Every existing
test is unchanged. After this batch the stale cache is refused by both readers, which T2 fixes by re-sweeping.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T1](T1-oracle-identity.md) | `sweep-oracle.ts` and tests; `sweep.ts` writes `oracle`; `parity-report.ts` and `ts-layout-compare.ts` assert it | inline | `tools/corpus/{sweep-oracle,sweep,parity-report,ts-layout-compare}.ts`, `test/corpus/sweep-oracle.test.ts` | — | [x] |
