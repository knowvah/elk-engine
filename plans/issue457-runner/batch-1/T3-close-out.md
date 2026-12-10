<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records and squash

**Owner:** orchestrator. **Budget:** 40 min (most of it the coverage run).

## Write-set

- `plans/roadmap.md` (an appended `## Revision <date> (issue457-runner)` section; no earlier line changes)
- `.agent-notes/issue457-runner.md` (new, only for novel observations; otherwise journal "no novel discoveries")
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: check `uptime`, start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules). The
     deleted harness file must not drop a per-file or total threshold.
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a proven false positive, journaled.
   - Gate 7: T1 changed the recorder's input, and T1 reran it. `git diff --exit-code <base> -- test/golden/refs/`
     apart from `test/golden/refs/java/layered-label-metrics.json` (named by this brief) must be clean.
2. Comment on #118 with what landed: the two recorded sizes, the converted suite, the D3 mapping (one line per case),
   the deleted files, the count deltas, and the gates. Leave the labels: the issue closes when the branch merges.
3. Append the roadmap revision, in the shape of the earlier revisions.
4. Write `.agent-notes/issue457-runner.md` if anything novel was found.
5. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/self-loop-assert-arms/README.md`.
6. Write-set check: `git diff --name-status <base>` lists only the README table's files. Journal it.
7. Tag the tip `issue457-runner/pre-squash`. Then run `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `test(core): run issue457test on the layout-test runner`.
   - Body: why (the Java's `@DefaultConfiguration` labels `n` and `ni`, and the AWT table lacked them); the re-record
     (script, JDK 21.0.1, the two values, 2,321 earlier entries byte-identical, no oracle patch involved); the
     conversion with assertions unchanged; the three ported runner cases; the deleted harness; gates 1-7.
   - Footer: `Refs: #118`. No attribution lines (queue rule).
8. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `issue457-runner/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.
