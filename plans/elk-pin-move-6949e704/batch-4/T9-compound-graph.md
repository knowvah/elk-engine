<!-- SPDX-License-Identifier: EPL-2.0 -->

# T9: compound graphs, label order, node resizing

**PRs:** #1231, #1277, #1280. **Decisions:** D4.2, D6. **Common rules:** [overview.md](overview.md#rules).

| Java | Port site (`src/alg/layered/`) |
| ---- | --------- |
| `CompoundGraphPreprocessor.java` (net diff of two PRs): `FIXED_SIDE` only when the side is not fixed; size and position passed to the dummies; inferred side written back to the parent port | `compound/CompoundGraphPreprocessor*.ts` (find each statement; the port is split over five files) |
| `LGraphAdapters.java`: reversed label order for UP, and LEFT with ROTATION | `graph/LGraphAdaptersLNodeAdapter.ts` |
| `GraphTransformer.java`: copy, mutate, set back (H in mirror x, V in mirror y) | `intermediate/GraphTransformerMirrorX.ts`, `GraphTransformerMirrorY.ts` |
| `HierarchicalNodeResizingProcessor.java`: copied `minSize`; swapped for vertical directions | `intermediate/HierarchicalNodeResizingProcessor.ts` |

**Write-set:** those files, their colocated tests' line references, and `test/helpers/layered-compound-*` line references.

## Acceptance criteria

- Given `Issue1230Test`, `ExternalPortUndefinedSideTest`, `CompoundNodeMinimumSizeTest`, `NodeLabelOrderTest` and
  `LGraphAdaptersLabelTest`, when run after the port, then they pass.
- Given one placement set shared by two labels, when a mirrored direction is laid out, then the input's set is unchanged.
- Given `layered-compound.json`, `layered-sites.json` and `layered-labels.json`, when replayed, then every row passes at the AD-4 bar.
- Given knowvah/elk#32's repro, when laid out with assertions on and off, then the port does what the new oracle does; the
  `ts-layout-shards.test.ts` entry is listed (D4.2).

## Observability / rollback

N/A: no new observable operations. Reversible.
