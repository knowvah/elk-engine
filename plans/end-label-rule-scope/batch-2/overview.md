<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2: rewire and prove

One task. It switches the five runner sites to the scoped helper, then runs the evidence of D4 and triages under D5.
The evidence runs and the triage share the edits, so they are one unit.

| ID | Description | Agent | Writes | Depends On | Done |
| ---- | ---- | ---- | ---- | ---- | ---- |
| [T2](T2-rewire.md) | Five sites per D3; off and on suite; three sweeps; corpus off/on vs base; counts; D5 triage | inline | four `test/helpers/*.ts` runners, `tools/corpus/ts-layout-pipeline.ts` | T1 | [x] |
