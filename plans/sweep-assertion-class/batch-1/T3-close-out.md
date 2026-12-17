<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: runbook rows, gates, records and squash

**Owner:** orchestrator. **Budget:** 30 min (most of it the coverage run). **Needs:** T1, T2.

## Write-set

- `docs/architecture/alg-layered-loops.md` (one row in the § 9 failure table) and
  `docs/architecture/alg-layered-compound.md` (one row in the § 10 failure table): "A throws case reports `port threw
  AssertionError`" | the sweep's mismatch line | "a Java `assert` the port runs (the suite runs with assertions on, the
  oracle sweep without `-ea`) fails before the Java's throw site: diagnose it as a port defect, unless the Java's `assert`
  fails under `-ea` too (R2)". Prose only; no count changes.
- `plans/roadmap.md` (an appended `## Revision <date> (sweep-assertion-class)` section; no earlier line changes)
- `.agent-notes/sweep-assertion-class.md` (only for novel observations; otherwise journal "no novel discoveries")
- this mission's journal, and the README's batch table and mission summary

## Steps

1. Add the two runbook rows; keep each table's column alignment as prettier leaves it.
2. Run queue gates 1-7 in order, and journal each result as a `gate` row.
   - Gate 4: start `npm run coverage` detached under `nice -n 10`, and poll it (queue rules). The test count rises by the
     new helper tests only; the two sweeps stay skipped there.
   - Gate 6: fix any new CodeQL finding on a touched line. Accept one only as a proven false positive, journaled.
   - Gate 7: `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` must be clean (D6).
3. Comment on #181 with what landed and the T2 evidence (summary lines, mutant counts). Leave the labels.
4. Append the roadmap revision, in the shape of the earlier revisions (latest: `internal-node-model-utils-ctor`).
5. Write `.agent-notes/sweep-assertion-class.md` if anything novel was found.
6. Fill the README's batch table, and add a `## Mission summary (<date>)` section in the shape of
   `plans/internal-node-model-utils-ctor/README.md`'s.
7. Tag the tip `sweep-assertion-class/pre-squash`. Then `git reset --soft <base>`, and make one commit with
   `git -c commit.gpgsign=false commit -F <file>`:
   - Subject: `test(corpus): fail a port assertionerror on an oracle-throws sweep case`.
   - Body: why (a restored Java `assert` firing before the Java's throw site passed both sweeps); the ruling of
     2026-12-12; the shared helper and its test; the stride-1 evidence and the mutant; gates 1-7; "no ref, vector or
     golden changed".
   - Footer: `Refs: #181`. No attribution lines (queue rule).
8. Never push.

## Acceptance criteria

- Given the final tree, when gates 1-7 run, then all are green and each has a journal row with its numbers.
- Given the squash, when `git log --oneline <base>..HEAD` runs, then it prints exactly one commit, and the
  `sweep-assertion-class/pre-squash` tag holds the per-task history.
- Given `plans/roadmap.md`, when diffed against the base, then only appended lines appear.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: the one commit can be reverted, and the tag keeps the per-task commits.
