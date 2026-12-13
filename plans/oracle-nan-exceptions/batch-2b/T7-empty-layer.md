<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: MULTI_EDGE wrapping and an empty layer (M7)

## Context

Nine ptolemy cases (eight hierarchical, `flattened/ptango_cookies_Cookies`) throw `ArrayIndexOutOfBoundsException` at
`LayerSweepTypeDecider.java:226`. Mission 7g saw the same on an empty breaking-point layer (its journal, `Sc9`). **Hypothesis:**
`BreakingPointInserter.applyCuts` (`:150-230`) adds two layers at every cut and one dummy pair per open edge; when no edge crosses the
cut, both layers stay empty, and the crossing minimisation reads node 0 of an empty layer. How a cut lands where no edge crosses is
open: hidden `FIRST_SEPARATE`/`LAST_SEPARATE` nodes are one candidate, unconnected nodes another. eclipse-elk/elk#1084 is an NPE at
another line of this class, and #298 (closed, 2018) is the same exception from inside self loops.

## Task

1. Trace `openEdges` at the cut for each of the nine cases.
2. Find why a layer boundary has no crossing edge in a layered component, and why that cut was chosen or allowed (`GraphStats`,
   the cut heuristics, `improveCuts`).
3. Check whether other processors between the inserter and the crossing minimisation see the empty layers first.
4. Compare with M6: a common origin (cut positions computed without the hidden nodes) makes one issue, not two.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M7-multi-edge-empty-layer.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java, `alg.layered`: `intermediate/wrapping/BreakingPointInserter.java:70-260`, `intermediate/wrapping/GraphStats.java`, `p3order/LayerSweepTypeDecider.java:205-235`, `p3order/counting/IInitializable.java`; `plans/layered-loops-wrapping-compaction/` (search `Sc9`).

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given the nine cases, when the cut is applied, then the file shows the cut index and an empty `openEdges`, or the hypothesis
  is dropped with the traced values.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
