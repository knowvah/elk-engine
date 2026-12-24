<!-- SPDX-License-Identifier: EPL-2.0 -->

# T11: sweeps, suites, triage

**Runbook:** §§ 9, 10. **Decisions:** D4, D5, D7.

## Task

1. Corpus sweep (18,930 cases; no `graphviz.*` since #256), then the TS sweep and the verdict diff against `$B/corpus.jsonl`. Also
   compare the outputs of cases that stay `ok`: sporeOverlap, mrtree and layered layouts may change without a new verdict.
2. A TS run with `--assertions on`, for D7. Its summary is diagnostic and never feeds the parity report.
3. Every new TS finding: diagnosis mode. A port defect is fixed in its T6-T10 file with a regression test.
4. The other sweeps of § 9, `elkj-sweep.sh --jobs 6` last and alone; the consumer tests once with `--silent=false` and no
   `/nonexistent` overrides; the `cmp` loop against `$B`, plus `diff -r` of `dot-export/`.
5. § 10: the ported classes on the new oracle, diffed against `$B/java-tests.txt`; new classes appear as additions with
   `failures=0`. Then `PIPELINE_SUITES_FULL=1`.
6. `parity-report.ts --write`; the header lists three patches. Check #209 against it.
7. For #235: state for M1 to M12 whether the corpus rows and the inputs in `plans/oracle-nan-exceptions/mechanisms/` still throw
   or give `NaN` on the new oracle and the port.

## Acceptance criteria

- Given each changed verdict, output or JUnit count, when the journal is read, then it names a #248 row and a mechanism.
- Given the TS sweep, when `ts-final.json` is read, then its only finding is the accepted case of #68, or each other one has a fix
  or a `needs-ruling` number.
- Given #235's twelve mechanisms, when the journal is read, then each has a before and after.
- Given the end of the task, when § 12's leftovers command runs, then it prints nothing this mission started.

## Observability / rollback

N/A: no new observable operations. Reversible. Journal the wall times for the runbook.
