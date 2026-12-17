// SPDX-License-Identifier: EPL-2.0
// Unit tests of GraphvizLayoutProvider (GraphvizLayoutProvider.java:77-153, 167-220, 233-293 at the pin), the absence
// of Graphviz from the default registry (#177 ruling 3, D4) and its registration with a runner (#177 rulings 1-2).
// Expected values come from the Java source and from test/golden/refs/java/graphviz-layouter.json.
import { readFileSync } from 'node:fs';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { layout } from '../../../layout.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { UnsupportedConfigurationException } from '../../../core/UnsupportedConfigurationException.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { ElkGraphText } from '../../../graph/text/ElkGraphText.js';
import { ElkGraphUtil } from '../../../graph/util/ElkGraphUtil.js';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException.js';
import { IllegalStateException } from '../../../java/lang/IllegalStateException.js';
import type { GraphvizModel } from '../dot/dot/GraphvizModel.js';
import { GraphvizDot } from '../dot/GraphvizDot.js';
import { Command } from '../dot/transform/Command.js';
import { DotExporter } from '../dot/transform/DotExporter.js';
import { DotTransformationData } from '../dot/transform/DotTransformationData.js';
import { CircoOptions } from './CircoOptions.js';
import { DotOptions } from './DotOptions.js';
import { FdpOptions } from './FdpOptions.js';
import { GraphvizException } from './GraphvizException.js';
import { GraphvizLayoutProvider } from './GraphvizLayoutProvider.js';
import { GraphvizMetaDataProvider } from './GraphvizMetaDataProvider.js';
import type { GraphvizRunner } from './GraphvizRunner.js';
import { LayoutDotExporter } from './LayoutDotExporter.js';
import { NeatoOptions } from './NeatoOptions.js';
import { TwopiOptions } from './TwopiOptions.js';

const VECTORS_URL = new URL('../../../../tools/vectors/', import.meta.url);
const REF_URL = new URL('../../../../test/golden/refs/java/graphviz-layouter.json', import.meta.url);
/** The JVM's absolute tolerance of the conformance bar (AD-4). */
const TOLERANCE = 1e-6;
const FLAT_BASIC = 'dot-export-scenarios/flat-basic.elkt';
/** The real-Graphviz answer of the recorder for flat-basic under the given layouter profile. */
const fixture = (command: string): string => `graphviz-layouter-output/flat-basic.layouter-${command}.dot`;

const NOT_INITIALIZED = 'The Graphviz layout provider is not initialized.';
const INVALID_COMMAND = 'Invalid Graphviz command.';
const NO_ENUM_CONSTANT = 'No enum constant org.eclipse.elk.alg.graphviz.dot.transform.Command.BOGUS';
const NO_OUTPUT =
  'No output from the Graphviz process. Try increasing the timeout value in the Eclipse Diagram Layout preferences.';
const SERIALIZE_TASK = 'Serialize model';
const PARSE_TASK = 'Parse output';
const GRAPHVIZ_ID_PREFIX = 'org.eclipse.elk.graphviz.';
const DOT_ID = 'org.eclipse.elk.graphviz.dot';

function vectorText(path: string): string {
  return readFileSync(new URL(path, VECTORS_URL), 'utf8');
}

function flatBasic(): ElkNode {
  const result = ElkGraphText.load(vectorText(FLAT_BASIC));
  if (result.root === null) throw new Error('flat-basic does not load');
  return result.root;
}

/** A runner that records its calls and answers with `answer`. */
function recording(answer: (dot: string, command: string) => string): {
  runner: GraphvizRunner;
  calls: { dot: string; command: string }[];
} {
  const calls: { dot: string; command: string }[] = [];
  return {
    calls,
    runner: (dot, command) => {
      calls.push({ dot, command });
      return answer(dot, command);
    },
  };
}

const NEVER: GraphvizRunner = () => {
  throw new Error('the runner must not be called');
};

/** The names and states of a monitor's sub-tasks, in order. */
function subTasks(monitor: BasicProgressMonitor): { name: string; running: boolean }[] {
  return monitor.getSubMonitors().map((m) => ({ name: m.getTaskName(), running: m.isRunning() }));
}

