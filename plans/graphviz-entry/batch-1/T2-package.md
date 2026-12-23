<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the shared build and the packed-package test

Paths are under `packages/elk-engine/`. Decisions: D3, D6 ([decisions.md](../decisions.md)).

**Read first:** `package.json`, `tools/release/*`, `test/release/pack-contents.test.ts`; the row `layout/flat-basic/layouter-dot` of
`test/golden/refs/java/graphviz-layouter.json`; `tools/vectors/dot-export-scenarios/flat-basic.elkt`.

## Steps, tests first

1. **`pack-contents.ts`:** a pure function that takes the `exports` map and the tarball's file list and names every target that is
   missing. Unit cases go into `pack-contents.test.ts`. `REQUIRED_FILES`, `checkPackContents` and their cases stay as they are.
   `packAndCheck` reports its problems with the others.
2. **`consumer-graphviz.mjs`,** run in the clean project like `consumer-layout.mjs`. Arguments: the ELK JSON input, the fixture and the
   import order (`root-first` or `graphviz-first`). It imports both entries dynamically in that order and prints JSON with:
   - the rejection of `layout` before registration (name, message);
   - after registration through `/graphviz`: the request and command the runner got, and the laid-out graph;
   - with a runner that throws `boom`: name and message of the rejection, its cause's message, and `error instanceof GraphvizException`;
   - the sorted runtime export names of `/graphviz`.

   Registering a second provider on the same service replaces the first (`graphviz-layouter.md` § 2).
3. **`graphviz-smoke.ts`,** the pure half: flat-basic as ELK JSON, read by hand from the `.elkt` (nodes a 30×20, b 40.5×15.25, c 25×25,
   d 0×0; edges a→b, b→c, a→c, c→d, in that order), and a function from the ref row and the consumer's output to a list of problems.
   Expected:

   | What | Value |
   | ---- | ---- |
   | before registration | `UnsupportedConfigurationException`, `Layout algorithm 'org.eclipse.elk.graphviz.dot' not found for Root Node root` |
   | request, command | the row's `request` + `'\n'` (#249), `dot` |
   | graph and node positions and sizes | the row's `result`, at 1e-6 (AD-4), matched by id |
   | throwing runner | `GraphvizException`, `Graphviz error: boom`, cause `boom`, `instanceof` true |
   | exports | `GraphvizException`, `GraphvizMetaDataProvider` |

   Unit tests in `test/release/graphviz-smoke.test.ts`: a good output gives no problem, and each wrong field gives its own.
4. **`pack-smoke.ts`:** after the existing layout check, run the consumer once per import order. Remove `--entry` with `bundleArgs`,
   `repackageWithEntry`, `parseEntry` and their constants; an unknown argument still exits 2.
5. **Red run.** Set `exports` and the two-entry `build:js`, without `--splitting`. `npm run pack:smoke` must fail on the "not found"
   message. Journal the output; it is the control of the ruling's trap.
6. **Green.** Add `--splitting`; make `build` remove `dist` first (D3).

## Acceptance criteria

- Given the packed tarball in a clean project, when a runner is registered through `/graphviz` and the graph is laid out through the
  root, then positions equal the oracle row at 1e-6, in both import orders.
- Given a build without `--splitting`, when `pack:smoke` runs, then it exits 1 and names the failed check.
- Given an `exports` target missing from the tarball, when the contents are checked, then the target is named.
- Given a stray `dist/chunk-OLD.js`, when `npm run build` runs, then it is gone.
- Given the built `dist`, when `index.js` and every chunk it imports are searched for `src/alg/graphviz/` (esbuild writes a path comment
  per module), then there is no match. One-time check, journaled with the sizes.
- Given a scratch TypeScript consumer of the tarball, when it imports the three names from `/graphviz` and is checked with `nodenext` and
  with `bundler` resolution, then `tsc --noEmit` exits 0. One-time check, journaled.

**Interface output (T4):** file count, packed and unpacked size, and the size of each `dist/*.js`, in the journal.

**Checks:** `npx vitest run packages/elk-engine/test/release`, `npm run pack:smoke`, `npm run publish:check`, plus the per-task gates.

**Observability:** N/A; `pack:smoke` in CI is the signal. **Rollback:** Reversible until released.
