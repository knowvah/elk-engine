<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "vector-ref-stamps.test.ts" as T <<new>>
component "elk-pin.fitness.test.ts" as E <<count removed>>
component "LabelSizingVectors" as L <<stamps 3 modes>>
component "LayeredLabelMetricsVectors" as M <<stamps>>
artifact "label-sizing.json" as A <<+1 line>>
artifact "layered-label-metrics.json" as B <<+1 line>>
artifact "awt-remeasure.json\n(scratch)" as W
artifact "label-sizing-corpus.json\n(local sweep)" as C
artifact "elk-upgrade.md" as D <<sections 5, 7, 9, 11>>
L --> A
L --> W
L --> C
M --> B
W .. B : byte-equal at one pin (7.2)
T --> A
T --> B
E --> L : is fed the pin
E --> M : is fed the pin
D ..> T : names
@enduml
```
