<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: confirm item 2 against eclipse-elk/elk#1249

## Context

A comment on #148 (2026-12-13) says item 2 is the cyclic case of eclipse-elk/elk#1249 and that eclipse-elk/elk#1253 (open) makes it finite. It came from
one run and one trace, in a mission that did not diagnose #148. "The symptom is gone with patch X" is not a diagnosis
(`.agent-notes/oracle-nan-exceptions.md`).

## Task

1. Run item 2 with no change, with each class of eclipse-elk/elk#1253 alone, and with all of them. Expected from the comment: 24, 11, throws, 0.
2. Trace the last `compact` call that has finite input: the rectangles, the constraints, and the cycle between components. Say where the overlap comes
   from: equal centres in the `TreeSet` (#1249, step 2), the rounding of #1249, step 1, or the 4e-5 padding with a component spacing of 0.
3. Compare with the mechanism that eclipse-elk/elk#1249 describes: the same origin, or only the same last step (the cycle)?
4. Look at the finite layout that eclipse-elk/elk#1253 gives. If it gives the pass up, say so and give the size without compaction.
5. Decide by [D2](../decisions.md#d2): the same origin means no fork issue. Another origin means one fork issue through T4's steps, citing #1249.

## Write-set

`plans/unzip-in-layer-edges/components-nan.md`, the journal.

## Read-set

#148's comments; `plans/oracle-nan-exceptions/mechanisms/M2-components-compaction.md` (form, and what differs); `gh issue view 1249` and
`gh pr diff 1253`, both with `--repo eclipse-elk/elk` (read only); `plans/layered-loops-evidence/upstream-drafts.md` § 2.

## Interface output

`{ sameOriginAs1249: yes | no, nanPositions: the oracle's 24 paths, finite values in the same output }`. Consumed by T4, T5 and T6.

## Acceptance criteria

- Given item 2, then `components-nan.md` names the origin (`file:line`), the causal chain and what was ruled out.
- Given the four runs of step 1, then the counts are recorded, also where they differ from the comment.
- Given the oracle's output, then the file lists which coordinates are `NaN` and which are finite.

## Quality bar

- One commit: `docs(plans): diagnose the nan of components compaction`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose).
