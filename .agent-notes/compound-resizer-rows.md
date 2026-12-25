<!-- SPDX-License-Identifier: EPL-2.0 -->

# Observations: compound-resizer-rows (issue #237, 2026-12-22)

Journal: `plans/compound-resizer-rows/decision-journal.md`.

## Observation: 39 rows of `layered-compound.json` have an engine root without `INCLUDE_CHILDREN`

- **Context**: the recorder header said that three `sites` rows were the only ones.
- **Finding**: a probe over all 585 rows (`prepareRow`, then `HIERARCHY_HANDLING` of the first level) found the 3 `sites` rows, the
  18 `models/evidence/…/resizerTopLevel*` rows, and 18 `full` rows (`include-children` 13, `issues` 4, `hierarchy-aware` 1, such as
  `ticket-700_brokenHierarchyHandling`). `full` rows record no tree, so the tree checks never saw them.
- **Impact**: a check over all rows must not assume a compound engine root.
- **Confidence**: High

## Observation: a scratch copy of the repository needs `docs-site/` to run vitest

- **Context**: controls on altered refs ran in copies made from `git ls-files`, first without `docs-site/`.
- **Finding**: vitest stops with "Projects definition references a non-existing file or a directory" and exit 1, before any test. An
  exit code alone looks like a control that caught its fault.
- **Impact**: copy `docs-site/` too (symlinked `node_modules` are enough), and read the name of the failing test, not the exit code.
- **Confidence**: High
