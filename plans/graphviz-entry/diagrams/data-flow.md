<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a layout across both entries (proposed)

```plantuml
@startuml
actor Consumer
participant "@knowvah/elk-engine/graphviz\n(dist/graphviz.js)" as GV
participant "@knowvah/elk-engine\n(dist/index.js)" as ROOT
participant "LayoutMetaDataService\n(shared chunk)" as LMS
participant "runner\n(the consumer's)" as R

Consumer -> GV : new GraphvizMetaDataProvider(runner)
Consumer -> ROOT : LayoutMetaDataService.getInstance()\n.registerLayoutMetaDataProviders(provider)
ROOT -> LMS : registers five graphviz.* algorithms
Consumer -> ROOT : layout(json)
ROOT -> LMS : resolve org.eclipse.elk.graphviz.dot
LMS --> ROOT : the provider's algorithm
ROOT -> R : runner(request, "dot")
alt runner answers
  R --> ROOT : DOT with positions
  ROOT --> Consumer : laid-out ELK JSON
else runner throws
  ROOT --> Consumer : GraphvizException,\ninstanceof the class of /graphviz
end
@enduml
```
