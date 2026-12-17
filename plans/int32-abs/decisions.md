<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: int32-abs (issue #192)

## Auto-confirmed (unattended)

Planned unattended on 2026-12-17 from `/plan-mission --unattended next --branch chore/issue-queue`. Each decision is
the planner's recommendation, with what was rejected and the evidence, so the maintainer can audit it. No decision is
reserved to the maintainer: a new shim with JVM vectors first is the documented path (CLAUDE.md, AD-9, AD-13), and the
issue's step 3 ("or, if the maintainer prefers, drop `Int32.abs`") is an alternative it offers, not a question it asks.

### D1

**Question.** Where does Java's `Math.abs(int)` live in the port, and in what form?

- **A (chosen): `export function abs(a: number): number` in `src/java/lang/Int32.ts`**, written from the Javadoc of
  `Math.abs(int)` (<https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Math.html#abs(int)>): "If the
  argument is not negative, the argument is returned. If the argument is negative, the negation of the argument is
  returned. Note that if the argument is equal to the value of `Integer.MIN_VALUE` … the result is that same value,
  which is negative." The form is `a < 0 ? neg(a) : a` (reuses `neg`, whose JVM vectors already pin `-MIN == MIN`), so
  `abs(0)` is `+0`, never `-0`.
- B (rejected): `JavaMath.abs`. `JavaMath.ts` holds the `double`/`long` rounding and conversion functions
  (`round`, `d2i`, `l2i`, `floorDiv`), and `docs/translation-rules.md:252-253` already names `Int32.abs`. Choosing B would
  also change the rule.
- C (rejected, the issue's step 3): drop `Int32.abs` from § 1.9 and accept bare `Math.abs`. Row 6 of #192 is reachable
  from user input (a manual cut index; see D5) and changes which cut wins, so bare `Math.abs` is a translation gap, not
  a harmless form.

### D2

**Question.** How are the JVM vectors for `abs` recorded?

- **Chosen:** `tools/vectors/JavaVectors.java` appends `"abs"` to the end of `OPS` (`:43`), with `b` fixed at `{0}` as
  for `neg` (`i32Rows`, `:249-263`) and `case "abs" -> Math.abs(a);` in `apply` (`:265-278`). The operands are a new
  `ABS_INTS = {0, 1, -1, Integer.MIN_VALUE, Integer.MAX_VALUE, 7, -7, 3, -3, Integer.MIN_VALUE + 1}` (`INTS` plus the
  `MIN_VALUE + 1` the issue asks for). Appending at the end keeps every existing `i32` row of `lang.json` in place, so
  the ref diff is ten added lines.
- Rejected: adding `MIN_VALUE + 1` to `INTS`. That adds rows to all nine existing ops and moves rows inside the block,
  which makes the gate-7 review of an unchanged prefix harder for no evidence gain.
- **Inventory (ruling R1):** `Int32.test.ts:36` `expect(vectors.i32.length).toBe(558)` becomes `568`. Journal old
  value, new value and reason.
- `java-vectors.sh` rewrites all seven refs it owns; the other six (`random`, `numeric`, `hash`, `text`,
  `random-setseed`, `collections`) must come back byte-identical (`-XX:hashCode=2` makes them deterministic).

### D3

**Question.** Which of the 12 calls (6 rows of #192) use `Int32.abs`?

- **Chosen:** rows 2-6 (the three `Successor*` classes, `NetworkSimplexPlacerStraightEdges.ts` `length`, and
  `BreakingPointInserter.ts` `absDiff`). Row 5 changes no value today (the issue shows the `Int32.sub` around it reduces
  2^31 to Java's result), so it is converted for uniformity and its congruence comment (`:265`) is dropped.
- Row 1, `CubicSplineInterpolator.ts:205` `t[Math.abs(i - k)]`, stays bare. `i` runs `1..n-1` and `k` runs `1..m` with
  `m <= n - 1` (`:196-200`), so `|i - k| < n`: index arithmetic that cannot leave the int range, which
  `docs/translation-rules.md:111` leaves bare ("never bare `+` on ints that can exceed 2^31"). D6 records the reason.
- Rejected: rows 2-4 and 6 only (the issue's minimum). Leaving row 5 bare keeps a site that is correct only through a
  modular-arithmetic argument in a comment.

### D4

**Question.** What evidence pins rows 2-4 (`Successor*.apply` at extreme coordinates)?

- **Chosen:** a new last section `successors` in `test/golden/refs/java/alg-common.json`, recorded by
  `tools/vectors/AlgCommonVectors.java` through the oracle jars. For each of `SuccessorMaxNormWindingInMathPosSense`,
  `SuccessorLineByLine` and `SuccessorJitter`, and every `(x, y)` in
  `{MIN_VALUE, MIN_VALUE + 1, -2, -1, 0, 1, 2, MAX_VALUE - 1, MAX_VALUE}²`, one row
  `{ name, x, y, result: [x', y'] }` from `apply(new Pair<>(x, y), new Polyomino(…))` (3 × 81 = 243 rows; through
  `twice`, as every section). The section is written after `spore` in `main` (`:150-162`), so every earlier byte stays.
  A new test `src/alg/common/polyomino/SuccessorVectors.test.ts` replays it.
- Planning expectation (from the Java source): `SuccessorLineByLine` at `(MIN_VALUE, 0)` gives `(MIN_VALUE + 1, 0)` on
  the JVM (`Math.abs(MIN) > 0` is false), and the unconverted port gives `(MIN_VALUE, 0)`. The replay is red before
  the conversion; journal the red rows.
- Rejected: expected values derived by hand from the Java source. AD-13 allows it, but the oracle is available and
  the recorder runs in about 2 s.
- The Java's polyomino walk starts at `(0, 0)` and grows by one ring per cost level, so a layout does not reach
  `MIN_VALUE`; the vectors are the only evidence for these rows. Say so in the journal, not as a reachability claim
  beyond that.

### D5

**Question.** What evidence pins row 6 (`BreakingPointInserter.findBestCut`)?

- **Chosen:** a new stop site `BreakingPointInserter/absMinValueCut` in
  `tools/vectors/LayeredLoopsVectors/LayeredLoopsVectorsSites.java`, right after `improveCutsTie` (`:407-410`): a chain
  `gChain(lo("DIRECTION", RT, WRAP, "MULTI_EDGE", CUTTING, "MANUAL"), 3)` (or the smallest chain that reaches
  `findBestCut` with `idx = 1`), stop `"BREAKING_POINT_INSERTER"`, and `cuts(Integer.MIN_VALUE + 1)`. `.elkt` cannot
  carry `wrapping.cutting.cuts` ("IDataType class expected", journal of #112), so the loops recorder is the seam.
- Planning derivation (Java at the pin, `BreakingPointInserter.java:279-292`, improve-cuts on by default, distance
  penalty 2.0): at `idx = 1`, `rDist = Math.abs(MIN + 1 - 1) = MIN_VALUE`, `lDist = rDist + 1 = MIN + 1`,
  `lDist < rDist` is false, so `hit = rCut`, `dist = MIN_VALUE`, `score = spans + 2^62 < +inf`, and `bestCut = rCut`
  with `newIndex = 1`. The unconverted port computes `rDist = 2^31`, `lDist = MIN + 1`, takes `hit = lCut = null`, and
  `bestCut!.newIndex = idx` throws a `TypeError`. The replay is red before the conversion.
- **Inventory (R1):** `rowCounts.sites` 79 → 80 in the ref header; `LayeredLoopsVectors.test.ts:55` reads the
  `sites` count from the header, so no test literal is expected to change. Journal it anyway.
- Size: `layered-loops.json` is 16,511,138 bytes against the recorder's 16 MiB cap (16,777,216): 266,078 bytes left.
  A three-node row is expected under 10 KB.
- Not an ELK defect (R2 does not apply): Java's result is its documented `Math.abs` on a user-supplied index; nothing
  throws or hangs on the JVM.

### D6

**Question.** What do the docs say afterwards?

- `docs/translation-rules.md` § 1.9 bullet (`:252-254`): keep "`Math.abs(Integer.MIN_VALUE)` stays MIN (Javadoc) ->
  `Int32.abs`", add the vector source (`lang.json` `i32`, op `abs`), the five converted files, and the row-1 reason
  (bounded index arithmetic stays bare, `:111`). Name issue #192.
- `BreakingPointInserter.ts:28-33`: the `absDiff` comment says the abs is `Int32.abs` and drops "the open
  `Math.abs(int)` audit".
- `plans/int32-wrap-audit/` is never edited (append-only archaeology); the roadmap revision states that its two "open"
  notes on rows 5 and 6 are closed by this mission.
