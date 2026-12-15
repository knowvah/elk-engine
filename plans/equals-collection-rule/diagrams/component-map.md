<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map

```plantuml
@startuml
component "docs/translation-rules.md\n(§ 6.10 added)" as Doc #LightYellow
component "docs-site/guide/translation-rules.md\n(@include, unchanged)" as Site
component "plans/value-equals-audit/audit/\n(read only)" as Audit
component "src/ precedents\n(read only)" as Src
component "JavaHashMap / HashStrategy\n(read only)" as Shim
component "plans/roadmap.md\n(appended)" as Road #LightYellow
component ".agent-notes/equals-collection-rule.md\n(created)" as Notes #LightYellow
Site --> Doc : includes at build
Doc --> Audit : cites rows as code spans
Doc --> Src : cites symbols
Doc --> Shim : names the identity-first lookup
Road --> Doc : records the revision
Notes --> Doc : records the JDK 21 observation
@enduml
```
