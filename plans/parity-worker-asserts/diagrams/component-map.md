<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: parity-worker-asserts

The files T1 changes (marked `*`) and what they import, as the code stands at the base.

```plantuml
@startuml
package "tools/corpus" {
  [ts-layout-compare.ts *] as C
  [ts-layout-shards.ts] as S
  [ts-layout-worker.ts *] as W
  [ts-layout-protocol.ts *] as PR
  [ts-layout-pipeline.ts *] as L
  [ts-layout-classify.ts *] as K
  [parity-report-ts.ts *] as R
}
package "test/helpers" {
  [unsized-end-labels.ts] as U
  [with-assertions.ts] as WA
  [ts-layout-worker-deps.ts *] as H
}
package "src/java/lang" {
  [DevAssert.ts] as D
}
C --> S : runSharded(opts.env)
C --> K : buildSweepSummary(meta)
S --> W : fork
W --> PR : workerAssertionsEnabled
W --> D : setAssertionsEnabled
W --> L : liveDeps
L --> U : withEndLabelRule
U --> WA : withAssertions(false)
WA --> D : set / restore
R --> K : TsSweepSummary type
H --> D : devAssert (ASSERT_MARK)
@enduml
```
