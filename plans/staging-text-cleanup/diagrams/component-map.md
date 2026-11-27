<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: staging-text-cleanup

Which files each task edits (comments and prose only) and what backs each claim.

```plantuml
@startuml
package "T1: src and docs" {
  [ElkLayeredTestExecutionState.ts\nDebugUtil.ts\nOrthogonalRoutingGenerator.ts] as P1
  [IntermediateProcessorStrategy.ts\nCompoundGraphPreprocessorSections.ts] as P2
  [docs/architecture/alg-layered*.md] as D1
}
package "T2: tests and helpers" {
  [intermediate/*.test.ts headers\nBKNodePlacer.test.ts] as T1
  [p3order GraphInfoHolder.test.ts\nLayerSweepTypeDecider.test.ts] as T2
  [test/helpers/layered-*-replay-*.ts] as H
}
package "T3: recorder" {
  [LayeredOrderVectors.java:26-27] as R
}
database "layered-order.json\n(committed ref)" as REF
[ElkLayered.ts / IntermediateProcessorStrategyCreate.ts\nCompoundGraphPreprocessor.ts] as CODE
[#130 coverage measurement\n(layered-compound.json rows)] as MEAS

P1 --> CODE : claims checked against
P2 --> CODE : claims checked against
T1 --> CODE : arm wired?
T2 --> MEAS : reach bounded by
D1 --> MEAS : reach bounded by
R --> REF : cold rerun must cmp equal
H --> T1 : imported by
@enduml
```
