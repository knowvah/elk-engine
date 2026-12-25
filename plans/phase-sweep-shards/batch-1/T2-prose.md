<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the prose that names the sweep

## Task

Root-relative paths. Cite by file or name, never by a line of a TypeScript file (a fitness test rejects it).

1. `docs/architecture/alg-layered.md`:
   - section 8.5, row "Breadth sweep (T10, B6)": the test is now `test/corpus/phase-sweep-<n>.test.ts` (four shards). Leave the
     numbers: they are mission 7b's record.
   - section 8.6, the runbook: the command becomes `PHASE_SWEEP_STRIDE=1 npx vitest run test/corpus/phase-sweep-`, with the
     times T1 measured.
2. `docs/architecture/elk-upgrade.md`: the consumer-test cell of the `phase-sweep.sh` row, and the `npx vitest run` command below
   the table, where `test/corpus/phase-sweep-` selects all four files.
3. `packages/elk-engine/tools/oracle/phase-sweep.sh`, header comment: the test's new name. Comments only. The sweep's stamp does
   not hash the script, so the recording stays fresh. Do not touch anything under `tools/vectors/`: the stamp and the vector
   cache hash the recorder's sources.
4. `CONTRIBUTING.md`, after the list of what to do when the coverage check names a file: one short paragraph (D5). Some tests
   have a wall-clock limit, and other work on the machine can push a run past one. The sign is a failure that is only
   `Test timed out`, or a performance budget, and for a sweep a log line with `mismatches=0`. Run the gate again when the load is
   down, or with `VITEST_MAX_WORKERS=4`; do not raise the limit.
5. `.agent-notes/resize-zero-size-nan.md` ("outside load can time out `phase-sweep.test.ts`") and
   `.agent-notes/compound-models-rows.md` ("the coverage gate passed with fewer vitest workers"): add one line to each, saying
   that since #236 the sweep is four files and that the advice to rerun still holds for the other limits.
6. `git grep -n "phase-sweep\.test"` outside `plans/` and `.agent-notes/` must print nothing. Run prettier on the changed files
   and `npx vitest run packages/elk-engine/test/architecture packages/elk-engine/test/docs`. Make a temporary commit.

## Write-set

`docs/architecture/alg-layered.md`, `docs/architecture/elk-upgrade.md`, `packages/elk-engine/tools/oracle/phase-sweep.sh`,
`CONTRIBUTING.md`, `.agent-notes/resize-zero-size-nan.md`, `.agent-notes/compound-models-rows.md`.

## Read-set

[decisions.md](../decisions.md), D4 and D5; the passages named above; T1's journal rows.

## Interface contracts

Inputs: the file names and wall times of T1. Output: none.

## Acceptance criteria

- Given the tree, when step 6's grep runs, then it prints nothing.
- Given the command of `elk-upgrade.md`, when it is run from `packages/elk-engine`, then it selects all four shard files.
- Given the diff of `phase-sweep.sh`, when it is read, then only comment lines change.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
