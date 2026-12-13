<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what this mission touches

```plantuml
@startuml
package "local, read only" {
  [knowvah/elk: pin, master, fix/*] as Java
  [elk-oracle jars] as Oracle
  [elk-models] as Models
}
folder "TMPDIR" {
  [shadow classes, overlays, shrinker] as Scratch
}
package "knowvah/elk-engine (chore/issue-queue)" {
  [measurement.md, mechanisms/*.md] as Plan
  [alg-layered-loops.md] as Docs
}
cloud "GitHub" {
  [knowvah/elk issues] as Fork
  [elk-engine #147, #148] as Issue
}
Java --> Scratch : git show
Oracle --> Scratch : classpath
Models --> Scratch : cases
Scratch --> Plan : T1-T9
Plan --> Fork : T10
Plan --> Issue : T2, T11
Fork --> Docs : cited (T11)
@enduml
```
