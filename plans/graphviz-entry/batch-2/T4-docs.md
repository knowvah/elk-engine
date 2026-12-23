<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: prose

Correct what the new entry makes false. Write no page under `docs-site/` and touch no locale (ruling 3). Never edit an earlier line in
`plans/`.

| File | Change |
| ---- | ---- |
| `docs/architecture/public-api.md` | the introduction and the diagram name the second entry; the "Exception classes" row and open questions 2 and 5 say what #247 decided, without rewriting the question as asked; "One entry module means one bundle" gets the new build and the sizes of T2; "Import order" covers both entries |
| `docs/architecture/graphviz-layouter.md` | the introduction, § 1 "Command" (D5), § 2 (import path; `layout(json)` after a registration is now tested; the review comment on a helper, D8), § 3 (the published import and a link to the reference page) |
| `docs/architecture/overview.md` | "Nothing is exported yet (#247)"; the rows for the export surface, the API reference and the pack rehearsal |
| `docs/architecture/port-map.md`, `docs/conformance.md` | "Nothing is exported" in their Graphviz layouter sections |
| `docs/architecture/elk-upgrade.md` | the "Package" row loses `--entry`; the typedoc row has two counts |
| `PUBLISHING.md` | the `pack:smoke` row; bootstrap step 1's `--entry` sentence; "What gets published": the imports table with both entries, the chunk, the current figures, and that `dist/index.js` needs its sibling chunk |
| `CONTRIBUTING.md` | the `pack:smoke` comments, only if they are now wrong |
| `packages/elk-engine/README.md` | "Public contract": the second entry, three exports, one sentence on the runner |
| `CLAUDE.md` | the YAGNI bullet names the second entry beside the 72 exports |

- `docs-site/guide/architecture.md` includes `overview.md` by line ranges (3-44, 63-71, 86 to the end). Keep the number of lines before
  line 86 unchanged, and check the headings of the built page.
- The 72 stays wherever it describes the root.
- Afterwards `git grep -n "#247" -- ':!plans' ':!.agent-notes'` may show only sentences that report the decision, and
  `git grep -n -e "--entry" -- ':!plans'` shows no use of the removed mode.

## Acceptance criteria

- Given a reader of any file above, when they look for how to import the Graphviz provider, then the text gives
  `@knowvah/elk-engine/graphviz`.
- Given `PUBLISHING.md`, then its file count and sizes equal those T2 journaled.
- Given `npx vitest run packages/elk-engine/test/docs packages/elk-engine/test/architecture docs-site/test`, then it passes.

**Observability:** N/A. **Rollback:** Reversible.
