<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

- `plans/roadmap.md` (append only).
- `plans/label-sizing-classpath-comment/README.md` (mission summary at the end, batches `[x]`).
- The journal.
- `.agent-notes/label-sizing-classpath-comment.md`.
- `packages/elk-engine/tools/codeql/accepted.json`, only for an accepted finding, journaled.

## Steps

1. Run queue gates 1-7 (README "Quality gates") and journal each with its numbers: test counts, the four coverage
   percentages, the typedoc warning count against the base's, the CodeQL result, and gate 7's empty diff. Gate 7's
   rerun scope is [D3](../decisions.md#d3), covered by T2's cold proof. Journal the old and new `vc_inputs_digest`.
2. File any finding outside #136 as one `follow-up` issue with one `cause:` label (not `queue:ready`), after
   `gh issue list --state open --search "<file or symbol>"`.
3. Append `## Revision <date> (label-sizing-classpath-comment)` to `plans/roadmap.md`, in the form of earlier revisions
   (the last at planning was `alg-common-hashcode-compile`, `:4963`). Include: the source (#136, from #97 D2); the two
   sites and why D5 added the second; the T1 and T2 `cmp` results; no ref change; the cold vector cache (D3); D1 (run
   alone, #183 pending); the `../elk` log check; issues filed. Never edit an earlier line.
4. Write `.agent-notes/label-sizing-classpath-comment.md` for anything novel (template in `~/.claude/rules/memory.md`).
   If nothing is novel, journal that.
5. Add the mission summary at the end of `README.md` and mark the batches `[x]`. Squash per README "Landing" and
   journal the tag and the commit. Comment on #136 with the summary and any issues filed; do not close it. Add one
   comment on #183 saying that its #136 item is done on `chore/issue-queue`, with the squash sha.

## Acceptance criteria

- Given gates 1-7, when T3 ends, then all are green and journaled with their numbers, and gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #136`, and the tag
  `label-sizing-classpath-comment/pre-squash` holds the per-task history.
- Given `git diff --stat <base>`, then only the README's file table is listed (plus `accepted.json` if journaled), and
  nothing under `test/golden/refs/` or `src/`.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
