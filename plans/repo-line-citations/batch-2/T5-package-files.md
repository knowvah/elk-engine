<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: package comments, data-file prose and the recorder

**Context.** [D1](../decisions.md#d1), [D5](../decisions.md#d5). Comment and free-text edits only; no code token changes.

**Read.** Each site's comment; the cited TypeScript; `docs/architecture/elk-upgrade.md` § 7 row of
`nodespacing-site-vectors.sh`.

**Write.** The 12 files below; `plans/repo-line-citations/decision-journal.md`. The ref must come out unchanged.

## Sites

| File | Line | Cites | State |
| ---- | ---- | ----- | ----- |
| `src/alg/layered/InteractiveLayeredGraphVisitorChains.ts` | 25 | `SortByInputModelProcessor.ts:128-131` | right |
| `src/alg/layered/intermediate/LabelDummyInserterSites.test.ts` | 3 | `LabelDummyInserter.ts:152` | right |
| `src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts` | 117 | `LabelDummySwitcherSpaceEfficient.ts:118` | right (`let widestLayerWidth = -1`) |
| `src/alg/layered/intermediate/LabelManagementProcessorSites.test.ts` | 3 | `LabelManagementProcessor.ts:147,179` | right |
| `test/helpers/layered-placement-replay-dump.ts` | 6 | `src/core/math/ElkMargin.ts:18` | right |
| `tools/arm-search/barycenter/README.md` | 11-15, 57, 72, 83, 84 | 10 sites (`AbstractBarycenterPortDistributor.ts:272`, `ModelOrderBarycenterHeuristic.ts:79`, `:181`, …) | `:83` stale (`ForsterConstraintResolver.ts:253-280` → from `findViolatedConstraint`), rest right |
| `tools/arm-search/barycenter/generate.ts` | 8 | `ForsterConstraintResolver.ts:340 if[0]` | right |
| `tools/arm-search/model-order/README.md` | 15-18 | `ModelOrderNodeComparatorHelperDummies.ts:172`, bare `:170`, `:175`, `:178` | right; keep the Java lines (`:440`, `:456`) |
| `tools/arm-search/north-south/README.md` | 11-14 | the two routing strategies `:38`, `:58` | right |
| `tools/codeql/accepted.json` | 48 | `src/java/lang/Int64.ts:71` in a `reason` | right (`Int64.shl`) |
| `tools/coverage-gate/baseline.json` | 554 | `ComponentsCompactor.ts:170` in a `note` | right |
| `tools/vectors/NodespacingSiteVectors.java` | 65-92 | 8 sites into `*.test.ts` | `:66`, `:74`, `:92` stale, `:80`, `:83`, `:87` range end cut short (#222); cite test titles |

`NodespacingSiteVectors.java`: name the test by its `it(...)` title (and `describe` where two files share a name: the
`LabelPlacer.test.ts` of `nodespacing/internal/algorithm`). Edit in place: the file keeps its line count and no line
outside the header comment changes (D5). Do not rewrap.

`accepted.json`: only the `reason` text; `rule`, `file` and `fingerprint` stay, so `npm run codeql` still matches it.

## Steps

1. Edit the sites; `npx tsc --noEmit`; the fitness test lists nothing (T1's tree check green now, with T3 and T4 done).
2. `wc -l` of the Java file equals its line count at the base; `git diff --stat` shows the same insert and delete count.
3. Wait for `uptime` ≤ 12. From `packages/elk-engine/`, detached under `nice -n 10`, with
   `REFS="$PWD/test/golden/refs/java"`: `tools/vectors/nodespacing-site-vectors.sh "$REFS"`. Journal exit code, time
   and that it ran cold (not a cache hit). `git status --short test/golden/refs/` prints nothing.

## Acceptance

- Given the edited Java, when the script runs, then it exits 0, is not a cache hit, and
  `git diff --exit-code -- test/golden/refs/` is empty; a changed ref is stop 3.
- Given `accepted.json`, when `npm run codeql` runs in T7, then the entry still accepts its finding.
- Given all of batch 2, when `repo-ts-citations.fitness.test.ts` runs, then every test passes.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run` on the three edited `src/**/*.test.ts` files (green, unchanged).
**Observability:** N/A, no new observable operations. **Rollback:** Reversible.
