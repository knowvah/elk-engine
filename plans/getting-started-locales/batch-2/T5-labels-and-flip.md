<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: labels, excludes, nav and links

**Context.** [G1](../decisions.md#g1), [G2](../decisions.md#g2), [G3](../decisions.md#g3), [G4](../decisions.md#g4).

**Read.** `docs-site/.vitepress/i18n.ts:54-77`, `:123-142`, `:260-350`; `docs-site/test/locale-complete.test.ts:20`, `:82-125`;
`docs-site/test/site-config.test.ts:44-49`, `:99-102`.

**Interface.** `NavLabels` gains `gettingStarted: string` and `apiReference: string`, both required.

## Steps

1. **Red.** In `locale-complete.test.ts`:
   - give `XX_UI` a `gettingStarted` and an `apiReference` label of its own;
   - add a test that nav and sidebar of `/xx` link `/xx/guide/getting-started` under the first label without a suffix, and `/reference/` under the second with
     `(Inglish)`;
   - add a test over `LOCALES`: the keys of each `ui` equal those of `EN`, and no value is empty;
   - drop the one row of G1 item 2. In `site-config.test.ts` change the one line of G1 item 1.

   Run both files and journal the failures.
2. **Green.** `i18n.ts`: the two keys in `NavLabels` and `EN` ("Getting started", "API reference"); remove both constants with their comment; `page(ui.gettingStarted, …)` and
   `english(ui.apiReference, …)` in `navFor` and in the sidebar; drop the exclude. Drop it in `scripts/docs-i18n-status.mjs` too. Add both labels to the 23 modules.
3. **Links.** In each `docs-site/<l>/index.md` (one link) and `guide/overview.md` (two links) change `](/guide/getting-started)` to
   `](/<l>/guide/getting-started)`. In the overview of `fr`, `ja`, `ko` and `zh-tw` the second link is followed by "(en anglais)", "（英語）", "(영어)",
   "（英文）": remove that mark. Other links keep theirs. The `sourceHash` of these pages stays, since their English did not change.
4. **Prose.** `config.ts:222`: take getting-started out of the list in the comment. `.vitepress/README.md`: a table row for the page under "Adding a
   language"; `conformance.md` and `reference/` in the English-only list; `:127`, where the two extra roots are no longer "pages no nav links". The same claim in
   the comment at `site-config.test.ts:99-102`. Keep the `docs:linkcheck` roots: a test asserts them, and `reference/` needs its own.

## Labels {#labels}

| `<l>` | `gettingStarted` | `apiReference` | `<l>` | `gettingStarted` | `apiReference` |
| ----- | ---------------- | -------------- | ----- | ---------------- | -------------- |
| cs | Začínáme | Reference API | nl | Aan de slag | API-referentie |
| da | Kom i gang | API-reference | no | Kom i gang | API-referanse |
| de | Erste Schritte | API-Referenz | pl | Pierwsze kroki | Referencja API |
| es | Primeros pasos | Referencia de la API | pt-br | Primeiros passos | Referência da API |
| et | Alustamine | API viide | ro | Primii pași | Referința API |
| fi | Aloitusopas | API-viite | ru | Начало работы | Справочник API |
| fr | Prise en main | Référence d’API | sk | Začíname | Referencia API |
| hu | Első lépések | API-referencia | sv | Kom igång | API-referens |
| is | Fyrstu skref | API-tilvísun | tr | Başlangıç | API başvurusu |
| it | Per iniziare | Riferimento API | zh-cn | 快速开始 | API 参考 |
| ja | はじめに | API リファレンス | zh-tw | 快速入門 | API 參考 |
| ko | 시작하기 | API 레퍼런스 | | | |

## Acceptance

- Given the prefix `/xx`, when `navFor` and `sidebarFor` run, then getting started is prefixed and unmarked, and the API reference is unprefixed and marked.
- Given the root prefix, then nav and sidebar equal the pinned English lists, unchanged.
- Given a locale module without one of the keys, then the new `LOCALES` test names the locale (try it once, journal it, undo it).
- Given `git grep -n "](/guide/getting-started)" -- docs-site`, then only `docs-site/index.md` and `docs-site/guide/overview.md` match.
- Given `git diff <base> -- docs-site/test`, then the only removed expected values are the two of G1.

**Quality bar.** `npx vitest run docs-site/test`, `npm run typecheck`, `npm run format:check`, `npm run docs:i18n-status` (0 missing, 0 stale everywhere).
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
**Commit:** `docs(site): link the translated getting-started pages` (per task; squashed at the end).
