<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: from a zero-size node to the scanline throw

```plantuml
@startuml
participant "inner layout\n(spore, layered, fixed)" as Inner
participant "ElkUtil.resizeNode\n(core)" as Resize
participant "NodeMarginCalculator\n(alg.common)" as Margin
participant "ElkGraphImporter\n(alg.spore)" as Import
participant "ScanlineOverlapCheck\n(alg.common)" as Scan

Inner -> Resize : node 0 x 0, new size w x h, movePorts = true
Resize -> Resize : heightRatio = h / 0 = Infinity
Resize -> Resize : WEST port y = 0 * Infinity = NaN
note right : origin
Resize --> Margin : port y = NaN
Margin --> Import : margin top, bottom = NaN
Import -> Scan : iteration 1: rect.y NaN, centre y finite
Scan --> Import : two other nodes overlap, so iterate
Import -> Import : updateGraph: centre = rect centre, y NaN
note right : NaN never equals NaN in KVector.equals,\nso shiftUntilUnique does not run
Import -> Scan : iteration 2: same left side, same centre x, centre y NaN
Scan -> Scan : Double.compare(NaN, NaN) = 0, TreeSet.add = false
Scan --> Inner : IllegalStateException
@enduml
```
