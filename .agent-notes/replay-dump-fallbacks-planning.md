<!-- SPDX-License-Identifier: EPL-2.0 -->

# replay-dump-fallbacks: planning observations (issue #184, 2026-12-12)

Measured in a scratch clone of `3f11258d`, over `src/alg/layered` and `test/helpers` (499 files, 24,494 tests).

## Observation: the site replay patch re-encodes most values to themselves

- **Context**: instrumenting `layered-site-replay-dump.ts` to compare each value before and after the patch.
- **Finding**: 26,494 values visited. The JSON is identical for `LayoutAlgorithmData` 8,109, `Spacings` 7,988, `Random`
  7,988, `LinkedHashMultimap` 1,178, `SelfLoopHolder` 212, the two `ShrinkWidthManager` twins 187, `Map` 52 and
  `LayoutOptionProxy` 38, because `Ctx.encode` has the same fallback. Only LGraph elements outside the graph change, from
  `{ class: 'LEdge' }` to `{ ref: 'x/e0' }`. #144's table counted visits, not changes.
- **Impact**: for those classes the module can go without any new encoding.
- **Confidence**: High

## Observation: the recorders' `IGNORED_IDS` does not apply to the full dump

- **Context**: #144's open question on `Random` and `Spacings`.
- **Finding**: it filters `changed` only. All 1,236 recorded full dumps hold `random` and `spacings`.
- **Impact**: a TypeScript dump without them would depart from the recorder. With both encoded and compared, every replayed
  row still matches.
- **Confidence**: High

## Observation: no recorder writes `x/<kind><k>` in a dump

- **Context**: what the patch's `{ ref: 'x/…' }` corresponds to.
- **Finding**: only the site recorder's `Ctx` sets the encoder's `namer`; every `Dump` builds its own `Encoder` without
  one and records `{ class: '<Java name>' }`. The one consumer of the TypeScript form is the site picker `outsideRefs` of
  `layered-compound-replay-mutation.test.ts` (4 tests fail without it).
- **Impact**: the patch cannot be deleted without editing a frozen test.
- **Confidence**: High

## Observation: the import dump is the `changed` baseline

- **Context**: sharing the fallback between the two encoders.
- **Finding**: for a graph that was never normalised, `layered-phase-replay-dump.ts` compares `Ctx.encode` output with the
  import dump by JSON text.
- **Impact**: an encoding added to `dumpLGraph` alone can produce a spurious `changed` entry.
- **Confidence**: High (read from the code; no row showed it)
