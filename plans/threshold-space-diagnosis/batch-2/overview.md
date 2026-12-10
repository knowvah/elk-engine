<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: reach check of both sites over the layered sweeps

| Task | File | Writes | Depends on |
| ---- | ---- | ---- | ---- |
| T2 | [T2-reach-check.md](T2-reach-check.md) | `plans/threshold-space-diagnosis/{diagnosis,decision-journal}.md`; scratch edit of `ThresholdStrategySimpleThresholdStrategy.ts`, restored | — (runs after T1 in the same session) |

Exit: `diagnosis.md` § "Reach" lists every hit for `:395` and `:403` with its JVM confirmation, and
`git diff --exit-code 0569fc8f -- src/` is empty. Commit: `docs(plans): record the threshold strategy reach check`
(temporary; squashed at T4).
