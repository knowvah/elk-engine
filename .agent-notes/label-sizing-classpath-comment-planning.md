<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: label-sizing-classpath-comment (issue #136, unattended, 2026-12-09)

## Observation: #136's completeness check missed a docs row

- **Context**: #136's "Checked" paragraph says no other present-tense site describes `java-tests.sh`'s old two-bundle
  list.
- **Finding**: `git grep -n -i 'both test bundles'` outside `plans/` and `.agent-notes/` finds
  `docs/architecture/alg-layered.md:486`, the `java-tests.sh exits before any class` troubleshooting row. The issue's
  grep was `java-tests\.sh` over `tools/vectors` only.
- **Impact**: a check for stale prose about a script must grep the docs for the claim's words, not only for the
  script's name.
- **Confidence**: High

## Observation: the recorder's JVM flags are not those of java-tests.sh

- **Context**: #136 suggests "the third-party list and the JVM flags are those of tools/oracle/java-tests.sh".
- **Finding**: Both export `-XX:+UnlockExperimentalVMOptions -XX:hashCode=2` through `JAVA_TOOL_OPTIONS`, but
  `label-sizing-vectors.sh:104-105` (base `74e98b4a`; `:109-110` after this mission's comment edits) also passes
  `-Djava.awt.headless=true` and, outside `--remeasure-awt`, `-Dorg.eclipse.elk.alg.test.textMeasurer=fixed`. The two `THIRD_PARTY` arrays are textually identical.
- **Impact**: any comment comparing the two scripts should claim the classpath build, not the flags.
- **Confidence**: High
