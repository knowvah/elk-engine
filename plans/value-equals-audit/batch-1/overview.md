<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: enumerate both sides by type

The orchestrator runs T1 alone. Batch 2 starts only once T1's raw lists exist.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T1](T1-enumerate.md) | Rerun `EqCalls2`, narrow the filter, write the LSP client, write `audit/README.md` §§ method, counts, programs | orchestrator | `audit/README.md`, journal; raw lists in `$TMPDIR/v121/` | — |[x] |

**Exit.** One commit (`docs(plans): enumerate value-equality calls for #121`). The raw lists exist under
`$TMPDIR/v121/`, and their row counts are in the journal.
