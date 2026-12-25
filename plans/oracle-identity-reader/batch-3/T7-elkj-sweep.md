<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: the elkj sweep

## Task

1. When T6 is done and nothing else of this mission runs, start `tools/oracle/elkj-sweep.sh --jobs 6`, detached, under `nice -n 10` and `caffeinate`.
   Recorded runs took 5 h 30 min to 9 h 50 min.
2. Do not edit any file it hashes while it runs (`elkj-sweep.sh`, `run.sh`, `ElkjSweep.java`, the harness, the patches), and do not run
   `build.sh`. Batch 4's light gates (`format:check`, `typecheck`, `complexity`, `docs:build`) may run meanwhile; `coverage` and `codeql` may not.
3. If the session ends, the next one starts the same command again: it resumes under the same stamp. Look in
   `../elk-oracle/sweep/elkj/` first, and never start a second copy.
4. Compare with `before.sha256`: `results.jsonl` and the tree without `.stamp`, `wall.tsv` and `timings/`.

## Write-set

`../elk-oracle/sweep/elkj*`, through the script; the journal.

## Read-set

`packages/elk-engine/tools/oracle/elkj-sweep.sh:20-40`; `before.sha256`.

## Interface contracts

Output for T8: the `elkj` sweep carries the new stamp.

## Acceptance criteria

- Given the finished sweep, when it exits, then the status is 0, with 2,192 results and 0 nondeterministic.
- Given its two digests, when compared with `before.sha256`, then both are equal.

## Observability

N/A — `wall.tsv` and `timings/` hold the times; journal the wall time and the load.

## Rollback

Reversible: caches outside git.
