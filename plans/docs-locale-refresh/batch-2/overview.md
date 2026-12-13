<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: the 23 locales

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T2](T2-architecture-pages.md) | Row, paragraph and two counts in 23 architecture pages | inline | `docs-site/<l>/guide/architecture.md` | T1 | [x] |
| [T3](T3-java-foundations-pages.md) | The recorder sentence in 23 pages | inline | `docs-site/<l>/guide/java-foundations.md` | T1 | [x] |
| [T4](T4-hashes-and-read-back.md) | Read-back, then both `sourceHash` values | inline | both sets, the `sourceHash` line | T2, T3 | [x] |

T2 and T3 touch different files and could run in parallel; one agent does them in order ([D4](../decisions.md#d4)).
