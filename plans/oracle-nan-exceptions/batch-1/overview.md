<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: measure, then the `NaN` cases

T1 gives every later task its harness and its case list. T2 closes item 5 of #56.

| ID                       | Description                                   | Agent  | Writes                                        | Depends On | Done |
| ------------------------ | --------------------------------------------- | ------ | --------------------------------------------- | ---------- | ---- |
| [T1](T1-measure.md)      | Scratch harness; every case at the pin        | inline | `measurement.md`                              | —          | [x]  |
| [T2](T2-nan.md)          | M1 and M2: the `NaN` cases                    | inline | `mechanisms/M1-….md`, `mechanisms/M2-….md`    | T1         | [x]  |
