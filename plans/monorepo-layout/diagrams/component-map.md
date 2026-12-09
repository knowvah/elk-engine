<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: monorepo-layout (proposed, after T5)

```plantuml
@startuml
skinparam componentStyle rectangle
package "repo root (private workspace root)" {
  [package.json\nworkspaces + delegating scripts] as RootPkg
  [vitest.config.ts\nprojects + coverage] as RootVitest
  [docs-site/ + docs-site/test/] as Docs
  [.github/workflows/release.yml] as Release
  [plans/, docs/, .agent-notes/\n(prose paths package-relative)] as Prose
}
package "packages/elk-engine (@knowvah/elk-engine)" {
  [src/] as Src
  [test/] as Test
  [tools/ + tools/lib/repo-root.sh\n+ tools/repo-root.ts] as Tools
  [.releaserc.json\ntagFormat v${version}] as Rc
  [README.md, LICENSE, NOTICE.md] as Meta
}
folder "outside the repo (AD-15)" {
  [../elk] as Elk
  [../elk-oracle] as Oracle
  [../../eclipse-elk/elk-models] as Models
}
RootPkg --> Src : -w @knowvah/elk-engine scripts
RootVitest --> Test : project
RootVitest --> Docs : project
Docs --> Src : layout() import (PR 2 playground)
Docs --> Test : copy-goldens reads test/golden/refs
Tools --> Elk : REPO_ROOT/../elk
Tools --> Oracle : REPO_ROOT/../elk-oracle
Tools --> Models : REPO_ROOT/../../eclipse-elk/elk-models
Release --> Rc : working-directory packages/elk-engine
Test --> Src : imports
@enduml
```
