<!-- SPDX-License-Identifier: EPL-2.0 -->

# solo-issues: mission brief (#250, #211, #254, #194)

Four issues that are better not mixed with others, as four commits on `chore/solo-issues` (worktree
`../elk-engine-solo`, base `1a3ccdac`). Approved by the maintainer on 2026-12-26, with the decisions in
[decisions.md](decisions.md). Journal: [decision-journal.md](decision-journal.md).

## Mission start, and after every compaction

1. Read `~/.claude/docs/reference/autonomous-execution.md`, this file, the journal, then the first open batch.
2. `git branch --show-current` prints `chore/solo-issues`. Every edit is made in this worktree.
3. The issue queue of this repository must not run meanwhile: it shares `../elk-oracle` and its caches.

## Batches

| Batch | Issue | Status |
| ----- | ----- | ------ |
| [batch-1](batch-1/overview.md) | #250 dependency advisories | [x] |
| [batch-2](batch-2/overview.md) | #211 one shared Dump and Encoder | [x] |
| [batch-3](batch-3/overview.md) | #254 Graphviz end to end | [ ] |
| [batch-4](batch-4/overview.md) | #194 mutant tables | [ ] |

## Quality gates, before each commit

| Command | Pass | On failure |
| ------- | ---- | ---------- |
| `npm run format:check` | exit 0 | fix and rerun |
| `npm run typecheck` | exit 0 | fix and rerun |
| `npm run complexity` | exit 0 | fix and rerun |
| `npm run coverage` | exit 0 | fix and rerun; at a load above the core count, wait and rerun first |
| `npm run codeql` | exit 0 | fix and rerun; never two at once in one worktree |
| `git status --short` | only the batch's files | stop the issue |

## Commits and hand-over

One local commit per issue, unsigned (`git -c commit.gpgsign=false commit`): signing needs the maintainer's PIN.
Subjects use `chore`, `test` or `docs`, never `feat` or `fix`, so a merge publishes nothing. At the end the maintainer
runs one script that re-creates the four commits signed, pushes, and opens one PR to merge with a merge commit. The
agent does not push, merge, rebase or open PRs.

## Stop the issue and go on to the next

- A ref or a sweep result changes in #211.
- An existing expected value would have to change (AD-13).
- The same gate fails twice after a fix.
- Files outside the issue's scope are needed.

## Stop everything

- `main` is red at the start, or #250 breaks the test tooling.

## Go on alone

- Helper names, test layout, the number of mutants run at once, waiting for load.
- A port defect found by #194 is recorded and drafted for the maintainer to file. It is not fixed here.

## Operational readiness

No runtime operation, public API or `src/` behaviour changes, so there is nothing to observe or roll out. Each commit is
reversible by reverting it alone.
