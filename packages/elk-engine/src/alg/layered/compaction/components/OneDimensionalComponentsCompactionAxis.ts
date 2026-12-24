// SPDX-License-Identifier: EPL-2.0
import { Direction } from '../../../../core/options/Direction.js';
import { compare as doubleCompare } from '../../../../java/lang/DoubleCompare.js';
import type { CGraph } from '../oned/CGraph.js';
import type { CNode } from '../oned/CNode.js';
import type { OneDimensionalCompactor } from '../oned/OneDimensionalCompactor.js';

/*
 * The per-axis methods of `OneDimensionalComponentsCompaction` (Java `:257-340`: `compactAxis`, both overloads of
 * `compactWithFinitePositions`, `hasRequiredSpacing`), split out for the file-length limit. The fields they read are
 * passed as `AxisContext`; statement order is the Java's.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java
 */

/** The fields of the Java class that the axis methods read. */
export interface AxisContext {
  readonly compactor: OneDimensionalCompactor;
  readonly compactionGraph: CGraph;
  readonly spacing: number;
}

/** The geometry of an axis before its passes (Java locals `positions` and `groupReposition`). */
interface AxisState {
  readonly positions: readonly number[];
  readonly groupReposition: readonly boolean[];
}

/**
 * Compacts toward the origin, then away from it and back with locking enabled. The scanline constrains pairs
 * whose perpendicular projections overlap. Check the real hulls afterwards to catch spacing violations between
 * diagonally adjacent hulls as well. If a pass produces non-finite positions or the proposed result loses
 * spacing, restore the axis's initial positions and discard its movement. Return in the original coordinate
 * system so the caller can remove this axis's temporary hitboxes and position the next axis's hitboxes.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java
 */
export function compactAxis(context: AxisContext, direction: Direction, hulls: CNode[]): void {
  const { compactor, compactionGraph } = context;
  // Temporary hitboxes were added before this call, so recalculate the constraints.
  compactor.changeDirection(direction).forceConstraintsRecalculation();
  const state: AxisState = {
    positions: compactionGraph.cNodes.map((node) => node.hitbox.x),
    groupReposition: compactionGraph.cGroups.map((group) => group.reposition),
  };

  // Stop before reversing constraints or transposing non-finite hitboxes.
  const valid =
    compactWithFinitePositions(context) &&
    compactInDirectionWithFinitePositions(context, direction.opposite()) &&
    compactInDirectionWithFinitePositions(context, direction) &&
    hasRequiredSpacing(hulls, context.spacing);
  if (!valid) {
    restoreAxis(context, direction, state);
  }

  // Temporary hitboxes for the next axis are in the original coordinate system.
  compactor.changeDirection(Direction.LEFT);
}

/** The `if (!valid)` block of `compactAxis` (Java `:283-303`). @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java */
function restoreAxis(context: AxisContext, direction: Direction, state: AxisState): void {
  const { compactor, compactionGraph } = context;
  const nodes = compactionGraph.cNodes;
  const { positions, groupReposition } = state;
  if (compactor.direction !== direction) {
    // Undo the reversed pass with finite, mirrored positions before switching back.
    nodes.forEach((node, i) => {
      const hitbox = node.hitbox;
      hitbox.x = -positions[i]! - hitbox.width;
    });
    compactor.changeDirection(direction);
  }
  nodes.forEach((node, i) => {
    node.hitbox.x = positions[i]!;
  });
  compactionGraph.cGroups.forEach((group, i) => {
    group.reposition = groupReposition[i]!;
    // The caller shifts omitted external extensions and placeholders using these deltas.
    group.delta = 0;
    group.deltaNormalized = 0;
  });
  compactor.calculateGroupOffsets().forceConstraintsRecalculation();
}

/**
 * Java's overload `compactWithFinitePositions(Direction)`; TypeScript cannot overload by type.
 *
 * @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java
 */
function compactInDirectionWithFinitePositions(context: AxisContext, direction: Direction): boolean {
  context.compactor.changeDirection(direction).applyLockingStrategy();
  return compactWithFinitePositions(context);
}

/** @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java */
function compactWithFinitePositions({ compactor, compactionGraph }: AxisContext): boolean {
  compactor.compact();
  return compactionGraph.cNodes.every(
    (node) => Number.isFinite(node.hitbox.x) && Number.isFinite(node.hitbox.getMaxX()),
  );
}

/** @see org.eclipse.elk.alg.layered/src/org/eclipse/elk/alg/layered/compaction/components/OneDimensionalComponentsCompaction.java */
function hasRequiredSpacing(hulls: CNode[], spacing: number): boolean {
  hulls.sort((n1, n2) => doubleCompare(n1.hitbox.x, n2.hitbox.x));
  for (let i = 0; i < hulls.length; i++) {
    const left = hulls[i]!;
    const a = left.hitbox;
    const requiredRightX = a.getMaxX() + spacing;
    for (let j = i + 1; j < hulls.length; j++) {
      const right = hulls[j]!;
      const b = right.hitbox;
      if (b.x >= requiredRightX) {
        break;
      }
      if (left.cGroup !== right.cGroup && b.y < a.getMaxY() + spacing && a.y < b.getMaxY() + spacing) {
        return false;
      }
    }
  }
  return true;
}
