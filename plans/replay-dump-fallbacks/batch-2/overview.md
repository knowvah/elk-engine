<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: retire the patches

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-retire-patches.md) | Remove the compound twin, narrow the patch module, move 59 importers | inline | `layered-compound-replay-dump.ts`, `layered-site-replay-dump.ts`, 59 importers, one comment in `layered-phase-replay-compare.ts` | T1 | [x] |

One task: the importers and the module they leave must change together.
