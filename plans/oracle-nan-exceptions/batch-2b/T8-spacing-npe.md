<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: the missing spacing option for breaking points (M8)

## Context

13 ptolemy cases with `MULTI_EDGE` throw an NPE at `MapPropertyHolder.java:67`, reached from `Spacings.getLocalSpacing`
(`options/Spacings.java:212-221`) in `BKCompactor.placeBlock:226`: the option for a pair of node types is null. **Hypothesis:** the
table registers `BREAKING_POINT` with itself, `NORMAL`, `LABEL` and `LONG_EDGE` (`Spacings.java:111-122`), but not with
`NORTH_SOUTH_PORT` or `EXTERNAL_PORT`.

## Task

1. Trace the two node types at the throw for all 13 cases. Planning read only one stack, so check that all share it.
2. Dump the whole vertical and horizontal table and list every null pair. For each, say whether a layout can put the two types in
   one layer (vertical) or in neighbouring layers (horizontal).
3. Find when the table lost or never had the pair (`git log -S BREAKING_POINT`).

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M8-breaking-point-spacing.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java, `alg.layered`: `options/Spacings.java:40-260`, `graph/LNode.java` (enum `NodeType`), `p4nodes/bk/BKCompactor.java:200-260`.

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given the 13 cases, when they throw, then the file has the pair of node types of each.
- Given the table, when dumped, then the file lists every missing pair and whether a layout reaches it.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
