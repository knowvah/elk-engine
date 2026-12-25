<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: a record-only run keeps everything fresh

This is #257's acceptance, extended to every sweep and to the vector cache.

## Task

1. Copy `../elk-oracle/oracle-build.json` to `$TMPDIR`, note every sweep's `.stamp`, and note the newest modification time in `sweep/dot-export/`.
2. Run `tools/oracle/build.sh --record-only`. It must exit 0, and `diff` must show `builtAt` as the only change.
3. Run the 11 sweeps that can print `fresh`, `elkj-sweep.sh --jobs 6` included. Start `elkj` last, and only if the ten others are fresh: if
   its stamp had moved, it would throw its results away and run for hours. First compute its stamp without a run, or watch the first
   lines of its log and stop your own process at once if it says anything but `sweep fresh`.
4. Run `dot-export-sweep.sh` without `--force` (D6).
5. Run the 29 cached recorder scripts, `elkj-vectors.sh` last, into fresh directories, and `cmp` the outputs again.
6. Run T1's digest script a last time.

## Write-set

`../elk-oracle/oracle-build.json`, through `build.sh` only; the journal.

## Read-set

`before.sha256`; [decisions.md](../decisions.md) D6.

## Interface contracts

Input: T6 and T7 are complete.

## Acceptance criteria

- Given a `--record-only` that changed only `builtAt`, when the 11 sweeps run, then each prints `fresh` and its `.stamp` is unchanged.
- Given the same, when `dot-export-sweep.sh` runs without `--force`, then it exits 0, `.stamp` holds the same value and no result
  file has a newer modification time.
- Given the same, when the 29 cached scripts run, then all 43 whole programs print `hit` and the row programs `rows 281/0` and `rows 126/0`.
- Given the digest script, when it runs, then its output equals `before.sha256`.

## Observability

N/A — the evidence is the scripts' own lines, journaled.

## Rollback

Reversible: `builtAt` is a time stamp.
