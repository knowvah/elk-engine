<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: one fallback for both encoders

**Context.** [D1](../decisions.md#d1), [D2](../decisions.md#d2), [D4](../decisions.md#d4). All files are in
`packages/elk-engine/test/helpers/`.

**Read.** `layered-framework-replay.ts:225-292`; `layered-site-replay-context.ts:305-396`;
`layered-order-replay-compare.ts`; `layered-framework-replay.test.ts`; `layered-order-replay-compare.test.ts:85-121`;
the recorder's `Encoder` (`tools/vectors/LayeredFrameworkVectors/LayeredFrameworkVectorsDump.java:271-400`).

## Steps

1. Run the per-task suite on the unedited tree and journal the counts.
2. **Red.** Add cases only, with expected values from D2's table (the recorder's form), and journal each failure:
   - `layered-framework-replay.test.ts`: a `Map` on `TARGET_NODE_MODEL_ORDER`, a `Random`, a `Spacings` and a
     `LayoutOptionProxy`, each dumped by `dumpLGraph` and compared with `toEqual`. For `Random` and `Spacings`, take the
     expected value from a recorded dump in `layered-phases.json` (row `scenarios/GreedyCycleBreaker/cycle`,
     `expected.dump.graphs[0].properties`) and assert it equals the literal form too.
   - The same file: `new Ctx({}).encode(value, 0)` equals the dump's form for `Map`, `Random` and `LayoutOptionProxy`
     (D1's baseline coupling). For `Spacings`, bind the graph's path first.
   - The same file, green from the start, so journal them as pins and not as red tests: a port outside the graph dumps as
     `{ class: 'LPort' }`; the labels `ShrinkWidthManager` as `{ class: 'LayeredLabelsVectors$ShrinkWidthManager' }`
     (`layered-labels-replay-ops.ts:85` builds one).
   - `layered-order-replay-compare.test.ts`, beside the case at `:98` (#158): a dumped node with a `Map` on
     `TARGET_NODE_MODEL_ORDER` against the same dump naming `java.util.HashMap` gives `[]`; against
     `java.util.TreeMap` it gives exactly one difference that names `targetNode.modelOrder`.
3. **Green.** Implement D1's three exports. Use `unencodable` at `:249` and `:253` and `encodeOpaque` at `:291`. In
   `Ctx`, use `unencodable` at `:316` and `encodeOpaque` at `:353`.
4. `layered-order-replay-compare.ts`: import `JAVA_CLASS_TWINS`, delete the local copy, and rewrite the comment: both
   encoders write the Java name now, and the mapping stays for a value still named by its TypeScript class (D4).
5. Comment `encodeOpaque` with the classes that still fall through to `{ class }` and why (D2, "Rejected"), and why an
   outside element keeps its simple name (D3).

## Acceptance

- Given an order row dump with a `Map` property, when `compareOrderFullDump` compares it with a recorded
  `java.util.HashMap`, then there is no difference; with any other class there is exactly one.
- Given each class of #144, when `dumpLGraph` dumps it, then the value equals D2's form.
- Given the same value, when `Ctx.encode` encodes it, then it equals the dump's form.
- Given the per-task suite, when it runs, then every existing test passes with no assertion edited.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
