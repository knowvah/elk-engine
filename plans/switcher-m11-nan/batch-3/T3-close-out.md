<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

`docs/conformance.md` (one bullet after the #125 bullet near `:1595`), `plans/roadmap.md` (append only),
`plans/switcher-m11-nan/README.md` (mission summary at the end, batches `[x]`), the journal,
`.agent-notes/switcher-m11-nan.md`, `tools/codeql/accepted.json` (only for an accepted finding, journaled).

## Steps

1. `docs/conformance.md`: after the bullet "Issue #125 (2026-11-26, `plans/unzipper-mutants/`) …", add a bullet
   "Issue #129 (<date>, `plans/switcher-m11-nan/`)": a direct case with a Java-derived expected value kills M11, the
   open mutant of the #48 bullet; the switcher's table is now 27 killed, 2 equivalent, 0 open; no ref change. Edit no
   earlier bullet.
2. Queue gates 1-7 (README "Quality gates"); journal each with its numbers (test counts, the four coverage
   percentages, typedoc warning count against the base's, CodeQL result, gate 7's empty diff).
3. File `follow-up` issues (one `cause:` label each, not `queue:ready`) for anything found outside #129, after
   searching open issues first.
4. Append `## Revision <date> (switcher-m11-nan)` to `plans/roadmap.md` in the form of earlier revisions: source
   (#129, #123's ruling), the case and its input, the expected value and its Java lines, the D4 correction, the
   scratch run, the new totals, and that the open row "Open: M11 (#123, `needs-ruling`)" of the label-switcher-mutants
   revision (`plans/roadmap.md:2340`) is answered; the `../elk` log check; issues filed. Never edit an earlier line.
5. `.agent-notes/switcher-m11-nan.md` for anything novel (template of `~/.claude/rules/memory.md`); if nothing is
   novel, journal that.
6. Mission summary at the end of `README.md`; mark batches `[x]`. Squash per README "Landing"; journal the tag and the
   commit. Comment on #129 with the summary, the D4 correction and the issues filed, and on #123 that M11 is killed
   by #129's case on `chore/issue-queue` (close neither).

## Acceptance criteria

- Given gates 1-7, when T3 ends, then all are green and journaled with their numbers, and gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, with footer lines `Refs: #129` and `Refs: #123`, and the
  tag `switcher-m11-nan/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, `docs/conformance.md` and `plans/label-switcher-mutants/`, then only appended lines differ
  from the base.
- Given `git diff --stat <base> -- src/`, then only the new test file is listed.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
