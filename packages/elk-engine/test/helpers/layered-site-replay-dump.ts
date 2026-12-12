// SPDX-License-Identifier: EPL-2.0
// `dumpLGraph` (layered-framework-replay.ts) with one value written differently: a property whose value is an LGraph
// element OUTSIDE the dumped graph (one with no positional path; today an `LEdge` or `LNode`) is
// `{ ref: 'x/<kind><k>' }`, the name `Ctx.pathOf` gives it, where `dumpLGraph` writes `{ class: '<simple name>' }`.
//
// No recorder writes that form in a dump: each records `{ class: '<Java class name>' }`, which the comparisons read as
// equal to both TypeScript forms. The module stays for the tree dump only (layered-compound-replay-dump.ts, its one
// importer), because layered-compound-replay-mutation.test.ts picks the sites it perturbs by the `x/` refs of the
// replayed tree (issue #144). Every other value is encoded by `dumpLGraph` itself; a new suite must use `dumpLGraph`.
import type { LGraph } from '../../src/alg/layered/graph/LGraph.js';
import { LGraphElement } from '../../src/alg/layered/graph/LGraphElement.js';
import { dumpLGraph, type EncodedValue, type LGraphDump, type Properties } from './layered-framework-replay.js';
import { assignPaths } from './layered-site-replay-args.js';
import { Ctx } from './layered-site-replay-context.js';

type Obj = Record<string, unknown>;

function liveValues(element: LGraphElement): ReadonlyMap<string, unknown> {
  const entries = [...(element.getAllProperties() as Iterable<[{ getId(): string }, unknown]>)];
  return new Map(entries.map(([property, value]) => [property.getId(), value]));
}

const isRef = (encoded: EncodedValue): boolean => encoded !== null && 'ref' in encoded;

/** Rewrites the values of one dumped element that are LGraph elements without a path (`dumpLGraph` wrote no `ref`). */
function patchProperties(node: Obj, ctx: Ctx, byPath: ReadonlyMap<string, object>): void {
  const element = byPath.get(node.path as string) as LGraphElement | undefined;
  const properties = node.properties as Record<string, Properties[string]> | undefined;
  if (element === undefined || properties === undefined) {
    return;
  }
  const live = liveValues(element);
  for (const [id, encoded] of Object.entries(properties)) {
    if (!live.has(id)) {
      throw new Error(`property ${id} is not set on the dumped element ${String(node.path)}`);
    }
    const value = live.get(id);
    if (value instanceof LGraphElement && !isRef(encoded)) {
      properties[id] = { ref: ctx.pathOf(value) };
    }
  }
}

function patch(node: unknown, ctx: Ctx, byPath: ReadonlyMap<string, object>): void {
  if (Array.isArray(node)) {
    node.forEach((child) => patch(child, ctx, byPath));
  } else if (node !== null && typeof node === 'object') {
    if (typeof (node as Obj).path === 'string') {
      patchProperties(node as Obj, ctx, byPath);
    }
    Object.values(node).forEach((child) => patch(child, ctx, byPath));
  }
}

/** `dumpLGraph` of the graph and its nested graphs, with every outside element named `x/<kind><k>` (see the header). */
export function dumpWithOutsideRefs(graph: LGraph): LGraphDump {
  const dump = dumpLGraph(graph);
  const paths = assignPaths(graph);
  const ctx = new Ctx({});
  ctx.bindAll(paths);
  patch(dump, ctx, new Map([...paths].map(([element, path]) => [path, element])));
  return dump;
}
