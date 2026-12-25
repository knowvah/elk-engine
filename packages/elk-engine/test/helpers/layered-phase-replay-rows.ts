// SPDX-License-Identifier: EPL-2.0
// Rows of test/golden/refs/java/layered-phases.json (mission 7b, T1 records, T3 loads; B1, B2, B5) and the import
// half of their replay: load the row's input (a vendored file whose SHA-256 is verified, or the prepared ELK JSON
// inline), apply the row's C4 `options` to the root (B3 arrives through them, where the recorder wrote it) and import
// the target level with the 7a transform exactly as the 7a replay's `importGraph(targetId)` does.
import { createHash } from 'node:crypto';
import { readFileSync } from 'node:fs';
import path from 'node:path';
import type { LGraph } from '../../src/alg/layered/graph/LGraph.js';
import { ElkGraphTransformer } from '../../src/alg/layered/graph/transform/ElkGraphTransformer.js';
import { LayoutMetaDataService } from '../../src/core/data/LayoutMetaDataService.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import { ElkGraphJson } from '../../src/graph/json/ElkGraphJson.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';
import { repoRoot } from '../corpus/corpus.js';
import { dumpLGraph, findImportTarget, registerLayered, type LGraphDump } from './layered-framework-replay.js';
import { assignPaths } from './layered-site-replay-args.js';
import { Ctx, property } from './layered-site-replay-context.js';
import { importDumpOf, recordImport, type Expected } from './layered-phase-replay-dump.js';

export type { Expected };

/** A vendored input file (its prepared graph is the file plus the row's root `options`). */
export interface FileInput {
  readonly path: string;
  readonly sha256: string;
}
/** The prepared ELK JSON, inline (a string as the recorder writes it; an already parsed object is accepted too). */
export interface ElkInput {
  readonly elk: string | object;
}
export type PhaseInput = FileInput | ElkInput;

/** One interpreted step: the op name, then its arguments (see `STEP_ARITY` in layered-phase-replay-ops.ts). */
export type PhaseStep = readonly [string, ...unknown[]];

export const ROW_GROUPS = ['models', 'scenarios', 'sites'] as const;
export type RowGroup = (typeof ROW_GROUPS)[number];

export interface PhaseRow {
  readonly id: string;
  readonly group: RowGroup;
  readonly input: PhaseInput;
  /** The ELK id of the node whose children are imported; `null` for the root. */
  readonly target: string | null;
  /** C4 values by option id, applied to the root. */
  readonly options: Readonly<Record<string, unknown>>;
  readonly steps: readonly PhaseStep[] | null;
  readonly prefix: readonly string[] | null;
  readonly expected: Expected;
}

/** What a step row records when the oracle refuses the graph (eclipse-elk/elk#1219, a model order layerer). */
export interface Refusal {
  readonly throws: { readonly class: string; readonly message: string };
}

/** A step row whose last phase throws in the oracle: `expected` holds the exception instead of a dump. */
export interface RefusalRow extends Omit<PhaseRow, 'expected'> {
  readonly expected: Refusal;
}

/** The graph an import produced and its dump (T1's whole-graph dump). */
export interface ImportedRow {
  readonly graph: LGraph;
  readonly importDump: LGraphDump;
}

const ELKT_EXTENSION = '.elkt';
const JSON_ENCODING = 'utf8';

function isObject(value: unknown): value is Record<string, unknown> {
  return value !== null && typeof value === 'object' && !Array.isArray(value);
}

function checkRow(row: unknown, index: number): PhaseRow {
  if (!isObject(row) || typeof row.id !== 'string' || !isObject(row.input) || !isObject(row.expected)) {
    throw new Error(`layered-phases row ${String(index)} is malformed`);
  }
  if (!(ROW_GROUPS as readonly unknown[]).includes(row.group)) {
    throw new Error(`row ${row.id}: unknown group ${JSON.stringify(row.group)}`);
  }
  if ((row.steps === null) === (row.prefix === null)) {
    throw new Error(`row ${row.id}: exactly one of steps and prefix must be set`);
  }
  return row as unknown as PhaseRow;
}

function allRows(file: string): PhaseRow[] {
  const parsed: unknown = JSON.parse(readFileSync(file, JSON_ENCODING));
  if (!isObject(parsed) || !Array.isArray(parsed.rows)) {
    throw new Error(`${file}: no "rows" array`);
  }
  return parsed.rows.map((row, i) => checkRow(row, i));
}

