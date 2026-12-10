<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches (proposed)

```plantuml
@startuml
package "packages/elk-engine/tools/corpus" {
  [sweep-oracle.ts] as S <<new>>
  [sweep.ts] as W <<modified: executeSweep>>
  [parity-report.ts] as R <<modified: buildReport>>
  [ts-layout-compare.ts] as T <<modified: main>>
  [ts-layout-pipeline.ts] as P <<unchanged>>
}
package "packages/elk-engine/test/corpus" {
  [sweep-oracle.test.ts] as ST <<new>>
}
database "$ELK_ORACLE_DIR" {
  [oracle-build.json] as B
  [sweep cache] as C
}
[docs/parity-report.md] as MD <<regenerated>>

ST --> S : tests
W --> S : oracleIdentityOf
R --> S : assertSweepOracle, ORACLE_BUILD_FILE
T --> S : assertSweepOracle
T --> P : resolveSweepDir
W --> B : reads identity
W --> C : writes oracle field
R --> C : reads (after check)
T --> C : reads (after check)
R --> MD : --write
@enduml
```
