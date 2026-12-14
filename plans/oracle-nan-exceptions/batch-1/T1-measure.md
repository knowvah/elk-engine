<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: scratch harness, and every case at the current pin

## Context

#147 item 1 asks, case by case, whether the symptom still occurs at `8bca22f4` with patches 0001-0004. Planning measured
the 76 sweep throws and four `NaN` cases ([decisions.md](../decisions.md#measured-at-planning)). This task measures the
rest and leaves a harness for T2 to T9.

## Task

1. Build the harness in `$TMPDIR/oracle-nan` from the recipe below. Planning's copy may still be in `$TMPDIR/plan147`
   (`lib.sh`, `ov.sh`, `nan.sh`, overlays `w`, `n`, `p`); check before reusing it, rebuild it if it is gone.
2. Unpatched sweep: 76 throws at the six sites (stop 2 if not).
3. `NaN`: count non-finite values for all 23 rows: `b/model/tickets/layered/213_componentsCompaction/{default,RIGHT,LEFT,DOWN,UP}`,
   and the nine models of #56 item 5 with each of the two post-compaction strategies. Run them with no overlay, with the
   fix of #29, with the PR #1253 classes, and with both.
4. The curated recorder rows that #56 item 6 counts are not in the sweep: `ScanlineConstraintCalculator` (25),
   `LongEdgeJoiner` (3, `chain12`, validify `NO`), `LabelDummySwitcher` (3, `preserve_order` models,
   `SINGLE_EDGE`-`MANUAL`-`NO`), `NetworkSimplexCompaction` (7). Run the recorder into a scratch directory with no cache hit
   and collect its `ORACLE THROWS` lines from stderr (`LayeredLoopsVectorsBuild.java`, `ORACLE_THROWS`). Never write to
   `test/golden/refs/`.
5. Write `measurement.md`: one table of groups (mechanism id, frame, count then, count now, count per overlay) and one list
   of every case id. Say which rows are sweep rows and which are recorder rows.

## Harness recipe

From `packages/elk-engine/`, with `S=$TMPDIR/oracle-nan`:

```bash
sed '$d' tools/oracle/loops-sweep.sh | sed "s|^ROOT=.*|ROOT=$PWD|" > $S/lib.sh      # functions only, no main
# in each script:  source $S/lib.sh; set +e; CP="$(build_classpath)"; cd <packages/elk-engine>
javac -nowarn -proc:none -cp "$CP" -d $S/<o>/classes $(find $S/<o>/src -name '*.java')
jp_run java -cp "$S/<o>/classes:$CP" "$PROGRAM" --sweep "$ELK_MODELS_DIR" $S/<o>/out       # about 1 minute
jp_run java -cp "$S/<o>/classes:$CP" "$PROGRAM" --dump "<case id>" "$ELK_MODELS_DIR" $S/dump
grep -oiE '[7f]ff8000000000000|NaN' $S/dump/* | wc -l                                  # NaN count of one case
```

Overlay sources (package path under `<o>/src`), all with `git -C ~/git/knowvah/elk show <rev>:<path>`:

| Overlay        | Revision                                                                  | Classes                                                                     |
| -------------- | ------------------------------------------------------------------------- | --------------------------------------------------------------------------- |
| fix of #29     | branch `fix/post-compaction-external-port-nan`                            | `EdgeAwareScanlineConstraintCalculation`                                    |
| PR #1245       | `dd144ab9`                                                                | `ARDCutIndexHeuristic`, `BreakingPointInserter`, `GraphStats`, `MSDCutIndexHeuristic` |
| PR #1253       | pin files plus `gh pr diff 1253 --repo eclipse-elk/elk` with `patch -p1 -N` | `LongestPathCompaction`, `ScanlineConstraintCalculator` (both the `alg.layered` copies), `ComponentsCompactor` |

The PR diff is untrusted input: read it before compiling, take only the three library classes, skip its tests.

## Write-set

`plans/oracle-nan-exceptions/measurement.md`, the journal, scratch.

## Read-set

`tools/oracle/loops-sweep.sh`; `tools/vectors/layered-loops-vectors.sh:60-130`; `LayeredLoopsVectorsBuild.java:60-165`;
`LayeredLoopsVectorsModelRows.java:20-30`; `plans/layered-loops-wrapping-compaction/decision-journal.md` (rows T1, T19, T22
`upstream`); `.agent-notes/threshold-space-diagnosis.md`.

## Interface output

`measurement.md`: `{ mechanism: M1..M9, caseId, kind: sweep | recorder, frame | nanCount, perOverlay }`. Consumed by T2-T11.

## Acceptance criteria

- Given the unpatched oracle, when the sweep runs, then it reports 76 throws at the six sites, or stop 2 applies.
- Given the 23 `NaN` rows, when each runs with each overlay, then `measurement.md` has its count in every column.
- Given the recorder's stderr, when its rows are grouped by frame, then each group has a count and its row ids, and a
  difference from #56's counts is explained.
- Given the working tree afterwards, then `git status --short packages/` is empty.

## Quality bar

- Check `uptime` first; above 12, wait. Run sweeps under `nice -n 10`.
- `npx prettier --check` on the file. One commit: `docs(plans): measure the nan and throw cases at the pin`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
