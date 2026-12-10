<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: close-out

## Write-set

`src/alg/layered/p4nodes/bk/ThresholdStrategySimpleThresholdStrategy.ts` (comment text only: `:19-20`, `:236-239`,
`:246-248`), `docs/translation-rules.md:517-518`, `docs/architecture/alg-layered-placement.md:108-110`,
`plans/roadmap.md` (append only), `plans/threshold-space-diagnosis/README.md` (summary at the end, batches `[x]`),
`plans/threshold-space-diagnosis/decision-journal.md`, `.agent-notes/threshold-space-diagnosis.md`,
`tools/codeql/accepted.json` (only for an accepted finding, journaled).

## Steps

1. **D7.** Rewrite the two site comments and the `EPSILON` note. Keep the Java line quoted. Replace "issue #112" with
   the mechanism in one clause and the fork issue, in the form of `BoxLayoutProviderGroup.ts:66-67`. Update the two
   docs the same way. No code token changes: check with `git diff -w --word-diff` that only comment text and prose
   moved. If T1 ended in stop 4, these stay as they are.
2. Queue gates 1-7 (README "Quality gates"). Journal each with its numbers: test counts against the planning baseline
   in `.agent-notes/threshold-space-diagnosis-planning.md` (the count must be equal, since no test is added), the four
   coverage percentages, the typedoc warning count, the CodeQL result, and gate 7's empty diff.
3. File `follow-up` issues (one `cause:` label each, not `queue:ready`) for anything found outside #128. Search first.
4. Append `## Revision <date> (threshold-space-diagnosis)` to `plans/roadmap.md` in the form of earlier revisions:
   the mechanism and origin, the reach result for both sites, the R2 routing and fork issue, that the sites stay
   comments (the #112 ruling), the oracle and `../elk` log checks, issues filed, and "for later missions" notes (the
   shadow-class probe technique, if it worked). Never edit an earlier line.
5. `.agent-notes/threshold-space-diagnosis.md` for anything novel (template of `~/.claude/rules/memory.md`). The
   shadow-class probe recipe is a candidate. If nothing is novel, journal that.
6. Mission summary at the end of `README.md`; mark batches `[x]`. Squash per README "Landing"; journal the tag and the
   commit. Comment on #128 with the summary, the fork issue and any issues filed (do not close it).

## Acceptance criteria

- Given gates 1-7, when T4 ends, then all are green and journaled with their numbers, and the test count equals the
  planning baseline.
- Given `git diff <base> -- src/`, then only comment lines of `ThresholdStrategySimpleThresholdStrategy.ts` differ.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #128`, and the tag
  `threshold-space-diagnosis/pre-squash` holds the per-task history.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit. The fork issue (T3) stays; close it with a comment if the diagnosis is later
found wrong.
