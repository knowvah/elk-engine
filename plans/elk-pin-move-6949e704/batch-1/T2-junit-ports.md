<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: port the JUnit classes

**Decisions:** D3. **Source:** `git -C ../elk show 6949e704:<path>`; the delta is `git -C ../elk diff 8bca22f4 6949e704 -- test/`.

## Task

Port every test method, parameter set and expected value as written in the Java, in the file layout of the existing ports
(for example `src/alg/layered/issues/Issue1232Test.test.ts`), citing the Java path so § 10's `git grep` finds it.

| Java (PR) | Target |
| --------- | ------ |
| `CompoundNodeMinimumSizeTest`, `NodeLabelOrderTest` (#1280), `PortAlignmentDefaultTest` (#1274) | `src/alg/layered/` |
| `compaction/CompactionTest` (+59, #1253) | extend `src/alg/layered/compaction/CompactionTest.test.ts` |
| `compound/ExternalPortUndefinedSideTest` (#1277) | `src/alg/layered/compound/` |
| `graph/LGraphAdaptersLabelTest` (#1280) | `src/alg/layered/graph/` |
| `intermediate/compaction/PostCompactionExternalPortTest` (#1271) | `src/alg/layered/intermediate/compaction/` |
| `intermediate/wrapping/GraphStatsTest` (+112), `GraphWrappingCutIndexTest` (#1245), `LookBackValidifyTest` (#1267) | `src/alg/layered/intermediate/wrapping/` |
| `issues/Issue1230Test`, `Issue1249Test`, `Issue1250Test`, `Issue1251Test` (#1231, #1253, #1254, #1255) | `src/alg/layered/issues/` |
| `MrTreeEdgeEndRoutingTest` (#1279) | `src/alg/mrtree/` |
| `TouchingNodesTest` (#1269) | `src/alg/spore/` |
| `ScanlineOverlapRemovalTest` (+62, #1247) | already ported with patch 0004: check the four tests, change nothing if equal |
| `ElkMathTest` (+40, #1269) | extend `src/core/math/ElkMathTest.test.ts` |
| `BoxLayoutProviderTest` (#1265) | `src/core/util/` |

## Acceptance criteria

- Given each Java class, when its `@Test` methods and parameters are counted, then the port has the same set (journal the counts).
- Given the unported `src/`, when the new tests run, then the ones that cover a behaviour change are red; journal red and
  green per class. A green one is a characterisation test or a sign that the case does not reach the change: say which.
- Given an existing test in an extended file, when the diff is read, then its assertions are unchanged.

**Write-set:** the target files; `test/helpers/` only for a new shared builder. **Not:** `src/` code, `tools/`, refs.
**Output for T6-T10:** the red list per class.

## Observability / rollback

N/A: no new observable operations. Reversible.
