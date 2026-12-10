<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2a: five layered recorders with a sweep

After T2. Write-sets are disjoint, so up to three tasks may run at once as subagents (D7); the orchestrator commits
each task alone and runs each sweep (procedure step 10) one at a time (the `phase` sweep, T8 in batch 2b, goes last of all). Every task follows
[split-procedure.md](../split-procedure.md).

| ID | Description | Agent | Writes (beyond the recorder's files) | Depends On | Done |
| -- | ----------- | ----- | ------------------------------------ | ---------- | ---- |
| [T3](T3-pipeline.md) | Split `LayeredPipelineVectors` | subagent or inline | `layered-pipeline-vectors.sh`, `tools/oracle/pipeline-sweep.sh` | T2 | [x] |
| [T4](T4-compound.md) | Split `LayeredCompoundVectors` | subagent or inline | `layered-compound-vectors.sh`, `tools/oracle/compound-sweep.sh`, `tools/arm-search/north-south/README.md` | T2 | [x] |
| [T5](T5-routing.md) | Split `LayeredRoutingVectors` | subagent or inline | `tools/oracle/routing-sweep.sh` | T2 | [x] |
| [T6](T6-order.md) | Split `LayeredOrderVectors` | subagent or inline | `tools/oracle/order-sweep.sh`, `tools/arm-search/instrument.sh`, `tools/arm-search/{README.md,barycenter/README.md,model-order/README.md}`, `tools/arm-search/model-order/order-recorder-candidates.patch` | T2 | [x] |
| [T7](T7-placement.md) | Split `LayeredPlacementVectors` | subagent or inline | `tools/oracle/placement-sweep.sh` | T2 | [x] |

`tools/arm-search/README.md` names `LayeredCompoundVectors` too, but only T6 writes it: T4 reports any needed wording
to the orchestrator, which folds it into T6 or T16.

Subagent brief: the task file, [split-procedure.md](../split-procedure.md), the tool README under
`$TMPDIR/pm143/tool/`, decisions D2-D4, AD-13 and the "Tests are immutable" rule, the write-set, and "Return only the
journal rows and the changed-file list — no preamble, no trailing summary." Model `sonnet`, effort `high`.
