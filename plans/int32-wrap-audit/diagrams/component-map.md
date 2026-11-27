<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: int32-wrap-audit

Which parts the mission reads (oracle Java), writes (`src/` groups, `plans/` tables) and leaves alone.

```plantuml
@startuml
skinparam componentStyle rectangle
package "oracle worktree (read only)" {
  [Java src / src-gen / xtend-gen\n18 bundles] as Java
}
package "planning tools ($TMPDIR)" {
  [IntOps.java\njavac Tree pass] as IntOps
  [group TSVs A-D\njava-to-ts.tsv] as TSV
}
package "src/ (port)" {
  [java/lang/Int32\nadd sub mul neg] as Int32
  [group A\ncore, graph] as A
  [group B\nalg.* non-layered] as B
  [group C\nlayered intermediate] as C
  [group D\nlayered other] as D
  [p3order, greedyswitch\n(#47, untouched)] as P47
}
package "plans/int32-wrap-audit/sites" {
  [bundle tables\n+ README] as Tables
}
Java --> IntOps : parsed and attributed by
IntOps --> TSV : rows split into
TSV --> Tables : classified into
A --> Int32 : imports
B --> Int32 : imports
C --> Int32 : imports
D --> Int32 : imports
P47 --> Int32 : already imports
Tables ..> P47 : cites int32-sites.md for
@enduml
```
