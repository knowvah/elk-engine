<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: record the rows

Each task leaves its own tests green, so a ref and the list that names its rows change in one commit. T2 is a pure move with its own proof
(the ref does not change); T3 builds on it.

| ID                                  | Description                                         | Agent  | Writes                                                                      | Depends On | Done |
| ----------------------------------- | --------------------------------------------------- | ------ | --------------------------------------------------------------------------- | ---------- | ---- |
| [T1](T1-order-rows.md)              | Six order rows, the ref, two lists                  | inline | order recorder, `layered-order.json`, two tests                           | —          | [x]  |
| [T2](T2-move-site-table.md)         | Move the compound site table into its own helper    | inline | compound recorder                                                           | —          | [x]  |
| [T3](T3-compound-rows.md)           | Four compound rows, the ref, one list, arm entries  | inline | compound recorder, `layered-compound.json`, twins test, arm table         | T2         | [x]  |
| [T4](T4-arm-check.md)               | Arm table of the order rows; per-row check of all ten | inline | `compound-site-arms.mjs`, `layered-order-search-arms.json`, order test | T1, T3     | [x]  |
