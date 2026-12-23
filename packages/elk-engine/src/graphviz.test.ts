// SPDX-License-Identifier: EPL-2.0
// The export surface of `@knowvah/elk-engine/graphviz` (#247, option 1): the table under "The Graphviz entry" in
// docs/architecture/public-api.md and `src/graphviz.ts` name the same exports, the subpath resolves to that file, and a
// provider registered through it serves `layout(json)`. The expected positions are the JVM's, from the row
// `layout/flat-basic/layouter-dot` of test/golden/refs/java/graphviz-layouter.json. That the built entries share one
// registry is checked on the packed package, by `npm run pack:smoke`.
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';
import { repoRoot } from '../test/corpus/corpus.js';
import { exportLines, exportRows, exportStatements, KIND_TYPE, KIND_VALUE } from '../test/helpers/export-surface.js';
import { DOT_ALGORITHM as DOT_ID, graphvizEdgeProblems, smokeRow } from '../tools/release/graphviz-smoke.js';
import { REPO_ROOT } from '../tools/repo-root.js';
import { LayoutMetaDataService } from './core/data/LayoutMetaDataService.js';
import { ElkGraphJson } from './graph/json/ElkGraphJson.js';
import { ElkGraphText } from './graph/text/ElkGraphText.js';
import * as entry from './graphviz.js';
import type { GraphvizRunner } from './graphviz.js';
import { layout } from './layout.js';

const ROOT = repoRoot();
const SURFACE_FILE = path.join(REPO_ROOT, 'docs', 'architecture', 'public-api.md');
const ENTRY_FILE = path.join(ROOT, 'src', 'graphviz.ts');
const VECTORS_DIR = path.join(ROOT, 'tools', 'vectors');
const REF_FILE = path.join(ROOT, 'test', 'golden', 'refs', 'java', 'graphviz-layouter.json');
const SECTION_HEADING = '## The Graphviz entry';
const ENTRY_NAME = '@knowvah/elk-engine/graphviz';
const PACKAGE_NAME = '@knowvah/elk-engine';
const JAVA_SEE = /^org\.eclipse\.elk\..+\.java$/;
/** The absolute tolerance of the conformance bar (AD-4). */
const TOLERANCE = 1e-6;

/** The columns of the entry's table: the kind comes first (D4). */
const COLUMNS = ['kind', 'name', 'module', 'see', 'why'] as const;

/** The lines of the document from the entry's heading to the next heading of the same level. */
function sectionLines(): readonly string[] {
  const lines = readFileSync(SURFACE_FILE, 'utf8').split('\n');
  const start = lines.indexOf(SECTION_HEADING);
  if (start === -1) throw new Error(`public-api.md has no section '${SECTION_HEADING}'`);
  const end = lines.findIndex((line, i) => i > start && line.startsWith('## '));
  return lines.slice(start, end === -1 ? undefined : end);
}

const entrySource = readFileSync(ENTRY_FILE, 'utf8');

/** The single named re-exports of the entry, from its source: `[kind, name, module]` in file order. */
const entryStatements = (): readonly (readonly [string, string, string])[] =>
  exportStatements(entrySource).map(({ kind, name, module }) => [kind, name, module]);

const rows = exportRows(sectionLines(), COLUMNS);

describe('src/graphviz.ts and its export table (#247)', () => {
  it('the surface is the three names of the ruling', () => {
    expect(rows.map((row) => [row.kind, row.name])).toEqual([
      [KIND_VALUE, 'GraphvizMetaDataProvider'],
      [KIND_VALUE, 'GraphvizException'],
      [KIND_TYPE, 'GraphvizRunner'],
    ]);
  });

  it('the runtime exports are the value rows of the table', () => {
    const values = rows.filter((row) => row.kind === KIND_VALUE).map((row) => row.name);
    expect(Object.keys(entry).sort()).toEqual([...values].sort());
  });

  it('every export statement is a row of the table, with its kind and module, in order', () => {
    expect(entryStatements()).toEqual(rows.map((row) => [row.kind, row.name, row.module]));
  });

  it('has no export other than single named re-exports', () => {
    expect(exportLines(entrySource)).toHaveLength(entryStatements().length);
  });

  it('every row names a module that declares the symbol and a reason, and every ported one its Java class', () => {
    for (const row of rows) {
      const source = readFileSync(path.join(ROOT, row.module), 'utf8');
      expect(source).toMatch(new RegExp(`^export (class|type) ${row.name}\\b`, 'm'));
      expect(row.why).not.toBe('');
      if (JAVA_SEE.test(row.see)) expect(source).toContain(`@see ${row.see}`);
    }
    expect(rows.filter((row) => !JAVA_SEE.test(row.see)).map((row) => row.name)).toEqual(['GraphvizRunner']);
  });

  it(`${ENTRY_NAME} resolves to src/graphviz.ts and ${PACKAGE_NAME} still to src/index.ts`, async () => {
    vi.resetModules();
    const byName: Record<string, unknown> = await import(ENTRY_NAME);
    const root: Record<string, unknown> = await import(PACKAGE_NAME);
    const provider = await import('./alg/graphviz/layouter/GraphvizMetaDataProvider.js');
    const index = await import('./index.js');
    expect(Object.keys(byName).sort()).toEqual(Object.keys(entry).sort());
    expect(byName['GraphvizMetaDataProvider']).toBe(provider.GraphvizMetaDataProvider);
    expect(root['layout']).toBe(index.layout);
    expect(Object.keys(root).sort()).toEqual(Object.keys(index).sort());
  });
});

