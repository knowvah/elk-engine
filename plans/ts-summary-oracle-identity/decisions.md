<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: ts-summary-oracle-identity (issue #208)

All are auto-confirmed at planning (unattended, 2026-12-18). Rejected options and evidence are in the table at the end.
"The ruling" is the maintainer's comment on #208 of 2026-12-12.

## D1

**The TS sweep summary records the oracle of the sweep it was compared with.** `TsSweepSummary` gains
`readonly oracle?: OracleIdentity` (`{ commit, patches }`, the type of `tools/corpus/sweep-oracle.ts`), with a doc
comment: present for every CLI run; absent only when a caller of `executeSharded` names no oracle, and the parity report
refuses such a summary.

**Writer.** `ShardedIo` gains `readonly oracle?: OracleIdentity`, and `executeSharded` writes it into the summary when it
is present, as it does for `assertions`. `main` always passes it: `assertLiveSweep` already reads the sweep's
`summary.json` and `oracle-build.json` through `readCheckedSweep` before any case runs, so it returns
`oracleIdentityOf(oracleBuildText)`, which that check has just proved equal to the sweep's own record. Rename the function
to say that it returns the identity.

## D2

**`parseTsSummary` requires the field, and its equality, whenever it is given the oracle sweep.** Its optional second
parameter changes from `CommitPair` to a type that also has a **required** `oracle: OracleIdentity`, so `buildReport`
cannot compile without passing one.

- With the sweep: the `elkCommit` and `modelsCommit` check first (its messages are pinned), then `oracle` must be present,
  well formed, and equal in commit and ordered patch list.
- Without the sweep (shape only): a present `oracle` must be well formed; an absent one is accepted.
- `buildReport` passes `{ ...summary, oracle: oracleIdentityOf(oracleBuildText) }`. `readSweepInputs` has already refused
  a sweep whose oracle differs from that text.
- `renderReport`, `parseSummary`, `SweepSummary` and `CheckedSweep` keep their shapes: landed tests pin them with exact
  `toEqual` (`parity-report.test.ts:285`, `sweep-oracle-callers.test.ts:44`).

Messages (the wording is push-forward; the content is not: what is missing or different, both values, the remedy):

- `TS summary: oracle must be present (a TS sweep from before #208); rerun tools/corpus/ts-layout-compare.ts`
- `TS summary: oracle must be { commit: string, patches: string[] }`
- `TS summary: the oracle <c> + [<p>, …] differs from the oracle sweep's <c> + [<p>, …]; rerun tools/corpus/ts-layout-compare.ts`

## D3

**Share the identity helpers; do not copy them.** `sweep-oracle.ts` exports what `parity-report-ts.ts` needs: the shape
check now inside `recordedOracle` (as a function of the `oracle` value), `sameIdentity` and `describeIdentity`. No message
of `sweep-oracle.ts` changes.

## D4

**The AD-13 edit is exactly what the ruling allows.** In `test/corpus/parity-report-ts.test.ts` the two fixtures that feed
`parseTsSummary`, `SUMMARY` (line 31, its second argument) and `tsSummary()` (line 101, its text), gain one `oracle` field
each, from one constant, plus the type and import that needs. No other value and no expected result changes. Every other
existing test stays byte-identical, `ts-layout-shards.test.ts` included (new tests are added to it). Journal as the
ruling of 2026-12-12, with the lines.

## D5

**`docs/parity-report.md` is not regenerated.** The rendered text does not change, and the #86 ruling
(`docs/conformance.md`, "Parity report (D9)") regenerates it only when a fresh report is asked for. The evidence runs use
`parity-report.ts` without `--write`. The label "Oracle seam patches" is #209.

## D6

**Docs that describe the check change with it:** `docs/conformance.md` § 3 (the #139 paragraph) and § 5 (the row "Sweep
from another oracle"), `docs/architecture/parity-dashboard.md` §§ 1, 3, 6 and 7, `tools/oracle/README.md` (the #139
paragraph), and the superseded sentence in `.agent-notes/sweep-cache-oracle-identity.md`.

## Auto-confirmed (unattended)

| Decision | Chosen | Rejected | Evidence |
| ---- | ---- | ---- | ---- |
| D1, type | Optional on the type and on `ShardedIo`; the CLI always writes it | Required on both | `ts-layout-shards.test.ts` calls `executeSharded` with five `io` objects that name no oracle, over fixture sweeps without a `summary.json`, and three of its tests parse the result with `parseTsSummary` (helper `readSummary`, line 354). A required field changes those fixtures. The ruling follows "Closing it", which names the fixtures of `parity-report-ts.test.ts` only. The optional field fails safe: a summary without it is refused by the report. If the maintainer prefers it required, that is a follow-up of a few fixture lines. |
| D1, source | The identity `main` has just checked | `executeSharded` reads `<sweepDir>/summary.json` itself | The same fixtures have no `summary.json`, so every `executeSharded` test would throw. It would also read the file a second time. |
| D2, place | Inside `parseTsSummary`, in the parameter type | A separate `assertSameOracle` called by `buildReport` | `buildReport` is not exported and has no test, so a forgotten or removed call would go unseen. The required property is checked by the compiler, and the comparison by the parser's tests. |
| D2, scope | Commit and ordered patch list | The whole `oracle-build.json`, or the sweep's `wallMs` as a run id | #139 D2 settled the identity: `build.sh --record-only` rewrites `builtAt` with the same code. |
| D3 | Export the three helpers | Copy them into `parity-report-ts.ts` | The comparison has to stay the same on both sides of the link. |
| D5 | No regeneration | `--write` after the evidence run | Only wall-clock cells would move. #209 and #248 both regenerate the report. |
