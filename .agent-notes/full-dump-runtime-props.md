<!-- SPDX-License-Identifier: EPL-2.0 -->

# full-dump-runtime-props: execution observations (issue #219, 2026-12-18)

## Observation: full dumps compare a `{ class }` value by its simple name

- **Context**: writing the unit case "a `random` of another class" for `compareFullDump`.
- **Finding**: `comparableValue` (`test/helpers/layered-phase-replay-compare.ts`) cuts the package from a `{ class }`
  encoding on both sides. `{ class: 'Random' }` therefore equals the recorded `java.util.Random`, and a difference prints
  as `expected {"class":"Random"}`.
- **Impact**: a wrong package, or a `JAVA_CLASS_TWINS` entry that is missing while the TypeScript class has the Java simple
  name, is not a difference in a full dump. A test or control that should fail needs another simple name.
- **Confidence**: High

## Observation: what the full dump says about `random` and `spacings`

- **Context**: `compareFullDump` reads both since this mission.
- **Finding**: the recorded values are `{ class: 'java.util.Random' }`, without the state, and for `Spacings` its `graph`
  and the class name of its two tables, without their contents.
- **Impact**: the comparison proves that the generator is there and that the spacings belong to the right graph. A wrong
  seed or a wrong table entry shows only in the layout that follows.
- **Confidence**: High
