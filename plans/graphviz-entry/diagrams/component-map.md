<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: sources, build output, checks (proposed)

```plantuml
@startuml
left to right direction
package "src" {
  [index.ts] as idx
  [graphviz.ts] as gv
  [alg/graphviz/**] as alg
  [core, graph, ...] as shared
}
package "dist" {
  [index.js] as di
  [graphviz.js] as dg
  [chunk-*.js] as dc
}
[tools/release/pack-smoke.ts] as smoke
[tools/typedoc] as td
[/reference/graphviz/] as page

gv --> alg : re-exports three names
gv --> shared : CoreOptions first
idx --> shared : re-exports 72 names
idx --> di : esbuild entry
gv --> dg : esbuild entry
shared --> dc : --splitting
di --> dc : imports
dg --> dc : imports
smoke --> di : lays out through
smoke --> dg : registers through
td --> page : second run over graphviz.ts
@enduml
```
