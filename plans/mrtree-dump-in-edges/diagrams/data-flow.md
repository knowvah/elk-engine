<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one isolated replay after the mission

```plantuml
@startuml
participant "MrTreeVectors.java\n(oracle)" as R
database "mrtree*.json" as J
participant "buildBeforeGraphs" as B
participant "buildTGraph" as T
participant "ported processor" as P
participant "compareStop" as C

R -> J : per stop: nodes with in, graphs with direction
J -> B : before graphs of a transition
B -> T : dump + importer templates
T -> T : out lists from children,\nin lists from in,\nDIRECTION from direction
alt the dump contradicts itself
  T --> B : ReplayRebuildError
  B --> C : null, counted (0 expected)
else
  T --> P : TGraph as the Java had it
  P -> C : dumpTGraph of the result
  J -> C : recorded stop
  C -> C : in and direction exact,\nnumbers within 1e-6
end
@enduml
```
