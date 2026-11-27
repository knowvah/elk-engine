<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: value-equals-audit (proposed)

What the audit reads on each side, and the kinds of port site a fix may touch. The fix sites are known only after
batch 2; the planning candidate is shown.

```plantuml
@startuml
package "oracle worktree (Java, read only)" {
  [18 bundles' src / src-gen / xtend-gen] as J
  [20 classes with equals] as EQ
}
package "port src/ (TS)" {
  [java/util: JavaHashMap,\nJavaHashSet, HashStrategy] as H
  [call sites: ===, includes,\nMap/Set keys] as S
  [core/validation/GraphValidator\n(candidate, V5)] as GV
}
package "plans/value-equals-audit/audit" {
  [README: method, counts,\nprograms, draft rule] as R
  [1-entry-points] as A1
  [2-containers] as A2
  [3-overrides] as A3
}
J --> R : EqCalls2 typed calls
S --> R : tsc --lsp hover types
EQ --> A3 : one section per class
J --> A1 : entry-point rows
J --> A2 : container rows
H --> A2 : strategy per container
A2 --> GV : verify first
A1 --> S : differs -> fix (T5)
A2 --> S : differs -> fix (T5)
A3 --> S : differs -> fix (T5)
@enduml
```
