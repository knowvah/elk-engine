<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: iproperty-brand

```plantuml
@startuml
package "graph" {
  component "Property.ts\nIPROPERTY_BRAND, isIPropertyInstance (new)\nisIProperty (duck, kept)" as P #LightYellow
  component "text/conversion/PropertyKeyValueConverter.ts" as C1
  component "json/text/conversion/PropertyKeyValueConverter.ts" as C2
}
package "core" {
  component "data/LayoutOptionData.ts\n(brand field, equals arm 2)" as L #LightYellow
  component "data/LayoutAlgorithmData.ts\n(getId, no brand)" as A
  component "data/LayoutCategoryData.ts\n(getId, no brand)" as K
}
L --> P : imports brand and guard
C1 --> P : checkCast(isIProperty), unchanged
C2 --> P : checkCast(isIProperty), unchanged
P ..> A : equals(algo) now false
L ..> K : equals(category) now false
@enduml
```
