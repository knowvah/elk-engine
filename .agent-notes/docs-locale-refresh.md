<!-- SPDX-License-Identifier: EPL-2.0 -->

# docs-locale-refresh: observations (issue #218, 2026-12-13)

The planning note is `.agent-notes/docs-locale-refresh-planning.md`.

## Observation: "run by" can reverse its meaning in a translation

- **Context**: translating "`JavaVectors.java`, run by `java-vectors.sh`" into 23 locales.
- **Finding**: in Czech and Slovak the relative clause ("který spouští `x.sh`", "ktorý spúšťa `x.sh`") does not say which of the two runs the
  other, because a code span has no case ending. The pages use a participle and a noun instead ("spouštěný skriptem `x.sh`").
- **Impact**: the code-span check, the lint and the hash all pass on the reversed sentence. Only a read-back finds it. Where a sentence says that one
  file acts on another, use a form that does not depend on case endings.
- **Confidence**: High

## Observation: a refresh of 46 pages is a table and a script

- **Context**: adding one table row, one paragraph, two counts and one sentence per locale.
- **Finding**: one data file with the 23 translations, and a script that fails when an anchor does not match exactly once, made all edits in
  two runs. Only `ko` needed a manual line join (`](…)를 참고하십시오.`). Prettier then widened the row table in `fr`, `is`, `zh-cn` and `zh-tw`.
- **Impact**: the data file and the script were temporary and are not in the repository; a next refresh builds its own. While both exist, put a
  correction into the data file and write the pages again, so the wording cannot differ between two passes. Afterwards, edit the page.
- **Confidence**: High
