<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a selected model under the scoped rule

```plantuml
@startuml
participant "Runner\n(replayCase, runRow, …)" as R
participant "layoutWithEndLabelRule /\nwithEndLabelProcessorRule" as H
participant "TestController" as C
participant "RecursiveGraphLayoutEngine" as E
participant "ElkLayered" as L
participant "endLabelRuleListener" as LS
participant "DevAssert switch" as S

R -> H : root
H -> H : hasUnsizedEndLabel(root)?
alt unselected
  H -> E : layout(root, monitor)\n(no controller, as today)
else selected
  H -> C : addLayoutExecutionListener(listener)
  H -> E : layout(root, controller, monitor)
  E -> C : install(layered provider)
  loop each processor
    L -> C : notifyProcessorReady(p)
    C -> LS : layoutProcessorReady(p)
    alt p is EndLabelPreprocessor
      LS -> S : save; set false
    end
    L -> L : p.process(graph)
    L -> C : notifyProcessorFinished(p)
    C -> LS : layoutProcessorFinished(p)
    alt p is EndLabelPreprocessor
      LS -> S : restore saved
    end
  end
  E -> C : uninstall()
  H -> S : finally: restore value on entry
end
@enduml
```
