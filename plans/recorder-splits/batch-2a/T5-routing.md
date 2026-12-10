<!-- SPDX-License-Identifier: EPL-2.0 -->

# T5: split `LayeredRoutingVectors` (3,104 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Script `tools/vectors/layered-routing-vectors.sh`: only `vc_run` (`:112`).
- **Second program.** `tools/oracle/routing-sweep.sh` compiles `$RECORDER` (`LayeredRoutingVectors.java`) and
  `$PROGRAM` (`LayeredRoutingSweep.java`, 408 lines, its own entry) with `javac` (`:91`) and stamps both (`:78`).
  After the split: compile `jp_sources "$RECORDER"` plus `$PROGRAM`, and stamp every one of those sources plus
  `$VC_JAVA_PROGRAM`. `LayeredRoutingSweep.java` is not moved or split. Its references
  `LayeredRoutingVectors.<member>` still resolve when the member moved to a superclass (inherited statics and member
  types are reachable through the subclass name); confirm with the compile and journal any qualifier it needed.
- Sweep has `--dump` (T1 cases). Two refs: `layered-routing.json`, `layered-routing-steps.json`.
- `test/helpers/layered-routing-replay-ops.ts:154` names `callArg` in prose; no line number.

Acceptance: the procedure's criteria; and `routing-sweep.sh`'s compile of the recorder sources plus
`LayeredRoutingSweep.java` exits 0 with no new warning. Observability N/A. Rollback: Reversible (revert).
