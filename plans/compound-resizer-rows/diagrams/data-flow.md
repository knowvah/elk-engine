<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one engine run of `resizerTopLevelChild` (proposed rows)

```plantuml
@startuml
participant "recorder (JVM)" as R
participant "layered run of c\n(compound)" as C
participant "layered run of root\n(flat)" as F
participant "layered-compound.json" as J
participant "layered-compound-\nreplay-ref.test.ts" as T

R -> C : lay out c first
C -> J : stops 0-3: tree from root/c, map set
R -> F : then the root
F -> J : stops 4-5: tree holds root alone, map null
J -> T : 18 rows of both resizer runs
T -> T : top level compound: all levels below it, map set
T -> T : top level flat: that level alone, map null
@enduml
```
