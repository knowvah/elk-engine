<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `DebugUtil`

6 mutants: 6 killed before #194, 0 more by its new tests and rows, 0 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `DebugUtil.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 36 | `` delete `monitor.logGraph(DotDebugUtil.createDebugGraph(lgraph), tag, LoggedGra` `` | killed (DebugUtil: DebugUtil logDebugGraphSlot (Java logDebugGraph(monitor, lgraph, slotIndex, na…) | = | killed |
| 2 | 37 | `` delete `monitor.logGraph(JsonDebugUtil.createDebugGraph(lgraph), tag, LoggedGr` `` | killed (DebugUtil: DebugUtil logDebugGraphSlot (Java logDebugGraph(monitor, lgraph, slotIndex, na…) | = | killed |
| 3 | 56 | `` delete `monitor.logGraph( DotDebugUtil.createDebugGraphSegments(layeredGraph, ` `` | killed (DebugUtil: DebugUtil logDebugGraphSegments (the segment-graph overload) logs DOT then JSO…) | = | killed |
| 4 | 61 | `` delete `monitor.logGraph( JsonDebugUtil.createDebugGraphSegments(layeredGraph,` `` | killed (DebugUtil: DebugUtil logDebugGraphSegments (the segment-graph overload) logs DOT then JSO…) | = | killed |
| 5 | 86 | `` delete `monitor.logGraph(DotDebugUtil.createDebugGraphHyperedges(layeredGraph,` `` | killed (DebugUtil: DebugUtil logDebugGraphHyperedges (the hypernode overload) logs DOT then JSON …) | = | killed |
| 6 | 87 | `` delete `monitor.logGraph(JsonDebugUtil.createDebugGraphHyperedges(layeredGraph` `` | killed (DebugUtil: DebugUtil logDebugGraphHyperedges (the hypernode overload) logs DOT then JSON …) | = | killed |
