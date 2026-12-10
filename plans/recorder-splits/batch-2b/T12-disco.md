<!-- SPDX-License-Identifier: EPL-2.0 -->

# T12: split `DiscoVectors` (1,880 lines, pinned)

Follow [split-procedure.md](../split-procedure.md).

- Stack-frame test `startsWith("DiscoVectors")`: every helper keeps the prefix.
- The flag check (`UNPINNED_ENV`, `:204`, `:302`) and `DISCO_UNPINNED=1` of `disco-vectors.sh:92`: start once into
  `$TMPDIR`, journal it.
- `test/architecture/canonical-nan.fitness.test.ts:126-129` uses `tools/vectors/DiscoVectors.java:1845` only as a
  synthetic offence in a self-check; it does not read the file. It stays as it is.
- `docs/architecture/alg-packing.md:148` says the packing recorders are copied from `DiscoVectors`: T16's.

Acceptance: the procedure's criteria. Observability N/A. Rollback: Reversible (revert).
