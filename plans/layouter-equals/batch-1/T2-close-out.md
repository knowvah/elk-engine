<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: gates, records and squash

**Owner:** orchestrator. **Budget:** 40 min (most of it the coverage run).

## Write-set

- `plans/roadmap.md` (an appended `## Revision <date> (layouter-equals)` section; no earlier line changes)
- `.agent-notes/layouter-equals.md` (new, only for novel observations; otherwise journal "no novel discoveries")
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: check `uptime`, start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules).
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a proven false positive, journaled.
   - Gate 7: no recorder input changed (D4). `git diff --exit-code <base> -- test/golden/refs/` must be clean.
2. Comment on #120 with what landed:
   - the two cases and their red/green lines;
   - the fix line;
   - the D3 comment change;
   - the correction to "No in-scope bundle reads it": `JsonMetaDataConverter.toJsonCategory` reads it, and no
     single-registration output changes;
   - the gates.

   Leave the labels: the issue closes when the branch merges.
3. Comment on #185: its #120 acceptance item has landed on `chore/issue-queue` (cite the squashed commit). #121 stays
   open as the rest of the umbrella. Change no label.
4. Append the roadmap revision, in the shape of the earlier revisions.
5. Write `.agent-notes/layouter-equals.md` if anything novel was found.
6. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/issue457-runner/README.md`.
7. Write-set check: `git diff --name-status <base>` lists only the README table's files plus the brief itself. Journal it.
8. Tag the tip `layouter-equals/pre-squash`. Then run `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `fix(core): compare category layouters by java equals`.
   - Body:
     - why: Java's `contains` compares by `LayoutAlgorithmData.equals` (ids), the port's `includes` by identity, so a
       repeated registration listed an algorithm twice;
     - the oracle evidence (layouters=1 after the second registration, the first instance kept);
     - the two tests;
     - the guard comments now citing `PlainJavaInitialization`'s flag;
     - gates 1-7.
   - Footer: `Refs: #120`. No attribution lines (queue rule).
9. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `layouter-equals/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.
