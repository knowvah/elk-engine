<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map (proposed)

```plantuml
@startuml
package "java/lang" { [Unbox] }
package "alg/common" {
  [CommonUnboxSources]
  [nodespacing: 3 files E1-E3] as NS
}
package "alg/vertiflex" { [VertiFlexLayoutProvider, NodeYPlacer E4-E6] as VF }
package "core/options" { [TopdownSizeApproximator E7] as TA }
package "alg/layered" { [LGraphAdapters] }
[rows T3 and T4 find] as F

NS --> [Unbox] : unboxDouble
NS --> [CommonUnboxSources] : message source
[CommonUnboxSources] --> [Unbox] : PROPERTY_RETURN_VALUE
VF --> [Unbox] : unboxDouble
TA --> [Unbox] : unboxDouble
NS --> [LGraphAdapters] : reads ports through
F --> [Unbox] : unbox*
@enduml
```
