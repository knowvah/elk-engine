<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: design and record discriminating site rows

One task. At the end, the labels recorder writes the new `sites/AlternatingLayerUnzipper/*` rows, the ref is
re-recorded by script (append-only, D4), and every new row replays green. If T1 left no killable survivor, T2 records
nothing and says so in the journal.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-oracle-rows.md) | New site rows after Sc15; cold and warm record; append-only proof; the two `sites:` literals (R1) | orchestrator | `tools/vectors/LayeredLabelsVectors.java`, `test/golden/refs/java/layered-labels.json`, `src/alg/layered/LayeredLabelsVectors.test.ts:123`, `test/helpers/layered-labels-replay-rows.test.ts:96`, plan files | T1 | [x] |

Gate: `npx vitest run src/alg/layered/LayeredLabelsVectors.test.ts test/helpers/layered-labels-replay-rows.test.ts`
green with the sweep dirs off; the append-only script reports 0 changed base rows.
