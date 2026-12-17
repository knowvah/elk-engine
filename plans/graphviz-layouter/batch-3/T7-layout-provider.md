<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: `GraphvizLayoutProvider`, registration and the replay

**Owner:** subagent (`claude`, opus). **Budget:** 90 min. **Commit:** `feat(graphviz): port graphvizlayoutprovider
with the injected runner`.

## Context

#177 rulings 1-3, D2-D5, D8, D9. The provider extends `AbstractLayoutProvider`. Its constructor takes the runner,
`initialize(parameter)` does `Command.valueOf` and builds `GraphvizTool`, and `layout` runs export → serialize →
runner → filter → load → `transferLayout`, with the two `GraphvizException` checks of `readDotGraph`.

## Write-set

`packages/elk-engine/src/alg/graphviz/layouter/GraphvizLayoutProvider.ts`, `GraphvizLayoutProvider.test.ts`,
`GraphvizLayoutProvider.replay.test.ts`; `tools/melk/config.ts` (remove the `PENDING_TYPES` entry T4 added); the
regenerated `src/alg/graphviz/layouter/*Options.ts` (by `npm run melk:generate Graphviz`); `test/melk/graphviz-options.test.ts`
(the full (i) comparison replaces T4's held-back expectation); new `test/architecture/graphviz-unreachable.fitness.test.ts`.

## Read-set

`GraphvizLayoutProvider.java` at the pin (`:107-153` `layout`, `:167-220` `writeDotGraph`, `:233-293` `readDotGraph`);
`src/core/AbstractLayoutProvider.ts`; `src/alg/graphviz/dot/GraphvizDot.ts`; T5's `GraphvizTool.ts`; T6's
`LayoutDotExporter.ts`; `src/core/data/LayoutAlgorithmResolver.ts:50-66`; `src/layout.ts:35-66`;
`test/architecture/module-boundaries.fitness.test.ts` (import-graph walking to reuse); `graphviz-layouter.json`.

## Steps

1. Tests first:
   - **Replay.** Every row of `graphviz-layouter.json` runs through the port. Its runner returns the fixture
     (`replay`, `garbage`), returns `''` (`empty`), or throws the `stderr` file's text. Assert: the request equals the
     row's byte for byte; the command equals the row's `-K` value; the graph matches at 1e-6 with exact ids, counts,
     sections and bend-point counts; or the exception class and message are exact (D8).
   - **Unit.** An uninitialized `layout` throws `IllegalStateException("The Graphviz layout provider is not
     initialized.")`. An empty graph never calls the runner. Progress-monitor task names and order are tested.
   - **Absence.** `LayoutMetaDataService.getInstance()` has no `org.eclipse.elk.graphviz.*` algorithm, and
     `layout(json)` with `elk.algorithm: 'org.eclipse.elk.graphviz.dot'` rejects with
     `UnsupportedConfigurationException` and the resolver's message.
   - **Registration.** After `registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner))` on a fresh
     service, all five ids resolve. A layout through `RecursiveGraphLayoutEngine` calls that runner. Restore the
     service afterwards (`LayoutMetaDataService.unload()` or the landed test helper).
   - **Fitness.** Walk the static import graph from `src/index.ts`; no reached file is under `src/alg/graphviz/`.
2. Port. Keep the `try { … } finally { cleanup …; progressMonitor.done(); }` shape: the finally's `done()` runs on the
   exception paths. Use `GraphvizDot.serialize(model)` + `'\n'` for the request, and `GraphvizDot.load(output)` for
   the parse. The error text is `"Errors in Graphviz output:"` + for each diagnostic `"\n" + line + ": " + message`.
   Journal each D9 omission with its Java line.
3. Remove the `PENDING_TYPES` entry, then `npm run melk:generate` (all bundles: only the Graphviz files may change)
   and `npx vitest run packages/elk-engine/test/melk`.

## Acceptance criteria

- Given every `graphviz-layouter.json` row, when replayed, then request, command and graph or exception match the
  JVM (AD-4, D8).
- Given the default service, when a graph asks for `org.eclipse.elk.graphviz.dot`, then
  `UnsupportedConfigurationException` with `Layout algorithm 'org.eclipse.elk.graphviz.dot' not found for …` is
  thrown, and the runner is never needed.
- Given `new GraphvizMetaDataProvider(runner)` registered, when each of the five algorithms lays out `flat-basic`,
  then `runner` is called once with that algorithm's command.
- Given the import graph of `src/index.ts`, when walked, then it contains no file under `src/alg/graphviz/`.

## Interface contracts

Input: `GraphvizRunner` (T1), `GraphvizTool` and `GraphvizException` (T5), `LayoutDotExporter` (T6), the generated
metadata (T4). Output: the finished bundle, documented by T8.

**Observability:** N/A — the progress monitor's task names are the only trace, ported verbatim. **Rollback:**
Reversible (new files; the generator table entry).
