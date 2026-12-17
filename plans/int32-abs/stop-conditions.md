<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: int32-abs (auto-confirmed at planning, 2026-12-17)

These use the queue form; the queue rules in the system prompt win over this file.

- **A stop that blocks only part of the work:** check the standing rulings first. Then run
  `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, finish the rest.
- **A stop that blocks the whole mission:** journal it, commit the work as a temporary commit, and end with the
  driver's halted line, with the question in the final line.

## Halts

1. **A pre-existing ref row changes (AD-13).** After each regen, every row the base had must be byte-identical and in
   its order; only the rows D2, D4 and D5 name may be added. Check it with an id- or line-keyed diff against the base
   (`git diff <base> -- <ref>` must show additions only, plus the `rowCounts` header line for the loops ref). Any
   changed or removed row: diagnose (a recorder edit that reached another section), never accept the diff.
2. **A test changes (AD-13).** An existing expected value, title, tolerance or fixture would have to change. The R1
   inventory edits are the exceptions: `Int32.test.ts:36` (558 → 568) and the loops `rowCounts.sites` (79 → 80), each
   journaled with old value, new value and reason. Any other changed test: file `needs-ruling` naming it, finish the
   rest.
3. **Writes outside the allowed set.** The README's file table, `$TMPDIR`, `gh`, and the vector cache under
   `~/git/knowvah/elk-oracle/vector-cache/` (only through the recorders). Never `~/git/knowvah/elk`. A 1-3 line
   same-file fix is allowed; more than three files beyond the table: halt.

## Triage (diagnosis, then continue)

4. **A JVM row disagrees with the planning derivation** (D4: `SuccessorLineByLine (MIN_VALUE, 0) → (MIN_VALUE + 1, 0)`;
   D5: `bestCut = rCut`, `newIndex = 1`), or a recorder drops the new row (`oracle throws: N rows` grows), or the new
   row is green before the conversion. Enter diagnosis mode: read the recorded row, instrument the oracle run (a
   scratch copy of the recorder under `$TMPDIR`), and state the mechanism. If the JVM throws or hangs where the port does
   the same, that is R2 (fork issue on `knowvah/elk`). If a different operand reaches the site without a throw, use it
   and journal why. Never record a row the port passes without the conversion as the evidence for that site.
5. **Size cap.** `layered-loops.json` over 16 MiB (the recorder throws). Shrink the new row's graph; never trim others.

## Mechanics

6. **Oracle drift or load.** `oracle-build.json` must name `8bca22f4…` with patches 0001-0004; if not, rebuild with
   `tools/oracle/build.sh` and journal it. Before each recorder, `uptime`; above 12, wait; run under `nice -n 10`.
7. **Repeated failure.** The same gate fails twice in a row after fix attempts: halt that task with the diagnosis so
   far (mechanism, origin, ruled out). A vitest "timed out in 5000ms" under load that passes when rerun alone does not
   count.

## Push-forward (decide and journal, do not stop)

- The shim's exact expression, as long as it follows the Javadoc and returns `+0` for `0`.
- Operand lists in D2 and D4 (adding values is fine; dropping `MIN_VALUE` or `MIN_VALUE + 1` is not).
- The loops site's graph shape and id suffix, test names and file layout of `SuccessorVectors.test.ts`.
- A split or local helper that `tools/complexity/check.ts` forces, and Prettier's formatting.
- Doc wording, journal rows, the #192 comment, and follow-up issue bodies (search first; comment on an open issue with
  the same cause instead of filing).
