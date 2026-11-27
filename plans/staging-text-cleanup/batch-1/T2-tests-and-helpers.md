<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: test headers and replay helpers

## Context

Sites B1-B11, B13, B14 and C3-C17 of [sites.md](../sites.md), plus any `C19+` hit in a test or helper file. These are
header and JSDoc comments of the 7f/7f2 replay proofs and their helpers. The injection the comments describe is still
in the code; only the reason they give (an arm "stays staged until T8/T11") is stale. Rule [D1](../decisions.md#d1),
boundary [D3](../decisions.md#d3).

## Write-set

Comment lines of: `src/alg/layered/intermediate/{HypernodesProcessor,ConstraintsPostprocessor,EndLabelSorter,EndLabelPreprocessor,CommentPreprocessor,CommentPostprocessor,CommentNodeMarginCalculator,LabelSideSelector,LabelManagementProcessor,LabelDummyInserterReplay,LabelDummyRemover,LabelDummySwitcher,LabelDummyInserter,HierarchicalPortOrthogonalEdgeRouter,GraphTransformer}.test.ts`,
`src/alg/layered/intermediate/compaction/HorizontalGraphCompactor.test.ts`,
`src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipper.test.ts`, `src/alg/layered/p4nodes/bk/BKNodePlacer.test.ts`,
`src/alg/layered/p3order/{LayerSweepTypeDecider,GraphInfoHolder}.test.ts`,
`test/helpers/{layered-pipeline-replay-ops,layered-loops-replay-rows,layered-compound-replay-rows,layered-labels-replay-rows,layered-replay-factories,layered-loops-replay-ops,layered-compound-replay-dump}.ts`,
`test/helpers/layered-labels-replay-full.test.ts`; the journal.

## Read-set

Each file's own `INJECTED` map, `factories`/`create` patch and skip logic; `src/alg/layered/intermediate/IntermediateProcessorStrategyCreate.ts`;
`src/alg/layered/options/NodePlacementStrategy.ts` (C3: is the `BRANDES_KOEPF` arm wired); #130's comment (B13, B14
wording); `plans/layered-compound/unreached.md` (closure table "Crossing minimisation (H8 4)").

## Steps

1. For each site: read what the code does now (does it still inject? does the skip path still fire? is the ref
   present?), rewrite the comment to that, journal one row (`rewritten`, `kept`, or `follow-up` for scaffolding that
   no longer has a job, D3). Suggested form for an injecting header: "replayed with the class injected for its arm
   (as when 7f2 staged it; the arm is wired now)". Keep each header's other claims (row sets, L4, AD-13) as they are.
2. Collect the scaffolding sites (code that only made sense while an arm was staged or a ref absent) in the journal
   under a heading "D3 follow-up list" with `file:line` and one line each; T4 files the issue.
3. Change no `it`/`describe` title or string literal; a stale title goes to the D3 list as a title.
4. `npx vitest run <every changed test file and every test that imports a changed helper>` (find importers with
   `grep -rl "<helper name>" src test`): pass, with the same test count as on the base (run the same command on the
   base in a scratch copy, or compare with the counts of a pre-edit run done first). `npm run typecheck`;
   `npx prettier --check` on the changed files; temporary commit `wip(staging-text-cleanup): t2`.

## Acceptance criteria

- Given each of B1-B11, B13, B14, C3-C17, then the journal holds one row with its verdict and the code read behind it.
- Given B13 and B14, then the headers say the rows reach the nested paths except `crossMinDeterministic()` and
  `parentGraphData` respectively, which only the ported suites reach.
- Given the changed test files, when run, then they pass with exactly the base's test counts.
- Given `git diff <base> -- src test`, then D4 check 1 holds for every changed line.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.
