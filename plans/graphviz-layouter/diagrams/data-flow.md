<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: one Graphviz layout in the port

```plantuml
@startuml
actor Caller
participant LayoutMetaDataService as LMS
participant RecursiveGraphLayoutEngine as RGLE
participant GraphvizLayoutProvider as GLP
participant LayoutDotExporter as LDE
participant GraphvizDot as GD
participant GraphvizTool as GT
participant "runner\n(caller's)" as R

Caller -> LMS : registerLayoutMetaDataProviders(\nnew GraphvizMetaDataProvider(runner))
Caller -> RGLE : layout(graph, monitor)
RGLE -> LMS : resolve org.eclipse.elk.graphviz.<alg>
alt no runner registered
  LMS --> RGLE : not found
  RGLE --> Caller : UnsupportedConfigurationException\n"Layout algorithm '…' not found for …"
else registered
  RGLE -> GLP : factory.create() → new GLP(runner); initialize("<ALG>")
  RGLE -> GLP : layout(parent, monitor)
  GLP -> LDE : transform(transData)
  GLP -> GD : serialize(model) + "\\n"
  GLP -> GT : run(dot text)
  GT -> R : runner(dot, "<alg>")
  alt runner throws
    GT --> Caller : GraphvizException("Graphviz error: " + 512 chars)
  else output
    R --> GT : stdout text
    GT -> GT : GraphvizStream filter\n(join \\-newlines)
    GT --> GLP : filtered text
    GLP -> GD : load(text)
    alt errors
      GLP --> Caller : GraphvizException("Errors in Graphviz output: …")
    else no graph
      GLP --> Caller : GraphvizException("No output from the Graphviz process. …")
    else model
      GLP -> LDE : transferLayout(transData)
      GLP --> RGLE : done
    end
  end
end
@enduml
```
