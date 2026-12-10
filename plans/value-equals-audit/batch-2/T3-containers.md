<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: item 2, `Set` and `Map` receivers against the AD-10 inventories

**Owner:** subagent `t3-containers` (read-only apart from its file). **Budget:** 45 min.

## Context

#121 item 2: every receiver whose key or element type has a value `equals` must be a `JavaHashMap`/`JavaHashSet` with a
strategy (or an `equals`-based lookup), or must be proven to hold identical objects only. The AD-10 inventories in
`docs/translation-rules-collections.md` §§ 2.1-2.2 decided each iterated container's hashing; this table checks them
once against the typed list.

Planning found these value-typed key kinds among the `map-key` calls (counts are calls, not containers):

| Key type | Calls |
| -------- | ----- |
| `Set<PortSide>` (`ComponentGroup`, § 6.1, one multimap) | 178 |
| `IProperty` | 38 |
| `KVector` | 23 |
| `Object` | 18 |
| `TEdge` | 5 |
| `LayoutAlgorithmData` | 2 |
| `Pair` | 2 |
| type variables | rest |

The `set` calls are on `IProperty`, `TTriangle`, `TEdge`, `KVector`, `HyperEdgeSegment` and `Pair` elements.

Spot checks found these handled: `MapPropertyHolder` (`IProperty` by id), spore `ElkGraphImporter`/`MinSTPhase`
(`KVECTOR_STRATEGY`), `DotImporter` (`Pair`, `hashable()`). `HierarchicalPortConstraintProcessor`'s
`Map<Object, LNode>` is keyed by `ORIGIN` graph elements, so it is `same`.

**Verify first:** `GraphValidator.algorithmSpecificValidators` (`core/.../validation/GraphValidator.java:43`, inventory
V5) is a Java `HashMap` keyed by `LayoutAlgorithmData`, with `equals`/`hashCode` by id. Its `values()` order builds
`getIssues()` (`:154`). The port keys a plain `Map` by identity (`src/core/validation/GraphValidator.ts:36`) and
iterates in insertion order (`:147`).

## Read-set

- `$TMPDIR/v121/java-eq.tsv` (`set`, `map-key`, `map-value` kinds), `$TMPDIR/v121/ts-typed.tsv` (`.has`/`.get`/
  `.set`/`.add`/`.delete`, `new Set`, `new Map`)
- `docs/translation-rules-collections.md` §§ 2.1-2.3, `docs/translation-rules.md` § 6.1
- `src/java/util/{HashStrategy,JavaHashMap,JavaHashSet}.ts` (strategy names only), and the cited Java and TS files

## Write-set

- `plans/value-equals-audit/audit/2-containers.md` only

## Steps

1. Group the calls by container: declaration `file:line`, resolving locals passed between methods by reading the code.
   Resolve `Object`/type-variable keys to their instantiation.
2. Write one table with these columns, ids `C1…`:
   `# | Java decl file:line | TS decl file:line | key/element type | Java kind | AD-10 id | port container | calls |
   verdict | reason`.
   - Iterated value-hashed containers that the port keeps as a plain `Map`: `differs` if the iteration order or the
     collapsing of equal keys can reach an output; say which.
   - `Double`/`Float` keys: D2's `-0.0` rule.
3. A "same by type" paragraph: the count of containers per key kind with identity, enum, `String`, `Integer`, `Long` or
   `Class` keys, with the command that counts them. These need no row.
4. A closing count line per verdict, and the list of AD-10 rows (V1-V10, I1-I41) whose port choice this table confirmed
   or contradicted.

## Acceptance criteria

- Given the V5 container, when its row is read, then the verdict is backed by the Java iteration site and the TS
  iteration site, and a `differs` verdict names a graph whose two algorithms both have validators (or says why none
  exists, which makes it `unreachable-differs`).
- Given every `map-key`/`set` line of `java-eq.tsv` with a value key type, when traced, then it falls under exactly one
  container row.
- Given a `handled` row, when read, then it names the strategy and its `file:line`.

## Observability

N/A.

## Rollback

Reversible: prose under `plans/`.
