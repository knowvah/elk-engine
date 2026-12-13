<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: classify the low files of `alg/layered`

## Task

As [T2](T2-classify.md) steps 2 to 4, for the five `alg/layered` sections of [low-files.md](../low-files.md): 64 files. Use T2's
`coverage-final.json`.

The layered missions have already partitioned most of these items, with scenarios (S), ported suites (J), unreachable ones with
the Java line (U) and throwing arms (X). Read the matching file first and reuse its proof:

| Section of low-files.md             | Earlier partition                                                                                       |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------- |
| self-loops, compaction, components  | `plans/layered-loops-wrapping-compaction/unreached.md`, `plans/layered-loops-evidence/unreached.md`        |
| model order and cycle breaking      | `plans/layered-cycles-layers/unreached.md`, `plans/layered-crossing-min/unreached.md`                      |
| edge routing                        | `plans/layered-edge-routing/unreached.md`, `plans/layered-evidence-gaps/unreached.md`                      |
| the rest                            | `plans/layered-{framework,labels,pipeline,node-placement,compound}/unreached.md`                           |

Their keys carry the lines of their day, so match by function and construct, not by number. An X item (a throwing arm) is
`evidence`, unless the partition proves that no caller reaches it.

Planning read these (check each one):

- `NorthSouthPortPreprocessorDummies.ts`: `createOldApproachDummies` is dead behind the constant `USE_NEW_APPROACH`
  (`NorthSouthPortPreprocessor.java`): `unreachable` for those lines.
- `compaction/oned/OneDimensionalCompactorDebug.ts`, `CNode.getDebugSVG` and `toString`: candidates for `debug-only`.
- `PortRestorerAddMode.ts`, `PortRestorerPortSideArea.ts`, `PortSideAssignerTarget.ts`,
  `OrthogonalSelfLoopRouterEdgeRoutingDirection.ts`: the methods that the Java compiler gives every enum. `needs-evidence`.

## Write-set

`plans/per-file-coverage-gate/classification.md`, the journal.

## Read-set

T2's rows, low-files.md, D5, the partitions above, the port files and their Java.

## Acceptance criteria

- Given low-files.md, then all 151 files have exactly one row in `classification.md`.
- The two other criteria of T2, for these files.

## Observability

N/A.

## Rollback

Reversible: a document.
