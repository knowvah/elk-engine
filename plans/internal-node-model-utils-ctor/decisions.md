<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decisions: internal-node-model-utils-ctor (issue #180)

Locked for this mission. A contradiction found during execution fires stop 3 ([stop-conditions.md](stop-conditions.md)).

## D0: what done means

#180's "Done when": "the constructor throws as the Java does (or the class comment says why not), and the gates pass". Its scope
adds one additive test through `Reflect.construct`, and "no expected value of an existing test changes (AD-13)". The
maintainer's comment on #180 adds the coverage-baseline entry, which the test closes (D4).

## D1: the constructor throws the shim, with no message

**Context.** Java: `protected InternalNodeModelUtils() { throw new AssertionError(); }` (Xtext 2.36.0.v20240825-0714 source jar
in `~/.m2/repository/p2/osgi/bundle/org.eclipse.xtext.source/`, lines 46-48). `new AssertionError()` has a `null` detail
message; the shim's no-argument form gives `''` (its class comment: "without one the message is empty (Java: `null`)").
**Decision.** `private constructor() { throw new AssertionError(); }`, importing `../../../java/lang/AssertionError.js`, with
a doc comment `@see InternalNodeModelUtils.java:46-48` as `SplinesMath.ts:80-87` has. The class comment says the constructor
is ported and has no caller.
**Consequences.** No caller exists, so nothing observable changes outside the new test.

## D2: the constructor stays `private`

**Context.** Java's is `protected`, for client subclasses (`@noextend`). The port has no subclass
(`grep -rn "extends InternalNodeModelUtils" packages/elk-engine/src` is empty) and the class is not exported.
**Decision.** Keep `private`, as today and as #180's scope writes it.

## D3: one additive test through `Reflect.construct`

A new `describe('InternalNodeModelUtils constructor')` in `InternalNodeModelUtils.test.ts`, shaped like `SplinesMath.test.ts:124-133`:
catch the error of `Reflect.construct(InternalNodeModelUtils as unknown as new () => object, [])`, then assert
`toBeInstanceOf(AssertionError)` and `message` `toBe('')`. Also assert that it is not `instanceof Exception`
(`src/java/lang/Exception.ts`), the Java parent chain (`AssertionError` is a `java.lang.Error`).

## D4: the coverage-baseline entry leaves

`tools/coverage-gate/baseline.json:1596-1606` lists the file at 100/100/100/80, reason `needs-evidence`, note "The constructor".
The ratchet (`tools/coverage-gate/check.ts:9-17`): an entry leaves when its file is at 90% on all four; the gate reports it and
does not fail. Remove the entry in T1. `test/coverage-gate/baseline.test.ts` holds no count of entries (its line 2), so no
inventory assertion changes; if one did, ruling R1 applies.

## D5: the two ELK sites go to one audit issue

The ast-grep scan (constructor whose body has a direct `throw`) over the pinned ELK `plugins/` finds three sites:
`SplinesMath.java:53` (ported by assertion-error-shim), `LGraphAdapters.java:51-53` and `ElkGraphAdapters.java:55-57`, both
`throw new IllegalStateException(...)`, ported as `private constructor() {}` (`src/alg/layered/graph/LGraphAdapters.ts:34`,
`src/core/util/adapters/ElkGraphAdapters.ts:32`; baseline entries `reason: unreachable`). Over the third-party source jars,
restricted to ported class names, it finds `InternalNodeModelUtils` and gson `Streams` (the port is a `const` object with no
constructor: no counterpart). The two ELK sites are in `alg.layered` and `core`, not this mission's bundle, so the queue rule
is one `follow-up` audit issue, `cause:translation-gap`, listing both sites, and drafting the missing translation rule
(`docs/translation-rules.md` has none for a hidden constructor that throws). Planning found no open issue on either site.

## D6: no oracle run

The behaviour is a Java `throw` with no caller, in a third-party bundle the oracle does not exercise on its own; the Java source
is the specification and the test pins it. No ref, vector or golden changes.

## Auto-confirmed (unattended)

Planned by `/plan-mission --unattended next --branch chore/issue-queue` on 2026-12-16. `next` resolved to #180: the
lowest-numbered open `queue:ready` issue, none `queue:planned`, no "Blocked by" line, no `needs-ruling` label.

| Decision | Taken | Rejected | Evidence |
| -------- | ----- | -------- | -------- |
| D1 form | `throw new AssertionError()` | (a) leave the constructor empty and say why in the class comment, which #180 allows; (b) `devAssert(() => false)` | Nothing argues against porting it: no caller, no test change, and it closes the coverage entry. (b) is a different Java construct (`assert` runs only under `-ea`; `throw` always). |
| D2 visibility | `private` | `protected`, as the Java | No subclass exists or is exported; `protected` would add an extension point the port has no use for (YAGNI). #180's scope writes `private`. |
| D5 scope | one audit issue | fix both ELK sites here | Queue policy: fix the class in this mission only inside its bundle, otherwise one audit issue listing every site. |
