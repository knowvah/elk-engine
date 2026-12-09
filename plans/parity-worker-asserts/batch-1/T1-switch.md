<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the `--assertions` switch, the summary field, the report's refusal and the end-label rule

## Context

This task implements [D1](../decisions.md#d1) (the flag and the worker), [D3](../decisions.md#d3) (the summary field
and the report's refusal), [D4](../decisions.md#d4) (the rule in `layoutToJson`) and [D6](../decisions.md#d6) (the
in-process path ignores the flag). Write each test red first, then the code.

## Write-set

- `tools/corpus/ts-layout-protocol.ts`: the constants and `workerAssertionsEnabled`.
- `tools/corpus/ts-layout-worker.ts`: one call inside the `v8 ignore` block.
- `tools/corpus/ts-layout-compare.ts`: `parseArgs`, `Options`, `runOptions`, the `executeSharded` meta, and the `Options`
  doc comment for D6.
- `tools/corpus/ts-layout-classify.ts`: `TsSweepSummary.assertions?`.
- `tools/corpus/ts-layout-pipeline.ts`: `layoutToJson`.
- `tools/corpus/parity-report-ts.ts`: `parseTsSummary`.
- `test/helpers/ts-layout-worker-deps.ts`: a new `ASSERT_MARK`. A case id holding it runs `devAssert(() => false)`;
  every existing mark and behaviour stays.
- New `it` blocks, added to existing `describe`s or in new ones, in `test/corpus/ts-layout-compare.test.ts`,
  `test/corpus/ts-layout-shards.test.ts` and `test/corpus/parity-report-ts.test.ts`.
- The journal.

## Read-set

- `tools/corpus/ts-layout-shards.ts:85-90` (`spawnWorker`).
- `test/helpers/unsized-end-labels.ts` and `test/helpers/with-assertions.ts`.
- `src/java/lang/DevAssert.ts`.
- `test/corpus/ts-layout-shards.test.ts:1-115` and `:157-172`, for the fixture, hook and `TSX` conventions.
- `test/corpus/ts-layout-compare.test.ts:261-277` and `:407-433`.
- `test/corpus/parity-report-ts.test.ts`, for its summary fixture builder.

## Steps

1. **Protocol (D1).** Add `WORKER_ASSERTIONS_ENV`, `ASSERTIONS_ON`, `ASSERTIONS_OFF` and `workerAssertionsEnabled`.
   - Test, in the shards file's "worker protocol" `describe`: `'on'` gives true; `undefined`, `''`, `'off'`, `'1'` and
     `'ON'` give false.
2. **Flag (D1, D6).** Extend `parseArgs` and `runOptions`, and add the meta key in `executeSharded` (D3).
   - Test: `parseArgs(['--assertions', 'on'])` and `(['--assertions', 'off'])` give `assertions: true` and `false`.
   - Test: `--assertions yes` throws the D1 message, and `--assertions` with no value throws the existing
     `requires a value`.
   - The landed `toEqual` of `[]` stays unchanged and green.
3. **Worker end to end (D1, D3).** Add `ASSERT_MARK` to the hook module.
   - Test with `executeSharded` over the shards fixture, one shard, the hook `env`, and a row whose id holds the mark.
     With `--assertions on`, the case is `ts-only-throw` with detail `TS threw AssertionError`, and the `--out` JSON has
     `assertions: true`.
   - Test the same without the flag, with `env` also carrying `[WORKER_ASSERTIONS_ENV]: 'on'`, which the flag's
     default must override. The case is `ok`, and the JSON has no `assertions` key.
   - Keep the shards file's existing reaping checks (`liveForkedPids`) green.
4. **Rule (D4).** Wrap the engine call in `layoutToJson`.
   - Test, in the compare file's `layoutToJson` `describe`: build a minimal graph inline (elkt or JSON) with an unsized
     end label that reaches `EndLabelPreprocessor.java:377`.
     - Prove it fires first: running the same steps without the rule under `withAssertions(true, …)` throws
       `AssertionError`. The executor finds a small model by shrinking `tests/layered/edge_label_placement/
       labelStacking_down_up.elkt` (direction `DOWN`, the T6 evidence of `plans/dev-assert-restore/decision-journal.md`).
     - Then show that `layoutToJson` of that graph, under `withAssertions(true, …)`, returns output whose node ids and
       count are asserted.
   - If no inline model under about 30 lines fires, journal it. Then pin the rule's effect through a graph that
     `hasUnsizedEndLabel` selects, with the switch observed to be off inside the layout. Use the narrowest observation
     the code allows without a hook in `src/`.
5. **Report (D3).**
   - Test: `parseTsSummary` of the file's fixture summary plus `assertions: true` throws the D3 message.
   - The fixture without the key still parses: that is the existing tests, unchanged.
6. **Gates.**
   - `npm run typecheck`, then `npx prettier --check` on the changed files.
   - `npx tsx tools/complexity/check.ts tools/corpus test/helpers/ts-layout-worker-deps.ts`: no violation line.
   - The README's affected-file run: counts equal the baseline plus the new tests, journaled (R1).
   - Make one temporary commit: `git -c commit.gpgsign=false commit -m "wip(parity-worker-asserts): t1"`.

## Interface outputs (consumed by T2)

- CLI: `npx tsx tools/corpus/ts-layout-compare.ts --assertions on --out <file>` writes a `TsSweepSummary` with
  `assertions: true`. Without the flag, or with `off`, the summary has no `assertions` key.
- A firing assert's outcome: `category` is `ts-only-throw` or `mismatch`, and `detail` contains `TS threw AssertionError`.

## Acceptance criteria

- Given `--assertions on` and a case that runs `devAssert(() => false)` in a worker, when the sharded sweep runs, then
  that case is `ts-only-throw`, `TS threw AssertionError`, and the summary has `assertions: true`.
- Given no `--assertions` flag and `TS_LAYOUT_WORKER_ASSERTIONS=on` in the inherited environment, when the sweep runs,
  then the worker runs with assertions off (the case is `ok`), and the summary has no `assertions` key.
- Given a summary with `assertions: true`, when `parseTsSummary` reads it, then it throws the D3 message. Given one
  without the key, then it parses as before.
- Given the D4 fixture with assertions on, when `layoutToJson` lays it out, then no `AssertionError` is thrown and the
  output holds the asserted nodes, while the same layout without the rule throws `AssertionError`.
- Given `git diff <base> -- test/`, then no existing `it(`, `describe(` or `expect(` line is changed or removed.

## Observability

The summary's `assertions` key records the mode, and the report refuses such a summary at its boundary. Nothing runs in
production: `tools/` and `test/` are not part of the npm package.

## Rollback

Reversible: revert the commit.
