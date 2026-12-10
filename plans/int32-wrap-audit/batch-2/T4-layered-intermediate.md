<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: group C, alg.layered intermediate processors

**Owner:** subagent. **Budget:** 60 min. **Decisions:** [D2](../decisions.md#d2), [D3](../decisions.md#d3),
[D4](../decisions.md#d4). **Rules:** [common.md](common.md) (part of this prompt).

## Input

`$TMPDIR/i122/C.tsv` (absolute path given by the orchestrator) and `java-to-ts.tsv`.

## Write-set

- Tables: `sites/alg.layered-intermediate.md` (also one row citing `plans/linkedlist-int32-cleanup/int32-sites.md` for `intermediate/greedyswitch/`)
- Source: `src/alg/layered/intermediate/**` except `intermediate/greedyswitch/`, the files that hold a converted row and their colocated `*.test.ts`

## Group notes

- About 373 rows across the intermediate processors (self-loops, wrapping, preserve-order, labels, splines,
  compaction, north-south ports, hierarchical port handling).
- Model-order arithmetic (`offset * groupId + modelOrder`, `Integer.MAX_VALUE - x`) is unbounded by design: the
  `CMGroupModelOrderCalculator.ts:41-44` precedent is already `Int32`. Treat every model-order and group-id
  expression the same way.
- `intermediate/wrapping/SingleEdgeGraphWrapper.java:134` is `cut++` on a boxed `Integer` (the one boxed row).
- Self-loop code (`loops/`) does port-index and slot arithmetic; a slot index bounded by one list size is `kept`.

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
