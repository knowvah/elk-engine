<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the entry module, its table and its tests

Paths are under `packages/elk-engine/` unless rooted. Decisions: D1, D2, D4, D5, D8 ([decisions.md](../decisions.md)).

**Read first:** `src/index.ts` (head), `src/index.test.ts` (the table reader and its checks), `src/layout.test.ts` (head),
`src/alg/graphviz/layouter/GraphvizLayoutProvider.test.ts` (the last two `describe` blocks), `docs/architecture/graphviz-layouter.md` §§ 1-4.

## Steps, tests first

1. **Table.** In `docs/architecture/public-api.md` add `## The Graphviz entry` with the ruling, the import path and the table
   `Kind | Export | Module | Java class | Why` (kind first, D4). Rows, in this order:

   | Kind | Export | Module | Java class |
   | ---- | ---- | ---- | ---- |
   | value | `GraphvizMetaDataProvider` | `src/alg/graphviz/layouter/GraphvizMetaDataProvider.ts` | the `@see` path in that file (`src-gen`) |
   | value | `GraphvizException` | `src/alg/graphviz/layouter/GraphvizException.ts` | the `@see` path in that file |
   | type | `GraphvizRunner` | `src/alg/graphviz/layouter/GraphvizRunner.ts` | none (port-local, AD-17 point 2) |

2. **`src/graphviz.test.ts`,** red at first:
   - the runtime exports are the value rows; the export statements equal the rows in order, kind and module; there is no other export;
   - every row's module exists, and each ported row's Java class is in that module's `@see`;
   - `import('@knowvah/elk-engine/graphviz')` resolves to `src/graphviz.ts`, and `@knowvah/elk-engine` still resolves to the index;
   - `layout(json)` from `./layout.js` works with a runner registered beforehand through `./graphviz.js`: positions of the recorded row
     `layout/flat-basic/layouter-dot` at 1e-6 (this path is untested today, `graphviz-layouter.md` § 2). Unload the
     `LayoutMetaDataService` before and after, as the layouter tests do.
3. **`src/graphviz.ts`** per D2. The module comment (`@module graphviz`) is the page a user reads; write it for someone who does not
   know this repository. It holds:
   - what the entry is for, and that nothing registers Graphviz by default;
   - an example: a runner, the registration, then `layout` from the root;
   - a heading with the error text `Layout algorithm 'org.eclipse.elk.graphviz.dot' not found`, its cause and the fix, including that
     `LayoutMetaDataService.unload()` drops the registration and that a compound node needs the algorithm set too;
   - that the runner is synchronous and must answer as `dot -q -y -K<command>` does.

   State only what `graphviz-layouter.md` §§ 1-4 or the code supports. Do not present the dot-engine adapter as available (#254).
4. **Resolution.** `tsconfig.json` `paths` and `vitest.config.ts` `alias` map `@knowvah/elk-engine/graphviz` to `src/graphviz.ts`. In
   `alias` put the subpath before the package name: a string alias also matches `<name>/…`, and the first match wins.
5. **Fitness tests.** Add `src/graphviz.ts` to `COMPOSITION_ROOTS` in `module-boundaries.fitness.test.ts`, with a new case beside the
   one for `src/layout.ts`. In `graphviz-unreachable.fitness.test.ts` correct the comments that say nothing is exported. Leave every
   existing assertion and title.
6. **TSDoc.** `GraphvizRunner.ts`: replace the sentence that waits on #247 (D5), and reword what only makes sense inside this repository,
   since the text is now public. `src/layout.ts`: "every ported algorithm is registered" excludes Graphviz's, which need a runner; name
   the entry.

## Acceptance criteria

- Given the table and `src/graphviz.ts`, when a row or an export is added to only one, then `src/graphviz.test.ts` fails (check once by
  hand, and journal it).
- Given the new section, when `src/index.test.ts` runs, then it passes unchanged and still reads 72 rows.
- Given a provider registered from the entry, when `layout(json)` runs, then node a is at (42.24988, 11.99992) within 1e-6.
- Given no registration, when `layout(json)` names `org.eclipse.elk.graphviz.dot`, then the landed rejection test still passes.

**Interface output (T2, T3):** `src/graphviz.ts` with the three names; the module comment.

**Checks:** `npx vitest run packages/elk-engine/src/graphviz.test.ts packages/elk-engine/src/index.test.ts packages/elk-engine/src/layout.test.ts packages/elk-engine/src/alg/graphviz/layouter packages/elk-engine/test/architecture`,
plus the per-task gates.

**Observability:** N/A, no new observable operation. **Rollback:** Reversible.
