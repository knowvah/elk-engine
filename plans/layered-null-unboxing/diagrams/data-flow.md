<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how a null reaches an unboxing (current Java, proposed port)

```plantuml
@startuml
title A null-valued option, from the graph text to the exception
participant "ElkGraphText" as T
participant "ElkNode" as E
participant "LGraph / LNode" as L
participant "processor" as P
participant "Unbox.ts" as U
T -> E : put(key, null) for "key: null"
E -> L : copyProperties (null values kept)
P -> L : hasProperty(key)
L --> P : true (containsKey)
P -> L : getProperty(key)
L --> P : null (the default)
P -> U : unboxInteger(null, source)
U --> P : TypeError, HotSpot message
@enduml
```

```plantuml
@startuml
title MEDIAN_LAYER_SWEEP with INCLUDE_CHILDREN (B22)
participant "LayerSweepCrossingMinimizer" as S
participant "MedianHeuristic" as M
participant "nested graph" as G
S -> G : first node of the start layer?
G --> S : an external port dummy
note over S : sorts the dummies and skips\nsetFirstLayerOrder (java:490-495)
S -> M : minimizeCrossings(layer 1)
M -> G : getProperty(WEIGHT) of a dummy
G --> M : null
M --> S : TypeError (java:158)
@enduml
```
