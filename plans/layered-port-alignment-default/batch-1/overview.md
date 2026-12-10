<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: repro, history and the fork issue

T1 builds the evidence in `fork-issue.md`; T2 files it. Sequential, inline. No commit per task: the mission squashes
to one commit in T4, so commit each task as a temporary commit (`wip(<task>): …`) to keep the tree clean.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-repro-and-history.md) | Search, shrink the repro on the oracle, history, port check | inline | `fork-issue.md`, journal | — | [x] |
| [T2](T2-file-fork-issue.md) | File the `knowvah/elk` issue; comment on #142 | inline | `fork-issue.md`, journal, GitHub | T1 | [x] |
