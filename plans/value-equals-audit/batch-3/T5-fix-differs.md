<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: diagnose and fix each `differs` row

**Owner:** orchestrator. **Budget:** 30 min per row, at most six rows (D3).

## Context

The tables of T2-T4 name each `differs` row and the input that separates Java from the port. The planning candidate is
`GraphValidator.algorithmSpecificValidators` (T3, inventory V5); it is not verified yet. Precedents for the fix:

- `equals` at a list call: `LayoutMetaDataService.ts:140`, `CompactionProcessor.ts:199-201`;
- a hashed container: `JavaHashMap` with a strategy, as in `MapPropertyHolder.ts:17-23`, `DotImporter.ts:41`,
  `MinSTPhase.ts:36`.

## Read-set

- the three audit tables; `.agent-notes/layouter-equals-planning.md` (the oracle probe one-liner and its `InstancePool`
  caveat)
- each row's Java and TS files, and the colocated test
- `src/java/util/HashStrategy.ts` (existing strategies only)

## Write-set (per fixed row)

- the call-site file and its colocated `*.test.ts` (stop 7 for anything else)
- the row's verdict cell in its `audit/*.md`, `audit/README.md` § Summary, the journal
- `.agent-notes/value-equals-audit.md` (each probe's source)

## Steps (per row)

1. Check `uptime` before the first probe (above 12: wait; run under `nice -n 10`).
2. Diagnosis artifact in the journal: mechanism, origin `file:line`, causal chain, ruled out.
3. Write the probe (`$TMPDIR/v121/Probe<Row>.java`) and run it on the oracle classpath without `-ea`. Journal its
   output, and put the source in `.agent-notes/value-equals-audit.md`.
4. Add the case to the colocated test, with the probe's values as expected values. Run it, journal the red line, and
   check it against stop 1.
5. Fix at the call site (D3 step 4), with a one-line comment naming the Java `equals` or `hashCode` matched.
6. Green: `npm run typecheck`, `npx prettier --check <files>`, `npx vitest run <call-site directory>`. A failure of an
   existing case is stop 3.
7. Update the row's verdict cell to `differs → fixed (<subject>)`. Commit
   `fix(<bundle>): <compare … by java equals>` (no attribution lines).

After the loop, fill `audit/README.md` § Summary: rows per verdict per item, fixed rows, rows for the follow-up issue,
and the AD-10 rows confirmed or contradicted. Commit `docs(plans): summarize the value-equality audit`.

## Acceptance criteria

- Given a fixed row, when its new case runs on the parent commit, then it fails with the journaled red line, and on the
  fix commit it passes.
- Given a fixed row's expected values, when compared with the probe output in the journal, then they are equal.
- Given the scoped vitest run after each fix, then no pre-existing case fails (or stop 3 is journaled with a
  `needs-ruling` issue).
- Given more than six `differs` rows, when T5 ends, then six are fixed and the rest carry `→ follow-up` in their
  verdict cell, ready for T6 to file.

## Observability

N/A. A library port with no telemetry. A fix's effect is observable through its test and the oracle comparison.

## Rollback

Reversible: each fix is its own pre-squash commit (kept under the `value-equals-audit/pre-squash` tag), and the squash
can be reverted.
