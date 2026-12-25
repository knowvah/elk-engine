<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the live run

One task: the steps depend on each other in order, and all of them write the shared oracle directory.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-live-run.md) | Warm the one cold program, `--record-only`, rerun all 29 scripts | inline | the journal; the oracle directory through scripts | — | [x] |
