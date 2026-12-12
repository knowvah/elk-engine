<!-- SPDX-License-Identifier: EPL-2.0 -->

# line-anchor-checks: planning observations (issue #186, 2026-12-12)

Measured at `ab0532e2`.

## Observation: the Math call-site table has more stale lines than #174 lists

- **Context**: reading each cited line of `docs/conformance.md` § "Non-strict Math call sites" for its call.
- **Finding**: 21 of 36 cells name a line without the call (#174 counted 12). `BreakingPointInserter.ts`, `SplinesMath.ts`
  and `TopdownSizeApproximatorUtil.ts` moved after #174 was filed. Two more cells (`KVector.ts:353`) name a line with a
  call of the same function that is not the one their Java line ports.
- **Impact**: "the line holds a `Math.<fn>(` call" is too weak a check; compare the whole `(file, line, fn)` multiset.
- **Confidence**: High

## Observation: an arm can look found on the wrong branch

- **Context**: correcting arm 24 of `tools/arm-search/arms.json` (`ForsterConstraintResolver.ts:323 if[0]`), moved by
  `c4270bc5`.
- **Finding**: `:339 if[0]` exists and is taken 2,145 times, but it is the enclosing `if`. The arm is the inner one, at
  `:340` (`ForsterConstraintResolver.java:261`), and no landed row takes it (#156).
- **Impact**: find a moved arm by the text of its old line at the commit that wrote the entry, not by the nearest branch
  of the same kind. Neither an AST check nor a coverage count shows the mistake.
- **Confidence**: High

## Observation: which entries of the two arm tables moved

- **Context**: comparing each entry's line text at the commit that wrote it with the line's text now.
- **Finding**: seven entries moved: #157's six, and arm 24. The other 96 lines have the same text as when they were written.
- **Impact**: no entry passes by accident at the base.
- **Confidence**: High

## Observation: regenerating the parity report changes its time cells

- **Context**: `ts-layout-compare.ts` plus `parity-report.ts --write` against the cached oracle sweep of 2026-12-09.
- **Finding**: the sweep exits 1 with `findings=1`, and only the 14 `TS ms` cells of the report differ.
- **Impact**: a change to one note needs a fresh TS sweep (about a minute), and its diff always holds the times.
- **Confidence**: High
