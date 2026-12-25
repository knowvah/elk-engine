<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a full-dump comparison

```plantuml
@startuml
participant "replay suite" as S
participant "dumpLGraph" as D
participant "compareFullDump" as C
participant "comparable" as N
participant "compareLGraphDump" as L
database "layered-*.json" as R

S -> D : replayed graph
D --> S : dump with random, spacings (#184)
S -> C : replayed and recorded dump
R --> C : recorded dump
C -> N : each side
note right of N : before: drops processors, random, spacings\nafter: drops nothing
N --> C : normalised values
C -> L : both sides
L --> S : differences ([] when equal)
@enduml
```
