<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: translation rule and conformance record

**Owner:** orchestrator. **Budget:** 10 min. **Needs:** T1 (the names it produced). Paths are rooted.

## Write-set

- `docs/translation-rules.md` (§ 6.10, row at `:601`)
- `docs/conformance.md` (§ Temporary gaps, **Behavioural divergences**, `:2983`)
- this mission's `decision-journal.md`

## Steps

1. Edit row 601 per [D5](../decisions.md#d5-the-records). Keep the row inside the table, and let prettier re-pad the
   columns.
2. Add the conformance bullet per D5, citing #191 and the D4 probe line for the anonymous `IProperty`.
3. Run `npx prettier --check docs/translation-rules.md docs/conformance.md`. Also run
   `npx vitest run packages/elk-engine/test/architecture`, which checks the citations in docs.
4. Commit: `docs(rules): record the iproperty brand of the equals rule`.

## Acceptance criteria

- Given `docs/translation-rules.md`, when searched for "Until #191", then nothing is found, and row 601 names
  `isIPropertyInstance` and `IPROPERTY_BRAND`.
- Given `docs/conformance.md`, when `git diff` runs, then the only change is one added bullet under Behavioural
  divergences.
- Given the architecture fitness tests, when they run, then they pass.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: revert the commit.
