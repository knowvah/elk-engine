<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
component "BKCompactor.ts" as C <<comment>>
component "BKCompactor.test.ts" as T <<comment>>
component "AlternatingLayerUnzipperSites.test.ts" as S <<unchanged>>
artifact "docs/conformance.md" as D <<unchanged, has the correction>>
T --> C : hand-built alignment
S --> C : two layouts (#148)
D ..> C : describes
@enduml
```
