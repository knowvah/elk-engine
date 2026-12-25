<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: check every vector stamp, and stamp the two label refs

Paths are under `packages/elk-engine/`; run commands from there.

## Task

1. **Save the base outputs.** Into `$TMPDIR/stamps/before`, run the two scripts in all four modes (commands below) and check
   that each output is byte-identical to its committed ref, or, for the corpus mode, to
   `$ELK_ORACLE_DIR/sweep/label-sizing/label-sizing-corpus.json`. All four were at planning. If one is not, stop 1 applies to
   the machine, not to your edit: halt and journal it.
2. **Write the test** (D1, D2): the unit cases for the five offender kinds and for a clean set, then the live case. Run it and
   journal the red run. The live case must name exactly `label-sizing.json` and `layered-label-metrics.json`.
3. **Stamp the recorders and their scripts** (D4, D6, D7):
   - `LabelSizingVectors.java`: `header()`, and the header `remeasureAwt` writes. Update the four format descriptions in the
     header comment.
   - `label-sizing-vectors.sh`: read the pin in `run_program` and pass it on the `java` line.
   - `LayeredLabelMetricsVectors.java`: the header and its format comment, which also says what the stamp means (D7).
   - `layered-label-metrics-vectors.sh`: read `tools/oracle/ELK_COMMIT` and pass it on the `java` line.
4. **Record into `$TMPDIR/stamps/after`** in all four modes and diff against `before`. Each of the four outputs must gain
   exactly one line, `  "oracle": "8bca22f4…",`, as line 3. Then run the two scripts on `test/golden/refs/java` and check
   `git diff --numstat -- test/golden/refs`.
5. **Remove the count** (D3) from `test/architecture/elk-pin.fitness.test.ts`.
6. **Show that the test bites on the real refs.** Two scratch edits, each reverted with `git restore` or a re-record, each
   failure message journaled: change one digit of the stamp in `force.json`; delete the `elkCommit` line of `graph.json`.
   `git status` afterwards lists only the write-set.
7. Confirm and journal that `LayeredRoutingSweep.java` writes `test/corpus/.routing-sweep/results.jsonl` through
   `tools/oracle/routing-sweep.sh` and no file under `refs/java/`, so it needs neither a stamp nor a list entry.

```bash
export ELK_MODELS_DIR=~/git/eclipse-elk/elk-models; D="$TMPDIR/stamps/before"; mkdir -p "$D"
nice tools/vectors/label-sizing-vectors.sh "$D"
nice tools/vectors/label-sizing-vectors.sh --corpus "$ELK_MODELS_DIR" "$D"
nice tools/vectors/label-sizing-vectors.sh --remeasure-awt "$D"
nice tools/vectors/layered-label-metrics-vectors.sh "$D"
LABEL_SIZING_SWEEP_DIR="$TMPDIR/stamps/after" npx vitest run test/corpus/label-sizing-sweep.test.ts   # step 4: 759 models
```

## Write-set

`test/golden/vector-ref-stamps.test.ts`, `test/architecture/elk-pin.fitness.test.ts`, `tools/vectors/LabelSizingVectors.java`,
`tools/vectors/label-sizing-vectors.sh`, `tools/vectors/LayeredLabelMetricsVectors.java`,
`tools/vectors/layered-label-metrics-vectors.sh`, and by script only `test/golden/refs/java/label-sizing.json` and
`test/golden/refs/java/layered-label-metrics.json`.

## Read-set

`tools/elk-pin.ts`; `test/corpus/corpus.ts` (`repoRoot`); `tools/vectors/AlgCommonVectors.java` (`elkCommit` and the header it
writes); `tools/vectors/graph-vectors.sh` (how an uncached script passes the pin); the last case of
`test/golden/oracle-refs.test.ts`.

## Interface contracts

Output for T2: the test's path, the header `{ jdk, oracle, … }` of all four outputs, and the meaning of the stamp in D7.

## Acceptance criteria

- Given the tree after step 4, when the new test runs, then it passes over 71 refs, 14 of them exempt.
- Given a stamped ref with another sha, when the test runs, then it fails naming the ref, its stamp and the pin.
- Given an unlisted ref with no stamp, or a listed ref with one, when the rule runs, then it reports that ref.
- Given the re-recorded refs, when `git diff --numstat` runs over `test/golden/refs`, then it prints two rows, `1 0` each.
- Given a run without `-Delk.commit`, when either program starts, then it throws before it writes a file.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
