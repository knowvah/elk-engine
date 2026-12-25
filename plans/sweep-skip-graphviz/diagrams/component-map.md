<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "tools/corpus/oracle-algorithms.ts" as A <<new>>
component "tools/corpus/sweep.ts" as S <<plan filter>>
component "tools/corpus/parity-report.ts" as R <<new section>>
component "tools/oracle/run.sh + harness" as H <<unchanged>>
component "regen-elkt-refs.sh, regen-elkj-refs.sh" as G <<unchanged, core registry>>
artifact "docs/parity-report.md" as M <<regenerated>>
artifact "conformance.md, parity-dashboard.md" as D <<corrected>>
S --> A
R --> A
A --> H : --list-algorithms
G --> H : --list-algorithms
R --> M
D ..> M : describes
@enduml
```
