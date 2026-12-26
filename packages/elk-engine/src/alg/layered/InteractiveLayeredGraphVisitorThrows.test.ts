// SPDX-License-Identifier: EPL-2.0
// Graphs on which the Java InteractiveLayeredGraphVisitor throws (#194): it inserts a node with a position choice before
// the node it refers to is in the layer, at a negative index. The recorder of `layered-labels.json` does not keep a row
// that throws, so the messages below are copied from a run of the pinned ELK on these four graphs (layout, visitor):
// `IndexOutOfBoundsException` at InteractiveLayeredGraphVisitor.java:647 each time. They are the smallest graphs found
// that tell four mutants of the visitor from the Java (plans/solo-issues/mutants/).
import { beforeAll, describe, expect, it } from 'vitest';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { BasicProgressMonitor } from '../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../graph/ElkNode.js';
import { ElkGraphJson } from '../../graph/json/ElkGraphJson.js';
import { IndexOutOfBoundsException } from '../../java/lang/IndexOutOfBoundsException.js';
import { InteractiveLayeredGraphVisitor } from './InteractiveLayeredGraphVisitor.js';
import { LayeredLayoutProvider } from './LayeredLayoutProvider.js';

const PRED_OF = 'crossingMinimization.inLayerPredOf';
const SUCC_OF = 'crossingMinimization.inLayerSuccOf';
const POSITION = 'crossingMinimization.positionChoiceConstraint';

type Node = readonly [id: string, width: number, height: number, layoutOptions: Readonly<Record<string, string>>];

const CASES: readonly (readonly [message: string, generateIds: boolean, nodes: readonly Node[]])[] = [
  // mutant 421
  [
    'Index: -3, Size: 0',
    true,
    [
      ['n1', 30, 30, { [PRED_OF]: 'n4', [SUCC_OF]: 'n2' }],
      ['n2', 30, 30, {}],
      ['n4', 30, 10, {}],
      ['n7', 30, 30, { [POSITION]: '0', [SUCC_OF]: 'n4' }],
    ],
  ],
  // mutant 452
  [
    'Index: -1, Size: 0',
    false,
    [
      ['n0', 30, 30, {}],
      ['n1', 30, 30, { [POSITION]: '0', [SUCC_OF]: 'n0' }],
    ],
  ],
  // mutant 483
  [
    'Index: -2, Size: 0',
    false,
    [
      ['n1', 20, 30, { [PRED_OF]: 'n3' }],
      ['n2', 5, 30, { [SUCC_OF]: 'n3', [POSITION]: '0' }],
      ['n3', 30, 30, {}],
    ],
  ],
  // mutant 497
  [
    'Index: -1, Size: 0',
    false,
    [
      ['n3', 30, 30, { [PRED_OF]: 'n4' }],
      ['n4', 40, 30, { [POSITION]: '0' }],
    ],
  ],
];

/** The graph after a first layout, as the interactive mode uses the visitor. */
function laidOut(generateIds: boolean, nodes: readonly Node[]): ElkNode {
  const root = ElkGraphJson.forGraph(
    JSON.stringify({
      id: 'root',
      layoutOptions: { algorithm: 'layered', ...(generateIds && { generatePositionAndLayerIds: 'true' }) },
      children: nodes.map(([id, width, height, layoutOptions]) => ({ id, width, height, layoutOptions })),
    }),
  ).toElk();
  new LayeredLayoutProvider().layout(root, new BasicProgressMonitor());
  return root;
}

beforeAll(() => {
  registerLayered();
});

describe('InteractiveLayeredGraphVisitor, position choice against a relative constraint', () => {
  it.each(CASES)('throws "%s" as the Java does (InteractiveLayeredGraphVisitor.java:647)', (message, ids, nodes) => {
    const root = laidOut(ids, nodes);
    let thrown: unknown = null;
    // one call only: it changes the graph before it throws, so a second one can throw something else
    try {
      new InteractiveLayeredGraphVisitor().visit(root);
    } catch (error) {
      thrown = error;
    }
    expect(thrown).toBeInstanceOf(IndexOutOfBoundsException);
    expect((thrown as Error).message).toBe(message);
  });
});
