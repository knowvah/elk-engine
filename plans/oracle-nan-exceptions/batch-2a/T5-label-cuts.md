<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: cuts at label dummies (M5)

## Context

`BreakingPointRemover.java:116` (NPE, `MULTI_EDGE` on `compaction_oned/labels/labels1` and `labels2`) and
`LabelDummySwitcher.java:705,723` (`NoSuchElementException`, three recorder rows, `SINGLE_EDGE`-`MANUAL`-`NO`). eclipse-elk/elk#1079
describes the second and PR #1245 (`dd144ab9`, after the pin) fixes wrapping at labels. With its classes the two `MULTI_EDGE` cases
lay out. The three recorder rows were not run with it.

## Task

1. Confirm on the unpatched oracle that both sites come from a cut beside a label dummy layer: trace the cut index and the node
   types of the layers on both sides.
2. Run the three recorder rows with the PR #1245 classes. They use `MANUAL` cuts with validify `NO`, so read in the option
   documentation whether an invalid manual cut is the caller's fault; quote it. If they still throw, decide between "rejected by
   design" and a defect.
3. If upstream fixed it, the status is `known` and no issue is filed: the port gets it with the next pin move. Write a short file
   and a hand-back line that names `dd144ab9`.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M5-label-cuts.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); `git -C ~/git/knowvah/elk show dd144ab9`; `gh issue view 1079 --repo eclipse-elk/elk --comments`; Java at the pin: `intermediate/wrapping/{BreakingPointInserter,BreakingPointRemover,GraphStats}.java`, `intermediate/LabelDummySwitcher.java:690-730`, `Layered.melk` (wrapping options).

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given the five rows, when run with and without the PR #1245 classes, then the file has both results for each.
- Given a row that still throws with them, then the file says whether the option text allows the input, with the quote.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
