// SPDX-License-Identifier: EPL-2.0
// The Graphviz end-to-end suite (#254): the requests that ELK sends to Graphviz (test/golden/refs/java/graphviz-layouter.json
// of the engine, recorded on the JVM) are answered by dot-engine and compared with the answers of the real Graphviz 16.1.2
// (tools/vectors/graphviz-layouter-output/). This is the one suite that AD-17 point 4 holds to dot-engine's bar, not to 1e-6.
import path from 'node:path';
import { afterAll, beforeAll, describe, expect, it, vi } from 'vitest';
import { agseterrf } from '@knowvah/dot-engine';
import { GraphvizException, GraphvizMetaDataProvider } from '@knowvah/elk-engine/graphviz';
import { compareSource } from '../../elk-engine/test/helpers/dot-export-dump.js';
import { canonGraph } from '../../elk-engine/test/helpers/elkt-canon.js';
import {
  type Call,
  REF,
  type Row,
  fixtureText,
  prepare,
  setAlgorithm,
} from '../../elk-engine/test/helpers/graphviz-layouter-rows.js';
import { RecursiveGraphLayoutEngine } from '../../elk-engine/src/core/RecursiveGraphLayoutEngine.js';
import { LayoutMetaDataService } from '../../elk-engine/src/core/data/LayoutMetaDataService.js';
import { BasicProgressMonitor } from '../../elk-engine/src/core/util/BasicProgressMonitor.js';
import type { ElkNode } from '../../elk-engine/src/graph/ElkNode.js';
import { dotEngineRunner } from '../src/index.js';
import { largestDifference, layoutOf } from './helpers/answers.js';
import { KNOWN_FAILURES } from './helpers/known-failures.js';

const COMMAND_ARG = '-K';
const EXACT_BAR = 0.01;
const SPRING_BAR = 0.5;
/** Binary fractions of the printed decimals: 1.24 - 1.23 is a little more than 0.01. */
const ROUNDING = 1e-9;
/** AD-17's bar in points. It names no bar for twopi and circo, which are held to the stricter one. */
const BARS: Readonly<Record<string, number>> = {
  dot: EXACT_BAR,
  twopi: EXACT_BAR,
  circo: EXACT_BAR,
  neato: SPRING_BAR,
  fdp: SPRING_BAR,
};

interface NamedCall {
  readonly name: string;
  readonly command: string;
  readonly call: Call;
}

function commandOf(call: Call): string {
  const arg = call.argv.find((a) => a.startsWith(COMMAND_ARG));
  if (arg === undefined) throw new Error('a recorded call without -K');
  return arg.slice(COMMAND_ARG.length);
}

function named(call: Call): NamedCall {
  const file = call.fixture.file ?? '';
  return { name: path.basename(file, path.extname(file)), command: commandOf(call), call };
}

function barOf(command: string): number {
  const bar = BARS[command];
  if (bar === undefined) throw new Error(`no bar for ${command}`);
  return bar + ROUNDING;
}

/** The recorded request lacks the last newline that ELK writes (#249). */
function answer({ call, command }: NamedCall): string {
  return dotEngineRunner(`${call.request}\n`, command);
}

function run(row: Row): ElkNode {
  const root = prepare(row);
  setAlgorithm(root, row.algorithm ?? '');
  new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
  return root;
}

const ROWS = REF.rows.filter((r) => r.family === 'layout' && r.calls.length > 0);
const CALLS = ROWS.flatMap((r) => r.calls.map(named));
const ANSWERED = CALLS.filter((c) => c.call.fixture.mode === 'replay');
const REJECTED = CALLS.filter((c) => c.call.fixture.mode === 'stderr');
const isKnown = (c: NamedCall): boolean => c.name in KNOWN_FAILURES;

function differenceOf(c: NamedCall): number {
  return largestDifference(layoutOf(answer(c)), layoutOf(fixtureText(c.call.fixture.file ?? '')));
}

describe('dot-engine answers the recorded requests as Graphviz 16.1.2 does', () => {
  it('covers every call: 40 that Graphviz answered, 2 that it rejected', () => {
    expect([ANSWERED.length, REJECTED.length, CALLS.length]).toEqual([40, 2, 42]);
    const names = new Set(ANSWERED.map((c) => c.name));
    expect(names.size).toBe(ANSWERED.length);
    expect(Object.keys(KNOWN_FAILURES).filter((name) => !names.has(name))).toEqual([]);
  });

  it.each(ANSWERED.filter((c) => !isKnown(c)).map((c) => [c.name, c] as const))('%s: within the bar', (_name, c) => {
    expect(differenceOf(c)).toBeLessThanOrEqual(barOf(c.command));
  });

  it.each(ANSWERED.filter(isKnown).map((c) => [c.name, c] as const))('%s: known failure, still outside', (_name, c) => {
    expect(differenceOf(c)).toBeGreaterThan(barOf(c.command));
  });

  it.each(REJECTED.map((c) => [c.name, c] as const))('%s: rejected with a message', (_name, c) => {
    expect(() => answer(c)).toThrow(/^Expected .* but "," found\.$/);
  });
});

describe('the layout of ELK over dot-engine', () => {
  beforeAll(() => {
    LayoutMetaDataService.unload();
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(dotEngineRunner));
  });
  afterAll(() => LayoutMetaDataService.unload());

  const within = ROWS.filter((r) => r.calls.map(named).every((c) => !isKnown(c) && c.call.fixture.mode === 'replay'));

  it.each(within.map((r) => [r.id, r] as const))('%s: the graph of the JVM', (_id, row) => {
    const bar = Math.max(...row.calls.map((c) => barOf(commandOf(c))));
    expect(compareSource(row.result, canonGraph(run(row)), bar)).toEqual([]);
  });

  it('raises a GraphvizException for a request that Graphviz rejects (knowvah/elk#62)', () => {
    const row = ROWS.find((r) => r.id === 'layout/flat-basic/layouter-neato-opts') as Row;
    expect(() => run(row)).toThrow(GraphvizException);
    expect(() => run(row)).toThrow(/^Graphviz error: Expected /);
  });
});

describe('dotEngineRunner', () => {
  const TOO_SMALL = 'digraph { a [label="a long label", width=0.1, height=0.1, fixedsize=true]; }';

  it('prints no warning, as -q, and gives the message function back', () => {
    const printed = [vi.spyOn(console, 'warn'), vi.spyOn(console, 'error')];
    const heard: string[] = [];
    const mine = (message: string): void => void heard.push(message);
    agseterrf(mine);
    try {
      expect(layoutOf(dotEngineRunner(TOO_SMALL, 'dot')).get('a.width')).toEqual([7.2]);
      expect(() => dotEngineRunner('digraph {', 'dot')).toThrow();
      expect(heard).toEqual([]);
      expect(printed.map((spy) => spy.mock.calls)).toEqual([[], []]);
    } finally {
      expect(agseterrf(null)).toBe(mine);
      for (const spy of printed) spy.mockRestore();
    }
  });

  it('counts y from the top, as -y', () => {
    const layout = layoutOf(dotEngineRunner('digraph { a -> b; }', 'dot'));
    const y = (key: string): number => layout.get(key)?.[1] as number;
    expect(y('a.pos')).toBeLessThan(y('b.pos'));
  });

  it('throws for an engine it does not know', () => {
    expect(() => dotEngineRunner('digraph { a; }', 'nonsense')).toThrow(/nonsense/);
  });
});
