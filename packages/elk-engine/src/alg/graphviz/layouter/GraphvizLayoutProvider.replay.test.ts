// SPDX-License-Identifier: EPL-2.0
// Replays test/golden/refs/java/graphviz-layouter.json (AD-13, mission graphviz-layouter D6 item 5, D8) through the
// port, set up as tools/vectors/GraphvizLayouterVectors.java records it: the CoreOptions registry plus
// GraphvizMetaDataProvider ("core+graphviz"), a fresh load of the scenario per row, the row's options on the root and
// its edge options on every edge, then either the RecursiveGraphLayoutEngine with the algorithm on the root and on
// every compound node (layout and error rows), or a GraphvizLayoutProvider called directly (provider rows). The runner
// stands in for the recorder's fake `dot`: it answers each call in the mode the row recorded.
import { readFileSync } from 'node:fs';
import { afterAll, beforeAll, describe, expect, it } from 'vitest';
import { compareSource } from '../../../../test/helpers/dot-export-dump.js';
import { canonGraph } from '../../../../test/helpers/elkt-canon.js';
import { RecursiveGraphLayoutEngine } from '../../../core/RecursiveGraphLayoutEngine.js';
import { LayoutMetaDataService } from '../../../core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { BasicProgressMonitor } from '../../../core/util/BasicProgressMonitor.js';
import type { ElkEdge } from '../../../graph/ElkEdge.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import type { IPropertyHolder } from '../../../graph/properties/IPropertyHolder.js';
import { ElkGraphText } from '../../../graph/text/ElkGraphText.js';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException.js';
import { IllegalStateException } from '../../../java/lang/IllegalStateException.js';
import { GraphvizException } from './GraphvizException.js';
import { GraphvizLayoutProvider } from './GraphvizLayoutProvider.js';
import { GraphvizMetaDataProvider } from './GraphvizMetaDataProvider.js';
import type { GraphvizRunner } from './GraphvizRunner.js';

const REF_URL = new URL('../../../../test/golden/refs/java/graphviz-layouter.json', import.meta.url);
const VECTORS_URL = new URL('../../../../tools/vectors/', import.meta.url);
const SCENARIOS = 'dot-export-scenarios/';
const PROVIDER = 'provider';
/** The fixed arguments of `GraphvizTool` (`ARG_NOWARNINGS`, `ARG_INVERTYAXIS`) before `-K<command>`. */
const FIXED_ARGS = ['-q', '-y'];
const COMMAND_ARG = '-K';

/** The rows of the ref per family (counted by script from the ref; the hand-back reports them). */
const EXPECTED_COUNTS = { layout: 38, provider: 5, error: 4 } as const;
const EXPECTED_ROWS = 47;

type Family = keyof typeof EXPECTED_COUNTS;

interface Thrown {
  readonly exception: string;
  readonly message: string | null;
}

interface RowOption {
  readonly id: string;
  readonly value: string;
}

interface Fixture {
  readonly mode: 'replay' | 'stderr' | 'empty' | 'garbage';
  readonly file: string | null;
}

interface Call {
  readonly argv: readonly string[];
  readonly request: string;
  readonly fixture: Fixture;
}

interface Row {
  readonly id: string;
  readonly family: Family;
  readonly scenario: string;
  readonly algorithm: string | null;
  readonly initialize: string | null;
  readonly options: readonly RowOption[];
  readonly edgeOptions: readonly RowOption[];
  readonly calls: readonly Call[];
  readonly initializeResult: Thrown | null;
  readonly result: unknown;
}

interface Ref {
  readonly registry: string;
  readonly rowCounts: Readonly<Record<Family, number>>;
  readonly rows: readonly Row[];
}

/** The parsed ref, its shape checked once here so a drifted file fails by name, not as `undefined.calls` later. */
function parseRef(text: string): Ref {
  const ref: unknown = JSON.parse(text);
  if (typeof ref !== 'object' || ref === null || !('rows' in ref) || !Array.isArray(ref.rows)) {
    throw new Error('graphviz-layouter.json: no rows array');
  }
  for (const row of ref.rows as unknown[]) {
    if (typeof row !== 'object' || row === null || !('id' in row) || typeof row.id !== 'string') {
      throw new Error('graphviz-layouter.json: a row without a string id');
    }
    if (!('calls' in row) || !Array.isArray(row.calls) || !('result' in row)) {
      throw new Error(`graphviz-layouter.json: row ${row.id} lacks calls or result`);
    }
  }
  return ref as Ref;
}

