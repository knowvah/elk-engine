<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one shard of the sweep

```plantuml
@startuml
participant "phase-sweep-<n>.test.ts" as F
participant "describePhaseSweepShard" as S
database "results.jsonl" as D
participant "selectCases" as C
participant "shardCases" as H
participant "port replay" as R

F -> S : n
S -> D : readSweep
D --> S : 32,652 lines
S -> C : lines, stride
C --> S : 15,101 cases at stride 2
S -> H : cases, n
H --> S : every fourth case
loop each case
  S -> R : prefix and options the oracle ran
  R --> S : hash, or the class it threw
end
S -> S : expect(mismatches).toBe('')
@enduml
```
