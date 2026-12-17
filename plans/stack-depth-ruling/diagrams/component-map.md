<!-- SPDX-License-Identifier: EPL-2.0 -->

# stack-depth-ruling: component map

Proposed state: every explicit-stack loop that stands in for a Java recursion calls the one shim. Dashed: loops that
already call it (#67, #70, #76, #166); solid: the calls this mission adds.

```plantuml
@startuml
skinparam componentStyle rectangle
component "src/java/lang/StackDepth\n(MAX_STACK_DEPTH, checkStackDepth)" as SD

package "alg.layered (T2, T3, T4)" {
  component "p1cycles, p2layers\nrows 1-7" as L12
  component "intermediate, graph,\ncomponents, visitor\nrows 8-14" as LI
  component "p3order, p4nodes, p5edges\nrows 15-18a" as LP
}
package "alg.common / alg.spore (T5)" {
  component "NetworkSimplexTree\nrows 19-20" as NS
  component "DepthFirstCompaction.compactTree,\nGrowTreePhase.growAt\nrows 21-22" as SP
}
package "already checking" {
  component "mrtree, radial, vertiflex,\nforce, disco, spore #76,\nBasicProgressMonitor" as OLD
}

L12 --> SD : adds checkStackDepth(count)
LI --> SD : adds checkStackDepth(count)
LP --> SD : adds checkStackDepth(count)
NS --> SD : adds checkStackDepth(count)
SP --> SD : adds checkStackDepth(count)
OLD ..> SD : landed calls (93)
@enduml
```