const REF = parseRef(readFileSync(REF_URL, 'utf8'));

/** Java class of the ref -> the port's class. */
const CLASSES: ReadonlyMap<string, abstract new (...args: never[]) => Error> = new Map<
  string,
  abstract new (...args: never[]) => Error
>([
  ['java.lang.NullPointerException', TypeError],
  ['java.lang.IllegalArgumentException', IllegalArgumentException],
  ['java.lang.IllegalStateException', IllegalStateException],
  ['org.eclipse.elk.alg.graphviz.layouter.GraphvizException', GraphvizException],
]);
/**
 * A JDK-worded message (the helpful NullPointerException text) is JDK-version text (ref header): only the class is
 * compared, as test/helpers/dot-export-rows.ts does for the same row of graphviz-dot-export.json (elkgraph-model D10).
 */
const JDK_WORDED: ReadonlySet<string> = new Set(['java.lang.NullPointerException']);

/** The difference between a recorded exception and what the port raised, `null` when they correspond. */
function thrownDiff(expected: Thrown, actual: unknown): string | null {
  const cls = CLASSES.get(expected.exception);
  if (cls === undefined) return `no port class for ${expected.exception}`;
  if (!(actual instanceof Error) || actual.constructor !== cls) {
    return `expected ${expected.exception}, got ${actual instanceof Error ? actual.constructor.name : String(actual)}`;
  }
  if (!JDK_WORDED.has(expected.exception) && actual.message !== (expected.message ?? '')) {
    return `message: expected ${JSON.stringify(expected.message)}, got ${JSON.stringify(actual.message)}`;
  }
  return null;
}

function isThrown(value: unknown): value is Thrown {
  return (
    typeof value === 'object' &&
    value !== null &&
    'exception' in value &&
    typeof value.exception === 'string' &&
    'message' in value &&
    (value.message === null || typeof value.message === 'string')
  );
}

/** One start of the runner: what the port sent. */
interface RunnerCall {
  readonly dot: string;
  readonly command: string;
}

/** The fake `dot` of the row being replayed: its planned answers and the calls it got. */
interface Session {
  readonly fixtures: readonly Fixture[];
  readonly calls: RunnerCall[];
}

const NO_SESSION: Session = { fixtures: [], calls: [] };
let session: Session = NO_SESSION;

function fixtureText(file: string): string {
  return readFileSync(new URL(file, VECTORS_URL), 'utf8');
}

/** The fake's modes: replay and garbage print the file, stderr fails with it, empty prints nothing. */
const runner: GraphvizRunner = (dot, command) => {
  session.calls.push({ dot, command });
  const fixture = session.fixtures[session.calls.length - 1];
  if (fixture === undefined) {
    throw new Error(`unplanned Graphviz call ${String(session.calls.length)}`);
  }
  switch (fixture.mode) {
    case 'replay':
    case 'garbage':
      return fixtureText(fixture.file ?? '');
    case 'stderr':
      throw new Error(fixtureText(fixture.file ?? ''));
    default:
      return '';
  }
};

/** The recorder's `load` (tools/oracle/harness/ElkModelReader.readElkt), a fresh load per row. */
function load(scenario: string): ElkNode {
  const result = ElkGraphText.load(fixtureText(`${SCENARIOS}${scenario}.elkt`));
  if (result.errors.length > 0 || result.root === null) {
    throw new Error(`${scenario}: ${result.errors[0]?.message ?? 'no root'}`);
  }
  return result.root;
}

/** Sets each option from its `String.valueOf` text, parsed by the registered option's type. */
function setAll(holder: IPropertyHolder, options: readonly RowOption[]): void {
  for (const { id, value } of options) {
    const data = LayoutMetaDataService.getInstance().getOptionData(id);
    if (data === null) throw new Error(`row option ${id} is not registered`);
    holder.setProperty(data, data.parseValue(value));
  }
}

function edgesOf(node: ElkNode, out: ElkEdge[]): ElkEdge[] {
  out.push(...node.getContainedEdges());
  for (const child of node.getChildren()) edgesOf(child, out);
  return out;
}

/** The recorder's `setAlgorithm`: the root and every node with children. */
function setAlgorithm(node: ElkNode, algorithm: string): void {
  node.setProperty(CoreOptions.ALGORITHM, algorithm);
  for (const child of node.getChildren()) {
    if (!child.getChildren().isEmpty()) setAlgorithm(child, algorithm);
  }
}

/** What the port gave for a row: the initialize throw, and the graph or the layout throw. */
interface Replayed {
  readonly initializeThrow: unknown;
  readonly graph: unknown;
  readonly layoutThrow: unknown;
}

