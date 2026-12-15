// SPDX-License-Identifier: EPL-2.0
// The shared depth-check assertion (mission tree-option-recursions, code review): it accepts the check's own
// `RangeError` and rejects an error of another class or message, or one thrown from elsewhere.
import { describe, expect, it } from 'vitest';
import { checkStackDepth, MAX_STACK_DEPTH, STACK_OVERFLOW_MESSAGE } from '../../src/java/lang/StackDepth.js';
import { expectDepthCheck, thrownBy } from './depth-check.js';

/** A named frame for the stack trace to show. */
function overDepth(): void {
  checkStackDepth(MAX_STACK_DEPTH + 1);
}

describe('thrownBy', () => {
  it('returns what the run throws, and fails when it returns', () => {
    const error = new Error('x');
    expect(
      thrownBy(() => {
        throw error;
      }),
    ).toBe(error);
    expect(() => thrownBy(() => 1)).toThrow('expected a throw');
  });
});

describe('expectDepthCheck', () => {
  it('accepts the check RangeError with the frame on its stack', () => {
    expect(() => expectDepthCheck(thrownBy(overDepth), 'overDepth')).not.toThrow();
  });

  it('rejects another frame, class or message', () => {
    expect(() => expectDepthCheck(thrownBy(overDepth), 'elsewhere')).toThrow();
    expect(() => expectDepthCheck(new Error(STACK_OVERFLOW_MESSAGE), 'depth-check')).toThrow();
    expect(() => expectDepthCheck(new RangeError('Invalid array length'), 'depth-check')).toThrow();
  });
});
