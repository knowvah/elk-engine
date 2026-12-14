<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: pin item 2

## Context

R2 says to pin the behaviour the port copies ([D6](../decisions.md#d6)). The expected values come from the oracle's output in T3, written down before the
port runs (AD-13).

## Task

1. Add one `describe` to `ComponentsCompactorAnchored.test.ts`. Build the graph of #148 item 2 as ELK JSON, lay it out with the real engine
   (`RecursiveGraphLayoutEngine`, not `layout()`: #195), and assert the size of the root, the finite coordinates, and exactly which coordinates are `NaN`.
2. Assert a control: the one-component variant (only `c.pS -> x`, x without a port) is finite, with the oracle's numbers.
3. The comment names #148, eclipse-elk/elk#1249, the oracle sha and `components-nan.md`, and says that the expected values change when the fix reaches the
   port, under a ruling.

## Write-set

`packages/elk-engine/src/alg/layered/components/ComponentsCompactorAnchored.test.ts` (additions only), the journal.

## Read-set

The file's header and helpers; `components-nan.md`; `SplineEdgeRouter.sites.test.ts:296-323` (a graph built from ELK JSON) and `:395-407`.

## Interface input

T3's list of `NaN` and finite coordinates.

## Acceptance criteria

- Given the graph of item 2, when the port lays it out, then the set of `NaN` coordinates equals the oracle's and the finite ones match within 1e-6.
- Given the control, then every coordinate is finite and matches the oracle.
- Given `git diff <base>` of the file, then no existing line changed, apart from imports.

## Quality bar

- `npx vitest run packages/elk-engine/src/alg/layered/components/ComponentsCompactorAnchored.test.ts` and `npm run typecheck` are green.
- A mismatch is stop 3, never a looser assertion.
- One commit: `test(layered): pin the nan layout of components compaction`.
- **Observability:** N/A, no new observable operations.
- **Rollback:** reversible (revert the commit).
