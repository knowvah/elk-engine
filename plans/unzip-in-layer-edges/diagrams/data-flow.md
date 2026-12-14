<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how the in-layer edge reaches the spline router

"?" marks the hypothesis that T1 tests. The rest is from the code and the existing test.

```plantuml
@startuml
participant "InvertedPortProcessor\n(before phase 3)" as Inv
participant "AlternatingLayerUnzipper\n(before phase 4)" as Unzip
participant "SplineEdgeRouter\n(phase 5)" as Router

Inv -> Unzip : layer [W, d] with the in-layer edge W.p1 -> d
note right of Unzip
? W stays in sub-layer 0: dummy a in sub-layer 1
? d moves to sub-layer 1: dummy b in sub-layer 0
? chain W(0), a(1), b(0), d(1)
end note
Unzip -> Router : edges that do not fit the layer pair of their port side
Router -> Router : clearThenFillMappings drops them ("Unhandled situation")
Router -> Router : the chain still starts at W (startEdges)
Router --> Router : getSplinePath finds no segment: NullPointerException
@enduml
```
