<!-- SPDX-License-Identifier: EPL-2.0 -->

# T13: split `RectPackingVectors` (1,829 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Stack-frame test `startsWith("RectPackingVectors")`: every helper keeps the prefix.
- One static block; `MAX_BYTES` size guard (header `:113`); the flag check (`:189`, `:278`) and
  `RECTPACKING_UNPINNED=1` of `rectpacking-vectors.sh:99`: start once into `$TMPDIR`, journal it.
- The script needs `$ELK_MODELS_DIR` (runbook § 7.1).

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).
