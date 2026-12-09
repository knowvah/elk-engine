<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: final gates and hand-off

## Context

Prove the branch tip meets every acceptance check of T5 and T6 together, record the outcome, and hand the maintainer
what the mission cannot do itself (the untracked `.claude/` tooling, the push, PR 2).

## Write-set

- `plans/monorepo-layout/decision-journal.md` (append), `plans/monorepo-layout/README.md` (batch status, a "Mission
  summary" section as earlier briefs have)
- Create `plans/monorepo-layout/pr-body.md`
- Create `.agent-notes/monorepo-layout.md` (observations template, `~/.claude/rules/memory.md`)

## Steps

1. Full gate block from the branch tip; journal each result with totals against T1.
2. Tarball: rebuild, re-pack, compare with T1 (stop 1).
3. Re-run T6's dry run.
4. `git log --oneline main..` — every subject uses a non-releasing type.
5. Hand-off list in the journal and PR body:
   - Local `.claude/` edits after merge (untracked, not in the PR): `.claude/mission-driver.sh`,
     `.claude/issue-queue-custom/**` (scripts, README, tests), `.claude/elk-queue/{driver.sh,policy.md,tools/*}` —
     every `src/`, `test/`, `tools/` executable path and any `npm run` that assumes the root package; grep
     `-E "(src|test|tools)/"` in those files.
   - Contributors: `npm ci` after pulling.
   - Residual risk (D8): watch the first Release run after a releasable merge; recovery in PUBLISHING.md.
   - PR 2 starting point: `feature/elk-svg-package` rebased on `main`; `packages/elk-svg` from
     `docs-site/.vitepress/theme/elkSvg.ts` and `docs-site/test/elk-svg.test.ts`; semantic-release-monorepo with the
     engine's explicit `tagFormat`; docs-site playground page.
6. PR body: summary, decisions (link AD-18), tarball proof, gate table, hand-off. End with the harness PR attribution
   line.
7. Commit: `docs(plans): close out monorepo-layout mission`. Do not push unless the maintainer asks.

## Acceptance criteria

- Given the branch tip, when all gates run, then all are green, the test total equals T1's, and the tarball matches.
- Given `git log main..`, when listed, then no subject starts with `feat` or `fix` and none has `!`/`BREAKING CHANGE`.
- Given the hand-off, when read, then it lists the `.claude/` files to update and PR 2's starting point.

## Observability / rollback

N/A — no new observable operations. Reversible.
