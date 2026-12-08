<!-- SPDX-License-Identifier: EPL-2.0 -->

# monorepo-layout: mission brief (PR 1 of 2)

## Objective

Move the `@knowvah/elk-engine` package from the repository root into `packages/elk-engine/` and make the root a
private npm-workspaces root, **with no behaviour change**: same package name, same 72 exports, byte-identical tarball,
same `v<version>` tag line (last `v1.1.2`), same gate commands run from the root, same AD-15 default directories.

Why: PR 2 adds `packages/elk-svg` (`@knowvah/elk-svg`, the SVG renderer promoted from
`docs-site/.vitepress/theme/elkSvg.ts`), a docs-site playground, and release wiring with **semantic-release-monorepo**,
which assigns commits to a package by the paths they touch. A package at the repo root would claim every commit, so the
engine moves first, in its own PR.

**Not in this mission:** anything of PR 2 (no `packages/elk-svg`, no playground, no semantic-release-monorepo
dependency); any change to engine behaviour, refs, vectors or goldens; any edit to existing `plans/**` beyond the AD-18
append; rewriting `src/…` paths in prose (decision D7); the untracked `.claude/` tooling (listed for the maintainer in
T8's hand-off).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md)
   and `.agent-notes/monorepo-layout-planning.md`.
3. Branch: `git switch -c chore/monorepo-layout main` (planning saw `main` at `2459b0da`). Commit this brief first:
   `git add plans/monorepo-layout .agent-notes/monorepo-layout-planning.md` and
   `git commit -m "docs(plans): add monorepo-layout mission brief"`. Never `git add -A`: the tree holds unrelated
   untracked files (`.agent-notes/elk-fork-queue-2026-11.md`, `.agent-notes/issue-queue-triage.md`, `.claude/`).
4. Journal the start (branch, base sha, baseline numbers from [planning](decision-journal.md)).
5. Find the first batch below marked `[ ]`, read its `overview.md`, resume at its first incomplete task.

## Commit types (semantic-release)

PRs land as **merge commits**, so every task commit reaches `main`. The engine's semantic-release releases on `feat`,
`fix` and breaking changes: **every commit of this mission uses `chore`, `refactor`, `test`, `docs` or `ci`.** Format:
`~/.claude/rules/commits.md`, with the harness attribution trailer.

## Quality gates

After each task: the task's own tests (`npx vitest run <files>`), `npm run typecheck`, `npx prettier --check <changed
files>`. T5 and T8 run the full set and journal each:

```bash
npm run format:check && npm run typecheck && npm run complexity      # never trust plain lizard's exit code
SWEEPS="PHASE_SWEEP_DIR=/nonexistent ORDER_SWEEP_DIR=/nonexistent PLACEMENT_SWEEP_DIR=/nonexistent ROUTING_SWEEP_DIR=/nonexistent PIPELINE_SWEEP_DIR=/nonexistent LABELS_SWEEP_DIR=/nonexistent LOOPS_SWEEP_DIR=/nonexistent COMPOUND_SWEEP_DIR=/nonexistent LABEL_SIZING_SWEEP_DIR=/nonexistent"
env $SWEEPS npm run coverage -- --reporter=dot --reporter=json --outputFile.json=$TMPDIR/<task>.json   # 90/90/90/90
npm run codeql                                                       # accepted.json unchanged (D5)
npm run docs:build && npm run docs:linkcheck
npm run publish:check && npm run pack:smoke
git diff --exit-code main -- '*/golden/refs/**' 'test/golden/refs/**'   # refs move, never change (rename-only)
```

The suite takes ~5-20 minutes depending on load; start it detached and wait for the notification. Compare totals with
the baseline in the journal: the test count is moved, never lost (stop 7).

## Stop conditions and push-forward

See [stop-conditions.md](stop-conditions.md). Most likely to fire: 1 (tarball differs, e.g. a sourcemap path) and
6 (semantic-release dry run). **Never run `npx semantic-release` without `--dry-run`.**

## Batch progress

| Batch | Name | Tasks | Depends on | Status |
| ----- | ---- | ----- | ---------- | ------ |
| [1](batch-1/overview.md) | Pre-move: baseline, ADR, REPO_ROOT helpers, docs-site tests | T1, T2, T3, T4 | — | [ ] |
| [2](batch-2/overview.md) | The move (one atomic commit) | T5 | 1 | [ ] |
| [3](batch-3/overview.md) | Release wiring; documentation | T6, T7 | 2 | [ ] |
| [4](batch-4/overview.md) | Final gates, journal, PR body, hand-off | T8 | 3 | [ ] |

## Execution model

Recommended executor: `fable`. All tasks inline and sequential: every task writes shared files (`package.json`,
vitest/tsconfig, `plans/`), so no task runs as a parallel subagent (`~/.claude/rules/parallelism.md`). One commit per
task.

## Landing

Push `chore/monorepo-layout` and open the PR only if the maintainer asks (T8 writes the body to
`plans/monorepo-layout/pr-body.md`). Title `chore: move the engine into packages/elk-engine` (non-releasing type). Merge
strategy: merge commit (mission branch, per-task commits referenced by the journal).

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/component-map.md](diagrams/component-map.md) · [diagrams/data-flow.md](diagrams/data-flow.md) ·
AD-18 in `plans/elk-engine-skeleton/decisions.md` (written by T2)
