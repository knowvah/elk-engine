<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: null-shift-comment (issue #239)

- **D1. The comment in `BKCompactor.ts` says "can give one", not "gives one".** Proposed text:

  ```ts
          // Unboxed (`:142`): a cycle in the class graph leaves the shift null. Layer unzipping on a layer with an edge
          // inside it can give one (knowvah/elk#55), so a layout can throw here, as in Java.
  ```

- **D2. The block comment over the null-shift test in `BKCompactor.test.ts` is corrected too.** It says "`BKAligner` builds none, so this
  alignment is hand-built". The alignment is still hand-built; the reason is wrong. Proposed text:

  ```ts
  /**
   * `applyFinalCoordinates` unboxes the shift of a class (`BKCompactor.java:142`), null when the class graph has a cycle.
   * Layouts that get here are in `AlternatingLayerUnzipperSites.test.ts`; this one is hand-built. State, message and
   * what the throw leaves behind are the JVM's (`plans/layered-null-unboxing/probes/Bk.java`, without and with `-ea`).
   */
  ```

- **D3. Both comments keep their number of lines,** two, and five with the delimiters, so nothing below them moves. Neither says that the
  cycle "needs blocks that cross": that came from the same search, which did not cover layers with an edge inside them.
  <!-- Code review: that the search left out in-layer edges is inferred; its record names only random layered graphs
  (plans/layered-null-unboxing/decision-journal.md). Revisit if its script turns up. -->
- **D4. No test is added.** The two graphs of #148 already pin the throw, its place and its message.
- **D5. One commit of type `docs`,** since only comments change.

**Operational readiness.** Observability, scalability and on-call: not applicable, no operation changes. Rollback: reversible, revert the
one commit. Backwards compatibility: no contract or schema changes.

## Auto-confirmed (unattended)

All of the above, at planning, 2026-12-22.

| Decision | Chosen | Rejected | Evidence |
| ---- | ---- | ---- | ---- |
| D1 | "can give one" | The issue's text, "gives one" | Most such layouts do not get here. In `plans/unzip-in-layer-edges/diagnosis.md`, 478 corpus models that otherwise lay out have an in-layer edge under unzipping; 66 to 92 models, by router, throw at `:142`. |
| D2 | Correct the test comment | Leave it, since the issue names `BKCompactor.ts` only | It is the same claim about the same line, and the queue rules ask to fix the class, not the site. No assertion or title changes, so AD-13 is not touched. |
| D3 | Drop "blocks that cross" | Keep it | #148 traced the class cycle to edges that run back a layer (`diagnosis.md`, U1). Nobody checked whether the blocks of those graphs cross. |
| D4 | No new test | A layout test in `BKCompactor.test.ts` | It would repeat `AlternatingLayerUnzipperSites.test.ts`. |
<!-- Code review: D3's "Nobody checked" no longer holds: in both #148 graphs blocks cross where the layout throws (below).
Revisit if knowvah/elk#55 is fixed. -->

## Corrections after the review (2026-12-22)

The decisions stand. The texts of D1 and D2 above are the proposals; the code now has a corrected wording.

- **D1, D2: a cycle "can leave" the shift null.** Both proposals said that a cycle always does. `placeClasses` gives the target of an edge
  its shift before the target's `indegree` reaches 0 (`BKCompactor.java:356-365`), and writes it back for every class (`:378-380`). So a
  class on a cycle gets a shift when a polled class has an edge to it. The shift stays null only for a class that no polled class reaches
  by one edge.
- **D2: two graphs, not all of them.** `AlternatingLayerUnzipperSites.test.ts` pins two graphs that throw. In the corpus runs of #148
  66 to 92 models throw, by router (`plans/unzip-in-layer-edges/diagnosis.md`). "#148 found two" in the README and T1 means the pinned ones.
- **D3: the blocks do cross.** Checked on the port with both pinned graphs: in the layouts that throw, blocks change their order from one
  layer to another; without unzipping none do. `.agent-notes/layered-null-unboxing-planning.md` is right. The comments still do not say it:
  two graphs are not a proof that the cycle needs it.
- **`docs/conformance.md` has the correction, but says that unzipping such a layer "closes a cycle", without "can".** The file is outside
  this mission (stop 1), so this is filed as #261.
