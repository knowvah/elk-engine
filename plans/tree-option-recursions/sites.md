<!-- SPDX-License-Identifier: EPL-2.0 -->

# Recursion sites: lead list and outcomes (issue #166)

This is the lead list from #166's table and the planning probes, in TS line numbers at base `caa9e037`. It is not a
to-do list (D2): a site is converted only when a probe overflows in it. Fill the Outcome column as tracks report, with
one of:

- `converted (<commit>, <test file>)`;
- `not needed` (the configuration met D1 without it; give the depth);
- `follow-up (#N)`;
- `verbatim` (no in-scope caller; D2).

"Planning probe" is the base result from the journal's `plan` rows: `--stack-size=190` at 2,000 for radial,
`--stack-size=140` at 1,500 for mrtree, and the default stack at 10,000 for vertiflex.

## vertiflex (T2)

| Site (TS, recursive call) | Java | Config | Planning probe | Outcome |
| ------------------------- | ---- | ------ | -------------- | ------- |
| `p2relative/RelativeXPlacer.ts:172` `recursiveBentlinePlacement` (call `:182`) | `RelativeXPlacer.java:295, 307` | V-BEND | overflow, both shapes, 10,000, default stack | converted (`25a4c8dd`, `RelativeXPlacer.bent.explicit-stack.test.ts`) |
| `p4edgerouting/BendEdgeRouter.ts:36` `routeEdges` (call `:63`) | `BendEdgeRouter.java:56, 77` | V-BEND | not reached (placement overflowed first) | converted (`25a4c8dd`, `BendEdgeRouter.explicit-stack.test.ts`; named by the reprobe after the placement, 397 of 400 frames) |

## radial (T3)

| Site (TS, recursive call) | Java | Config | Planning probe | Outcome |
| ------------------------- | ---- | ------ | -------------- | ------- |
| `RadialUtil.ts:108` `getNumberOfLeaves` (call `:115`; only caller `AnnulusWedgeByLeafs.ts:16`) | `RadialUtil.java:128, 135` | R-LEAF | overflow, path | converted (`a5f72919`, `RadialUtil.explicit-stack.test.ts`) |
| `sorting/PolarCoordinateSorter.ts:51` `setIDForNodes` (call `:74`) | `PolarCoordinateSorter.java:68, 88` | R-POLAR | overflow, path | converted (`a5f72919`, `PolarCoordinateSorter.explicit-stack.test.ts`) |
| `RadialUtil.ts:93` `findRootOfNode` (tail call `:98`; only caller `PolarCoordinateSorter.ts:82`) | `RadialUtil.java:113, 118` | R-POLAR | not named (called once per sorter, on the first list sorted) | not needed (R-POLAR met D1 without it: path 9,000, positioned caterpillar 10,000) |
| `intermediate/compaction/RadialCompaction.ts:45` `contract` (tail call `:63`) | `RadialCompaction.java:63, 81` | R-RCOMP | overflow, path | converted (`a5f72919`, `RadialCompaction.explicit-stack.test.ts`) |
| `intermediate/compaction/AnnulusWedgeCompaction.ts:82` `contractWedge` (tail call `:108`) | `AnnulusWedgeCompaction.java:97, 118` | R-WCOMP | overflow, path | converted (`a5f72919`, `AnnulusWedgeCompaction.explicit-stack.test.ts`) |

## mrtree (T4)

| Site (TS, recursive call) | Java | Config | Planning probe | Outcome |
| ------------------------- | ---- | ------ | -------------- | ------- |
| `p2order/NodeOrderer.ts:96` `orderLevelFanDescendants` (call `:131`) | `NodeOrderer.java:107, 154` | M-FAN, M-DESC | overflow, M-FAN path | converted (`60b0658d`, `NodeOrderer.explicit-stack.test.ts`) |
| `p2order/NodeOrderer.ts:203` `orderLevelConstraint` (call `:235`) | `NodeOrderer.java:198, 280` | M-CONS | overflow, path | converted (`60b0658d`, `NodeOrderer.explicit-stack.test.ts`) |
| `TreeUtil.ts:448` `getLeftMost` (tail calls `:462`, `:477`; reached from `NodePlacer.ts:274`) | `TreeUtil.java:404, 423, 443` | M-LEAN | overflow at 1,500 (instrumented run) | converted (`60b0658d`, `TreeUtil.explicit-stack.test.ts`; kept in `TreeUtil.ts`, no `TreeUtilLeftMost.ts`) |
| `p2order/OrderBalance.ts:147` `orderLevel` | `OrderBalance.java` | none | no caller at the pin | `verbatim` (D2) |
| `TreeUtil.ts:83` `depth`, `:115` `rootDistance`, `:161` `getSubtree` | `TreeUtil.java` | none | no in-scope caller | `verbatim` (D2) |

## core (T5, conditional, D8)

| Site (TS, recursive call) | Java | Config | Planning probe | Outcome |
| ------------------------- | ---- | ------ | -------------- | ------- |
| `core/util/BasicProgressMonitor.ts:171` `internalWorked` (tail call `:177`) | `BasicProgressMonitor.java:253, 258` | M-FAN, M-DESC, M-CONS | `monitor.mts` chain: 5,000 ok, 10,000 overflow (default stack) | converted (`84168b53`, `BasicProgressMonitor.explicit-stack.test.ts`) |

Commits are the per-task commits under the tag `tree-option-recursions/pre-squash`; the squash commit carries them all.
