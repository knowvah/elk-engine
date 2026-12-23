// SPDX-License-Identifier: EPL-2.0
// Expected values from GraphvizTool.java at the pin (constructor, cleanup's error read, GraphvizStream.read) and from
// the JVM rows of test/golden/refs/java/graphviz-layouter.json (recorded by tools/vectors/GraphvizLayouterVectors.java).
import { readFileSync } from 'node:fs';
import { describe, expect, it } from 'vitest';
import { IllegalArgumentException } from '../../../java/lang/IllegalArgumentException.js';
import { Command } from '../dot/transform/Command.js';
import { GraphvizException } from './GraphvizException.js';
import type { GraphvizRunner } from './GraphvizRunner.js';
import { GraphvizStream, GraphvizTool } from './GraphvizTool.js';

const VECTORS = new URL('../../../../tools/vectors/', import.meta.url);
const REF_URL = new URL('../../../../test/golden/refs/java/graphviz-layouter.json', import.meta.url);
const ERROR_PREFIX = 'Graphviz error: ';
const MAX_ERROR_OUTPUT = 512;
const EOF = -1;
const REQUEST = 'digraph {\n}\n';

interface RefRow {
  id: string;
  calls: { fixture: { mode: string; file: string | null } }[];
  result: { exception?: string; message?: string };
}
/** The parsed ref, its row list checked once so a drifted file fails by name. */
function parseRef(text: string): { rows: RefRow[] } {
  const parsed: unknown = JSON.parse(text);
  if (typeof parsed !== 'object' || parsed === null || !('rows' in parsed) || !Array.isArray(parsed.rows)) {
    throw new Error('graphviz-layouter.json: no rows array');
  }
  return parsed as { rows: RefRow[] };
}
const ref = parseRef(readFileSync(REF_URL, 'utf8'));

function refRow(id: string): RefRow {
  const row = ref.rows.find((r) => r.id === id);
  if (row === undefined) throw new Error(`no ref row ${id}`);
  return row;
}

function fixture(file: string): string {
  return readFileSync(new URL(file, VECTORS), 'utf8');
}

/** A tool whose runner returns `output`. */
function filter(output: string): string {
  return new GraphvizTool(Command.DOT, () => output).run(REQUEST);
}

/** A runner that throws `thrown`. */
function throwing(thrown: unknown): GraphvizRunner {
  return () => {
    throw thrown;
  };
}

/** A process pipe whose Graphviz has written `text` and is waiting: nothing is ever reported available. */
class BlockedPipe {
  #pos = 0;
  readonly #text: string;
  constructor(text: string) {
    this.#text = text;
  }
  read(): number {
    return this.#pos < this.#text.length ? this.#text.charCodeAt(this.#pos++) : EOF;
  }
  available(): number {
    return 0;
  }
}

/** Reads a GraphvizStream over a blocked pipe to its end, as the Xtext parser reads the process stream. */
function readBlocked(text: string): string {
  const stream = new GraphvizStream(new BlockedPipe(text));
  let out = '';
  for (let c = stream.read(); c !== EOF; c = stream.read()) out += String.fromCharCode(c);
  return out;
}

describe('GraphvizTool constructor', () => {
  it('rejects Command.INVALID with IllegalArgumentException', () => {
    const runner = (): string => {
      throw new Error('the runner must not be called');
    };
    expect(() => new GraphvizTool(Command.INVALID, runner)).toThrow(IllegalArgumentException);
    expect(() => new GraphvizTool(Command.INVALID, runner)).toThrow(
      new IllegalArgumentException('Invalid Graphviz command.'),
    );
  });
});

