<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: the detectors inside the helpers

**Context.** [D1](../decisions.md#d1), [D5](../decisions.md#d5).

**Read.** `test/helpers/layered-pipeline-replay-names.ts:1-75, 130-146` and its test `:1-72`;
`layered-compound-replay-dump.ts:18-32, 74-77, 98-123, 246-251` and its test `:254-283`; `layered-site-replay.ts:30, 100-135,
183-200, 278-321`; `layered-site-replay-ops-transform.ts:94-112`; `src/alg/layered/LayeredSiteVectors.test.ts:18-80`.

**Write.** Those files.

## Steps

1. `layered-pipeline-replay-names.ts`: call `member.create()` directly and remove `created`, its import and the header
   sentences about a staged arm. Whether the `null` test in `addNames` still has a use is yours to check against `Creates`.
   In the test, remove `graphTransformerPorted` and the `skipIf`, and correct the header ("GraphTransformer itself is staged").
2. `layered-compound-replay-dump.ts`: import `CrossHierarchyEdgeComparator` statically. Remove `COMPARATOR_FILE`,
   `COMPARATOR_MODULE`, `ComparatorModule`, `loadPortedComparator`, `HAS_PORTED_COMPARATOR` and the `node:fs` import.
   `comparatorFor: null` still means "no sort". Correct the header's "THE COMPARATOR SEAM" and the option's JSDoc. Remove the
   `typeof` test.
3. `layered-site-replay.ts`: compare the `hierarchyAware` row as recorded; remove `stagedHierarchyAware`, `isPorted` and any
   constant left unused. `LayeredSiteVectors.test.ts`: `hierarchyAwareClasses()` equals `recorded`; the sentinel test goes.
4. The recording of `doLayout` / `doCompoundLayout` calls is live. Rename it after what it records (`stagedCalls`,
   `STAGED_METHODS`, `observeStagedCalls`, `stagedMethod`, the text `staged calls:`), and retitle
   `describe('staged hierarchy-aware classes')`.

## Acceptance

- Given a plan instance of every `IntermediateProcessorStrategy` member, then `planNames` names it as before (the existing
  cases, unedited apart from the `skipIf`).
- Given a probe that makes one `create()` arm throw `UnsupportedOperationException` (temporary), then the names test fails
  instead of leaving the member out. Remove the probe.
- Given each test file that imports `layered-compound-replay-dump.ts`, when it runs alone, then it passes (no module cycle).
- Given the title diff, then one `layered-compound-replay-dump` and one `LayeredSiteVectors` test are gone, and the rest are
  retitles.

**Quality bar.** README per-task gates. One commit. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
