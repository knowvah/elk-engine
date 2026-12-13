<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: gates and close-out

## Steps

1. Run gates 1-7 of the [README](../README.md#quality-gates) in order and journal the numbers. The test counts must not change.
2. In the build of gate 5, look at `docs-site/.vitepress/dist/<l>/guide/architecture.html` for a Latin, a Cyrillic and a CJK locale: eight `<h2>`,
   four `/diagrams/` images, a `graphviz-dot.md` link in the table and in the paragraph, and no stale banner.
   `docs-site/.vitepress/i18n-hashes.json` is `{}`. The English page still lacks "Key flows" (#223): that is expected.
3. Append `## Revision <date> (docs-locale-refresh)` to `plans/roadmap.md`: the mechanism, what each of #169, #200 and #210 got, how the
   translations were checked, that nothing stops the cause from recurring (out of scope in #218), and #223.
4. Write `.agent-notes/docs-locale-refresh.md` with what is new beyond the planning note. If nothing is, journal that and skip it.
5. Mark the batches done, write a short mission summary in the README, and squash as its Landing section says. The roadmap is included in the English-only
   page `guide/roadmap.md`, so step 3 makes no locale stale; run `npm run docs:i18n-status` once more after the squash to confirm it.

## Acceptance

- Given gates 1-7, then all are green and `git diff --exit-code <base> -- packages/elk-engine/` is empty.
- Given `git diff --stat <base>`, then it lists the 3 English files, the 46 locale pages, `plans/` and `.agent-notes/` and nothing else.
- Given the squash, then exactly one commit lies on the base, with `Refs: #218` and `Subsumes: #169 #200 #210`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
