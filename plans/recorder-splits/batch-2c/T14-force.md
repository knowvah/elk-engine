<!-- SPDX-License-Identifier: EPL-2.0 -->

# T14: split `ForceVectors` (1,819 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Stack-frame test `startsWith("ForceVectors")`: every helper keeps the prefix.
- Script `tools/vectors/force-vectors.sh` writes `force.json` and `stress.json`; 48 s cold. Its `:90` comment cites
  the header of `LayeredCompoundVectors.java` (unchanged by T4).
- `FORCE_TRACE` (`:418`) is a diagnosis aid; it moves with its code.

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).