describe('GraphvizTool.run', () => {
  it.each([
    [Command.DOT, 'dot'],
    [Command.NEATO, 'neato'],
    [Command.TWOPI, 'twopi'],
    [Command.FDP, 'fdp'],
    [Command.CIRCO, 'circo'],
  ])('hands the runner the DOT text and the -K value of %s', (command, kValue) => {
    const calls: [string, string][] = [];
    const tool = new GraphvizTool(command, (dot, cmd) => {
      calls.push([dot, cmd]);
      return 'graph {}';
    });
    expect(tool.run(REQUEST)).toBe('graph {}');
    expect(calls).toEqual([[REQUEST, kValue]]);
  });

  it('turns a runner throw into GraphvizException with the first 512 characters, keeping the cause', () => {
    const cause = new Error('x'.repeat(600));
    const tool = new GraphvizTool(Command.DOT, throwing(cause));
    let thrown: unknown;
    try {
      tool.run(REQUEST);
    } catch (e) {
      thrown = e;
    }
    expect(thrown).toBeInstanceOf(GraphvizException);
    if (!(thrown instanceof GraphvizException)) return;
    expect(thrown.message).toBe(ERROR_PREFIX + 'x'.repeat(MAX_ERROR_OUTPUT));
    expect(thrown.cause).toBe(cause);
  });

  it('keeps a message shorter than 512 characters whole', () => {
    expect(() => new GraphvizTool(Command.DOT, throwing(new Error('bad'))).run(REQUEST)).toThrow(
      new GraphvizException(`${ERROR_PREFIX}bad`),
    );
  });

  it('takes the text of a thrown non-Error value', () => {
    expect(() => new GraphvizTool(Command.DOT, throwing('bad')).run(REQUEST)).toThrow(
      new GraphvizException(`${ERROR_PREFIX}bad`),
    );
  });

  it.each(['error/flat-basic/stderr', 'layout/flat-basic/layouter-neato-opts'])(
    'gives the JVM message of row %s for its stderr fixture',
    (id) => {
      const row = refRow(id);
      const call = row.calls.at(-1);
      const file = call?.fixture.file;
      const message = row.result.message;
      if (call === undefined || file == null || message === undefined) throw new Error(`row ${id}: no stderr call`);
      expect(call.fixture.mode).toBe('stderr');
      const stderr = fixture(file);
      const tool = new GraphvizTool(Command.DOT, throwing(new Error(stderr)));
      expect(() => tool.run(REQUEST)).toThrow(GraphvizException);
      expect(() => tool.run(REQUEST)).toThrow(new GraphvizException(message));
      expect(row.result.exception).toBe('org.eclipse.elk.alg.graphviz.layouter.GraphvizException');
    },
  );

  it('falls through with no output when the throw has an empty message, as an empty error stream does', () => {
    expect(new GraphvizTool(Command.DOT, throwing(new Error(''))).run(REQUEST)).toBe('');
  });

  // Port-local (code review of the graphviz-layouter mission): the swallowed throw is kept for the caller's cause.
  it('keeps an empty-message throw as emptyErrorCause, and clears it on the next run', () => {
    const swallowed = new Error('');
    let answer: () => string = () => {
      throw swallowed;
    };
    const tool = new GraphvizTool(Command.DOT, () => answer());
    expect(tool.emptyErrorCause()).toBeUndefined();
    expect(tool.run(REQUEST)).toBe('');
    expect(tool.emptyErrorCause()).toBe(swallowed);
    answer = () => 'graph {}';
    expect(tool.run(REQUEST)).toBe('graph {}');
    expect(tool.emptyErrorCause()).toBeUndefined();
  });

  it('keeps no emptyErrorCause for a throw it reports', () => {
    const tool = new GraphvizTool(Command.DOT, throwing(new Error('bad')));
    expect(() => tool.run(REQUEST)).toThrow(new GraphvizException(`${ERROR_PREFIX}bad`));
    expect(tool.emptyErrorCause()).toBeUndefined();
  });

  it.each([
    ['an object with a string message', { message: 'bad' }, `${ERROR_PREFIX}bad`],
    ['an object without a message', { code: 1 }, `${ERROR_PREFIX}[object Object]`],
    ['an object whose message is not a string', { message: 7 }, `${ERROR_PREFIX}[object Object]`],
    ['a null-prototype object, whose String() throws', Object.create(null) as object, `${ERROR_PREFIX}[object Object]`],
    ['null', null, `${ERROR_PREFIX}null`],
  ])('takes the text of a thrown %s', (_name, thrown, message) => {
    const tool = new GraphvizTool(Command.DOT, throwing(thrown));
    let caught: unknown;
    try {
      tool.run(REQUEST);
    } catch (e) {
      caught = e;
    }
    if (!(caught instanceof GraphvizException)) throw new Error('run did not throw a GraphvizException');
    expect(caught.message).toBe(message);
    expect(caught.cause).toBe(thrown);
  });

  it('reads a thrown object with an empty message as an empty error stream', () => {
    const swallowed = { message: '' };
    const tool = new GraphvizTool(Command.DOT, throwing(swallowed));
    expect(tool.run(REQUEST)).toBe('');
    expect(tool.emptyErrorCause()).toBe(swallowed);
  });

  it.each([
    ['a Promise (an async runner)', Promise.resolve('graph {}'), 'object'],
    ['undefined', undefined, 'undefined'],
    ['null', null, 'null'],
    ['a number', 42, 'number'],
  ])('rejects a runner that returns %s, naming the contract', (_name, answer, type) => {
    const runner = (() => answer) as unknown as GraphvizRunner;
    expect(() => new GraphvizTool(Command.DOT, runner).run(REQUEST)).toThrow(
      new GraphvizException(`The Graphviz runner must return a string synchronously, but returned ${type}.`),
    );
  });

  it('observes the promise of an async runner, so its rejection is not left unhandled', async () => {
    const unhandled: unknown[] = [];
    const listener = (reason: unknown): void => {
      unhandled.push(reason);
    };
    process.on('unhandledRejection', listener);
    try {
      const runner = (() => Promise.reject(new Error('late'))) as unknown as GraphvizRunner;
      expect(() => new GraphvizTool(Command.DOT, runner).run(REQUEST)).toThrow(
        new GraphvizException('The Graphviz runner must return a string synchronously, but returned object.'),
      );
      // Node reports an unhandled rejection after the microtasks, before the next timer.
      await new Promise((resolve) => setTimeout(resolve, 0));
    } finally {
      process.off('unhandledRejection', listener);
    }
    expect(unhandled).toEqual([]);
  });

  it('returns the garbage and no-graph fixtures unchanged, for the caller to reject', () => {
    expect(filter(fixture('graphviz-layouter-output/hand-written/garbage.dot'))).toBe('this is not DOT output\n');
    expect(filter(fixture('graphviz-layouter-output/hand-written/no-graph.dot'))).toBe(
      '/* a comment and no graph */\n',
    );
  });

  it('returns an empty output as empty', () => {
    expect(filter('')).toBe('');
  });
});

