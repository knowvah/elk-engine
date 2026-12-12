<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the cache layer, tests first

## Context

[D1](../decisions.md#d1) (the salt part), [D2](../decisions.md#d2) (per-program inputs), [D3](../decisions.md#d3)
(tests; frozen files). #183 acceptance (a)-(c).

## Write-set

- `packages/elk-engine/tools/vectors/vector-cache.sh`
- `packages/elk-engine/test/vectors/vector-cache.test.ts` (create)
- `plans/vector-cache-key/decision-journal.md` (append)

## Read-set

- `packages/elk-engine/tools/vectors/vector-cache.sh` (whole file, 172 lines)
- `packages/elk-engine/test/vectors/java-program.test.ts:1-60` (stub harness) and `:246-320` (frozen salt tests)
- `packages/elk-engine/tools/vectors/java-program.sh` (`jp_run`, `jp_sources`)
- `packages/elk-engine/tools/oracle/build.sh:150-158` (the `oracle-build.json` form)

## Steps

1. Baseline: `npx vitest run test/vectors test/architecture` from `packages/elk-engine/`, and journal the counts.
2. **Red.** Write `test/vectors/vector-cache.test.ts` per D3 (a)-(f). Use a scratch `ROOT` with `tools/vectors/`,
   two programs with markers, one declared data file, one undeclared file, and a stub `java` on `PATH` that writes
   `<outDir>/<Program>.json` and logs its argv. Use a scratch `ELK_ORACLE_DIR` with an `oracle-build.json` in
   `build.sh`'s exact form, `builtAt` included. Drive `vc_init` and then `vc_run` through a driver file, as the frozen
   test does (no `bash -c`). Run the test and journal the failures: the expected red. For example, (a) fails today
   because `builtAt` is salted, and (c) because the whole tree is digested.
3. **Green.** In `vector-cache.sh`:
   - add D1's part kind to `vc_digest` and use it for `oracle-build.json` in `vc_salt`. Keep every other part and the
     order;
   - replace `VC_INPUT_DIRS` and the global `VC_INPUTS` with a marker reader and `vc_inputs_digest <path>…`. Compute
     the digest per whole program in `vc_run`, and validate the paths (D2 fail-closed). Row programs skip the marker;
   - every new step that can fail returns its status explicitly (the header's errexit note).
4. Run the frozen tests unchanged: `npx vitest run test/vectors/java-program.test.ts test/architecture/elk-pin.fitness.test.ts`.
   If one fails, stop 4.
5. Run `bash -n` and `shellcheck` on `vector-cache.sh`. Keep each new shell function short (a hook blocks over
   30 NLOC); the logic that needs `node` stays in `node -e` blocks as today.
6. Journal: the red list, the green counts, the frozen-test result, and one `vc_inputs_digest` call printed without a
   JVM. Commit (temporary, squashed at T5): `fix(vectors): salt without builtat and digest declared inputs only`.

## Acceptance criteria

- Given an entry recorded for `AVectors`, when only `builtAt` in `oracle-build.json` changes, then the next `vc_run`
  prints `cache: AVectors hit` and the stub `java` is not called.
- Given that entry, when `BVectors.java` or an undeclared file under `tools/vectors/` changes, then `AVectors` still
  hits. When `AVectors.java`, a file it declares, `commit`, `patches` or `jars` changes, then it prints `recorded`.
- Given a whole program with no marker, or with a declared path that does not exist, when `vc_run` runs, then it exits
  non-zero, prints one `error: vector-cache: <Program>: …` line, and never calls `java`.
- Given the frozen `java-program.test.ts` and `elk-pin.fitness.test.ts`, when run unchanged, then both pass.

## Observability

The existing stderr lines (`cache: <Program> hit|recorded|rows h/r|off`) are unchanged. The refusal line is new.

## Rollback

Reversible. Revert the commit. The old keys' entries are still on disk (never pruned), so a revert hits them again.