const vectorText = (file: string): string => readFileSync(path.join(VECTORS_DIR, file), 'utf8');

/** The recorder's scenario flat-basic as ELK JSON text. */
function flatBasicJson(): string {
  const { root } = ElkGraphText.load(vectorText('dot-export-scenarios/flat-basic.elkt'));
  if (root === null) throw new Error('flat-basic does not load');
  return ElkGraphJson.forGraph(root).toJson();
}

interface PlacedNode {
  readonly id: string;
  readonly x: number;
  readonly y: number;
}

const jvmRow = smokeRow(readFileSync(REF_FILE, 'utf8'));

/** The node positions of the JVM row. */
const jvmNodes = (): readonly PlacedNode[] =>
  jvmRow.result.children.map((node) => ({ id: node.identifier, x: Number(node.x), y: Number(node.y) }));

describe('layout(json) over a runner registered through the entry', () => {
  beforeEach(() => {
    LayoutMetaDataService.unload();
  });

  afterEach(() => {
    LayoutMetaDataService.unload();
  });

  it('places the nodes of flat-basic where the JVM does', async () => {
    const commands: string[] = [];
    const runner: GraphvizRunner = (_dot, command) => {
      commands.push(command);
      return vectorText(`graphviz-layouter-output/flat-basic.layouter-${command}.dot`);
    };
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new entry.GraphvizMetaDataProvider(runner));

    const laidOut = await layout(flatBasicJson(), { layoutOptions: { 'elk.algorithm': DOT_ID } });

    const expected = jvmNodes();
    const actual = laidOut['children'] as readonly PlacedNode[];
    expect(commands).toEqual(['dot']);
    expect(actual.map((node) => node.id)).toEqual(['a', 'b', 'c', 'd']);
    const off = actual.filter((node, i) => {
      const jvm = expected[i];
      return !(jvm?.id === node.id && Math.abs(node.x - jvm.x) <= TOLERANCE && Math.abs(node.y - jvm.y) <= TOLERANCE);
    });
    expect(off).toEqual([]);
  });

  it('routes the edges of flat-basic as the JVM does', async () => {
    const answer = vectorText('graphviz-layouter-output/flat-basic.layouter-dot.dot');
    const provider = new entry.GraphvizMetaDataProvider(() => answer);
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(provider);
    const laidOut = await layout(flatBasicJson(), { layoutOptions: { 'elk.algorithm': DOT_ID } });
    expect(graphvizEdgeProblems(jvmRow, laidOut)).toEqual([]);
  });

  // The Java's behaviour, confirmed on the JVM: registerLayoutMetaDataProviders clears only the option suffix cache
  // (LayoutMetaDataService.java:200), so the resolver keeps the algorithm it has looked up, per requested
  // name (:236, knowvah/elk#71).
  it('keeps the runner of an algorithm already used, until unload()', async () => {
    const used: string[] = [];
    const answer = vectorText('graphviz-layouter-output/flat-basic.layouter-dot.dot');
    const register = (name: string): void => {
      const runner: GraphvizRunner = () => {
        used.push(name);
        return answer;
      };
      LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new entry.GraphvizMetaDataProvider(runner));
    };
    const options = { layoutOptions: { 'elk.algorithm': DOT_ID } };

    register('first');
    register('second');
    await layout(flatBasicJson(), options);
    register('third');
    await layout(flatBasicJson(), options);
    LayoutMetaDataService.unload();
    register('fourth');
    await layout(flatBasicJson(), options);

    expect(used).toEqual(['second', 'second', 'fourth']);
  });

  it('keeps the runner per name: another name of the same algorithm gets the new one', async () => {
    const used: string[] = [];
    const answer = vectorText('graphviz-layouter-output/flat-basic.layouter-dot.dot');
    const run = async (name: string, algorithm: string): Promise<void> => {
      const provider = new entry.GraphvizMetaDataProvider(() => {
        used.push(name);
        return answer;
      });
      LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(provider);
      await layout(flatBasicJson(), { layoutOptions: { 'elk.algorithm': algorithm } });
    };
    await run('first', 'dot');
    await run('second', 'dot');
    await run('third', DOT_ID);
    expect(used).toEqual(['first', 'first', 'third']);
  });

  it('rejects with the exported GraphvizException when the runner throws', async () => {
    const failure = new Error('boom');
    const provider = new entry.GraphvizMetaDataProvider(() => {
      throw failure;
    });
    LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(provider);
    const thrown: unknown = await layout(flatBasicJson(), { layoutOptions: { 'elk.algorithm': DOT_ID } }).then(
      () => undefined,
      (error: unknown) => error,
    );
    if (!(thrown instanceof entry.GraphvizException)) throw new Error('not the exported GraphvizException');
    expect(thrown.message).toBe('Graphviz error: boom');
    expect(thrown.cause).toBe(failure);
  });
});
