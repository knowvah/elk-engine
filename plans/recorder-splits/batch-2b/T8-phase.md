<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: split `LayeredPhaseVectors` (2,786 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Script `tools/vectors/layered-phase-vectors.sh`: only `vc_run`.
- Sweep `tools/oracle/phase-sweep.sh`: stamp `:75`, launch `:99`: D4 form. No `--dump` mode. Its after-side is the
  heaviest run of the mission (8 min, one JVM near 800 % CPU): start it last, on a quiet machine.
- Line citations that move (T16 rewrites them; record the new file:line in the journal):
  `LayeredPhaseVectors.java:1217-1228` (`test/helpers/layered-phase-replay-ops.ts:113`,
  `layered-phase-replay-ops.test.ts:93`), `:1299-1300` (`layered-phase-replay-rows.ts:161`,
  `layered-phase-replay-rows.test.ts:121`, and `docs/architecture/alg-layered.md:351`), `:1489`
  (`layered-phase-replay-rows.test.ts:112`).

Acceptance: the procedure's criteria; the journal maps each cited line to its new `file:line`.
Observability N/A. Rollback: Reversible (revert).
