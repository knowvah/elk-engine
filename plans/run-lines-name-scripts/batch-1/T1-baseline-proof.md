<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: baseline proof on the unedited recorders

## Context

[D4](../decisions.md#d4): only a baseline taken before the edit can show that a later difference comes from the
edit. At planning the baseline reproduced, so T1 confirms it again on the executor's machine state.

## Write-set

`plans/run-lines-name-scripts/decision-journal.md` (append). Scratch output goes only under `$TMPDIR`.

## Read-set

`tools/vectors/core-jdk-vectors.sh`, `tools/vectors/guava-vectors.sh` (whole files, 27 and 71 lines).

## Steps

1. Check `uptime` (stop 6), then `java -version` (21.0.1 expected).
2. Run both scripts into a fresh directory, then compare:

   ```bash
   T="$(mktemp -d "$TMPDIR/rlns-base.XXXX")"
   nice -n 10 tools/vectors/core-jdk-vectors.sh "$T"
   nice -n 10 tools/vectors/guava-vectors.sh "$T"
   for f in awt regex character regex-boundary stream-sum guava; do cmp "$T/$f.json" "test/golden/refs/java/$f.json"; done
   ```

3. Journal the six results, the `using …` lines from `guava-vectors.sh`, and the wall times.

## Acceptance criteria

- Given the unedited tree, when both scripts run into a fresh directory, then all six files are `cmp`-identical to
  the refs, and the journal says so.
- Given any difference, then stop 2 fires before any edit.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: nothing is written outside the journal and `$TMPDIR`.
