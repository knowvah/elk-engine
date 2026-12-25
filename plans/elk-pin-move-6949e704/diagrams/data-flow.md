<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the pin move

```plantuml
@startuml
participant Orchestrator as O
database "elk-oracle @ 8bca22f4 + 0001-0004" as OLD
database "$B" as B
database "elk-oracle @ 6949e704 + 0001-0003" as NEW
database "test/golden/refs" as R
participant "src/ ports (T6-T10)" as S
O -> OLD : sweeps, JUnit counts (T1)
OLD -> B : saved and compared
O -> O : JUnit ports, red (T2)
O -> OLD : worktree remove, once (T3)
O -> NEW : build.sh (T3)
NEW -> R : recorders, goldens (T4, T5)
R -> S : frozen expected values
O -> NEW : sweeps, suites (T11)
NEW -> B : verdicts, outputs, counts compared
O -> O : close-out, gates, squash (T12)
@enduml
```
