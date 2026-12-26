<!-- SPDX-License-Identifier: EPL-2.0 -->

# elk-graphviz

Runs the five Graphviz algorithms of `@knowvah/elk-engine` (`graphviz.dot`, `neato`, `fdp`, `twopi`, `circo`) on
[`@knowvah/dot-engine`](https://github.com/knowvah/dot-engine), without a Graphviz program. The package is private: it is not
published.

`src/index.ts` exports `dotEngineRunner`, a `GraphvizRunner`. Give it to the layouter where a program would run `dot`; the
example is in `packages/elk-engine/src/graphviz.ts`.

`npm test -w @knowvah/elk-graphviz` compares dot-engine's answers with those that Graphviz 16.1.2 gave to the requests of ELK.
The bar and the known failures are in [docs/conformance.md](../../docs/conformance.md#graphviz-end-to-end).

To move to another dot-engine version:

1. Change the tarball URL in `package.json` and run `npm install`.
2. Run the suite. A known failure that passes now fails the suite: remove it from `test/helpers/known-failures.ts`.
3. Update the version and the counts in `docs/conformance.md`.
