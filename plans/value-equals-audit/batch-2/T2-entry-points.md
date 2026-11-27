<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: item 1, equality through other entry points

**Owner:** subagent `t2-entry-points` (read-only apart from its file). **Budget:** 30 min.

## Context

#121 item 1 covers equality reached through calls #47's name set did not include: `stream().distinct()`,
`Collections.frequency`, `List.equals` through a property or `Objects.equals` on an `Object`-typed value, Guava
`Iterables.contains`/`indexOf`/`Sets.difference`/`Lists.newArrayList(…).removeAll`, `removeIf(x::equals)` and
`Arrays.asList(…).contains`. Planning counts: `Objects.equals` 51, `Objects.hash`/`hashCode` 10, `Sets.newHashSet` 42,
`Sets.newLinkedHashSet` 20, `Sets.intersection` 5, `ImmutableSet.of` 2, `Collections.disjoint` 2, `Collectors.toSet` 8,
`Stream.distinct` 4. Zero calls: `removeIf`, `frequency`, `Sets.difference`/`union`/`symmetricDifference`,
`Iterables.contains`/`indexOf`/`frequency`/`removeAll`/`elementsEqual`, and `::equals`.

## Read-set

- `$TMPDIR/v121/java-eq.tsv` (the `entry:*` kinds and `equals` rows on `Object`-typed receivers)
- each cited Java file in `~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.<bundle>/` and its port under `src/`
  (the class-per-file rule of `CLAUDE.md` maps names)
- `plans/linkedlist-int32-cleanup/audit.md` § 3 (table shape)

## Write-set

- `plans/value-equals-audit/audit/1-entry-points.md` only

## Steps

1. One table, columns `# | Java file:line | TS file:line | entry | element type | verdict | reason`, ids `E1…`.
   - A call inside one of the 20 classes' own `equals`/`hashCode` (for example `ElkRectangle.java:191-192`,
     `Point.java:89`, `TEdge.java:47-48`, `TTriangle.java:128-141`, `Triple`/`Quadruple`) gets a row whose reason
     points to item 3. The judgement of whether the port's `equals` body matches belongs to T4, so do not judge it here.
   - `Sets.newHashSet`/`Collectors.toSet` of identity or enum elements: `same` for membership. Note it when the
     result is iterated: the order is AD-10's concern, cite the inventory id if one exists, and do not decide it here.
2. One row per zero-call entry point, citing the enumeration.
3. A closing count line per verdict.

## Acceptance criteria

- Given `java-eq.tsv`, when its `entry:*` lines are counted, then each is a row or is inside a row that cites several
  lines (same call, several argument positions).
- Given an `Objects.equals(double, double)` row, when read, then its reason states the boxed `Double.equals` semantics
  (`NaN` equal, `-0.0` unequal) and points to item 3.
- Given any `differs` row, when read, then it names an input that separates Java from the port.

## Observability

N/A.

## Rollback

Reversible: prose under `plans/`.
