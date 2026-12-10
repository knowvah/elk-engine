<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: inverted-port-ptolemy-row (issue #140)

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-09. Each decision lists the options it rejected and the evidence, so
the maintainer can audit it. The maintainer's ruling on #140 ("add a ptolemy row") settles whether a row is wanted.
These decisions settle how.

### D1

**Model: `realworld/ptolemy/flattened/ptango_cookies_Cookies.json` from elk-models `ac5af2ba`.**

- Context: a static scan of every corpus ptolemy `.json` (294 flattened, 256 hierarchical) found 41 models with an
  edge whose source is a WEST port, or whose target is an EAST port, of a node with `portConstraints` `FIXED_SIDE`,
  `FIXED_ORDER`, `FIXED_RATIO` or `FIXED_POS`. That matches the "about 41" in #140. For those edges
  `InvertedPortProcessor.java:122, :135` inserts a `LONG_EDGE` dummy, so the Java test's assertions run on them.
- The scan, per candidate (flat root level; nodes, edges, inverted edges, self loops):

  | Model | Nodes | Edges | Inverted | Self loops |
  | ----- | ----- | ----- | -------- | ---------- |
  | `flattened/continuous_staticunits_StaticUnits2` | 12 | 15 | 2 | 0 |
  | `flattened/ca_conwayrandom_ConwayRandom` | 13 | 13 | 2 | 1 |
  | `flattened/ptango_cookies_Cookies` | 13 | 16 | 4 | 0 |
  | `flattened/sdf_robot_robotWebService` | 17 | 19 | 4 | 0 |
  | `flattened/ptolemy_probabilisticmodels_ChannelFaultModel` | 18 | 21 | 8 | 4 |

  `ptango_cookies_Cookies` has no edge labels, no hyperedges, no comment boxes, and only WEST and EAST port sides.
  Its options are `portConstraints` (`FIXED_ORDER`, `FREE`), `port.side`, `port.index` and `nodeLabels.placement`. #140
  names it as the candidate.
- Decision: vendor `ptango_cookies_Cookies`. Its model id is `ptolemy-cookies`, after the recorder's rule
  "ptolemy-<last token of the file name, lower case>".
- Fallbacks, in order, if the recorder refuses it or records no `INVERTED_PORT_PROCESSOR` root row with a dummy
  (stop 4): `sdf_robot_robotWebService` (`ptolemy-robotwebservice`), then `continuous_staticunits_StaticUnits2`
  (`ptolemy-staticunits2`; it also has SOUTH ports, so it adds `NORTH_SOUTH_PORT_PREPROCESSOR` rows).
- Rejected: any model with a self loop (`ConwayRandom`, `ChannelFaultModel`, `TREX*`, `PrintingPress*`). The recorder
  refuses `SELF_LOOP_PREPROCESSOR` unless the level is in `ACCEPTED_REFUSALS`, so those rows would not be recorded.
  Also rejected: hierarchical models (`CanBusVariousCollisions`, the smallest at 11 nodes). They add rows at every
  level and edges that cross hierarchy, which this issue does not need.
- Consequence: the scan is static, so the oracle has the final say. T2 confirms the root row and its dummies from the
  recorded `expected`.

### D2

**Vendoring: a byte copy of the corpus `.json`, under `test/golden/inputs/order/realworld/ptolemy/flattened/`.**

- Context: elk-models ships `.elkg`, `.elkt` and `.json` side by side for every ptolemy model. The nine vendored
  ptolemy inputs are byte copies of the corpus `.json`: the sha-256 of `de_router_Router.json` (`a047cb61…`) and of
  `sdf_htvq_HTVQ4.json` (`438ef5a7…`) are equal in both places. Earlier missions vendor new inputs outside
  `inputs/realworld/`. `LayeredFrameworkVectors.java` walks `realworld/` (`REALWORLD_DIR`, `:165`) against a pinned
  table, and `test/helpers/ptolemy-suite-sources.ts` globs `realworld/ptolemy/**/` for three runner suites. Precedent:
  `pipeline/realworld/ptolemy/…` and `compound/realworld/ptolemy/…`.
- Decision: `cp ~/git/eclipse-elk/elk-models/realworld/ptolemy/flattened/ptango_cookies_Cookies.json` to
  `packages/elk-engine/test/golden/inputs/order/realworld/ptolemy/flattened/`. Its sha-256 goes into
  `test/golden/inputs/manifest.json`, `LAYERED_ORDER_INPUTS` and the recorder's sha table.
- Rejected: (B) build an `.elkg`→JSON converter, as #140 assumed. That is tooling for a problem that does not exist.
  (C) vendor under `realworld/ptolemy/`. That changes `LayeredFrameworkVectors`' closed table and the runner suites'
  case lists, so more refs and pins move than this issue needs.
- Consequence: the Java test reads `.elkg`, and the port's rows read the `.json` of the same model. The nine existing
  ptolemy rows already work this way.

### D3

**Recorder: one model entry, appended after the nine ptolemy entries, with `flattened = true`.**

- Context: `LayeredOrderVectors.modelFiles()` (`:1627-1641`) builds ptolemy paths from `PTOLEMY` (`:235`). The variant
  set is "the three smallest flattened ptolemy models", sorted by node count, then edge count, then path (`:1864-1868`).
  The five flattened inputs today all have 11 nodes, and the set is `producer`, `thalesdynamicmodalmodelpn` and
  `randomwalk`. Cookies has 13 nodes, so it sorts after all three.
- Decision: add a constant for `test/golden/inputs/order/realworld/ptolemy/` and one `ModelFile("ptolemy-cookies", …,
  true, KIND_PTOLEMY)` right after the ptolemy loop. Add its sha line to the table at `:286-333`, and add a sentence on
  its origin (#140) to the header comment. Ids and the position of existing rows within each group stay the same.
- Rejected: `flattened = false`. That would misdescribe the input only to dodge a contest it does not enter. Also
  rejected: a second recorder. The rows belong in `layered-order.json`, where the port's test reads them.
- Consequence: the recorder's stderr line `smallest flattened models [...]` must not change (stop 3).

### D4

**The ref changes only by addition.**

- Decision: regenerate `layered-order.json` with `tools/vectors/layered-order-vectors.sh`. An id-keyed diff against the
  saved copy must show the same rows set: no id removed, every common id byte-identical as a line, and new ids only
  with the `models/ptolemy-cookies/` prefix. Only `rowCounts.models` differs, and the `jdk` and `oracle` header fields
  stay the same. Journal the number of added rows.
- Script (scratch, `$TMPDIR`): parse both files and map id to the raw row line. Then report removed, changed and added
  ids, and the header difference. Exit 1 on any removed or changed id.
- Rejected: a plain `git diff`. The inserted rows shift lines, and that hides a changed row among the added ones.

### D5

**Test: the ptolemy block of `InvertedPortProcessorTest.test.ts` proves at least one row asserts.**

- Context: the ptolemy block (`:62-71`) runs `testValidNodeOrder` but ignores its count. The non-ptolemy block
  (`:115-135`) already asserts a positive count where `inputHasInvertedEdge(row)` holds. Mission
  `layered-evidence-gaps` (D1) added that block.
- Decision: in the ptolemy block, written before T2 (TDD), add:
  1. `it('runs assertions on at least one row')`: `rows.filter(inputHasInvertedEdge).length` ≥ 1. This is red on
     today's ref, where it is 0 of 13.
  2. In the per-row case, `expect(asserted).toBeGreaterThan(0)` when `inputHasInvertedEdge(row)` holds, mirroring
     `:128-135`. This is the same rule as the existing block, so the expectation comes from the input, not the port.
  Move `inputHasInvertedEdge`, `sideFixed` and `testValidNodeOrder` above both `describe`s if declaration order needs
  it, and change no body.
- Rejected: a frozen per-row count of asserted edges. Only positivity follows from the input. P1 may reverse an edge,
  as the comment at `:130-131` explains. Journal the counts instead.
- Consequence: the existing titles and assertions stay byte-identical, and the new cases are additions. The pinned
  `ROW_NAMES` of `InvertedPortProcessor.test.ts` gains one id under R1.
