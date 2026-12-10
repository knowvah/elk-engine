<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Context

T1 and T2 landed the processor-scoped rule and its evidence. Two docs still describe the whole-layout rule.

## Task

1. **Docs.**
   - `docs/translation-rules.md` § 6.8, the bullet at about `:524-530`: the replay runners scope the switch to
     `EndLabelPreprocessor` (`withEndLabelProcessorRule` and `layoutWithEndLabelRule`). The routing prefix wraps the one
     entry (`withEndLabelRule`).
   - `docs/architecture/parity-dashboard.md:89-95`: the end-label rule bullet, and the "Diagnostic run" sentence "lays
     it out with every assert off (587 …)". Replace both with the processor scope, plus the D4.4 result and any D5
     fallback rows.
   - Change counts only with evidence (R1), journaled.
2. **Gates 1-7** as the README lists them. Journal each command's result: the counts, the coverage figures, the typedoc
   warnings, CodeQL, and gate 7.
3. **Roadmap.** Append `## Revision 2026-12-<dd> (end-label-rule-scope)` to `plans/roadmap.md`, as earlier revisions
   do. Never edit an earlier line.
4. **Notes.** Write `.agent-notes/end-label-rule-scope.md` for anything novel, for example:
   - that `removeLayoutExecutionListener` forces one controller per run in test helpers;
   - a TDZ import finding.

   If nothing is novel, journal that instead.
5. **README summary.** Add `## Mission summary (<date>)` to this brief's README, and tick the batch rows.
6. **Squash.** Follow README § Landing: tag `end-label-rule-scope/pre-squash`, run `git reset --soft <base>`, and
   make one commit through `-F <file>` with `Refs: #138`.
7. **Comment on #138** with the D4 counts, the D5 outcomes (or "none fired"), and the squash sha. Change no labels.

## Write-set

- `docs/translation-rules.md`
- `docs/architecture/parity-dashboard.md`
- `plans/roadmap.md` (append)
- `plans/end-label-rule-scope/README.md` (summary, checkboxes)
- `plans/end-label-rule-scope/decision-journal.md` (append)
- `.agent-notes/end-label-rule-scope.md` (create)
- `packages/elk-engine/tools/codeql/accepted.json` (only for an accepted finding, journaled)

## Read-set

- `docs/translation-rules.md:510-532`
- `docs/architecture/parity-dashboard.md:80-100`
- The tail of `plans/roadmap.md` (the last revision's format)
- `plans/end-label-rule-scope/decision-journal.md`

## Acceptance criteria

- Given the docs, when a reader looks up the end-label rule, then both docs say that assertions are off only while
  `EndLabelPreprocessor` runs.
- Given gates 1-7, when they run on the final tree, then each is green and journaled.
- Given the branch, when the mission ends, then there is exactly one new commit on the base, with footer
  `Refs: #138`, and the `end-label-rule-scope/pre-squash` tag holds the per-task history.

## Quality bar

Queue gates 1-7. The prose follows the existing docs' register and sentence length.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: the change is docs and plans only.
