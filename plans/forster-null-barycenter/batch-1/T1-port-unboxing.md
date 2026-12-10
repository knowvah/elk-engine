<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: port the unboxing at `:240`

**Owner:** orchestrator. **Budget:** 30 min.

## Context

`lastValue = group.getBarycenter();` (`ForsterConstraintResolver.java:240`) throws an NPE on a null barycenter on every
JVM. The port's `getBarycenter()!` (`ForsterConstraintResolver.ts:301`) assigns null and goes on. D1 says what the line
becomes, D2 says why the class's other four unboxings stay as they are, and D3 says how it is tested.

## Read-set

- Java at the pin: `~/git/knowvah/elk/plugins/org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/p3order/ForsterConstraintResolver.java:125-290`, `:296-345`, `:369-475`
- `src/alg/layered/p3order/ForsterConstraintResolver.ts:1-30`, `:120-440`
- `src/alg/layered/p3order/ForsterConstraintResolverConstraintGroup.ts:80-150`
- `src/alg/layered/p3order/ForsterConstraintResolver.test.ts:1-140`
- `src/java/lang/Unbox.ts`, `src/alg/layered/p1cycles/ModelOrderCycleBreaker.ts:1-20`, `ModelOrderCycleBreaker.test.ts:70-95`
- `test/helpers/with-assertions.ts`, `test/helpers/assertion-error-of.ts`
- `.agent-notes/forster-null-barycenter-planning.md` (probe source and classpath)

## Write-set

`src/alg/layered/p3order/ForsterConstraintResolver.ts`, `src/alg/layered/p3order/ForsterConstraintResolver.test.ts`,
this mission's journal.

## Steps

1. **Probe (D3).** Extend the planning probe to D3's four cases, and run it without and with `-ea` (check `uptime`; use
   `nice -n 10`). Journal each output line verbatim as `evidence`. Stop 5 if the message or the line differs from D1.
2. **Proofs (D2).** Write one `evidence` row per site (`:260`, `:265`, `:309-310`, `:323`), with the Java and TS lines
   that prove `:240` unboxes the same group first. Repeat D2's `grep` over `src/` and journal it.
3. **Red.** Append D3's `describe` block, run `npx vitest run src/alg/layered/p3order/ForsterConstraintResolver.test.ts`,
   and journal the result. The three assertions-off cases must fail (no throw), and the assertions-on case must already
   pass.
4. **Green.** Make D1's edit: the `unboxDouble` import, the module constant with its `:240` comment, the call at `:301`,
   and the `:239`/`:240` cite.
5. Run the README's T1 gates, the suite a second time with `ELK_DEV_ASSERTIONS=off`. Then run
   `grep -rn "117\|unboxing" src/alg/layered/p3order docs/conformance.md` and journal it: no text may still describe
   the dropped unboxing as open.
6. Commit with `git -c commit.gpgsign=false commit -F <file>`, subject
   `fix(layered): throw java's npe for a null forster barycenter`.

## Interface contracts

None change. T2 uses T1's form: `unbox*(read, <NAMED_CONSTANT>)`, with the constant holding the JVM's null-source text.

## Acceptance criteria

- Given two normal nodes with barycenters `[1, null]` and assertions off, when `processConstraints` runs, then it
  throws a `TypeError` whose message equals the probe's NPE message, and the list passed in is unchanged.
- Given `[null, 1]`, or `IN_LAYER_SUCCESSOR_CONSTRAINTS_BETWEEN_NON_DUMMIES = true` with `[1, null]`, with assertions
  off, when `processConstraints` runs, then it throws the same `TypeError`.
- Given `[1, null]` with assertions on, when `processConstraints` runs, then `assertionErrorOf` returns an
  `AssertionError` with message `''`.
- Given the p3order suite in both assertion modes, when it runs, then it is green, and its count exceeds 575 passed only
  by the new tests.
- Given the journal, when it is read, then it has the probe output and one D2 `evidence` row per site.

## Observability

N/A. There are no new observable operations, and the library has no logging.

## Rollback

Reversible: revert the commit. No data, ref or contract outside the package changes.
