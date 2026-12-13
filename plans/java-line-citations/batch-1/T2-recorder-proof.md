<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the five recorders give the same refs

**Context.** [D4](../decisions.md#d4). T1 changed comments in five programs, which turns their cache entries cold.

**Read.** `docs/architecture/elk-upgrade.md` § 7 (the table rows of the five scripts).

**Write.** `plans/java-line-citations/decision-journal.md`. The refs must come out unchanged.

## Steps

1. Wait until `uptime` shows a load of 12 or less. Check the oracle (README, start-up step 4).
2. From `packages/elk-engine/`, detached under `nice -n 10`, one after the other, with `REFS="$PWD/test/golden/refs/java"`:
   `tools/vectors/last-ulp-vectors.sh "$REFS"`, then `layered-compound-vectors.sh`, `layered-labels-vectors.sh`,
   `layered-loops-vectors.sh` and `layered-pipeline-vectors.sh` the same way. Check the compound script's usage line and
   the runbook for the models directory it needs.
3. `git status --short test/golden/refs/` prints nothing. Journal each script's exit code, time and that it ran cold.

## Acceptance

- Given the changed comments, when the five scripts run, then each exits 0, none is a cache hit, and
  `git diff --exit-code -- test/golden/refs/` is empty.
- Given a changed ref, then stop 3 applies and nothing is committed.

**Quality bar.** The empty diff. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
