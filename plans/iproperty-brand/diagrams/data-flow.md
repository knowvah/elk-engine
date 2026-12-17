<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: `Property.equals` after the brand

```plantuml
@startuml
participant "caller" as C
participant "Property p (id x)" as P
participant "isIPropertyInstance" as G
C -> P : equals(obj)
P -> G : obj
alt obj is Property / LayoutOptionData / subclass (branded)
  G --> P : true
  P --> C : p.id === obj.getId()
else LayoutAlgorithmData, LayoutCategoryData, plain object
  G --> P : false
  P --> C : false
end
@enduml
```

`LayoutOptionData.equals` keeps its first arm (`instanceof LayoutOptionData`, compare `id` fields) and uses the same
guard in its second arm.
