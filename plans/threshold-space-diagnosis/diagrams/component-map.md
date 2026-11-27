<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: threshold-space-diagnosis

What the mission reads and writes. Dashed arrows are reads; solid arrows are writes.

```plantuml
@startuml
package "pinned Java (read only)" {
  [ThresholdStrategy.java] as TSJ
  [BKAlignedLayout.java] as BALJ
}
package "$TMPDIR/p128" {
  [shadow classes + trace] as SH
  [shrink series (.elkt)] as SHR
  [sweep reports] as REP
}
node "oracle jars (8bca22f4 + 0001-0004)" as ORA
package "src/alg/layered/p4nodes/bk" {
  [ThresholdStrategySimpleThresholdStrategy.ts] as PORT
}
package "test/corpus" {
  [9 layered sweep tests] as SW
  database ".*-sweep caches" as CACHE
}
package "plans/threshold-space-diagnosis" {
  [diagnosis.md] as DIAG
}
package "docs" {
  [translation-rules.md / alg-layered-placement.md] as DOCS
}
cloud "knowvah/elk" as FORK

TSJ ..> SH : copied, traced (T1)
BALJ ..> SH : copied, traced (T1)
SH ..> ORA : first on classpath
SH --> DIAG : artifact (T1)
PORT --> SW : scratch live site (T2, restored)
CACHE ..> SW : oracle hashes
SW --> REP : per-case verdicts
REP --> DIAG : reach (T2)
ORA ..> SHR : -ea runs (T3)
SHR --> FORK : R2 issue (T3)
DIAG --> PORT : comment text (T4)
DIAG --> DOCS : prose (T4)
@enduml
```
