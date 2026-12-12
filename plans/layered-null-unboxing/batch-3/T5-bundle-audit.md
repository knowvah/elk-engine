<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: audit of the other in-scope bundles

**Context.** [D10](../decisions.md#d10). List the sites; fix none (#205, out of scope). Java from the oracle worktree.

Sizes at planning (files, boxed declarations, `getProperty(…)!`, collection types with a boxed element):

| Bundle | Files | Decl. | `!` | Coll. | Bundle | Files | Decl. | `!` | Coll. |
| ------ | ----- | ----- | --- | ----- | ------ | ----- | ----- | --- | ----- |
| `core` | 112 | 16 | 4 | 18 | `alg.force` | 17 | 2 | 0 | 0 |
| `graph` | 40 | 1 | 0 | 0 | `alg.disco` | 13 | 1 | 1 | 1 |
| `graph.json` | 6 | 0 | 0 | 2 | `alg.rectpacking` | 38 | 0 | 0 | 4 |
| `graph.text` | 17 | 0 | 0 | 0 | `alg.spore` | 18 | 0 | 0 | 0 |
| `graph.json.text` | 14 | 0 | 0 | 0 | `alg.topdownpacking` | 9 | 0 | 0 | 0 |
| `core.debug.grandom` | 8 | 1 | 0 | 4 | `alg.vertiflex` | 16 | 0 | 0 | 2 |
| `alg.common` | 82 | 1 | 0 | 39 | `alg.graphviz.dot` | 17 | 3 | 0 | 0 |
| `alg.mrtree` | 38 | 3 | 10 | 19 | `alg.radial` | 35 | 7 | 0 | 0 |

## Steps

1. **Null-default properties.** A script under `$TMPDIR` that evaluates `getDefault()` of every `IProperty` of each bundle's options and
   internal-properties classes. Keep those with a null default and a Java type `Integer`, `Double`, `Boolean`, `Float` or `Long`. Read each use
   in `src/<bundle>` against the Java.
2. **Boxed declarations:** `grep -rnE "\b(Double|Integer|Boolean|Float|Long)\s+\w+\s*(;|=)"` over the bundle's `.java` and `.xtend`.
3. **`getProperty(…)!`:** `ast-grep run -l ts -p '$A.getProperty($P)!' src/<bundle>`, non-test.
4. Class each hit with the old audit's classes (`plans/forster-null-barycenter/unboxing-audit.md` § Classes). A guard that is only
   `hasProperty` is not a proof for a property a graph text can name. Write `unboxing-audit-bundles.md`: raw counts, then one row per hit.
5. Probe on the oracle every `diverges` row that a graph text can reach, up to 12. Mark the rest "not probed".
6. Search open issues per file, then file **one** issue: labels `follow-up`, `cause:translation-gap`; title like "audit: java null
   unboxing outside alg.layered". It lists every `diverges` row with both lines, the evidence, the tests that would block a wrap if
   known, and what was not searched: `Map.get`/`List.get` and boxed method results in all bundles, `alg.layered` included, with the search
   and its counts. No `diverges` row: file it for the unsearched part only.

## Acceptance

- Given the three searches, then each hit has a row with a class and a cited reason.
- Given the issue, then it carries one `cause:` label and every `diverges` row, and links this audit.

**Quality bar.** The counts of steps 2 and 3 equal the table, or the journal says why not. **Observability:** N/A, no new observable
operations. **Rollback:** N/A, no code.
