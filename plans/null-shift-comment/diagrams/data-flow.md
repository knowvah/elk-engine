<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how a layout reaches the null shift

```plantuml
@startuml
participant "AlternatingLayerUnzipper" as U
participant "BKAligner" as A
participant "BKCompactor" as C

U -> A : a layer with an inner edge is split,\nso some edges run back a layer
A -> C : blocks whose classes need each other
C -> C : placeClasses: the cycle is never polled,\nclassShift stays null
C -> C : applyFinalCoordinates unboxes the shift
C --> C : throws, as BKCompactor.java:142 does
@enduml
```
