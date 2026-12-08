<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: AD-18, monorepo layout

## Context

The move is structural and expensive to reverse once PR 2 builds on it, and it changes CLAUDE.md's layout rule
(AD-7's `src/` at the repo root), so it needs an ADR (`~/.claude/rules/architecture.md`). Locked decisions live in
`plans/elk-engine-skeleton/decisions.md`; AD-16 and the AD-13 amendment were appended there.

## Write-set

- Append `## AD-18: Monorepo layout` to `plans/elk-engine-skeleton/decisions.md` (append only; nothing above changes)

## Read-set

- [decisions.md](../decisions.md) (all of it)
- `plans/elk-engine-skeleton/decisions.md`: AD-7, AD-8, AD-14, AD-15 and the AD-16 section (format to match)

## Content

Context (PR 2's elk-svg package and semantic-release-monorepo's path-based commit assignment), Decision (D1-D9 in
one line each, linking `plans/monorepo-layout/decisions.md`), Consequences (AD-7 holds inside each package; AD-15
defaults stay repo-relative through `REPO_ROOT`; D7's prose convention, which keeps every `plans/` path valid when read
package-relative), Rollback (revert the merge commit; nothing published by the mission), Amends (AD-7 location, AD-8
fitness scope now per package).

Commit: `docs(decisions): add ad-18 monorepo layout`.

## Acceptance criteria

- Given `plans/elk-engine-skeleton/decisions.md`, when diffed against the base, then the diff is a pure append.
- Given AD-18, when read, then it states context, decision, consequences, rollback and D7's convention.

## Observability / rollback

N/A — no new observable operations. Reversible.
