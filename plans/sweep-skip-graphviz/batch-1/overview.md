<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: the plan and the report section

T2 uses T1's module and edits a file T1 also edits, so they run in order.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T1](T1-plan.md) | Share the algorithm list, skip Graphviz in the retarget plan | inline | `tools/corpus/{oracle-algorithms,sweep,parity-report}.ts`, `test/corpus/{oracle-algorithms,sweep}.test.ts` | — | [x] |
| [T2](T2-report-section.md) | The report section that explains the empty rows | inline | `tools/corpus/parity-report.ts`, `test/corpus/parity-report.test.ts` | T1 | [x] |
