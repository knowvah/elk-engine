<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: verify the throw sites and their reach

## Context

The ruling on #193 keeps `RangeError` and asks for documentation of every API that may throw it. Scope:
[D1](../decisions.md#d1); evidence: [D4](../decisions.md#d4), [D5](../decisions.md#d5). Paths are relative to
`packages/elk-engine/`.

## Task

1. List the sites: `ast-grep run -p 'throw new RangeError($$$)' --lang ts src`, without `*.test.ts`. Expect 8
   statements in 6 files. Another count is a fact to act on.
2. For each row below, confirm or correct the three "planning" columns by reading the code and the pinned Java
   (`git -C ~/git/knowvah/elk show 8bca22f4:<path>`) or the JDK Javadoc.

   | File, member | Java at the same state (planning) | Reached from input (planning) |
   | ------------ | --------------------------------- | ----------------------------- |
   | `Random.ts` `setSeed` (and the constructor) | cannot hold it: the seed is a `long`, the option an `Integer` | yes: a fractional or unsafe `randomSeed` set with `setProperty` |
   | `Random.ts` `nextInt` | `<= 0`: `IllegalArgumentException("bound must be positive")`; fraction, `>= 2^31`: cannot hold it | yes: grandom (D5). Layout callers pass the length of a list that is not empty |
   | `PriorityQueue.ts` constructor | `IllegalArgumentException` (Javadoc) | no: the four callers pass no capacity |
   | `JavaMath.ts` `round` | returns the `long`, saturated | no in `integerifyPorts` (a non-integer is below 2^52); check `getDebugSVG` and the `devAssert` in `transformEdge` |
   | `StackDepth.ts` `checkStackDepth` | `StackOverflowError`, at the JVM's own limit | yes: more than 100,000 activations |
   | `InternalNodeModelUtils.ts` `getLine` | `StringIndexOutOfBoundsException` or a wrong line; read it | no: token offsets lie inside the text; check every `startLine`/`endLine` caller |
   | `NNodeChangeAwareArrayList.ts` `#checkElementIndex` (`get`, `set`, `removeAt`) | `IndexOutOfBoundsException` | no caller found; confirm with LSP references |
   | `NNodeChangeAwareArrayList.ts` `#checkPositionIndex` (`addAt`, `addAllAt`) | `IndexOutOfBoundsException` | no caller found; confirm with LSP references |

3. Settle the **reaching callers**: every member that passes an input-controlled value on. Planning has
   `RandomGraphGenerator.randomInt` and `.generate`, `randomPortSide`, `connectBipartite`,
   `RandomGraphGenerator.randomGeneratorFromConfig` (check whether a parsed seed can be unsafe), and the public
   `IGraphLayoutEngine.layout`, `RecursiveGraphLayoutEngine.layout` and `layout()`.
4. Run the five inputs of D5 on the port, and the three `.elkr` ones on the oracle in scratch:
   `packages/elk-engine/tools/oracle/run.sh --cases <cases.jsonl> <outDir>` with lines
   `{"id":"…","input":"<abs path>.elkr","mode":"generate"}`, all under `$TMPDIR`. Expect
   `IllegalArgumentException`, "bound must be positive". Otherwise: stop 6.
5. Probe D6's satisfiable case on the port (options API: bipartite, 10 nodes, `HIERARCHY_CHANCE` 1, seeds 1 to 40). If
   it throws, confirm on the oracle and follow R2. If not, journal that.
6. Check the JSON path again: does any `randomSeed` given to `layout(json)` reach `Random.setSeed` unsafe?

## Write-set

`plans/range-error-docs/sites.md` (new: the settled table, plus the caller list), the journal.

## Read-set

The six files above; `src/core/debug/grandom/generators/RandomGraphGenerator*.ts`; `src/layout.ts`;
`src/alg/layered/GraphConfigurator.ts`, `src/alg/force/ForceLayoutProvider.ts`,
`src/core/util/RandomLayoutProvider.ts`, `src/alg/spore/ElkGraphImporter.ts` (the seed readers).

## Interface contract

Output, consumed by T2 and T3, one row per member in `sites.md`: `file` (basename), `member` (as declared, with `#`),
`trigger`, `javaState`, `reachedBy` (callers, or "no input"), `remedy`.

## Acceptance criteria

- Given the base tree, when T1 ends, then `sites.md` has one row for each member that throws, each with the Java source
  or Javadoc it rests on.
- Given the three `.elkr` inputs, when the oracle runs them, then the journal holds its exception class and message.
- Given a claim "no input", when it is written, then the row names the callers that were read.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: plan files only.
