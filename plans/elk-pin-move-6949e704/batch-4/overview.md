<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 4: port the Java diff

Disjoint write-sets, no order between the tasks. All depend on T2 (red tests), T3 (options) and T5 (frozen refs).

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-core-common.md) | core and alg.common | inline or typescript-pro | `src/core/**`, `src/alg/common/**` | T2, T5 | [x] |
| [T7](T7-wrapping.md) | graph wrapping | same | `src/alg/layered/intermediate/wrapping/**` | T2, T5 | [x] |
| [T8](T8-compaction.md) | components and post-compaction | same | `src/alg/layered/{compaction,components,intermediate/compaction}/**`, `src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts` | T2, T5 | [x] |
| [T9](T9-compound-graph.md) | compound graphs, label order, resizing | same | see task | T2, T3, T5 | [x] |
| [T10](T10-mrtree.md) | mrtree final edge segments | same | `src/alg/mrtree/**` | T2, T3, T5 | [x] |

## Rules

- The diff is `git -C ../elk diff 8bca22f4 6949e704 -- <file>`. Port every hunk, comments included, in the Java's statement order;
  keep `@see`, method names and method boundaries.
- Expected values are frozen. A test that contradicts the new Java goes to the D4.2 list (test, old value, new value from the
  oracle, PR), not into the diff.
- Renumber the `<Name>.java:N` references past each hunk in the task's own files; `docs/` belongs to T12. The same class name can
  exist in two bundles: check the path before renumbering.
- New `Math.*` calls and moved call sites are reported to the orchestrator, who owns `test/architecture/math-call-sites.json` and
  the branch-arm tables (runbook § 11).
- Subagent hand-back: files changed, assertion list, red tests left with their reason, unexplained findings.
- Done means: the T2 tests and re-recorded rows of the area are green apart from D4.2 entries; typecheck, format and complexity
  are clean.
