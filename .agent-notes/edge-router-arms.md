<!-- SPDX-License-Identifier: EPL-2.0 -->

# edge-router-arms (#163)

## Observation: an interpolation between two equal doubles can leave their value

- **Context**: The header of `tools/vectors/MrTreeVectors.java` called `EdgeRouter.java:267-268` and `:277-278` dead, because
  "a gap before the first node needs the interpolated coordinate below the global minimum".
- **Finding**: `m * (1 - t) + m * t` can be less than `m` in doubles: `m = -15`, `t = 1/3` gives `-15.000000000000002`. Which `t` round
  down depends on `m`: at `m = -15` 1/5, 1/6 and 1/7 are exact, but 1/5 does it at `m = -199`, 1/6 at `-191` and 1/7 at `-195`. 1/2 and
  1/4 are exact and cannot. The arm is reachable from a five-node ELK graph.
- **Impact**: "This value stays inside its interval" proves nothing about an arm behind `a * (1 - t) + b * t`. Check such a
  claim in double arithmetic before an arm is listed as unreachable. The arithmetic has no `Math.*` call, so the JVM and V8 agree.
- **Confidence**: High (three rows recorded on the oracle, replayed with 0 differences).

## Observation: a counter needs a later reader in the same graph

- **Context**: Choosing shapes for `sideOneEdges++`.
- **Finding**: The counter is read only when a later cycle-inducing edge is routed along the same side. Without such an edge the
  arm runs and no recorded value changes, so a "no increment" mutant survives.
- **Impact**: A row for a counter arm needs an edge that reads the counter afterwards (here 3>1: -21 with the increment, -18 without).
- **Confidence**: High (mutants rerun per ref).
