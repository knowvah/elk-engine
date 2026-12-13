<!-- SPDX-License-Identifier: EPL-2.0 -->

# getting-started-locales: observations (issue #92, 2026-12-13)

The planning note is `.agent-notes/getting-started-locales-planning.md`.

## Observation: why the link check sometimes scans a third of the site

- **Context**: the short run that the planning note reports without a cause (199 links, exit 0).
- **Finding**: linkinator 8.1.0 shares one URL cache between its roots and decides "crawl or only fetch" when it first sees a URL, by the root
  that its parent was reached from (`build/src/index.js:892`, `:914-917`). When the page of the root `guide/getting-started.html` is parsed
  before the site root, the pages it links are fetched but never crawled. With that root listed first, 7 of 8 runs are short.
- **Impact**: a green link check is evidence only together with its count. Roots that overlap make the result depend on a race; the site root
  alone reaches every page (17 of 17 full runs). Open as #225.
- **Confidence**: High (source read, confirmed by changing the order)

## Observation: the active sidebar entry is not in the built HTML

- **Context**: checking in `dist/` that the sidebar marks the new page.
- **Finding**: VitePress sets `is-active` on an entry in `onMounted`, so no built page contains it. The built HTML has only `has-active` on the
  group that holds the page.
- **Impact**: check `has-active` in `dist/`, or use a browser.
- **Confidence**: High (theme source read; the English pages behave the same)

## Observation: copy what must be identical, write only the prose

- **Context**: 23 pages with two fences, four snippet lines and a URL that must equal the English.
- **Finding**: a builder that took these from the English page, and one text file of prose per locale, gave 23 pages that passed the structure
  check on the first run. The builder was temporary and is not in the repository.
- **Impact**: the review can spend its time on meaning, where no tool helps.
- **Confidence**: High
