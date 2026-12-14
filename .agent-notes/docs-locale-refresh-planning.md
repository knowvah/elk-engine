<!-- SPDX-License-Identifier: EPL-2.0 -->

# docs-locale-refresh: planning observations (issue #218, 2026-12-13)

Measured at `c7ed92f7`.

## Observation: code spans measure what a translated page lacks

- **Context**: finding out how far the 23 architecture pages are behind the English.
- **Finding**: the multiset of inline code spans of each locale page equals that of its English sources (`plantuml` fences dropped, line breaks
  folded) except for the spans `681df9d6` added. Only `et` has extras (`loops` twice, `options` once), from its first translation. The
  `java-foundations.md` pages are equal in all 23.
- **Impact**: a cheap check that a refresh is complete, where `docs:i18n-status` compares only a hash that anyone can refresh. The script is in
  `plans/docs-locale-refresh/locale-check.md`. It does not see a wrong number or a wrong word.
- **Confidence**: High

## Observation: one added table row broke the English architecture page

- **Context**: reading `docs-site/guide/architecture.md`, which includes `overview.md` by line ranges.
- **Finding**: `681df9d6` moved every later line down by one, so two ranges start on a closing fence. The built page shows "Key flows" as a code
  block and three of four diagrams. The same file went wrong before (`.agent-notes/npm-1-0-release.md`). Filed as #223.
- **Impact**: an edit that adds or removes lines in `overview.md` or `component-map.md` must move the ranges; no test and no build step notices.
- **Confidence**: High (built page and both commits read)
