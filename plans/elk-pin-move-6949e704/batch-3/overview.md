<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: re-record and triage

Two lanes (D5). T4 runs for hours; T5 runs beside it, one JVM job at a time. Batch 4 may start once T5 is done.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T4](T4-elkj-lane.md) | `elkj-vectors.sh`, detached | inline | the six `graph-json-text-*.json` refs | T3 | [x] |
| [T5](T5-rerecord-and-triage.md) | Every other recorder and regen script; triage | inline | `test/golden/refs/**`, corpus files, recorders under tool-side rules | T3 | [x] |
