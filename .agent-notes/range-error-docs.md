<!-- SPDX-License-Identifier: EPL-2.0 -->

# range-error-docs (issue #193)

## Observation: a JS-only option value can reach a shim that Java's type protects

- **Context**: T1, looking for inputs that reach `Random.setSeed`
- **Finding**: `setProperty(CoreOptions.RANDOM_SEED, 1.5)` is accepted, and the layout throws `RangeError: Random seed 1.5 is
not a safe integer` (`layered`, `force`, `random`, both spore algorithms). ELK JSON cannot do this: the importer drops a
  value that is not a Java `int`, so the algorithm's default seed applies.
- **Impact**: probe the object model as well as `layout(json)` when asking whether input reaches a shim's guard.
- **Confidence**: High (port runs)

## Observation: generated hierarchy fails on the JVM too

- **Context**: T1, the `cn = 1` case of `.agent-notes/grandom.md`
- **Finding**: with `ENABLE_HIERARCHY`, every graph type but `CUSTOM` can throw "bound must be positive": all 40 seeds at
  chance 1, 7 of 40 (bipartite) and 2 of 40 (biconnected, triconnected) at the default chance, for 10 nodes and 20 edges.
  The tallies are equal on both sides. Nothing in ELK sets `ENABLE_HIERARCHY`, so only a Java caller reaches it.
- **Impact**: knowvah/elk#64. Test data for grandom hierarchy needs `CUSTOM`, or seeds known to complete.
- **Confidence**: High (JVM and port runs)

## Observation: scratch Java against the oracle jars

- **Context**: T1, a case neither `.elkt` nor `.elkr` can express
- **Finding**: copy `tools/oracle/run.sh` without its last line (`main "$@"`), set `ROOT` to the package, source it, and
  `CP="$(build_classpath)"` gives the full classpath for `javac` and `java`.
- **Impact**: an API-level probe needs no new harness mode.
- **Confidence**: High

## Observation: LSP references missed test callers

- **Context**: T1, proving that nothing calls the index methods of `ChangeAwareArrayList`
- **Finding**: `findReferences` listed no test caller of `get`, `set` and `addAllAt`, though the test calls all three. Making
  the members `private` for one `tsc --noEmit` run listed every caller.
- **Impact**: prove "no caller" with the compiler, not with an LSP reference list alone.
- **Confidence**: High
