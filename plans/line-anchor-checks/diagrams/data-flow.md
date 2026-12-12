<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: a source edit moves a cited line (proposed)

```plantuml
@startuml
title An edit above a cited line, after the mission (proposed)
actor "mission" as M
participant "src/**/*.ts" as SRC
participant "npm run coverage\n(vitest)" as GATE
participant "source-arms.ts\n(oxc-parser)" as ARMS
participant "math-call-sites\nfitness test" as MATH
participant "arm table or\nconformance.md" as TAB
participant "compound-site-arms.mjs\n(by hand)" as TOOL

M -> SRC : add an import
M -> GATE : gate 4
GATE -> ARMS : does an arm of this form start on this line?
ARMS --> GATE : entries without one
GATE -> MATH : table (file, line, fn) == scan?
MATH --> GATE : cells without the call
GATE --> M : fails, names entry and steps
M -> SRC : find where the construct went (git)
M -> TAB : correct the line number
M -> TOOL : is the arm still taken?
TOOL --> M : taken
@enduml
```
