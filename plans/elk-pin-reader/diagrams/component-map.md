<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: elk-pin-reader

Proposed state after T2: one leaf module holds the pin path and the reader; tools and tests import it.

```plantuml
@startuml
file "tools/oracle/ELK_COMMIT" as PIN
component "tools/elk-pin.ts\nPINNED_COMMIT_RELATIVE\nreadPinnedCommit(repoRoot)" as MOD
package "T1: tools" {
  [bundle-deps.ts] as BD
  [corpus/census.ts\ncorpus/sweep.ts] as C1
  [corpus/ts-layout-compare.ts\ncorpus/ts-layout-pipeline.ts\ncorpus/parity-report.ts] as C2
}
package "T1: importers of readPinnedCommit" {
  [module-boundaries.fitness\nbundle-deps.test\nmelk/sync-sources.test] as I
}
package "T2: tests" {
  [golden/*-goldens, refs tests\ndocs/examples] as G
  [corpus/*-sweep, census tests\nmelk/sources, elk-pin.fitness] as T
  [ts-layout-compare/shards tests\n(fixture pin in a temp root)] as F
}
MOD --> PIN : reads and trims
BD --> MOD : imports reader
C1 --> MOD : imports reader
C2 --> MOD : imports reader
I --> MOD : imports reader / constant
G --> MOD : imports reader
T --> MOD : imports reader / constant
F --> MOD : imports constant
@enduml
```
