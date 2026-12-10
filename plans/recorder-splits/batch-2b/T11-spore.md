<!-- SPDX-License-Identifier: EPL-2.0 -->

# T11: split `SporeLayoutVectors` (2,053 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Stack-frame test `startsWith("SporeLayoutVectors")`: every helper keeps the prefix.
- The flag check (`UNPINNED_ENV`, `:228`, `:331`) and the `SPORE_UNPINNED` evidence mode of
  `spore-layout-vectors.sh:94` keep working: run the script once with `SPORE_UNPINNED=1` into `$TMPDIR` and journal
  that it starts (its output is not a ref).
- `docs/architecture/alg-packing.md:408` cites `SporeLayoutVectors.java:1870-1877`: journal the new `file:line` for
  T16.
- Script: only `vc_run`; 68 s cold, the longest of the short recorders.

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).
