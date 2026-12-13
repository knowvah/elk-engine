<!-- SPDX-License-Identifier: EPL-2.0 -->

# java-line-citations: execution observations (issue #207, 2026-12-12)

Beyond the planning notes (`java-line-citations-planning.md`).

## Observation: a stale line citation shows by comparing two commits

- **Context**: auditing 65 prose citations `<file>.ts:<n>` for #222.
- **Finding**: blame the citing line, print line n of the cited file at that commit and at the tip, and compare the trimmed text.
  Equal text means the citation did not drift; different text gives the new line by searching for the old text. Two traps: a commit
  before the monorepo move has the file without `packages/elk-engine/`, and a citation that was corrected or re-wrapped blames to
  the later commit. A citation can also look right by chance: `PortSideAssigner.ts:141` is a plausible statement today, but not the
  one that was meant.
- **Impact**: reading only today's line misses such a case.
- **Confidence**: High

## Observation: a grep for `<file>:<n>` misses bare continuations

- **Context**: the same audit.
- **Finding**: nine places in `docs/` and `tools/arm-search/` give a TypeScript file name and then `:<n>` separately, some of them
  on the next line. Two of the nine are stale.
- **Impact**: a fitness test for `<file>.ts:<n>` would not see this form; `tool-java-citations.fitness.test.ts` does not see it for
  the tools Java either.
- **Confidence**: High
