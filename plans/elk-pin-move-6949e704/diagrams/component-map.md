<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the move touches

```plantuml
@startuml
package core {
  [RecursiveGraphLayoutEngineTopdown] as RGT
  [TopdownSizeApproximator] as TSA
  [ElkMathGeometry] as EMG
  [BoxLayoutProviderGroup] as BLG
}
package "alg.common" {
  [RectangleStripOverlapRemover] as RSO
}
package "alg.layered" {
  [wrapping (T7)] as W
  [components, compaction (T8)] as C
  [compound, adapters, transformer, resizer (T9)] as G
}
package "alg.mrtree" {
  [EdgeRouterEndPoints] as E
}
package "alg.spore" {
  [overlap removal (no code change)] as SP
}
RGT --> TSA
SP --> EMG : shortestDistance
E --> EMG : intersects, contains
G --> RSO : port labels
@enduml
```
