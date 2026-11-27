<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: layouter-equals (proposed)

The one changed call and the readers of the list it guards. The test helper and the doc change in prose only.

```plantuml
@startuml
package "src/core/data" {
  [LayoutMetaDataService] as LMS
  [LayoutAlgorithmData] as LAD
  [LayoutCategoryData] as LCD
}
package "src/graph/json" {
  [JsonMetaDataConverter] as JMC
}
package "test" {
  [LayoutMetaDataService.test.ts] as T
  [layout-test-runner.ts\nregisterTestAlgorithms] as R
  [test/melk/helpers.ts] as M
}
LMS --> LAD : equals(listed)\n(was includes)
LMS --> LCD : getLayouters().push
JMC --> LCD : reads knownLayouters
M --> LCD : reads layouters
T --> LMS : registers twice (D1)
R --> LMS : registers once per id\n(comment only, D3)
@enduml
```
