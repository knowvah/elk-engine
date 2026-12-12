<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the three sites of #189

**Context.** [D1](../decisions.md#d1), [D2](../decisions.md#d2), [D7](../decisions.md#d7); messages in
[sites.md](../sites.md#t1-189).

**Read.** `src/java/lang/Unbox.ts`; `src/alg/layered/p1cycles/ModelOrderCycleBreaker.ts:16-19,75-88` and its test `:63-92` (the form to
follow); the fixtures D2 names; `InteractiveLayeredGraphVisitorUnboxing.test.ts` (loading `.elkt`, both assertion modes).

**Interface output** (consumed by T2-T4; names are push-forward):

```ts
// src/alg/layered/LayeredUnboxSources.ts
export const LGRAPH_PROPERTY: string; // PROPERTY_RETURN_VALUE('org.eclipse.elk.alg.layered.graph.LGraph')
export const LNODE_PROPERTY: string;  // PROPERTY_RETURN_VALUE('org.eclipse.elk.alg.layered.graph.LNode')
```

## Steps

1. **Red.** New cases, from sites.md: the bare graph for B8 (through `minimizeCrossings` or the comparator) and B9, each a `TypeError`
   with the JVM's message. Create `LayeredNullUnboxing.test.ts`: `probes/graphs/median.elkt` as a string, laid out with
   `RecursiveGraphLayoutEngine`, throws B22's message, without and under `-ea` (`withAssertions`). Add the two controls of #189, which
   do not throw: the same graph with `LAYER_SWEEP`, and with `SEPARATE_CHILDREN`.
2. Create the constants, and switch `ModelOrderCycleBreaker.ts` to them.
3. **Green.** Wrap the five reads where the Java unboxes. In `MedianHeuristic` the unboxing comes before `setProperty`.
4. The 16 tests of #189 now fail, and no other. Journal the list. Change the fixtures as D2 says, with a comment that names the
   importer (`ElkGraphImporter.java:254-256`) or `setFirstLayerOrder`.
5. `git diff` of the four old test files: no line with `expect(` or an expected literal is removed or changed. Journal it.
6. Correct the line-anchored tables if they fail (push-forward).

## Acceptance

- Given the graph of #189, when the port lays it out, then it throws the oracle's `Double.doubleValue()` message.
- Given a graph without `MAX_MODEL_ORDER_NODES`, when either comparator compares two nodes with a model order, then it throws the
  oracle's `Integer.intValue()` message.
- Given the 16 tests, then they pass and only their setup differs from the base.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run src/alg/layered test/architecture`. **Observability:** N/A, no new observable
operations. **Rollback:** Reversible.
