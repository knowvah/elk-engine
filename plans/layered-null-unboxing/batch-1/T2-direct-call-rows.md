<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the rows only a direct call reaches

**Context.** [D7](../decisions.md#d7); states and messages in [sites.md](../sites.md#t2-direct-call-only). The states are built in
`probes/Direct.java` (`cyc`, `layered`, the B10 block).

**Interface input.** `LGRAPH_PROPERTY` from [T1](T1-issue-189.md).

## Steps

1. **Red.** One case per row in the class's existing test file, with the JVM's message and the state of sites.md. Add the two
   controls the probe has: BFS and DFS with `MAX` = 2 do not throw without `CB_NUM_MODEL_ORDER_GROUPS`, and the port comparator with
   `MAX` = 2 answers -1.
2. **Green.** Wrap each read in place. Keep the order: `MAX` before `CB_NUM`; B5 stays inside the loop; B6 and B7 stay inside
   `if (groupModelOrder)`. B28: unbox into the local, as the Java `boolean` does. B29: both conditions.
3. Correct the line-anchored tables if they fail.

## Acceptance

- Given each state of the table, when the processor runs, then it throws a `TypeError` with exactly the JVM's message.
- Given the same state with the property set, then the result is what it was at the base.
- Given `npx vitest run src/alg/layered test`, then no existing test changed or failed.

**Quality bar.** `npx tsc --noEmit`; the touched test files; `npx vitest run test/architecture`. **Observability:** N/A, no new
observable operations. **Rollback:** Reversible.
