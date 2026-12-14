<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the filters

**Context.** [D3](../decisions.md#d3), [D4](../decisions.md#d4). Planning saw all 82 rows (117 tests) pass without the
filters, built from the real enum.

**Read.** The five files below; `test/helpers/layered-loops-replay-ops.ts:58-82` (`strategyFactories`);
`test/helpers/layered-replay-factories.ts:174-195`; [assertions.md](../assertions.md).

**Write** (under `src/alg/layered/`). `intermediate/compaction/HorizontalGraphCompactor.test.ts`,
`intermediate/wrapping/WrappingRows.test.ts`, `intermediate/GraphTransformer.test.ts`,
`components/ComponentsCompactor.test.ts`, `intermediate/SelfLoopRouter.test.ts`.

## Steps

1. `HorizontalGraphCompactor`: remove `OTHER_UNPORTED_ARMS`, `needsOtherArm`, `skipped` and `planNames`; replay every row in
   both describes; count 69 scenarios of 128 rows. Drop the `factoriesWith` map. Keep the class import: the twin hook targets it.
2. `WrappingRows`: the same with `UNPORTED_ARMS`. Keep `RECORDED` and one total of 143. Remove the `factories` map, the
   `injected` map and the patched `IntermediateProcessorStrategy.prototype.create`, and retitle
   "the full/wrapping rows with the ported classes behind the enum arms".
3. `GraphTransformer`: remove `PORT_ROUTER`, `needsPortRouter`, `replayable` and `waitingForT6`; replay all 606 `models` rows
   and the 30 scenarios. Drop the `injected` map and the local factories. The module enters through the enum first (the E1
   comment at `:7`); keep that order if the shared factories do not.
4. `ComponentsCompactor`: remove `STAGED_ARMS`, `needsStagedArm`, `skipped` and, if unused, `planNames`.
5. Run the title diff. Check by row id that the 78 new compactor and wrapping tests cover exactly the rows and orders of
   `SelfLoopRouter`'s block "the rows earlier tasks skipped while arms were unported". Journal the result.
6. Only then remove that block from `SelfLoopRouter`, with its two arm lists, `WRAPPING_STOPS`, the transformer-map twin and
   the imports they leave unused. Replace its nine-arm injection by the enum, and correct the header.

A row that fails is stop 4.

## Acceptance

- Given the row ids of the ref, then each of the four files with a filter names every row of its stops in a test title.
- Given step 5, then the two sets of 78 are equal, and the journal says so before the block goes.
- Given the edited counts, then the journal has the old value, the new value and R1 for each.
- Given a probe that breaks one enum arm under test (temporary, for example `HORIZONTAL_COMPACTOR` returning an idle
  processor), then `HorizontalGraphCompactor.test.ts` fails. Remove the probe.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
