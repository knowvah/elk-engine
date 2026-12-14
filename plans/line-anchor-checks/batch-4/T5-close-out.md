<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: gates and close-out

## Steps

1. Run gates 1-7 of the [README](../README.md#quality-gates) in order and journal the numbers. No recorder's inputs
   changed, so none is rerun. Journal the test counts before and after (R1), and that the existing assertions of the two
   modified test files are unchanged (`git diff <base> -- <file>` shows removed lines only in comments and imports, or
   where a helper was extended).
2. Append `## Revision <date> (line-anchor-checks)` to `plans/roadmap.md`: the mechanism, what each of #157 and #174
   asked and how it was met, D4's table of places without a check, what the static check cannot see, test counts.
3. Write `.agent-notes/line-anchor-checks.md` with what is new beyond the planning notes. Append a superseding line to
   `.agent-notes/layered-arm-search.md` ("The arm table tool is not a gate, and its table went stale") and to
   `.agent-notes/alg-trees.md` (the 1e-13 claim). Do not edit the old lines.
4. Comment on #207, once: its #157 and #174 parts are on the branch through #186; what remains is #201 and the written
   convention; and any stale prose citation found on the way. Leave its labels.
5. Mark the batches done, write the mission summary in the README, and squash as its Landing section says.

## Acceptance

- Given gates 1-7, then all are green, and refs and recorders are byte-identical to the base.
- Given `git diff --stat <base> -- packages/elk-engine/src`, then `LayeredCompoundSites.test.ts` is the only file.
- Given the squash, then exactly one commit lies on the base, with `Refs: #186` and `Subsumes: #157 #174`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
