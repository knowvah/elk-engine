<!-- SPDX-License-Identifier: EPL-2.0 -->

# T17: the whole-mission proof (D6)

## Write-set

`plans/recorder-splits/decision-journal.md`; `$TMPDIR`; the local sweep dirs.

## Steps

1. **Cached scripts.** Every `tools/vectors/*-vectors.sh` that sources `vector-cache.sh` (list it with
   `grep -l vector-cache.sh`; 26 at #50, re-count, R1), one at a time under `nice -n 10` and the load-gate loop,
   into `test/golden/refs/java` itself (as runbook § 7 does), except `elkj-vectors.sh`: its row programs key on the
   salt only and are untouched by this mission; run it last and journal `rows n/0` and the whole programs, or, if
   its salt moved, start it as the runbook's detached lane and wait for it with 9-minute polls. Journal every
   `cache:` line: a split recorder must say `recorded`, never `hit`.
2. `tools/vectors/java-vectors.sh test/golden/refs/java` once (no cache).
3. `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` is empty, and `git status --porcelain
   packages/elk-engine/test/golden/refs/` is empty. Anything else: stop 3.
4. Each sweep whose recorder was split: its dir is from the after-side run (procedure step 10). Run its consumer test
   on the real dir (`npx vitest run test/corpus/<x>-sweep.test.ts`), plus `loops-sweep.test.ts` as the control.
   Journal pass counts.
5. If any after-side run of step 10 was skipped or taken before a later edit of that recorder, run it now and `cmp`.

## Acceptance criteria

- Given every cached recorder script, when each runs once, then each split program's `cache:` line says `recorded`
  and no ref changes.
- Given gate 7, then the diff over `test/golden/refs/` against the base is empty.
- Given each split recorder's sweep, then its consumer test passes on a `results.jsonl` equal to the before-side.

## Observability

N/A. **Rollback:** Reversible (nothing committed but journal rows).
