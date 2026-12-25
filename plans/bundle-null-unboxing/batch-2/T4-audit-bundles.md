<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: audit the other bundles

**Context.** As T3, for the other 17 bundles of [sites.md § 2](../sites.md#counts), the five with no line included: K12-K14 and
K16-K20, and K15 for `alg.common`. `plans/layered-null-unboxing/unboxing-audit-bundles.md` has their property reads; cite it and do
not repeat it. `alg.graphviz.layouter` was ported after that audit, so run its three property searches there too (null
defaults, boxed declarations, `getProperty(…)!`).

## Steps

1. Searches 1-4 per bundle, `.xtend` included, then search 5. Append one section per bundle that has a hit.
2. K14: decide whether an edge can miss its weight. If it can, the class of the exception is the row's divergence
   (`TypeError` in the port, elkgraph-model D10).
3. Hits of search 5 in `xtext/` and `java/` are shims, not ported ELK: one line each on why they are out.
4. Close the file with the total per class.

## Acceptance

- Given the searches, then every in-scope bundle has a section or a "no hit" line.
- Given the whole file, then nothing in it is "not searched".

**Quality bar:** as T3. **Observability:** N/A, no code. **Rollback:** N/A, no code.
