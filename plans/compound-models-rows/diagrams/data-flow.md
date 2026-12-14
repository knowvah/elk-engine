<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the two kinds of run

```plantuml
@startuml
participant "withheld patch (#60)" as P
participant "recorder (JVM)" as R
participant "layered-compound.json" as J
participant "vitest suites" as T
actor Maintainer as M

P -> R : T1: thickness (root is the compound graph)
R -> J : 6 rows
J -> T : replay, two inventories grow
P -> R : T2, scratch only: the two resizer runs (flat root)
R -> T : 18 rows replay, two structural checks fail
T -> M : needs-ruling issue with the tested patch
@enduml
```
