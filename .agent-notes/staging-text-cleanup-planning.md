<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: staging-text-cleanup (issue #130, unattended, 2026-11-27)

## Observation: the installed typescript package has no scanner API

- **Context**: Choosing a tool to prove a diff touches only comments.
- **Finding**: `node_modules/typescript` is 7.0.2; `require('typescript')` exposes neither `createScanner` nor
  `createSourceFile`. `esbuild.transformSync(src, { loader: 'ts', legalComments: 'none', minifyWhitespace: true })`
  strips every comment (JSDoc on class members included; without `minifyWhitespace` esbuild keeps some JSDoc) and
  keeps identifiers and string literals. It also drops types, so pair it with a line-level check for type edits.
- **Impact**: Any comment-only proof in this repo uses esbuild plus a changed-line regex, not the TS compiler API.
- **Confidence**: High (run on `DebugUtil.ts`: JSDoc edit equal, identifier edit different).

## Observation: #130's grep undercounts the class

- **Context**: Rerunning #130's grep at `7e79e7b2` with broader patterns (`still throw`, `throws until`,
  `staged arm`, `absent until`, `false until`, `until T[0-9]+`).
- **Finding**: 44 files hit; about 18 sites of the same stale-staging kind outside #130's list, mostly 7f/7f2 test
  headers and `test/helpers/layered-*-replay-*` JSDoc. Several sit on scaffolding code (injection maps, skip-until-
  recorded paths, the `HAS_PORTED_COMPARATOR` `existsSync` fallback) that outlived the staging.
- **Impact**: The brief's sites.md lists them; scaffolding removal is a separate follow-up (D3).
- **Confidence**: High (grep output classified by reading each site's lines).

## Observation: one site of #130 is already fixed

- **Context**: #130 marked `docs/architecture/elk-json.md:156` as tracked by #63.
- **Finding**: #63 is closed and the paragraph is already in the past tense ("Until issue #63 they also stripped …").
- **Impact**: No edit there.
- **Confidence**: High.
