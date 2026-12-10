<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: from corpus model to asserted row

```plantuml
@startuml
participant "elk-models ac5af2ba\n(corpus .json)" as Corpus
participant "test/golden/inputs/order/…\n+ manifest.json" as Input
participant "LayeredOrderVectors.java\n(oracle 8bca22f4)" as Rec
participant "layered-order.json" as Ref
participant "InvertedPortProcessorTest.test.ts" as Test
participant "TS port (replay)" as Port

Corpus -> Input : T2 byte copy (sha-256 equal)
Input -> Rec : sha table check, then load
Rec -> Ref : rows models/ptolemy-cookies/* (added only, D4)
Test -> Ref : select ptolemy INVERTED_PORT_PROCESSOR rows
Test -> Port : runOrderPrefix(row)
Port --> Test : LGraph after INVERTED_PORT_PROCESSOR
Test -> Test : testValidNodeOrder: asserted > 0 when input has an inverted edge (T1)
@enduml
```
