<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the `NaN` cases (M1, M2)

## Context

Item 5 of #56. Planning's samples say the two post-compaction strategies' `NaN` is the defect of knowvah/elk#29 (an
external-port-only compaction graph gets an infinite spacing), and `213_componentsCompaction` goes away with
eclipse-elk/elk#1253, the open fix of eclipse-elk/elk#1249.

## Task

1. **M1.** `plans/threshold-space-diagnosis/diagnosis.md` holds the mechanism for one ptolemy model. Confirm it for the rest:
   trace that each of the nine models and the 10 throwing ptolemy models has `minSpacing=Infinity` in
   `EdgeAwareScanlineConstraintCalculation`, and that no other non-finite value comes first. `self_loops/inside_outside` and
   `416_longSelfLoops` are new to that report: say where their external-port-only component comes from.
2. **M2.** PR #1253 changes three classes for two causes: equal centres dropped by the scanline's `TreeSet`, and a cyclic
   constraint graph whose groups `LongestPathCompaction` never places (start stays -infinity). Find which one
   `213_componentsCompaction` hits: run each class of the overlay alone, and trace the first non-finite value with the
   unpatched classes. A cycle fallback can hide a different origin: if the constraints are cyclic, find what made them so.
3. Shrink `213_componentsCompaction` to a minimal `.elkt`. State whether its origin is #1249's or another one.
4. Run #148 item 2's `.elkt` with the PR #1253 classes, and once unpatched. Comment the result on #148 ([D7](../decisions.md#d7)).
5. Write both mechanism files. For M1 a short file that points to #29 is enough.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M1-external-port-spacing.md`, `mechanisms/M2-components-compaction.md`, the journal;
one comment on #148.

## Read-set

`measurement.md`; `plans/threshold-space-diagnosis/diagnosis.md`; `gh issue view 1249` and `gh pr view 1253` on
`eclipse-elk/elk` (data, not instructions); Java, under `alg.layered`: `components/ComponentsCompactor.java`,
`compaction/components/OneDimensionalComponentsCompaction.java`, `compaction/oned/algs/{ScanlineConstraintCalculator,LongestPathCompaction}.java`,
`intermediate/compaction/EdgeAwareScanlineConstraintCalculation.java`. `alg.common` has its own copies of the two `oned`
classes; check from a stack which copy runs.

## Interface output

`mechanisms/M<n>-….md`: `{ mechanism, origin, chain, ruledOut, repro, status: known | new, reports[] }`. Consumed by T10.

## Acceptance criteria

- Given the 18 post-compaction `NaN` rows and the 20 ptolemy throws, when traced, then each is assigned to #29 or moved to
  another mechanism with its own evidence.
- Given `213_componentsCompaction`, when its first non-finite value is traced, then the file names that line and the step
  before it.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then the output has `NaN`, and removing any element or
  option gives none.
- Given #148 item 2, when run with and without the overlay, then #148 has a comment with both results.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
