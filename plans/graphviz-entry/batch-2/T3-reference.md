<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the API reference of the entry

Decision: D7 ([decisions.md](../decisions.md)). `packages/elk-engine/tools/typedoc/` holds the toolchain.

## Steps

1. Run `npm run docs:api` before the change and keep the list of files in `docs-site/reference/` (76 at planning).
2. `typedoc.graphviz.json`: extends `typedoc.json`; `entryPoints` is `../../src/graphviz.ts`, `out` is
   `../../../../docs-site/reference/graphviz`, `name` is `@knowvah/elk-engine/graphviz`, `readme` is `none`, `mergeReadme` is off.
3. Root `docs:api` runs it after the first run. The order matters: the first run cleans `reference/`.
4. `reference-index.md`: one sentence that links `/reference/graphviz/`. It is the only way to the page, since the site's sidebar has one
   entry for the whole reference; `docs:linkcheck` then follows it.
5. `tools/typedoc/README.md`: the second config, and the warning counts of both runs.
6. Read the built page `docs-site/.vitepress/dist/reference/graphviz/index.html`: heading ids, the code block, every link. If the module
   comment needs a change, edit `src/graphviz.ts`.

## Acceptance criteria

- Given the new run, when the two file lists are compared, then every earlier file is still there, and the only new ones are under
  `reference/graphviz/`.
- Given the built site, when `docs:linkcheck` runs, then it exits 0 and scans `/reference/graphviz/`.
- Given the page, when a reader searches the site for "Layout algorithm not found", then the cause and the fix are on it.
- Given both runs, then typedoc reports 0 errors; the first still reports 200 warnings, or the difference is explained in the journal.

**Checks:** `npm run docs:build && npm run docs:linkcheck`, plus the per-task gates.

**Observability:** N/A. **Rollback:** Reversible.
