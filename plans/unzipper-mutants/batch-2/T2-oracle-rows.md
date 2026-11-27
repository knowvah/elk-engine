<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: design and record discriminating site rows

## Context

Each killable survivor needs an oracle-recorded graph on which the mutant's result differs (AD-13: the oracle decides
the expected value). Helpers in the recorder: `nd(id, opts…)`, `kn(id, w, h, extra, opts…)`, `eds("a>b", …)`,
`flat(ropts, nodes, edges)`, `gUnzip(ro, children, longEdge, n1Options…)` (`:2491`), `site(id, elk, stop, terminal,
manager)`, and the constants `ALU`, `LAYER_SPLIT`, `MINIMIZE` (`:2599`). Sc15 (`:3022-3025`) is the shape to copy.
Layers come from longest-path layering; `CONSIDER_MODEL_ORDER_STRATEGY=NODES_AND_EDGES` keeps the input order inside a
layer, which the split's alternation depends on. Heuristic mutants (A13-A20) need a layer near
`maxWidth / averageHeight = n / 4` (`AlternatingLayerUnzipper.ts:98-132`): size nodes and spacings so the mutant
crosses the threshold and the original does not, or the other way round.

## Read-set

`plans/unzipper-mutants/mutants.md` (T1's output); `tools/vectors/LayeredLabelsVectors.java` (`labelSites`, `site`,
`gUnzip`, Sc15); `tools/vectors/layered-labels-vectors.sh`; `src/alg/layered/LayeredLabelsVectors.test.ts`;
`test/helpers/layered-labels-replay-rows.test.ts`; decisions D4, D7; `plans/label-switcher-mutants/decision-journal.md`
T2 rows (the append-only script and recorder runs, to reuse their form).

## Write-set

`tools/vectors/LayeredLabelsVectors.java` (new `site(...)` calls after Sc15 only, each with one comment line naming its
mutants), `test/golden/refs/java/layered-labels.json` (by script only), the `sites:` value at
`src/alg/layered/LayeredLabelsVectors.test.ts:123` and `test/helpers/layered-labels-replay-rows.test.ts:96` only,
`plans/unzipper-mutants/{mutants,decision-journal}.md`. Scratch under `$TMPDIR/alu-rows/`.

## Steps

1. Design graphs from T1's hints. Before recording, check each graph in the scratch copy with the TS pipeline, mutant
   applied and not, and confirm the dumped layers differ. This selects graphs; it is not an expected value.
2. Add the rows. Check `uptime`, then record cold:
   `nohup nice -n 10 bash -c 'ELK_VECTORS_CACHE=off tools/vectors/layered-labels-vectors.sh "$TMPDIR/alu-rows/out"; echo "exit $?"' >"$TMPDIR/alu-rows/cold.log" 2>&1 &`
   (check the script's argument form first). Poll at most 9 minutes per poll. Record a second time (warm) and `cmp`.
3. Append-only proof (D4): a `node` script under `$TMPDIR` loads `git show <base>:test/golden/refs/java/layered-labels.json`
   and the new output, and checks that every base row is `JSON.stringify`-identical, that header fields other than
   `rowCounts.sites` are identical, and that the new ids are exactly the planned set. Any difference is stop 4.
   Journal the output, byte sizes and the new `rowCounts`.
4. Copy the output over the ref. Set both `sites:` literals to the header's value; journal `ruling R1` with old → new
   and the reason (D4).
5. Run the gate tests: every row, old and new, replays. A new-row failure is stop 5 (diagnosis mode).
6. A survivor without a discriminating graph after two designs goes to D6 (equivalence) or stop 6.

## Interface contracts

To T3: the new row ids; for each, the mutants it targets and its recorded `layers` and edge list (read from the row).

## Acceptance criteria

- Given the recorder, when run cold and then warm, then both outputs are byte-identical and under 16 MiB.
- Given the base ref, when the append-only script runs, then 0 base rows differ and only `rowCounts.sites` changes in
  the header.
- Given the gate tests, when run, then all rows pass and the only edited literals are the two `sites:` values.
- Given each new row, then the scratch check showed it discriminates at least one T1 survivor.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit. The ref is regenerated only by the script.
