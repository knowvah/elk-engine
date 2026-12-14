<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: diagnose

T1 finds the mechanism of item 1. T2 shows how far it reaches and what should happen. T3 closes item 2.

| ID                           | Description                                           | Agent  | Writes              | Depends On | Done |
| ---------------------------- | ----------------------------------------------------- | ------ | ------------------- | ---------- | ---- |
| [T1](T1-trace.md)            | Trace item 1 on the oracle                            | inline | `diagnosis.md`      | —          | [x]  |
| [T2](T2-reach.md)            | Reach, history and the expected behaviour             | inline | `diagnosis.md`      | T1         | [x]  |
| [T3](T3-components-nan.md)   | Confirm item 2 against eclipse-elk/elk#1249           | inline | `components-nan.md` | —          | [x]  |
