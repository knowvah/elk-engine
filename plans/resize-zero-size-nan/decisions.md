<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: resize-zero-size-nan (issue #108)

## Auto-confirmed (unattended)

Taken by `/plan-mission --unattended` on 2026-12-13. Each lists what it rejected and the evidence.

### D1

**File one new `knowvah/elk` issue whose origin is `ElkUtil.resizeNode` (`core`), under ruling R2.**

- Evidence: #108's question ("whether to draft an upstream issue") is the one R2 settles. Searches at planning, all
  states: knowvah/elk and eclipse-elk/elk have no report for `resizeNode`, `heightRatio`, "zero size node port NaN",
  "port position ratio" or "0x0 node port". Near misses with other causes: knowvah/elk#29 (= eclipse-elk/elk#1270) and
  knowvah/elk#38 (= eclipse-elk/elk#1272), both layered post-compaction; eclipse-elk/elk#1243, coincident centres, fixed.
- Rejected: park #108 as `needs-ruling`. A standing ruling answers it.
- Rejected: comment on knowvah/elk#29. It has the same symptom class and a different origin.

### D2

**The scanline throw goes in the same report, as a consequence, not as a second defect.**

- Evidence: the comparator's contract is that the centre "is unique" (comment in `ScanlineOverlapCheck.java`, in the
  `intervalsSortLeft` comparator). `NaN` breaks that contract from outside. With both nodes sized 1 x 1 instead of 0 x 0
  the planning repro has no `NaN` and no throw.
- Evidence: without the throw the result is still broken: the output holds `NaN` positions. Making the scanline accept
  `NaN` would only hide it.
- Rejected: a separate issue for `ScanlineOverlapCheck`.

### D3

**State the mechanism as fact once T1 has traced it; suggest a fix direction, labelled as not tried.**

- Candidate direction: when the old extent is 0 there is no ratio to keep, so leave the coordinate along that side as it
  is (a ratio of 1). The fork session decides.
- The issue lists the same formula at its other sites: the label arm of `ElkUtil.resizeNode` (`midx / oldSize.x`) and
  `LGraphUtil.resizeNode` (`alg.layered`). T1 establishes what each does for a zero size, or lists it as not checked.
- Rejected: pick or try the fix here. The queue may not write to the Java checkout.

### D4

**Add pin tests to the port.** This departs from the precedent `layered-port-alignment-default` D3, where rows existed.

- Evidence: R2 step 1 says to pin the behaviour as usual. At planning no test under `packages/elk-engine/src` or `test`
  holds the message "Invalid hitboxes for scanline overlap calculation.", and `ElkUtilSizing.test.ts` has no zero-size
  case. The recorded `throws` row went away with eclipse-elk/elk#1244. Only the uncommitted corpus sweep compares it.
- Expected values come from the oracle runs and the Java source, written down before the port is run (AD-13). Once
  written they are frozen. When the fork fix reaches the port, they change under a ruling, with the patch id.
- Rejected: a recorder row in `SporeLayoutVectors`. It means re-recording a ref for two small facts.
- Rejected: a golden. Its JSON would hold bare `NaN`, and a throw has no golden form.

### D5

**Correct the case count to 26 where `alg-packing.md` states it as current; never rewrite existing text under
`plans/` (appending to `plans/roadmap.md` is T5's job).**

- Evidence: `results.jsonl` of the current sweep cache has 26 rows with the message; #108's comment of 2026-12-10
  explains the case that left. The issue title's count stays: that comment leaves it to the maintainer.

### D6

**#108 stays open with a comment; the mission changes no labels on it.**

- Evidence: the queue's `--branch` rule (`Refs:`, closed when the branch merges).
