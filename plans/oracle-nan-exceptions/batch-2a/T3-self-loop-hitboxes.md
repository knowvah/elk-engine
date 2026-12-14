<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: "Invalid hitboxes" on self-loop graphs (M3)

## Context

Eight sweep cases still throw `IllegalStateException` at `alg.common`'s `ScanlineConstraintCalculator.java:177` with the fix of
#29: `tests/layered/compaction_oned/selfloop/selfloop_orthogonal`, `tickets/layered/128_selfLoopLabelSpacing_complex`,
`128_selfLoopLabelSpacing_simple` and `360_badSelfLoopLabelPlacement`, each with both strategies. Curated recorder rows throw
there too. eclipse-elk/elk#542 reports `selfloop_orthogonal` since 2020 and dates it to the self-loop rewrite of 0.6.0, without a
cause. knowvah/elk#38 is the same exception for a zero-size node beside an external port dummy under splines.

## Task

1. Trace the two CNodes that collide in the handler's `TreeSet` (same x-centre, overlapping in y): which `LNode`, edge
   segment or self loop each stands for, and the hitbox of each.
2. Find what made them coincide or overlap: the compaction graph (`LGraphToCGraphTransformer`), the self-loop router's
   coordinates, or a node of size 0. #542 says sized nodes do not throw but collapse to the left; test that and say whether it
   is the same mechanism.
3. Say whether knowvah/elk#38 has the same origin. If so, M3 belongs in a comment there, not in a new issue.
4. Assign every recorder row of this frame to M1, M3 or #38.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M3-self-loop-hitboxes.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java: `alg.common/…/compaction/oned/ScanlineConstraintCalculator.java:60-200`, `alg.layered/…/intermediate/compaction/{LGraphToCGraphTransformer,EdgeAwareScanlineConstraintCalculation,HorizontalGraphCompactor}.java`; `gh issue view 542 --repo eclipse-elk/elk --comments`; `gh issue view 38 --repo knowvah/elk`.

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given the eight cases, when the insert fails, then the file names both CNodes, their hitboxes and the line that computed
  them.
- Given #542 and knowvah/elk#38, then the file says for each "same origin" or "other origin", with the evidence.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
