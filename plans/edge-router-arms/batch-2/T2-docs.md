<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: docs and the 8a record

## Task

1. `docs/architecture/alg-trees.md` § 3 and the ref table of `docs/conformance.md`: the `mrtree-extra2.json` row becomes 6 / 0 / 6 / 0. Add one sentence to
   the paragraph on the separate files: issue #163 added `stops` rows for the first-side counter (both axes) and the LEFT end point.
2. `docs/conformance.md`, the mrtree quirks next to the `EdgeRouter.java:215` bullet: `EdgeRouter.java:197-199, 222-227` can round the interpolated coordinate
   below the graph's minimum, so a multi-level edge can pass before the first node of a level that is at that minimum (check the lines in the Java).
3. `plans/alg-trees/unreached.md`: append `## edge-router-arms (#163), <date>`. It supersedes the last paragraph of the #66 section
   (`sideOneEdges++`) and the note "Not added: `EdgeRouterEndPoints.ts:89`" in row M-a. Name the rows and the mechanism. Edit no earlier line.
4. `grep -rn "needs the interpolated coordinate below" packages docs` finds nothing.

## Write-set

`docs/architecture/alg-trees.md`, `docs/conformance.md`, `plans/alg-trees/unreached.md`, the journal. Leave `docs/architecture/overview.md` alone: an edit
there makes 23 translations stale.

## Read-set

`alg-trees.md` § 3; `conformance.md`: the trees section (ref table, "mrtree" quirks); `unreached.md` from `## tree-recorder-gaps` on;
[decisions.md](../decisions.md#mechanism).

## Acceptance criteria

- Given both ref tables, then their `mrtree-extra2.json` row equals the file's `rowCounts`.
- Given `git diff <base> -- plans/alg-trees/unreached.md`, then it shows added lines only.
- Given `npx vitest run packages/elk-engine/test/docs docs-site/test`, then it is green.

## Quality bar

- `npx prettier --check` on the changed Markdown. Commit: `docs(mrtree): name the two recorded router arms`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
