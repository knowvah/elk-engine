<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: group D, the rest of alg.layered

**Owner:** subagent. **Budget:** 60 min. **Decisions:** [D2](../decisions.md#d2), [D3](../decisions.md#d3),
[D4](../decisions.md#d4). **Rules:** [common.md](common.md) (part of this prompt).

## Input

`$TMPDIR/i122/D.tsv` (absolute path given by the orchestrator) and `java-to-ts.tsv`.

## Write-set

- Tables: `sites/alg.layered-other.md` (also one row citing `plans/linkedlist-int32-cleanup/int32-sites.md` for `p3order/`)
- Source: `src/alg/layered/**` except `intermediate/` and `p3order/`, the files that hold a converted row and their colocated `*.test.ts`

## Group notes

- About 475 rows: `p5edges` 143, `p4nodes` 87, the root package 86 (`ElkLayered`, `GraphConfigurator`, the debug
  utilities), `p1cycles` 58, `p2layers` 42, `graph` 26, `compound` 18, `compaction` 8, `components` 7.
- `p1cycles/BFSNodeOrderCycleBreaker.ts:215-227` is the nested-`Int32` precedent; the other model-order cycle
  breakers share its arithmetic.
- `p2layers` (network simplex, min-width, stretch-width) and `p4nodes` (Brandes-Köpf, network simplex placer) hold
  `int` layer indices, widths and flows; a flow, cut value or weight sum is unbounded, a layer index is not.
- `p5edges/orthogonal` and `splines` have `int` routing-slot and dependency-weight arithmetic.

## Acceptance criteria

- Given the group's TSV, when its rows are matched to the tables, then every row is in exactly one table row with
  one D2 verdict, and each table's header count equals its bundle's TSV count.
- Given a converted row, when its TS statement is read beside the Java, then the `Int32` nesting follows the Java's
  evaluation order and grouping, and only `int` subexpressions are wrapped.
- Given a converted function with a pure seam, when its new case is run against the bare form, then it fails with the
  JLS-predicted unwrapped value (red line recorded), and passes after the conversion.
- Given the hand-back, when `npm run typecheck` and `npx vitest run` over every touched directory run, then both are
  green and no existing case changed.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: each group lands as one commit (T6) that can be reverted alone.
