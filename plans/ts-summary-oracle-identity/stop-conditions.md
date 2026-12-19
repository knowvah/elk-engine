<!-- SPDX-License-Identifier: EPL-2.0 -->

# Stop conditions: ts-summary-oracle-identity (auto-confirmed at planning, 2026-12-18)

The queue rules in the system prompt win over this file. A stop that blocks part of the work becomes a `needs-ruling`
issue (check the standing rulings first) and the rest is finished. A stop that blocks everything is journaled and goes in
the final line.

## Halts

1. **An AD-13 edit beyond D4.** Any existing test that needs more than the `oracle` field in the two fixtures of
   `parity-report-ts.test.ts`: another value, an expected result, or another file's fixture.
2. **Non-test `src/` changes.** This mission is tooling only.
3. **A committed ref or `docs/parity-report.md` changes** (gate 7, D5).
4. **Writes outside the README's file table**, beyond 1-3 line same-file fixes.
5. **The same gate fails twice after fix attempts.** Halt the task with the diagnosis so far.

## Triage (diagnose, then continue)

6. **The evidence sweep finds something new.** The default TS sweep is expected to report one finding, the accepted
   radial case of #68. Any other finding is a discrepancy to diagnose, not to annotate away.
7. **Load.** Before a TS sweep or the coverage gate, check `uptime`; above 12, wait. Under load from other projects
   `phase-sweep.test.ts` runs past its 900 s limit (#236). It is not a defect when its log line says `mismatches=0`, but
   the gate still has to be rerun to green; `VITEST_MAX_WORKERS=4` has helped. Never raise the limit.

## Push-forward (decide and journal)

- Message wording within D2's content; names of types, helpers and tests; how the doc sentences are phrased.
- Splitting a helper to stay within the complexity limits (30 NLOC, CCN 10, 5 parameters).
