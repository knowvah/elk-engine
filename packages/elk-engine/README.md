<!-- SPDX-License-Identifier: EPL-2.0 -->

# elk-engine

A faithful TypeScript port of the [Eclipse Layout Kernel](https://www.eclipse.org/elk) (ELK), the
Java graph-layout library. No Java, no WASM: the layout algorithms are re-implemented in plain
TypeScript and verified against the Java implementation.

## Status

**1.0.** `@knowvah/elk-engine@1.0.0` is on npm (`npm install @knowvah/elk-engine`). All in-scope ELK
layout algorithms are ported and checked against ELK built from source;
[`docs/parity-report.md`](../../docs/parity-report.md) has the results, and differences still open are
tracked as issues. The root entry has 72 exports: the ElkGraph model, the engine, one options class
per algorithm, the ELK JSON adapter, and the async `layout`. They are frozen at 1.0.0
([`docs/architecture/public-api.md`](../../docs/architecture/public-api.md)); versions follow semver.
[A second entry](#public-contract) adds the Graphviz algorithms. See
[Getting started](https://elk-engine.knowvah.com/guide/getting-started), and
[`plans/roadmap.md`](../../plans/roadmap.md) for what comes next.

## Goals

- **Faithful port**: the Java at the pinned ELK commit is the spec; every branch is ported.
- **Oracle-verified**: outputs are compared with ELK built from source (structure exact,
  coordinates within 1e-6).
- **Browser-safe**: `src/` uses no Node built-ins.
- **Zero runtime dependencies.**

## Public contract

The public API of the root entry is the export surface accepted in
[#90](https://github.com/knowvah/elk-engine/issues/90) and listed in
[`docs/architecture/public-api.md`](../../docs/architecture/public-api.md), 72 exports: the ElkGraph
object model and the `ElkGraphUtil` factories, the layout engine, each algorithm's metadata provider
and options class, the value types of the core options, the ELK JSON adapter, and the async `layout`
function. ELK JSON is an I/O adapter, not the core model. The surface is frozen at 1.0.0 and versions
follow semver: removing an export is a major version.

A second entry, `@knowvah/elk-engine/graphviz`, has three exports: `GraphvizMetaDataProvider`,
`GraphvizException` and the type `GraphvizRunner`. It adds ELK's five Graphviz algorithms, which run
Graphviz through a function that you supply; see
[its reference](https://elk-engine.knowvah.com/reference/graphviz/). Its types need the TypeScript
option `moduleResolution` set to `node16`, `nodenext` or `bundler`; `node10` cannot see the entry.

Import the package by name. The two entries share a file, `dist/chunk-<hash>.js`, so `dist/index.js`
does not work alone: if you copy it out of the package, copy the chunk too.

## Development

The library requires Node 22 or newer; the docs scripts require Node 24.2 or newer (Node 26 is
used in CI).

| Command             | Purpose                                 |
| ------------------- | --------------------------------------- |
| `npm ci`            | Install dependencies                    |
| `npm run typecheck` | Type-check with the native TypeScript 7 |
| `npm test`          | Run the vitest suite                    |
| `npm run coverage`  | Run the suite with coverage thresholds  |
| `npm run build`     | Build the package                       |

## External directories

Scripts and tests locate sibling checkouts through environment variables. Library code under
`src/` never reads them.

| Variable         | Default                        | Content                                   |
| ---------------- | ------------------------------ | ----------------------------------------- |
| `ELK_SOURCE_DIR` | `../elk`                       | Eclipse ELK checkout at the pinned commit |
| `ELK_ORACLE_DIR` | `../elk-oracle`                | Oracle worktree built from ELK source     |
| `ELK_MODELS_DIR` | `../../eclipse-elk/elk-models` | elk-models checkout at the pinned commit  |

Defaults are relative to the repository root.

## Documentation

- [`CLAUDE.md`](../../CLAUDE.md): conventions for agents and contributors
- [`docs/architecture/overview.md`](../../docs/architecture/overview.md)
- [`docs/conformance.md`](../../docs/conformance.md)
- [`docs/translation-rules.md`](../../docs/translation-rules.md)
- [`plans/roadmap.md`](../../plans/roadmap.md)

## Documentation site

The site is published at <https://elk-engine.knowvah.com>.

Two pages document the export surface ([`docs/architecture/public-api.md`](../../docs/architecture/public-api.md)):
[Getting started](https://elk-engine.knowvah.com/guide/getting-started), whose examples CI runs against the oracle, and
the generated [API reference](https://elk-engine.knowvah.com/reference/).

| Command                | Purpose                                                                 |
| ---------------------- | ----------------------------------------------------------------------- |
| `npm run docs:dev`     | Copy brand assets, goldens and reports, then start the dev server       |
| `npm run docs:build`   | Same copy steps, then a production build in `docs-site/.vitepress/dist` |
| `npm run docs:preview` | Serve the last production build locally                                 |

The docs scripts need Node 24.2 or newer because they use `import.meta.main` (CI and volta use
Node 26). The site's brand theme, `@knowvah/theme`, installs from GitHub Packages through the
`@knowvah` scope mapping in `.npmrc`; locally, authentication comes from `~/.npmrc` and needs a
token with `read:packages`. Localization and maintenance are described in
[`docs-site/.vitepress/README.md`](../../docs-site/.vitepress/README.md).

The site is served in English and 23 other languages: Čeština, Dansk, Deutsch, Español, Eesti,
Suomi, Français, Magyar, Íslenska, Italiano, 日本語, 한국어, Nederlands, Norsk, Polski,
Português (Brasil), Română, Русский, Slovenčina, Svenska, Türkçe, 简体中文 and 繁體中文. The
reference pages (translation rules, port map, inventory, roadmap, parity) stay English.

## License

[EPL-2.0](LICENSE), the same license as upstream ELK. See [NOTICE.md](NOTICE.md) for attribution
and the pinned upstream commits.
