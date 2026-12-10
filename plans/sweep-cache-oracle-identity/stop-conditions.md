<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: sweep-cache-oracle-identity (auto-confirmed at planning, 2026-12-09)

These use the queue form, and the queue rules in the system prompt win over this file.

- **A stop that blocks only part of the work:** check the standing rulings first. Then run
  `gh issue create --label needs-ruling` with one `cause:` label, naming the exact part. Journal it, and finish the
  rest.
- **A stop that blocks the whole mission:** journal it, commit the work as a temporary commit, and end with the
  driver's halted line, with the question in the final line.

## Halts

1. **Writes outside the allowed set.** That is a write outside the README's file table, `$TMPDIR`, `gh`, and the sweep
   cache under `~/git/knowvah/elk-oracle/sweep/` (written only through `tools/oracle/sweep.sh`). Nothing is ever
   written to `~/git/knowvah/elk` or under `packages/elk-engine/src/`. If more than three files beyond the table would
   need changes, halt.
2. **Baseline red.** `npm run typecheck`, `npm run format:check` or the full suite fails on the untouched tree.
3. **A test changes (AD-13).** That is an existing test title, assertion, expected value, fixture, tolerance, ref,
   vector or golden that would have to change. D3 names the likely ones: `ts-layout-compare.test.ts:573-577` and
   `:486-564`, `ts-layout-shards.test.ts:240-440`, `parity-report.test.ts:125` and `:285`. If T1's wiring would break
   one, move the call outward to process wiring, as D3 says. Never edit the test. New tests are additions.

## Triage (partial, then continue)

4. **A report cell outside D1's expected set.** That covers any verdict count other than `sporeOverlap`'s two, any TS
   sweep count, any TS finding beyond #68's radial case, or any change to the native-tier table. Enter diagnosis mode.
   - **A `timeout` count that differs** (vertiflex had 1 at planning): check `uptime`, then rerun only that case with
     `tools/oracle/sweep.sh --filter <caseId> --out "$TMPDIR/<name>"` at load ≤ 12. If the rerun gives the committed
     verdict, rerun the full sweep at low load and journal both. Never raise `ELK_SWEEP_TIMEOUT_MS` to get it.
   - **Any other change:** compare the case's `run-a` output with the old cache's, if one survives (it does not after
     the rerun, so save `results.jsonl` and `summary.json` of the old cache to `$TMPDIR` before T2's sweep). Find the
     mechanism. A port defect is `follow-up` (`cause:translation-gap`). An ELK defect goes under R2. An unexplained
     change means do not write the report: file `needs-ruling` naming the rows, keep T1, and finish T3 without the
     report.
5. **The fresh sweep exits non-zero** (an `oracle-error` case, exit 1, or a tool failure, exit 2). Diagnose it. Do not
   regenerate the report from a failed sweep.
6. **T1's refusal fires on the fresh sweep.** `parity-report.ts` or `ts-layout-compare.ts` rejects the sweep T2 just
   wrote. That is a T1 defect: fix it in T1's files and journal it. Never skip the check.

## Mechanics

7. **Oracle drift or load.**
   - `oracle-build.json` must name `8bca22f4…` with patches 0001-0004, and
     `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins` must be empty. If not, rebuild with
     `tools/oracle/build.sh`, journal it, and know that D1's expected set may then no longer hold (stop 4).
   - Before each sweep and full suite, check `uptime`. Above 12, wait. Run under `nice -n 10`, detached, and poll in
     the foreground for at most 9 minutes at a time.
8. **Repeated failure.** The same gate fails twice in a row after fix attempts. Halt that task with the diagnosis so
   far. This does not count a vitest "timed out in 5000ms" under load that passes when its file is rerun alone.

## Push-forward (decide and journal, do not stop)

- Function, constant and message wording in `sweep-oracle.ts`, as long as the D2 content holds.
- A split that `tools/complexity/check.ts` forces on a touched function, and Prettier's formatting.
- Doc sentences, journal rows, issue bodies, and the #108 and #139 comments.
- Commenting on an existing open issue instead of filing a D4 follow-up, when the search finds one with the same cause.
- A `follow-up` for anything else found on the way. Never `queue:ready` on elk-engine.
