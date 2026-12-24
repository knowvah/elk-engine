// SPDX-License-Identifier: EPL-2.0
/*
 * Port of LGraphAdaptersLabelTest: adapting labels does not require the node to be attached to a graph.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/graph/LGraphAdaptersLabelTest.java
 */
import { describe, expect, it } from 'vitest';
import { LGraphAdapters } from './LGraphAdapters.js';
import { LLabel } from './LLabel.js';
import { LNode } from './LNode.js';

describe('LGraphAdaptersLabelTest', () => {
  it('detachedNodeKeepsItsLabelOrder', () => {
    const node = new LNode(null);
    node.getLabels().push(new LLabel('first'));
    node.getLabels().push(new LLabel('second'));
    const adapter = LGraphAdapters.adapt(node, false);
    const texts: (string | null)[] = [];
    for (const label of adapter.getLabels()) {
      texts.push(label.getText());
    }
    expect(texts).toEqual(['first', 'second']);
  });
});
