<!-- SPDX-License-Identifier: EPL-2.0 -->

# getting-started-locales: planning observations (issue #92, 2026-12-13)

Measured at `5c91f731`, partly in a trial of the whole change in a temporary copy of the repository.

## Observation: the translation lint does not see snippet imports

- **Context**: checking what would catch an example lost from a translated page.
- **Finding**: `docs-site/test/helpers/docs.ts` compares fenced blocks, links, component tags and the hash form. A `<<< @/…` line is prose to it, so a page
  without one of its four examples passes. `@` resolves to `docs-site/` from any depth, so the line is the same in every locale.
- **Impact**: compare the `<<<` lines separately; `plans/getting-started-locales/page-check.md` does.
- **Confidence**: High (tried)

## Observation: nothing type-checks the locale modules

- **Context**: adding two keys to `NavLabels`.
- **Finding**: the root `tsconfig.json` includes only `docs-site/test/**`, and `i18n.ts` loads `locales/*.ts` through a dynamic import of a computed path. A module that
  lacks a key compiles, builds and shows an empty nav label.
- **Impact**: a required key needs a check at run time. `assertLocaleStrings` in `i18n.ts` is that check; `docs:build` and the tests run it.
- **Confidence**: High (config and loader read)

## Observation: the link check can exit 0 on a partial crawl

- **Context**: baseline of `npm run docs:linkcheck`.
- **Finding**: one run directly after `docs:build`, at load 115, scanned 199 links and exited 0. Eleven later runs on the same content, three of them directly after
  another build, scanned 515. Not reproduced, and the log of the short run was not kept, so the cause is unknown.
- **Impact**: the exit code alone does not show that the site was crawled. Read the count.
- **Confidence**: High for the count, none for a cause
- **Superseded**: the cause is known, see `.agent-notes/getting-started-locales.md` and #225.
