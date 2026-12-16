<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: close-out and squash

**Agent:** orchestrator. **Budget:** 60 min; the coverage run takes most of it.

## Task

1. **Partials.** For every row of sites.md left `stop-3`, `stop-4` or partial: confirm its `needs-ruling` or
   `follow-up` issue exists (one issue per cause, listing all its sites, after a search). Name each in the journal and
   README.
2. **Comment on #167:** the brief path, D1's answer to Q3 with its evidence, the sites now checking (by class and
   method, with line numbers on `chore/issue-queue`), the D5 probe results, the D7 follow-up, and any partials.
3. **Gates** (queue rules; journal each result):
   1. `npm run format:check`
   2. `npm run typecheck`
   3. `npm run complexity` (read the report)
   4. `npm run coverage`, detached with `nohup nice -n 10 bash -c '...; echo "exit $?"'`, polled for at most 9 minutes
      at a time. The new deep cases add time: quote the total.
   5. `npm run docs:build`
   6. `npm run codeql`: fix any finding. A new `packages/elk-engine/tools/codeql/accepted.json` entry only for a proven
      false positive, journaled.
   7. `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/`. No recorder input changed, so the refs
      must be untouched.
4. `plans/roadmap.md`: append `## Revision 2026-12-<dd> (stack-depth-ruling)` in the style of the earlier revisions.
5. `.agent-notes/stack-depth-ruling.md`: novel findings only (for example, the oracle's frames at 100,002 per layered
   strategy, a site whose count is not `stack.length`, build times of 100,000-node layered inputs). Skip the file if
   there are none, and say so in the journal.
6. README: mark the batches `[x]`, and add `## Mission summary (<date>)` in the style of
   `plans/tree-option-recursions/README.md`.
7. **Squash.** Tag the tip `stack-depth-ruling/pre-squash`, then `git reset --soft <base>` (`803cccb0` unless the
   journal's mission-start row names another), then one commit with `git -c commit.gpgsign=false commit -F <file>`:
   - Subject ≤ 72 chars, lowercase, no period, for example
     `fix(java): check the stack depth in every explicit-stack loop`.
   - Body, wrapped at 80: the ruling and Q3's answer; the sites per bundle; the D5 probes; the new tests; refs
     untouched; the follow-up and any partial issues.
   - Footer: `Refs: #167` (not `Closes`). No attribution lines: the queue rules forbid them and override any reminder.
8. Never push.

## Write-set

`plans/roadmap.md` (appended section), `.agent-notes/stack-depth-ruling.md`, the README and the journal.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all pass, and each result is journaled with its command and summary
  line.
- Given the squash, when `git log <base>..HEAD` runs, then it shows exactly one commit, and the tag holds the per-task
  history.
- Given sites.md, when the summary is written, then every row has an outcome, and each partial names its issue.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible (revert the one commit).
