<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: oracle identity in the sweep summary

## Context

`sweep.ts:459-473` writes `summary.json` as `{ elkCommit, modelsCommit, cases, wallMs, parseErrors }`. `elkCommit` is
the repo pin, not what the oracle was built from, and the patch series is not recorded anywhere. The two readers build
the same directory path and read whatever is there:

- `parity-report.ts:327-339`, `buildReport`;
- `ts-layout-pipeline.ts:118-131`, `resolveSweepDir`, used by `ts-layout-compare.ts:201-226`, `executeSharded`.

Every other oracle cache stamps with `cat oracle-build.json` (for example `phase-sweep.sh:73-81`), so only this cache
lacks it.

## Task

Follow [D2](../decisions.md#d2) and [D3](../decisions.md#d3), test first:

1. **Red.** Write `test/corpus/sweep-oracle.test.ts` against the not-yet-existing module, then run it and journal the
   failure. Cover:
   - `oracleIdentityOf`: a valid `oracle-build.json` text (use the real shape: `commit`, `patches`, `jdk`, `builtAt`,
     `jars`) gives exactly `{ commit, patches }`, and the extra fields are dropped. A missing or non-string `commit`
     throws the commit message, and a missing `patches` or a non-string element throws the patches message.
   - `assertSweepOracle`:
     - a `summary.json` text with a matching `oracle` passes (returns `undefined`);
     - no `oracle` field throws the "records no oracle" message, and so does the pre-#139 shape (the five fields only);
     - a malformed `oracle` (not an object, a non-string commit, a non-array patches) throws the same message;
     - another commit throws, and the message names both commits;
     - a patch list that is one shorter (the 0001-0003 vs 0001-0004 case of #139) throws, naming both lists;
     - the same patches in another order throw (order is part of the series).
   - `ORACLE_BUILD_FILE` equals `'oracle-build.json'`.

   Use named constants for the commit and patch names (DRY in tests). Each assertion checks the exact message or
   value, never only "throws".
2. **Green.** Write `tools/corpus/sweep-oracle.ts`: SPDX header, JSDoc citing #139, no Node built-ins (pure). It must
   pass `npx tsx tools/complexity/check.ts`.
3. **Writer.** In `executeSweep`, read `path.join(resolveOracleDir(), ORACLE_BUILD_FILE)` before
   `runSweep`, through `oracleIdentityOf`. Throw when `identity.commit !== elkCommit`, with the remedy "run
   tools/oracle/build.sh". Add `oracle: identity` to the object passed to `writeOutputs`. Change nothing else in
   `sweep.ts`.
4. **Readers.**
   - `parity-report.ts` `buildReport`: read `oracle-build.json` once, and call
     `assertSweepOracle(<summary.json text>, oracleIdentityOf(<oracle-build text>))` right after `sweepDir` is computed,
     before `results.jsonl` is read. Then pass the same `summary.json` text to `parseSummary`. Import
     `ORACLE_BUILD_FILE` from `sweep-oracle.ts` and drop the local constant (`:66`). `parsePatches` and its tests stay.
   - `ts-layout-compare.ts` `main` (inside `v8 ignore`): compute the sweep dir with
     `resolveSweepDir(repoRoot(), parseArgs(argv).sweepDir, process.env[ORACLE_DIR_ENV], REPO_ROOT)`, and the oracle dir
     the way `resolveSweepDir` does: `ORACLE_DIR_ENV` when it is non-empty, else
     `path.resolve(REPO_ROOT, DEFAULT_ORACLE_RELATIVE)`. Both constants are exported from `tools/corpus/census.ts:51-52`.
     Then call `assertSweepOracle` on `<sweepDir>/summary.json`, then call `executeSharded` as today. Leave
     `ts-layout-pipeline.ts` unchanged.
5. **Prove the refusal live.** Do this before T2, and journal both outputs. With the stale cache still in place:
   - `npx tsx tools/corpus/parity-report.ts --ts-summary <any>` exits 2 with "records no oracle". Any existing TS
     summary file works, because the assert runs first. If none exists, pass `/dev/null` and check the message order.
   - `npx tsx tools/corpus/ts-layout-compare.ts --algorithms box` exits 2 with the same message, before any case runs.

## Write-set

- `packages/elk-engine/tools/corpus/sweep-oracle.ts` (create)
- `packages/elk-engine/test/corpus/sweep-oracle.test.ts` (create)
- `packages/elk-engine/tools/corpus/sweep.ts` (`executeSweep` and imports)
- `packages/elk-engine/tools/corpus/parity-report.ts` (`buildReport`, imports, the `ORACLE_BUILD_FILE` constant)
- `packages/elk-engine/tools/corpus/ts-layout-compare.ts` (`main` and imports)
- `plans/sweep-cache-oracle-identity/decision-journal.md` (append)

## Read-set

- `tools/corpus/sweep.ts:439-473`, `tools/corpus/parity-report.ts:40-66,115-148,299-375`
- `tools/corpus/ts-layout-pipeline.ts:110-131`, `tools/corpus/ts-layout-compare.ts:199-249`
- `test/corpus/parity-report.test.ts:280-300` (the existing style for these parsers)
- `~/git/knowvah/elk-oracle/oracle-build.json` (the real shape)

## Interface contracts

T2 consumes `summary.json` with this shape:

```ts
{ elkCommit: string; modelsCommit: string; cases: number; wallMs: number; parseErrors: string[];
  oracle: { commit: string; patches: string[] } }
```

`oracle.patches` is in `oracle-build.json` order.

## Acceptance criteria

- Given a `summary.json` without `oracle`, when `assertSweepOracle` runs, then it throws, naming the missing field and
  `tools/oracle/sweep.sh`.
- Given a sweep summary with patches 0001-0003 and a live oracle with 0001-0004, when `assertSweepOracle` runs, then it
  throws, naming both lists.
- Given the stale cache at the end of T1, when `parity-report.ts` or `ts-layout-compare.ts` runs, then each exits 2
  with the refusal before reading `results.jsonl` (journaled).
- Given the existing test files, when T1 is done, then `git diff <base> -- packages/elk-engine/test` shows only the new
  `sweep-oracle.test.ts`, and `npx vitest run test/corpus` passes.

## Quality bar

The README's T1 gates. No `any`. Boundary validation in `sweep-oracle.ts` only (security: input validation at the
boundary). Error messages state what happened and the remedy (error-handling).

## Observability

N/A: no new observable operations. CLI error messages on stderr are the user-facing signal.

## Rollback

Reversible: revert the commit. A sweep that has the extra `oracle` field is still read by the old code, because
`parseSummary` drops unknown fields.
