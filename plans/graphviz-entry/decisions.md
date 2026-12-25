<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: graphviz-entry (issue #247)

- **D1. The ruling (maintainer, 2026-12-18, on #247) is the scope.** Subpath entry `@knowvah/elk-engine/graphviz`; exports
  `GraphvizMetaDataProvider` (value), `GraphvizException` (value), `GraphvizRunner` (type); the root's 72 exports stay; the "not found"
  text lives in the API reference of the entry; no docs-site page; the entry does not wait for #254; it is tested against the built
  package.
- **D2. The entry is `src/graphviz.ts`,** a composition root beside `src/index.ts` and `src/layout.ts`. It has the module comment that
  the API reference shows, `import './core/options/CoreOptions.js'` first (as the index has, for the cycle with
  `TopdownSizeApproximator`), and one named re-export per symbol. It keeps the names of the three symbols and adds nothing.
- **D3. One esbuild run builds both entries:**
  `esbuild src/index.ts src/graphviz.ts --bundle --format=esm --sourcemap --splitting --outdir=dist`. `build` removes `dist` first,
  because chunk names carry a content hash and a stale chunk would ship. `exports` gains `./graphviz` with `types` and `default`.
- **D4. The second surface has its own table in `public-api.md`,** in a section `## The Graphviz entry`, with the columns
  `Kind | Export | Module | Java class | Why`. **Kind comes first on purpose:** `proposalRows()` in `src/index.test.ts` reads every
  table line of the file whose first cell is a code-quoted name and whose second is a kind, so a name-first table would enter the root's
  72. `src/graphviz.test.ts` reads the new table.
- **D5. `GraphvizRunner` keeps `command: string`.** Its TSDoc left a union of the five names open until #247. The ruling exports the
  type as it is.
- **D6. The built-package test is part of `pack:smoke`,** which CI runs. A consumer script in the clean project registers through
  `/graphviz` and lays out through the root. It replays the recorded row `layout/flat-basic/layouter-dot` of `graphviz-layouter.json`
  (request byte for byte plus the `'\n'` of #249, positions at 1e-6), then checks a throwing runner, in both import orders. The unused
  `--entry` mode goes: it rewrites the old one-file build line, and its only input was deleted on 2026-11-23.
- **D7. A second typedoc run writes the entry's reference** into `docs-site/reference/graphviz/`, after the run for the root.
- **D8. No registration helper.** Section 2 of `graphviz-layouter.md` raises one in a review comment. The ruling names three exports.

## Auto-confirmed (unattended)

D2 to D8, at planning, 2026-12-22. D1 is the maintainer's own.

| Decision | Chosen | Rejected | Evidence |
| ---- | ---- | ---- | ---- |
| D2 | `src/graphviz.ts` | An `index.ts` in `src/alg/graphviz/layouter/` | The declaration build mirrors `src/`, so a root file gives `dist/graphviz.d.ts` beside `dist/graphviz.js`. An entry imports `core` first, which a bundle file may not. |
| D3 | `--splitting` | Two bundles | Prototype at planning, in both import orders: with splitting a runner registered through `/graphviz` serves `layout` from the root, and `e instanceof GraphvizException` is true. With two bundles the same script fails with "Layout algorithm … not found". |
| D3 | Remove `dist` in `build` | Remove it in `build:js` | `build:js` alone would delete the declarations of an earlier `build:types`. |
| D4 | A kind-first table in the same file | A second document | One place answers "what is public"; the column order keeps the frozen test untouched. |
| D5 | `string` | A union of the five names | Narrowing later leaves every runner valid; widening a union breaks runners that declare it. knowvah/dot-engine's `EngineName` accepts any string, so the adapter sketched in #254 type-checks as it is. |
| D6 | Extend `pack:smoke` | A vitest test over a scratch bundle | The ruling asks for the built package. Only an installed tarball exercises `exports`. |
| D6 | Derive the required `dist` files from `exports` | Extend `REQUIRED_FILES` | The derived check cannot drift from `exports`, and the frozen list in `pack-contents.test.ts` stays. |
| D7 | Two typedoc runs | Two `entryPoints` in one run | Tried at planning: one run moves every page from `/reference/classes/…` to `/reference/index/classes/…` and breaks published URLs. With two runs the existing pages are byte-identical; warnings are 200 and 5, no error. |

## Irreversible change, acknowledged

The next release freezes this surface: an export can be added later, but removing one is a major version. The maintainer decided it in
the ruling on #247 (option 1, names listed). The commit can be reverted until the branch is merged and released.

## Known consequence

`dist/index.js` (3.8 MB) becomes `dist/index.js` (3.3 MB) plus a shared chunk (0.6 MB); `dist/graphviz.js` is 0.4 MB. Imports by package
name and CDN URLs that serve the whole package keep working. A consumer that copies `dist/index.js` alone must copy the chunk too; the
commit body and `PUBLISHING.md` say so.

## Operational readiness

- **Observability:** no SLI, trace or dashboard; it is a library entry. The signal is `pack:smoke` in CI.
- **Rollback:** Reversible until released; after that see "Irreversible change".
- **Scale:** build and pack stay within seconds. The root's download size does not grow.
- **Failure modes:** (1) the entries stop sharing modules: `pack:smoke` fails with "not found" or a false `instanceof`. (2) A stale chunk
  ships: prevented by the clean build. (3) A user registers nothing: the reference page explains the error.
- **Compatibility:** additive, a minor release.
