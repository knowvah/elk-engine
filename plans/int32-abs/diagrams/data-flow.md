<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: evidence before each conversion (proposed)

```plantuml
@startuml
actor Executor
participant "recorder (JVM, oracle jars)" as R
database "refs/java/*.json" as Ref
participant "vitest replay" as V
participant "port site" as P

Executor -> R : edit recorder, run script (nice -n 10)
R -> Ref : append rows (existing rows byte-identical)
Executor -> V : run replay against unconverted port
V -> P : apply / layout row
P --> V : 2^31 path (wrong value or TypeError)
V --> Executor : red (journaled)
Executor -> P : Math.abs -> Int32.abs
Executor -> V : rerun replay
V --> Executor : green
@enduml
```
