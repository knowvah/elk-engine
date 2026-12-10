<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: run-lines-name-scripts (auto-confirmed at planning, 2026-11-27)

These follow the queue form. A stop that blocks only part of the work works like this: check the standing rulings
first, then run `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and
finish the rest. A stop that blocks the whole mission works like this: journal it, commit the work as a temporary
commit, and end with the driver's halted line, putting the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** This means any write outside the README's file table and `$TMPDIR`. Examples:
   a code line (not a comment) of any recorder; any file under `test/golden/refs/`; `~/git/knowvah/elk`,
   `~/git/knowvah/elk-oracle`, `~/.claude`, the main checkout, or another repository.
2. **Baseline does not reproduce.** In T1, the unedited scripts do not write all six refs `cmp`-identical. Enter
   diagnosis mode: this is a discrepancy before any edit. Check the JDK (21.0.1), the Guava bundle versions and the
   oracle commit first. Halt with what was ruled out, because this mission's proof cannot be made.
3. **A decision contradicted.** D1's guard fires (#183 approved, or #134 `queue:subsumed`). Or D2-D5 cannot be
   followed as written.

## Partial stops (file and finish the rest)

4. **An edited recorder does not reproduce its ref** (AD-13). Follow [D4](decisions.md#d4): revert that recorder's
   header edit, record the diagnosis in the journal, and file `needs-ruling` (`cause:tooling`). Never regenerate a
   ref, and never add a JVM flag.

## Mechanics

5. **Repeated failure.** The same gate fails twice in a row after fix attempts, or one location is edited three times
   in a row for the same check: halt that task, with the diagnosis so far. A vitest "timed out in 5000ms" under load
   that passes when its file is rerun alone does not count.
6. **Load.** Before the JVM runs and the full suite, check `uptime`. Above 12, wait. Run under `nice -n 10`, detached,
   and poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- The exact wording of the two `// Run:` lines, the two script headers, the `elk-upgrade.md` sentence and the
  `translation-rules.md` parenthesis, within D2.
- Keeping the 120-column wrap of the surrounding comments.
- A `follow-up` issue (one `cause:` label, not `queue:ready`) for any defect or cleanup found outside #134, after
  searching open issues first. D5's issue is one of them.
