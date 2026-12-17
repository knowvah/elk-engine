<!-- SPDX-License-Identifier: EPL-2.0 -->

# T1: the constructor throws the shim

**Owner:** orchestrator. **Budget:** 15 min. Paths are relative to `packages/elk-engine/`.

## Context

Xtext 2.36.0 `InternalNodeModelUtils.java:46-48`:

```java
protected InternalNodeModelUtils() {
	throw new AssertionError();
}
```

The port's `private constructor() {}` (`src/xtext/nodemodel/impl/InternalNodeModelUtils.ts:10`) drops the throw, and no test
runs it, so the file is at 80% functions and listed in `tools/coverage-gate/baseline.json:1596-1606`.

## Write-set

- `src/xtext/nodemodel/impl/InternalNodeModelUtils.ts`
- `src/xtext/nodemodel/impl/InternalNodeModelUtils.test.ts`
- `tools/coverage-gate/baseline.json` (remove one entry)
- this mission's `decision-journal.md`

## Read-set

- [decisions.md](../decisions.md) D1-D4
- `src/java/lang/AssertionError.ts` (the shim), `src/java/lang/Exception.ts`
- `src/alg/layered/p5edges/splines/SplinesMath.ts:80-87` and `SplinesMath.test.ts:124-133` (the precedent)
- `tools/coverage-gate/check.ts:1-20` (the ratchet rules)
- The Java: unzip `org/eclipse/xtext/nodemodel/impl/InternalNodeModelUtils.java` from
  `~/.m2/repository/p2/osgi/bundle/org.eclipse.xtext.source/2.36.0.v20240825-0714/*.jar` into `$TMPDIR` (stop 3 if `:46-48` differ)

## Steps (TDD)

1. Red: add the D3 `describe` to the test file; run `npx vitest run packages/elk-engine/src/xtext/nodemodel` from the root and
   journal that it fails (no error thrown).
2. Green: D1. Import the shim, give the constructor its doc comment (`@see InternalNodeModelUtils.java:46-48`) and the throw,
   and add one sentence to the class comment that the constructor is ported and has no caller. Rerun: all pass.
3. Remove the `InternalNodeModelUtils.ts` entry from `baseline.json` (D4). Keep the JSON's formatting (prettier).
4. Run the T1 gates of the README; journal a `result` row with the test counts.
5. Commit: `git -c commit.gpgsign=false commit -F <file>`, subject
   `fix(xtext): throw the assertionerror in the internalnodemodelutils ctor` (≤ 72 chars), no attribution lines.

## Acceptance criteria

- Given `Reflect.construct(InternalNodeModelUtils, [])`, when it runs, then it throws an error that is
  `instanceof AssertionError`, not `instanceof Exception`, with `message === ''`.
- Given the 11 existing tests of `InternalNodeModelUtils.test.ts`, when the suite runs, then they pass unchanged.
- Given `baseline.json`, when searched for `InternalNodeModelUtils`, then nothing is found, and `git diff` shows only that entry
  removed.
- Given `src/`, when `grep -rn "new InternalNodeModelUtils\|extends InternalNodeModelUtils" packages/elk-engine/src` runs,
  then it is empty (journal it; non-empty fires stop 3).

## Interface contracts

None consumed or produced: the static methods' signatures do not change.

## Observability

N/A. There are no new observable operations.

## Rollback

Reversible: revert the commit.
