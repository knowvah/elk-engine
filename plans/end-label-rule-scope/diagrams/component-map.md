<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission touches

```plantuml
@startuml
package "test/helpers" {
  [unsized-end-labels.ts] as U #LightGreen
  [layered-routing-replay-ops.ts] as RP #LightYellow
  [layered-compound-replay-run.ts] as CR #LightYellow
  [layered-labels-sweep.ts] as LS #LightYellow
  [layered-labels-replay-full.ts] as LF #LightYellow
  [with-assertions.ts] as W
}
package "tools/corpus" {
  [ts-layout-pipeline.ts] as P #LightYellow
}
package "src (read only)" {
  [core/testing/TestController] as TC
  [alg/layered/intermediate/EndLabelPreprocessor] as ELP
  [java/lang/DevAssert] as DA
}
RP --> U : withEndLabelRule\n(one prefix entry)
CR --> U : withEndLabelProcessorRule\n(existing controller)
LS --> U : layoutWithEndLabelRule
LF --> U : layoutWithEndLabelRule
P --> U : layoutWithEndLabelRule
U --> TC : listener
U --> ELP : instanceof
U --> DA : assertionsEnabled /\nsetAssertionsEnabled
U --> W : withAssertions
legend
green: new exports; yellow: call site rewired
endlegend
@enduml
```
