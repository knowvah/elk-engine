<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: item 3, `equals` overrides that call sites bypass

**Owner:** subagent `t4-overrides` (read-only apart from its file). **Budget:** 45 min.

## Context

#121 item 3 asks, for each in-scope Java class that declares `boolean equals(`, where the port compares instances with
`===` (or a membership call that uses it), and why that gives the same answer. #120 was one such site
(`LayoutMetaDataService.ts:140`, now `handled`). Planning found the 20 classes (paths relative to
`plugins/org.eclipse.elk.`):

| Bundle | Classes |
| ------ | ------- |
| `core` | `util/{Maybe,Pair,ExclusiveBounds,Triple,Quadruple}`, `util/internal/LayoutOptionProxy`, `math/{ElkRectangle,KVector,Spacing}`, `data/{LayoutCategoryData,LayoutOptionData,LayoutAlgorithmData}`, `validation/GraphIssue` |
| `graph` | `properties/Property` |
| `alg.common` | `{TEdge,Point,TTriangle}` |
| `alg.layered` | `compaction/recthull/Point`, `p4nodes/LinearSegmentsNodePlacer` (inner `LinearSegment`), `p5edges/orthogonal/HyperEdgeSegment` |

## Read-set

- `$TMPDIR/v121/ts-typed.tsv` (all patterns), `$TMPDIR/v121/java-eq.tsv` (`equals` and `list` kinds)
- each class's Java `equals`/`hashCode` and its port (`src/<package path>/<Class>.ts`)
- `plans/linkedlist-int32-cleanup/audit.md` §§ 2-4 (rows already decided; cite, do not redo)

## Write-set

- `plans/value-equals-audit/audit/3-overrides.md` only

## Steps

1. Per class, one short header with two lines:
   - Java `equals` semantics in one line (fields compared, `Double` or primitive `==`);
   - whether the port's class has `equals`/`hashCode`, and whether its body matches (field for field, `-0.0`/`NaN`
     handling).

   A mismatch inside a port `equals` body is a row of its own.
2. One table per class, with these columns, ids `O<class#>.<n>`:
   `# | TS file:line | pattern | operand types | Java file:line (the call the port came from) | verdict | reason`.
   - A site comparing an instance with `null`/`undefined`, or with a value it was just read from the same container
     slot, is `same`; group such sites in one row per file.
   - A class with no site: one row that cites the `ts-typed.tsv` filter that found none.
3. Cross-reference T2's `E` rows that point here (`Objects.equals` inside `equals` bodies).
4. A closing count line per verdict, per class.

## Acceptance criteria

- Given each of the 20 classes, when the file is read, then it has a header and at least one row.
- Given `LayoutMetaDataService.ts:140`, when its row is read, then the verdict is `handled`, citing `d08b115b`/#120.
- Given any `===` site on `KVector`, `Pair` or `LayoutAlgorithmData` operands, when its verdict is `same`, then the
  reason shows that both operands come from the same object graph (identity is what the Java relies on too), not that a
  value collision is "unlikely".

## Observability

N/A.

## Rollback

Reversible: prose under `plans/`.
