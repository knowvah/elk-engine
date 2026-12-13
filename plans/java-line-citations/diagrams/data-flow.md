<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: someone cites a recorder line (proposed)

```plantuml
@startuml
title A new line citation into tools/**/*.java, after the mission (proposed)
actor "mission" as M
participant "comment or doc" as C
participant "npm run coverage\n(vitest)" as GATE
participant "tool-java-citations\nfitness test" as T
participant "translation-rules.md\n§ Conventions" as R

M -> C : writes <File>.java:<n>
M -> GATE : gate 4
GATE -> T : scan docs, src, test, tools
T -> T : is <File> a Java file under tools/?
T --> M : fails, names file, line and citation
M -> R : which form?
M -> C : names the method instead
@enduml
```
