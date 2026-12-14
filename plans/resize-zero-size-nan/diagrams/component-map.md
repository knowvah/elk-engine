<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what this mission touches

```plantuml
@startuml
package "knowvah/elk-engine (chore/issue-queue)" {
  [fork-issue.md and journal] as Plan
  [ElkUtilSizing.test.ts\nOverlapRemovalLayoutProvider.sites.test.ts] as Tests
  [conformance.md\nalg-packing.md] as Docs
  [ElkUtilSizing.ts\nScanlineOverlapCheckHandler.ts] as Port
}
package "local, read only" {
  [knowvah/elk at 8bca22f4] as Java
  [elk-oracle] as Oracle
}
cloud "GitHub" {
  [knowvah/elk issue] as Fork
  [knowvah/elk-engine#108] as Issue
}
Java --> Plan : history (T1)
Oracle --> Plan : trace, repros (T1)
Plan --> Fork : T2
Plan --> Issue : T2, T5
Oracle --> Tests : expected values (T3)
Tests ..> Port : pin, unchanged
Fork --> Docs : cited (T4)
@enduml
```
