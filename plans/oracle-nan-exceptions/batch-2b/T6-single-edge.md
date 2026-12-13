<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: SINGLE_EDGE wrapping and LongEdgeJoiner (M6)

## Context

23 hierarchical ptolemy models throw `IndexOutOfBoundsException` at `LongEdgeJoiner.java:125` (`outputPortEdges.get(0)` on an empty
list), and eight more with the merged PR #1245, which chooses other cuts. Three recorder rows (`chain12`, validify `NO`) end there
too. Upstream eclipse-elk/elk#874 has the same frame with a `LAST_SEPARATE` node; a maintainer guessed that wrapping cannot handle
it. All sweep cases are hierarchical, none flattened. **Hypothesis:** external port dummies are `FIRST_SEPARATE`/`LAST_SEPARATE`
nodes, hidden during layering, so their edges are not in the layers that `SingleEdgeGraphWrapper` cuts.

## Task

1. Find the first broken state: scan after every processor for a long edge dummy whose port has no edge, or whose in and out
   counts differ.
2. Trace `GraphStats.isCutAllowed` for the chosen cut: is the cut allowed although an edge to a hidden node crosses it? Or is the
   cut right and `performCuts`, or a later processor, wrong?
3. Run #874's graph and say whether it has the same origin.
4. Explain the eight models that throw only with PR #1245: the same defect reached by another cut, or a new one. This matters to the
   maintainer, since upstream `master` throws more often than the pin.
5. The three `chain12` rows ask for no validation: decide "by design" or defect, with the option text.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M6-single-edge-hidden-nodes.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java, `alg.layered`: `intermediate/wrapping/SingleEdgeGraphWrapper.java:60-120,215-300`, `intermediate/wrapping/GraphStats.java:270-360`, `intermediate/LongEdgeJoiner.java:70-150`, `intermediate/LongEdgeSplitter.java`, `intermediate/LayerConstraint{Pre,Post}processor.java`; `gh issue view 874 --repo eclipse-elk/elk --comments`.

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given one sweep case, when traced, then the file names the first processor after which a dummy has a missing edge, and the
  line.
- Given the 23, the eight and the three rows and the graph of #874, then each is assigned to this mechanism or to another.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
