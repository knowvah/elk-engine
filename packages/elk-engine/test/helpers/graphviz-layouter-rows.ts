// SPDX-License-Identifier: EPL-2.0
// The rows of test/golden/refs/java/graphviz-layouter.json and the setup that tools/vectors/GraphvizLayouterVectors.java
// gives each of them. Two suites replay them: GraphvizLayoutProvider.replay.test.ts with the recorded Graphviz answers,
// and packages/elk-graphviz with the answers of dot-engine (#254).
import { readFileSync } from 'node:fs';
import { LayoutMetaDataService } from '../../src/core/data/LayoutMetaDataService.js';
import { CoreOptions } from '../../src/core/options/CoreOptions.js';
import type { ElkEdge } from '../../src/graph/ElkEdge.js';
import type { ElkNode } from '../../src/graph/ElkNode.js';
import type { IPropertyHolder } from '../../src/graph/properties/IPropertyHolder.js';
import { ElkGraphText } from '../../src/graph/text/ElkGraphText.js';

const REF_URL = new URL('../golden/refs/java/graphviz-layouter.json', import.meta.url);
const VECTORS_URL = new URL('../../tools/vectors/', import.meta.url);
const SCENARIOS = 'dot-export-scenarios/';

export type Family = 'layout' | 'provider' | 'error';

export interface Thrown {
  readonly exception: string;
  readonly message: string | null;
}

export interface RowOption {
  readonly id: string;
  readonly value: string;
}

export interface Fixture {
  readonly mode: 'replay' | 'stderr' | 'empty' | 'garbage';
  readonly file: string | null;
}

export interface Call {
  readonly argv: readonly string[];
  readonly request: string;
  readonly fixture: Fixture;
}

export interface Row {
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

export interface Ref {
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

export const REF = parseRef(readFileSync(REF_URL, 'utf8'));

export function fixtureText(file: string): string {
  return readFileSync(new URL(file, VECTORS_URL), 'utf8');
}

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

/** The scenario of a row as the recorder hands it to the engine or the provider: loaded, with the row's options. */
export function prepare(row: Row): ElkNode {
  const root = load(row.scenario);
  setAll(root, row.options);
  for (const edge of edgesOf(root, [])) setAll(edge, row.edgeOptions);
  return root;
}

/** The recorder's `setAlgorithm`: the root and every node with children. */
export function setAlgorithm(node: ElkNode, algorithm: string): void {
  node.setProperty(CoreOptions.ALGORITHM, algorithm);
  for (const child of node.getChildren()) {
    if (!child.getChildren().isEmpty()) setAlgorithm(child, algorithm);
  }
}
