// SPDX-License-Identifier: EPL-2.0
import { describe, expect, it } from 'vitest';
import { Cut } from './BreakingPointInserterCut.js';

describe('Cut (int32 wrap)', () => {
  // BreakingPointInserter.java:492: `index += offset` is an `int` compound assignment (JLS 15.26.2)
  it('wraps index to the low 32 bits when the offset passes Integer.MAX_VALUE', () => {
    const cut = new Cut(2147483647);

    cut.offset(1);

    // 2147483647 + 1 wraps to -2147483648 (JLS 15.18.2)
    expect(cut.index).toBe(-2147483648);
  });

  // BreakingPointInserter.java:485: `int offset = newIndex - index` is an `int` subtraction (JLS 15.18.2)
  it('wraps newIndex - index to the low 32 bits when the difference passes Integer.MAX_VALUE', () => {
    const assigned = new Cut(-2147483648);
    assigned.newIndex = 1;
    assigned.assigned = true;
    const previous = new Cut(0);
    previous.suc = assigned;
    assigned.prev = previous;

    assigned.offset();

    // 1 - (-2147483648) = 2147483649 wraps to -2147483647; that offset moves `previous` from 0 to -2147483647
    expect(previous.index).toBe(-2147483647);
    // -2147483648 + (-2147483647) = -4294967295 wraps to 1: the assigned cut lands on its newIndex
    expect(assigned.index).toBe(1);
  });
});
