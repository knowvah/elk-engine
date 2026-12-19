<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the oracle identity through the TS summary (proposed)

```plantuml
@startuml
database "oracle-build.json" as B
database "sweep/<elk>-<models>/\nsummary.json" as C
participant "ts-layout-compare.ts" as T
database "TS summary (--out)" as S
participant "parity-report.ts" as R

T -> B : read commit, patches
T -> C : refuse another oracle (#139)
T -> S : write outcomes + oracle {commit, patches} (new)
== later, possibly after a new patch and a new sweep ==
R -> B : read commit, patches
R -> C : refuse another oracle (#139)
R -> S : parseTsSummary(text, sweep)
alt oracle missing, or differs from the sweep's (new)
  R --> R : exit 2, rerun ts-layout-compare.ts
else
  R --> R : render
end
@enduml
```
