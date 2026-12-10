<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: baseline proof on the unedited recorder

## Context

#135 and [D5](../decisions.md#d5). Only a baseline taken before the edit can show that a later difference comes from
the edit. At planning both halves reproduced. T1 confirms them on the executor's machine state.

## Write-set

`plans/alg-common-hashcode-compile/decision-journal.md` (append). Scratch output goes only under `$TMPDIR`.

## Read-set

`tools/vectors/alg-common-vectors.sh` (whole file, 80 lines), `tools/vectors/AlgCommonVectors.java:355-380`,
`tools/vectors/vector-cache.sh` (`vc_inputs_digest`, `vc_run`).

## Steps

1. Check `uptime` (stop 6), then `java -version` (21.0.1 expected).
2. Without the flag, cache off:

   ```bash
   T="$(mktemp -d "$TMPDIR/achc-base.XXXX")"
   ELK_VECTORS_CACHE=off nice -n 10 tools/vectors/alg-common-vectors.sh "$T"
   cmp "$T/alg-common.json" test/golden/refs/java/alg-common.json
   ```

3. With the flag, cache off, into another fresh directory. The run must fail with the `:363` "incompatible types"
   error and write no `alg-common.json`:

   ```bash
   U="$(mktemp -d "$TMPDIR/achc-base-flag.XXXX")"
   JAVA_TOOL_OPTIONS="-XX:+UnlockExperimentalVMOptions -XX:hashCode=2" ELK_VECTORS_CACHE=off \
     nice -n 10 tools/vectors/alg-common-vectors.sh "$U"; echo "exit $?"
   ```

4. Record the base's inputs digest. In a subshell, source `tools/vectors/vector-cache.sh` with `ROOT` and `VECTORS_DIR`
   set as the script sets them, then print `vc_inputs_digest`.
5. Journal steps 1-4: the `using …` lines, the wall times, the exit codes and the error line.

## Acceptance criteria

- Given the unedited tree, when the script runs without the flag, then `alg-common.json` is `cmp`-identical to the ref.
- Given the unedited tree, when the script runs with the flag, then it exits non-zero with javac's `:363` error.
- Given either result going the other way, then stop 2 fires before any edit.

## Observability

N/A: no new observable operations.

## Rollback

Reversible: nothing is written outside the journal and `$TMPDIR`.
