<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how the pin reaches a ref and is checked

```plantuml
@startuml
database "tools/oracle/ELK_COMMIT" as P
participant "*-vectors.sh" as S
participant "recorder (.java)" as R
database "refs/java/*.json" as F
participant "vector-ref-stamps.test.ts" as T

S -> P : read the pin
S -> R : -Delk.commit=<pin>
R -> R : elkCommit() refuses without it
R -> F : "oracle" (or "elkCommit"): <pin>
== new in this mission ==
T -> P : readPinnedCommit()
T -> F : read every ref
T -> T : stamp = pin, or on the exempt list without a stamp
@enduml
```
