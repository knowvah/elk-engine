<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 2b: the wrapping throws

T6 to T9 may share a cause: a wrapping processor leaves a layering or a node that a later processor does not expect. Read
all four specs first. If two turn out to be one mechanism, write one file and say so in the journal.

| ID                                | Description                                  | Agent  | Writes               | Depends On | Done |
| --------------------------------- | -------------------------------------------- | ------ | -------------------- | ---------- | ---- |
| [T6](T6-single-edge.md)           | M6: `LongEdgeJoiner`, `SINGLE_EDGE`          | inline | `mechanisms/M6-….md` | T1         | [x]  |
| [T7](T7-empty-layer.md)           | M7: `LayerSweepTypeDecider`, `MULTI_EDGE`    | inline | `mechanisms/M7-….md` | T1         | [x]  |
| [T8](T8-spacing-npe.md)           | M8: missing spacing option, `MULTI_EDGE`     | inline | `mechanisms/M8-….md` | T1         | [x]  |
| [T9](T9-spline-node-no-layer.md)  | M9: splines, node without a layer            | inline | `mechanisms/M9-….md` | T1         | [x]  |
