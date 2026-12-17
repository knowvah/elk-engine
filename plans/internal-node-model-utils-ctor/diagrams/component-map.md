<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: internal-node-model-utils-ctor

```plantuml
@startuml
component "LineSource.ts" as LS
component "InternalNodeModelUtils.ts\n(constructor: changed)" as INMU #LightYellow
component "java/lang/AssertionError.ts" as AE
component "InternalNodeModelUtils.test.ts\n(additive describe)" as T #LightYellow
component "coverage-gate/baseline.json\n(entry removed)" as B #LightYellow
LS --> INMU : static computeLineBreaks / getLine (unchanged)
INMU --> AE : constructor throws
T --> INMU : Reflect.construct
T --> AE : instanceof
B ..> INMU : per-file bar (entry leaves at 90/90/90/90)
@enduml
```
