<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one Java row from enumeration to commit

```plantuml
@startuml
participant "T1 orchestrator" as T1
participant "IntOps.java" as J
participant "group agent (T2-T5)" as G
participant "colocated test" as Test
participant "T6 orchestrator" as T6
T1 -> J : run over 39 source dirs
J --> T1 : typed rows (kind, types, context)
T1 -> G : group TSV + java-to-ts map
G -> G : read Java and TS, apply D2 rule
alt unbounded int operation
  opt pure seam exists
    G -> Test : add JLS-derived wrap case
    Test --> G : red (unwrapped value)
  end
  G -> G : convert to Int32 (D3)
  G -> Test : rerun scoped suites
  Test --> G : green, no existing case changed
else bounded, not int, already wrapped, no port site
  G -> G : verdict with its reason
end
G --> T6 : table + converted-row list
T6 -> T6 : reread hunks against Java, scoped gates
T6 -> T6 : commit the group
@enduml
```
