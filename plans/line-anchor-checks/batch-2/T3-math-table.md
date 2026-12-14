<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: the non-strict Math call-site table (#174 item 1)

**Context.** [D2](../decisions.md#d2).

**Read.** `test/architecture/math-call-sites.fitness.test.ts`; `docs/conformance.md:272-327`;
`docs/architecture/elk-upgrade.md:602-608`; `tools/repo-root.ts` (`REPO_ROOT`; `test/docs/elk-upgrade-runbook.test.ts` reads
a doc this way).

## Steps

1. **Red.** Add cases only; every existing assertion stays:
   - self-checks on literals: the scan gives the line of each call, also after a block comment of several lines and for
     two calls on one line; the table reader takes only rows of the `{#math-call-sites}` section; an inserted line makes
     the comparison name the cited line and the actual one;
   - the real comparison: the `(file, line, fn)` multiset of the table equals that of the scan, with messages that name
     `docs/conformance.md` and say that line numbers are corrected in row order. Assert 36 rows are read, so that a
     changed table format cannot pass empty (an inventory under R1).
   It must fail with the 21 cells below. Journal them.
2. **Green.** Correct the cells. Keep the row order and every other column:

| File | Function: cited → actual |
| ---- | ------------------------ |
| `alg/layered/intermediate/wrapping/BreakingPointInserter.ts` | `pow` 322 → 332 |
| `alg/layered/p5edges/splines/SplinesMath.ts` | `acos` 140 → 150; `cos` 219 → 229 |
| `alg/mrtree/intermediate/FanProcessor.ts` | `log10` 87 → 95 |
| `alg/radial/p1position/EadesRadial.ts` | `cos` 79 → 143; `sin` 80 → 144; `acos` 110 → 169 |
| `core/math/KVector.ts` | `cos`, `sin` 68 → 69; `asin` 294, 297, 300 → 295, 298, 301; `cos`, `sin` 352 → 353 and 353 → 354; `acos` 364 → 365 |
| `core/options/TopdownSizeApproximatorUtil.ts` | `pow` 59 → 60; `log` (two rows) 66 → 67; `exp` 67 → 68; `pow` 73 → 74, 79 → 80 |

   These are 23 rows. The two `KVector.ts:353` rows hold a `cos` and a `sin` call today, but not their own: their Java
   line is 444, the `y` line, which is at `:354`. So 21 cells name a line without the call, and two name the wrong call.
3. Check that `(file, fn, javaSite)` of the table still equals `math-call-sites.json` for all 36 rows, and that each
   corrected TypeScript line ports its Java line (read both for `KVector.ts` and `EadesRadial.ts`).
4. Text: the test's header no longer says "Line numbers are not pinned"; the section's intro says the test also holds
   the TS column; the `Math.*` row of `elk-upgrade.md` § 12 says a moved call fails too.
5. **Mutant.** Add a blank line at the top of `src/core/math/KVector.ts`, see the test fail, restore the file, and confirm
   with `git status`.

## Acceptance

- Given the uncorrected table, when the test runs, then it fails and names the stale cells.
- Given the corrected table, then the table and the scan agree on file, line and function for all 36 calls.
- Given an added line above a listed call, when the suite runs, then the test fails and names the cell to correct.
- Given the diff of the test file, then no existing assertion changed.

**Quality bar.** `npx tsc --noEmit`; `npx vitest run test/architecture/math-call-sites.fitness.test.ts test/docs`;
`npx prettier --check` on the changed docs. **Observability:** N/A, no new observable operations.
**Rollback:** Reversible.
