<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: from the draft to § 6.10

```plantuml
@startuml
participant "value-equals-audit\nDraft rule" as Draft
participant "T1 executor" as T1
participant "jshell (JDK 21.0.1)" as JDK
participant "src/ precedents" as Src
participant "docs/translation-rules.md" as Doc
participant "T2 executor" as T2
participant "GitHub issues" as GH
Draft -> T1 : draft table and text
T1 -> JDK : probe.jsh (non-reflexive equals)
JDK --> T1 : lists: no identity shortcut; hashed: identity first
T1 -> Src : ast-grep each cited symbol
Src --> T1 : construct present
T1 -> Doc : § 6.10, summary row, § 6.1 bullet
T2 -> GH : search, then file one follow-up (evidence gap)
GH --> T2 : issue number
T2 -> Doc : replace #TBD with the number
T2 -> GH : closing comment on #185
@enduml
```
