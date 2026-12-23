<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution observations: graphviz-entry (issue #247, 2026-12-22)

Journal: `plans/graphviz-entry/decision-journal.md`.

## Observation: a second registration does not replace an algorithm that a layout has used

- **Context**: T2, the packed-package consumer registered a throwing runner after a good layout, and the first runner ran.
- **Finding**: `LayoutMetaDataService.getAlgorithmDataBySuffix` caches every hit, full ids included;
  `registerLayoutMetaDataProviders` clears only the option cache. The JVM does the same (knowvah/elk#71).
- **Impact**: a test or consumer that registers a second provider for the same id must call
  `LayoutMetaDataService.unload()` first. A lookup by `getAlgorithmData(id)` shows the new entry and hides the problem.
- **Confidence**: High

## Observation: a name-first table in `public-api.md` joins the root's 72 exports

- **Context**: T1, the table of the second entry.
- **Finding**: `proposalRows()` in `src/index.test.ts` reads every table line of the whole file whose first cell is a
  code-quoted name and whose second is `value` or `type`.
- **Impact**: a table for another entry puts the kind first, as "The Graphviz entry" does.
- **Confidence**: High

## Observation: two typedoc `entryPoints` in one run move every published reference page

- **Context**: T3, the reference of the second entry.
- **Finding**: with two entry points the root's pages go to `reference/index/classes/…`. Two runs keep the URLs; the
  root's run must come first, because it empties `reference/`.
- **Impact**: another subpath entry needs its own `typedoc.<entry>.json` and its own run in `docs:api`.
- **Confidence**: High

## Observation: a subpath alias must precede the package name in `vitest.config.ts`

- **Context**: T1, resolution of `@knowvah/elk-engine/graphviz` in tests.
- **Finding**: a string alias also matches `<name>/…`, and the first match wins. With the order swapped, the import fails
  with "Cannot find package '@knowvah/elk-engine/graphviz'".
- **Impact**: put every new subpath before `@knowvah/elk-engine`.
- **Confidence**: High

## Observation: registering Graphviz makes two short option names ambiguous

- **Context**: the code review of the mission.
- **Finding**: `getOptionDataBySuffix` returns nothing for a suffix that two option ids share. The Graphviz options add a
  second `epsilon` (stress) and a second `layerSpacingFactor` (layered splines); no other suffix is affected.
- **Impact**: a graph for `stress` that says `epsilon` loses the option, silently, once a Graphviz provider is
  registered. Tests that mix providers use the longer names.
- **Confidence**: High

## Observation: what a consumer reads comes partly from the melk generator

- **Context**: the reference page of `GraphvizMetaDataProvider` had no description.
- **Finding**: `npm run melk:generate` writes only `Core` and `Labels`; a comment of this class changes in
  `tools/melk/emit-common.ts` and is written by `npm run melk:generate -- Graphviz`.
- **Impact**: `test/melk/graphviz-options.test.ts` fails when the file is edited by hand.
- **Confidence**: High
