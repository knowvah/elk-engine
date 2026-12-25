<!-- SPDX-License-Identifier: EPL-2.0 -->

# T10: mrtree final edge segments

**PR:** #1279. **Common rules:** [overview.md](overview.md#rules).

`EdgeRouter.java`: the old end-point code moves unchanged into `if (!routeEdgeBetweenAdjacentLevels(...))`; two new methods
`routeEdgeBetweenAdjacentLevels` and `approachCrossesNode`. Port site: `src/alg/mrtree/p4route/EdgeRouterEndPoints.ts` (261
lines); the new methods may go into a sibling file. `git -C ../elk diff -w` shows the real change without the re-indentation.

Watch: `equals` on `KVector` for `levelBend` but `!=` on the doubles for the approach point; the `SUPER_ROOT` label check; the
`default` arm returns `false`; `-0` from `flow` products.

**Write-set:** `src/alg/mrtree/**` except the generated `options/`.

## Acceptance criteria

- Given `MrTreeEdgeEndRoutingTest` in all its parameters, when run after the port, then every test passes.
- Given `mrtree.json`, `mrtree-extra.json`, `mrtree-extra2.json`, `mrtree-units.json` and the tree goldens, when replayed, then every
  row passes at the AD-4 bar with equal bend-point counts.
- Given `MIDDLE_TO_MIDDLE` and `NONE` rows, when compared with the old refs, then T5 found them unchanged.

## Observability / rollback

N/A: no new observable operations. Reversible.
