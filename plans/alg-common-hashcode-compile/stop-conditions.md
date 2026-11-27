<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: alg-common-hashcode-compile (auto-confirmed at planning, 2026-11-27)

These follow the queue form. A stop that blocks only part of the work works like this: check the standing rulings
first, then run `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and
finish the rest. A stop that blocks the whole mission works like this: journal it, commit the work as a temporary
commit, and end with the driver's halted line, putting the question in the final line.

## Halts (the whole mission)

1. **Writes outside the allowed set.** This means any write outside the README's file table and `$TMPDIR`. Examples:
   `tools/vectors/alg-common-vectors.sh` or any other script; any file under `test/golden/refs/`; `src/`;
   `~/git/knowvah/elk`, `~/git/knowvah/elk-oracle` (outside its scripts' vector cache), `~/.claude`, the main checkout,
   or another repository.
2. **Baseline does not reproduce.** In T1, the unedited recorder does not write `alg-common.json` `cmp`-identical, or
   it compiles under the flag (meaning #135's premise no longer holds). Enter diagnosis mode before any edit: check the
   JDK (21.0.1), the p2 bundle versions printed by the script, and the oracle stamp. Then halt with what was ruled out.
3. **A decision contradicted.** D1's guard fires (a maintainer comment on #135 asks for something else), or D2-D4
   cannot be followed as written. One example: the witness still fails to compile under the flag on the executor's
   machine.

## Partial stops

4. **The edited recorder does not reproduce its ref** (AD-13), in any of T2's three runs. Rerun that mode once more,
   and run the unedited source once from a scratch copy, to separate a flaky run from a text-dependent one. If the
   edited source reliably differs, that is an AD-13 STOP. Revert the edit and record the diagnosis (mechanism, origin,
   chain, ruled out) in the journal. File `needs-ruling` (`cause:tooling`) naming the differing bytes. Since that
   leaves nothing of the mission to land, halt afterwards. Never regenerate the ref, and never pin the flag.

## Mechanics

5. **Repeated failure.** The same gate fails twice in a row after fix attempts, or one location is edited three times
   in a row for the same check: halt that task, with the diagnosis so far. A vitest "timed out in 5000ms" under load
   that passes when its file is rerun alone does not count.
6. **Load.** Check `uptime` before the JVM runs and the full suite. Above 12, wait. Run under `nice -n 10`, detached,
   and poll in the foreground for at most 9 minutes at a time.

## Push-forward (decide and journal, do not stop)

- The exact wording of the one comment line, and how the `for` header wraps, within D2 and the file's 120-column
  style.
- A CodeQL finding on the edited lines: fix it if it is real. Otherwise accept it in `tools/codeql/accepted.json` with
  a reason, and journal it.
- A `follow-up` issue (one `cause:` label, not `queue:ready`) for any defect or cleanup found outside #135, after
  searching open issues first.
