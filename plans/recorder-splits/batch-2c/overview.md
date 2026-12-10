<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2c: rectpacking, force, and the JDK recorder

After T2. Disjoint write-sets: up to three at once as subagents, under batch 2a's subagent brief
([batch-2a/overview.md](../batch-2a/overview.md)). Every task follows [split-procedure.md](../split-procedure.md).

| ID | Description | Agent | Writes (beyond the recorder's files) | Depends On | Done |
| -- | ----------- | ----- | ------------------------------------ | ---------- | ---- |
| [T13](T13-rectpacking.md) | Split `RectPackingVectors` | subagent or inline | — | T2 | [x] |
| [T14](T14-force.md) | Split `ForceVectors` | subagent or inline | — | T2 | [x] |
| [T15](T15-java.md) | Split `JavaVectors`; `java-vectors.sh` through `jp_run` | inline | `tools/vectors/java-vectors.sh` | T2 | [declined](../decision-journal.md) |
