// SPDX-License-Identifier: EPL-2.0
// The raised-stack runner (mission tree-option-recursions, code review): an export of this very module runs in the
// worker, completes a recursion that overflows Node's default stack, and sees the `vitest` stub, not vitest.
import { describe, expect, it } from 'vitest';
import { thrownBy } from './depth-check.js';
import { runOnRaisedStack } from './raised-stack.js';

/** Far beyond Node's default stack (about 10,000 frames of this function), well within the raised one. */
const DEEP = 200_000;

/** A plain recursion `n` frames deep that returns `n`. */
export function recurse(n: number): number {
  return n === 0 ? 0 : 1 + recurse(n - 1);
}

/** Calls the stubbed `expect` and reports what it threw. */
export function callExpect(): string {
  try {
    expect(1).toBe(1);
    return 'vitest';
  } catch (e) {
    return (e as Error).message;
  }
}

describe('runOnRaisedStack', () => {
  it('completes a recursion that overflows the default stack', async () => {
    expect(thrownBy(() => recurse(DEEP))).toBeInstanceOf(RangeError);
    expect(await runOnRaisedStack(import.meta.url, 'recurse', [DEEP])).toBe(DEEP);
  });

  it('resolves vitest to a stub whose expect throws', async () => {
    expect(await runOnRaisedStack(import.meta.url, 'callExpect', [])).toBe(
      'vitest is not available on the raised stack',
    );
  });
});
