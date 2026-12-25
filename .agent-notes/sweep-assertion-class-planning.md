<!-- SPDX-License-Identifier: EPL-2.0 -->

# sweep-assertion-class: planning notes

## Observation: the oracle rebuild makes every sweep cache stale

- **Context**: planning #181; the loops and compound caches date from 2026-12-13 and 2026-12-10.
- **Finding**: each sweep script's stamp hashes `oracle-build.json` whole (`tools/oracle/loops-sweep.sh:99-110`), and that
  file carries `builtAt`. The oracle was rebuilt at 2026-12-16T19:44Z with the same commit and patches, so the stamps no
  longer hold and the next script run re-records, even though nothing the sweep reads changed.
- **Impact**: budget a cold re-record (about a minute each for loops and compound) after any oracle rebuild.
- **Confidence**: High (read in source; the re-record itself is T2's evidence)
- Superseded 2026-12 by oracle-identity-reader (#260): the stamps leave `builtAt` out, so a rebuild with the same commit,
  patches, JDK and jars keeps the sweeps fresh.

## Observation: no other sweep accepts any class on a throws case

- **Context**: applying "fix the class" to #181.
- **Finding**: `labels`, `phase`, `pipeline`, `order`, `placement` and `routing` return a mismatch unless
  `nameOf(error) === line.class`; `tools/corpus/ts-layout-classify.ts` `classify` maps `NullPointerException` to
  `TypeError` and `StackOverflowError` to `RangeError` and otherwise compares names. Only loops and compound check presence.
- **Impact**: the #181 rule has exactly two sites; no audit issue is needed.
- **Confidence**: High

## Observation: some compound layouts run with assertions off

- **Context**: reading `.agent-notes/corpus-sweeps-asserts.md`.
- **Finding**: the #32 end-label rule runs 10 compound-sweep layouts with assertions off, so on those no `devAssert` can
  throw, and the new rule cannot fire there whatever the port does.
- **Impact**: "compound green with the rule" is evidence only for the layouts that run with assertions on.
- **Confidence**: Medium (count from the 2026-11-25 census; not re-measured)
