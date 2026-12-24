<!-- SPDX-License-Identifier: EPL-2.0 -->

# oracle-record-only-live (#216)

## Observation: a recorder edited after its last cached run is cold, whatever its refs say

- **Context**: Checking that every vector recorder stays warm after `build.sh --record-only`.
- **Finding**: `GraphvizLayouterVectors` had no cache entry for its committed sources, although its ref was current: the
  reruns after its last edit did not fill the cache, one of them because it ran with `ELK_VECTORS_CACHE=off`. Of the
  other 42 whole programs, 41 hit at planning; the probe did not reach `ElkjValidateVectors`, which hit later.
- **Impact**: Before using "everything hits" as evidence about the cache key, run each script once with the cache on.
  Otherwise a `recorded` line can mean an old edit and not a key defect.
- **Confidence**: High

## Observation: a record-only run makes the sweeps cold, not the vectors

- **Context**: `compound-sweep.sh` before and after a `--record-only` that changed only `builtAt`.
- **Finding**: The sweep recorded all 1,169 cases again with identical results. `compute_stamp` in 12
  `tools/oracle/*-sweep.sh` scripts hashes the whole manifest; the vector cache leaves `builtAt` out (#183).
- **Impact**: Expect every sweep to record again after `build.sh`, until #257 is fixed.
- **Confidence**: High for the compound sweep (run); Medium for the other 11 (read, not run)
- Superseded 2026-12 by oracle-identity-reader (#260): the stamps hash the manifest without `builtAt`, so a record-only
  run keeps the sweeps fresh.
