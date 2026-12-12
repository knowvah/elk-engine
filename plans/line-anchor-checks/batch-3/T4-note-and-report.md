<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the `sloppy_overlaps_2` note (#174 item 2)

**Context.** [D5](../decisions.md#d5), [D6](../decisions.md#d6). Runbook: `docs/architecture/parity-dashboard.md` § 7, steps 3-5 and 8.

## Steps, from `packages/elk-engine/`

1. `tools/corpus/ts-findings.json:5`: `within 1e-13` becomes `within 4.55e-13`. `docs/architecture/alg-trees.md:330`:
   "geometry agrees within 1e-13" likewise.
2. Load at most 12. `nice -n 10 npx tsx tools/corpus/ts-layout-compare.ts --out "$TMPDIR/ts-186.json"`. Expected: exit 1,
   `findings=1`. Do not run the oracle sweep; the cached one is current.
3. `npx tsx tools/corpus/parity-report.ts --write --ts-summary "$TMPDIR/ts-186.json"`, then the same command without
   `--write`. Both exit 0.
4. Read `git diff` of the report. Expected: the finding's line, the `TS ms` cells, and perhaps the wall time in the "TS
   sweep" header line. Journal it, with the Node version.
5. `ps` shows no `ts-layout-worker`.

## Acceptance

- Given the corrected note, when the report is regenerated, then its `## TS findings` line says 4.55e-13.
- Given the report's diff, then no count, verdict or oracle cell changed.
- Given `git grep -n '1e-13' -- docs packages/elk-engine/tools/corpus`, then no statement about `sloppy_overlaps_2` says 1e-13.

**Quality bar.** `npx vitest run test/corpus/parity-report.test.ts test/corpus/parity-report-ts.test.ts`.
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
