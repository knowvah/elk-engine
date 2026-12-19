<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: evidence on the live sweep, and the docs

## Context

`main` of `ts-layout-compare.ts` and `buildReport` of `parity-report.ts` are process wiring without tests, so the CLI runs
below are their evidence.

## Task

1. **Evidence,** from `packages/elk-engine`, load at 12 or less, scratch files in `$TMPDIR` only, never `--write`:
   - `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-after.json"`. Its `oracle` equals the sweep's
     `summary.json` `oracle` (commit `8bca22f4…`, patches 0001-0004), and its counts per algorithm equal those of
     `ts-before.json`.
   - `parity-report.ts --ts-summary` on four files, with exit code and stderr journaled:

     | File | Expected |
     | ---- | ---- |
     | `ts-after.json` | accepted: exit 1 "is stale" (wall-clock cells only), or 0 |
     | `ts-before.json` (no `oracle`) | exit 2, "oracle must be present" |
     | `ts-after.json` with patch `0004` removed (the case of #208) | exit 2, both identities named |
     | `ts-after.json` with another `oracle.commit` | exit 2, both identities named |

   - `git diff --exit-code docs/parity-report.md` (repository root) exits 0.
2. **Docs** (D6; current state only, leave history as it is):
   - `docs/conformance.md` § 3, the paragraph that starts "The directory key names the two commits only": the TS summary
     records the same identity, and `parity-report.ts` exits `2` when it is missing or differs (#208).
   - `docs/conformance.md` § 5, the row "Sweep from another oracle (#139)": add the TS summary's messages and the remedy
     (rerun `ts-layout-compare.ts --out`, about a minute). Keep the cells within the table's present widths where
     possible, so that Prettier does not realign every row.
   - `docs/architecture/parity-dashboard.md`: § 1 the diagram (`summary` carries `oracle`; the report checks it) and the
     paragraph below it; § 3 the interface listing and the paragraph on `parseTsSummary`; § 6 the last bullet, which says
     "another oracle or models commit"; § 7 step 4, if it needs the remedy.
   - `tools/oracle/README.md`, the #139 paragraph: one clause.
   - `.agent-notes/sweep-cache-oracle-identity.md`: mark "The TS summary still records no oracle (#208)" as superseded.
3. `npx prettier --check` on the touched files; `npx vitest run test/docs` from the package. Temporary commit.

## Write-set

`docs/conformance.md`, `docs/architecture/parity-dashboard.md`, `packages/elk-engine/tools/oracle/README.md`,
`.agent-notes/sweep-cache-oracle-identity.md`, the journal.

## Read-set

`docs/conformance.md:430-447`, the § 5 row (`grep -n "Sweep from another oracle"`);
`docs/architecture/parity-dashboard.md:20-64`, `:112-145`, `:160-190`; `tools/oracle/README.md:105-112`.

## Interface contracts

Input: T1's `oracle` field and messages; quote the messages as implemented. Output: none.

## Acceptance criteria

- Given the live sweep, when the TS sweep runs, then its summary names the same oracle and the counts do not move.
- Given a TS summary whose patch list lacks `0004`, when the report tool reads it, then it exits 2 and renders nothing.
- Given the docs, when they are read beside the code, then no sentence says that only the two commits are compared.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
