<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: anchored cases, rerun, verdicts and proofs

## Context

The replay of the new rows (T2) compares every field; anchored cases name the branch each row decides and survive
later refactors of the replay helpers (the 7f2 T17b pattern). The rerun is the evidence #125 asks for.

## Read-set

`src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipperSites.test.ts` (`replay()`, the Sc15 case); the new
rows by id in `test/golden/refs/java/layered-labels.json`; `plans/unzipper-mutants/mutants.md`; Java
`AlternatingLayerUnzipper.java`; decisions D2, D3, D5, D6.

## Write-set

`src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipperSites.test.ts` (new `describe` blocks only). The
orchestrator writes `plans/unzipper-mutants/{mutants,decision-journal}.md`.

## Steps

1. For each new row: a `describe` with a case asserting `actual.layers` and the edge list (literals from the row) and
   `diffs` empty, with `// oracle: <row id>; AlternatingLayerUnzipper.java:<line>`. Skip if T2 added no row.
2. Run the file, `npm run typecheck`, prettier and complexity.
3. Refresh the scratch copy from the worktree and rerun every row against its kill suite. Record `after`.
4. Verdicts: `killed`, or `equivalent` with the D6 proof written in the row (cite defaults, Javadoc or probe output),
   or `open` under stop 6 (one `needs-ruling` issue for all open rows). V2's proof cites the Java lines of
   `unreached.md:133`, rechecked at the pin.
5. Fill in the `Result` section: counts, the rows that made the difference, the driver's summary line. Journal it.

## Interface contracts

To T4: the final `mutants.md`, the counts, and any issue filed.

## Acceptance criteria

- Given each new row, when its anchored case runs, then it passes and every literal cites the row id.
- Given every row of `mutants.md`, when rerun, then it is `killed`, `equivalent` with a proof, or `open` with an issue.
- Given the existing case of `AlternatingLayerUnzipperSites.test.ts`, then it is unchanged (the diff shows additions).

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit.
