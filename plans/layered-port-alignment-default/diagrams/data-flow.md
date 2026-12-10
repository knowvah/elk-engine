<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: how an unset port alignment is resolved in layered

The defect the fork issue reports. The port (`NodeContext.ts:208`) follows the same path.

```plantuml
@startuml
participant "LabelAndNodeSizeProcessor" as LNSP
participant "NodeDimensionCalculation" as NDC
participant "NodeLabelAndSizeCalculator" as NLSC
participant "PortPlacementCalculator" as PPC
participant "NodeContext\n(alg.common)" as NC
participant "node (NodeAdapter)" as P
participant "CoreOptions.PORT_ALIGNMENT_DEFAULT\n(default DISTRIBUTED)" as CO
participant "LayeredOptions.PORT_ALIGNMENT_DEFAULT\n(default JUSTIFIED)" as LO

LNSP -> NDC : size nodes
NDC -> NLSC : process(graph)
NLSC -> PPC : placeVerticalPorts(nodeContext)
PPC -> NC : getPortAlignment(WEST)
NC -> P : hasProperty(PORT_ALIGNMENT_WEST)?
P --> NC : false (unset)
NC -> P : getProperty(CoreOptions.PORT_ALIGNMENT_DEFAULT)
P -> CO : unset: take the property's own default
CO --> NC : DISTRIBUTED
note right of LO : no reader in the Java;\nits JUSTIFIED default is never returned
NC --> PPC : DISTRIBUTED (minimal repro: ports at y 53.33, 26.67)
@enduml
```
