<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the port border offset (E1-E3)

**Context.** [sites.md § 1](../sites.md#property-reads), [D1](../decisions.md#d1). The guard is `hasProperty`, which is
`containsKey`, so a null value passes it. `CoreOptions.PORT_BORDER_OFFSET` has no default.

## Steps

1. **Probe E2 and E3 on the JVM** before any test. Write `probes/Adapters.java` (same start as
   `plans/layered-null-unboxing/probes/Bundles.java`): import a graph with `^port.borderOffset: null` into an `LGraph`, build the
   `NodeContext` over `LGraphAdapters`, and call `PortPlacementCalculator.placeHorizontalPorts` (NORTH, SOUTH),
   `placeVerticalPorts` (WEST, EAST) and `PortLabelPlacementCalculator.placeHorizontalPortLabels` with inside labels, after the
   steps of `NodeLabelAndSizeCalculator.process` each needs, without the one that throws at E1. Record class, message and top
   frame, without and with `-ea`. How to build the classpath: `plans/layered-null-unboxing/probes/README.md`. Add the output
   to sites.md.
2. **Tests first**, red: the E1 graphs (`port-free`, `port-order`, `port-order-east`, `port-hier`) in
   `LayeredNullUnboxing.test.ts`, in its two assertion modes; one direct case per read of E2 (four) and E3. The control
   `port-force` (179.28106814765405 x 130) lays out. Expected messages come from `test/helpers/null-unboxing.ts`, which spells the
   text out and does not import it from `src`.
3. **Wrap** the six reads with `unboxDouble(…, PORT_ADAPTER_PROPERTY)` at the Java position. `:220` evaluates
   `-port.getSize().y` first and `:395` `-port.getSize().x`; keep the order.
4. Run `npx vitest run packages/elk-engine/src/alg/common packages/elk-engine/src/alg/layered packages/elk-engine/test/architecture`.

## Acceptance

- Given a port with `^port.borderOffset: null` under `layered`, when it is laid out, then a `TypeError` with the JVM's message
  is thrown.
- Given a context whose port has the null offset, when ports or inside labels are placed directly, then each read of E2 and E3
  throws, and unwrapping that one read makes exactly its case fail.
- Given the existing suites, then no expected value changed.

**Quality bar:** the per-task gates of the [README](../README.md#quality-gates). **Observability:** N/A, no new observable
operations. **Rollback:** reversible.
