<!-- SPDX-License-Identifier: EPL-2.0 -->

# Component map: what decides where a nav entry points (proposed)

```plantuml
@startuml
title getting-started-locales: parts and dependencies (proposed)
package "docs-site/" {
  [guide/getting-started.md\n(unchanged)] as EN
  [<locale>/guide/getting-started.md x 23\n(new)] as TR
  [<locale>/index.md, guide/overview.md x 46] as IN
}
package "docs-site/.vitepress/" {
  [i18n.ts\nNavLabels, TRANSLATABLE_EXCLUDES,\nnavFor, sidebarFor] as I
  [locales/<locale>.ts x 23] as L
  [config.ts] as C
}
[packages/elk-engine/test/docs/examples] as EX
[scripts/docs-i18n-status.mjs\n(copy of the excludes)] as S
[locale-complete.test.ts] as T
EN --> TR : translated, sourceHash
EX --> EN : <<< snippet
EX --> TR : <<< snippet, same line
IN --> TR : prefixed link
L --> I : two new labels
I --> C : nav, sidebar, completeness check
C ..> TR : build fails if missing
T ..> I
T ..> S : same excludes (i18n-status.test.ts)
@enduml
```
