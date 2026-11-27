<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: threshold-space-diagnosis (issue #128, 2026-11-26)

## Observation: planning baseline at `0569fc8f`

- **Context**: Phase 8 pre-flight (load 2.0 at start).
- **Finding**: `format:check`, `typecheck` and `complexity` are clean. The coverage run with the nine sweep dirs off:
  1,254 files passed, 9 skipped; **52,014 passed, 92 skipped, 0 failed**, 155.6 s; 98.88 / 97.04 / 98.67 / 98.92.
- **Impact**: this mission adds no test, so the executor's final count must equal 52,014 passed.
- **Confidence**: High

## Observation: `checkSpaceAbove` can only go negative through an existing overlap

- **Context**: reading `BKAlignedLayout.java:184-207` for #128.
- **Finding**: the space starts at `delta` (> 0 on the `:395` arm) and is lowered only by
  `getMinY(current) - (getMaxY(upperNeighbour) + spacing)` over the block's nodes. So a value below `-EPSILON`
  (`1e-4`) means some node of the block is already closer to its upper neighbour than that spacing when `process`
  runs. The open question is where that state comes from: BK's placement, an earlier post-processing shift, or a
  spacing that differs from the one the placement used.
- **Impact**: the probe must check overlaps at `postProcess` entry and trace every `shiftBlock`, not only the failing
  call.
- **Confidence**: High (Java read at the pin `8bca22f4`)

## Observation: only one of the model's eight loops cases fires, and a lead for why

- **Context**: #112's evidence, and the loops sweep cache.
- **Finding**: the model has four option values for each of its flattened and hierarchical forms. Only the
  hierarchical `LEFT_RIGHT_CONNECTION_LOCKING` case fires. Post-compaction runs after BK in its own graph, so the
  failing BK run probably sits in an ancestor graph that sees a child's compacted size.
- **Impact**: a lead for T1, unverified. The minimal repro may need hierarchy, or a flat graph with that size.
- **Confidence**: Low (inference from the pipeline order, not traced)

## Observation: Java `-ea:<class>` covers that class's nested classes

- **Context**: choosing an assertion switch that turns on only the two sites.
- **Finding**: Java sets assertion status per top-level class, and nested classes share it, so
  `-ea:org.eclipse.elk.alg.layered.p4nodes.bk.ThresholdStrategy` turns on `SimpleThresholdStrategy`'s asserts
  without the other `#112` asserts (box, wrapping, end labels).
- **Impact**: oracle runs for these sites are not masked by unrelated asserts. Verify on the first run (the stack must
  name `ThresholdStrategy$SimpleThresholdStrategy`).
- **Confidence**: Medium (Java Language Specification knowledge, not retrieved this run)
