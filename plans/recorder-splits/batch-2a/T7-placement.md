<!-- SPDX-License-Identifier: EPL-2.0 -->

# T7: split `LayeredPlacementVectors` (3,034 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Script `tools/vectors/layered-placement-vectors.sh`: only `vc_run`.
- Sweep `tools/oracle/placement-sweep.sh`: stamp `:75`, launch `:99` (inline `JAVA_TOOL_OPTIONS=… java …
  --sweep`): D4 form. No `--dump` mode.
- `docs/architecture/alg-layered-placement.md:173` (single-file, line count) is T16's.

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).
