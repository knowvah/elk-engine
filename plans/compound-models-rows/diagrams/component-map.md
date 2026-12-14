<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map

```plantuml
@startuml
package "LayeredCompoundVectors/" {
  [Families\nevidenceModelSpecs (new)] as CF
  [Sites\nbuildAll] as CS
}
file "layered-compound.json" as RC
[LayeredCompoundVectors.test.ts] as TV
[CompoundGraphPreprocessorSections.test.ts] as TP
[LayeredCompoundTwins.test.ts] as TT
[layered-compound-replay-ref.test.ts] as TR

CS --|> CF : extends, calls evidenceModelSpecs
CS --> RC : 6 rows after the models rows
RC --> TV : replayed at AD-4
RC --> TP : count 10 to 11
RC --> TT : 26 to 27 ids
RC --> TR : unchanged; blocks the 18 resizer rows
@enduml
```
