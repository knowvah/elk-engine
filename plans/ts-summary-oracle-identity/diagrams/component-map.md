<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "tools/corpus" {
  [sweep-oracle] as O <<export helpers>>
  [ts-layout-classify] as K <<new field>>
  [ts-layout-compare] as T <<writes it>>
  [parity-report-ts] as P <<requires it>>
  [parity-report] as R <<passes the sweep's>>
  [sweep] as W <<unchanged>>
}
K --> O : OracleIdentity
T --> K
T --> O
P --> K
P --> O
R --> P
R --> O
W --> O
@enduml
```
