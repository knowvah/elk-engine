<!-- SPDX-License-Identifier: EPL-2.0 -->

# Rules for one page (T1, T2, T3)

**Context.** [G2](../decisions.md#g2), [G6](../decisions.md#g6), [G7](../decisions.md#g7). `plans/docs-site/translation-spec.md` § Hard rules, § Glossary
and § Tone apply.

**Read.** `docs-site/guide/getting-started.md` (86 lines). Per locale: `docs-site/<l>/guide/overview.md` and `docs-site/<l>/guide/java-foundations.md`
for the locale's words for node, edge, port of ELK, oracle, layout, provider, option class, adapter, and for its form of address.

## Form

1. Front matter: `title` (the label of [T5](../batch-2/T5-labels-and-flip.md#labels)) and `sourceHash`, the value of
   `node scripts/i18n-hash.mjs docs-site/guide/getting-started.md`. Then the SPDX comment and `# <title>`.
2. Same six `##` headings in the same order, the same three bold bullets, no added or dropped paragraph.
3. Byte-identical: the two fences (`sh`, `ts`, with the English comments) and the four `<<< @/../packages/…` lines. VitePress resolves
   `@` to `docs-site/`, so the lines work unchanged one directory deeper (built in the trial).
4. Link targets as in English: `/reference/` and `/conformance` stay unprefixed, the two `eclipse.dev` URLs unchanged. Follow the locale's own habit on
   marking an English page in prose ("(en anglais)", "（英語）").

## Points of meaning that must survive

- "compares their output with Eclipse ELK itself": the Java, not this port.
- "computes the layout **in place**": the graph passed in is changed. Further down, `layout` is the opposite: "The graph you pass is **not changed**".
- "Sizes are yours": the caller supplies them; the engine places nodes and does not measure them.
- "register … **once**, before the first layout"; `fixed`, `box` and `random` need no registration.
- "is merged over the root's `layoutOptions`": the argument wins.
- "The work runs inside the call; the promise is the stable contract": it is synchronous today, and callers must not rely on that.
- "`layout` is the **only function this package adds** to ELK's own API".
- "a client talking to a server that contains two nodes": the server contains the two nodes, not the client.
- "Each file above has a twin graph that Eclipse ELK … laid out **once**": recorded, not run by the test.
- Where a script or test acts on a file, use a form that does not depend on case endings (`.agent-notes/docs-locale-refresh.md`).

## Acceptance (each task, for its locales)

- Given a new page, when the page check runs, then it prints `hash ok; equal`.
- Given `npx vitest run docs-site/test`, then it is green, with five more tests per page than before (770 at the base, 885 after T3).
- Given `npx prettier --check "docs-site/*/guide/getting-started.md"`, then it is clean.

**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
