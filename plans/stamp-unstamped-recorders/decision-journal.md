<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal: stamp-unstamped-recorders (issue #173)

Maintainer-directed change from an interactive session on 2026-12-10, not a queue mission. Base `7323854f`.

## Ruling (#173, 2026-12-10)

1. "As recorders are 'found', the value ought to reflect that change." The count follows the stamping recorders.
2. Not answered separately; ruling 1 implies `last-ulp.json` is stamped like the others.
3. "Count is not frozen." Same as standing ruling R1 (2026-11-26), which postdates the issue.

## Rows

| # | Decision | Evidence |
| - | -------- | -------- |
| 1 | `LastUlpVectors.java` and the six `Dot*Vectors.java` entry files (Jdk, Lexer, Parse, Write, Export, Import) each gain a private `elkCommit()`, copied from `AlgCommonVectors.java:115` with the issue number changed, and write `"oracle": "<pin>"` as the header's second key, after `jdk`, as the 29 refs stamped before do. | Every stamped ref under `test/golden/refs/java/` puts `oracle` second; none of them has an `arch` key, so `oracle` goes before `arch`. |
| 2 | The `elkCommit()` helper goes in the entry file, not in a helper of a multi-file program, because the fitness test counts top-level `tools/vectors/*.java` files that call it. | `test/architecture/elk-pin.fitness.test.ts:145-147`. |
| 3 | `EXPECTED_STAMPING_RECORDERS` goes from 41 to 48 (ruling R1 and #173's ruling 1/3). Old 41, new 48: the seven recorders of row 1. | `npx vitest run test/architecture/elk-pin.fitness.test.ts`: 9 passed. |
| 4 | Header comments of the seven recorders, `DotWriteVectors/DotWriteModels.java:4`, `dot-vectors.sh:15`, `docs/conformance.md` (§ Graphviz DOT, "Pin stamp") and `docs/architecture/graphviz-dot.md` now say the refs are stamped. `plans/graphviz-dot/decisions.md` D7 stays as written (a finished mission's file); the roadmap revision records that D7 is superseded. | `grep -rn '#173'` outside `plans/`. |
| 5 | Re-recorded by script on the reference platform: `last-ulp-vectors.sh` and `dot-vectors.sh` into a scratch directory, then copied over the refs. Oracle `8bca22f4afa3371562d2f702d59929818f7f7b71` + 0001-0004 (`oracle-build.json` built 2026-11-25), JDK 21.0.1, arm64. Each of the seven refs must differ from the base by exactly one added line, `"oracle": "8bca22f4…"`, with no row changed; any other diff is an AD-13 STOP. | All seven programs printed `cache: <P> recorded` (cold: the source change moved every salt), exit 0, about 14 s in all. `diff` against the base: exactly one added line at line 3 of each ref, no other change. |
| 6 | Not in scope: `LabelSizingVectors`, `LayeredLabelMetricsVectors` and `LayeredRoutingSweep` also do not call `elkCommit()`; the first two run ELK. Not checked whether that is deliberate. | `for f in tools/vectors/*.java; do grep -q 'elkCommit()' "$f" \|\| echo "$f"; done` |
