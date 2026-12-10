<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: parity-worker-asserts

This is how `--assertions` reaches the engine after T1. Without the flag the parent sends `off`, so the shell cannot
switch the workers on (D1). The rule turns assertions off for a model with an unsized end label, as #127 does in the
suite (D4).

```plantuml
@startuml
actor maintainer
participant "ts-layout-compare.ts\n(parent)" as P
participant "ts-layout-shards.ts" as S
participant "ts-layout-worker.ts\n(child)" as W
participant "ts-layout-pipeline.ts\nlayoutToJson" as L
participant "DevAssert.ts" as D
participant "parity-report-ts.ts" as R
maintainer -> P : --assertions on --out f.json
P -> S : runSharded(rows, env{TS_LAYOUT_WORKER_ASSERTIONS: on|off})
S -> W : fork(env)
W -> D : setAssertionsEnabled(env == 'on')
W --> S : ready
S -> W : case
W -> L : runTs(row)
L -> L : applyOverlay
L -> D : withEndLabelRule: off for an unsized end label
L --> W : JSON or AssertionError
W --> S : outcome (ts-only-throw / mismatch,\ndetail "TS threw AssertionError")
P -> P : summary + assertions: true
maintainer -> R : --ts-summary f.json
R --> maintainer : refused: not a parity run
@enduml
```
