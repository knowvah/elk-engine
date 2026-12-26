// SPDX-License-Identifier: EPL-2.0
// LabelManagementProcessor.doManageLabels with a label manager that changes the height as well as the width (#194). The
// recorder's `shrink-width` manager keeps the height, so no row shows whether the new height is taken over
// (LabelManagementProcessor.java:236-244). The expected sizes are the manager's, turned by 90 degrees in a vertical layout.
// Also the three guards no layout runs into: no label (:225), a label without an origin (:231), no manager (:84).
import { describe, expect, it } from 'vitest';
import { addLayer, addNode } from '../../../../test/helpers/lgraph-builders.js';
import { KVector } from '../../../core/math/KVector.js';
import type { ILabelManager } from '../../../core/labels/ILabelManager.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { LGraph } from '../graph/LGraph.js';
import { LLabel } from '../graph/LLabel.js';
import { InternalProperties } from '../options/InternalProperties.js';
import { LabelManagementProcessor } from './LabelManagementProcessor.js';

const MANAGED = { width: 7, height: 9 };
const MANAGER: ILabelManager = { manageLabelSize: () => new KVector(MANAGED.width, MANAGED.height) };

function managedSize(verticalLayout: boolean): { label: number[]; space: number[] } {
  const label = new LLabel('l');
  label.getSize().x = 40;
  label.getSize().y = 20;
  label.setProperty(InternalProperties.ORIGIN, ElkGraphUtil.createLabel(null));
  const space = LabelManagementProcessor.doManageLabels(MANAGER, [label], 30, 2, verticalLayout);
  return { label: [label.getSize().x, label.getSize().y], space: [space.x, space.y] };
}

describe('LabelManagementProcessor.doManageLabels, both dimensions of the new size', () => {
  it('takes them as they are in a horizontal layout', () => {
    expect(managedSize(false)).toEqual({
      label: [MANAGED.width, MANAGED.height],
      space: [MANAGED.width, MANAGED.height],
    });
  });

  it('turns them by 90 degrees in a vertical layout', () => {
    expect(managedSize(true)).toEqual({
      label: [MANAGED.height, MANAGED.width],
      space: [MANAGED.height, MANAGED.width],
    });
  });
});

describe('LabelManagementProcessor, the guards', () => {
  it.each([true, false])('asks for no space, not a negative one, without labels (vertical: %s)', (verticalLayout) => {
    const space = LabelManagementProcessor.doManageLabels(MANAGER, [], 30, 2, verticalLayout);
    expect([space.x, space.y]).toEqual([0, 0]);
  });

  it('does not ask the manager about a label without an origin', () => {
    const label = new LLabel('l');
    label.getSize().x = 40;
    label.getSize().y = 20;
    const space = LabelManagementProcessor.doManageLabels(MANAGER, [label], 30, 2, false);
    expect([label.getSize().x, label.getSize().y, space.x, space.y]).toEqual([40, 20, 40, 20]);
  });

  it('leaves the labels of a graph without a label manager alone', () => {
    const graph = new LGraph();
    const node = addNode(graph);
    const label = new LLabel('l');
    label.getSize().x = 400;
    label.setProperty(InternalProperties.ORIGIN, ElkGraphUtil.createLabel(null));
    node.getLabels().push(label);
    node.setLayer(addLayer(graph));
    graph.getLayerlessNodes().length = 0;
    new LabelManagementProcessor(false).process(graph, new BasicProgressMonitor());
    expect(label.getSize().x).toBe(400);
  });
});
