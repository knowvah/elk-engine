// SPDX-License-Identifier: EPL-2.0
import { l2i, roundToLong } from '../../../../java/lang/JavaMath.js';
import type { LGraph } from '../../graph/LGraph.js';
import type { GraphStats } from './GraphStats.js';
import type { ICutIndexCalculator } from './ICutIndexCalculator.js';

/**
 * Calculates cut indexes based on a desired aspect ratio. Given a layering and estimations on the width and height of
 * each layer, first the number of desired 'chunks' is calculated, which is then used to select equidistant cut indexes.
 *
 * `(int) Math.round(x)` is the `long` to `int` narrowing (`l2i` of the saturating `roundToLong`), as the translation
 * rules prescribe.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/intermediate/wrapping/ARDCutIndexHeuristic.java
 */
export class ARDCutIndexHeuristic implements ICutIndexCalculator {
  getCutIndexes(_graph: LGraph, gs: GraphStats): number[] {
    const rows = ARDCutIndexHeuristic.getChunkCount(gs);

    // the number of cuts is one less than the number of rows
    const cuts: number[] = [];
    const step = gs.longestPath / rows;
    // plain number loop counter: idx < rows <= longestPath (a layer count)
    for (let idx = 1; idx < rows; ++idx) {
      // Compute ARD's ideal evenly spaced cut. The search below moves it to the nearest legal,
      // unused index when this target would split an edge label or violate another cut constraint.
      const desiredCut = l2i(roundToLong(idx * step));
      const cut = ARDCutIndexHeuristic.#nearestLegalCut(gs, cuts, desiredCut);
      if (cut > 0 && cut < gs.longestPath && gs.isCutAllowedForWrapping(cut) && !cuts.includes(cut)) {
        cuts.push(cut);
        // Collections.sort(cuts) on Integers
        cuts.sort((a, b) => a - b);
      }
    }

    return cuts;
  }

  /** The search of the Java loop body: the legal, unused index next to `desiredCut` (`:41-55`). */
  static #nearestLegalCut(gs: GraphStats, cuts: readonly number[], desiredCut: number): number {
    // plain numbers: both walk between 0 and longestPath (a layer count)
    let lower = desiredCut - 1;
    while (lower > 0 && (!gs.isCutAllowedForWrapping(lower) || cuts.includes(lower))) {
      lower--;
    }
    let upper = desiredCut;
    while (upper < gs.longestPath && (!gs.isCutAllowedForWrapping(upper) || cuts.includes(upper))) {
      upper++;
    }
    if (lower === 0) {
      return upper;
    } else if (upper >= gs.longestPath || desiredCut - lower <= upper - desiredCut) {
      return lower;
    }
    return upper;
  }

  /**
   * Given the estimations on width and height in `gs`, the method seeks a number of 'chunks' s.t.
   *
   * ```
   * desiredAr = ((longestPath / chunks) * maxWidth) / (chunks * maxHeight)
   * ```
   *
   * @param gs statistics about the graph.
   * @returns the number of chunks the graph should be split into. The resulting number of cuts should therefore be one
   *   less.
   */
  static getChunkCount(gs: GraphStats): number {
    const rowsd = Math.sqrt(gs.getSumWidth() / (gs.dar * gs.getMaxHeight()));
    let rows = l2i(roundToLong(rowsd));
    rows = Math.min(rows, gs.longestPath);
    return rows;
  }

  guaranteeValid(): boolean {
    return false;
  }
}
