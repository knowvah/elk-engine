<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: anchored cases, rerun, verdicts and proofs

One task. At the end, each new row has an anchored case (D5), and every row of `mutants.md` has a final verdict.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-anchored-and-rerun.md) | Anchored cases per new row; scratch rerun of every mutant; verdicts and D6 proofs | orchestrator, or `test-automator`/`typescript-pro` (sonnet) for the cases | `src/alg/layered/intermediate/unzipping/AlternatingLayerUnzipperSites.test.ts`; plan files (orchestrator) | T2 | [x] |

Gate: the kill suite is green on the worktree; `mutants.md` has no row with `survived` and an empty `verdict`.
