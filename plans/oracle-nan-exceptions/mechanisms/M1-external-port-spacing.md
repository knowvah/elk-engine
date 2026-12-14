<!-- SPDX-License-Identifier: EPL-2.0 -->

# M1: an infinite spacing from a compaction graph of external ports only

| Field         | Value                                                                                           |
| ------------- | ----------------------------------------------------------------------------------------------- |
| Status        | known; no new issue                                                                             |
| Reports       | knowvah/elk#29, eclipse-elk/elk#1270, open fix eclipse-elk/elk#1271                             |
| Cases         | 44 `NaN` rows (18 of the 23 listed ones), 20 "Invalid hitboxes" throws on ten ptolemy models    |
| Master result | `EdgeAwareScanlineConstraintCalculation` has not changed on `master` since the pin: still there |

**Mechanism.** `EdgeAwareScanlineConstraintCalculation.java:163-181` takes the minimum spacing over the compaction graph and
counts an external port dummy as `POSITIVE_INFINITY`. With only such dummies in the graph the minimum is `Infinity`; enlarging and
restoring the hitbox leaves `NaN`. The whole chain is in `plans/threshold-space-diagnosis/diagnosis.md` and in #29.

**What this mission adds.** All 64 cases were traced (a probe after the `min()`):

- each has 1 to 8 compaction graphs with `minSpacing=Infinity`, and each of those holds only `EXTERNAL_PORT` nodes;
- in all 64 the hitboxes were finite when the first such graph came in (`nonfiniteHitboxBefore=false`), so nothing else is first;
- with the class of #29's fix alone, all 44 rows are finite and all 20 throws are gone.

**Where the external-port-only graph comes from in the two self-loop models** (new to #29):

- `self_loops/inside_outside`: `insideSelfLoops.activate` routes both loops of `N1` between its ports on the inside, so the graph
  inside `N1` has the dummies of `P1` and `P2`. `N2` has no edge, so `ComponentsProcessor` puts it in another component, and the
  two port dummies are a component of their own (traced: `cNodes= EXTERNAL_PORT EXTERNAL_PORT`).
- `416_longSelfLoops`: four of the ten ports of `N1` have no edge on the inside; each of their dummies is a component alone
  (traced: four graphs with one `EXTERNAL_PORT`).

Self loops are therefore not part of the cause; a port without an inner edge or a pure port-to-port component is.
