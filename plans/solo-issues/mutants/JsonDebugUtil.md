<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `JsonDebugUtil`

346 mutants: 322 killed before #194, 12 more by its new tests and rows, 12 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `JsonDebugUtil.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 43 | `` delete `JsonDebugUtil.beginGraph(writer, lgraph);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 2 | 44 | `` delete `writeLgraph(lgraph, writer, 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 3 | 44 | `` literal 1 → 2 in `writeLgraph(lgraph, writer, 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 4 | 45 | `` delete `endGraph(writer);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 5 | 67 | `` delete `JsonDebugUtil.beginGraph(writer, layeredGraph);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 6 | 68 | `` delete `beginChildNodeList(writer, 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 7 | 68 | `` literal 1 → 2 in `beginChildNodeList(writer, 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 8 | 70 | `` literal 2 → 3 in `indentOf(2)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 9 | 71 | `` literal 0 → 1 in `edgeId = 0` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 10 | 77 | `` delete `writer.write(JsonDebugUtil.segmentNode(segment.hashCode(), segment.toS` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 11 | 78 | `` condition `index + 1 < segmentList.length` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 12 | 78 | `` condition `index + 1 < segmentList.length` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 13 | 78 | `` `index + 1 < segmentList.length`: < → <= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 14 | 78 | `` `index + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 15 | 78 | `` literal 1 → 2 in `index + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 16 | 79 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 17 | 83 | `` delete `edges += JsonDebugUtil.segmentEdge(edgeId++, segment.hashCode(), succe` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 18 | 83 | `` `edges += JsonDebugUtil.segmentEdge(edgeId++, segment.hashCode(), succe`: += → -= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 19 | 83 | `` literal true → false in `JsonDebugUtil.segmentEdge(edgeId++, segment.hashCode(), successor.hash` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 20 | 87 | `` delete `endChildNodeList(writer, 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 21 | 87 | `` literal 1 → 2 in `endChildNodeList(writer, 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 22 | 89 | `` condition `edges.length > 0` → true `` | survived | survived | equivalent, P1 |
| 23 | 89 | `` condition `edges.length > 0` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 24 | 89 | `` `edges.length > 0`: > → >= `` | survived | survived | equivalent, P1 |
| 25 | 89 | `` literal 0 → 1 in `edges.length > 0` `` | survived | survived | equivalent, P1 |
| 26 | 90 | `` delete `edges = edges.slice(0, -1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 27 | 90 | `` literal 0 → 1 in `edges.slice(0, -1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 28 | 90 | `` literal 1 → 2 in `-1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 29 | 92 | `` delete `writer.write(`${INDENT}"edges": [${edges}\n${indent1}]`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 30 | 94 | `` delete `endGraph(writer);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 31 | 111 | `` delete `JsonDebugUtil.beginGraph(writer, layeredGraph);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 32 | 112 | `` delete `beginChildNodeList(writer, 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 33 | 112 | `` literal 1 → 2 in `beginChildNodeList(writer, 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 34 | 114 | `` literal 0 → 1 in `edgeId = 0` `` | killed (DebugUtilGraphs: segment and hypernode graphs JSON: identity-hash ids (not the mark), one…) | = | killed |
| 35 | 120 | `` delete `writer.write(JsonDebugUtil.segmentNode(identityHashCode(hypernode), hy` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 36 | 121 | `` condition `index + 1 < hypernodes.length` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 37 | 121 | `` condition `index + 1 < hypernodes.length` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 38 | 121 | `` `index + 1 < hypernodes.length`: < → <= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 39 | 121 | `` `index + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 40 | 121 | `` literal 1 → 2 in `index + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 41 | 122 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 42 | 126 | `` delete `edges += JsonDebugUtil.segmentEdge( edgeId++, identityHashCode(hyperno` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 43 | 126 | `` `edges += JsonDebugUtil.segmentEdge( edgeId++, identityHashCode(hyperno`: += → -= `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 44 | 130 | `` literal false → true in `JsonDebugUtil.segmentEdge( edgeId++, identityHashCode(hypernode), iden` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 45 | 135 | `` delete `endChildNodeList(writer, 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 46 | 135 | `` literal 1 → 2 in `endChildNodeList(writer, 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 47 | 137 | `` condition `edges.length > 0` → true `` | survived | survived | equivalent, P1 |
| 48 | 137 | `` condition `edges.length > 0` → false `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 49 | 137 | `` `edges.length > 0`: > → >= `` | survived | survived | equivalent, P1 |
| 50 | 137 | `` literal 0 → 1 in `edges.length > 0` `` | survived | survived | equivalent, P1 |
| 51 | 138 | `` delete `edges = edges.slice(0, -1);` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 52 | 138 | `` literal 0 → 1 in `edges.slice(0, -1)` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 53 | 138 | `` literal 1 → 2 in `-1` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 54 | 140 | `` delete `writer.write(`${INDENT}"edges": [${edges}\n${INDENT}]`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 55 | 142 | `` delete `endGraph(writer);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 56 | 152 | `` literal 2 → 3 in `indentOf(2)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 57 | 153 | `` literal 3 → 4 in `indentOf(3)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 58 | 158 | `` condition `trailingComma` → true `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 59 | 158 | `` condition `trailingComma` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 60 | 168 | `` literal 2 → 3 in `indentOf(2)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 61 | 169 | `` literal 3 → 4 in `indentOf(3)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 62 | 190 | `` delete `writer.write( `{\n` + `${INDENT}"id": "root",\n` + `${INDENT}"x": ${db` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 63 | 198 | `` delete `writeProperties(writer, lgraph.getAllProperties(), 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 64 | 198 | `` literal 1 → 2 in `writeProperties(writer, lgraph.getAllProperties(), 1)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |

## `JsonDebugUtilWriter.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 65 | 26 | `` delete `this.#text += text;` `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 66 | 26 | `` `this.#text += text`: += → -= `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 67 | 40 | `` delete `writer.write(`,\n${indentOf(indentation)}"children": [`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 68 | 49 | `` delete `writer.write(`\n${indentOf(indentation)}],\n`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 69 | 58 | `` delete `writer.write('\n}\n');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |

## `JsonDebugUtilEdges.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 70 | 33 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 71 | 33 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 72 | 34 | `` delete `writer.write(`${indent0}"edges": [`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 73 | 37 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 74 | 37 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 75 | 37 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 76 | 39 | `` delete `next = edgesIterator.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 77 | 40 | `` delete `writeEdge(writer, edge, indentation, offset);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 78 | 41 | `` delete `writer.write(`\n${indent1}}`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 79 | 42 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 80 | 42 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 81 | 42 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 82 | 42 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 83 | 43 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 84 | 46 | `` delete `writer.write(`\n${indent0}]`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 85 | 51 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 86 | 51 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 87 | 52 | `` `indentation + 2`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 88 | 52 | `` literal 2 → 3 in `indentation + 2` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 89 | 56 | `` condition `targetOffset !== null` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 90 | 56 | `` condition `targetOffset !== null` → false `` | killed (DebugUtilGraphs: JsonDebugUtil.createDebugGraph adds the TARGET_OFFSET to the target poin…) | = | killed |
| 91 | 56 | `` `targetOffset !== null`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 92 | 57 | `` delete `target.add(targetOffset);` `` | killed (DebugUtilGraphs: JsonDebugUtil.createDebugGraph adds the TARGET_OFFSET to the target poin…) | = | killed |
| 93 | 59 | `` delete `writer.write( `\n${indent1}{\n` + `${indent2}"id": "e${hashOf(edge)}",` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 94 | 69 | `` delete `writeBendPoints(writer, edge.getBendPoints(), indentation + 2, offset)` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 95 | 69 | `` `indentation + 2`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 96 | 69 | `` literal 2 → 3 in `indentation + 2` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 97 | 70 | `` delete `writer.write(',\n');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 98 | 71 | `` delete `writeProperties(writer, edge.getAllProperties(), indentation + 2);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 99 | 71 | `` `indentation + 2`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 100 | 71 | `` literal 2 → 3 in `indentation + 2` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 101 | 90 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 102 | 90 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 103 | 91 | `` delete `writer.write(`${indent0}"bendPoints": [`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 104 | 94 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 105 | 94 | `` `next.done !== true`: !== → === `` | killed (the test run breaks) | = | killed |
| 106 | 94 | `` literal true → false in `next.done !== true` `` | killed (the test run breaks) | = | killed |
| 107 | 96 | `` delete `next = pointsIterator.next();` `` | killed (the test run breaks) | = | killed |
| 108 | 97 | `` delete `writer.write(`\n${indent1}{ "x": ${dbl(point.x)}, "y": ${dbl(point.y)}` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 109 | 98 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 110 | 98 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 111 | 98 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 112 | 98 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 113 | 99 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 114 | 102 | `` delete `writer.write(`\n${indent0}]`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |

## `JsonDebugUtilGraph.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 115 | 38 | `` delete `beginChildNodeList(writer, indentation);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 116 | 41 | `` delete `edges.push(...writeLayer(writer, -1, lgraph.getLayerlessNodes(), inden` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 117 | 41 | `` literal 1 → 2 in `-1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 118 | 41 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 119 | 41 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 120 | 44 | `` literal 1 → 2 in `-1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 121 | 47 | `` condition `lgraph.getLayerlessNodes().length > 0 && next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 122 | 47 | `` condition `lgraph.getLayerlessNodes().length > 0 && next.done !== true` → false `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, layerless nodes and layers (JsonDebugUtil.java:303-323…) | killed |
| 123 | 47 | `` `lgraph.getLayerlessNodes().length > 0 && next.done !== true`: drop `lgraph.getLayerlessNodes().length > 0` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 124 | 47 | `` `lgraph.getLayerlessNodes().length > 0 && next.done !== true`: drop `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 125 | 47 | `` `lgraph.getLayerlessNodes().length > 0`: > → >= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 126 | 47 | `` literal 0 → 1 in `lgraph.getLayerlessNodes().length > 0` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, layerless nodes and layers (JsonDebugUtil.java:303-323…) | killed |
| 127 | 47 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 128 | 47 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 129 | 48 | `` delete `writer.write(',');` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, layerless nodes and layers (JsonDebugUtil.java:303-323…) | killed |
| 130 | 50 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 131 | 50 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 132 | 50 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 133 | 52 | `` delete `next = layersIterator.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 134 | 53 | `` delete `layerNumber++;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 135 | 56 | `` delete `edges.push(...writeLayer(writer, layerNumber, layer.getNodes(), indent` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 136 | 56 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 137 | 56 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 138 | 58 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 139 | 58 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 140 | 58 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 141 | 58 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 142 | 59 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 143 | 63 | `` delete `endChildNodeList(writer, indentation);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 144 | 65 | `` delete `writeEdges(writer, edges, indentation, offset);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 145 | 86 | `` condition `nodes.length === 0` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 146 | 86 | `` condition `nodes.length === 0` → false `` | survived | survived | equivalent, P2 |
| 147 | 86 | `` `nodes.length === 0`: === → !== `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 148 | 86 | `` literal 0 → 1 in `nodes.length === 0` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 149 | 90 | `` delete `writeNodes(writer, nodes, indentation, layerNumber, offset);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 150 | 98 | `` delete `edges.push(...port.getOutgoingEdges());` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 151 | 123 | `` literal 1 → 2 in `-1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 152 | 126 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 153 | 126 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 154 | 126 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 155 | 127 | `` delete `nodeNumber++;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 156 | 129 | `` delete `next = nodesIterator.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 157 | 130 | `` delete `writer.write(nodeHeader(node, layerNumber, nodeNumber, indentation, of` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 158 | 131 | `` delete `writeProperties(writer, node.getAllProperties(), indentation + 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 159 | 131 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 160 | 131 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 161 | 132 | `` delete `writer.write(',\n');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 162 | 133 | `` delete `writePorts(writer, node.getPorts(), indentation + 1);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 163 | 133 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 164 | 133 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 165 | 135 | `` condition `nestedGraph !== null` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 166 | 135 | `` condition `nestedGraph !== null` → false `` | killed (DebugUtilGraphs: JsonDebugUtil.createDebugGraph writes a nested graph below its node, lay…) | = | killed |
| 167 | 135 | `` `nestedGraph !== null`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 168 | 136 | `` delete `writeLgraph(nestedGraph, writer, indentation + 1);` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/JsonDebugUtil/loggedCompound) | = | killed |
| 169 | 136 | `` `indentation + 1`: + → - `` | killed (LayeredCompoundSites: layered-compound sites rows sites/JsonDebugUtil/loggedCompound) | = | killed |
| 170 | 136 | `` literal 1 → 2 in `indentation + 1` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/JsonDebugUtil/loggedCompound) | = | killed |
| 171 | 138 | `` delete `writer.write(`\n${indent0}}`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 172 | 139 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 173 | 139 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 174 | 139 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 175 | 139 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 176 | 140 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 177 | 154 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 178 | 154 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 179 | 180 | `` condition `node.getType() === NodeType.NORMAL` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 180 | 180 | `` condition `node.getType() === NodeType.NORMAL` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 181 | 180 | `` `node.getType() === NodeType.NORMAL`: === → !== `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 182 | 182 | `` condition `designation !== null` → true `` | survived | survived | equivalent, P3 |
| 183 | 182 | `` condition `designation !== null` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 184 | 182 | `` `designation !== null`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 185 | 183 | `` delete `name = designation;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 186 | 185 | `` delete `name += ` (${int(layer)},${int(index)})`;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 187 | 185 | `` `name += ` (${int(layer)},${int(index)})'': += → -= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 188 | 188 | `` delete `name = designation !== null ? designation : `n_${int(node.id)}`;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 189 | 188 | `` condition `designation !== null` → true `` | survived | survived | equivalent, P3 |
| 190 | 188 | `` condition `designation !== null` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 191 | 188 | `` `designation !== null`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 192 | 189 | `` condition `node.getType() === NodeType.NORTH_SOUTH_PORT` → true `` | survived | killed (DebugUtilEdgeCases: the origin in the name of a dummy (DotDebugUtil.java:191-196, JsonDeb…) | killed |
| 193 | 189 | `` condition `node.getType() === NodeType.NORTH_SOUTH_PORT` → false `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 194 | 189 | `` `node.getType() === NodeType.NORTH_SOUTH_PORT`: === → !== `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 195 | 191 | `` condition `origin instanceof LNode` → true `` | survived | killed (DebugUtilEdgeCases: the origin in the name of a dummy (DotDebugUtil.java:191-196, JsonDeb…) | killed |
| 196 | 191 | `` condition `origin instanceof LNode` → false `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 197 | 192 | `` delete `name += `(${origin.toString()})`;` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 198 | 192 | `` `name += `(${origin.toString()})'': += → -= `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 199 | 195 | `` delete `name += ` (${int(layer)},${int(index)})`;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 200 | 195 | `` `name += ` (${int(layer)},${int(index)})'': += → -= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 201 | 196 | `` delete `name += ` [ DUMMY: ${node.getType().name()} ]`;` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 202 | 196 | `` `name += ` [ DUMMY: ${node.getType().name()} ]'': += → -= `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |

## `JsonDebugUtilProperties.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 203 | 41 | `` `internalDoubleIds().includes(id) \|\| LayoutMetaDataService.getInstance(`: drop `internalDoubleIds().includes(id)` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints a Double-typed internal property a…) | = | killed |
| 204 | 41 | `` `internalDoubleIds().includes(id) \|\| LayoutMetaDataService.getInstance(`: drop `LayoutMetaDataService.getInstance().getOptionData… `` | killed (JsonDebugUtilProperties: getValueRepresentation prints a Double-typed internal property a…) | = | killed |
| 205 | 42 | `` `LayoutMetaDataService.getInstance().getOptionData(id)?.getType() === L`: === → !== `` | killed (JsonDebugUtilProperties: getValueRepresentation prints a Double-typed internal property a…) | = | killed |
| 206 | 56 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 207 | 56 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 208 | 57 | `` `indentation + 2`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 209 | 57 | `` literal 2 → 3 in `indentation + 2` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 210 | 58 | `` delete `writer.write(`${indent0}"ports": [`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 211 | 61 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 212 | 61 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 213 | 61 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 214 | 63 | `` delete `next = portsIterator.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 215 | 64 | `` delete `writer.write( `\n${indent1}{\n` + `${indent2}"id": "p${int(identityHas` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 216 | 72 | `` delete `writeProperties(writer, port.getAllProperties(), indentation + 2);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 217 | 72 | `` `indentation + 2`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 218 | 72 | `` literal 2 → 3 in `indentation + 2` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 219 | 73 | `` delete `writer.write(`\n${indent1}}`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 220 | 74 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 221 | 74 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 222 | 74 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 223 | 74 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 224 | 75 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 225 | 78 | `` delete `writer.write(`\n${indent0}]`);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 226 | 91 | `` `indentation + 1`: + → - `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 227 | 91 | `` literal 1 → 2 in `indentation + 1` `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 228 | 92 | `` delete `writer.write(`${indent0}"properties": {`);` `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 229 | 95 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 230 | 95 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 231 | 95 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 232 | 97 | `` delete `next = propertiesIterator.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 233 | 100 | `` delete `writer.write(`\n${indent1}"${id}": "${val.replaceAll('"', '\\"')}"`);` `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 234 | 101 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 235 | 101 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 236 | 101 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 237 | 101 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 238 | 102 | `` delete `writer.write(',');` `` | killed (JsonDebugUtilProperties: writeProperties writes one line per property with the id, the qu…) | = | killed |
| 239 | 105 | `` delete `writer.write(`\n${indent0}}`);` `` | killed (JsonDebugUtilProperties: writeProperties writes an empty property map as an opener and a …) | = | killed |
| 240 | 118 | `` condition `property.getId() === InternalProperties.PROCESSORS.getId()` → true `` | killed (JsonDebugUtilProperties: getValueRepresentation prints a Double-typed internal property a…) | = | killed |
| 241 | 118 | `` condition `property.getId() === InternalProperties.PROCESSORS.getId()` → false `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 242 | 118 | `` `property.getId() === InternalProperties.PROCESSORS.getId()`: === → !== `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 243 | 122 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 244 | 122 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 245 | 122 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 246 | 124 | `` delete `next = processors.next();` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 247 | 125 | `` delete `result += simpleNameOf(processor.constructor);` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 248 | 125 | `` `result += simpleNameOf(processor.constructor)`: += → -= `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 249 | 126 | `` condition `next.done !== true` → true `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 250 | 126 | `` condition `next.done !== true` → false `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 251 | 126 | `` `next.done !== true`: !== → === `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 252 | 126 | `` literal true → false in `next.done !== true` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 253 | 127 | `` delete `result += ', ';` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 254 | 127 | `` `result += ', '`: += → -= `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 255 | 130 | `` delete `result += ']';` `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |
| 256 | 130 | `` `result += ']'`: += → -= `` | killed (JsonDebugUtilProperties: getValueRepresentation prints the processors property by simple …) | = | killed |

## `JsonDebugUtilSize.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 257 | 20 | `` delete `calculateMinMaxPositions(min, max, node);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 258 | 24 | `` delete `calculateMinMaxPositions(min, max, node);` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 259 | 27 | `` delete `max.x -= min.x;` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 260 | 27 | `` `max.x -= min.x`: -= → += `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 261 | 28 | `` delete `max.y -= min.y;` `` | killed (LayeredLabelsVectors: full rows full/logged/comment_boxes-single_comment_01/logging) | = | killed |
| 262 | 28 | `` `max.y -= min.y`: -= → += `` | killed (LayeredLabelsVectors: full rows full/logged/comment_boxes-single_comment_01/logging) | = | killed |
| 263 | 42 | `` delete `min.x = Math.min(min.x, node.getPosition().x - node.getMargin().left);` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 264 | 42 | `` `Math.min(min.x, node.getPosition().x - node.getMargin().left)`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 265 | 42 | `` `node.getPosition().x - node.getMargin().left`: - → + `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 266 | 43 | `` delete `max.x = Math.max(max.x, node.getPosition().x + node.getSize().x + node` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 267 | 43 | `` `Math.max(max.x, node.getPosition().x + node.getSize().x + node.getMarg`: max → min `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 268 | 43 | `` `node.getPosition().x + node.getSize().x + node.getMargin().right`: + → - `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 269 | 43 | `` `node.getPosition().x + node.getSize().x`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 270 | 44 | `` delete `min.y = Math.min(min.y, node.getPosition().y - node.getMargin().top);` `` | killed (LayeredLabelsVectors: full rows full/logged/comment_boxes-single_comment_01/logging) | = | killed |
| 271 | 44 | `` `Math.min(min.y, node.getPosition().y - node.getMargin().top)`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 272 | 44 | `` `node.getPosition().y - node.getMargin().top`: - → + `` | killed (LayeredLabelsVectors: full rows full/logged/comment_boxes-single_comment_01/logging) | = | killed |
| 273 | 45 | `` delete `max.y = Math.max(max.y, node.getPosition().y + node.getSize().y + node` `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 274 | 45 | `` `Math.max(max.y, node.getPosition().y + node.getSize().y + node.getMarg`: max → min `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 275 | 45 | `` `node.getPosition().y + node.getSize().y + node.getMargin().bottom`: + → - `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 276 | 45 | `` `node.getPosition().y + node.getSize().y`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 277 | 48 | `` delete `min.x = Math.min(min.x, node.getPosition().x + port.getPosition().x - ` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/Layout/logging/fx2/LEFT) | = | killed |
| 278 | 48 | `` `Math.min(min.x, node.getPosition().x + port.getPosition().x - port.get`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 279 | 48 | `` `node.getPosition().x + port.getPosition().x - port.getMargin().left`: - → + `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262) coun…) | killed |
| 280 | 48 | `` `node.getPosition().x + port.getPosition().x`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 281 | 49 | `` delete `max.x = Math.max(max.x, node.getPosition().x + port.getPosition().x + ` `` | killed (LayeredLabelsVectors: scenarios rows scenarios/Layout/logging/fx2/LEFT) | = | killed |
| 282 | 49 | `` `Math.max(max.x, node.getPosition().x + port.getPosition().x + port.get`: max → min `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 283 | 49 | `` `node.getPosition().x + port.getPosition().x + port.getSize().x + port.`: + → - `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262) coun…) | killed |
| 284 | 49 | `` `node.getPosition().x + port.getPosition().x + port.getSize().x`: + → - `` | killed (LayeredLabelsVectors: scenarios rows scenarios/Layout/logging/fx2/LEFT) | = | killed |
| 285 | 49 | `` `node.getPosition().x + port.getPosition().x`: + → - `` | killed (LayeredLabelsVectors: scenarios rows scenarios/Layout/logging/fx2/LEFT) | = | killed |
| 286 | 50 | `` delete `min.y = Math.min(min.y, node.getPosition().y + port.getPosition().y - ` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 287 | 50 | `` `Math.min(min.y, node.getPosition().y + port.getPosition().y - port.get`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 288 | 50 | `` `node.getPosition().y + port.getPosition().y - port.getMargin().top`: - → + `` | killed (DebugUtilGraphs: JsonDebugUtil.createDebugGraph measures min and max over ports and bend …) | = | killed |
| 289 | 50 | `` `node.getPosition().y + port.getPosition().y`: + → - `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 290 | 51 | `` delete `max.y = Math.max(max.y, node.getPosition().y + port.getPosition().y + ` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 291 | 51 | `` `Math.max(max.y, node.getPosition().y + port.getPosition().y + port.get`: max → min `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 292 | 51 | `` `node.getPosition().y + port.getPosition().y + port.getSize().y + port.`: + → - `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262) coun…) | killed |
| 293 | 51 | `` `node.getPosition().y + port.getPosition().y + port.getSize().y`: + → - `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 294 | 51 | `` `node.getPosition().y + port.getPosition().y`: + → - `` | killed (LayeredLabelsVectors: full rows full/logged/inline-fx2/logging-down) | = | killed |
| 295 | 56 | `` delete `min.x = Math.min(min.x, bendpoint.x);` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262) coun…) | killed |
| 296 | 56 | `` `Math.min(min.x, bendpoint.x)`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 297 | 57 | `` delete `max.x = Math.max(max.x, bendpoint.x);` `` | killed (LayeredCompoundSites: layered-compound sites rows sites/JsonDebugUtil/loggedCompound) | = | killed |
| 298 | 57 | `` `Math.max(max.x, bendpoint.x)`: max → min `` | killed (LayeredLabelsVectors: scenarios rows scenarios/Layout/logging/place-center/UP) | = | killed |
| 299 | 58 | `` delete `min.y = Math.min(min.y, bendpoint.y);` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtil, the size of the root (JsonDebugUtil.java:234-262) coun…) | killed |
| 300 | 58 | `` `Math.min(min.y, bendpoint.y)`: min → max `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |
| 301 | 59 | `` delete `max.y = Math.max(max.y, bendpoint.y);` `` | killed (LayeredLabelsVectors: full rows full/logged/inline-unzip/logging) | = | killed |
| 302 | 59 | `` `Math.max(max.y, bendpoint.y)`: max → min `` | killed (JsonDebugUtilSites: JsonDebugUtil, segment graph overload writes the successor edge of th…) | = | killed |

## `JsonDebugUtilJavaString.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 303 | 35 | `` literal 16 → 17 in `HEX_RADIX = 16` `` | killed (JsonDebugUtilSites: JsonDebugUtilJavaString (J items) prints an object of a class the por…) | = | killed |
| 304 | 42 | `` `JAVA_CLASS_NAMES[name] ?? name`: default always `` | killed (JsonDebugUtilProperties: javaToString prints a class without toString as &lt;class name>@&lt;he…) | = | killed |
| 305 | 45 | `` `Number.isInteger(value) && (value \| 0) === value`: drop `Number.isInteger(value)` `` | survived | survived | equivalent, P4 |
| 306 | 45 | `` `Number.isInteger(value) && (value \| 0) === value`: drop `(value \| 0) === value` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtilJavaString, doubles inside a container (JsonDebugUtil.ja…) | killed |
| 307 | 45 | `` `(value \| 0) === value`: === → !== `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 308 | 45 | `` literal 0 → 1 in `value \| 0` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 309 | 48 | `` condition `isDouble \|\| !isInt32(value)` → true `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 310 | 48 | `` condition `isDouble \|\| !isInt32(value)` → false `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 311 | 48 | `` `isDouble \|\| !isInt32(value)`: drop `isDouble` `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 312 | 48 | `` `isDouble \|\| !isInt32(value)`: drop `!isInt32(value)` `` | survived | killed (DebugUtilEdgeCases: JsonDebugUtilJavaString, doubles inside a container (JsonDebugUtil.ja…) | killed |
| 313 | 48 | `` drop ! of `!isInt32(value)` `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 314 | 61 | `` condition `value instanceof Map \|\| value instanceof JavaHashMap` → true `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 315 | 61 | `` condition `value instanceof Map \|\| value instanceof JavaHashMap` → false `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 316 | 61 | `` `value instanceof Map \|\| value instanceof JavaHashMap`: drop `value instanceof Map` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 317 | 61 | `` `value instanceof Map \|\| value instanceof JavaHashMap`: drop `value instanceof JavaHashMap` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 318 | 64 | `` condition `Array.isArray(value) \|\| value instanceof Set \|\| value instanceof JavaH` → true `` | killed (JsonDebugUtilProperties: javaToString uses the ported toString of enums, KVector, KVector…) | = | killed |
| 319 | 64 | `` condition `Array.isArray(value) \|\| value instanceof Set \|\| value instanceof JavaH` → false `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 320 | 64 | `` `Array.isArray(value) \|\| value instanceof Set \|\| value instanceof JavaH`: drop `Array.isArray(value) \|\| value instanceof Set` `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 321 | 64 | `` `Array.isArray(value) \|\| value instanceof Set \|\| value instanceof JavaH`: drop `value instanceof JavaHashSet` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 322 | 64 | `` `Array.isArray(value) \|\| value instanceof Set`: drop `Array.isArray(value)` `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 323 | 64 | `` `Array.isArray(value) \|\| value instanceof Set`: drop `value instanceof Set` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 324 | 70 | `` `value.toString !== Object.prototype.toString`: !== → === `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 325 | 74 | `` condition `value instanceof LinkedList && !hasOwnToString(value)` → true `` | killed (JsonDebugUtilProperties: javaToString prints a class without toString as &lt;class name>@&lt;he…) | = | killed |
| 326 | 74 | `` condition `value instanceof LinkedList && !hasOwnToString(value)` → false `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 327 | 74 | `` `value instanceof LinkedList && !hasOwnToString(value)`: drop `value instanceof LinkedList` `` | killed (JsonDebugUtilProperties: javaToString prints a class without toString as &lt;class name>@&lt;he…) | = | killed |
| 328 | 74 | `` `value instanceof LinkedList && !hasOwnToString(value)`: drop `!hasOwnToString(value)` `` | survived | survived | equivalent, P5 |
| 329 | 74 | `` drop ! of `!hasOwnToString(value)` `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 330 | 86 | `` literal false → true in `isDouble = false` `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 331 | 87 | `` condition `value === null \|\| value === undefined` → true `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 332 | 87 | `` condition `value === null \|\| value === undefined` → false `` | killed (JsonDebugUtilProperties: javaToString prints booleans, strings and null (a nested element…) | = | killed |
| 333 | 87 | `` `value === null \|\| value === undefined`: drop `value === null` `` | killed (JsonDebugUtilProperties: javaToString prints booleans, strings and null (a nested element…) | = | killed |
| 334 | 87 | `` `value === null \|\| value === undefined`: drop `value === undefined` `` | killed (JsonDebugUtilProperties: javaToString prints booleans, strings and null (a nested element…) | = | killed |
| 335 | 87 | `` `value === null`: === → !== `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 336 | 87 | `` `value === undefined`: === → !== `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 337 | 90 | `` condition `typeof value === 'number'` → true `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 338 | 90 | `` condition `typeof value === 'number'` → false `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 339 | 90 | `` `typeof value === 'number'`: === → !== `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 340 | 93 | `` condition `typeof value !== 'object'` → true `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 341 | 93 | `` condition `typeof value !== 'object'` → false `` | survived | survived | equivalent, P6 |
| 342 | 93 | `` `typeof value !== 'object'`: !== → === `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 343 | 97 | `` `containerToString(value) ?? (hasOwnToString(value) ? value.toString() `: default always `` | killed (JsonDebugUtilProperties: javaToString prints Integer and Double as Java does, nested numb…) | = | killed |
| 344 | 98 | `` condition `hasOwnToString(value)` → true `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |
| 345 | 98 | `` condition `hasOwnToString(value)` → false `` | killed (JsonDebugUtilProperties: javaToString uses the ported toString of enums, KVector, KVector…) | = | killed |
| 346 | 98 | `` `listToString(value) ?? objectToString(value)`: default always `` | killed (JsonDebugUtilProperties: javaToString prints List, Set and Map in iteration order: [a, b]…) | = | killed |

## Why the survivors are equivalent

- **P1** (22, 24, 25, 47, 49, 50). Removing the last character of an empty text leaves it empty, and a text with an edge is longer than 1.
- **P2** (146). Without nodes `writeNodes` writes nothing and the list of edges is empty.
- **P3** (182, 189). As 69 of `DotDebugUtil`.
- **P4** (305). `(value | 0) === value` is true only for an integer.
- **P5** (328). `listToString` is called only for a value without its own `toString`.
- **P6** (341). `String(value)` and the code after it give the same text for a string or a boolean: neither is a container, and both have their own `toString`.
