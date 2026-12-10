<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: fresh sweeps and the parity report

## Context

After T1 both readers refuse the 2026-11-18 cache (no `oracle` field). The #86 ruling allows regenerating the report
when a fresh report is asked for. [D1](../decisions.md#d1) records that #139 is that ask, and it lists the expected
diff.

## Task

Run everything from `packages/elk-engine`, detached under `nice -n 10`, with `uptime` ≤ 12 first (README § Long runs).

1. **Save the old evidence.** Copy the old cache's `results.jsonl` and `summary.json` to
   `$TMPDIR/sweep-pre139/`. The sweep deletes the directory first (`prepareSweepDir`), and stop 4 may need the old
   verdicts.
2. **Oracle sweep:** `tools/oracle/sweep.sh`. Expect exit 0 and 18,930 cases. Journal the stdout line (`cases`,
   `wallMs`, `shards`, `verdicts`), and journal the new `summary.json`'s `oracle` field: commit `8bca22f4…`, patches
   0001-0004.
3. **Verdict diff.** Compare the old and new `results.jsonl` by `caseId` on `verdict` (ignore `ms`) with a throwaway
   script under `$TMPDIR`. The expected result is exactly one changed case:
   `retarget/sporeOverlap/default/realworld/ptolemy/hierarchical/pn_brockackerman_BrockAckerman`, `throws` → `ok`
   (#139, `docs/conformance.md:123`). Anything else is stop 4. Also check that the case set is identical (18,930 ids,
   none added or removed).
4. **TS sweep:** `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-139.json"`, with no `--sweep-dir`, so
   the default path is the one T1 checks. Expect exit 1 with `findings=1`, the radial
   `sloppy_overlaps_2` case of #68. Journal the per-algorithm lines (drop `tsMs`/`oracleMs`). `sporeOverlap` must read
   906 planned, 880 ok, 0 mismatch, 26 both-throw, 0 oracle-only-throw. Every other algorithm must equal the counts in
   the `end-label-rule-scope` journal's base row (`plans/end-label-rule-scope/decision-journal.md`, row 3).
5. **Report.** Run `npx tsx tools/corpus/parity-report.ts --ts-summary "$TMPDIR/ts-139.json" --write`, then the same
   command without `--write`, which must exit 0. Then run `git diff --word-diff docs/parity-report.md` (repo root) and
   check every changed cell against D1's expected set. Journal the diff summary.
6. **No other file moves.** `git status --short` lists only `docs/parity-report.md` beyond T1's files and the journal.
   `tools/corpus/ts-findings.json` is unchanged.

## Write-set

- `docs/parity-report.md` (repo root; written only by `parity-report.ts --write`)
- `~/git/knowvah/elk-oracle/sweep/8bca22f4afa3371562d2f702d59929818f7f7b71-ac5af2ba511c0037e4f347e8bd91f013950951c7/`
  (only through `tools/oracle/sweep.sh`)
- `$TMPDIR/*` (scratch)
- `plans/sweep-cache-oracle-identity/decision-journal.md` (append)

## Read-set

- [decisions.md#d1](../decisions.md#d1), [stop-conditions.md](../stop-conditions.md) stops 4-6
- `docs/conformance.md:420-436` (sweep flags and exit codes)
- `plans/end-label-rule-scope/decision-journal.md`, row 3 (the per-algorithm TS counts against the stale cache)

## Interface contracts

Input: T1's `summary.json` shape (see [T1](../batch-1/T1-oracle-identity.md#interface-contracts)). Output for T3: the
counts journaled in steps 2-5. T3 quotes them in docs and issue comments.

## Acceptance criteria

- Given the patched oracle, when `tools/oracle/sweep.sh` runs, then it exits 0 over 18,930 cases, and `summary.json`
  records `oracle.commit` `8bca22f4…` and patches 0001-0004.
- Given the old and new results, when they are compared by `caseId`, then the only verdict change is
  `…/pn_brockackerman_BrockAckerman` `throws` → `ok`.
- Given the fresh sweep, when `ts-layout-compare` runs, then `findings=1` and `sporeOverlap` has 880 ok and 26
  both-throw.
- Given the regenerated report, when `parity-report.ts` runs without `--write`, then it exits 0, and the diff touches
  only D1's expected cells.

## Quality bar

Every count is journaled with its command. No hand edit to the report.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: `git checkout <base> -- docs/parity-report.md`. The local cache can be rebuilt with `tools/oracle/sweep.sh`
in about 2 minutes.
