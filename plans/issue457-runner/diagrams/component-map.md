<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: issue457-runner (proposed, after the mission)

The harness and its test are gone; every core and alg.common runner suite goes through `defineLayoutTest`.

```plantuml
@startuml
package "tools/vectors" {
  [layered-label-metrics-texts.txt] as texts
  [layered-label-metrics-vectors.sh] as rec
}
package "test/golden/refs/java" {
  [layered-label-metrics.json] as table
}
package "test/helpers" {
  [layout-test-runner.ts] as runner
  [layout-test-labels.ts] as labels
  [layout-test-text-measurer.ts] as measurer
  [layout-test-runner.test.ts\n(+3 ported harness cases)] as rtest
}
package "src/core/issues" {
  [Issue457Test.test.ts] as t457
  [Issue489Test.test.ts] as t489
}
[Issue475Test.test.ts] as t475

texts --> rec : read by
rec --> table : writes (JDK AWT)
measurer --> table : looks texts up in
labels --> measurer : sizes labels with
runner --> labels : ensureSensibleLabelSize
t457 --> runner : defineLayoutTest
t489 --> runner : defineLayoutTest
t475 --> runner : defineLayoutTest
rtest --> runner : buildLayoutTests
@enduml
```
