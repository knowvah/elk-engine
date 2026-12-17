<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: `LayoutDotExporter`

**Owner:** subagent (`claude`, opus). **Budget:** 60 min. **Commit:** `feat(graphviz): port layoutdotexporter`.

## Context

#178 item 1, D10. `LayoutDotExporter.java` (228 lines) overrides `transform`, `setGraphAttributes` and `setEdgeLabels`
of the landed `DotExporter`, reading `CoreOptions` and the generated `GraphvizMetaDataProvider` options.
`test/helpers/dot-layout-mimic.ts` is its test-only twin and stays. It already splits `setGraphAttributes` into one
method per block for the function limits.

## Write-set

`packages/elk-engine/src/alg/graphviz/layouter/LayoutDotExporter.ts` (plus siblings if the limits force a split,
named as the landed `DotExporter*.ts` siblings are), `LayoutDotExporter.test.ts`, `LayoutDotExporter.replay.test.ts`.

## Read-set

`LayoutDotExporter.java` at the pin; `src/alg/graphviz/dot/transform/DotExporter.ts:60-120, 330-420` (statics, hooks);
`test/helpers/dot-layout-mimic.ts` (the twin, read only); `src/alg/graphviz/dot/transform/DotExporter.replay.test.ts`
(the replay pattern); `graphviz-dot-export.json` (the 55 `layouter-*` rows); the generated `GraphvizMetaDataProvider.ts`;
`src/java/lang/{Unbox,JavaMath,Int32,Float32}.ts`.

## Steps

1. Tests first. `LayoutDotExporter.replay.test.ts` replays the 55 `layouter-*` rows (39 `export`, 16 `transfer`)
   through `new LayoutDotExporter()`, comparing exactly what `DotExporter.replay.test.ts` compares for them. Unit tests
   cover the arms those rows miss, with expected values derived from the Java.
2. Port. Every `Double`/`Integer`/`Boolean` property read keeps Java unboxing (`Unbox.ts`). Covered reads:
   `SPACING_NODE_NODE` null or negative; `ITERATIONS_FACTOR` null; `RANDOM_SEED` null, 0 or negative; `EPSILON`;
   `MAXITER`; `SEPARATE_CONNECTED_COMPONENTS`; `CONCENTRATE`. `Math.round(spacing / 2)` uses the `round` shim;
   `spacing.intValue()` uses `d2i`; `NSLIMIT_BASE` is a Java `float` (`100.0f`). Use `Iterables.any` as the landed
   Guava helper does.
3. Journal any row that differs (stop 5) with the diagnosis artifact; do not touch the ref or the mimic.

## Acceptance criteria

- Given the 39 `export/*/layouter-*` rows, when replayed through `LayoutDotExporter`, then the DOT text is
  byte-identical and the source graph matches (AD-4).
- Given the 16 `transfer/*/layouter-*` rows, when replayed, then the ElkGraph dump matches within 1e-6 or the same
  exception class and message are thrown.
- Given a TWOPI graph with `separateConnectedComponents` unset, when transformed, then `pack` is set to
  `spacing.intValue()` (Java `||` short-circuit on `command == TWOPI`).

## Interface contracts

Output, for T7: `new LayoutDotExporter()` with `transform(transData)` and `transferLayout(transData)` inherited.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (new files).
