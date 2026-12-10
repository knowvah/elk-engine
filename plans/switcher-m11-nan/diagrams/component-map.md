<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "src/alg/layered/intermediate" {
  [LabelDummySwitcherSpaceEfficient.test.ts] as T #lightgreen
  [LabelDummySwitcherSpaceEfficient.ts] as SE
  [LabelDummySwitcherLabelDummyInfo.ts] as INFO
  [LabelDummySwitcher.ts] as FAC
}
package "src/alg/layered/graph" {
  [LGraph / Layer / LNode] as G
}
package "plans" {
  [switcher-m11-nan/*] as P #lightgreen
  [label-switcher-mutants/mutants.md\n+ decision-journal.md] as LSM #lightyellow
  [roadmap.md] as RM #lightyellow
}
[docs/conformance.md] as CONF #lightyellow

T --> SE : calls computeSpaceEfficientAssignment
T --> INFO : builds infos (real constructor)
T --> G : builds the D2 graph
T ..> FAC : stub mirrors its assignLayer (java:544)
FAC --> SE : production caller (unchanged)
P --> LSM : appends the M11 verdict
P --> RM : appends a revision
P --> CONF : appends one bullet
note bottom of T : green = created\nyellow = append only\nno colour = read only
@enduml
```
