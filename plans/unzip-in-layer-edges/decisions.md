<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: unzip-in-layer-edges (issue #148)

## Measured at planning

2026-12-13, `tools/oracle/run.sh` on the oracle (`8bca22f4`, patches 0001-0004). Nothing was traced; results only.

| Graph                                                                                | `SPLINES`                 | `ORTHOGONAL`                         |
| ------------------------------------------------------------------------------------ | ------------------------- | ------------------------------------ |
| #148 item 1, `ALTERNATING`                                                           | NPE, `"segment" is null`  | 208 × 75, edge `W.p0 -> T` detours   |
| #148 item 1, `NONE`                                                                  | lays out                  | 168 × 65, no detour                  |
| R1 below, `ALTERNATING`                                                              | NPE, the same message     | 144 × 74                             |
| R1 below, `NONE`                                                                     | 114 × 66.5                | 114 × 64                             |
| an EAST port as target (`S -> T.p0`, `S -> X -> T`), `ALTERNATING`                   | NPE, the same message     | not run                              |
| edges from a NORTH and a SOUTH port to two nodes, `ALTERNATING`                      | lays out                  | lays out                             |
| #148 item 2                                                                          | not applicable            | 24 `NaN` values                      |

R1, two nodes and two edges, no cycle and no sizes (the sizes in the table are for 30 × 30 nodes; without them `SPLINES` throws too):

```
algorithm: layered
elk.edgeRouting: SPLINES
elk.layered.layerUnzipping.strategy: ALTERNATING
node W {
  portConstraints: FIXED_SIDE
  port p0 { ^port.side: EAST }
  port p1 { ^port.side: WEST }
}
node T
edge W.p0 -> T
edge W.p1 -> T
```

The detour: with `ORTHOGONAL`, `W.p0 -> T` of item 1 has the bend points (66,52), (66,63), (86,63), (86,52), a step down and up again that
the layout without unzipping does not have.

**Hypothesis, from reading the Java (T1 proves or refutes it).** `InvertedPortProcessor` puts the dummy of an inverted port into the
layer of its node, so the layer holds an edge between two of its own nodes; its Javadoc says the later phases must support that.
`AlternatingLayerUnzipper.shiftNode` takes every edge of a node for one to the layer before or after. For R1 the layer is `[W, d]`. `W` stays
in sub-layer 0 and its edge to `d` gets a dummy `a` in sub-layer 1. Then `d` moves to sub-layer 1 and its incoming edge, which now starts at
`a`, gets a dummy `b` in sub-layer 0. The chain is W(0), a(1), b(0), d(1): from a WEST port to the right, back to the left, and right again.
The test in `SplineEdgeRouter.sites.test.ts` ("takes the unhandled arm once per site") shows the same layers for item 1.

**History.** `ad04950f` (#1052) added the unzipper, `95417f0a` (#1094) renamed the strategy, `dcbe972a` (#1150) added the heuristic, and
`b1aca40b` (#1170, 2026-07-09, in the pin) changed `nodes > N` to `nodes >= N`. With `>` a layer of two nodes was not split, so R1 may throw
only since #1170. No upstream or fork report was found (searches: unzip, layerUnzipping, layer splitting, `AlternatingLayerUnzipper`,
`getSplinePath`, inverted port). No commit after the pin touches the unzipper.

**One read was refused at planning.** A command that printed `InvertedPortProcessor.java` and `Layered.melk` from `~/git/knowvah/elk` was
denied without a reason; other reads there worked. The port's copy of the class was read instead. If a read is refused in the mission, do not
work around it: journal it and cite what could be read.

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**The queue diagnoses item 1 and files it on the fork itself.**

- Evidence: #148 asks "fork queue, documented, or dropped?". Ruling R2 (2026-11-26) is newer and answers it, and the maintainer's comment asks
  for the diagnosis first. knowvah/elk#45 to #54 were filed this way.
- Rejected: park #148. Nothing in it is undecided.
- Rejected: file from the existing draft. It says itself that the mechanism is read, not traced.

### D2

**No new fork issue for item 2.** eclipse-elk/elk#1249 reports it and eclipse-elk/elk#1253 (open) makes it finite.

- Evidence: the measurement on #148 (2026-12-13): 24 `NaN` without the fix, 0 with all classes of eclipse-elk/elk#1253; a cycle between rectangles
  that have a height, traced in compact call 6.
- Rejected: a fork issue that repeats the upstream one. R2 says to search first and not to file a duplicate.
- T3 checks this against the reported mechanism. If item 2 turns out to have a cause of its own, it is filed like item 1.
- **Superseded** by its own condition (journal, T3 `D2`, 2026-12-13 09:45): item 2 has a cause of its own and is knowvah/elk#58.

### D3

**A bad route without an exception belongs to item 1 if the trace shows one origin.** The detour under `ORTHOGONAL` is then a second symptom in the
same fork issue.

- Evidence: both appear in the same graph, and only with the unzipper on. A fix that only avoids the null in the router would leave the detour.
- Rejected: two issues (one defect, one issue), or leaving the detour out (the fix session would then aim at the router).

### D4

**Instrument with shadow classes ahead of the oracle jars, never with a patch or a rebuild.** It worked in #128, #108 and #147.

- Rejected: an oracle patch. It is the maintainer's decision.

### D5

**"What should happen" is answered with an experiment, not an opinion.** T2 compares candidate behaviours in a shadow unzipper on the same graphs:

| Candidate                                                              | For                                              | Against                                     |
| ---------------------------------------------------------------------- | ------------------------------------------------ | ------------------------------------------- |
| A. Do not split a layer that holds an in-layer edge                    | smallest change; like the heuristic's `continue` | such a layer stays tall                     |
| B. Keep nodes joined by an in-layer edge in one sub-layer              | still splits the layer                           | more code; changes which node goes where    |
| C. Reject the combination with `UnsupportedConfigurationException`     | clear message                                    | `ORTHOGONAL` and `POLYLINE` lay out today   |

- Recommendation for the fork issue: A, if the experiment supports it. It goes under "Suggested direction", with what was tried. The fix session
  decides.
- Rejected: choosing a fix here. The port does not change (the Java is the specification).

### D6

**Pins.** Item 1 is pinned (`SplineEdgeRouter.sites.test.ts:349-407`: the layers, the dropped edges, the throw) and gets no second pin. Item 2 gets
one test in `ComponentsCompactorAnchored.test.ts`.

- Evidence: R2 says to pin as usual; no committed test holds item 2 (`unreached.md` and the drafts only mention it).
- Rejected: a vector row. It would change a recorder and regenerate `layered-loops.json` for a defect that an open upstream fix removes.
- Rejected: pin nothing. #235 leaves that choice open for its own list, which does not name item 2.
- **Superseded in part** (journal, T5 `departure`, 2026-12-13 10:01): the trace found throws and routes that the one pin of item 1 does not hold, so
  `AlternatingLayerUnzipperSites.test.ts` pins them.

### D7

**Check the fork issue against upstream `master` too** (`7da82fb1` in `~/git/knowvah/elk`): run the repro with the classes that changed after the pin, from
`git -C ~/git/knowvah/elk show 7da82fb1:<path>`, as #147 did. Something `master` already fixes is not filed.
