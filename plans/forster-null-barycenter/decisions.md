<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: forster-null-barycenter (issue #117)

These decisions are locked for this mission. If execution finds a contradiction, stop 5 fires
([stop-conditions.md](stop-conditions.md)). Java lines are `ForsterConstraintResolver.java` at the pin `8bca22f4` unless
named otherwise.

## D0: what done means

#117's "Scope" offers two branches: port the unboxing as an explicit null check that throws `TypeError` at the Java
position, with a unit test from the Java source, or list it in `docs/conformance.md` as a known deviation on
unreachable input. This mission takes the first. Its second sentence ("If #113 restores row 123 with `lastValue`, do it
in the same change") is already satisfied: #113 restored `lastValue` (`ForsterConstraintResolver.ts:297-301`,
`plans/dev-assert/inventory.md:223`), so the change is one call at `:301`.

## D1: port the unboxing at `:240` through `unboxDouble`

**Context.** `lastValue = group.getBarycenter();` unboxes a `Double`. Elkgraph-model D10 raises a Java NPE as a
`TypeError`, and `src/java/lang/Unbox.ts` already does this with HotSpot's message at 41 call sites in 14 source files.
**Decision.** `ForsterConstraintResolver.ts:301` becomes
`lastValue = unboxDouble(group.getBarycenter(), CONSTRAINT_GROUP_BARYCENTER);`, keeping the `devAssert` of `:300` in
front of it and `resetIncomingConstraints()` after it. `CONSTRAINT_GROUP_BARYCENTER` is a module constant holding the
JVM's null-source text,
`the return value of "org.eclipse.elk.alg.layered.p3order.ForsterConstraintResolver$ConstraintGroup.getBarycenter()"`,
with a one-line comment naming `:240`. Keep the `// ForsterConstraintResolver.java:239` cite, and add `:240` to it.
**Consequences.** Without assertions, a null barycenter throws at the first null group, before any constraint is
reset on that group and before `nodes` is cleared. This is the JVM's state at the throw. With assertions on, the
`AssertionError` of `:239` comes first, as on a JVM with `-ea`. No new shim or helper (AD-16b).

## D2: the other barycenter unboxings are dominated by `:240`, and stay as they are

**Context.** The class unboxes `getBarycenter()` four more times: `:260` (`.floatValue()`), `:265` (`>`), `:309-310`
(inside two `assert`s), and `:323` (`>`). In TS they are `getBarycenter()!` (`ForsterConstraintResolver.ts:322`,
`:327`, `:363-369`, `:395`), where JS would coerce null to 0. Every `findViolatedConstraint` call unboxes every group of
`groups` at `:240` before `:260` and `:265` run. Successor constraints link only nodes of the same layer
(`IN_LAYER_SUCCESSOR_CONSTRAINTS`, layout units), and that layer is the `nodes` list. A merged group's barycenter
(`ConstraintGroup.java:440-453`) is non-null when both parts are.
**Decision.** No code change at these four sites. T1 journals one `evidence` row per site, giving the Java and TS lines
that prove `:240` runs first on the same group, or a counter-example. A counter-example is stop 2.
**Consequences.** The four `!`s keep their meaning ("non-null, proven"). No unreachable `unbox` call is added whose
message no input could test.

Every other read of the barycenter `Double` in `src/` is guarded by a null test, as in the Java. Planning checked
`BarycenterHeuristic.ts:170-210, :407-411`, `ModelOrderBarycenterHeuristic.ts:211-222` and
`ForsterConstraintResolverConstraintGroup.ts:95-100, :239-240`. T1 repeats the search
(`grep -rn "\.barycenter\b\|getBarycenter()" src --include=*.ts`) and journals it.

## D3: one test pair per mode, with the probe's values

Append a `describe('ForsterConstraintResolver: a null barycenter (issue #117)')` block to
`ForsterConstraintResolver.test.ts`, using its `layerOf` and `withAssertions`/`assertionErrorOf` helpers:

| Case | Mode | Expected (JVM probe) |
| ---- | ---- | -------------------- |
| two normal nodes, barycenters `[1, null]` | off | `TypeError`, the full JVM message of the README; the `nodes` list passed in is unchanged |
| two normal nodes, barycenters `[null, 1]` | off | the same `TypeError` (first group) |
| `IN_LAYER_SUCCESSOR_CONSTRAINTS_BETWEEN_NON_DUMMIES = true`, `[1, null]` | off | the same `TypeError`, thrown from the first stage (`:137`) |
| two normal nodes, `[1, null]` | on | `AssertionError` with message `''` (the JVM's `null`, as the file's existing case at `:89`) |

**Before the test is written,** T1 reruns the planning probe for all four cases (source in
`.agent-notes/forster-null-barycenter-planning.md`), under `$TMPDIR`, against the oracle jars, without and with `-ea`.
It journals each output line verbatim, and only then writes the expectations (AD-13). Where the probe output differs from
this table, the probe wins, and the difference is journaled. A red run against the old code (no throw) is journaled before
the edit.

## D4: audit the construct in `alg.layered`; fix up to six sites; one issue for the rest

**Context.** Queue policy: a defect that comes from a Java construct is a class, and every site of the construct in the
mission's bundle (`alg.layered`) is fixed in the mission, or one audit issue lists them. `docs/translation-rules.md` has
no rule for null unboxing (`grep -in unbox docs/translation-rules.md`: nothing). The shim exists, and
`docs/conformance.md:2028-2030, :2535-2538` cite it. Planning found no open issue on the construct (searches for
"unboxing", "Unbox", "NullPointerException", "TypeError").
**Decision.** T2 writes `plans/forster-null-barycenter/unboxing-audit.md`, with one row per `alg.layered` site at which
the Java unboxes a value that can be null:

- **Sources to search.**
  - Properties typed `Integer`/`Double`/`Boolean` with no default (`new Property<number>('<id>')` with one argument, in
    `src/alg/layered/options/` and in the `src/core/options/CoreOptions.ts` entries `LayeredOptions` re-exports). Read
    each in `alg.layered` with LSP find-references, and check the Java at each read.
  - Boxed fields and locals of the Java bundle (`grep -rnE "\b(Double|Integer|Boolean|Float|Long)\s+\w+\s*(;|=)"` over
    `plugins/org.eclipse.elk.alg.layered/src`; planning's hits include `GraphStats.java:47-49`,
    `ComponentsToCGraphTransformer.java:289`, `BKCompactor.java:398`, `InteractiveNodePlacer.java:106`,
    `PartitionPreprocessor.java:95-96`, `GraphTransformer.java:861`, `GraphConfigurator.java:117,124`,
    `ComponentsProcessor.java:98`).
  - `ast-grep run -l ts -p '$A.getProperty($P)!' src/alg/layered` (18 non-test hits at planning).
- **Classes.** `shimmed` (already read through `Unbox.ts`), `non-null` (a non-null default, or a proof that the value is
  assigned on every path, cited), `diverges` (the Java throws an NPE where the port goes on).
- **Fixes.** Fix at most six `diverges` sites, in the form of D1: a `unbox*` call with the JVM's message. Each fix
  needs a JVM probe line and a test pair as in D3. When there are more than six, or when one needs more than a local
  wrap (a signature change, or a reachability question with no answer), leave it listed and unfixed.
- **Issue.** File exactly one issue: `gh issue create --label follow-up --label cause:translation-gap`, titled
  `audit: java null unboxing (Unbox.ts) outside forster's barycenter`. It lists every unfixed `diverges` row of the audit,
  the construct's search recipe for the other bundles (above, with the bundle path swapped), and a drafted
  `docs/translation-rules.md` row:
  `| auto-unboxing of a nullable Integer/Double/Boolean | NPE at the unboxing | unbox*(value, source) from src/java/lang/Unbox.ts, HotSpot message; never \`!\` on a value that can be null |`.
  Search first (queue rule). If an open issue covers the construct by then, comment on it instead.

**Consequences.** The in-bundle class is closed or listed, with a cap that keeps the mission in budget. The issue is the
maintainer's choice of what joins the queue. Out-of-bundle sites are listed, not fixed.

## D5: no recorder, vector or golden; the probe is throwaway

The message is a HotSpot string. The precedents pin it in a unit test (`ModelOrderCycleBreaker.test.ts:74-76`) from an
oracle run. Here no layout reaches the state, so a probe on the oracle jars (public API only) under `$TMPDIR` is the
source, as `plans/self-loop-assert-arms` used one. Its source goes in the planning notes, and its output goes in the
journal. Adding rows to `tools/vectors/LayeredOrderVectors.java` (3,037 lines, issue #143) would rerecord
`layered-order.json` for an invalid state that no pipeline row can carry. `test/golden/refs/` stays byte-identical.

## D6: commit

T1 and T2 commit as they go: T1's subject is `fix(layered): throw java's npe for a null forster barycenter`, and T2's,
if it fixes a site, is `fix(layered): unbox nullable values as java does (<n> sites)`. T3 squashes everything onto the
base: tag `forster-null-barycenter/pre-squash`, `git reset --soft <base>`, one commit, footer `Refs: #117`, no
attribution lines.

## Auto-confirmed (unattended)

Recorded by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-11-26. `next` resolved to #117: the
lowest-numbered open `queue:ready` issue, none `queue:planned`, no "Blocked by" line, no `needs-ruling` label.

| Decision | Chosen | Rejected | Evidence |
| -------- | ------ | -------- | -------- |
| D0 | port the unboxing | known deviation in `docs/conformance.md` | `Unbox.ts` and D10 make every other unboxing a `TypeError`. The conformance deviations are for platform causes (AD-4 amendment), and this one is a translation gap with a one-call fix |
| D1 | `unboxDouble` + module constant | inline `if (x === null) throw new TypeError(...)`; a new shim | 41 call sites in 14 source files use the shim, and `ModelOrderCycleBreaker.ts:17-18` uses the constant pattern. AD-16b: no new shim |
| D2 | prove dominance, no edit | wrap all five sites | Four of the sites are unreachable once `:240` throws, so their messages could not be tested. A proof row is checkable, and stop 2 catches a wrong proof |
| D3 | probe first, then tests | expectations typed from HotSpot's documented message pattern | AD-13: expected values come from the JVM. The planning probe already matched the README's message |
| D4 | audit `alg.layered`, fix ≤ 6, one issue | fix every site in every bundle; file the issue without auditing | Queue policy "fix the class" for the bundle, against the 1-4 h budget. Planning measured 18 `getProperty()!` reads plus 10+ boxed Java fields and locals in the bundle, most expected `non-null` |
| D5 | throwaway probe | new rows in `LayeredOrderVectors` | No pipeline state carries a null barycenter into P3. The recorder is a split candidate (#143) |

No decision is Irreversible, and no published API or data contract changes.
