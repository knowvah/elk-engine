// SPDX-License-Identifier: EPL-2.0
// Wrap proof of the weight sums of HyperEdgeCycleDetector.initialize (HyperEdgeCycleDetector.java:104-126): the Java
// sums are `IntStream.sum()`, an `int` addition that wraps to the low 32 bits (JLS 15.18.2). The cycles the detector
// finds on real graphs are proven by the OrthogonalEdgeRouter rows.
import { describe, expect, it } from 'vitest';
import { Random } from '../../../../java/util/Random.js';
import { HyperEdgeCycleDetector } from './HyperEdgeCycleDetector.js';
import { HyperEdgeSegment } from './HyperEdgeSegment.js';
import { HyperEdgeSegmentDependency } from './HyperEdgeSegmentDependency.js';

const TWO_POW_30 = 1073741824;
const SEED = 1;

describe('HyperEdgeCycleDetector.detectCycles', () => {
  it('wraps the dependency weight sums to the low 32 bits when they pass Integer.MAX_VALUE', () => {
    const a = new HyperEdgeSegment(null);
    const b = new HyperEdgeSegment(null);
    const dependencies = [0, 1, 2, 3].map(() => HyperEdgeSegmentDependency.createAndAddRegular(a, b, TWO_POW_30));
    const result = HyperEdgeCycleDetector.detectCycles([a, b], false, new Random(SEED));
    // 4 * 2^30 = 4294967296 wraps to 0 (JLS 15.18.2), so a's out weight and b's in weight are both 0 and both segments
    // start as sinks: a (listed first) gets mark 1 and b mark 0, and the shift by segments.size() + 1 = 3 gives 4 and 3.
    // Unwrapped, a would be a source (mark 3) and b the only sink (mark 1 + 3 = 4).
    expect([a.mark, b.mark]).toEqual([4, 3]);
    // every dependency a -> b now points left (4 > 3), so all four are reported
    expect(result).toEqual(dependencies);
    // a is processed first and takes each dependency's weight off b's in weight (HyperEdgeCycleDetector.java:244):
    // 0 - 2^30 = -1073741824, then -2147483648, then -3221225472 wraps to 1073741824, then 0 (JLS 15.18.2)
    expect(b.getInWeight()).toBe(0);
  });
});
