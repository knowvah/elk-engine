<!-- SPDX-License-Identifier: EPL-2.0 -->

# per-file-coverage-gate: mission brief (issue #146)

## Objective

`npm run coverage` checks only the totals, which are near 99%, so a new file can land with little coverage and the gate stays
green. This mission adds a per-file gate at 90% on lines, statements, branches and functions, with a committed baseline for the
151 files that are below it today. Each entry holds the file's current values and a reason. Values only go up, and an unlisted
file never gets an entry. Files without statements stop printing as 0% in the text report.

Exit: `npm run coverage` fails on a drop below the baseline and on an unlisted file below 90; it is green in the worktree and in
a clean clone; tests prove the ratchet; every `needs-evidence` entry names an open follow-up issue; queue gates 1-7 are green;
one squashed commit carries `Refs: #146`; #146 has a comment and stays open.

**Not in this mission:** tests for the low files (the follow-ups' work); any change to `src/`, `tools/melk/`, an existing test, a
ref, a vector or a recorder; the four global thresholds and the coverage `include`; the CI command; `docs-site/` (D7).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md) and
   `gh issue view 146 --comments`.
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add per-file-coverage-gate mission brief`, `git -c commit.gpgsign=false`). Journal the squash base: the driver's
   base if the prompt names one, else that commit's parent (`81cf06b9` at planning).
4. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `81cf06b9`.
5. The oracle is not used. The Java at `~/git/knowvah/elk` is read at the pin (`git -C ~/git/knowvah/elk show 8bca22f4:<path>`).
   A bare `cd` there moves the session's working directory.

## Batches

| Batch                          | Tasks                                                                     | Status |
| ------------------------------ | ------------------------------------------------------------------------- | ------ |
| [batch-1](batch-1/overview.md) | T1 the check, T2 and T3 the classification, T4 the follow-up issues       | [x]    |
| [batch-2](batch-2/overview.md) | T5 baseline and wiring, T6 documents, T7 close-out and squash             | [x]    |

All tasks run inline, in sequence. T2 and T3 write one document, T4 needs their groups, and T5 needs T4's issue numbers.

## Blast radius

No data model, API contract or service dependency changes; the published package does not change. `npm run coverage` gets a new way
to fail, on CI too. Engine paths are relative to `packages/elk-engine/`.

| File                                                                  | Action                                   | Task   |
| --------------------------------------------------------------------- | ---------------------------------------- | ------ |
| `tools/coverage-gate/check.ts`                                        | Create                                   | T1     |
| `test/coverage-gate/check.test.ts`                                    | Create                                   | T1     |
| `plans/per-file-coverage-gate/classification.md`                      | Create                                   | T2-T4  |
| GitHub: follow-up issues, comments on existing ones                   | Create                                   | T4     |
| `tools/coverage-gate/baseline.json`                                   | Create (151 entries expected)            | T5     |
| `tools/coverage-gate/run.sh`                                          | Modify (run the check after vitest)      | T5     |
| `vitest.config.ts` (root)                                             | Modify (`skipEmpty`)                     | T5     |
| `test/coverage-gate/baseline.test.ts`, `test/coverage-gate/run.test.ts` | Create                                 | T5     |
| `CONTRIBUTING.md`, `docs/conformance.md`, `docs/architecture/overview.md` | Modify                               | T6     |
| `.github/workflows/ci.yml`                                            | Modify (comment only)                    | T6     |
| `plans/roadmap.md`, `.agent-notes/`, this brief, the journal          | Append/Create                            | T7     |

Issue versus code found at planning: the issue counts 146 low files of 1,422 on `55a11710`; `81cf06b9` has 151 of 1,481. Several
percentages in the issue's table still hold, but take every value from a new recording. The issue's table also writes lines as
`1/21`; the baseline holds percentages (D2).

## Operational readiness

Observability, scalability and on-call: N/A (a developer gate). The check reads two JSON files, so the run time does not change.
Likely failures: coverage that differs between environments (D3 removes it), and a vitest or Node upgrade that counts differently.
In the second case the new values are recorded again in a clean clone and journaled by the mission that upgrades. Rollback:
reversible by reverting the commit. Backwards compatibility: unaffected.

## Quality gates

After each task run `npx prettier --check <changed files>`, and after T1 and T5 `npm run typecheck` and
`npx vitest run packages/elk-engine/test/coverage-gate packages/elk-engine/test/architecture`. T7 runs queue gates 1-7 from the
repository root:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: empty, no recorder input changes
```

`npm run complexity` measures only `src/` by default; run `npm run complexity -- tools/coverage-gate` too. `npm run coverage` is
sensitive to other load on this machine: check `uptime` first and wait while it is above 12. Never raise a timeout to get green.

## Landing

Subject: `ci(coverage): gate every file at 90% with a ratchet baseline` (60 characters). The body says why: the totals hide a file
with little coverage; the baseline is a list of debts that can only shrink; the values come from a clean clone because that is what
CI can reach. Footer `Refs: #146`, no attribution lines (queue rule). Tag `per-file-coverage-gate/pre-squash`,
`git reset --soft <base>`, one `git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[low-files.md](low-files.md) · [diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-13)

All seven tasks are done; none is blocked.

- `npm run coverage` fails on any file below 90%, or below its entry in `tools/coverage-gate/baseline.json`. The worktree and a clean
  clone both pass with nothing reported.
- The baseline has 151 entries: 85 `unreachable`, 3 `debug-only`, 63 `needs-evidence`. [classification.md](classification.md) has the
  reason for each file.
- Filed: #226 to #233 for the missing tests, #234 for two entry guards that fail open through a symlink. Comments on #156 and #180.
- Departures, in the journal: `docs/architecture/overview.md` was left alone, because an edit makes 23 translations stale; the entry
  guard of `check.ts` was fixed after it was found to skip the check in a clone under `$TMPDIR`.
- The review after landing made the check stricter about its own input and added a report of raised values; see the `review` rows of the
  journal.
- For the maintainer: to make a `reached` or `gone` entry fail the gate, change the line that sets `ok` in `check.ts` (D4).
