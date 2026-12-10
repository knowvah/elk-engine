<!-- SPDX-License-Identifier: EPL-2.0 -->

# T3: split `LayeredPipelineVectors` (3,766 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Script `tools/vectors/layered-pipeline-vectors.sh`: only `vc_run` (line 113). The header recipes at lines 6-8 and
  18 (`java … LayeredPipelineVectors.java --plan-dump …`) no longer compile after the split: add a `--plan-dump`
  pass-through through `jp_run` (as `layered-loops-vectors.sh` did in #50; check the program's `main` for the
  modes it takes) and reword the header. Try the pass-through once; journal the command.
- Sweep `tools/oracle/pipeline-sweep.sh`: stamp at `:76` (`cat … "$PROGRAM"`), launch at `:91` (`java -cp "$cp"
  "$PROGRAM" "$@"`): D4 form. It has `--dump` (T1 cases).
- Static blocks: 1. The `MAX_BYTES` field (`:191`) reads `PIPELINE_CAP_MB` and calls `parseLongArg`; keep the
  helper it calls initialized before it (the chain order does this when both stay in file order).
- `test/golden/algorithm-refs.test.ts:261` and `test/corpus/pipeline-sweep.test.ts` name the file in prose only.

Acceptance: the procedure's criteria; and `layered-pipeline-vectors.sh --plan-dump <args>` prints the plan line.
Observability N/A. Rollback: Reversible (revert).