/** The layout of node `a` in the JVM row layout/flat-basic/layouter-<command> of the layouter ref. */
function jvmNodeA(command: string): { x: number; y: number } {
  const ref: unknown = JSON.parse(readFileSync(REF_URL, 'utf8'));
  const rows = (
    ref as { rows: { id: string; result: { children?: { identifier: string; x: number; y: number }[] } }[] }
  ).rows;
  const row = rows.find((r) => r.id === `layout/flat-basic/layouter-${command}`);
  const a = row?.result.children?.find((c) => c.identifier === 'a');
  if (a === undefined) throw new Error(`no node a in the ref row of ${command}`);
  return { x: a.x, y: a.y };
}

/** What `run` throws, or a failure when it returns. */
function thrownBy(run: () => void): unknown {
  try {
    run();
  } catch (error) {
    return error;
  }
  throw new Error('expected a throw');
}

function initialized(runner: GraphvizRunner, parameter = 'DOT'): GraphvizLayoutProvider {
  const provider = new GraphvizLayoutProvider(runner);
  provider.initialize(parameter);
  return provider;
}

describe('GraphvizLayoutProvider', () => {
  beforeEach(() => {
    LayoutMetaDataService.unload();
    LayoutMetaDataService.getInstance();
  });

  afterEach(() => {
    LayoutMetaDataService.unload();
    vi.restoreAllMocks();
  });

  it('throws IllegalStateException from an uninitialized layout, before the monitor begins', () => {
    const provider = new GraphvizLayoutProvider(NEVER);
    const monitor = new BasicProgressMonitor();
    expect(() => provider.layout(flatBasic(), monitor)).toThrow(IllegalStateException);
    expect(() => provider.layout(flatBasic(), monitor)).toThrow(NOT_INITIALIZED);
    expect(monitor.getTaskName()).toBeNull();
    expect(monitor.getSubMonitors()).toEqual([]);
  });

  it('keeps INVALID when initialize("INVALID") fails in the GraphvizTool constructor', () => {
    const provider = new GraphvizLayoutProvider(NEVER);
    expect(() => provider.initialize('INVALID')).toThrow(IllegalArgumentException);
    expect(() => provider.initialize('INVALID')).toThrow(INVALID_COMMAND);
    expect(() => provider.layout(flatBasic(), new BasicProgressMonitor())).toThrow(NOT_INITIALIZED);
  });

  it('keeps the old command when Command.valueOf rejects the parameter', () => {
    const provider = new GraphvizLayoutProvider(NEVER);
    expect(() => provider.initialize('BOGUS')).toThrow(IllegalArgumentException);
    expect(() => provider.initialize('BOGUS')).toThrow(NO_ENUM_CONSTANT);
    expect(() => provider.layout(flatBasic(), new BasicProgressMonitor())).toThrow(NOT_INITIALIZED);
  });

  it('is uninitialized again after initialize("INVALID") follows initialize("DOT")', () => {
    const provider = initialized(NEVER);
    expect(() => provider.initialize('INVALID')).toThrow(INVALID_COMMAND);
    expect(() => provider.layout(flatBasic(), new BasicProgressMonitor())).toThrow(NOT_INITIALIZED);
  });

  it('returns early on an empty graph: one task, done, no sub-task, no runner call', () => {
    const graph = ElkGraphUtil.createGraph();
    const monitor = new BasicProgressMonitor();
    initialized(NEVER).layout(graph, monitor);
    expect(monitor.getTaskName()).toBe('Graphviz layout (dot)');
    expect(monitor.isRunning()).toBe(false);
    expect(monitor.getSubMonitors()).toEqual([]);
  });

  it('serializes, runs and parses under the two sub-tasks of "Graphviz layout (<command>)"', () => {
    const { runner, calls } = recording(() => vectorText(fixture('neato')));
    const monitor = new BasicProgressMonitor();
    const graph = flatBasic();
    initialized(runner, 'NEATO').layout(graph, monitor);
    expect(monitor.getTaskName()).toBe('Graphviz layout (neato)');
    expect(monitor.isRunning()).toBe(false);
    expect(subTasks(monitor)).toEqual([
      { name: SERIALIZE_TASK, running: false },
      { name: PARSE_TASK, running: false },
    ]);
    expect(calls.map((c) => c.command)).toEqual(['neato']);
  });

  it('sends GraphvizDot.serialize of the LayoutDotExporter model plus one newline', () => {
    const { runner, calls } = recording(() => vectorText(fixture('dot')));
    initialized(runner).layout(flatBasic(), new BasicProgressMonitor());
    const data = new DotTransformationData<ElkNode, GraphvizModel>();
    data.setSourceGraph(flatBasic());
    data.setProperty(DotExporter.COMMAND, Command.DOT);
    new LayoutDotExporter().transform(data);
    const model = data.getTargetGraphs()[0];
    if (model === undefined) throw new Error('the exporter made no model');
    expect(calls.map((c) => c.dot)).toEqual([`${GraphvizDot.serialize(model)}\n`]);
  });

  it('wraps a runner throw in "Graphviz error: " inside the parse sub-task; finally still ends the task', () => {
    const monitor = new BasicProgressMonitor();
    const provider = initialized(() => {
      throw new Error('boom');
    });
    let thrown: unknown;
    try {
      provider.layout(flatBasic(), monitor);
    } catch (error) {
      thrown = error;
    }
    expect(thrown).toBeInstanceOf(GraphvizException);
    if (!(thrown instanceof GraphvizException)) return;
    expect(thrown.message).toBe('Graphviz error: boom');
    expect(monitor.isRunning()).toBe(false);
    expect(subTasks(monitor)).toEqual([
      { name: SERIALIZE_TASK, running: false },
      { name: PARSE_TASK, running: true },
    ]);
  });

  it('throws "No output…" for an empty answer, the parse sub-task left running', () => {
    const monitor = new BasicProgressMonitor();
    expect(() => initialized(() => '').layout(flatBasic(), monitor)).toThrow(NO_OUTPUT);
    expect(() => initialized(() => '').layout(flatBasic(), new BasicProgressMonitor())).toThrow(GraphvizException);
    expect(monitor.isRunning()).toBe(false);
    expect(subTasks(monitor)).toEqual([
      { name: SERIALIZE_TASK, running: false },
      { name: PARSE_TASK, running: true },
    ]);
  });

  // The graph-less arm of the "No output" check (GraphvizLayoutProvider.java:285-288): the answer parses, to no graph.
  it('throws "No output…" with no cause for an answer that parses to no graph', () => {
    const answer = vectorText('graphviz-layouter-output/hand-written/no-graph.dot');
    expect(GraphvizDot.load(answer).errors).toEqual([]);
    const thrown = thrownBy(() => initialized(() => answer).layout(flatBasic(), new BasicProgressMonitor()));
    if (!(thrown instanceof GraphvizException)) throw new Error('not a GraphvizException');
    expect(thrown.message).toBe(NO_OUTPUT);
    expect('cause' in thrown).toBe(false);
  });

  // Port-local (code review of the graphviz-layouter mission): the runner throw read as an empty error stream.
  it('gives "No output…" the cause of a runner throw with an empty message', () => {
    const swallowed = new Error('');
    const provider = initialized(() => {
      throw swallowed;
    });
    const thrown = thrownBy(() => provider.layout(flatBasic(), new BasicProgressMonitor()));
    if (!(thrown instanceof GraphvizException)) throw new Error('not a GraphvizException');
    expect(thrown.message).toBe(NO_OUTPUT);
    expect(thrown.cause).toBe(swallowed);
  });

  // GraphvizLayoutProvider.java:136, 192-219: only an IOException of resource.save is wrapped; any other throw leaves
  // writeDotGraph through its finally (the sub-task done) and the layout before its try (the task left running).
  it('passes a serializer throw on unchanged: no runner call, the serialize sub-task done, the task running', () => {
    const failure = new IllegalStateException('cannot serialize');
    vi.spyOn(GraphvizDot, 'serialize').mockImplementation(() => {
      throw failure;
    });
    const { runner, calls } = recording(() => '');
    const monitor = new BasicProgressMonitor();
    expect(thrownBy(() => initialized(runner).layout(flatBasic(), monitor))).toBe(failure);
    expect(calls).toEqual([]);
    expect(monitor.isRunning()).toBe(true);
    expect(subTasks(monitor)).toEqual([{ name: SERIALIZE_TASK, running: false }]);
  });

  it('runs the command of the latest initialize on the same provider', () => {
    const { runner, calls } = recording((_dot, command) => vectorText(fixture(command)));
    const provider = initialized(runner, 'DOT');
    provider.layout(flatBasic(), new BasicProgressMonitor());
    provider.initialize('NEATO');
    provider.layout(flatBasic(), new BasicProgressMonitor());
    expect(calls.map((c) => c.command)).toEqual(['dot', 'neato']);
  });

  it('lists every parse error as a new line of "line: message" after "Errors in Graphviz output:"', () => {
    const answer = 'digraph {\n}\n}\n';
    const { errors } = GraphvizDot.load(answer);
    expect(errors.length).toBeGreaterThan(0);
    const lines = errors.map((e) => '\n' + String(e.line) + ': ' + e.message);
    const expected = 'Errors in Graphviz output:' + lines.join('');
    expect(() => initialized(() => answer).layout(flatBasic(), new BasicProgressMonitor())).toThrow(
      new GraphvizException(expected),
    );
  });

  it('disposes without calling the runner (cleanup(Cleanup.STOP) has no process to stop)', () => {
    const { runner, calls } = recording(() => '');
    const provider = initialized(runner);
    provider.dispose();
    expect(calls).toEqual([]);
  });

  // GraphvizLayoutProvider.java:121: the next layout's graphvizTool.initialize() starts a new process after
  // cleanup(Cleanup.STOP), so a disposed provider still lays out.
  it('still lays out after dispose', () => {
    const { runner, calls } = recording(() => vectorText(fixture('dot')));
    const provider = initialized(runner);
    provider.dispose();
    const graph = flatBasic();
    provider.layout(graph, new BasicProgressMonitor());
    expect(calls.map((c) => c.command)).toEqual(['dot']);
    const a = graph.getChildren().get(0);
    expect(Math.abs(a.getX() - jvmNodeA('dot').x)).toBeLessThanOrEqual(TOLERANCE);
  });
});

