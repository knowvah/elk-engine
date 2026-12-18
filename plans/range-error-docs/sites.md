<!-- SPDX-License-Identifier: EPL-2.0 -->

# Throw sites: range-error-docs (T1 output)

Settled at `222de10b`. `ast-grep run -p 'throw new RangeError($$$)' --lang ts src` finds 8 statements in 6 files, in 8
members. The JVM column is either a run on the oracle (`8bca22f4`, patches 0001-0004, JDK 21.0.1) or the Javadoc.

## Throwing members

| File | Member | Trigger | Java at the same state | Reached by | Remedy |
| ---- | ------ | ------- | ---------------------- | ---------- | ------ |
| `src/java/util/Random.ts` | `setSeed` (also run by the constructor) | a `number` seed that is not a safe integer | cannot hold it: the seed is a `long`, `randomSeed` an `Integer` | `randomSeed` set with `setProperty`, read by `layered`, `force`, `random`, `sporeOverlap` and `sporeCompaction` (port run: 1.5, 2^60 and NaN throw in all five) | set an integer |
| `src/java/util/Random.ts` | `nextInt` | a `bound` that is not an integer in `1..2^31-1` | `bound <= 0`: `IllegalArgumentException` "bound must be positive" (oracle run); cannot hold the rest | grandom only (next table) | ask for a range that is not empty |
| `src/java/util/PriorityQueue.ts` | `constructor` | `initialCapacity < 1` | `IllegalArgumentException` (Javadoc) | no input: the callers (`BoxLayoutProviderGrouping`, `CoffmanGrahamLayerer` twice, `StressMajorization`) pass no capacity | omit the argument or pass at least 1 |
| `src/java/lang/JavaMath.ts` | `round` | a rounded value outside the safe-integer range | returns the `long`, saturated (Javadoc) | no input by default. `integerifyPorts` rounds only non-integers, which lie below 2^52. `getDebugSVG` (both `CNode`s) has no caller in a layout, only `drawHitboxes`. `transformEdge` rounds inside a `devAssert`: with assertions enabled (off by default, not exported), a port offset above 2^53 reaches it | keep coordinates below 2^53 |
| `src/java/lang/StackDepth.ts` | `checkStackDepth` | more than 100,000 activations | `StackOverflowError`, at the JVM's own, lower limit | a deep graph (port run: a 100,002-node chain, `vertiflex`, through `layout(json)`) | shorten the longest path, nest fewer levels |
| `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts` | `getLine` | an offset that is not an integer in `0..text.length` | `IndexOutOfBoundsException`, Guava's `checkPositionIndex` (oracle run; the planning guess was `StringIndexOutOfBoundsException`, which Java gives only at the end of a text that ends in `\r`, where the port returns the line) | no input: `nodeModelLineSource` is the one caller; its `startLine`/`endLine` get token offsets of the same text (`TokenCursor`, `GRandomParser`, `GRandomParserElements`, `GraphvizDotRecognizer`, read) | pass an offset of the same text |
| `src/alg/common/networksimplex/NNodeChangeAwareArrayList.ts` | `#checkElementIndex` (`get`, `set`, `removeAt`) | an index outside `0..size()-1` | `IndexOutOfBoundsException` (Javadoc of `ArrayList`) | no input: the one user is `NNode`; no caller of the index methods outside the test | compare with `size()` first |
| `src/alg/common/networksimplex/NNodeChangeAwareArrayList.ts` | `#checkPositionIndex` (`addAt`, `addAllAt`) | an index outside `0..size()` | `IndexOutOfBoundsException` (Javadoc of `ArrayList`) | no input, as above | compare with `size()` first |

## Reaching callers

Each has an `@throws RangeError` line of its own.

| Caller | Error | Input |
| ------ | ----- | ----- |
| `GraphConfigurator.configureGraphProperties`, `ForceLayoutProvider.setOptions`, `RandomLayoutProvider.layout`, `ElkGraphImporter.createRandom` (spore) | `setSeed` | `setProperty(CoreOptions.RANDOM_SEED, 1.5)` |
| `RandomGraphGenerator.randomGeneratorFromConfig` | `setSeed` | only `Configuration.setSeed`: the parser reads an `Integer` (`seed = 99999999999999999999` is a syntax error on both sides) |
| `RandomGraphGenerator.randomInt`, `.generate` | `nextInt` | any row below |
| `determineOutgoingEdgesCount` | `nextInt(0)` | `graphs`, `nodes = 0`, `edges total = 1` |
| `connectBipartite` | `nextInt(0)` | `bipartite graphs`, `nodes = 1`, `edges total = 1`; a bipartite compound node of one node with an edge (options API) |
| `randomPortSide` | `nextInt(0)` | a side constraint with the four `outgoing` sides 0 |
| `createCompoundNodes`, `createHierarchy` | `nextInt(0)` | `ENABLE_HIERARCHY` (options API only) and `HIERARCHY_NODES_FACTOR * n < 1`: knowvah/elk#64 |
| `IGraphLayoutEngine.layout`, `RecursiveGraphLayoutEngine.layout` | `setSeed`, stack | the seed above; a deep graph |
| `layout()` | stack | a deep graph. No seed: the JSON importer drops a value that is not a Java `int` |

The callers of `checkStackDepth` (48 files) are not listed and get no line of their own: its JSDoc and the layout entry
points document the error for all of them. The other `nextInt` callers pass a constant bound or the length of a list that
is not empty (`GreedyCycleBreaker`, `HyperEdgeCycleDetector`, `SplineEdgeRouterRanking`, `Collections.shuffle`,
`RandomLayoutProvider`, `JsonExporter`, `GraphIdentifierGenerator`, `BlindTextGenerator`).

## `RangeError`s V8 raises itself

| Message | Input | JVM |
| ------- | ----- | --- |
| `Maximum call stack size exceeded` | a recursion the port keeps: `layout(json)` on 2,000 nested nodes (500 complete) | `StackOverflowError`, at its own limit |
| `Invalid typed array length: -2147483648` | `normalize` (`NetworkSimplexNormalize.ts`): `NETWORK_SIMPLEX` node placement with a port at `y = 1e16` | `NegativeArraySizeException: -2147483648` (oracle run): a departure from rule 6.7, filed as #255 |
