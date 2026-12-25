<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: preconditions and the "before" side

**Runbook:** §§ 2, 3, 4, 5 step 1, 7.2 (grep only), 10. **Decisions:** D1, D2, D5.

## Task

1. § 2 preconditions with `NEW=6949e704e37c770ea3c08a9769451562286bf88b` and
   `B="${TMPDIR%/}/elk-upgrade-before/8bca22f4"`. Journal every value, `git -C ../elk log --oneline 8bca22f4..HEAD`, and that the
   knowvah/elk queue is idle (stop 12).
2. §§ 3-4: confirm 23 plugin files and 19 test files, and no `MANIFEST.MF`, `pom.xml` or target path. Patches 0001-0003 touch
   none of the changed files.
3. With the **old** oracle, run the corpus sweep and each script of the § 9 table; let its freshness check decide (D2). Run
   `elkj-sweep.sh --jobs 6` last and alone. `dot-export-sweep.sh` refuses a stale directory without `--force`, which empties it.
4. Copy to `$B` what § 5 step 1 lists, plus the `elkt-*` and `elkj-*` output trees and `dot-export/`. Regenerate
   `ported-classes.txt` (§ 10) and write `$B/java-tests.txt` from a fresh run on the old oracle. Do this before T2's new tests
   exist or from `git grep` at the base commit, so the list holds only the old classes.

## Acceptance criteria

- Given `$B`, when its files are listed, then all twelve sweep files, both trees, `java-tests.txt` and `ported-classes.txt` are
  present and not empty, and each copy equals its source (`cmp`, `diff -r`).
- Given each saved sweep, when the journal is read, then it says fresh or rerun, on oracle `8bca22f4` + 0001-0004.
- Given `java-tests.txt`, when read, then every class has a `runs= failures=` line.

**Read-set:** the runbook sections; `tools/oracle/README.md`. **Write-set:** `$B` and the local sweep directories (not committed).
**Output for T3:** the statement "`$B` complete" in the journal. T3 may not remove the worktree without it.

## Observability / rollback

N/A: no new observable operations. Reversible.
