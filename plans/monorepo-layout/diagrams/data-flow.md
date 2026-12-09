<!-- SPDX-License-Identifier: EPL-2.0 -->

# Data flow: release after the move (T6)

```plantuml
@startuml
actor Maintainer
participant "GitHub main" as Main
participant "release.yml\n(env: release)" as WF
participant "semantic-release\ncwd packages/elk-engine" as SR
participant "git tags" as Tags
participant "npmjs (OIDC)" as Npm
participant "GitHub Packages" as GHP

Maintainer -> Main : merge PR (merge commit)
Main -> WF : push event
WF -> SR : npx semantic-release
SR -> Tags : newest tag matching v${version}
Tags --> SR : v1.1.2
SR -> SR : analyse commits since v1.1.2
alt releasable (feat/fix/breaking)
  SR -> Tags : push v<next>
  SR -> Npm : publish packages/elk-engine (pkgRoot .)
  WF -> GHP : mirror step reads packages/elk-engine/package.json
else chore/refactor/test/docs/ci only
  SR --> WF : no release
end
@enduml
```
