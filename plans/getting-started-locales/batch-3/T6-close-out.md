<!-- SPDX-License-Identifier: EPL-2.0 -->

# T6: gates and close-out

**Context.** [README](../README.md#quality-gates). **Writes.** Own brief, `plans/roadmap.md` (append), `.agent-notes/getting-started-locales.md`.

## Steps

1. Run gates 1-7 in order and journal the numbers.
2. In the build of gate 5, read `docs-site/.vitepress/dist/<l>/guide/getting-started.html` for a Latin, a Cyrillic and a CJK locale: the three example
   programs and the JSON input are there, the sidebar marks this page as active, the nav shows both labels, no stale banner.
   `docs-site/.vitepress/i18n-hashes.json` is `{}`. The link check scans about 560 links (515 before).
3. Append `## Revision <date> (getting-started-locales)` to `plans/roadmap.md`: what #92 waited for, what landed, the two changed assertions with old and new
   value, how the translations were checked, and that `i18nRouting` was left alone ([G4](../decisions.md#g4)).
4. Write `.agent-notes/getting-started-locales.md` with anything novel. If nothing is, journal that and skip it.
5. Mark the batches done, write a short mission summary in the README, and squash as its Landing section says.

## Acceptance

- Given gates 1-7, then all are green and `git diff --exit-code <base> -- packages/elk-engine/` is empty.
- Given `git diff --stat <base>`, then it lists only files of the README's table.
- Given the squash, then exactly one commit lies on the base, with `Refs: #92`.

**Quality bar.** README gates. **Observability:** N/A, no new observable operations. **Rollback:** Reversible.
