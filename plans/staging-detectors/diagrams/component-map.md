<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches (proposed)

```plantuml
@startuml
title staging-detectors: helpers and their users (proposed)
package "test/helpers" {
  [layered-loops-replay-rows.ts\nloadLoopsRows] as LOOPS
  [layered-compound-replay-rows.ts\nloadCompoundRows] as COMP
  [layered-compound-replay-dump.ts\ndumpTree] as DUMP
  [layered-pipeline-replay-names.ts\nplanNames] as NAMES
  [layered-replay-factories.ts\nSTRICT_ROUTING_PHASE_FACTORIES] as FACT
  [layered-pipeline-pinned-rows.ts\n(deleted)] as PIN #line.dashed
}
package "src/alg/layered" {
  [class tests with a filter or detector] as TESTS
  [LayeredPipeline*, LayeredLoopsVectors tests] as VEC
  [IntermediateProcessorStrategy] as ENUM
  [CrossHierarchyEdgeComparator] as CMP
}
[layered-*.json refs\n(frozen)] as REF

LOOPS --> REF : throws when absent
COMP --> REF : throws when absent
TESTS --> LOOPS
TESTS --> COMP
TESTS --> FACT : no injection
FACT --> ENUM : create()
NAMES --> ENUM : create(), no catch
DUMP --> CMP : static import
VEC ..> PIN : removed
@enduml
```
