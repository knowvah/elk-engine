// SPDX-License-Identifier: EPL-2.0
// The one assertion of a depth check (`checkStackDepth`, `src/java/lang/StackDepth.ts`) shared by the explicit-stack tests
// (mission tree-option-recursions, code review): the class and message of V8's stack exhaustion, and a stack trace that
// names the converted site, so an unrelated `RangeError` cannot pass for it. The frame text depends on V8's naming of
// methods in a stack trace (`at Class.method`), the one engine the suite runs on.
import { expect } from 'vitest';
import { STACK_OVERFLOW_MESSAGE } from '../../src/java/lang/StackDepth.js';

/** What `run` throws; fails when it returns. */
export function thrownBy(run: () => unknown): unknown {
  try {
    run();
  } catch (e) {
    return e;
  }
  throw new Error('expected a throw');
}

/** Asserts that `error` is the depth check's `RangeError`, thrown with `frame` (a class or method name) on the stack. */
export function expectDepthCheck(error: unknown, frame: string): void {
  expect(error).toBeInstanceOf(RangeError);
  expect((error as RangeError).message).toBe(STACK_OVERFLOW_MESSAGE);
  expect((error as RangeError).stack).toContain(frame);
}
