<!-- SPDX-License-Identifier: EPL-2.0 -->

# resize-zero-size-nan (#108): observations

## Observation: which corpus `NaN` outputs come from `ElkUtil.resizeNode`

- **Context**: weighing the defect for knowvah/elk#44 with a traced `ElkUtil` ahead of the oracle jars.
- **Finding**: in the sweep cache for `8bca22f4` with patches 0001-0004, 1,070 outputs hold a bare `NaN` or `Infinity`. The first
  non-finite port position comes from `ElkUtil.resizeNode` in all of `fixed` (261), `sporeCompaction` (271), `sporeOverlap` (245)
  and `box` (5), and in the 26 sporeOverlap throws. `disco` (191), `radial` (90) and `layered` (7, all
  `213_componentsCompaction`) have other causes, not diagnosed here. (Since then: `213_componentsCompaction` is knowvah/elk#45,
  `plans/oracle-nan-exceptions/mechanisms/M2-components-compaction.md`.)
- **Impact**: when the fork fix is carried, about 800 cases of those four algorithms change, the pin tests of this mission among them.
- **Confidence**: High (every case traced)

## Observation: a graph of two lines and no options has a `NaN` port

- **Context**: shrinking the repro.
- **Finding**: `port p1` and `node c1` in an `.elkt` file give `p1` y `NaN` on the oracle and in the port. Root ports on an unsized
  root graph are enough; the default algorithm (layered) sets the side and calls `resizeNode`.
- **Impact**: a scratch graph with root ports and no root size has a `NaN` that is not the defect under study. Set a root size.
- **Confidence**: High

## Observation: `oracle-build.json` plus `run.sh`'s bundle list is enough to rebuild the oracle classpath in a script

- **Context**: running traced class copies over 1,096 sweep cases (7 s in one JVM).
- **Finding**: the rerun of only the interesting cases takes a JSON Lines file with the fields `run.sh --cases` documents; for a
  `retarget` row set `algorithm`, for a `native` row leave it out. `disco` outputs always differ between runs in the identity hash
  of `debug.discoGraph`.
- **Impact**: a causal claim about a set of corpus cases can be traced case by case; a sample is not needed.
- **Confidence**: High

## Observation: what changes when the fix of knowvah/elk#44 is carried

- **Context**: the mission pinned the defect's output in tests and named the issue in the docs.
- **Finding**: `git grep 'knowvah/elk#44'` finds the pins and the prose. To change, under a ruling (AD-13): the free-port and ratio
  rows of "a node of size 0" in `ElkUtilSizing.test.ts` and the throw test of `OverlapRemovalLayoutProvider.sites.test.ts`. To stay:
  the `FIXED_POS` rows and the size 1 control. The counts in `docs/conformance.md`, `docs/architecture/alg-packing.md` and
  `docs/parity-report.md` (26 throws, the bare `NaN` outputs) come from the sweep.
- **Impact**: sweep again before reading the cache (its key does not cover the patch series, see `spore-scanline-0004.md`).
- **Confidence**: High

## Observation: outside load can time out `phase-sweep.test.ts` without a mismatch

- **Context**: `npm run coverage` at planning, with the load average above 100 from other projects.
- **Finding**: `test/corpus/phase-sweep.test.ts` ran into its 900 s limit while it logged `mismatches=0`. The file alone then passed
  in 203 s, and so did a full rerun.
- **Impact**: check `uptime` and the `mismatches` line before reading this timeout as a defect. Rerun; do not raise the limit.
- **Update (2026-12-19, #236)**: the sweep is now the four files `test/corpus/phase-sweep-<n>.test.ts`, each with the 900 s limit. The
  advice to rerun still holds for the other limits (`CONTRIBUTING.md`).
- **Confidence**: High (one occurrence)
