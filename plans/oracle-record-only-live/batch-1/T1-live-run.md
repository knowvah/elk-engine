<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the live `--record-only` and the warm rerun

Run commands from the repository root in one shell, or set the variables again.

```bash
E=packages/elk-engine; O="${ELK_ORACLE_DIR:-../elk-oracle}"; W="${TMPDIR:?}/rol"; rm -rf "$W"; mkdir -p "$W/warm" "$W/out" "$W/logs"
```

## Task

1. **Check the oracle.** `git -C "$O" status --porcelain` lists nothing but `census/`, `oracle-build.json`, `sweep/` and
   `vector-cache/`. Anything else is stop 1. Check `uptime`, and that no other session is recording
   (`pgrep -fl 'Vectors|Sweep'`).
2. **Warm the cold program** (D2): `nice -n 10 $E/tools/vectors/graphviz-layouter-vectors.sh "$W/warm"`. Expect
   `cache: GraphvizLayouterVectors recorded`, and `cmp` the output with `$E/test/golden/refs/java/graphviz-layouter.json`.
3. **Before-state of one sweep** (D6): run `nice -n 10 $E/tools/oracle/compound-sweep.sh` until it prints
   `compound sweep fresh`, and copy `$E/test/corpus/.compound-sweep/` to `$W/compound.before`.
4. **Record.** `cp "$O/oracle-build.json" "$W/before.json"`, then `$E/tools/oracle/build.sh --record-only`. Expect
   `existing oracle worktree verified` and exit 0. Compare the two files without `builtAt`; they must be equal:

   ```bash
   strip() { sed -E 's/"builtAt":"[^"]*",//' "$1"; }
   cmp <(strip "$W/before.json") <(strip "$O/oracle-build.json") && echo "only builtAt differs"
   ```

   <!-- Code review: this cmp also passes if both strip() calls fail or builtAt did not change. Revisit if this snippet is
   run unattended: assert that the two builtAt values differ and that the files are non-empty. -->

5. **Rerun the 28 short scripts,** one at a time, then `elkj` (D3):

   ```bash
   for s in $(grep -l 'vc_run' $E/tools/vectors/*-vectors.sh | grep -v '/elkj-vectors.sh$'); do
     n="$(basename "$s" .sh)"; rc=0; nice -n 10 "$s" "$W/out" >"$W/logs/$n.log" 2>&1 || rc=$?
     echo "$n rc=$rc $(grep '^cache: ' "$W/logs/$n.log" | tr '\n' ';')"
   done
   misses="$(grep -h '^cache: ' "$W"/logs/*.log | grep -vc ' hit$')"
   hits="$(grep -h '^cache: ' "$W"/logs/*.log | grep -c ' hit$')"
   echo "hits $hits, misses $misses"                         # hits 39, misses 0
   if [ "$hits" -eq 39 ] && [ "$misses" -eq 0 ]; then        # D3: a cold elkj run takes hours
     nice -n 10 $E/tools/vectors/elkj-vectors.sh "$W/out" >"$W/logs/elkj-vectors.log" 2>&1; echo "exit $?"
   else
     echo "stop 3: elkj-vectors.sh not started"
   fi
   ```

   Run `elkj` detached and poll it. Expect four more `hit`, `rows 281/0` and `rows 126/0`.
6. **Compare.** Every file in `$W/out` is `cmp`-identical to the ref of the same name, and there are 51 of them:

   ```bash
   n=0; for f in "$W"/out/*; do
     cmp "$f" "$E/test/golden/refs/java/$(basename "$f")" || echo "DIFF $f"; n=$((n + 1))
   done; echo "$n files"                                     # 51, and no DIFF line
   ```

7. **After-state of the sweep** (D6): run `compound-sweep.sh` again. It is expected to re-record, not to print `fresh`, and
   `results.jsonl` must be `cmp`-identical to the copy.
8. Journal each step: the `builtAt` values, the hit counts, the wall times, the sweep result.

## Write-set

`plans/oracle-record-only-live/decision-journal.md`; through the scripts only: `oracle-build.json` and `vector-cache/` in the
oracle directory, and `packages/elk-engine/test/corpus/.compound-sweep/`.

## Read-set

[decisions.md](../decisions.md) D1-D3; `packages/elk-engine/tools/oracle/build.sh` (`verify_worktree`, `write_manifest`);
the header of `packages/elk-engine/tools/vectors/vector-cache.sh`.

## Interface contracts

Output for T2 and T3: both `builtAt` values, the counts of step 5, the result of step 7.

## Acceptance criteria

- Given a clean worktree, when `build.sh --record-only` runs, then it exits 0 and only `builtAt` differs.
- Given the new `builtAt`, when all 29 scripts run, then 43 whole programs hit and the row programs print `rows 281/0` and
  `rows 126/0`.
- Given their outputs, when each is compared with its ref, then all 51 are byte-identical.
- Given the new `builtAt`, when `compound-sweep.sh` runs, then its result file is unchanged.

## Observability

N/A — no new observable operations.

## Rollback

Reversible. No tracked file changes outside `plans/`.
