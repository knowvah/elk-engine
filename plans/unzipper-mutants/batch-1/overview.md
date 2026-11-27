<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: reach check, kill suite, mutant baseline

One task. At the end, the kill suite is a journaled file list found by evidence (D2), `mutants.md` has a `baseline`
for every row, and every survivor has a confirmed hint or a drafted D6 proof.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-baseline.md) | Throw-based reach run; scratch mutation baseline of A/S/V rows; optional oracle probe; classify survivors | orchestrator | `plans/unzipper-mutants/{mutants,decision-journal}.md`; scratch only under `$TMPDIR` | — | [x] |

Gate: the kill suite is green on the unmutated scratch copy and on the worktree. `git status --short` shows only
`plans/unzipper-mutants/`.
