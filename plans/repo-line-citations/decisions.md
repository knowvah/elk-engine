<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: repo-line-citations

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-15 with nobody present, under the maintainer's ruling on #241 (2026-12-15: "take the
recommendations": #222 option 1, #223 the range numbers plus a site test, no region markers). Measured at `3f01d0f7`.
Paths without a leading `docs/`, `docs-site/`, `plans/` or `.agent-notes/` are relative to `packages/elk-engine/`.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [D1](#d1) | Every `<file>.ts`/`.mjs` line citation of a repository file becomes a name, the right ones too | stale ones only (ruled out); keep quoted error output as is |
| [D2](#d2) | A sibling fitness test, `test/architecture/repo-ts-citations.fitness.test.ts`, with a shared walker | extend `tool-java-citations`; any `.ts:<n>` without a name lookup |
| [D3](#d3) | The test scans `docs/`, `src/`, `test/`, `tools/`; exempts the Math table section and one fixture file | also scan `docs-site/` and `scripts/` |
| [D4](#d4) | Fix the three ranges; a `docs-site` test fails when a range starts or ends on or inside a fence | region markers (ruled out); check the built HTML in a test |
| [D5](#d5) | The recorder `NodespacingSiteVectors.java` changes comments in place; its script reruns, ref byte-identical | skip the rerun |
| [D6](#d6) | § Conventions names both checks and keeps "No test checks this" only for the forms still unchecked | a new doc section |

## D1: a name at every site {#d1}

**Context.** `git grep -nE '[A-Za-z0-9_./$-]+\.(ts|mjs)`?:[0-9]+'` over the four directories, without `test/golden/refs/`,
gives 135 hits. Matching the captured file name against the 2,942 basenames of tracked `.ts`/`.mjs` files leaves 36 in
the Math call-site table (checked, kept), 11 in one fixture file (kept, D3) and the sites of
[T3](batch-2/T3-docs-architecture.md#sites), [T4](batch-2/T4-conformance.md#sites) and
[T5](batch-2/T5-package-files.md#sites). The other hits are made-up fixture names (`a.ts`, `x.ts`, `B.ts`, `Other.ts`).

**Decision.** Rewrite every site to the name of the method, constant, test title, arm or section it means, as #207 did
for the tools Java. For a stale site, the meaning is the line at the commit that last wrote the citing line (`git blame`,
then `git show <sha>:<file>`); #222's "Now" column gives it for the 14 it lists. The bare `:<n>` continuations that
point into a TypeScript file of this repository go too: #222's nine rows and those found beside a rewritten site
(`docs/architecture/alg-layered-routing.md`, the "Arm (TS / Java)" table: `:220`, `:400`, `:406`, stale since #222 missed
them). A bare `:<n>` that means the pinned ELK Java stays (#196; `alg-trees.md`'s `EdgeRouter*.ts` table cites
`EdgeRouter.java` lines, checked at planning).

**Quoted output too.** The ruling exempts only the four tables and the test fixtures, so the three "not pointers" sites
of #222 change: the two error reports (`melk-codegen.md`, `alg-force-disco.md`) name the file and the construct, and the
sample output of `complexity.md` uses a made-up path (`src/a.ts:9`), as the test fixtures do.

**Prose fields of data files.** `tools/codeql/accepted.json` (one `reason`) and `tools/coverage-gate/baseline.json` (one
`note`) hold the form in free text that no code compares; they change like prose. #222 skipped the first as right
today and predates the second.

**Rejected.** *Keep quoted error output*: needs an exemption the ruling does not give; the line adds nothing a reader can
use after the next edit.

## D2: a sibling test with a shared walker {#d2}

**Decision.** `test/architecture/repo-ts-citations.fitness.test.ts` collects the basenames of every `.ts` and `.mjs` file
of `packages/elk-engine/` (`src/`, `test/`, `tools/`), `docs-site/` and `scripts/` (skipping dot directories,
`node_modules`, `dist`, `coverage`), and fails on every `<name>:<digits>` or `<name>#L<digits>` (also with a closing
backtick between) whose name is in that set. It names file, line, the citation and the convention. The directory walker
`collect` of `tool-java-citations.fitness.test.ts` moves to `test/helpers/repo-text-files.ts` and both tests import it;
the old test's assertions stay byte for byte (AD-13), only its import changes.

**Evidence.** #207's D2 measured the generic-form-then-lookup approach at under 0.4 s over 4,769 files. Name lookup lets
the made-up fixture names pass with no list.

**Rejected.** *Extend `tool-java-citations`*: its name, header and exemptions are about tools Java; the new exemptions
(a section, a fixture file) would blur it. *Any `.ts:<n>`*: the 30 made-up fixture hits in nine test files would each
need an exemption, and generated `docs-site/reference/` lines (`ILayoutMetaDataProvider.ts:24`) show the form is common
in third-party text.

**Code review note for the header.** A third-party file sharing a repository basename (`index.ts`, `config.ts`) and
cited by line would be rejected; cite it by name or rename nothing. The test sees no bare `:<n>` continuation and no
other line form (`X.ts line 12`), as its sibling.

## D3: what the test scans and exempts {#d3}

**Decision.** Scan `docs/`, `src/`, `test/`, `tools/` (the sibling's `SCAN_DIRS`), without `test/golden/refs/`. Exempt:

1. the lines of `docs/conformance.md` from the heading with `{#math-call-sites}` to the next heading (the rule of
   `readTable` in `test/architecture/math-call-sites.fitness.test.ts`); the three JSON tables carry the line in a
   `"line"` field, so the form never appears there;
2. `test/helpers/layered-compound-replay-sites.test.ts`, whose fixtures are stack frames naming real files
   (`SplineSegment.ts:294`, `ElkLayeredHierarchy.ts:47`).

A self-check fails when an exemption is dead: the section has at least one hit, and each exempt file has at least one.

**Rejected.** *Also `docs-site/` and `scripts/`*: no hit there today, and `docs-site/reference/` is generated typedoc
output full of `Defined in X.ts:<n>` lines, present after any `docs:build`; a scan there needs a generated-file rule
for no gain. The name set still includes their files, so a doc citing `scripts/i18n-hash.mjs:57` is caught.

## D4: include ranges {#d4}

**Context.** VitePress 1.6.4 `processIncludes` (`node_modules/vitepress/dist/node/chunk-*.js`) reads
`<!--@include: path{a,b}-->` as 1-based, inclusive lines, `{a,}` to the end, `{,b}` from line 1; `path` is relative to the
page, `@/` to the site source; a missing file leaves the directive unexpanded with no error. At `3f01d0f7`
`docs/architecture/overview.md` has fences at 45/62 and 72/85; `component-map.md` at 21/70 and 101/124.

**Decision.** `docs-site/guide/architecture.md`: `{3,43}` → `{3,44}`, `{62,70}` → `{63,71}`, `{85,}` → `{86,}` (the
ruling's numbers, still right at the tip). The component-map ranges are right and stay. New
`docs-site/test/include-ranges.test.ts` reads every `.md` page under `docs-site/` (no dot directories, `node_modules`,
`test/`), takes every include with a `{…}` range, and fails when the file is missing or the first or last line of the
range is a fence delimiter or inside a fenced block. Fence state comes from a new export of
`docs-site/test/helpers/docs.ts` built on its `openFence`/`closesFence`, so the rule is the lint's rule (```` ``` ````
and `~~~`, length ≥ 3). If start and end both lie outside, every fence in the slice is whole.

**Rejected.** *Region markers*: ruled out; they move the bytes of two English sources and all 23 locale `sourceHash`
values. *A test on the built HTML*: needs a full build in the suite; the built-page check is a journaled gate step in T7.

## D5: the one recorder {#d5}

`tools/vectors/NodespacingSiteVectors.java` holds 8 sites in its header comment. Edit them without adding or removing a
line (no stack-trace line moves). The vector cache hashes the program's sources, so it runs cold: rerun
`tools/vectors/nodespacing-site-vectors.sh "$REFS"` (2 s cold, `elk-upgrade.md` § 7) and require an empty diff of
`test/golden/refs/java/nodespacing-sites.json`. The cold rerun cost is accepted by the maintainer.

## D6: the written convention {#d6}

`docs/translation-rules.md` § Conventions, the item that ends "No test checks this." becomes: citations of a `.ts` or
`.mjs` file of this repository name the construct, and `test/architecture/repo-ts-citations.fitness.test.ts` rejects the
line form outside the Math call-site table and the stack-frame fixtures; include ranges of `docs-site` wrapper pages are
checked by `docs-site/test/include-ranges.test.ts`; "No test checks this" stays for the rest (other file types, bare
`:<n>` continuations, other line forms). One row joins the § 12 table of `docs/architecture/elk-upgrade.md`, beside
"Tools Java citations".
