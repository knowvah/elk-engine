// SPDX-License-Identifier: EPL-2.0
/*
 * Port of PortAlignmentDefaultTest: layered's declared default for `org.eclipse.elk.portAlignment.default` must be the
 * alignment that a node without the option is laid out with. Node sizing reads the option through {@link CoreOptions},
 * so a node that does not set it gets the core default.
 *
 *     algorithm: layered
 *     node m {
 *         layout [ size: 100, 80 ]
 *         port e1
 *         port e2
 *     }
 *
 * Layered puts both ports on the west side. Distributed, they are at y 53.33 and 26.67; justified, at y 80 and 0.
 *
 * @see org.eclipse.elk.alg.layered.test/src/org/eclipse/elk/alg/layered/PortAlignmentDefaultTest.java
 */
import { beforeAll, describe, expect, it } from 'vitest';
import { assertEqualsWithin } from '../../../test/helpers/junit-delta.js';
import { registerLayered } from '../../../test/helpers/layered-framework-replay.js';
import { RecursiveGraphLayoutEngine } from '../../core/RecursiveGraphLayoutEngine.js';
import { LayoutMetaDataService } from '../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../core/options/CoreOptions.js';
import { PortAlignment } from '../../core/options/PortAlignment.js';
import { NullElkProgressMonitor } from '../../core/util/NullElkProgressMonitor.js';
import { ElkGraphUtil } from '../../graph/util/ElkGraphUtil.js';
import { LayeredOptions } from './options/LayeredOptions.js';

const TOLERANCE = 0.01;
const DISTRIBUTED_Y = [160.0 / 3, 80.0 / 3] as const;

function declaredDefault(): PortAlignment {
  return LayoutMetaDataService.getInstance()
    .getAlgorithmData(LayeredOptions.ALGORITHM_ID)!
    .getDefaultValue(CoreOptions.PORT_ALIGNMENT_DEFAULT) as PortAlignment;
}

/** Lays out node `m`, with the given port alignment or without the option, and returns its ports' y. */
function portYs(alignment: PortAlignment | null): [number, number] {
  const graph = ElkGraphUtil.createGraph();
  graph.setProperty(CoreOptions.ALGORITHM, LayeredOptions.ALGORITHM_ID);
  const m = ElkGraphUtil.createNode(graph);
  m.setDimensions(100, 80);
  if (alignment !== null) {
    m.setProperty(CoreOptions.PORT_ALIGNMENT_DEFAULT, alignment);
  }
  ElkGraphUtil.createPort(m);
  ElkGraphUtil.createPort(m);

  new RecursiveGraphLayoutEngine().layout(graph, new NullElkProgressMonitor());

  return [m.getPorts().get(0).getY(), m.getPorts().get(1).getY()];
}

describe('PortAlignmentDefaultTest', () => {
  beforeAll(() => {
    registerLayered();
  });

  /** The default that layered declares, in its options class and in the registry, is the core default. */
  it('testDeclaredDefaultIsCoreDefault', () => {
    const coreDefault = CoreOptions.PORT_ALIGNMENT_DEFAULT.getDefault();

    expect(coreDefault).toBe(PortAlignment.DISTRIBUTED);
    expect(LayeredOptions.PORT_ALIGNMENT_DEFAULT.getDefault()).toBe(coreDefault);
    expect(declaredDefault()).toBe(coreDefault);
  });

  /** A node without the option lays out like a node set to layered's declared default. */
  it('testUnsetLaysOutAsDeclaredDefault', () => {
    const unset = portYs(null);

    assertEqualsWithin('', DISTRIBUTED_Y[0], unset[0], TOLERANCE);
    assertEqualsWithin('', DISTRIBUTED_Y[1], unset[1], TOLERANCE);

    const declared = portYs(declaredDefault());

    assertEqualsWithin('', unset[0], declared[0], TOLERANCE);
    assertEqualsWithin('', unset[1], declared[1], TOLERANCE);
  });
});
