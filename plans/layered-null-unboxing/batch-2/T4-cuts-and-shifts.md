<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: cut lists and class shifts

**Context.** [D5](../decisions.md#d5), [D6](../decisions.md#d6); sites and messages in
[sites.md](../sites.md#t4-cut-lists-and-class-shifts). States: `probes/Direct.java` (`chain`), `probes/Bk.java`.

**Read.** `SingleEdgeGraphWrapper.ts:107-260`; `BreakingPointInserter.ts:70-155,250-275`; `BKCompactor.ts:147-172`;
`BKCompactor.test.ts:30-60` (how it builds a layout).

## Steps

1. **Red.** In the three existing test files: one case per row of the table, on a chain of 8 layers with `MANUAL`, and the
   hand-built alignment for `BKCompactor`, with the JVM's message and the `y` and `shift` the JVM leaves.
2. **Green.** Wrap each read where the Java unboxes it. In `performCuts` and `applyCuts` the first cut is read before the loop. In
   `improveCuts` the source text is `"cutIdx"`. In `applyFinalCoordinates` the unboxing comes after `bal.y[v.id]` is written. Widen a
   parameter type to `number | null` only where a null really arrives.
3. A comment at `BKCompactor.java:142`: a cycle in the class graph leaves the shift null; blocks that cross give one, and `BKAligner`
   builds none (planning search, D6).
4. Correct `math-call-sites`' cell for `BreakingPointInserter.ts` (`Math.pow`), which the import moves.

## Acceptance

- Given `[null]` and `[2, null]` with each validify strategy, and improve cuts off and on, then each wrapper throws the table's message.
- Given the hand-built alignment, then `horizontalCompaction` throws the table's message and leaves the JVM's `y` and `shift`.
- Given cut lists without null, then the wrapping rows and goldens are unchanged.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run src/alg/layered/intermediate/wrapping src/alg/layered/p4nodes test/architecture`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
