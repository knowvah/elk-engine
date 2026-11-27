<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the direct NaN case

One task, orchestrator only. Depends on nothing.

| Task | Writes | Done when |
| ---- | ---- | ---- |
| [T1](T1-nan-case.md) | `src/alg/layered/intermediate/LabelDummySwitcherSpaceEfficient.test.ts` (new) | the case passes on the port, gates of the task green, journaled |

Interface output (consumed by T2): the file path and the exact `it` title(s), so T2 can name the case that kills M11.
