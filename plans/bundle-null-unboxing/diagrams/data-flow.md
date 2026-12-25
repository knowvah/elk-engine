<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a null option value (proposed)

```plantuml
@startuml
participant "graph text" as T
participant "ElkPort" as P
participant "LGraphAdapters" as A
participant "NodeLabelAndSizeUtilities" as U
participant "unboxDouble" as B
participant "caller of layout()" as C

T -> P : ^port.borderOffset: null (key kept)
P -> A : copyProperties into the LPort
U -> A : hasProperty
A --> U : true (containsKey)
U -> A : getProperty
A --> U : null (no default)
U -> B : null, PORT_ADAPTER_PROPERTY
B --> C : TypeError with the JVM's text
note right of B : today: no unboxDouble,\nthe null counts as 0
@enduml
```
