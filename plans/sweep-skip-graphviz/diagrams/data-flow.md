<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: from the algorithm list to the plan and the report

```plantuml
@startuml
participant "run.sh --list-algorithms" as L
participant "oracle-algorithms.ts" as A
participant "sweep.ts" as S
participant "run.sh --cases" as J
database "sweep directory" as C
participant "parity-report.ts" as R
database "docs/parity-report.md" as M

S -> A : listAlgorithms
A -> L
L --> S : 19 ids, five of them graphviz
S -> A : runsInHarness(id) for each retarget algorithm
A --> S : false for graphviz.*
S -> J : 18,930 cases (was 23,420)
S -> C : results.jsonl, summary.json
R -> A : listAlgorithms
A --> R : 19 ids
R -> C : read the results
R -> M : 19 rows
R -> A : runsInHarness(id) for each row without a case
R -> M : "Algorithms without sweep cases": why the five are empty
@enduml
```
