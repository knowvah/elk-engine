<!-- SPDX-License-Identifier: EPL-2.0 -->

# M4: connected comment boxes have no place in the compaction graph

| Field         | Value                                                  |
| ------------- | ------------------------------------------------------ |
| Status        | new                                                    |
| Reports       | none; filed as knowvah/elk#47                          |
| Cases         | 7 recorder rows at `NetworkSimplexCompaction.java:250` |
| Master result | `master` (`7da82fb1`) does the same                    |

**Mechanism.** `transformNodes` gives no connected comment box a compaction node, but the edges of the box stay in the graph. Three
places look up the compaction node of such an edge's end and get `null`. Two kinds of box arrive there:

- attached boxes (one edge, to a port of degree 1 of a normal node): `CommentPreprocessor` folds them into the neighbour's margin,
  and `CommentPostprocessor` puts them back into the layer before the compactor runs. Leaving them out is right;
  `NetworkSimplexCompaction` does not expect it;
- all other boxes: they stay in the graph as ordinary nodes, in no margin. Leaving them out is wrong.

**Origin.** `LGraphToCGraphTransformer.java:133-147` (no node) with `NetworkSimplexCompaction.java:243-250` (no check), both in
`alg.layered`.

**Traced.** The graph after each processor: in the first repro the box is gone after `CommentPreprocessor` and back after
`CommentPostprocessor`; in the other three it is never folded.

**Not a recorder artefact.** #147 asked whether the seven rows are reachable by a layout. They are, by a common one: the recorder's
graph has three attached boxes, and the same graph as `.elkt` throws with `EDGE_LENGTH` and lays out with `LEFT`. One attached comment
(`a -> c`) is enough. `HorizontalGraphCompactor.test.ts:139` already pins the throw in the port, on
a recorded graph (the first `comments` row of `layered-loops.json`) with the strategy replaced. No test lays out an `.elkt` with a
comment box; revisit the pin if that row changes.

**Ruled out**

- The hypothesis of the task (the box is taken out of the layering and its edge stays): the box is back in its layer by then.
- The network simplex alone: boxes that are not attached throw at `LGraphToCGraphTransformer.java:267` and `:287` with `LEFT` too.
- Hierarchy, constraints algorithm, edge routing: none is needed; `QUADRATIC` and `SPLINES` throw too.

**Corrected.** The first text of the fork issue said that folded boxes never reach the compaction and that every box should become an
ordinary node. That came from reading, not from a trace. The issue's description was corrected on the same day, with a comment.

## Fork issue

Filed as knowvah/elk#47, `queue:ready`. The text below is the corrected issue.

**Branch:** `fix/post-compaction-connected-comment-boxes`

**ELK:** `master` at `8bca22f4`. Upstream `master` at `7da82fb1` behaves the same (the repro was run with its changed classes). Comment boxes are left out of the compaction graph since `dc4c17d0` (2016-02-17); the transformer moved with `648ea22f` (2017-06-21).

**Found by:** knowvah/elk-engine#147. Evidence: `plans/oracle-nan-exceptions/mechanisms/M4-comment-boxes.md` and `decision-journal.md` (row `M4`) on `chore/issue-queue` of knowvah/elk-engine; the branch is not pushed yet, so they arrive with the squash of knowvah/elk-engine#147.

**Defect**

Horizontal post-compaction throws a `NullPointerException` for graphs with a connected comment box. With `EDGE_LENGTH` one ordinary attached comment is enough.

`plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/compaction/LGraphToCGraphTransformer.java:133-147`, `transformNodes`:

```java
                // comment boxes are part of a node's margins
                // hence we can neglect them here without the risk
                // of other nodes overlapping them after compaction
                if (node.getProperty(LayeredOptions.COMMENT_BOX)) {
                    if (!Iterables.isEmpty(node.getConnectedEdges())) {
                        …
                        continue;
```

So no connected comment box gets a `CNode`, while its edges stay in the graph. Two kinds of box reach this loop:

