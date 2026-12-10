<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: gates, records and squash

**Owner:** orchestrator. **Budget:** 45 min (most of it the coverage run).

## Write-set

- `plans/roadmap.md` (an appended `## Revision <date> (forster-null-barycenter)` section; no earlier line changes)
- `.agent-notes/forster-null-barycenter.md` (new, only for novel observations; otherwise journal "no novel discoveries")
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: start `npm run coverage` detached under `nice -n 10` (check `uptime` first), and poll it (queue rules).
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a Java-faithful quirk or a proven false
     positive, journaled.
   - Gate 7: no recorder input changed, so `git diff --exit-code <base> -- test/golden/refs/` must be clean (D5).
2. Comment on #117 with what landed: the `:240` change and its tests, the D2 proofs (one line each), the T2 audit counts
   per class, the fixed sites, the audit issue number, and the gates. Leave the labels: the issue closes when the branch
   merges.
3. Append the roadmap revision, in the shape of the earlier revisions.
4. Write `.agent-notes/forster-null-barycenter.md` if anything novel was found.
5. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/self-loop-assert-arms/README.md`.
6. Write-set check: `git diff --name-only <base>` lists only the README table's files, and the T2 sources named in the
   audit. Journal it.
7. Tag the tip `forster-null-barycenter/pre-squash`. Then run `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `fix(layered): throw java's npe for a null forster barycenter`.
   - Body: why (the Java unboxes `getBarycenter()` at `:240` on every JVM, and the port's `!` carried the null);
     D1's shim call and message source; D2's dominance proof in one sentence; T2's audit result and its fixed sites;
     the audit issue number; gates 1-7; "no ref, vector or golden changed".
   - Footer: `Refs: #117`. No attribution lines (queue rule).
8. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `forster-null-barycenter/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.
