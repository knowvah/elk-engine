<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: split the sweep, correct the prose

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-split-the-sweep.md) | Tests of the partition, the shared helper, four files, controls | inline | `test/helpers/` (2 files), `test/corpus/phase-sweep*` | — | [x] |
| [T2](T2-prose.md) | Runbooks, script header, `CONTRIBUTING.md`, two notes | inline | `docs/architecture/` (2 files), `tools/oracle/phase-sweep.sh`, `CONTRIBUTING.md`, `.agent-notes/` (2 files) | T1 | [x] |
