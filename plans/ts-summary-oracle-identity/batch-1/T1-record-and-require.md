<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: record the oracle in the TS summary and require it in the report

## Context

`parity-report.ts` refuses an oracle sweep from another oracle (#139), but accepts a TS summary made against an earlier
sweep of the same two commits: `assertSameCommits` compares `elkCommit` and `modelsCommit` only. The report would then
describe two oracles at once.

## Task

Paths are relative to `packages/elk-engine/`.

1. **Before any edit,** with the load at 12 or less, make the "before" evidence:
   `npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-before.json"` (about a minute; exit 1 with one finding,
   stop 6). It has no `oracle` key. Then run `npx tsx tools/corpus/parity-report.ts --ts-summary "$TMPDIR/ts-before.json"`
   (never `--write`): it accepts the summary, so it exits 1 ("is stale", the wall-clock cells) or 0. Journal both.
2. **Tests first.** Make D4's fixture edit, then add the cases below, and journal the red run.
   - `parity-report-ts.test.ts`, `parseTsSummary`: the returned summary carries `oracle`; with the sweep, a missing
     `oracle` is refused; a malformed one (`null`, a non-string commit, a non-string patch) is refused with and without
     the sweep; a different commit, a missing last patch and a reordered patch list are refused, naming both sides;
     without the sweep an absent `oracle` is accepted; when both `elkCommit` and `oracle` differ, the commit message comes
     first.
   - `ts-layout-shards.test.ts`, a new `describe` (edit no existing test): `executeSharded` with `io.oracle` writes exactly
     that identity, and the written text passes `parseTsSummary` with a matching sweep; without `io.oracle` the document
     has no `oracle` key, and `parseTsSummary` with a sweep refuses it.
   - `sweep-oracle.test.ts`: the newly exported helpers (D3), if the cases above do not already reach every branch.
3. **Implement** D3, then D1, then D2.
   - `sweep-oracle.ts`: export the helpers; update the header comment, which names the readers.
   - `ts-layout-classify.ts:331-345`: the field and its doc comment.
   - `ts-layout-compare.ts`: `ShardedIo`, `executeSharded`, `assertLiveSweep`, `main`.
   - `parity-report-ts.ts`: the parameter type, the parse step, the comparison, the doc comment of `parseTsSummary`.
     `parseTsSummary` is near 30 NLOC, so put the new step in its own function.
   - `parity-report.ts`, `buildReport`: pass the identity.
4. Run the per-task gates of the README. Make a temporary commit.

## Write-set

`tools/corpus/{sweep-oracle,ts-layout-classify,ts-layout-compare,parity-report-ts,parity-report}.ts`;
`test/corpus/{parity-report-ts,ts-layout-shards,sweep-oracle}.test.ts`.

## Read-set

- [decisions.md](../decisions.md) D1-D4
- `tools/corpus/sweep-oracle.ts` (whole, 158 lines); `tools/corpus/ts-layout-classify.ts:330-358`
- `tools/corpus/ts-layout-compare.ts:150-262`; `tools/corpus/parity-report-ts.ts:33-200`
- `tools/corpus/parity-report.ts:318-360`
- `test/corpus/parity-report-ts.test.ts:22-110`, `:240-340`; `test/corpus/ts-layout-shards.test.ts:93-125`, `:330-400`

## Interface contracts

Output, consumed by T2: the `--out` document has `oracle: { commit: string, patches: string[] }` beside `elkCommit`, never
null; `parity-report.ts` exits 2 with D2's messages on stderr.

## Acceptance criteria

- Given a TS summary with the sweep's two commits and a shorter patch list, when `parseTsSummary` gets the sweep, then it
  throws and names both identities and the remedy.
- Given a TS summary with no `oracle`, when `parseTsSummary` gets the sweep, then it throws "oracle must be present".
- Given `executeSharded` with `io.oracle`, when it writes `--out`, then the document's `oracle` equals it.
- Given the diff of the existing tests, when it is read, then only the two fixtures of D4 have a changed line.

## Observability

N/A — no new observable operations. The exit code and the stderr message are the signal.

## Rollback

Reversible: revert the commit. A summary with the extra field is still read by the old parser, which drops it.
