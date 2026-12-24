<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a sweep before and after a record-only run

```plantuml
@startuml
actor Executor as X
participant "<name>-sweep.sh" as S
participant "oracle-identity.sh" as R
database "oracle-build.json" as M
participant "build.sh --record-only" as B

X -> S : first run after this mission
S -> R : oracle_manifest
R -> M : read
R --> S : text without builtAt
S -> S : new stamp: records once, equal results
X -> B
B -> R : oracle_pin
B -> M : same content, new builtAt
X -> S : second run
S -> R : oracle_manifest
R --> S : the same text
S --> X : "fresh"
@enduml
```