const isRefusal = (row: PhaseRow): boolean => 'throws' in row.expected;

/** The rows of a `layered-phases.json` file that record a result, structurally checked (the file is external data). */
export function loadRows(file: string): PhaseRow[] {
  return allRows(file).filter((row) => !isRefusal(row));
}

/** The recorded full dump of one row of the committed `layered-phases.json`; throws when the ref holds none for `id`. */
export function recordedPhaseDump(id: string): LGraphDump {
  const file = `${repoRoot()}/test/golden/refs/java/layered-phases.json`;
  const dump = loadRows(file).find((row) => row.id === id)?.expected.dump;
  if (dump === undefined) {
    throw new Error(`${file}: no row "${id}" with a full dump`);
  }
  return dump;
}

/** The step rows of a `layered-phases.json` file whose last phase throws in the oracle. */
export function loadRefusalRows(file: string): RefusalRow[] {
  return allRows(file).filter(isRefusal) as unknown as RefusalRow[];
}

function readVerified(input: FileInput): string {
  const text = readFileSync(path.resolve(repoRoot(), input.path), JSON_ENCODING);
  const actual = createHash('sha256').update(text, JSON_ENCODING).digest('hex');
  if (actual !== input.sha256) {
    throw new Error(`${input.path}: sha256 is ${actual}, the row pins ${input.sha256}`);
  }
  return text;
}

function parseElkt(file: string, text: string): ElkNode {
  const { root, errors } = ElkGraphText.load(text);
  if (root === null || errors.length > 0) {
    throw new Error(`${file}: .elkt does not load cleanly (${String(errors.length)} errors)`);
  }
  return root;
}

/** The root ElkNode of a row's input, with layered registered. */
export function loadInput(input: PhaseInput): ElkNode {
  registerLayered();
  if ('elk' in input) {
    return ElkGraphJson.forGraph(typeof input.elk === 'string' ? input.elk : JSON.stringify(input.elk)).toElk();
  }
  const text = readVerified(input);
  return input.path.endsWith(ELKT_EXTENSION) ? parseElkt(input.path, text) : ElkGraphJson.forGraph(text).toElk();
}

function isC4(value: unknown): boolean {
  return isObject(value) && (typeof value.t === 'string' || 'ref' in value);
}

/**
 * Applies a C4 option map to the root through the metadata service: a tagged C4 value is decoded, a plain JSON value
 * is parsed by the option's own `parseValue` (the string form `.elkt` uses).
 */
export function applyOptions(root: ElkNode, options: Readonly<Record<string, unknown>>): void {
  const ctx = new Ctx({});
  for (const [id, value] of Object.entries(options)) {
    const data = LayoutMetaDataService.getInstance().getOptionData(id);
    if (isC4(value)) {
      root.setProperty(data ?? property(id), ctx.decode(value));
    } else if (data !== null) {
      root.setProperty(data, data.parseValue(String(value)));
    } else {
      throw new Error(`option ${id} is unknown to the metadata service`);
    }
  }
}

/**
 * The row's prepared root: the input, then the row's options set on the node the row imports (its `target`, else the
 * root), as the recorder does (`LayeredPhaseVectorsSteps.runPipeline`). B3
 * (SEPARATE_CONNECTED_COMPONENTS=false) arrives through `options` of the pipeline rows that carry it
 * (`LayeredPhaseVectorsRows.opts`); step rows have none and add none.
 */
export function prepareRoot(row: PhaseRow): ElkNode {
  const root = loadInput(row.input);
  applyOptions(findImportTarget(root, row.target ?? undefined), row.options);
  return root;
}

/**
 * `importGraph(targetId)` of the 7a replay: the transform over the root or the node with the target id. The graph's
 * positional paths and post-import dump are remembered for `phaseDump` and the step ops.
 */
export function importTarget(root: ElkNode, target: string | null): LGraph {
  const graph = new ElkGraphTransformer().importGraph(findImportTarget(root, target ?? undefined));
  // Code review: this dump is the `changed` baseline, so an outside element would be { class } here and { ref: 'x/..' } in
  // Ctx.encode, a spurious change. Revisit if an import leaves a property pointing outside the imported graph.
  recordImport(graph, assignPaths(graph), dumpLGraph(graph));
  return graph;
}

/** Imports a row's input with its options and dumps the result: the baseline of `phaseDump`. */
export function importRow(row: PhaseRow): ImportedRow {
  const graph = importTarget(prepareRoot(row), row.target);
  return { graph, importDump: importDumpOf(graph) };
}
