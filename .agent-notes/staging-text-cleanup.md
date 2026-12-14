<!-- SPDX-License-Identifier: EPL-2.0 -->

# Notes: staging-text-cleanup (issue #130, 2026-11-27)

## Observation: a phrase grep finds about two thirds of the stale staging comments

- **Context**: Rerunning the planning grep, then reading the files it named.
- **Finding**: The planning patterns ("staged until", "throws until", "until T[0-9]+" …) hit 44 files. Reading those
  files showed the same claim in other words: "keeps throwing until a later task wires them", "is wired later", "the
  arms of 7g that are still unported", "not yet ported", "the rows stop at the first slot whose processor is not wired
  yet", "stay 7e", "is 7g's to recheck". A second grep (`wires? (it|them)`, `later (task|mission)`,
  `not yet (ported|wired)`, `still (staged|pending|unported)`, `stay 7[a-h]`, `is 7[a-h]'s`) added 11 rows to the 37
  of the brief. Many hits of that second grep are true attributions ("the enum arm is wired by T8") and stay.
- **Impact**: For a "stale text" class, grep for the tense markers too, and expect to classify by reading: the
  attribution form and the staged-state form differ only in tense.
- **Confidence**: High.

## Observation: no layered arm throws "ported in mission" any more, so the detectors in the tests are dead

- **Context**: Deciding what each "skipped while staged" comment should say now.
- **Finding**: No file under `src/` (tests apart) or `test/helpers/` contains "ported in mission", and
  `IntermediateProcessorStrategyCreate.ts` has 59 arms and one `throw` (`default`, `IllegalArgumentException`). So
  `unportedMember` (two copies), `available` / `runnable` (`EndLabelPreprocessor.test.ts`), the `vi.mock` stub of
  `DebugUtilLogged.test.ts`, `isWired` (`ComponentsProcessor.test.ts`) and `created`'s catch
  (`layered-pipeline-replay-names.ts`) never take their staged path. Two filters still act:
  `HorizontalGraphCompactor.test.ts` leaves 35 of 128 rows out and `WrappingRows.test.ts` 8 of 143, by a fixed list of
  arm names, not by a throw. Listed in #197.
- **Impact**: Removing the filters changes row counts (ruling R1); removing the detectors changes nothing that runs.
- **Confidence**: High (grep of the tree; the two filters read at their `it` blocks).
- **Superseded (2026-12-12, #206)**: The detectors and the filters are gone. A third filter existed, in
  `GraphTransformer.test.ts` (39 of 606 rows); see `staging-detectors-planning.md`.

## Observation: a recorder's refusal rule outlives the mission that ported the refused processor

- **Context**: Site B12, "`HYPEREDGE_DUMMY_MERGER` (7e) … refuses most ptolemy P4 rows until 7e".
- **Finding**: `LayeredPlacementVectors.java` still lists `HYPEREDGE_DUMMY_MERGER` in `REFUSAL_CATEGORIES` and
  `ACCEPTED_REFUSALS`; 7e did not widen 7d's recorder, it recorded those levels in its own
  (`LayeredRoutingVectors.java:53`, `layered-routing.json`). The placement sweep runs the same program, so its
  "6,440 of 8,410 refused" is still what a run gives. "Until 7e" was never going to come true for that file.
- **Impact**: A doc line "refused until mission X" is rewritten to "this recorder refuses it; X's recorder records
  it", not to "recorded since X". Check the recorder's `REFUSAL_CATEGORIES` before rewording.
- **Confidence**: High for the rule (read); the sweep count was not rerun.

## Observation: keeping a rewritten table cell at its old width keeps Prettier from re-padding the table

- **Context**: Rewriting one cell of the runbook table in `docs/architecture/alg-layered-placement.md`.
- **Finding**: Prettier pads every cell of a Markdown table to the widest cell of its column. A cell that grows past
  the column width re-pads every row and turns a one-line prose fix into a whole-table diff. A new text no longer
  than the old cell, padded with spaces to the old cell's length, leaves `prettier --check` clean and the diff at one
  line.
- **Impact**: For prose-only doc fixes inside a table, measure the cell first.
- **Confidence**: High.

## Observation: `layered-order-vectors.sh` cold takes about 9 s

- **Context**: D2's rerun after the comment edit in `LayeredOrderVectors.java`.
- **Finding**: `ELK_VECTORS_CACHE=off`, `nice -n 10`, load 7: 9 s wall, 808 rows, 3,761,948 bytes, byte-identical to
  the committed ref. A comment edit in a single-file recorder source costs one such run to prove under gate 7.
- **Impact**: For the small recorders, proving "output unchanged" is cheaper than asking whether a rerun is needed.
- **Confidence**: High (one run).
