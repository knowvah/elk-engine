<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: say what is checked

**Context.** [D6](../decisions.md#d6). § Conventions of `docs/translation-rules.md` (heading at line 60 at the base)
has the item "New comments and prose that cite any other file of this repository prefer the name too. No test checks
this." (line 80; #241 cites it as `:79`).

**Read.** `docs/translation-rules.md` § Conventions (lines 60-95); `docs/architecture/elk-upgrade.md` § 12 (lines
611-626).

**Write.** `docs/translation-rules.md`, `docs/architecture/elk-upgrade.md`.

## Steps

1. Replace the item with three sub-items (wording push-forward):
   - comments and prose citing a `.ts` or `.mjs` file of this repository name the construct, never `<file>.ts:<n>`;
     `test/architecture/repo-ts-citations.fitness.test.ts` rejects the line form outside the Math call-site table and
     the stack-frame fixtures of `test/helpers/layered-compound-replay-sites.test.ts`;
   - a `docs-site` page that includes a repository file by line range keeps each range outside fenced blocks;
     `docs-site/test/include-ranges.test.ts` checks it (a range that only shifts within prose is still unchecked);
   - other files of this repository (Markdown, JSON, shell) and other line forms (a bare `:<n>`, `line 12`) prefer the
     name too. No test checks this.
2. Add one row to the § 12 table after "Tools Java citations": "TypeScript citations",
   `npx vitest run test/architecture/repo-ts-citations.fitness.test.ts`, "passes; no comment or doc cites a line of a
   repository `.ts`/`.mjs` file: name the construct". Add the include-range test only if § 12 lists docs-site tests;
   otherwise journal why not.
3. `npm run format:check`; both fitness tests green (the Conventions text contains no citation of the form).

## Acceptance

- Given § Conventions, when read, then it names both checks, and "No test checks this" covers only the unchecked part.
- Given the § 12 table, when the runbook runs, then the new row's command passes.

**Quality bar.** `npm run format:check`. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
