<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: pin the behaviour in the port

## Context

The port copies the defect, and no test holds it ([D4](../decisions.md#d4)). These are characterisation tests: they pass
at once. If one fails, the port is wrong (stop conditions 3 and 4).

## Read-set

- `packages/elk-engine/src/core/util/ElkUtilSizing.test.ts:1-165` (helpers `sizedNode`, `sidedPort`, `locationOf`)
- `packages/elk-engine/src/alg/spore/ScanlineOverlapRemovalTest.test.ts:1-60` (provider registration, engine call)
- `packages/elk-engine/src/alg/common/spore/ScanlineOverlapCheckHandler.ts:108-112`
- T1's runs in `fork-issue.md`

## Write-set (under `packages/elk-engine/`)

- `src/core/util/ElkUtilSizing.test.ts`: add cases to `ElkUtil.resizeNode (5 arguments)`; edit no existing one.
- `src/alg/spore/OverlapRemovalLayoutProvider.sites.test.ts`: create, with the SPDX header.

## Steps

1. Write each expected value down from T1's oracle output or the Java arithmetic before running the port. Cite the Java
   method and `knowvah/elk#<N>` in a comment.
2. `resizeNode` on a 0 x 0 node, to a non-zero size, one port per side at (0, 0) without fixed constraints; a port at a
   non-zero position; and the same node with `FIXED_POS`.
3. The throw: build B's form with `sporeOverlap` inside and WEST ports (so the test needs only spore's provider, and
   `alg/spore` does not import `alg/layered`). Assert the class and the exact message.
4. The control: the same graph with `a` and `b` sized 1 x 1. Record its positions on the oracle first, then assert them.

## Acceptance criteria

- Given a 0 x 0 node with a free WEST port at (0, 0), when it is resized, then the port's y is `NaN` and its x is 0.
- Given the same node with `FIXED_POS`, when it is resized, then the WEST port stays at (0, 0).
- Given B's form, when it is laid out, then `IllegalStateException` "Invalid hitboxes for scanline overlap calculation."
- Given the sized control, when it is laid out, then every position equals the oracle's within 1e-6.
- Given `npx vitest run` on both files and `test/architecture`, then all pass.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: revert the commit.
