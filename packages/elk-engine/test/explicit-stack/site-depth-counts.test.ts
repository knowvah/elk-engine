// SPDX-License-Identifier: EPL-2.0
// The depth each explicit-stack site of issue #166 passes to `checkStackDepth` (mission tree-option-recursions, code
// review; D7): on a path of PATH_NODES nodes, the deepest count each site reaches is pinned against the activations the
// recursive Java holds there, read from the Java source. `StackDepth.test.ts` pins the limit itself (MAX_STACK_DEPTH
// passes, one more throws), so the two together fix the depth at which each site throws: the Java's, or one activation
// later where a site counts one fewer (the leaf that pushes no frame, the empty level a tail-call loop ends at instead).
// The wrapper passes every call through to the real check; a call is credited to the nearest site frame on its stack.
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { graphOf } from '../helpers/mrtree-processor-replay.js';
import { TreeUtil } from '../../src/alg/mrtree/TreeUtil.js';
import { BasicProgressMonitor } from '../../src/core/util/BasicProgressMonitor.js';
import type { IElkProgressMonitor } from '../../src/core/util/IElkProgressMonitor.js';
import { layout } from '../../src/layout.js';

/** The sites, as V8 names their frames (`at Class.method `); the placements check in their entry helpers. */
type Site =
  | 'RadialUtil.getNumberOfLeaves'
  | 'PolarCoordinateSorter.setIDForNodes'
  | 'RadialCompaction.contract'
  | 'AnnulusWedgeCompaction.contractWedge'
  | 'NodeOrderer.orderLevelFanDescendants'
  | 'NodeOrderer.orderLevelConstraint'
  | 'BasicProgressMonitor.internalWorked'
  | 'RelativeXPlacer.enterBentlinePlacement'
  | 'RelativeXPlacer.enterStraightlinePlacement'
  | 'BendEdgeRouter.routeEdges'
  | 'TreeUtil.getLeftMost';

/** The deepest count per site since the last clear, filled by the wrapper of `checkStackDepth`. */
const deepest = vi.hoisted(() => new Map<string, number>());

vi.mock('../../src/java/lang/StackDepth.js', async (importOriginal) => {
  const original = await importOriginal<typeof import('../../src/java/lang/StackDepth.js')>();
  const frameOf = (line: string): string | undefined => /^\s*at (\S+) /.exec(line)?.[1];
  return {
    ...original,
    checkStackDepth: (depth: number): void => {
      // the first frame below the wrapper and the shim is the converted site's own
      const site = (new Error().stack ?? '')
        .split('\n')
        .map(frameOf)
        .find((frame) => frame !== undefined && frame.includes('.') && !frame.startsWith('Object.'));
      if (site !== undefined) {
        deepest.set(site, Math.max(deepest.get(site) ?? 0, depth));
      }
      original.checkStackDepth(depth);
    },
  };
});

const PATH_NODES = 12;

/** A path n0 → … → n(PATH_NODES - 1) of 10 × 10 nodes, in ELK JSON, laid out by `algorithm` with `options`. */
async function layoutPath(algorithm: string, options: Record<string, string>): Promise<void> {
  const children = Array.from({ length: PATH_NODES }, (_, i) => ({ id: `n${String(i)}`, width: 10, height: 10 }));
  const edges = children
    .slice(1)
    .map((child, i) => ({ id: `e${String(i)}`, sources: [`n${String(i)}`], targets: [child.id] }));
  await layout({
    id: 'root',
    layoutOptions: { 'org.eclipse.elk.algorithm': `org.eclipse.elk.${algorithm}`, ...options },
    children,
    edges,
  });
}

/**
 * Per configuration: the site, the activations the Java recursion holds at the path's deepest point (from the Java
 * source), and the count the site passes there.
 */
const CASES: readonly (readonly [string, Record<string, string>, Site, number, number])[] = [
  // RadialUtil.java:128-139: one activation per node, the leaf's included
  ['radial', { 'org.eclipse.elk.radial.wedgeCriteria': 'LEAF_NUMBER' }, 'RadialUtil.getNumberOfLeaves', 12, 12],
  // PolarCoordinateSorter.java:68-91: one activation per successor list, the leaf's empty list included
  ['radial', { 'org.eclipse.elk.radial.sorter': 'POLAR_COORDINATE' }, 'PolarCoordinateSorter.setIDForNodes', 12, 12],
  // RadialCompaction.java:63-83: levels n1 … n11, then contract([]); the loop ends at the empty level instead
  ['radial', { 'org.eclipse.elk.radial.compactor': 'RADIAL_COMPACTION' }, 'RadialCompaction.contract', 12, 11],
  // AnnulusWedgeCompaction.java:97-120: levels n1 … n11, the recursion only on a non-empty next level
  [
    'radial',
    { 'org.eclipse.elk.radial.compactor': 'WEDGE_COMPACTION' },
    'AnnulusWedgeCompaction.contractWedge',
    11,
    11,
  ],
  // NodeOrderer.java:107-163 and :198-288: one activation per level, the leaf's level included
  ['mrtree', { 'org.eclipse.elk.mrtree.weighting': 'FAN' }, 'NodeOrderer.orderLevelFanDescendants', 12, 12],
  ['mrtree', { 'org.eclipse.elk.mrtree.weighting': 'CONSTRAINT' }, 'NodeOrderer.orderLevelConstraint', 12, 12],
  // RelativeXPlacer.java:295-309 and :156-166: one activation per node; the leaf's pushes no frame
  [
    'vertiflex',
    { 'org.eclipse.elk.vertiflex.layoutStrategy': 'BEND' },
    'RelativeXPlacer.enterBentlinePlacement',
    12,
    11,
  ],
  ['vertiflex', {}, 'RelativeXPlacer.enterStraightlinePlacement', 12, 11],
  // BendEdgeRouter.java:56-79: one activation per node, the leaf's included
  ['vertiflex', { 'org.eclipse.elk.vertiflex.layoutStrategy': 'BEND' }, 'BendEdgeRouter.routeEdges', 12, 12],
];

describe('the depth each explicit-stack site counts (D7, #166)', () => {
  beforeEach(() => {
    deepest.clear();
  });

  it.each(CASES)('%s %o: %s, %i Java activations, counts %i', async (algorithm, options, site, java, counted) => {
    await layoutPath(algorithm, options);
    expect(java - counted).toBeLessThanOrEqual(1);
    expect(deepest.get(site)).toBe(counted);
  });

  it('TreeUtil.getLeftMost counts one per level of a path, as TreeUtil.java:404-447 holds one activation per level', () => {
    const edges = Array.from({ length: PATH_NODES - 1 }, (_, i) => [i, i + 1] as const);
    const { nodes } = graphOf(PATH_NODES, edges);
    expect(TreeUtil.getLeftMost([nodes[0]!], -1)).toBe(nodes[PATH_NODES - 1]);
    expect(deepest.get('TreeUtil.getLeftMost')).toBe(PATH_NODES);
  });

  it('BasicProgressMonitor.internalWorked counts one per monitor of a chain (BasicProgressMonitor.java:253-261)', () => {
    const monitors: IElkProgressMonitor[] = [new BasicProgressMonitor()];
    monitors[0]!.begin('root', 1);
    for (let i = 1; i < PATH_NODES; i++) {
      const monitor = monitors[i - 1]!.subTask(1)!;
      monitor.begin('level', 1);
      monitors.push(monitor);
    }
    monitors[PATH_NODES - 1]!.done();
    expect(deepest.get('BasicProgressMonitor.internalWorked')).toBe(PATH_NODES);
  });
});
