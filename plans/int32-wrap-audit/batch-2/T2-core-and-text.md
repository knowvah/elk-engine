<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: group A, core and the graph and text bundles

**Owner:** subagent. **Budget:** 60 min. **Decisions:** [D2](../decisions.md#d2), [D3](../decisions.md#d3),
[D4](../decisions.md#d4). **Rules:** [common.md](common.md) (part of this prompt).

## Input

`$TMPDIR/i122/A.tsv` (absolute path given by the orchestrator) and `java-to-ts.tsv`.

## Write-set

- Tables: `sites/core.md`, `sites/core.debug.grandom.md`, `sites/graph.md`, `sites/graph.json.md`, `sites/graph.text.md`, `sites/graph.json.text.md`
- Source: `src/core/**` (including `src/core/debug/grandom/`), `src/graph/**`, the files that hold a converted row and their colocated `*.test.ts`

## Group notes

- About 453 hand-written rows (`core` 234, `core.debug.grandom` 146, `graph` 53, `xtend-gen` 20) and 383 generated
  ones. The four ANTLR parsers and lexers (`Internal*Parser`, `Internal*Lexer`) are one `no port site` row per file.
  The EMF `src-gen` (`gRandom/impl/*Impl`, `DotPackage` is group B's) is matched to the port's plain classes.
- `xtend-gen` rows are the compiled form of hand-written Xtend (`JsonImporter`, the text formatters and
  converters); cite the `.xtend` line where the port's `@see` does.
- `long` rows: `BasicProgressMonitor.java:222,292,295` (timestamps below 2^53: `not int`, with the bound) and
  `ElkMath.java:107,109,708` (`already Int32`: the port uses `Int64`, `ElkMathCombinatorics.ts:79-93`,
  `ElkMathAggregates.ts:99-105`).
- `core.debug.grandom`'s `RandomGraphGenerator` mixes `Random` draws and counts; a draw's result range is a bound
  only if the Java bounds it (`nextInt(n)`), never by assumption.
- `KVector.hashCode`, `Pair.hashCode` and other `31 * h + x` forms must wrap; most already do. Check each.

## Acceptance criteria

- Given the group's TSV, when its rows are matched to the tables, then every row is in exactly one table row with
  one D2 verdict, and each table's header count equals its bundle's TSV count.
- Given a converted row, when its TS statement is read beside the Java, then the `Int32` nesting follows the Java's
  evaluation order and grouping, and only `int` subexpressions are wrapped.
- Given a converted function with a pure seam, when its new case is run against the bare form, then it fails with the
  JLS-predicted unwrapped value (red line recorded), and passes after the conversion.
- Given the hand-back, when `npm run typecheck` and `npx vitest run` over every touched directory run, then both are
  green and no existing case changed.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: each group lands as one commit (T6) that can be reverted alone.
