<!-- SPDX-License-Identifier: EPL-2.0 -->

# Execution notes: equals-collection-rule (issue #185, 2026-12-14)

## Observation: JDK 21 lists skip the identity shortcut the Javadoc gives them

- **Context**: Adopting the draft rule for `equals` at collection calls as `docs/translation-rules.md` § 6.10.
- **Finding**: The Javadoc defines `List.contains`, `indexOf`, `lastIndexOf` and `remove(Object)` with
  `Objects.equals(o, e)` (true for `o == e`). On JDK 21.0.1 (macOS arm64), `ArrayList` and `LinkedList` have no identity
  test (the `o.equals(e)` direction is the Javadoc's; the probe compares an instance with itself): one instance of a
  class with a non-reflexive `equals` (a `NaN` field) is not found in a list holding it. `HashSet.contains` and
  `HashMap.get` find it (identity first). Black-box `jshell` probe; script and output in issue #242 and in
  `plans/equals-collection-rule/decision-journal.md` row `probe`.
- **Impact**: A list `equals` call ports as `some`/`findIndex`/a loop over `equals` only, with no `===` test first;
  a hashed lookup keeps `JavaHashMap`'s `===` first. Reaches a `KVector` holding `NaN` (`HypernodesProcessor`'s
  `removeEqual`). Do not "fix" either side toward the Javadoc text.
- **Confidence**: Medium until #242 commits a JVM vector.
