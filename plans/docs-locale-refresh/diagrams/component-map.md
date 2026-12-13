<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: sources and translations (proposed)

```plantuml
@startuml
title docs-locale-refresh: what derives from what (proposed)
package "docs/" {
  [architecture/overview.md] as O
  [architecture/component-map.md\n(unchanged)] as M
  [translation-rules-collections.md\n(English only)] as R
}
package "docs-site/" {
  [guide/architecture.md\n(include ranges, #223)] as W
  [guide/java-foundations.md] as F
  [<locale>/guide/architecture.md x 23] as LA
  [<locale>/guide/java-foundations.md x 23] as LF
}
O --> W : @include by line
M --> W : @include by line
O --> LA : translated, one hash
M --> LA : translated, same hash
F --> LF : translated, hash
[translation-lint.test.ts] ..> LA : links, fences, hash form
[translation-lint.test.ts] ..> LF
@enduml
```
