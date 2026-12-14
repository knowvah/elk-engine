<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: the ELK defects the port now reproduces

**Context.** Ruling R2, [D8](../decisions.md#d8). Form: `gh issue view 32 --repo knowvah/elk` (headings **Branch**, **ELK**, **Found by**,
**Defect**, **Reproduce**, **Checked**, **Not checked**).

## Steps

1. Search `eclipse-elk/elk` and `knowvah/elk` (`--state all`): `MedianHeuristic`, `MEDIAN_LAYER_SWEEP`, `WEIGHT`; `baseValue`, `partition null`,
   `port.index`, `NullPointerException getProperty`. Planning found nothing for the first two. An existing report gets a comment instead.
2. **Median.** Shrink `probes/graphs/median.elkt` with `tools/oracle/run.sh` until removing any node, edge or option makes it pass, and
   journal each removal's outcome. Mechanism: `LayerSweepCrossingMinimizer.java:490-495` sorts the external port dummies of the start
   layer and skips `setFirstLayerOrder`, so that layer has no `WEIGHT`, and `MedianHeuristic.java:158` unboxes null. Where the fix belongs is a
   hypothesis. `git log -L` for both places (`c071a933`, `166bee27` are known for `:158`). Branch line:
   `fix/median-sweep-hierarchical-weight`.
3. **Null-valued options.** One issue with the smallest graph per site (D8's list) and its message, and the mechanism: the text grammar
   accepts `key: null`, `hasProperty` is `containsKey`, `MapPropertyHolder.copyProperties` keeps the null, and the reader unboxes. Branch line:
   `fix/null-valued-layout-options`.
4. Say in both whether the code is the same at `~/git/knowvah/elk` HEAD (read only).
5. `gh issue create --repo knowvah/elk --label queue:ready --title … --body-file …`. Put both numbers into `docs/conformance.md` and the
   journal. No elk-engine issue, no `needs-ruling`.

## Acceptance

- Given each issue, then its repro was run on the oracle in this session, and every hypothesis is labelled as one.
- Given the median repro, then removing any one part makes it pass, as journaled.

**Quality bar.** R2's list. **Observability:** N/A, no new observable operations. **Rollback:** N/A, no code.
