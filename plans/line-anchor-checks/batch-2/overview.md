<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: the Math call-site table

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T3](T3-math-table.md) | Check the TS column; correct 21 cells (#174 item 1) | inline | `math-call-sites.fitness.test.ts`, `docs/conformance.md`, `elk-upgrade.md` | — | [x] |

Independent of batch 1, but T2 also writes `docs/conformance.md`, so run it after T2.
