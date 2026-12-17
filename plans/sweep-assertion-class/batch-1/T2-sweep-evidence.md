<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: sweep evidence at stride 1, and the mutant

**Owner:** orchestrator. **Budget:** 25 min (four JVM/sweep runs of about one to two minutes each, plus waits for load).
**Needs:** T1. Paths are relative to `packages/elk-engine/`. Commands run from that directory unless noted.

## Write-set

- this mission's `decision-journal.md` only. The mutant edit to `src/alg/layered/intermediate/LongEdgeJoiner.ts` is
  temporary and must be reverted before T2 ends (`git status` clean apart from the journal).

## Read-set

- [decisions.md](../decisions.md) D4
- `tools/oracle/loops-sweep.sh:99-150`, `tools/oracle/compound-sweep.sh` (stamp and `--force`)
- `docs/architecture/alg-layered-loops.md` § 9 and `docs/architecture/alg-layered-compound.md` § 10 (runbooks)
- `plans/corpus-sweeps-asserts/decision-journal.md` rows of 2026-11-25 01:07-01:08 (the counts to compare with)

## Steps

1. Check `~/git/knowvah/elk-oracle/oracle-build.json` (stop 6) and `uptime` (above 12: wait). Journal both.
2. Re-record: `nohup nice -n 10 bash -c 'bash tools/oracle/loops-sweep.sh; echo "exit $?"' >"$TMPDIR/181-loops-rec.log" 2>&1 &`,
   poll it, then the same for `compound-sweep.sh`. A "fresh" line means the stamp still held: journal it. Journal the
   line counts and status tallies of each `results.jsonl` (`jq -r .status | sort | uniq -c`).
3. Sweeps, detached and polled: `LOOPS_SWEEP_STRIDE=1 LOOPS_SWEEP_REPORT=$TMPDIR/181-loops.txt npx vitest run
   test/corpus/loops-sweep.test.ts`, then `COMPOUND_SWEEP_REPORT=$TMPDIR/181-compound.txt npx vitest run
   test/corpus/compound-sweep.test.ts`. Journal exit codes and the summary lines verbatim. A mismatch fires stop 5.
4. Mutant (D4): add the `devAssert(() => false)` and its import to `LongEdgeJoiner.joinAt`; rerun the loops sweep at
   stride 1 with a report file; journal the count of `port threw AssertionError` lines and of `UNEXPECTED THROW` lines.
   Revert with `git checkout -- src/alg/layered/intermediate/LongEdgeJoiner.ts`; journal `git status --short`.
5. Pin check: `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered` and journal
   it (expected: the commits #248 carries; no change to this mission's scope).

## Acceptance criteria

- Given the re-recorded caches and the T1 tree, when both sweeps run at stride 1 with assertions on, then each exits 0
  with `mismatches=0` and no `->AssertionError` in `throw-pairs:`.
- Given the mutant, when the loops sweep runs at stride 1, then its report has at least one `port threw AssertionError`
  line, from a throws case whose oracle frame is `LongEdgeJoiner.java:125`.
- Given the end of T2, when `git status --short` runs, then only the journal is modified.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: nothing is committed but journal rows; the caches are gitignored and re-recordable.
