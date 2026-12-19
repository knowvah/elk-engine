<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "tools/corpus/parity-report.ts" as R <<label, intro>>
component "test/corpus/parity-report.test.ts" as Q <<one label, one new case>>
artifact "docs/parity-report.md" as M <<regenerated>>
artifact "docs/conformance.md" as D <<one sentence>>
component "docs-site/copy-reports.mjs" as S <<unchanged>>
Q --> R
R --> M
S --> M
D ..> M : describes
@enduml
```
