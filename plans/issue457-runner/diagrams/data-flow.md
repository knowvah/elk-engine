<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one `Issue457Test` experiment on the runner (proposed)

`realize` (`test/helpers/layout-test-runner.ts:289-300`) mirrors `ExperimentalObject.realize` and `TestConfiguration.apply`.
The step that threw before this mission is the table lookup; T1 adds the two rows it needs.

```plantuml
@startuml
start
:loadGraphFile(457 .elkt)
(nodes n ⊃ ni, no labels);
:applyAlgorithm: box on every node
(TestAlgorithm.apply);
:configureMinSize
(MINIMUM_SIZE, 60 x 60; children 5 x 5);
:applyDefaultConfiguration
(@DefaultConfiguration: labels "n", "ni");
:ensureSensibleLabelSize;
if (text in layered-label-metrics.json?) then (yes, after T1)
  :label sized from the AWT table
  (n 6.0 x 11.78, ni 9.0 x 11.78);
  :RecursiveGraphLayoutEngine.layout;
  :testProperLabelCoordinates
  (|60 - w| <= 1, |60 - h| <= 1);
  stop
else (no, before T1)
  :throw "label text ... is not in
  layered-label-metrics.json";
  stop
endif
@enduml
```
