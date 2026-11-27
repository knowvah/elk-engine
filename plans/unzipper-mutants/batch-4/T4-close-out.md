<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: close-out

## Write-set

`plans/roadmap.md` (append only), `plans/unzipper-mutants/README.md` (mission summary at the end, batches `[x]`),
`plans/unzipper-mutants/{mutants,decision-journal}.md`, `.agent-notes/unzipper-mutants.md`,
`tools/codeql/accepted.json` (only for an accepted finding, journaled).

## Steps

1. **D8.** Build the class list from `plans/layered-labels/batch-8/T17{a,b}-*.md` and `unreached.md:9,20`, with port
   files, NLOC, a rough decision-point count and the reaching rows; search open issues for each class
   (`gh issue list --state open --search "<class>"`), then file one issue with labels `follow-up` and
   `cause:evidence-gap` (not `queue:ready`), titled like "evidence: mutant tables for the remaining 7f2 T17a/T17b
   classes". Include this mission's measured per-mutant time and the share of row-equivalent survivors that died.
2. Queue gates 1-7 (README "Quality gates"); journal each with its numbers. Gate 7: `git diff --stat <base> --
   test/golden/refs/` lists nothing, or only `layered-labels.json`; rerun T2's append-only script against the final
   tree and journal it.
3. File `follow-up` issues (one `cause:` label each, not `queue:ready`) for anything else found outside #125.
4. Append `## Revision <date> (unzipper-mutants)` to `plans/roadmap.md` in the form of earlier revisions: the table
   (counts by verdict), rows added, the ref change or none, the V2 proof, the D8 decision and issue, the `../elk` log
   check, issues filed, and that the open row "#125 (`follow-up`): 7f2's T17b survivors U3/U4…" of the
   label-switcher-mutants revision (`plans/roadmap.md:2356`) is answered. Never edit an earlier line.
5. `.agent-notes/unzipper-mutants.md` for anything novel (template of `~/.claude/rules/memory.md`); if nothing is
   novel, journal that.
6. Mission summary at the end of `README.md`; mark batches `[x]`. Squash per README "Landing"; journal the tag and the
   commit. Comment on #125 with the summary and the issues filed (do not close it).

## Acceptance criteria

- Given gates 1-7, when T4 ends, then all are green and journaled with their numbers (test counts, the four coverage
  percentages, typedoc warning count, CodeQL result, ref diff stat).
- Given D8, then exactly one follow-up issue (or a comment on an existing one) lists the remaining classes.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #125`, and the tag
  `unzipper-mutants/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
