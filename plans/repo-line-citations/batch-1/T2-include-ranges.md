<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: include ranges outside fences

**Context.** [D4](../decisions.md#d4). `681df9d6` added a row to `docs/architecture/overview.md` and did not move the
ranges of `docs-site/guide/architecture.md`; `{62,70}` and `{85,}` start on closing fences, which swallows "Key flows" into
a code block. `npm run docs:build` stays green. `.agent-notes/npm-1-0-release.md` records the same failure once before.

**Read.** `docs-site/guide/architecture.md` (25 lines); `docs-site/test/helpers/docs.ts:74-120` (`OpenFence`,
`openFence`, `closesFence`, `scanFences`); `docs-site/test/translation-lint.test.ts:1-40` (test style);
`docs-site/vitest.config.ts`.

**Write.** `docs-site/test/helpers/docs.ts` (one export), `docs-site/test/include-ranges.test.ts` (Create),
`docs-site/guide/architecture.md` (three ranges).

## Steps

1. Export from `docs.ts` a function giving, per line of a whole file, whether it is a fence delimiter or inside a fence
   (name and shape push-forward), built on `openFence`/`closesFence`. Unit-test it in the new file: ```` ``` ````, `~~~`,
   a ```` fence holding ```, an unclosed fence.
2. Write `include-ranges.test.ts`: list `.md` pages under `docs-site/` (no dot directories, `node_modules`, `test/`);
   parse `<!--\s*@include:\s*(.*?)\s*-->` and its trailing `\{(\d*),(\d*)\}`; resolve the path against the page's
   directory (`@/` against `docs-site/`); 1-based inclusive, an empty end = last line, an empty start = 1. Fail with
   `<page>:<line> <directive>: <reason>` when the file is missing or the start or end line is a delimiter or inside a
   fence. Self-checks on fixtures in a temp directory: a range starting on a closing fence fails, one ending inside a
   block fails, one around whole blocks passes, a missing file fails. Inventory check: the scan finds six ranged
   includes in `guide/architecture.md` (R1: a count, change it with the evidence).
3. Run it on the tree: red, naming `{62,70}` and `{85,}` (and `{3,43}` only if it violates; it ends on the heading and
   passes). Journal the output.
4. Set `{3,44}`, `{63,71}`, `{86,}` (check each against `grep -n '^```' docs/architecture/overview.md` first). Green.
   Leave the component-map ranges.

## Acceptance

- Given `{62,70}` on the overview, when the test runs, then it fails naming `guide/architecture.md:11`.
- Given the three new ranges, when it runs, then it passes, and `node scripts/docs-i18n-status.mjs` reports no new stale
  `guide/architecture.md` locale page (no English source byte changed).
- Given a fixture range that ends on an opening fence, when the test runs, then it fails.

**Quality bar.** `npx vitest run --project docs-site test/include-ranges.test.ts` from the root (or the project's form);
`npm run typecheck`. The built-page check is T7's. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
