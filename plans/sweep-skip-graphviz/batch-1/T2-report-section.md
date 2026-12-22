<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the report says why the rows are empty

## Context

The report has a row for every listed algorithm. The five Graphviz rows read "no cases", with no reason.

## Task

Paths are relative to `packages/elk-engine/`.

1. **Tests first.** Add cases to `test/corpus/parity-report.test.ts` for the criteria below. Change no existing line. Journal the red run.
2. In `tools/corpus/parity-report.ts` add a function in the form of `nondeterminismSection`: it takes the groups and returns
   `## Algorithms without sweep cases` and one paragraph, or nothing (D3). `renderReport` puts it right after the matrix. The paragraph names
   the algorithms by suffix, in code spans, sorted, and says that the sweep plans no case for them because ELK's Graphviz bridge needs the
   Eclipse runtime, which the oracle harness does not have, and a Graphviz program, which the oracle does not pin (#254).
3. Per-task gates, with the two `parity-report*.test.ts` files. Temporary commit.

## Write-set

`tools/corpus/parity-report.ts`, `test/corpus/parity-report.test.ts`.

## Read-set

[decisions.md](../decisions.md) D3; `tools/corpus/parity-report.ts:219-304`; `test/corpus/parity-report.test.ts:28-110`, `:204-250`.

## Interface contracts

Input, from T1: `runsInHarness(algorithm: string): boolean`. Output: none; `renderReport` keeps its signature.

## Acceptance criteria

- Given a list with two Graphviz algorithms and no result for them, when the report is rendered, then the section names both and #254, stands
  between the matrix and the folder table, and both rows are still in the matrix.
- Given a list without Graphviz, when the report is rendered, then the heading is absent. `fixed`, which has no case in the fixture but can
  run, is not named.
- Given a result for one Graphviz algorithm, when the report is rendered, then the section does not name that algorithm.

## Observability

N/A — no new observable operations.

## Rollback

Reversible: revert the commit.
