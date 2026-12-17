<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: sweep-assertion-class (issue #181)

Locked for this mission. A contradiction found during execution fires stop 3 ([stop-conditions.md](stop-conditions.md)).

## D0: what done means

The maintainer's ruling on #181 (comment, 2026-12-12): "the pass rule may change under AD-13. Take the first shape in this
issue: keep the presence rule for the `TypeError` pairs, and fail a throws case whose port class is `AssertionError` when the
oracle's class is not. This covers `throwsVerdict` in the loops and compound sweeps only. The stricter table of accepted pairs
is not part of this ruling."

So: in `test/corpus/loops-sweep.test.ts` and `test/corpus/compound-sweep.test.ts` (under `packages/elk-engine/`), a throws case
fails when the port's error is an `AssertionError` and the oracle row's `class` is not `AssertionError`; every other port throw
on a throws case still passes; a case where the port does not throw still fails. Both sweeps at stride 1 with assertions on
stay green against the current oracle. No other sweep, no table of pairs.

## D1: one pure helper, shared by both sweeps

**Context.** The sweeps skip in the gates (`LOOPS_SWEEP_DIR=/nonexistent`, `COMPOUND_SWEEP_DIR=/nonexistent`), so a rule that
lives only inside `throwsVerdict` has no test that runs in `npm run coverage`. TDD needs one.
**Decision.** Create `test/helpers/sweep-assertion-rule.ts` with one exported pure function,
`portAssertionHidesThrow(oracleClass: string, error: unknown): boolean`: true when `error instanceof AssertionError`
(`src/java/lang/AssertionError.ts`) and `oracleClass !== 'AssertionError'` (a named constant). Its unit test
`test/helpers/sweep-assertion-rule.test.ts` runs in the gate. Each sweep's `throwsVerdict` calls it in its `catch` and returns a
mismatch line when it is true.
**Consequences.** One rule, two callers; the six class-comparing sweeps are untouched.

## D2: the port side is `instanceof` the shim, the oracle side the simple name

**Context.** Oracle rows carry the simple class name (`"class":"NullPointerException"` in both `results.jsonl`). Every
`devAssert` throws the shim (`src/java/lang/DevAssert.ts`), whose `name` is `'AssertionError'`. The sweeps' `nameOf` reads
`error.constructor.name`.
**Decision.** `instanceof AssertionError` on the port side: exact for the shim, and independent of `constructor.name`. The
oracle side compares `line.class` with `'AssertionError'`: the oracle sweeps run without `-ea` (`JAVA_TOOL_OPTIONS` in
`tools/oracle/loops-sweep.sh` sets no `-ea`), so an oracle `AssertionError` comes only from an explicit Java `throw`, and the
port throwing the shim there is a match.

## D3: the mismatch line, and the pair still recorded

The new mismatch line is `${line.id} oracle threw ${line.class} (${line.frame ?? '-'}), port threw AssertionError:
${messageOf(error)}`. The pair is still pushed to `THROW_PAIRS` before the verdict, so the `throw-pairs:` summary keeps
listing every throws case (an inventory, R1). The `throwsVerdict` doc comments and the file headers (`:8-9` in both) say
the class is compared for `AssertionError` only, citing #181.

## D4: evidence is the two sweeps at stride 1 and one reverted mutant

- Both caches are stale: `oracle-build.json` (with its `builtAt`) is in the stamp, and the oracle was rebuilt
  2026-12-16T19:44Z, after the caches (2026-12-10, 2026-12-13). `tools/oracle/loops-sweep.sh` and
  `tools/oracle/compound-sweep.sh` (no `--force`) re-record them, about one minute each (earlier journals: 44-55 s and 58 s).
  The memory "cold-run cost accepted" applies: state it, do not ask.
- Then `LOOPS_SWEEP_STRIDE=1` and the compound default (stride 1), assertions on (the suite default), with the report
  files: exit 0, 0 mismatches, no `->AssertionError` pair. Compare the case and status counts with the 2026-11-25 run
  (3,073: 2,997 ok, 76 throws; 1,169: 1,164 ok, 5 throws). A changed count is evidence, journaled (R1), not a stop; a
  mismatch is diagnosis mode.
- Non-vacuity: one temporary mutant, never committed: `devAssert(() => false)` (with its import from
  `src/java/lang/DevAssert.ts`, which the file does not import today) at the entry of the ported `LongEdgeJoiner.joinAt`
  (`src/alg/layered/intermediate/LongEdgeJoiner.ts`; 23 loops throws cases throw from `LongEdgeJoiner.java:125`, inside
  the joining loop). Run the loops sweep at stride 1: it must report `port threw AssertionError` lines for those
  throws cases (ok cases fail too, as `UNEXPECTED THROW`). Revert with `git checkout -- <file>`, check `git status`, journal.
  If the processor is not on those cases' path, pick the frame's method instead and journal it.

## D5: no audit issue

The construct (a throws verdict that checks presence only) has no other site: `labels`, `phase`, `pipeline`, `order`,
`placement` and `routing` compare `nameOf(error) === line.class`, and `tools/corpus/ts-layout-classify.ts` `classify` compares
the class through `JAVA_TO_TS_CLASS`. The ruling keeps them out of scope anyway. No `follow-up` is filed for the class.

## D6: no oracle patch, no ref change

Only test code and prose change. `test/golden/refs/` stays byte-equal to the base; the two sweep caches are gitignored.

## Auto-confirmed (unattended)

Planned by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-12-16. `next` resolved to #181: no open
`queue:planned`; #181 is the lowest-numbered open `queue:ready` issue, with no "Blocked by" line and no `needs-ruling` label;
the maintainer's ruling comment answers the AD-13 question the issue raised.

| Decision | Taken | Rejected | Evidence |
| -------- | ----- | -------- | -------- |
| D1 place | one helper in `test/helpers/` with a gate-run test | (a) the check inline in each `throwsVerdict`; (b) a copy in each sweep helper module (`layered-loops-sweep.ts`, `layered-compound-sweep.ts`) | (a) has no test that runs in the gate (both sweeps skip there), so TDD cannot hold; (b) duplicates one rule. |
| D2 port test | `instanceof AssertionError` | `nameOf(error) === 'AssertionError'` | The shim is the only thrower (`DevAssert.ts`); `instanceof` does not depend on `constructor.name`. The oracle rows hold simple names, so the oracle side stays a string. |
| D3 pairs | keep pushing every pair | push only passing pairs | The summary line is an inventory; dropping a pair would hide the failing case from it. |
| Table of pairs | not built | the stricter option of #181 | The ruling excludes it. |
