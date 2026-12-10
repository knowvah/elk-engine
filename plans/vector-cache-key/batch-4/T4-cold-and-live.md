<!-- SPDX-License-Identifier: EPL-2.0 -->

# T4: the full cold run and the live warm proof

## Context

[D4](../decisions.md#d4). #183's last item: "A last full cold run of every `vc_run` recorder, with
`git diff --exit-code test/golden/refs/`, proves the new key changed no ref (queue gate 7)." The precedent is the
recorder-splits review (`plans/recorder-splits/decision-journal.md`, rows 127-131). There, 27 scripts ran one at a
time, `elkj` ran detached (12,054 s), and gate 7 came out empty.

## Write-set

- `plans/vector-cache-key/decision-journal.md` (append)
- Scratch only under `$TMPDIR` (runner scripts, logs, the warm-run output directory)
- Through `tools/oracle/build.sh --record-only` only: `~/git/knowvah/elk-oracle/oracle-build.json`

## Read-set

The 28 scripts: `grep -l 'vc_run' packages/elk-engine/tools/vectors/*-vectors.sh` (27 besides `elkj`).

## Steps

1. Check that `git status --porcelain` is empty and `HEAD` is T3's frozen tree. Check the oracle (README start step 4)
   and `uptime`.
2. **Cold, `elkj` first (the long pole).** From `packages/elk-engine/`:
   `nohup nice -n 10 bash -c 'JAVA_TOOL_OPTIONS="-XX:+UseSerialGC -Xmn3g -Xmx16g" tools/vectors/elkj-vectors.sh test/golden/refs/java; echo "exit $?"' >"$TMPDIR/vck-elkj.log" 2>&1 &`
   The heap flags are the runbook's (`docs/architecture/elk-json-text.md` § Cost); the salt leaves out their banner.
   Expect `ElkjRoundTripVectors rows 0/281`, `ElkjWriteVectors rows 0/126`, and the four whole programs `recorded`.
3. **Cold, the other 27**, one at a time in a detached runner that waits for `uptime` ≤ 12 before each and logs
   `<script> exit <n> <seconds>`, into `test/golden/refs/java`. Each whole program must print `recorded`. A `hit`
   here means a key did not move, and that would be a D1/D2 defect: diagnose it. Poll in ≤ 9 min foreground waits.
   Between polls, draft T5's roadmap section.
4. After both runners exit 0: `git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/` and
   `git status --porcelain packages/elk-engine/test/golden/refs/`. Both must be empty (gate 7; stop 4 otherwise).
5. **Live (a).** `cp ~/git/knowvah/elk-oracle/oracle-build.json "$TMPDIR/oracle-build.pre-record.json"`. Run
   `tools/oracle/build.sh --record-only`, then `diff` the two files. Only `builtAt` may differ (stop 5). Then rerun
   all 28 scripts into a fresh `W="$(mktemp -d)"` (no heap flags needed). Every whole program must print `hit` and
   every row program `rows <n>/0`. `cmp` each file in `$W` against `test/golden/refs/java/<same name>`. Journal the
   count of hits (42 whole, 2 row).
6. **Live (b), (c).** Append the line `// vector-cache-key T4 probe` to `tools/vectors/ElktLexerVectors.java`. Run
   `tools/vectors/elkt-vectors.sh "$(mktemp -d)"`: `ElktLexerVectors recorded`, the other three `hit`. Remove the
   line, then check `git diff --quiet`, and rerun once: all four `hit`.
7. Journal the rows: per script, the exit, the `cache:` lines and the wall time; gate 7; the `oracle-build.json` diff;
   the warm hit counts; the probe result; one entry directory name before (base salt) and after.

## Acceptance criteria

- Given T3's tree, when all 28 scripts run cold into `test/golden/refs/java`, then every program records, every
  script exits 0, and gate 7's diff is empty.
- Given a `--record-only` that changed only `builtAt`, when all 28 scripts rerun, then 42 whole programs hit, 2 row
  programs report `rows <n>/0`, and every output is `cmp`-identical to its ref.
- Given a comment line added to `ElktLexerVectors.java`, when `elkt-vectors.sh` runs, then only `ElktLexerVectors`
  records.

## Observability

The `cache:` stderr lines are the evidence. Keep every log under `$TMPDIR` until T5 has journaled it.

## Rollback

Reversible. No tracked file changes. `oracle-build.json` differs only in `builtAt`, which nothing keys on after D1:
`sweep-oracle.ts` reads only `commit` and `patches`.
