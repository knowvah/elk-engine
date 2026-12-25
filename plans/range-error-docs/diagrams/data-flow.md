<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how input reaches a `RangeError` (existing behaviour, documented by this mission)

```plantuml
@startuml
actor "API user" as U
participant "RecursiveGraphLayoutEngine.layout" as L
participant "layout provider" as P
participant "RandomGraphGenerator" as G
participant "Random" as R
participant "checkStackDepth / V8" as S

U -> L : setProperty(RANDOM_SEED, 1.5)
L -> P : layout
P -> R : new Random(1.5)
R --> U : RangeError (seed is not a safe integer)

U -> L : graph too deep
L -> P : layout
P -> S : activations
S --> U : RangeError (maximum call stack size exceeded)

U -> G : .elkr, empty range
G -> R : nextInt(0)
R --> U : RangeError (bound); Java: IllegalArgumentException
@enduml
```
