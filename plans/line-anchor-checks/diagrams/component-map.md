<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: tables, tests and tools (proposed)

```plantuml
@startuml
title line-anchor-checks: what checks which table (proposed)
package "tables" {
  [layered-compound-site-arms.json] as T1
  [tools/arm-search/arms.json] as T2
  [conformance.md\n#math-call-sites] as T3
  [math-call-sites.json\n(unchanged)] as J
}
package "tests (gate 4)" {
  [LayeredCompoundSites.test.ts] as S
  [arm-search-arms.fitness.test.ts\n(new)] as A
  [math-call-sites.fitness.test.ts] as F
}
[test/helpers/source-arms.ts\n(new)] as H
package "by hand" {
  [compound-site-arms.mjs] as C
  [arm-search/coverage.sh] as V
}
S --> H
A --> H
S --> T1
A --> T2
F --> T3 : file, line, function
F --> J : file, function
C --> T1 : arm is taken
V --> T2 : arm counts
@enduml
```
