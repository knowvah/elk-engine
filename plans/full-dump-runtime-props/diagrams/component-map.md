<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "src/alg/layered/**/*.test.ts" as T
component "routing, placement, order comparers" as W
component "layered-phase-replay-compare.ts" as C <<changed>>
component "layered-phase-replay-dump.ts\nignoredProperties()" as P <<comment only>>
component "layered-framework-replay.ts\ndumpLGraph, compareLGraphDump" as F
T --> C
T --> W
W --> C : compareFullDump
C --> F
C ..> P : import of ignoredProperties removed
P --> P : changed keeps its ignored ids
@enduml
```
