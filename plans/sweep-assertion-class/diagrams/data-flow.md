<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: sweep-assertion-class

One throws case of either sweep after the change.

```plantuml
@startuml
participant "loops / compound sweep" as S
participant "replayCase" as R
participant "portAssertionHidesThrow" as H
S -> R : replay the oracle-throws case
R --> S : throws error
S -> S : THROW_PAIRS.push(oracle class -> port class)
S -> H : (line.class, error)
alt error instanceof AssertionError and line.class != "AssertionError"
  H --> S : true
  S -> S : mismatch "port threw AssertionError: <message>"
else any other port throw
  H --> S : false
  S -> S : pass (presence rule)
end
note over S : no throw at all: mismatch "port did not throw" (unchanged)
@enduml
```
