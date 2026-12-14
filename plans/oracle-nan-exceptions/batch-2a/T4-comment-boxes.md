<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the NPE on comment boxes under EDGE_LENGTH (M4)

## Context

`NetworkSimplexCompaction.java:250` dereferences `target`, the CNode of an edge's target node, which is null. Seven scenario rows of
the recorder throw there (comment boxes with `EDGE_LENGTH`); no sweep case does. The port pins it in
`src/alg/layered/intermediate/compaction/HorizontalGraphCompactor.test.ts:139`. **Hypothesis:** a comment box is taken out of the
layering by `CommentPreprocessor`, so the compaction graph has no CNode for it while its edge is still there.

## Task

1. Read how the seven rows are built. They call the compactor on a prepared graph, so first show the throw from a plain `.elkt`
   (a node with `commentBox: true`, an edge, `postCompaction.strategy: EDGE_LENGTH`) through the normal entry point. Vary the
   number of edges and the direction: the preprocessor treats them differently.
2. If no `.elkt` reaches it, prove why (stop 7) and hand it back as a recorder artefact.
3. Otherwise trace why the edge survives and the CNode does not, and compare with how the other strategies treat the node.

Then, as for every mechanism: shrink to a minimal `.elkt` (removing any element or option makes it pass), read the history of
the lines (`git -C ~/git/knowvah/elk log -L` / `-S`, with shas), run the repro with the changed classes of upstream `master`
([D6](../decisions.md#d6)), search `knowvah/elk` and `eclipse-elk/elk` in all states for a report, and run the repro through
the port to confirm it does the same.

## Write-set

`plans/oracle-nan-exceptions/mechanisms/M4-comment-box-edge-length.md`, the journal, scratch.

## Read-set

`measurement.md`; `.agent-notes/threshold-space-diagnosis.md` (scan after every processor; shrinking); Java, `alg.layered`: `intermediate/compaction/NetworkSimplexCompaction.java:205-300`, `intermediate/CommentPreprocessor.java`, `intermediate/CommentPostprocessor.java`, `intermediate/compaction/LGraphToCGraphTransformer.java`; the rows in `tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsScenarios.java`.

## Interface output

The mechanism file: `{ mechanism, origin, chain, ruledOut, repro, status, reports[], masterResult }`. Consumed by T10.

## Acceptance criteria

- Given a plain `.elkt` with a comment box, when laid out, then either it throws at `:250`, or the file proves why no layout
  reaches the state.
- Given the minimal `.elkt`, when `tools/oracle/run.sh` lays it out, then it throws at this frame, and the file lists what
  happens when each element or option is removed.

## Quality bar

- The artifact has all four parts: mechanism, origin (`file:line` at the pin), causal chain, ruled out with the evidence.
- A chain step is marked "traced" (with the probe line) or "read" (from the source). The origin must be traced.
- No fix is tried. A direction may be suggested, labelled "not tried".
- `npx prettier --check` on the file. One commit: `docs(plans): …`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose in this repository).
