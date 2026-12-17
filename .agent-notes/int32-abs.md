<!-- SPDX-License-Identifier: EPL-2.0 -->

# int32-abs (#192): observations

## Observation: the IntOps/IntCalls classpath recipe predates AD-18

- **Context**: re-running `IntCalls.java` from `.agent-notes/int32-wrap-audit.md` at mission start.
- **Finding**: the recipe in `.agent-notes/int32-wrap-audit-planning.md` § Program and run sources
  `tools/oracle/elkt-sweep.sh` lines 19-69 from the repository root. After AD-18 the script is
  `packages/elk-engine/tools/oracle/elkt-sweep.sh`, and lines 19-69 start after `REPO_ROOT` is set, so the sourced
  range fails (`//tools/lib/repo-root.sh: No such file`) and the classpath comes out empty. This works from
  `packages/elk-engine/`:
  `ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c 'set -euo pipefail; . tools/lib/repo-root.sh; source <(sed -n "20,71p" tools/oracle/elkt-sweep.sh); build_classpath'`.
  With it, the listing still gives 12 `Math.abs(int)` calls in 6 files at `8bca22f4` over 39 source directories.
- **Impact**: check the `sed` range against the current script before reusing either program; an empty classpath makes
  javac report "no source files" or resolve nothing.
- **Confidence**: High

## Observation: a manual cut near MIN_VALUE ties on score at 2^62, so Java does not throw at a later index

- **Context**: deriving the JVM result for the loops row `sites/BreakingPointInserter/absMinValueCut`.
- **Finding**: with the cut `MIN_VALUE + 1` on a three-node chain, Java's `findBestCut` reaches `hit = lCut = null` at
  `idx = 2` too, but `score = spans + Math.pow(MIN_VALUE, 2.0)` is `2^62` (spans below the 1,024 double spacing there),
  so it is not `< bestScore`, and `bestCut.newIndex` is never written through the null. Run on the oracle in the
  review of this mission (API program, since `wrapping.cutting.cuts` is a `List<Integer>` that `.elkt` rejects with
  "IDataType class expected"): the JVM throws an NPE at `BreakingPointInserter.improveCuts:295` with the cut
  `MIN_VALUE + 1` once `spans[1]` rounds above `spans[2]` at 2^62 (1,000 extra `n0 -> n1` edges suffice), or with
  `distancePenalty` 1.0 and one extra edge; with the cut `MIN_VALUE + 2` it throws on any two-layer graph, because
  `rDist = MAX_VALUE` at index 1 and `rDist + 1` wraps. The port throws at the same statement. Filed under R2 as
  knowvah/elk#63.
- **Impact**: rows that push `int` distances to `MIN_VALUE` can depend on double rounding of the score; derive the
  JVM path for every index, not only the first. A `List` option cannot go in an `.elkt` repro; use the API.
- **Confidence**: High (run on the oracle and the port)
