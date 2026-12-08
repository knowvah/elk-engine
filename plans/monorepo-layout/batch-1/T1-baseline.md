<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: pre-move baseline

## Context

Stop 1 and stop 7 compare against this baseline: the published tarball must not change, and the test count must
only move. Record it on the untouched tree before any edit.

## Write-set

- Create `plans/monorepo-layout/baseline/pack-manifest.json`
- Create `plans/monorepo-layout/baseline/dist-sha256.txt`
- Create `plans/monorepo-layout/baseline/gates.md`

## Read-set

- `package.json:35-46` (`files`, `exports`), `tools/release/pack-contents.ts`
- [decision-journal.md](../decision-journal.md) planning rows (baseline counts at planning)

## Steps

1. `npm run build`, then `npm pack --dry-run --json > $TMPDIR/pack.json`; write the sorted `[0].files[].path` array to
   `pack-manifest.json` (one path per line inside a JSON array, 2-space indent).
2. `shasum -a 256 dist/index.js dist/index.d.ts > dist-sha256.txt`. Also record whether `dist/index.js.map` `sources`
   hold relative paths (`../src/…`); journal it (T5's sourcemap risk).
3. Run the gate block of the [README](../README.md#quality-gates) except `codeql` and the docs pair (journal their
   status from planning; run them only if time allows) and write totals to `gates.md`: test files, tests, passed,
   skipped, failed; coverage four numbers; complexity result.
4. Commit: `chore(plans): record monorepo-layout pre-move baseline`.

## Acceptance criteria

- Given `main` at the mission base, when T1 runs, then `pack-manifest.json` lists every tarball path and
  `dist-sha256.txt` holds both hashes.
- Given the gate run, when it finishes, then `gates.md` holds its totals; any red gate is a known baseline in
  `decisions.md` with exact failing names (or a stop).

## Interface contract (consumed by T5, T8)

`pack-manifest.json`: JSON array of strings, sorted, paths as npm reports them (`dist/index.js`, `src/…`).
`dist-sha256.txt`: `shasum -a 256` output lines for `dist/index.js`, `dist/index.d.ts`.

## Observability / rollback

N/A — no new observable operations. Reversible (files under `plans/` only).
