<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: audit `alg.layered`

**Context.** [D3](../decisions.md#d3) (searches), [D4](../decisions.md#d4) (classes),
[sites.md § 3](../sites.md#candidates) (K1-K11, K15, K21). Change no code.

## Steps

1. Run searches 1-4 over the bundle's Java and search 5 over the port. Compare the counts with planning: 135 type lines, 6 boxed
   array lines; explain a difference.
2. Write `unboxing-collections.md`: the counts, then one row per value that is unboxed: Java `file:line`, port file and
   method, class, reason. Lines of one construct may share a row (all reads of `y`). Declarations that unbox nothing go into one
   closing list per file.
3. Give K1, K2 and K3 the most care: they are lookups with no guard. For each, name the code that puts the entry and show
   that it covers every reader, or build the smallest state that does not. A state that looks reachable is run on the
   JVM first, by a layout if one can make it, otherwise by public calls (D4 b).
4. Check D5 against every caller of `BKAlignedLayout`.

## Acceptance

- Given the five searches, then every hit of `alg.layered` is in a row or a closing list, with a class and a cited reason.
- Given a `diverges` row, then it names the JVM run: class, message, frame, and what the port does today.

**Quality bar:** a reason cites a line, not a belief. **Observability:** N/A, no code. **Rollback:** N/A, no code.
