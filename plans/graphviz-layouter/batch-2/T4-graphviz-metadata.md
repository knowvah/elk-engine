<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: generated Graphviz metadata with the injected runner

**Owner:** subagent (`claude`, opus). **Budget:** 90 min. **Commit:** `feat(graphviz): generate the graphviz metadata
with an injected runner`.

## Context

#178 item 2 and D4. `tools/melk` turns `.melk` into `*Options`/`*MetaDataProvider` TS (`docs/architecture/melk-codegen.md`).
`Graphviz.melk` is vendored by T1. Its algorithm factories build `GraphvizLayoutProvider`, which must receive the
runner (#177 option 1). That runner is new, port-local generator output for one bundle; every other bundle's output
must not move.

## Write-set

`packages/elk-engine/tools/melk/config.ts` (the injected-parameter table; `PENDING_TYPES` gains
`org.eclipse.elk.alg.graphviz.layouter.GraphvizLayoutProvider`), `tools/melk/emit.ts`, and any `tools/melk/model-*.ts`
or `imports.ts` change the bundle needs (for example `NeatoModel`/`OverlapMode` from `alg.graphviz.dot`, the
`0.0001f` float default, `ExclusiveBounds.greaterThan(0)`). Also `tools/melk/generate.ts` if its bundle list needs it,
`test/melk/emit.test.ts`, `test/melk/model-options.test.ts` (the 250-option count, R1), `test/melk/recorder.ts` (only
its documented "13 vendored files" defaults), the new `test/melk/graphviz-options.test.ts`, and the generated
`src/alg/graphviz/layouter/{GraphvizMetaDataProvider,DotOptions,NeatoOptions,FdpOptions,TwopiOptions,CircoOptions}.ts`.

## Read-set

`docs/architecture/melk-codegen.md`; `tools/melk/emit.ts:420-490` (algorithm and factory emission); `tools/melk/config.ts`;
`test/melk/radial-options.test.ts` (the test pattern); `test/melk/helpers.ts`, `treeOptionsHelpers.ts`;
`tools/melk/sources/Graphviz.melk`; the oracle's generated Java in
`~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.alg.graphviz.layouter/src-gen/`; `src/alg/graphviz/layouter/GraphvizRunner.ts`.

## Steps

1. Tests first: `graphviz-options.test.ts` on the radial pattern. It covers freshness for bundle `Graphviz`, the
   option model against the dump, and the calls of `new GraphvizMetaDataProvider(stubRunner)` and of each
   `new <Alg>Options(stubRunner)` against `metadata.json` (i). The provider class is held back, so the algorithm
   registrations are expected to be absent until T7, as C1 skips them. Mark that expectation with a comment naming
   T7; T7 replaces it with the full (i) comparison, which is what the ref records.
2. Implement the injected-parameter table and the emission of D4. Keep the parameter name and type in the table, not
   hard-coded in `emit.ts`. Add `emit.test.ts` cases for a bundle with and without the table entry.
3. `npm run melk:generate Graphviz` (and the default bundles, to prove no other file moves). Then
   `npx vitest run packages/elk-engine/test/melk`. Every landed freshness test passes unchanged (stop 3).
4. Update the 250-option count to the new total, and journal old → new (R1).

## Acceptance criteria

- Given `npm run melk:generate` over all 14 bundles, when compared with the committed files, then only the six
  Graphviz files are new and no other file changes.
- Given `new GraphvizMetaDataProvider(runner)`, when applied to a recording registry, then its option calls equal the
  `metadata.json` (i) rows for the class, ids `org.eclipse.elk.graphviz.*` with their defaults and bounds.
- Given a bundle without a table entry, when emitted, then its factory and options constructors take no parameter.

## Interface contracts

Input: `GraphvizRunner` (T1). Output, for T6 and T7: `GraphvizMetaDataProvider` statics `ADAPT_PORT_POSITIONS`,
`CONCENTRATE`, `EPSILON`, `ITERATIONS_FACTOR`, `LABEL_ANGLE`, `LABEL_DISTANCE`, `LAYER_SPACING_FACTOR`, `MAXITER`,
`NEATO_MODEL` and `OVERLAP_MODE` (`IProperty`, Java names). Also `constructor(runner: GraphvizRunner)` on the provider,
on each `*Options` and on each `*Factory`.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (generated files are re-emitted from
the tables).
