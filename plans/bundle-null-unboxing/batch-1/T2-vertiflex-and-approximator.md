<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the vertical constraint and the look-ahead approximator (E4-E7)

**Context.** [sites.md § 1](../sites.md#property-reads). E5 changes the exception: the port counts the null as 0 today and throws
`UnsupportedConfigurationException`.

## Steps

1. **Probe E6 on the JVM**: `probes/YPlacer.java` runs `NodeYPlacer.process` on a graph whose `ROOT_NODE` property names a node with
   the null constraint, and one whose child has it. Record class, message and frame, without and with `-ea`; add them to sites.md.
2. **Tests first**, red. New `VertiFlexNullUnboxing.test.ts`: `vf-root-null`, `vf-child-null`, the control `vf-control` (42 x 142), and
   E6 by a direct call of the phase. In `TopdownSizeApproximator.test.ts`: only the width, only the height, through
   `LOOKAHEAD_LAYOUT`; its `StubProvider.script` can set one option. Also `tl-height-par` as a layout: today it ends with an infinite
   height.
3. **Wrap** with `unboxDouble`. In `enterConstraintFrame` the child's value is unboxed before its margin is read (`:149`). In
   `lookaheadLayoutSize` the width comes first (`:110`, `:111`).
4. Run `plans/layered-null-unboxing/probes/port-bundles.mts` over the 14 graphs (its README says how) and compare with the JVM rows.
   `td-height` keeps its inline text (ruling 2 of #205).
5. Run `npx vitest run packages/elk-engine/src/alg/vertiflex packages/elk-engine/src/core packages/elk-engine/test/architecture`.

## Acceptance

- Given `verticalConstraint: null` on the root or on a child, when VertiFlex lays out, then a `TypeError` with the JVM's message is
  thrown, not `UnsupportedConfigurationException`.
- Given a `LOOKAHEAD_LAYOUT` node with only one child area option, then the size computation throws the same.
- Given the 14 graphs, then port and oracle agree in outcome, and in size where they lay out.

**Quality bar:** the per-task gates of the [README](../README.md#quality-gates). **Observability:** N/A, no new observable
operations. **Rollback:** reversible.
