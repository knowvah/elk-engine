<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: parity-report-patch-label (issue #209)

"The ruling" is the maintainer's comment on #209 of 2026-12-12: the label may be renamed so that it also covers carried upstream
patches, "for example 'Oracle patches'", with the matching assertion changed to the new label only, and the report regenerated
by script.

- **D1. The label is `Oracle patches`.** `headerLines` writes `- Oracle patches: <list>`, with `none` for an empty list as today.
- **D2. The intro says "plus the patches listed."** Line breaks may move. The JSDoc of `ReportContext` says "applied patches".
- **D3. The AD-13 edit is one string.** In `test/corpus/parity-report.test.ts:125` `Oracle seam patches:` becomes
  `Oracle patches:`. No other existing line of the test changes. New cases are additions.
- **D4. Regenerate from the oracle sweep that exists, with a fresh TS sweep.** The inputs are the default sweep of 2026-12-09 (18,930
  cases, same commit and patch list as `oracle-build.json`) and a new `ts-layout-compare.ts --out` run, which #208 requires to name
  its oracle. No new oracle sweep: since `39b9b689` it would add 4,490 Graphviz cases, all `oracle-error` (#256).
- **D5. The ten new Graphviz rows stay.** The report has a row for every algorithm the oracle lists, so
  `graphviz.{circo,dot,fdp,neato,twopi}` appear in both tables with "no cases" cells. That is the generator's rule (D9) and true of
  this sweep. Do not filter them.
- **D6. Texts that mean real seams stay:** `docs/conformance.md` § 1 and § 4, `tools/oracle/README.md`, `tools/oracle/run.sh`,
  `docs/architecture/elk-upgrade.md`, `.agent-notes/conformance-corpus.md`. They speak of `0001`-`0003`, or of how a seam patch is
  made. `docs/conformance.md:86-89` already defines both kinds.

## Auto-confirmed (unattended)

All of the above, at planning, 2026-12-18.

| Decision | Chosen | Rejected | Evidence |
| ---- | ---- | ---- | ---- |
| D1 | One list, neutral label | Two lists, "seam" and "carried upstream" | `oracle-build.json` records file names only, so the tool would need a table of kinds to maintain. The ruling allows a label change only, and names this label. |
| D2 | Change the intro and the JSDoc too | Label only | The issue names all three sites. No test asserts the intro, so no ruling is needed for it. |
| D4, sweep | Reuse the sweep of 2026-12-09 | Rerun `sweep.sh` | `sweep.sh --plan-only` printed 23,420 cases at planning; a ten-case Graphviz probe into a scratch directory gave 10 `oracle-error` (#256). `parity-report.ts` accepts the existing sweep, since commit and patch list are equal. |
| D4, method | `parity-report.ts --write` | Edit two lines of the file by hand | The ruling says by script, and the file is compared byte for byte. |
| D4, timing | Do it before #248 | Wait for the pin move, which drops `0004` | The label is wrong today, and a neutral label is right before and after. #248 regenerates the report anyway. |
| D5 | Keep the rows | Leave out algorithms without a case | Landed tests pin a row for an algorithm with no case ("names why an algorithm without any case has empty cells"). |

## Operational readiness

Local tooling and a generated document: no SLI, alert, trace, load or on-call story. Reversible by reverting the commit. No API
or data contract changes. Nothing in this mission is irreversible.
