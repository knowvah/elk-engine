<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: pins, docs, close-out

Sequential, inline, after batch 1.

| ID                       | Description                                  | Agent  | Writes                                                | Depends On | Done |
| ------------------------ | -------------------------------------------- | ------ | ----------------------------------------------------- | ---------- | ---- |
| [T3](T3-pin-tests.md)    | Pin the `NaN` ports and the throw            | inline | two test files                                        | T1, T2     | [x] |
| [T4](T4-docs.md)         | Name the fork issue; 27 to 26                | inline | `docs/conformance.md`, `docs/architecture/alg-packing.md` | T2     | [x] |
| [T5](T5-close-out.md)    | Gates, roadmap, notes, squash, #108 comment  | inline | `plans/roadmap.md`, `.agent-notes/…`, this brief      | T3, T4     | [x] |
