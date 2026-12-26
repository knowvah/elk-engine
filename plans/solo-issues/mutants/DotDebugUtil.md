<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `DotDebugUtil`

87 mutants: 76 killed before #194, 2 more by its new tests and rows, 9 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `DotDebugUtil.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 36 | `` delete `writer += 'digraph {\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 2 | 36 | `` `writer += 'digraph {\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 3 | 39 | `` delete `writer += ' rankdir=LR;\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 4 | 39 | `` `writer += ' rankdir=LR;\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 5 | 42 | `` delete `writer += DotDebugUtil.writeLayer(-1, lgraph.getLayerlessNodes());` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 6 | 42 | `` `writer += DotDebugUtil.writeLayer(-1, lgraph.getLayerlessNodes())`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 7 | 42 | `` literal 1 → 2 in `-1` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 8 | 45 | `` literal 1 → 2 in `-1` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 9 | 47 | `` delete `layerNumber++;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 10 | 50 | `` delete `writer += DotDebugUtil.writeLayer(layerNumber, layer.getNodes());` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 11 | 50 | `` `writer += DotDebugUtil.writeLayer(layerNumber, layer.getNodes())`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 12 | 54 | `` delete `writer += '}\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 13 | 54 | `` `writer += '}\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 14 | 76 | `` delete `writer += 'digraph {\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 15 | 76 | `` `writer += 'digraph {\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 16 | 82 | `` delete `writer += ` ${String(segment.hashCode())}[label="${segment.toString()}` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 17 | 82 | `` `writer += ` ${String(segment.hashCode())}[label="${segment.toString()}`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 18 | 85 | `` delete `writer += ` ${String(segment.hashCode())}->${String(successor.hashCode` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 19 | 85 | `` `writer += ` ${String(segment.hashCode())}->${String(successor.hashCode`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 20 | 89 | `` delete `writer += '}\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 21 | 89 | `` `writer += '}\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 22 | 106 | `` delete `writer += 'digraph {\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 23 | 106 | `` `writer += 'digraph {\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 24 | 110 | `` delete `writer += ` ${String(hypernode.hashCode())}[label="${hypernode.toStrin` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 25 | 110 | `` `writer += ` ${String(hypernode.hashCode())}[label="${hypernode.toStrin`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 26 | 116 | `` delete `writer += ` ${String(hypernode.hashCode())}->${String(dependency.getTa` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 27 | 116 | `` `writer += ` ${String(hypernode.hashCode())}->${String(dependency.getTa`: += → -= `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 28 | 122 | `` delete `writer += '}\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 29 | 122 | `` `writer += '}\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 30 | 136 | `` condition `nodes.length === 0` → true `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 31 | 136 | `` condition `nodes.length === 0` → false `` | survived | survived | equivalent, P1 |
| 32 | 136 | `` `nodes.length === 0`: === → !== `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 33 | 136 | `` literal 0 → 1 in `nodes.length === 0` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 34 | 142 | `` literal 1 → 2 in `-1` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 35 | 144 | `` delete `nodeNumber++;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 36 | 147 | `` delete `writer += ` ${String(identityHashCode(node))}`;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 37 | 147 | `` `writer += ` ${String(identityHashCode(node))}'': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 38 | 151 | `` delete `options += `(${String(layerNumber)},${String(nodeNumber)})",`;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 39 | 151 | `` `options += `(${String(layerNumber)},${String(nodeNumber)})",'': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 40 | 154 | `` condition `node.getType() === NodeType.NORMAL` → true `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 41 | 154 | `` condition `node.getType() === NodeType.NORMAL` → false `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 42 | 154 | `` `node.getType() === NodeType.NORMAL`: === → !== `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 43 | 155 | `` delete `options += 'shape=box,';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 44 | 155 | `` `options += 'shape=box,'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 45 | 157 | `` delete `options += 'style="rounded,filled",';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 46 | 157 | `` `options += 'style="rounded,filled",'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 47 | 160 | `` delete `options += `color="${node.getType().getColor()}",`;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 48 | 160 | `` `options += `color="${node.getType().getColor()}",'': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 49 | 164 | `` delete `options = options.slice(0, -1);` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 50 | 164 | `` literal 0 → 1 in `options.slice(0, -1)` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 51 | 164 | `` literal 1 → 2 in `-1` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 52 | 165 | `` condition `options.length > 0` → true `` | survived | survived | equivalent, P2 |
| 53 | 165 | `` condition `options.length > 0` → false `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 54 | 165 | `` `options.length > 0`: > → >= `` | survived | survived | equivalent, P2 |
| 55 | 165 | `` literal 0 → 1 in `options.length > 0` `` | survived | survived | equivalent, P2 |
| 56 | 166 | `` delete `writer += `[${options}]`;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 57 | 166 | `` `writer += `[${options}]'': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 58 | 170 | `` delete `writer += ';\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 59 | 170 | `` `writer += ';\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 60 | 174 | `` delete `writer += DotDebugUtil.writeLayerEdges(nodes);` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 61 | 174 | `` `writer += DotDebugUtil.writeLayerEdges(nodes)`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 62 | 185 | `` delete `writer += ` ${String(identityHashCode(node))} -> ${String(identityHash` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 63 | 185 | `` `writer += ` ${String(identityHashCode(node))} -> ${String(identityHash`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 64 | 186 | `` delete `writer += ';\n';` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 65 | 186 | `` `writer += ';\n'`: += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 66 | 197 | `` condition `node.getType() === NodeType.NORMAL` → true `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 67 | 197 | `` condition `node.getType() === NodeType.NORMAL` → false `` | survived | survived | equivalent, P3 |
| 68 | 197 | `` `node.getType() === NodeType.NORMAL`: === → !== `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 69 | 199 | `` condition `designation !== null` → true `` | survived | survived | equivalent, P3 |
| 70 | 199 | `` condition `designation !== null` → false `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 71 | 199 | `` `designation !== null`: !== → === `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 72 | 200 | `` delete `options += `${escapeQuotes(designation)} `;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 73 | 200 | `` `options += `${escapeQuotes(designation)} '': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 74 | 204 | `` condition `designation !== null` → true `` | survived | survived | equivalent, P3 |
| 75 | 204 | `` condition `designation !== null` → false `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 76 | 204 | `` `designation !== null`: !== → === `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 77 | 205 | `` delete `options += `${escapeQuotes(designation)} `;` `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 78 | 205 | `` `options += `${escapeQuotes(designation)} '': += → -= `` | killed (DotDebugUtilSites: DotDebugUtil, segment graph overload prints the segments of both compo…) | = | killed |
| 79 | 207 | `` delete `options += `n_${String(node.id)} `;` `` | unreached | survived | equivalent, P3 |
| 80 | 207 | `` `options += `n_${String(node.id)} '': += → -= `` | unreached | survived | equivalent, P3 |
| 81 | 209 | `` condition `node.getType() === NodeType.NORTH_SOUTH_PORT` → true `` | survived | killed (DebugUtilEdgeCases: the origin in the name of a dummy (DotDebugUtil.java:191-196, JsonDeb…) | killed |
| 82 | 209 | `` condition `node.getType() === NodeType.NORTH_SOUTH_PORT` → false `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 83 | 209 | `` `node.getType() === NodeType.NORTH_SOUTH_PORT`: === → !== `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 84 | 211 | `` condition `origin instanceof LNode` → true `` | survived | killed (DebugUtilEdgeCases: the origin in the name of a dummy (DotDebugUtil.java:191-196, JsonDeb…) | killed |
| 85 | 211 | `` condition `origin instanceof LNode` → false `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 86 | 212 | `` delete `options += `(${origin.toString()})`;` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 87 | 212 | `` `options += `(${origin.toString()})'': += → -= `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |

## Why the survivors are equivalent

- **P1** (31). Without nodes both loops write nothing.
- **P2** (52, 54, 55). `options` always holds `label="…"`, so it is longer than 1.
- **P3** (67, 69, 74, 79, 80). `LNode.getDesignation()` never returns null: without a name it falls back to the id. Both branches then write the designation, and 79 and 80 are never reached.
