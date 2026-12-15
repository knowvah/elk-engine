<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: close-out and squash

**Agent:** orchestrator. **Budget:** 75 min; the coverage run takes most of it.

## Task

1. **Follow-up issue.** File one with `gh issue create --label follow-up --label <one cause label>`, never
   `queue:ready`, and search first. It lists every configuration left partial (with the depth it reached and its next
   frame), every `follow-up` row of sites.md, and the D2 `verbatim` sites only if a doc now names them as open. Skip it
   if there is nothing to list. Name it in the README and the journal.
2. **Comments.**
   - On #166: the brief path, the configurations with `D_oracle`, the converted sites and test files, and the follow-up
     issue, if any.
   - On #167: the new `checkStackDepth` call sites, with their line numbers on `chore/issue-queue`, for Q3 (D7).
3. **Gates** (queue rules; journal each result):
   1. `npm run format:check`
   2. `npm run typecheck`
   3. `npm run complexity` (read the report)
   4. `npm run coverage`, detached with `nohup nice -n 10 bash -c '...; echo "exit $?"'`, polled for at most 9 minutes
      at a time
   5. `npm run docs:build`
   6. `npm run codeql`: fix any finding. A new `packages/elk-engine/tools/codeql/accepted.json` entry is allowed only
      for a Java-faithful twin or a proven false positive, and is journaled. #67 accepted one, for the `EadesRadial`
      twin.
   7. `git diff --exit-code caa9e037 -- packages/elk-engine/test/golden/refs/`. No recorder input changed, so the refs
      must be untouched.
4. `plans/roadmap.md`: append `## Revision 2026-12-<dd> (tree-option-recursions)` in the style of the earlier revisions.
5. `.agent-notes/tree-option-recursions.md`: novel findings only. Examples: the core monitor chain as a hidden
   recursion, which configurations the oracle could not reach, and timings per configuration.
6. README: mark the batches `[x]`, and add `## Mission summary (<date>)` in the style of
   `plans/tree-recursion-depth/README.md`.
7. **Squash.** Tag the tip `tree-option-recursions/pre-squash`, then run `git reset --soft <base>` (`caa9e037` unless
   the journal's mission-start row names another). Then make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject, ≤ 72 chars, lowercase, no period, for example
     `fix(trees): convert the option-gated recursions to explicit stacks`.
   - Body, wrapped at 80: the sites converted per bundle (and core, if T5 ran); per algorithm `D_oracle`, the oracle
     compare and D5 byte identity; the twin tests; refs untouched; the follow-up issue, if any.
   - Footer: `Refs: #166` (not `Closes`). No attribution lines: the queue rules forbid them and override any reminder.
8. Never push.

## Write-set

`plans/roadmap.md` (appended section), `.agent-notes/tree-option-recursions.md`, the README and the journal.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all pass, and each result is journaled with its command and summary
  line.
- Given the squash, when `git log <base>..HEAD` runs, then it shows exactly one commit, and the tag holds the per-task
  history.
- Given the 17 configurations, when the summary is written, then each has a status: done, or partial with its issue.

**Observability:** N/A. **Rollback:** Reversible (revert the one commit).
