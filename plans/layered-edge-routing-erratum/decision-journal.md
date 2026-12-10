<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal: layered-edge-routing-erratum (issue #141)

Maintainer-directed change from an interactive session on 2026-12-10, not a queue mission. Base `7323854f`.

## Ruling (#141, 2026-12-10)

- (a) May `plans/layered-edge-routing/unreached.md` get an appended erratum pointer? **Yes.**
- (b) Are the two open points closed as accepted, or searched? **Closed as searched** ("sounds like you searched and
  found nothing").

## Rows

| # | Decision | Evidence |
| - | -------- | -------- |
| 1 | Append one `## Erratum` section at the end of `plans/layered-edge-routing/unreached.md`; no earlier line edited. The ruling says "appended", so the pointer goes at the end, not under the title. | `git diff` of that file is additions only, after its last line. |
| 2 | `plans/layered-evidence-gaps/unreached.md` stays as written, though its last correction says "that file is not edited". That file belongs to a finished mission; the roadmap revision records the change instead. | CLAUDE.md, `plans/` rule; ruling (a) names one file. |
| 3 | Close the two open points of `plans/layered-evidence-gaps/unreached.md` § "Open points" as searched, without a proof either way: `:406 if[1]` (Java `:404` else) with only non-negative coordinates (none in 150,000 sampled graphs; the 2-cycle family is ruled out by `fl(y − T)` rounding a half-ulp tie to even), and a span emptied by consumption without exactly equal coordinates in one list (none in about 820,000 sampled two-column graphs). No row depends on either. | Ruling (b); `plans/layered-evidence-gaps/unreached.md:60,72-78`. |
| 4 | No `src/`, test or ref change, so the code gates do not apply; `format:check` on the three edited Markdown files. | — |
