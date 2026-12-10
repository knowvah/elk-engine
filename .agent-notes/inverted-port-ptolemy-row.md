<!-- SPDX-License-Identifier: EPL-2.0 -->

# inverted-port-ptolemy-row (#140): observations

## Observation: the corpus ships a `.json` beside every ptolemy `.elkg`, so vendoring needs no converter

- **Context**: #140 and `plans/layered-evidence-gaps/decisions.md` D1 said a corpus `.elkg` model needs a converter
  before it can be vendored.
- **Finding**: elk-models (`ac5af2ba`) has `.elkg`, `.elkt` and `.json` side by side for every ptolemy model, and the
  vendored ptolemy inputs are byte copies of the `.json` (sha-256 equal, checked for `de_router_Router`,
  `sdf_htvq_HTVQ4` and the new `ptango_cookies_Cookies`). A plain `cp` vendors a model.
- **Impact**: a mission that wants another ptolemy row copies the `.json`; no tool is needed.
- **Confidence**: High

## Observation: inputs vendored for one recorder go outside `test/golden/inputs/realworld/`

- **Context**: choosing where to put the cookies model.
- **Finding**: two consumers read `realworld/` as a closed set: `LayeredFrameworkVectors.java` walks `REALWORLD_DIR`
  against a pinned table, and `test/helpers/ptolemy-suite-sources.ts` globs `realworld/ptolemy/**/` for three runner
  suites. A file added there moves their refs and case lists. Inputs for one recorder go under a recorder-named prefix
  (`order/realworld/…`, like `pipeline/realworld/…` and `compound/realworld/…`).
- **Impact**: vendor under `<recorder>/realworld/…`; add the path to `test/golden/inputs/manifest.json` (grouped by
  mission, appended last), the recorder's sha table, and the inventory list in `test/golden/algorithm-refs.test.ts`.
- **Confidence**: High

## Observation: one new model in `layered-order.json` moves six `ROW_NAMES` pins, not one

- **Context**: T2 replay after adding `ptolemy-cookies` to `LayeredOrderVectors`.
- **Finding**: every processor test under `src/alg/layered/intermediate/` that replays the per-model rows pins its
  ptolemy row ids (`InvertedPortProcessor`, `LongEdgeSplitter`, `PortListSorter`, `PortSideProcessor`,
  `SemiInteractiveCrossMinProcessor`, `SortByInputModelProcessor`). A flat FIXED_ORDER model with only WEST/EAST ports
  adds a row to each (and none to `NorthSouthPortPreprocessor` or `HierarchicalPortConstraintProcessor`, whose stops it
  skips). All six are R1 inventory edits.
- **Impact**: budget six pin edits per new model; a model with NORTH/SOUTH ports or hierarchy adds more.
- **Confidence**: High

## Observation: the locale architecture pages were already stale before this mission

- **Context**: carrying 808 → 820 from `docs/architecture/overview.md` into
  `docs-site/<locale>/guide/architecture.md`.
- **Finding**: all 23 pages carry `sourceHash` `bd9497d3…`, which predates `681df9d6` (graphviz-dot); `npm run
docs:i18n-status` reports them stale, and no gate fails on it. Refreshing the hash after a numeral-only edit would
  hide the untranslated change. Filed #210.
- **Impact**: a mission that edits `overview.md` carries numerals into the locales but refreshes `sourceHash` only when
  the pages were current before its edit.
- **Confidence**: High
