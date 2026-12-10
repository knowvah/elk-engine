<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: close-out

## Write-set

- `plans/roadmap.md` (append only).
- `plans/run-lines-name-scripts/README.md` (mission summary at the end, batches `[x]`).
- The journal.
- `.agent-notes/run-lines-name-scripts.md`.
- `tools/codeql/accepted.json`, only for an accepted finding, journaled.

## Steps

1. Run queue gates 1-7 (README "Quality gates"), and journal each one with its numbers: test counts, the four coverage
   percentages, the typedoc warning count against the base's, the CodeQL result, and gate 7's empty diff. Gate 7's
   rerun scope is [D3](../decisions.md#d3): T2's cold proof covers it. Journal that the `vc_run` cache digest has
   changed.
2. [D5](../decisions.md#d5): search with `gh issue list --state open --search "java-foundations"`. Unless an open
   issue covers it, file one `follow-up` issue with label `cause:stale-doc` (not `queue:ready`). It should say that
   `docs-site/guide/java-foundations.md:32` names `JavaVectors.java` and `GuavaVectors.java` without their scripts,
   and that the page has 23 translations. File any other finding outside #134 the same way, after searching first.
3. Append `## Revision <date> (run-lines-name-scripts)` to `plans/roadmap.md`, in the form of earlier revisions (the
   last at planning was `elk-pin-reader`, `:4866`). Include: the source (#134, from #96 D3); the six sites edited and
   why three were added (D2); the T1 and T2 `cmp` results; no ref change; the cold vector cache (D3); D1 (run alone,
   with #183 pending); the `../elk` log check; the issues filed. Never edit an earlier line.
4. Write `.agent-notes/run-lines-name-scripts.md` for anything novel, using the template of
   `~/.claude/rules/memory.md`. If nothing is novel, journal that.
5. Add the mission summary at the end of `README.md`, and mark the batches `[x]`. Squash per README "Landing", and
   journal the tag and the commit. Comment on #134 with the summary and the issues filed. Do not close it (the queue
   closes issues on merge). Add one comment on #183 saying that its #134 item is done on `chore/issue-queue`, with the
   squash sha.

## Acceptance criteria

- Given gates 1-7, when T3 ends, then all are green and journaled with their numbers, and gate 7's diff is empty.
- Given the branch, then exactly one commit sits on the base, with footer `Refs: #134`, and the tag
  `run-lines-name-scripts/pre-squash` holds the per-task history.
- Given `git diff --stat <base>`, then only the README's file table is listed (plus `tools/codeql/accepted.json` if
  journaled), and nothing under `test/golden/refs/` or `src/`.
- Given `plans/roadmap.md`, then only appended lines differ from the base.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the squashed commit.
