<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: tree-option-recursions

The touched components and the options that reach them. Bold components are modified; the rest are read only.

```plantuml
@startuml
skinparam componentStyle rectangle
package "alg.vertiflex (T2)" {
  [**RelativeXPlacer**] as RXP
  [**BendEdgeRouter**] as BER
}
package "alg.radial (T3)" {
  [**RadialUtil**] as RU
  [**PolarCoordinateSorter**] as PCS
  [**RadialCompaction**] as RC
  [**AnnulusWedgeCompaction**] as AWC
  [AnnulusWedgeByLeafs] as AWL
  [EadesRadial] as ER
}
package "alg.mrtree (T4)" {
  [**NodeOrderer**] as NO
  [**TreeUtil**] as TU
  [NodePlacer] as NP
}
package "core (T5)" {
  [**BasicProgressMonitor**] as BPM
}
[java/lang/StackDepth] as SD

RXP --> SD : checkStackDepth
BER --> SD : checkStackDepth
AWL --> RU : getNumberOfLeaves (LEAF_NUMBER)
ER --> AWL : wedge space
ER --> PCS : sort (POLAR_COORDINATE)
PCS --> RU : findRootOfNode
RC --> PCS : sort per level
AWC --> PCS : sort per level
NP --> TU : getLeftMost (apportion)
NO --> BPM : subTask per level (FAN, DESCENDANTS, CONSTRAINT)
RU --> SD : checkStackDepth
NO --> SD : checkStackDepth
BPM --> SD : checkStackDepth
@enduml
```
