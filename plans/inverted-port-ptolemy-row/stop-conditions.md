<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: inverted-port-ptolemy-row (auto-confirmed at planning, 2026-12-09)

These use the queue form, and the queue rules in the system prompt win over this file.

- **A stop that blocks only part of the work:** check the standing rulings first. Then run
  `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and finish the
  rest.
- **A stop that blocks the whole mission:** journal it, commit the work as a temporary commit, and end with the
  driver's halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** The allowed set is the README's file table, `$TMPDIR`, `gh`, and the vector cache
   under `~/git/knowvah/elk-oracle/vector-cache/` (written only through `layered-order-vectors.sh`). Nothing is
   written to `~/git/knowvah/elk` or `~/git/eclipse-elk/elk-models`. A `src/` production file changes only under stop 5.
   If more than three files beyond the table, and beyond the R1 pins of stop 2, would change, halt.
2. **A test changes (AD-13).** An existing expected value, title, tolerance or fixture would have to change. R1 covers
   only the inventories: `LAYERED_ORDER_INPUTS` and its title count, `ROW_NAMES`, `rowCounts`, row-id lists and row
   counts selected from `layered-order.json`, and the `45 files` comment. Journal each with its old value, new value
   and reason. Anything else is a STOP: file `needs-ruling` naming the case, and halt if T2 cannot land without it.
3. **The ref changes beyond addition.** The D4 diff shows a removed or changed row, a changed `jdk` or `oracle` header,
   or a changed `smallest flattened models` stderr line. Enter diagnosis mode: find what in the new entry moved an
   existing row. Never regenerate again to get a clean diff. If the cause is not found, halt.

## Triage (partial, then continue)

4. **The model does not qualify.** The recorder exits 1 on a refusal for `ptolemy-cookies`, or records no
   `models/ptolemy-cookies/root/INVERTED_PORT_PROCESSOR/default` row, or that row's `expected` has no `LONG_EDGE`
   dummy (`new/n*`) in the layer of a node with an inverted edge. Journal the evidence, revert T2's edits for that
   model, and try D1's next fallback. If all three fail, halt with the question "which ptolemy model?" and attach the
   evidence.
5. **A new row fails its TS replay** (`LayeredOrderVectors.test.ts`, a processor or P3 test, or T1's assertions).
   Diagnosis mode applies: instrument the oracle and the port, and find the first divergent value. Then:
   - A port defect inside `alg.layered` with a stated mechanism and a fix in at most three `src/` files: fix it in T2,
     apply the translation-rules class check (every site of the construct), and journal the artifact.
   - A larger port defect: file `follow-up` with `cause:translation-gap`, then halt the mission. Rows cannot be
     dropped (AD-13), and a red suite cannot land.
   - A defect in the pinned Java that the port reproduces: R2 (fork issue, resolved for elk-engine).
6. **An oracle patch would be needed.** File `needs-ruling` and halt. A patch is the maintainer's decision.

## Mechanics

7. **Oracle drift or load.**
   - `oracle-build.json` must name `8bca22f4…` with patches 0001-0004. If not, rebuild and journal it.
   - Check `uptime` before each recorder run and full suite. Above 12, wait. Run under `nice -n 10`, detached, and
     poll for at most 9 minutes at a time.
8. **Repeated failure.** The same gate fails twice in a row after fix attempts: halt that task with the diagnosis so
   far. This does not count a vitest "timed out in 5000ms" under load that passes when its file is rerun alone.

## Push-forward (decide and journal, do not stop)

- R1 count and list edits, each journaled with old value, new value and reason.
- The constant's name and comment wording in `LayeredOrderVectors.java`, as long as D3's content holds.
- Prettier formatting and splits that `npm run complexity` forces on a touched test function.
- Doc sentences, journal rows, and the #140 comment.
- A `follow-up` for anything else found on the way. Never `queue:ready` on elk-engine.
