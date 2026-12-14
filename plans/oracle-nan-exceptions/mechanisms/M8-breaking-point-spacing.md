<!-- SPDX-License-Identifier: EPL-2.0 -->

# M8: no spacing between breaking points and two dummy types

| Field         | Value                               |
| ------------- | ----------------------------------- |
| Status        | new                                 |
| Reports       | none; filed as knowvah/elk#50       |
| Cases         | 13 sweep throws                     |
| Master result | `master` (`7da82fb1`) does the same |

**Mechanism.** The vertical spacing table has no option for `BREAKING_POINT` with `NORTH_SOUTH_PORT` or with `EXTERNAL_PORT`. A
layout that puts them next to each other asks a property holder for the property `null`.

**Origin.** `Spacings.java:110-122` in `alg.layered`.

**Traced per case.** All 13 models: `BREAKING_POINT / NORTH_SOUTH_PORT` (the breaking point below the dummy in ten, above it in
three: `pn_countermachine_CounterMachine`, `…Prelim`, `…WithException`).

**The whole table** (dumped; `v` vertical, `h` horizontal, only pairs with a missing entry):

| Pair                                                                | v       | h       | Reached by a layout                                         |
| ------------------------------------------------------------------- | ------- | ------- | ----------------------------------------------------------- |
| `BREAKING_POINT` / `NORTH_SOUTH_PORT`                               | missing | missing | v: yes, the 13 cases                                        |
| `BREAKING_POINT` / `EXTERNAL_PORT`                                  | missing | missing | v: yes, second repro; not in the corpus                     |
| `EXTERNAL_PORT` / `NORMAL`, `LONG_EDGE`, `NORTH_SOUTH_PORT`, itself | set     | missing | no, `HorizontalGraphCompactor.java:216-219` answers 0 first |
| `NORTH_SOUTH_PORT` / `NORMAL`, `LONG_EDGE`, `LABEL`, itself         | set     | missing | no, the dummies are removed before the compaction           |
| `PLACEHOLDER`, `NONSHIFTING_PLACEHOLDER` / any                      | missing | missing | no, `AlternatingLayerUnzipper` removes them itself          |

The "no" rows are read from the code and were not reached in 6,000 random graphs; that is no proof.

**Ruled out**

- A null spacing value on a node (an individual override): the trace shows the option itself is `null`.
- One node placer: all four throw.

## Fork issue

Filed as knowvah/elk#50, `queue:ready`. The `Spacings` lines of its trace are those of the instrumented copy ([D4](../decisions.md#d4)),
which has two more lines than the pin. On the plain oracle the trace is `MapPropertyHolder.getProperty:67`,
`Spacings.getIndividualOrDefault:250`, `getLocalSpacing:216`, `getVerticalSpacing:196`, and `getLocalSpacing` is at `:210-220`.
`Spacings.java:110-122` and the mechanism are right. The text below is the issue as filed. It holds the mechanism, the origin, the causal chain, the repro and the checks.

**Branch:** `fix/breaking-point-spacing-dummies`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). The pairs were never there: `895ca56d` (2017-01-26) added the breaking point rows, `58daa6fd` (2018-06-01) added the one with `LABEL`.

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M8-breaking-point-spacing.md` and `decision-journal.md` (row `M8`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

`Spacings.precalculateNodeTypeSpacings` (`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/options/Spacings.java:110-122`) registers `BREAKING_POINT` with itself, `NORMAL`, `LABEL` and `LONG_EDGE`, but not with `NORTH_SOUTH_PORT` or `EXTERNAL_PORT`. When `MULTI_EDGE` wrapping puts a breaking point next to one of these in a layer, `getLocalSpacing` (`:212-221`) passes a `null` option on and `MapPropertyHolder.java:67` throws a `NullPointerException`.

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

`NORTH_SOUTH_PORT`:

```
elk.layered.wrapping.strategy: MULTI_EDGE
node n1
node n2
node n3 {
  layout [ size: 40, 20 ]
  elk.portConstraints: FIXED_SIDE
  port p1 {
    elk.^port.side: SOUTH
  }
}
edge n1 -> n2
edge n1 -> n3
edge n3.p1 -> n2
```

`EXTERNAL_PORT`:

```
node n1 {
  elk.layered.wrapping.strategy: MULTI_EDGE
  elk.portConstraints: FIXED_SIDE
  port p1 {
    elk.^port.side: NORTH
  }
  node n2 {
    layout [ size: 10, 10 ]
  }
  node n3 {
    layout [ size: 100, 40 ]
  }
  node n4
  edge n2 -> n3
  edge n3 -> n4
  edge n3 -> p1
}
```

```
java.lang.NullPointerException: Cannot invoke "org.eclipse.elk.graph.properties.IProperty.getDefault()" because "property" is null
	at org.eclipse.elk.graph.properties.MapPropertyHolder.getProperty(MapPropertyHolder.java:67)
	at org.eclipse.elk.alg.layered.options.Spacings.getIndividualOrDefault(Spacings.java:252)
	at org.eclipse.elk.alg.layered.options.Spacings.getLocalSpacing(Spacings.java:218)
	at org.eclipse.elk.alg.layered.options.Spacings.getVerticalSpacing(Spacings.java:197)
```

Removing any node, port, edge, size or option of either graph makes this exception go away (dropping only the port side of the first gives another wrapping defect, an empty layer).

**What was checked**

- The node types at the throw, traced: `BREAKING_POINT` / `NORTH_SOUTH_PORT` in all 13 models of `elk-models/realworld/ptolemy` that throw here with `MULTI_EDGE` and in the first graph, `BREAKING_POINT` / `EXTERNAL_PORT` in the second.
- Every node placer asks for the spacing: `BRANDES_KOEPF`, `NETWORK_SIMPLEX`, `LINEAR_SEGMENTS` and `SIMPLE` all throw on both graphs.
- The whole table was dumped. Missing in the **vertical** table: the two pairs above, and every pair with `PLACEHOLDER` or `NONSHIFTING_PLACEHOLDER`. The placeholders are gone before node placement (`AlternatingLayerUnzipper` removes them itself), so no layout asks for them.
- Missing in the **horizontal** table: `NORTH_SOUTH_PORT` and `EXTERNAL_PORT` with most types, and the placeholders. Only horizontal compaction asks for it. It answers 0 for external ports itself (`HorizontalGraphCompactor.java:216-219`), and the north/south dummies are gone by then.
- 6,000 small random graphs with `MULTI_EDGE`, 30% of them with post-compaction: 262 throw here, 208 of them with a north/south dummy and 54 with an external port dummy; no other pair came up.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for `MapPropertyHolder`, `Spacings` and "MULTI_EDGE": no report.

**Not checked**

- Which option the two pairs should use. The other breaking point pairs use `spacing.edgeNode`, and `LONG_EDGE` uses `spacing.edgeEdge` with both dummies.

**Suggested direction** (not tried)

Register the two vertical pairs. Regression tests: both graphs above.
