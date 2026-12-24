<!-- SPDX-License-Identifier: EPL-2.0 -->

# Agent notes: sweep-cache-oracle-identity (issue #139, 2026-12-09)

## Observation: the corpus sweep was the one oracle cache with no oracle-build.json stamp

- **Context**: deciding how to tie the corpus sweep cache to the oracle's patch series.
- **Finding**: every other oracle cache (phase, order, placement, routing, labels, compound, pipeline, loops, elkj,
  elkt, dot-export sweeps) stamps itself with `cat oracle-build.json`. The corpus sweep
  (`$ELK_ORACLE_DIR/sweep/<elk>-<models>/`) recorded only the two commits, so a behavioural oracle patch (0004) left a
  cache that looked current. Since #139, `summary.json` records `oracle: { commit, patches }`, and the two readers
  compare only those two fields, not the whole file: `build.sh --record-only` rewrites `builtAt` (#179), which would
  make a whole-file stamp look stale.
- **Impact**: a later behavioural oracle patch now makes `parity-report.ts` and `ts-layout-compare.ts` exit 2 with
  "rerun tools/oracle/sweep.sh" until the sweep is rerun. Every sweep from before #139 is refused in the same way.
  Superseded 2026-12-18: the TS summary records the oracle too, and `parity-report.ts` requires it to equal the
  sweep's (#208, `plans/ts-summary-oracle-identity/`).
- **Confidence**: High.
- Superseded 2026-12 by oracle-identity-reader (#260): the listed sweeps hash the manifest without `builtAt`
  (`oracle_manifest` of `tools/lib/oracle-identity.sh`), not `cat oracle-build.json`.

## Observation: the oracle directory is still resolved in several places

- **Context**: `sweep.ts` was at the 500-line limit exactly, so the change moved its `resolveOracleDir()` copy (and
  `parity-report.ts`'s identical one) into one export in `tools/corpus/census.ts`.
- **Finding**: the same `ELK_ORACLE_DIR`-or-`../elk-oracle` expression remains in `ts-layout-pipeline.ts`
  (`resolveSweepDir`, env passed as a parameter, tested) and `test/corpus/label-sizing-sweep.test.ts:35` (which uses
  `??`, so an empty `ELK_ORACLE_DIR` gives a different answer there). (The private `SUMMARY_FILE` constants and the
  `isRecord` copies were folded into `tools/corpus/sweep-oracle.ts` by the mission's review fixes.)
- **Impact**: a cleanup could route all of them through the exports. The empty-string difference in the test file is a
  behaviour difference to check before unifying it.
- **Confidence**: High.

## Observation: the full corpus oracle sweep is fast but loads the machine

- **Context**: T2's `tools/oracle/sweep.sh` at the pin with patches 0001-0004.
- **Finding**: 18,930 cases in 111 s with 8 shards, but the 1-minute load average went from about 5 to 102 during
  the run and was back under 12 about two minutes after it ended. The TS sweep (`ts-layout-compare.ts`) after it took
  73 s (`wallMs` 72,580).
- **Impact**: wait for the load to fall after the oracle sweep before a TS sweep or the full suite.
- **Confidence**: High.
