<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: the recorder chains after the mission

```plantuml
@startuml
package "LayeredOrderVectors/" {
  [Scenarios] as OS
  [ArmSearch (new)] as OA
  [Sweep] as OW
}
package "LayeredCompoundVectors/" {
  [Families] as CF
  [SiteRows (new)] as CR
  [Sites] as CS
}
file "layered-order.json" as RO
file "layered-compound.json" as RC
[LayeredOrderVectors.test.ts] as TO
[LayeredCompoundTwins.test.ts] as TC

OA --|> OS : extends
OW --|> OA : extends, calls armSearchScenarios
CR --|> CF : extends
CS --|> CR : extends, reads SITE_ROWS
OW --> RO : 6 rows appended
CS --> RC : 4 rows in the site block
RO --> TO : replayed
RC --> TC : replayed in two orders
@enduml
```