describe('GraphvizStream filter', () => {
  it('drops an escaped \\n line break', () => {
    expect(filter('a\\\nb')).toBe('ab');
  });

  it('drops an escaped \\r line break', () => {
    expect(filter('a\\\rb')).toBe('ab');
  });

  it('drops an escaped \\r\\n line break', () => {
    expect(filter('a\\\r\nb')).toBe('ab');
  });

  it('keeps a backslash before any other character, and that character', () => {
    expect(filter('a\\"b\\\\c')).toBe('a\\"b\\\\c');
  });

  it('keeps an escaped line break that ends the output as the end', () => {
    expect(filter('a\\\n')).toBe('a');
    expect(filter('a\\\r')).toBe('a');
    expect(filter('a\\')).toBe('a\\');
  });

  it('keeps a \\n after an escaped \\r\\n', () => {
    expect(filter('a\\\r\n\nb')).toBe('a\nb');
  });

  it('reads every graph of a string, whose remaining characters are all available', () => {
    expect(filter('graph {a}\ngraph {b}\n')).toBe('graph {a}\ngraph {b}\n');
  });

  it('joins the continuation in edge5 pos of the hierarchy fixtures', () => {
    const joined =
      'pos="40.559,39.586 47.022,33.502 56.15,26.614 66,24.5 84.251,20.583 89.749,20.583 108,24.5 ' +
      '112.77,25.523 114.52,25.591 118,29 120.29,31.241 122.12,34.11 123.56,37.002"';
    for (const file of [
      'dot-graphviz-output/hierarchy.dot.dot',
      'graphviz-layouter-output/hierarchy.layouter-dot.dot',
    ]) {
      const text = fixture(file);
      const out = filter(text);
      expect(out).toContain(joined);
      expect(out).not.toMatch(/\\[\r\n]/);
      expect(out).toBe(text.replace('120.29,\\\n31.241', '120.29,31.241'));
    }
  });
});

describe('GraphvizStream brace tracking (on a blocked pipe)', () => {
  it('stops after the first complete graph when nothing more is available', () => {
    expect(readBlocked('graph {a {b}}\ngraph {c}\n')).toBe('graph {a {b}}');
  });

  it('reads on to the end while no graph is complete', () => {
    expect(readBlocked('graph {a')).toBe('graph {a');
  });

  // GraphvizTool.java:500-506: a '}' before any '{' takes the depth to -1, and only a '}' that brings it back to 0
  // completes a graph: in '}{a}x' none does, in '}{{a}}x' the first '}' does (depth -1, 0, 1, 0).
  it('counts a stray closing brace first, which offsets the end of the next graph', () => {
    expect(readBlocked('}{a}x')).toBe('}{a}x');
    expect(readBlocked('}{{a}}x')).toBe('}{{a}');
  });

  it('does not count a brace after a backslash', () => {
    expect(readBlocked('{\\}}x')).toBe('{\\}}');
  });

  it.each([
    ['\\n', '{\\\n}}x'],
    ['\\r', '{\\\r}}x'],
    ['\\r\\n', '{\\\r\n}}x'],
  ])('does not count a brace after an escaped %s', (_name, text) => {
    expect(readBlocked(text)).toBe('{}}');
  });

  it('reports what the underlying stream has available', () => {
    expect(new GraphvizStream(new BlockedPipe('{}')).available()).toBe(0);
  });
});
