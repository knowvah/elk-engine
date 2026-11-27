<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: unzipper-mutants

What the mission reads and writes. Dashed arrows are reads; solid arrows are writes.

```plantuml
@startuml
package "src/alg/layered" {
  [AlternatingLayerUnzipper.ts] as ALU
  [AlternatingLayerUnzipperShift.ts] as SH
  [InteractiveLayeredGraphVisitorLayers.ts] as VIS
  [AlternatingLayerUnzipperSites.test.ts] as SITES
  [LayeredLabelsVectors.test.ts] as LLV
}
package "tools/vectors" {
  [LayeredLabelsVectors.java] as REC
}
database "layered-labels.json" as REF
node "oracle (8bca22f4 + 0001-0004)" as ORA
folder "$TMPDIR/alu-mutants" as SCR
folder "plans/unzipper-mutants" as PLAN

SCR ..> ALU : copies, mutates (A-rows)
SCR ..> SH : copies, mutates (S-rows)
SCR ..> VIS : copies, mutates (V-rows)
REC ..> ORA : runs layouts
REC --> REF : appends site rows (T2)
LLV ..> REF : replays every row
SITES ..> REF : anchors new rows (T3)
SCR --> PLAN : verdicts in mutants.md
@enduml
```
