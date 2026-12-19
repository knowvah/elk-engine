<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: compare `random` and `spacings` in the full dump

## Context

`comparable` (`test/helpers/layered-phase-replay-compare.ts:114-139`) normalises both dumps before `compareLGraphDump` reads
them, and drops the ids of `ignoredProperties()` from each graph's own properties. Both encoders write two of the three ids
alike since #184, and neither side ever holds the third (D1).

## Task

Paths are relative to `packages/elk-engine/`.

1. **Cases first.** Append one `describe` to `test/helpers/layered-phase-replay-compare.test.ts`; change no existing line. Build
   it as D3 says: the recorded dump against itself gives `[]`, and each variation gives exactly one
   `{ where: 'dump', message }`. Assert the whole list, not its length.

   | Replayed graph's properties | Message |
   | --------------------------- | ------- |
   | no `random` | `graphs[0].properties.keys: expected [<sorted ids>], actual [<sorted ids without it>]` |
   | no `spacings` | the same for that id |
   | extra `processors` | the same with the id added to the actual side |
   | `random: { class: 'java.lang.Object' }` | `graphs[0].properties[random]: expected {"class":"Random"}, actual {"class":"Object"}` |
   | `spacings.fields.graph: { ref: 'g1' }` | `graphs[0].properties[spacings].fields[graph]: expected {"ref":"g0"}, actual {"ref":"g1"}` |

   Copy the recorded object before changing it. Run the file and journal the red run: the five variations fail with `[]`.
2. **Comparer** (D1). In `layered-phase-replay-compare.ts` remove the filter, the `graphLevel` parameter and the import of
   `ignoredProperties` (the other three imports of that line are types: `import type`). Correct the two doc comments: that of
   `comparable`, and that of `compareFullDump`, which says the three ids are ignored.
3. **Comments** (D2). `layered-phase-replay-dump.ts:50`: the ids `changed` leaves out, as the recorders' `IGNORED_IDS` does; the
   full dump is compared with them. `layered-routing-replay-rows.ts:27-31`: `splines.route.start` is left out of `changed` and
   of the full dump; `processors`, `random` and `spacings` are left out of `changed` only.
4. Run the T1 gates of the [README](../README.md#quality-gates). Planning got 525 files, 24,812 passed, 12 skipped with six new
   cases.
5. **Controls,** each run over the same two directories, journaled with its failure count, and reverted before the next:
   - `layered-framework-replay.ts:243`: misspell `java.util.Random`. Planning: 2,640 tests fail, on `properties[random]`.
   - `layered-framework-replay.ts:271`: encode the `graph` field of `Spacings` as `{ ref: 'g9' }`. Planning: 2,640 fail, on
     `properties[spacings]`.

   The counts include 8 unit cases under `test/helpers`; the evidence is the 2,632 replay tests under `src/alg/layered`.
   Check that `git diff` no longer lists
   `layered-framework-replay.ts` afterwards.
6. Make a temporary commit.

## Write-set

`test/helpers/layered-phase-replay-compare.test.ts`, `test/helpers/layered-phase-replay-compare.ts`,
`test/helpers/layered-phase-replay-dump.ts`, `test/helpers/layered-routing-replay-rows.ts`.

Never edit a comment under `tools/vectors/`: the vector cache key covers the recorder sources, so it would make them record
again.

## Read-set

- [decisions.md](../decisions.md)
- `test/helpers/layered-phase-replay-compare.ts:73-155`; its test file, `:70-133`
- `test/helpers/layered-framework-replay.ts:225-282`, `:657-665`; `test/helpers/layered-framework-replay.test.ts:73-118`
- `test/helpers/layered-phase-replay-dump.ts:1-60`, `:175-242`; `test/helpers/layered-routing-replay-rows.ts:26-32`

## Interface contracts

`compareFullDump(actual: Expected, expected: Expected): Diff[]` keeps its signature. Nothing is consumed by T2.

## Acceptance criteria

- Given the recorded dump on both sides, when `compareFullDump` runs, then it returns `[]`.
- Given a replayed graph without `random` or without `spacings`, when it is compared with the recording, then one `dump`
  difference names both key lists.
- Given a replayed `spacings` whose `graph` is `g1`, when it is compared, then the one difference names `g0` and `g1`.
- Given every recorded layered row, when its suite replays it, then no test that passed before fails.
- Given `git diff <base>` of the test file, when it is read, then it has no removed line.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
