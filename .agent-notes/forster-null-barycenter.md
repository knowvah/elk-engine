<!-- SPDX-License-Identifier: EPL-2.0 -->

# forster-null-barycenter: execution observations (issue #117)

## Observation: `hasProperty` is `containsKey`, and an `.elkt` `key: null` keeps the key with a null value

- **Context**: auditing Java null unboxings guarded by `hasProperty` in `alg.layered`.
- **Finding**: `EMapPropertyHolderImpl.hasProperty` and `MapPropertyHolder.hasProperty` are `containsKey`; `getProperty`
  answers the default for a null value; `MapPropertyHolder.copyProperties` copies null values to the `LGraph` element. The
  text formats create the state (`layering.layerChoiceConstraint: null`, or an unparseable value), ELK JSON does not. The
  port keeps the same state, so `hasProperty(p)` followed by an unboxing `getProperty(p)` throws in Java and coerces null
  in TS. Oracle-confirmed for `layered.spacing.baseValue: null` and `partitioning.partition: null`.
- **Impact**: a `hasProperty` guard is not a proof of non-null for any option a graph text can name. Internal properties
  (no registered id) are safe.
- **Superseded in part** (2026-12-12, issue #205): in `alg.layered` the port throws for these options too
  (`layered-null-unboxing.md`). Three places in other bundles still coerced the null; they throw
  since issue #220 (2026-12-19, `bundle-null-unboxing.md`).
- **Confidence**: High (oracle runs and a JVM probe, journal T2).

## Observation: a temporary wrap over every candidate site finds the tests that depend on a divergence

- **Context**: choosing which unboxing sites could be fixed without breaking a frozen test (AD-13).
- **Finding**: wrapping all candidate reads in `unbox(...)` with a marker message, running
  `npx vitest run src/alg/layered test` once (1258 files, about three minutes), and grepping the marker gave the exact set:
  16 tests at three sites, none at the other thirteen. `git checkout -- src/alg/layered` reverts it.
- **Impact**: one run replaces per-site guessing about which unit tests build a state the Java would reject.
- **Confidence**: High.

## Observation: unit tests of the model order comparators build graphs the Java throws on

- **Context**: the experiment above.
- **Finding**: `ModelOrderBarycenterHeuristic.test.ts`, `ModelOrderNodeComparator.test.ts` and one case of
  `LayerSweepCrossingMinimizerCounting.test.ts` build an `LGraph` without `MAX_MODEL_ORDER_NODES`; the JVM throws an NPE at
  `ModelOrderBarycenterHeuristic.java:85` and `ModelOrderNodeComparator.java:268` on that state, and returns the tests'
  values once the property is set. Two hand-built sweep tests use `CrossMinType.MEDIAN` on a nested graph whose reference
  layer has no `WEIGHT` (`MedianHeuristic.java:158`).
- **Impact**: hand-built `LGraph` fixtures need the properties the importer always sets, or they pin port-only behaviour
  (issue #189).
- **Confidence**: High for the two comparator sites (JVM probe on the tests' state); Medium for the median tests (the JVM
  was run on a pipeline graph that reaches the same line, not on the tests' graph).

## Observation: `MEDIAN_LAYER_SWEEP` with `INCLUDE_CHILDREN` throws on the oracle

- **Context**: classifying `MedianHeuristic.java:158`.
- **Finding**: `LayerSweepCrossingMinimizer.java:490-495` skips `setFirstLayerOrder` for a nested graph whose start layer
  begins with an external port dummy, so the first sweep into it reads a null `WEIGHT`. A ten-node `.elkt` (in #189) throws
  a `Double.doubleValue()` NPE on the oracle; the port lays it out.
- **Impact**: no corpus variant combines the median heuristic with hierarchy, so no sweep shows it.
- **Confidence**: High (oracle run and stack trace, journal T2).

## Observation: the probe classpath for a text-format state

- **Context**: reaching a `key: null` state on the JVM.
- **Finding**: a single-file probe can parse `.elkt` with `new ElkGraphStandaloneSetup().createInjectorAndDoEMFRegistration()`
  and an `XtextResourceSet`; it needs the full classpath of `tools/oracle/run.sh` (the jars of `oracle-build.json` plus its
  `THIRD_PARTY` list), not only Guava and EMF as the planning probe did.
- **Impact**: states that only the text formats create can be probed without a recorder change.
- **Confidence**: High.
