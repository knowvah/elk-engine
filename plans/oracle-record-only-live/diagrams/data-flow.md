<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: what a record-only run moves

```plantuml
@startuml
actor Executor as X
participant "build.sh --record-only" as B
database "oracle-build.json" as M
participant "*-vectors.sh (29)" as V
database "vector-cache/" as C
participant "compound-sweep.sh" as S

X -> B
B -> B : verify_worktree: clean, pin + 4 patches
B -> M : same content, new builtAt
X -> V
V -> M : salt without builtAt (#183)
V -> C : 43 hits, rows 281/0 and 126/0
V -> X : 51 outputs, equal to the refs
X -> S
S -> M : compute_stamp over the whole file
S -> S : stamp differs: re-records equal results (D6)
@enduml
```
