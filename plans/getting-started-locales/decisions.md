<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: getting-started-locales

## Auto-confirmed (unattended) {#auto-confirmed-unattended}

Taken at planning on 2026-12-13 with nobody present. Measurements come from `5c91f731` and from a trial of the whole change in a
temporary copy of the repository.

| ID | Decision | Rejected |
| -- | -------- | -------- |
| [G1](#g1) | #92 approves the two assertion changes its text forces, and only these | file `needs-ruling`; leave the flip out |
| [G2](#g2) | All pages first, then excludes, nav and links in one commit | the flip first; one locale at a time |
| [G3](#g3) | Two new `NavLabels` keys: `gettingStarted`, `apiReference` | reuse `guide`; labels outside the locale modules |
| [G4](#g4) | `i18nRouting: false` stays | revert it here |
| [G5](#g5) | One agent, inline | translation subagents |
| [G6](#g6) | The English page does not change | reword it first |
| [G7](#g7) | A one-off page check | a new permanent lint |

## G1: what #92 approves under AD-13 {#g1}

**Context.** #92 says to remove the page "from both `TRANSLATABLE_EXCLUDES` copies" and reserves the English-only suffix for `/reference/`. The trial
failed exactly two assertions, and both state the opposite:

1. `docs-site/test/site-config.test.ts:47`: `TRANSLATABLE_EXCLUDES` contains `'guide/getting-started.md'`. The line is one of two examples
   of an English-only page. It becomes `'guide/roadmap.md'`, a page that is still excluded, so the test keeps its meaning.
2. `docs-site/test/locale-complete.test.ts:97`: the list of unprefixed sidebar links in a locale loses its first entry,
   `'/guide/getting-started'`. The other eight stay, in order.

**Decision.** The maintainer put `queue:ready` on #92 on 2026-12-12; that approves these two changes. Journal each with old and new value. Any
other changed expected value is stop 2. Added tests and fixture labels are not changes.

**Evidence.** Neither value is something the port computes, which is what AD-13 and its amendment of 2026-11-26 protect. The same reading was used for
#104 (`plans/elk-pin-move-8bca22f4/decisions.md` D5) and #206 (`plans/staging-detectors/decisions.md` D6). `cc92798b` (#133) changed the
same two lists in the other direction.

**Rejected.** *A `needs-ruling` issue*: it would ask whether #92 may be done. *Pages without the flip*: the nav would keep sending German readers to the
English page beside a German one.

## G2: the order {#g2}

**Decision.** T1-T3 add pages while the page is still excluded: the lint already checks every page that exists in a registered locale. T5 then changes
excludes, labels, nav and the 69 links in one commit.

**Evidence.** As soon as the exclude is gone, `assertLocaleComplete` fails the build for each locale without the page, and the lint rejects each
unprefixed link to it. So no green state exists between the pages and the links.

## G3: the labels {#g3}

**Decision.** `gettingStarted` and `apiReference` join `NavLabels` and the 23 modules. The two constants of `i18n.ts` go. `gettingStarted` goes through `page()`,
`apiReference` through `english()`. The values are the words the locale pages already use: the link text for the page (nominative) and the "API
reference" row of the architecture page's table. The list is in [T5](batch-2/T5-labels-and-flip.md#labels).

A new test checks that every module has exactly the keys of `EN`, all non-empty. `tsc` includes only `docs-site/test/`, and the modules are
loaded by a dynamic import, so a missing key would otherwise show up as an empty nav entry.

## G4: the language switcher stays as it is {#g4}

**Context.** Ruling 3 on #90 (2026-11-14) asked to revert `i18nRouting: false` and to tie the dead links to #92. The release mission accepted the surface on
2026-11-23 and did not revert it.

**Decision.** Not changed here. #92 does not mention it. Translating this page does not remove the cause: eight of the nine
remaining excludes are English-only (`showcase/` is generated per locale), so each of those pages would still have one dead link per
locale, and `site-config.test.ts` asserts the setting. The open point is named in the planning comment on #92.

## G5: one agent {#g5}

**Decision.** Inline. A page is about 45 lines of prose, the rest is imported or copied. One writer keeps the wording consistent, and the read-back (T4) has to
be done by the same session anyway. `rules/parallelism.md` finds no bottleneck.

## G6: the English page is the frozen source {#g6}

**Evidence.** Checked at planning: the notice about a proposed surface is gone, the install line is real, Node 22 matches `engines`, and the files
the page names exist. An edit to it would change the hash for no reason #92 gives.

**Decision.** Source hash `421ec62e5f77eea67a0bf8e43d63dc0d996191af4c83c7e2bb0c0cb00361cb84`. If the translation work shows a false statement, see
stop 3.

## G7: how a page is checked {#g7}

**Decision.** The site's lint (links, fences, hash form), the [page check](page-check.md) (snippet lines, headings, bullets, link targets and
code spans equal to the English) and a full read-back. The lint does not look at `<<<` lines, so a lost example would pass it; the page
check sees that (tried on a copy).

**Rejected.** *A permanent lint for these*: #92 does not ask for one, and the span comparison would fail on the next English edit.

## Operational readiness

Reversible: revert the commit. No code the package ships, no API, log or metric. Failure modes: a wrong translation, which a reader reports; and a
missing page in a locale, which fails `docs:build` with the path (`assertLocaleComplete`). Every later edit of the English page makes 23 pages
stale; the stale banner tells the reader.
