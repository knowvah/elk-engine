<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: the direct NaN case (D2-D4)

How the test's input reaches the asserted calls, and where M11 diverges.

```plantuml
@startuml
start
:LGraph, layers 0-3 (size.x 0)\nle3 [1,1], le4 [1,2], both size.x NaN;
:layerWidths = [0, 0, 0, 0]\n(mutable, passed to the function);
partition "performTrivialAssignments (java:429-444)" {
  :le3: leftmost == rightmost;
  :assignLayer(le3, 1)\nstub applies java:544: layerWidths[1] = NaN;
  :le4: assignToWiderLayer\n0 >= NaN false on layers 1, 2;
}
:nonTrivialLabels = [le4];
partition "findPotentiallyWidestLayer (java:480-523)" {
  :layer 1: NaN <= NaN false\npotential NaN, NaN > 0 false;
  :layer 2: NaN <= 0 false\npotential 0 (no unassigned label)\n0 > 0 false;
}
if (initial widestLayerWidth) then (0: Java and port)
  :returns 1;
  :assignLayer(le4, 1)\nexpected calls: le3 -> 1, le4 -> 1;
else (-1: M11)
  :0 > -1 true at layer 2;
  :assignLayer(le4, 2)\ncase fails: M11 killed;
endif
stop
@enduml
```
