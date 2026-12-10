<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2b: the phase recorder, the two unpinned recorders, spore and disco

After T2 (T9 and T10 also need T1's control rows to say equal). Disjoint write-sets: up to three at once as
subagents, under batch 2a's subagent brief ([batch-2a/overview.md](../batch-2a/overview.md)). The orchestrator runs
the phase sweep last of all, after every other split is committed. Every task follows
[split-procedure.md](../split-procedure.md).

| ID | Description | Agent | Writes (beyond the recorder's files) | Depends On | Done |
| -- | ----------- | ----- | ------------------------------------ | ---------- | ---- |
| [T8](T8-phase.md) | Split `LayeredPhaseVectors` | subagent or inline | `tools/oracle/phase-sweep.sh` | T2 | [x] |
| [T9](T9-site.md) | Split `LayeredSiteVectors` (unpinned) | subagent or inline | — | T1 control equal, T2 | [x] |
| [T10](T10-framework.md) | Split `LayeredFrameworkVectors` (unpinned) | subagent or inline | — | T1 control equal, T2 | [x] |
| [T11](T11-spore.md) | Split `SporeLayoutVectors` | subagent or inline | — | T2 | [x] |
| [T12](T12-disco.md) | Split `DiscoVectors` | subagent or inline | — | T2 | [x] |

A task whose control said different is marked `[declined]` here with a link to its journal row, and its recorder
is untouched.
