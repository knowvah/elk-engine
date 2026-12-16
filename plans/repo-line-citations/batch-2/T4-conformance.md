<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: `docs/conformance.md` and one `translation-rules.md` site

**Context.** [D1](../decisions.md#d1), [D3](../decisions.md#d3). The Math call-site table (`{#math-call-sites}`, lines
272-362) stays as it is: `math-call-sites.fitness.test.ts` checks its lines. `conformance.md` is included by the
`docs-site/conformance.md` wrapper without a range and has no locale page.

**Read.** Each site's paragraph; the cited TypeScript.

**Write.** `docs/conformance.md`, `docs/translation-rules.md` (the one site; T6 edits § Conventions later).

## Sites

| File | Line | Cites | State |
| ---- | ---- | ----- | ----- |
| `conformance.md` | 852 | `RecursiveGraphLayoutEngine.ts:140-144` | right |
| `conformance.md` | 859 | `ElkUtilSizing.ts:98-119,193` | right |
| `conformance.md` | 1511 | `HyperEdgeSegmentSplitter.ts:220`, bare `:400`, `:406` | stale (`:221`, `:403`, `:409`) |
| `conformance.md` | 1897-1899 | the two routing strategies, bare `:38`, `:78`, `:58` | right |
| `conformance.md` | 1901 | `ModelOrderPortComparator.ts:148` | right |
| `conformance.md` | 1906-1908 | `ModelOrderPortComparatorIncoming.ts:157`, `…Outgoing.ts:109`, `ForsterConstraintResolver.ts:340` | right |
| `conformance.md` | 1912 and the bare list near it | `ModelOrderNodeComparatorHelperDummies.ts:178`, bare `:120`, `:172`, `:175`, `:178` | right |
| `conformance.md` | 1916 | `AbstractBarycenterPortDistributor.ts:272` | right |
| `conformance.md` | 1918 | `ModelOrderBarycenterHeuristic.ts` bare `:79`, `:181`, `:186`, `:191`, `:196` | right |
| `conformance.md` | 1921 | `ForsterConstraintResolverConstraintGroup.ts:115` | right |
| `conformance.md` | 2001 | `test/melk/model-algorithms.test.ts:121-123` | right |
| `conformance.md` | 2534 | `CompactionPlacement.ts:55` | right |
| `conformance.md` | 2566 | `ToAspectratioNodeExpander.ts:26` | right |
| `translation-rules.md` | 722 | `src/xtext/util/JavaStringConverter.ts:96` | right |

The arm sites (`:178 if[1]`, `:340 if[0]`) are entries of `test/helpers/layered-order-search-arms.json` or
`tools/arm-search/arms.json`: name the method and arm and, where it helps, the table key (`scenarios/…`, `n`), so a
reader can still find the checked line.

## Acceptance

- Given T4's files, when the fitness test runs, then neither is listed, and `math-call-sites.fitness.test.ts` passes
  unchanged.
- Given line 1511, when read, then it names the three splitter arms by method and condition.

**Quality bar.** `npm run format:check`. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
