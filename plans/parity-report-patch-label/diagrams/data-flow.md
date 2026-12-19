<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how the patch list reaches the report

```plantuml
@startuml
database "oracle-build.json" as B
database "default sweep\n(2026-12-09)" as C
participant "ts-layout-compare.ts" as T
database "TS summary (--out)" as S
participant "parity-report.ts" as R
database "docs/parity-report.md" as M

T -> B : read commit, patches
T -> C : check the oracle, read the cases
T -> S : outcomes + oracle
R -> B : read patches (seam and carried, names only)
R -> C : check the oracle, read results.jsonl
R -> S : check the oracle
R -> R : list the live oracle's algorithms (19, five of them graphviz)
R -> M : "Oracle patches: ..." (was "Oracle seam patches: ...")
@enduml
```