function run(root: ElkNode, layout: () => void): Pick<Replayed, 'graph' | 'layoutThrow'> {
  try {
    layout();
    return { graph: canonGraph(root), layoutThrow: undefined };
  } catch (error) {
    return { graph: undefined, layoutThrow: error };
  }
}

/** The recorder's `provider`: initialize (unless null), then layout, each throw caught. */
function replayProvider(row: Row, root: ElkNode): Replayed {
  const provider = new GraphvizLayoutProvider(runner);
  let initializeThrow: unknown = undefined;
  if (row.initialize !== null) {
    try {
      provider.initialize(row.initialize);
    } catch (error) {
      initializeThrow = error;
    }
  }
  return { initializeThrow, ...run(root, () => provider.layout(root, new BasicProgressMonitor())) };
}

/** The recorder's `engine`: the algorithm on the root and on every compound node, then the engine. */
function replayEngine(row: Row, root: ElkNode): Replayed {
  setAlgorithm(root, row.algorithm ?? '');
  return {
    initializeThrow: undefined,
    ...run(root, () => new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor())),
  };
}

function replay(row: Row): Replayed {
  session = { fixtures: row.calls.map((c) => c.fixture), calls: [] };
  const root = load(row.scenario);
  setAll(root, row.options);
  for (const edge of edgesOf(root, [])) setAll(edge, row.edgeOptions);
  return row.family === PROVIDER ? replayProvider(row, root) : replayEngine(row, root);
}

/** How every recorded request ends: the serializer's closing brace and newline. */
const REQUEST_END = '}\n';

function check(row: Row): void {
  const actual = replay(row);
  const calls = session.calls;
  // the request bytes and the -K argument of every call, and the number of calls
  expect(calls.map((c) => [...FIXED_ARGS, `${COMMAND_ARG}${c.command}`])).toEqual(row.calls.map((c) => c.argv));
  // The recorder's fake `dot` stops reading at the first '\n' after the depth-0 '}' (graphviz-fake-dot.mjs
  // readRequest), so `request` is the serialized model, which already ends in '}\n'. The JVM then writes one more
  // '\n' (GraphvizLayoutProvider.java:205; a draining probe on the oracle captured '}\n\n', decision journal
  // 2026-12-16 T7 stop 6). So the runner's text is the recorded bytes plus that '\n'.
  // GraphvizLayoutProvider.test.ts ("sends GraphvizDot.serialize of the LayoutDotExporter model plus one newline")
  // pins that one '\n' from the port side.
  // Code review: the replay compares the runner's text with the recorded
  // request plus one '\n' (probe-derived, GraphvizLayoutProvider.java:205), not
  // with a recorded value. Revisit if #249 re-records the refs with the
  // trailing newline in the request.
  for (const call of row.calls) expect(call.request.endsWith(REQUEST_END)).toBe(true);
  expect(calls.map((c) => c.dot)).toEqual(row.calls.map((c) => `${c.request}\n`));
  if (row.initializeResult === null) {
    expect(actual.initializeThrow).toBeUndefined();
  } else {
    expect(thrownDiff(row.initializeResult, actual.initializeThrow)).toBeNull();
  }
  if (isThrown(row.result)) {
    expect(actual.graph).toBeUndefined();
    expect(thrownDiff(row.result, actual.layoutThrow)).toBeNull();
  } else {
    expect(actual.layoutThrow).toBeUndefined();
    expect(compareSource(row.result, actual.graph)).toEqual([]);
  }
}

describe('GraphvizLayoutProvider: replay of graphviz-layouter.json', () => {
  beforeAll(() => {
    // The recorder's registry: CoreOptions, then GraphvizMetaDataProvider over the test's runner.
    LayoutMetaDataService.unload();
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
  });

  afterAll(() => {
    session = NO_SESSION;
    LayoutMetaDataService.unload();
  });

  it('replays every row of the ref, per family as its rowCounts say', () => {
    expect(REF.registry).toBe('core+graphviz');
    expect(REF.rows).toHaveLength(EXPECTED_ROWS);
    expect(REF.rowCounts).toEqual(EXPECTED_COUNTS);
    for (const family of Object.keys(EXPECTED_COUNTS) as Family[]) {
      expect(REF.rows.filter((r) => r.family === family)).toHaveLength(EXPECTED_COUNTS[family]);
    }
  });

  it.each(REF.rows.map((r) => [r.id, r] as const))('%s', (_id, row) => {
    check(row);
  });
});
