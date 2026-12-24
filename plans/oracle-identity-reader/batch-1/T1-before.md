<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the "before" side

## Context

T7 and T8 must show that every sweep gives the same results after the change. The current results were recorded on 2026-12-23 on the
oracle in place (pin `6949e704`, patches 0001-0003), by the scripts as they are now.

## Task

1. Check that no sweep, recorder or Maven build is running (`pgrep -fl 'sweep|vectors|mvn'`).
2. From `packages/elk-engine`, run the ten short scripts that print `fresh`, unchanged: `json`, `elkt`, `phase`, `order`, `placement`,
   `routing`, `pipeline`, `labels`, `loops`, `compound`. Each must say `fresh`. If one records instead, let it finish, compare its
   `results.jsonl` with the planning digest in the journal, and journal why the stamp had moved. For `elkj`, compare no stamp: a
   start of it with a stale stamp would run for hours. Its `builtAt` and sources have not changed since its run ended.
3. Write `plans/oracle-identity-reader/before.sha256`: one line `<sha256>  <name>` per item, sorted by name.
   - `results.jsonl` of the nine `test/corpus/.<name>-sweep/`, of `sweep/elkt-<pin>-<models>/` and of `sweep/elkj-<pin>-<models>/`;
   - one digest per output tree (sorted relative paths and file digests, `.stamp` left out; for `elkj` also `wall.tsv` and
     `timings/`, which hold times): `.json-sweep`, `elkt`, `elkj`, `dot-export`, `label-sizing`.
4. Save the little script that makes this file in `$TMPDIR` for T7 and T8, and journal its text's digest rule.

## Write-set

`plans/oracle-identity-reader/before.sha256`, the journal.

## Read-set

`packages/elk-engine/tools/oracle/elkj-sweep.sh:20-40`; `packages/elk-engine/tools/oracle/dot-export-sweep.sh:120-175`.

## Interface contracts

Output for T6-T8: `before.sha256`, 16 lines, and the script that computes the same lines from the current files.

## Acceptance criteria

- Given the unchanged scripts, when the ten sweeps run, then each prints `fresh`, or its new results equal the planning digests.
- Given `before.sha256`, when the script runs a second time, then it writes the same file.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: delete the file.
