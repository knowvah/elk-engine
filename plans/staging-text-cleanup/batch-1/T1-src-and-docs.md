<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: production comments and architecture docs

## Context

Sites A1-A4, B12, C1, C2 and C18 of [sites.md](../sites.md), plus any `C19+` hit in `src/` production files or
`docs/`. The rule is [D1](../decisions.md#d1); the boundary is [D3](../decisions.md#d3) (comments and prose only).

## Write-set

`src/alg/layered/ElkLayeredTestExecutionState.ts`, `src/alg/layered/DebugUtil.ts`,
`src/alg/layered/p5edges/orthogonal/OrthogonalRoutingGenerator.ts`,
`src/alg/layered/intermediate/IntermediateProcessorStrategy.ts`,
`src/alg/layered/compound/CompoundGraphPreprocessorSections.ts` (comment lines only);
`docs/architecture/alg-layered.md`, `docs/architecture/alg-layered-placement.md`, and
`docs/architecture/alg-layered-{labels,loops,pipeline}.md` only where C18's check finds a stale line; the journal.

## Read-set

`src/alg/layered/ElkLayered.ts:240-260`, `src/alg/layered/DebugUtil.ts:75-95`,
`src/alg/layered/intermediate/IntermediateProcessorStrategyCreate.ts`, `src/alg/layered/compound/CompoundGraphPreprocessor.ts:50-56`,
`src/alg/layered/intermediate/HyperedgeDummyMerger.ts` (for B12: whether the placement recorder still refuses rows
with it, `tools/vectors/LayeredPlacementVectors.java` header), `plans/layered-compound/unreached.md` (H8 closure row
4.1 and 4.1a, for A4), `docs/architecture/alg-layered-compound.md:450-460`.

## Steps

1. For each site: read the code the text describes, write the true statement, journal `rewritten` with the old and new
   text in one row (or `kept` with the reason).
2. A1: `prepareLayoutTest` is ported and is the only writer (cite `ElkLayered.ts`). A2: drop "throws until mission 7f"
   (the call is implemented). A3: drop the `@staged 7f2` sentence (no marker, `staged-classes.json` `[]`). C1: every
   arm returns its class; the `IllegalArgumentException` of `valueOf` is the only throw. C2: the facade's `process`
   delegates to `processCompoundGraphPreprocessor`. A4 and B12: state the current recorder coverage within sites.md
   group A's bounds; B12 only after reading whether the placement recorder still refuses rows (journal the evidence).
3. C18: read each "What still throws" section; keep it when it describes Java-faithful throws or is already current.
4. `npm run typecheck`; `npx prettier --check` on the changed files; temporary commit
   `git -c commit.gpgsign=false commit -m "wip(staging-text-cleanup): t1"`.

## Acceptance criteria

- Given the five production files, when diffed against the base, then only comment lines differ (D4 check 1 on them).
- Given each of A1-A4, B12, C1, C2, C18, then the journal holds one row with its verdict and the code read that backs it.
- Given A4's new text, then it claims no reach of `parentGraphData`, `portPositions` or the `crossMinDeterministic()`
  arm by the `layered-compound.json` rows.

## Observability

N/A: no runtime behaviour changes.

## Rollback

Reversible: revert the squashed commit.
