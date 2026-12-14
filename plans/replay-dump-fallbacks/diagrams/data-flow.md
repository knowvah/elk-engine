<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one replayed value, after the mission (proposed)

```plantuml
@startuml
title How a property value reaches a comparator (proposed)
participant "replay test" as T
participant "dumpLGraph" as D
participant "Ctx.encode" as C
participant "encodeOpaque\n(shared, D1)" as F
participant "compareFullDump" as CF
participant "compareOrder" as CO

T -> D : dump the graph
D -> F : value with no arm (Map, Random, Spacings, proxy)
F --> D : the recorder's form (D2)
D --> T : full dump; also the import baseline of "changed"
T -> C : encode current properties
C -> F : same value, same fallback
F --> C : same form, so no spurious "changed" entry
T -> CF : actual dump, recorded dump
CF --> T : differences by simple class name
T -> CO : changed, recorded changed
CO --> T : differences (twin mapping kept, D4)
@enduml
```
