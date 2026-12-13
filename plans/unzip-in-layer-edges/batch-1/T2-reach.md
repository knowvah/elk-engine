<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: reach, history and the expected behaviour

## Context

The maintainer asks: "Is this a bug? Or, should we report the issue better?" The exception is one symptom. At planning the same graph also showed a
detour with `ORTHOGONAL` ([D3](../decisions.md#d3)).

## Task

1. **Other routers.** For R1 and #148's graph compare `ORTHOGONAL`, `POLYLINE` and `SPLINES` (each `splines.mode`), with and without the unzipper: bend
   points, size, and whether each extra bend comes from the dummies T1 found.
2. **Other in-layer edges.** List what else puts an edge inside a layer before phase 4 (`git -C ~/git/knowvah/elk grep`, the pipeline in
   `GraphConfigurator.java`): for example both ports of one edge inverted, two inverted ports on one node, external ports, interactive layering. Run one
   graph for each that is reachable.
3. **Weight.** Lay out the corpus models (`.elkt` and JSON under `ELK_MODELS_DIR`) with `SPLINES` + `ALTERNATING` in one scratch JVM and count: ok, this
   exception, anything else. Group "anything else" by frame. Another mechanism gets its own diagnosis or a line under "Not checked".
4. **History.** Run the minimal repro with the unzipper as it was before `b1aca40b` (#1170), and with a three-node layer. Read the discussion of #1052,
   #1094, #1150 and #1170, the blog post `docs/content/blog/posts/2024/24-12-06-layer-unzipping.md` and the option texts: does any of them exclude inverted
   ports, in-layer edges or splines? Quote it or say that none does.
5. **Expected behaviour.** Try candidates A and B of [D5](../decisions.md#d5) in a shadow unzipper. Record for each graph of steps 1 to 3 whether it lays out,
   and its size. Check that a graph without in-layer edges does not change. Say which candidate the evidence supports, and whether it is a bug.

## Write-set

`plans/unzip-in-layer-edges/diagnosis.md` (sections: Other symptoms, Reach, History, What should happen), the journal.

## Read-set

T1's `diagnosis.md`; `AlternatingLayerUnzipperTest.java`; `IntermediateProcessorStrategy.java` (slot order before phase 4); `decisions.md#d3`, `#d5`.

## Interface output

`{ isBug: yes | no, reason, symptoms[], corpus counts, introducedBy sha, suggested direction }`. Consumed by T4 and T6.

## Acceptance criteria

- Given the question "is this a bug?", then `diagnosis.md` answers yes or no in its first lines, with the documentation it relied on.
- Given the corpus run, then the counts add up to the number of models, and every failure is under a named frame.
- Given candidate A, when a graph has no in-layer edge, then its output equals the oracle's.
- Given the repro with the classes before `b1aca40b`, then the record says whether it throws.

## Quality bar

- Before the corpus run check `uptime`; above 12, wait; run it under `nice -n 10`.
- One commit: `docs(plans): measure the reach of the unzipping defect`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (prose).
