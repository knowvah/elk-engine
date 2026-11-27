<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: group B, alg.common and the other non-layered algorithms

**Owner:** subagent. **Budget:** 75 min. **Decisions:** [D2](../decisions.md#d2), [D3](../decisions.md#d3),
[D4](../decisions.md#d4). **Rules:** [common.md](common.md) (part of this prompt).

## Input

`$TMPDIR/i122/B.tsv` (absolute path given by the orchestrator) and `java-to-ts.tsv`.

## Write-set

- Tables: `sites/alg.common.md`, `sites/alg.mrtree.md`, `sites/alg.radial.md`, `sites/alg.force.md`, `sites/alg.disco.md`, `sites/alg.rectpacking.md`, `sites/alg.spore.md`, `sites/alg.topdownpacking.md`, `sites/alg.vertiflex.md`, `sites/alg.graphviz.dot.md`, `sites/alg.graphviz.layouter.md`
- Source: `src/alg/{common,mrtree,radial,force,disco,rectpacking,spore,topdownpacking,vertiflex,graphviz}/**`, the files that hold a converted row and their colocated `*.test.ts`

## Group notes

- About 534 rows: `alg.common` 222, `alg.mrtree` 103, `alg.vertiflex` 57, `alg.rectpacking` 48, `alg.disco` 26,
  `alg.radial` 20, `alg.topdownpacking` 20, `alg.force` 17, `alg.graphviz.dot` 12 (+ `src-gen` `DotPackage` 16 and
  its ANTLR parser and lexer, one `no port site` row each), `alg.graphviz.layouter` 8, `alg.spore` 1.
- `alg.common` already has 138 `Int32` calls (polyomino and compaction code): expect many `already Int32` rows.
  `SuccessorLineByLine.java` and the polyomino grid code do coordinate arithmetic on `int` cells; a grid coordinate
  bounded by an array dimension is `kept`, an offset that can come from a graph's size is not.
- `DotExporter.java:510` (`fontSize *= FONT_SIZE_MULT`, `int *= double`) is a `d2i` row; check whether
  `DotExporter.ts` or `DotExporterEdgeLabels.ts` already truncates.
- `alg.disco`, `alg.force` and `alg.mrtree` have `int` levels, depths and weights; a depth bounded by the node count
  of one graph is `kept`, a weight sum is not.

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
