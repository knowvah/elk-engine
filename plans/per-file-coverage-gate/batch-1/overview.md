<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the check and the classification

Sequential, inline. Commit each task as `wip(<task>): …`; T7 squashes.

| ID                                 | Description                                       | Agent  | Writes                                                             | Depends On | Done |
| ---------------------------------- | ------------------------------------------------- | ------ | ------------------------------------------------------------------ | ---------- | ---- |
| [T1](T1-check.md)                  | `check.ts`: compare, validate, report; its tests  | inline | `tools/coverage-gate/check.ts`, `test/coverage-gate/check.test.ts` | —          | [x]  |
| [T2](T2-classify.md)               | Classify the 87 low files outside `alg/layered`   | inline | `classification.md`                                                | —          | [x]  |
| [T3](T3-classify-layered.md)       | Classify the 64 low files of `alg/layered`        | inline | `classification.md`                                                | T2         | [x]  |
| [T4](T4-follow-ups.md)             | File the follow-up issues                         | inline | GitHub, `classification.md`                                        | T3         | [x]  |
