<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: internal-node-model-utils-ctor

Only the new test reaches the constructor; no production path constructs the class.

```plantuml
@startuml
participant "InternalNodeModelUtils.test.ts" as T
participant "InternalNodeModelUtils" as U
participant "AssertionError (shim)" as AE
T -> U : Reflect.construct(U, [])
U -> AE : new AssertionError()
AE --> U : error, message ''
U --> T : throws
T -> T : instanceof AssertionError, !instanceof Exception, message ''
@enduml
```
