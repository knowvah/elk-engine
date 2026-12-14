<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the detectors

**Context.** [D4](../decisions.md#d4). None of these can fire: no source throws "ported in mission", and no `create()` throws
`UnsupportedOperationException`.

**Read.** The seven files below; `test/helpers/layered-replay-factories.ts:174-195` (`STRICT_ROUTING_PHASE_FACTORIES`, which
equals the local factories once the injection is gone).

**Write** (under `src/alg/layered/`).

| File | Remove |
| ---- | ------ |
| `intermediate/LabelDummyInserterReplay.test.ts` | `PORTED_LATER`, `processorsOf`, `unportedMember`, `INJECTED`, `routerOf`, the local phase switch. Keep `withProcessor` and the two cases; retitle "builds the two classes under test for their staged enum names" |
| `intermediate/LabelDummyInserter.test.ts`, `intermediate/LabelDummyRemover.test.ts` | the `context.skip()` and the stale header sentences |
| `intermediate/LabelDummySwitcher.test.ts` | the second copy of the same, `it.skipIf`, the `blocked` test, the filter in the idle case |
| `intermediate/EndLabelPreprocessor.test.ts` | `STAGED_MESSAGE`, `available`, `staged`, `runnable`, `INJECTED`. Keep the reversed post-processor and `underEa` |
| `DebugUtilLogged.test.ts` | the `vi.mock`, `STOP_MARKER`, `NOT_PORTED`, `prefixOf`, `stopped`: compare the whole recording |
| `components/ComponentsProcessor.test.ts` | `passThrough`, `isWired`, `needsPendingRouter`, `processorsOf`, the `try` in `createProcessor`, `it.skipIf` |

Correct each header: it should say what the file replays and how the plan is built. Past staging may go.

## Acceptance

- Given the seven files, then every test title that ran on the base still runs, apart from the retitled case and the
  `blocked` test.
- Given the `DebugUtilLogged` rows, then each of the 7 recordings is compared in full.
- Given `LabelDummySwitcher`'s idle case, then it looks at all 85 rows and still finds a difference.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
