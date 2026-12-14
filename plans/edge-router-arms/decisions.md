<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: edge-router-arms

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-13, with nobody present. Each is reversible.

### D1: record rows, do not write a proof {#d1}

The issue allows either rows or a proof that the first arm is dead. The arm is alive ([mechanism](#mechanism)), so it gets rows.
Rejected: a proof of deadness (false); closing on the unit rows of `mrtree-units.json` (they are hand-built `TGraph`s and prove nothing about
ELK input).

### D2: three `stops` rows at the end of `extra2Plan` {#d2}

| Row id                                                                                  | Arm                                                              |
| --------------------------------------------------------------------------------------- | ---------------------------------------------------------------- |
| `stops/side163/minX5/direction=DOWN+edgeRoutingMode=AVOID_OVERLAP`                      | `sideOneEdges++`, the vertical copy (`EdgeRouter.java:266-269`)  |
| `stops/side163/minY5/direction=LEFT+edgeRoutingMode=AVOID_OVERLAP`                      | `sideOneEdges++`, the horizontal copy (`:276-279`)               |
| `stops/end163/leftEnd5/direction=LEFT+compaction=true+edgeRoutingMode=AVOID_OVERLAP`    | LEFT end point without a level bend point and with an empty list |

The port merges the two Java copies by axis, so one row per copy is what separates them: a mutant that drops one axis survives the other row.
Rejected: UP and RIGHT twins (UP takes the same copy as DOWN; under RIGHT this shape is skipped by `start.y < first.x`, `:215`); `full` twins
(a `stops` row ends with the applied layout); `mrtree-extra.json` (94 KB below its cap); a fourth file (the cap here is 1 MiB, 302 KB used).

### D3: the counter is made visible by a back edge {#d3}

The two `side163` shapes share the edges 0>1, 1>2, 2>3, 0>4, 0>3, 3>1. Edge 0>3 takes the arm. Edge 3>1 is cycle-inducing, comes later and is
routed along the first side at `min - 3 * sideOneEdges`: -21 with the increment (-15 - 6), -18 without. So the row holds the count, not only
the visit. Rejected: the same shape without 3>1 (the increment would have no effect on any recorded value).

### D4: one count moves (ruling R1) {#d4}

`REF_GRAPHS['mrtree-extra2.json']` in `test/helpers/mrtree-replay-dump.test.ts`: 54 -> 108 (3 more rows of 18 graphs). The dry run showed no other
failing assertion.

### D5: no upstream report {#d5}

Rounding decides whether an edge between nodes that share the graph's minimum goes before or after the first node of a level. Both routes are
valid drawings. It is a quirk for `docs/conformance.md`, not a defect under R2.

## Mechanism {#mechanism}

`EdgeRouter.java:220-227` picks the first node of a level whose coordinate is **greater** than `a * (1 - t) + b * t`, with `a` and `b` the coordinates of
source and target. The arm needs that node to lie at the graph's minimum `m` (`GraphBoundsProcessor`). In real numbers the interpolation is never
below `m`. In doubles it can be: for `a = b = m = -15` and `t = 1/3` both products round and the sum is `-15.000000000000002`.

So the arm needs: a source, a target and the first node of the level in between that all sit at `m`; a level difference with a `t` that rounds
down (1/3, 1/5, 1/6, 1/7 and others do, 1/2 and 1/4 do not); and a first bend point that the test of `:238-245` does not skip. In `minX5` the widths
30, 30 and 86 put nodes 0, 1 and 3 at x = -15, and the root's width puts the first bend point of 0>3 at x = 28, past node 1.

Review note (2026-12-14): which `t` round down depends on `m`. At `m = -15` only 1/3 does; 1/5 does at `m = -199`, 1/6 at `-191`, 1/7 at `-195`.

The arithmetic is plain IEEE `*`, `+` and `-`, with no `Math.*` call: JVM and V8 agree bit for bit.

The LEFT arm (`EdgeRouter.java:478` ff.) needs an incoming edge without any bend point. `CompactionProcessor` moves node 2 of `leftEnd5` from level 2 to
level 1 and sets `COMPACT_LEVEL_ASCENSION`; `avoidOverlapSetStartPoints` then skips its outgoing edge 2>3, which spans one level only.

## Measured at planning {#measured-at-planning}

On `e771a1a2`, oracle `8bca22f4` + 0001-0004. Everything was restored afterwards.

1. The extended recorder ran cold twice into scratch: the runs are `cmp`-equal; `mrtree.json` and `mrtree-extra.json` equal the committed files.
   `mrtree-extra2.json` changes by its `rowCounts` line and three appended rows: 302,203 bytes, SHA-256
   `6bf0b27df8a2900ca3328039f97e0e9ae87e4e35f8937f5ebaa1e82f81fef2c5`.
2. The oracle routes 3>1 at x = -21 (`minX5`) and y = -21 (`minY5`): the Java took the increment.
3. The port equals the oracle on every stop. Over `src/alg/mrtree`, `test/helpers`, `test/architecture` and `test/vectors` only the count of D4 failed
   (2,991 of 2,992 passed).
4. Mutants, `MrTreeVectors.test.ts` run per ref:

   | Mutant                                              | `mrtree-extra2.json` (new) | the other two refs                  |
   | --------------------------------------------------- | -------------------------- | ----------------------------------- |
   | no increment                                        | killed by both side rows   | survives                            |
   | `<= min` -> `< min`                                 | killed by both side rows   | survives                            |
   | the arm for vertical directions only                | killed by `minY5`          | survives                            |
   | the arm for horizontal directions only              | killed by `minX5`          | survives                            |
   | LEFT: `else if (size() > 0)` -> `else`              | killed by `leftEnd5`       | killed by the one `full` row        |
