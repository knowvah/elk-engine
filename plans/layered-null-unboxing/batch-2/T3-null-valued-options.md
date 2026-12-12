<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: options whose value is null

**Context.** [D3](../decisions.md#d3), [D4](../decisions.md#d4); messages and graphs in
[sites.md](../sites.md#t3-a-null-valued-option-elkt-key-null). `hasProperty` is `containsKey`, so it does not guard these reads.

**Read.** `src/java/lang/JavaInteger.ts`; `PartitionPreprocessor.ts:53-80`; `PartitionMidprocessor.ts:36-66`;
`LGraphUtilExternalPorts.ts:262-300`; `InteractiveLayeredGraphVisitorPositions.ts:28-38,190-205,255-265,342`; `options/Spacings.ts:180-240`.

**Interface input.** `LGRAPH_PROPERTY`, `LNODE_PROPERTY`. **Interface output** (used here only):

```ts
// src/java/lang/JavaInteger.ts, cite the Integer.compareTo Javadoc
/** -1, 0 or 1; a null `value` or `anotherInteger` is the JVM's NullPointerException (a TypeError, D10). */
export function compareTo(value: number | null, anotherInteger: number | null, source: string): number;
```

## Steps

1. **Red.** In `LayeredNullUnboxing.test.ts`, one row per graph of sites.md § T3, in both assertion modes, with the JVM's message, and the
   three controls with their sizes. B38 and B39: move the two texts into `NULL_CHOICES` of
   `InteractiveLayeredGraphVisitorUnboxing.test.ts`. `compareTo`: order, equality, both null messages.
2. **Green.**
   - B47: `unboxDouble(…, LGRAPH_PROPERTY)` in both importers.
   - B43: unbox **inside** the switch arms of `indexInformation`, where the Java calls `doubleValue()`. For an `UNDEFINED` side the
     Java reads nothing. The caller passes the boxed value (or the holder).
   - `PartitionPreprocessor`: `:99` is `compareTo(source, target, '"sourcePartition"') > 0`; `:107` and `:110` are `int` unboxings, and
     `:107` comes first.
   - `PartitionMidprocessor`: the comparator throws for a null ID (D4). V8 may pass the null as either argument, so treat both the same.
     Comment the JVM's second message.
   - B38 and B39 use `positionChoiceInt`. `:342` (B37) stays raw. Update the comment at `:34-37`, which says `:698` and `:848-849` read
     raw. The file is at 500 lines, its limit.
3. **C1.** A test over both spacing tables of `Spacings`: every named property has a non-null default. And one case: an individual
   spacing whose key holds null gives the default, not a throw. Build it through the text (`spacing.individual`) or the property
   map, not `setProperty(p, null)`, which removes the key. If the JVM throws there, stop 2.
4. `grep -rn "PARTITIONING_PARTITION\|PORT_INDEX\|SPACING_BASE_VALUE\|CB_PREFERRED" src/alg/layered`: each remaining read is null-tested
   or a row of the old audit. Journal the list.
5. Run the port over `probes/graphs/*.elkt` (`probes/port.mts`) and compare with the oracle's output. Journal both.

## Acceptance

- Given any graph of sites.md § T3, when the port lays it out, then it throws the message of the table.
- Given the three controls, then the port's sizes equal the oracle's.
- Given a partition graph without nulls, then `PartitionTest` and the goldens are unchanged.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run src/alg/layered src/java/lang test/architecture`. **Observability:** N/A, no new
observable operations. **Rollback:** Reversible.
