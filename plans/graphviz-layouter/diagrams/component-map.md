<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: graphviz-layouter

Touched (new) components are in the `layouter` package; everything else is landed and only read.

```plantuml
@startuml
package "src/alg/graphviz/layouter (new)" {
  [GraphvizMetaDataProvider\n(generated)] as GMP
  [Dot/Neato/Fdp/Twopi/CircoOptions\n+ *Factory (generated)] as OPT
  [GraphvizLayoutProvider] as GLP
  [LayoutDotExporter] as LDE
  [GraphvizTool\n+ GraphvizStream] as GT
  [GraphvizException] as GE
  [GraphvizRunner (type)] as GR
}
package "src/alg/graphviz/dot (landed)" {
  [DotExporter] as DE
  [GraphvizDot\nload / serialize] as GD
}
package "src/core (landed)" {
  [LayoutMetaDataService] as LMS
  [AbstractLayoutProvider] as ALP
  [LayoutAlgorithmResolver] as LAR
}
package "tools/melk (modified)" {
  [config.ts injected-parameter table\n+ emit.ts] as MELK
}
[src/index.ts / src/layout.ts\n(unchanged)] as IDX

MELK ..> GMP : generates
MELK ..> OPT : generates
GMP --> OPT : apply(registry) with runner
OPT --> GLP : factory creates with runner
GLP --|> ALP : extends
GLP --> LDE : transform / transferLayout
LDE --|> DE : extends
GLP --> GD : serialize request, load output
GLP --> GT : run
GT --> GR : calls
GT --> GE : throws on runner failure
GLP --> GE : throws on bad output
GMP --> LMS : registered by the caller
LAR --> LMS : resolves algorithm id
IDX --> LMS : registers defaults (no Graphviz)
IDX ..> GMP : never imports (fitness test)
@enduml
```