- **Attached boxes** (one edge, to a port of degree 1, of a node that is not a comment box). `CommentPreprocessor` (`:81-85`) folds them into the neighbour's margin before phase 1, and `CommentPostprocessor` puts them back into the layer, with their edge, after phase 5. `HorizontalGraphCompactor` runs after that (order in `IntermediateProcessorStrategy`: `COMMENT_POSTPROCESSOR`, `HORIZONTAL_COMPACTOR`). For these the code comment is right and leaving them out is right. But `NetworkSimplexCompaction` looks up the target of every edge and does not expect one without a `CNode`.
- **All other boxes** (two or more edges, a shared port at the neighbour, an edge between two boxes). `CommentPreprocessor` leaves them in the graph as ordinary nodes in a layer. They are in no margin, so leaving them out is wrong.

Traced (the graph after each processor): the box of the first repro is gone after `CommentPreprocessor` and back after `CommentPostprocessor`; the boxes of the other three are never folded.

| Place                                                       | Case                                                                    | Result                          |
| ----------------------------------------------------------- | ----------------------------------------------------------------------- | ------------------------------- |
| `NetworkSimplexCompaction.java:250` (`target.cGroup`)       | strategy `EDGE_LENGTH`, any edge into a box, attached or not            | NPE                             |
| `LGraphToCGraphTransformer.java:287` (`cTargetNode.hitbox`) | any strategy, orthogonal, a bent edge into a box that is not attached   | NPE                             |
| `LGraphToCGraphTransformer.java:267` (`cNode.hitbox`)       | any strategy, orthogonal, a bent edge out of a box that is not attached | NPE                             |
| `applyLayout`                                               | only comment boxes in the component                                     | exit 0, coordinates `-Infinity` |

**Reproduce** (`tools/oracle/run.sh <outDir> <file.elkt>` in knowvah/elk-engine, which builds this repository at `8bca22f4`; JDK 21.0.1, macOS arm64)

`NetworkSimplexCompaction.java:250`:

```
elk.layered.compaction.postCompaction.strategy: EDGE_LENGTH
node a
node c { elk.commentBox: true }
edge a -> c
```

`LGraphToCGraphTransformer.java:287`:

```
elk.layered.compaction.postCompaction.strategy: LEFT
node a
node b
node c { elk.commentBox: true }
edge a -> c
edge b -> c
```

`LGraphToCGraphTransformer.java:267`:

```
elk.layered.compaction.postCompaction.strategy: LEFT
node a
node b
node c { elk.commentBox: true }
edge c -> a
edge c -> b
```

`-Infinity`, 8 non-finite values:

```
elk.layered.compaction.postCompaction.strategy: EDGE_LENGTH
node a { elk.commentBox: true }
node c { elk.commentBox: true }
edge a -> c
```

Each graph lays out without the comment box option, and without any of its edges or nodes or the strategy.

**What was checked**

- The first graph with the edge the other way round (`c -> a`) lays out: `NetworkSimplexCompaction` iterates the nodes it knows and looks up the targets.
- Parallel edges to a box, a neighbour with one port for two edges, and a box between two nodes all throw at the first place. The last one does so with `QUADRATIC` constraints and with `SPLINES` too.
- `postCompaction.strategy: NONE` lays out every graph.
- Attached boxes with `LEFT` lay out, also on a graph with three boxes around four nodes; the same graph with `EDGE_LENGTH` throws.
- Searched `eclipse-elk/elk` and `knowvah/elk` in all states for "commentBox compaction", "comment box NullPointerException", `NetworkSimplexCompaction` and `LGraphToCGraphTransformer`: no report.

**Not checked**

- Whether such a box is placed sensibly by `applyCommentPositions` (`:628-632`) in the cases that finish. It moves with the first neighbour only.

**Suggested direction** (not tried)

Two parts, because the two kinds need different things. Attached boxes: keep leaving them out, and skip edges to a node without a `CNode` in `NetworkSimplexCompaction`. All other boxes: treat them as ordinary nodes in `transformNodes`. `InternalProperties.COMMENT_CONN_PORT` is set only on attached boxes (`CommentPreprocessor.java:207`) and may serve to tell them apart. Regression tests: the four graphs above.
