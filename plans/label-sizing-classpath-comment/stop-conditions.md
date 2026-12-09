<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: label-sizing-classpath-comment (auto-confirmed at planning, 2026-12-09)

These follow the queue form. A stop that blocks only part of the work: check the standing rulings first, then run
`gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and finish the rest.
A stop that blocks the whole mission: journal it, commit the work as a temporary commit, and end with the driver's
halted line, putting the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** Any write outside the README's file table and `$TMPDIR`. Examples: a code line
   (not a comment) of any script or recorder; any file under `test/golden/refs/`; the oracle's sweep file;
   `~/git/knowvah/elk`, `~/git/knowvah/elk-oracle`, `~/.claude`, the main checkout, or another repository.
2. **Baseline does not reproduce.** In T1, the unedited script does not give all three outputs `cmp`-identical. Enter
   diagnosis mode: this is a discrepancy before any edit. Check the JDK (21.0.1), `oracle-build.json` (commit,
   patches, `builtAt`), the models repo sha (`ac5af2ba…`) and the p2 bundle versions first. Halt with what was ruled
   out, because the mission's proof cannot be made.
3. **A decision contradicted.** D1's guard fires (#183 approved, or #136 `queue:subsumed`), or D2-D5 cannot be
   followed as written.

## Partial stops (file and finish the rest)

4. **The edited tree does not reproduce an output** (AD-13). Follow [D4](decisions.md#d4). Never regenerate a ref or
   the sweep file, and never add a JVM flag.

## Mechanics

5. **Repeated failure.** The same gate fails twice in a row after fix attempts, or one location is edited three times
   in a row for the same check: halt that task, with the diagnosis so far. A vitest "timed out in 5000ms" under load
   that passes when its file is rerun alone does not count.
6. **Load.** Before the JVM runs and the full suite, check `uptime`. Above 12, wait. Run under `nice -n 10`; long runs
   detached, polled in the foreground for at most 9 minutes at a time. Right after a coverage or docs run the load can
   stay high from desktop indexers (`.agent-notes/run-lines-name-scripts.md`); that still counts.

## Push-forward (decide and journal, do not stop)

- The exact wording and wrap of the new sentence (within D2, ≤ 120 columns like its neighbours) and of the
  `alg-layered.md` cell (within D5).
- The commit subject, within the Conventional Commits limits.
- A `follow-up` issue (one `cause:` label, not `queue:ready`) for any defect or cleanup found outside #136, after
  searching open issues first.
