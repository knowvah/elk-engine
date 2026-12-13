<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what the mission reads and writes

```plantuml
@startuml
package "ELK at 8bca22f4 (read only)" {
  [AlternatingLayerUnzipper]
  [InvertedPortProcessor]
  [SplineEdgeRouter]
  [ComponentsCompactor]
}
package "scratch ($TMPDIR)" {
  [shadow classes and graphs] as Scratch
}
package "this repository" {
  [diagnosis.md, components-nan.md] as Prose
  [ComponentsCompactorAnchored.test.ts] as Pin
  [docs/] as Docs
}
cloud "GitHub" {
  [knowvah/elk issue] as Fork
  [comment on #148] as Comment
}

[AlternatingLayerUnzipper] --> Scratch : T1, T2
[InvertedPortProcessor] --> Scratch : T1
[SplineEdgeRouter] --> Scratch : T1
[ComponentsCompactor] --> Scratch : T3
Scratch --> Prose
Prose --> Fork : T4
Prose --> Pin : T5
Prose --> Docs : T6
Prose --> Comment : T6
@enduml
```
