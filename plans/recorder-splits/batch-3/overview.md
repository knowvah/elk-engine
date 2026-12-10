<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: docs, proof, close-out

Inline, in order, after every split task of batches 1-2c is committed or declined.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T16](T16-docs.md) | Runbook § 7.1, algorithm docs, moved line citations; the shared-`Dump` follow-up | inline | docs, 5 TS comment lines, `dot-vectors.sh` header | T2-T15 | [x] |
| [T17](T17-proof.md) | Every cached script once, `java-vectors.sh`, sweep consumer tests, gate 7 | inline | journal | T16 | [x] |
| [T18](T18-close-out.md) | Queue gates 1-7, roadmap, agent notes, summary, squash | inline | `plans/roadmap.md`, `.agent-notes/recorder-splits.md`, README summary | T17 | [x] |
