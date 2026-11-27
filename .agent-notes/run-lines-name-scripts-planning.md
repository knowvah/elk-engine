<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: run-lines-name-scripts (issue #134, unattended, 2026-11-27)

## Observation: docs/translation-rules.md no longer feeds a translated page

- **Context**: #134 says editing `docs/translation-rules.md` marks 23 translated copies stale.
- **Finding**: `scripts/docs-i18n-status.mjs` lists `guide/translation-rules.md` in `TRANSLATABLE_EXCLUDES`, and
  `scripts/i18n-hash.mjs` `INCLUDED_SOURCES` maps only `conformance.md` and `guide/architecture.md` to `docs/`
  sources. The translated page that names `GuavaVectors.java` is `docs-site/guide/java-foundations.md:32`.
- **Impact**: edits to `docs/translation-rules.md` cost no translation work; edits to `java-foundations.md` do.
- **Confidence**: High (both scripts read; the status report lists only `guide/architecture.md` as stale).

## Observation: the scripts' headers point back at the programs' Run: lines

- **Context**: Planning the edit of the two `// Run:` lines.
- **Finding**: `core-jdk-vectors.sh:4-5`, `guava-vectors.sh:6` and `docs/architecture/elk-upgrade.md:358-359` justify
  the scripts' commands by "the command in the program's header". Once the header names the script, that is circular.
- **Impact**: any edit of a recorder's `Run:` line must also reword the prose that cites it.
- **Confidence**: High
