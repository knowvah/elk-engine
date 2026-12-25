<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: API reference and prose

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-reference.md) | A second typedoc run into `/reference/graphviz/` | inline | `tools/typedoc/*`, root `package.json` | T1 | [x] |
| [T4](T4-docs.md) | Correct the prose that says nothing is exported | inline | `docs/**`, `README.md`, `CLAUDE.md`, `CONTRIBUTING.md`, `PUBLISHING.md` | T2, T3 | [x] |