/** The ids of the registered Graphviz algorithms. */
function graphvizIds(): string[] {
  return LayoutMetaDataService.getInstance()
    .getAlgorithmData()
    .map((a) => a.getId())
    .filter((id) => id.startsWith(GRAPHVIZ_ID_PREFIX));
}

/** A one-node ELK JSON graph asking for Graphviz Dot. */
const DOT_GRAPH = {
  id: 'root',
  layoutOptions: { 'elk.algorithm': DOT_ID },
  children: [{ id: 'a', width: 10, height: 10 }],
};

/** The five algorithms in .melk order, with the -K value of their GraphvizLayoutProvider. */
const ALGORITHMS = [
  { id: DotOptions.ALGORITHM_ID, command: 'dot' },
  { id: NeatoOptions.ALGORITHM_ID, command: 'neato' },
  { id: FdpOptions.ALGORITHM_ID, command: 'fdp' },
  { id: TwopiOptions.ALGORITHM_ID, command: 'twopi' },
  { id: CircoOptions.ALGORITHM_ID, command: 'circo' },
];

describe('Graphviz absent from the default registry (#177 ruling 3)', () => {
  beforeEach(() => {
    LayoutMetaDataService.unload();
  });

  afterEach(() => {
    LayoutMetaDataService.unload();
  });

  it('has no org.eclipse.elk.graphviz.* algorithm in getInstance()', () => {
    expect(graphvizIds()).toEqual([]);
  });

  it('rejects layout(json) for org.eclipse.elk.graphviz.dot with the resolver message', async () => {
    const rejection = layout(DOT_GRAPH);
    await expect(rejection).rejects.toThrow(UnsupportedConfigurationException);
    await expect(rejection).rejects.toThrow(`Layout algorithm '${DOT_ID}' not found for Root Node root`);
    expect(graphvizIds()).toEqual([]);
  });
});

describe('Graphviz registered with a runner (#177 rulings 1-2)', () => {
  beforeEach(() => {
    LayoutMetaDataService.unload();
  });

  afterEach(() => {
    LayoutMetaDataService.unload();
  });

  it('resolves all five ids', () => {
    const service = LayoutMetaDataService.getInstance();
    service.registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(NEVER));
    expect(ALGORITHMS.map((a) => service.getAlgorithmData(a.id)?.getId())).toEqual(ALGORITHMS.map((a) => a.id));
  });

  it.each(ALGORITHMS)('lays flat-basic out with $id through the engine, one runner call with $command', (a) => {
    const { runner, calls } = recording(() => vectorText(fixture(a.command)));
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
    const graph = flatBasic();
    graph.setProperty(CoreOptions.ALGORITHM, a.id);
    new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
    expect(calls.map((c) => c.command)).toEqual([a.command]);
    const node = graph.getChildren().get(0);
    const jvm = jvmNodeA(a.command);
    expect(node.getIdentifier()).toBe('a');
    expect(Math.abs(node.getX() - jvm.x)).toBeLessThanOrEqual(TOLERANCE);
    expect(Math.abs(node.getY() - jvm.y)).toBeLessThanOrEqual(TOLERANCE);
  });
});
