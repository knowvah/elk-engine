<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how edge 0>3 of `minX5` takes the arm

```plantuml
@startuml
participant NodePlacer as P
participant GraphBoundsProcessor as B
participant EdgeRouter as R
participant MultiLevelEdgeNodeNodeGap as G

P -> B : nodes 0, 1 and 3 at x = -15
B -> R : GRAPH_XMIN = -15
R -> R : edge 0>3, level 1: t = 1/3\n-15 * (1 - t) + -15 * t = -15.000000000000002
R -> R : node 1 (-15) is greater: i = 0\nstart.x = 28 is past node 1: not skipped
R -> G : neighborOne null, neighborTwo node 1
G --> R : on the first node side
R -> R : -15 <= GRAPH_XMIN: sideOneEdges = 1
R -> R : edge 3>1 (cycle-inducing): sideOneEdges = 2\nbendTmp = -15 - 3 * 2 = -21
@enduml
```
