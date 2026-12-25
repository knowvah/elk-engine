// SPDX-License-Identifier: EPL-2.0
/**
 * `@knowvah/elk-engine/graphviz`: lay a graph out with Graphviz, through the same `layout` call as any ELK algorithm.
 *
 * This entry adds five algorithms: `org.eclipse.elk.graphviz.dot`, `org.eclipse.elk.graphviz.neato`,
 * `org.eclipse.elk.graphviz.fdp`, `org.eclipse.elk.graphviz.twopi` and `org.eclipse.elk.graphviz.circo`. In each, ELK
 * writes the graph as DOT text, Graphviz computes the positions, and ELK reads them back into the graph.
 *
 * The package contains no Graphviz. You supply it as a _runner_, a function that takes DOT text and returns Graphviz's
 * answer. **Nothing registers these algorithms by default**, not even `layout`: they exist only after you register a
 * {@link GraphvizMetaDataProvider} with your runner.
 *
 * ## Example
 *
 * This runner starts the `dot` program in Node.js, so Graphviz must be installed.
 *
 * ```ts
 * import { spawnSync } from 'node:child_process';
 * import { layout, LayoutMetaDataService } from '@knowvah/elk-engine';
 * import { GraphvizMetaDataProvider } from '@knowvah/elk-engine/graphviz';
 * import type { GraphvizRunner } from '@knowvah/elk-engine/graphviz';
 *
 * const runner: GraphvizRunner = (dot, command) => {
 *   const result = spawnSync('dot', ['-q', '-y', `-K${command}`], {
 *     input: dot,
 *     encoding: 'utf8',
 *     timeout: 10_000,
 *     killSignal: 'SIGKILL', // spawnSync waits until the process has ended, so end it for certain
 *     maxBuffer: 64 * 1024 * 1024, // the default of 1 MiB is too small for a large graph
 *   });
 *   if (result.error) throw result.error;
 *   const end = result.signal ?? `status ${result.status}`;
 *   if (result.status !== 0) throw new Error(result.stderr || `dot ended with ${end}`);
 *   return result.stdout;
 * };
 *
 * // Once, before the first layout.
 * LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
 *
 * const graph = await layout({
 *   id: 'root',
 *   layoutOptions: { 'elk.algorithm': 'org.eclipse.elk.graphviz.dot' },
 *   children: [
 *     { id: 'a', width: 30, height: 20 },
 *     { id: 'b', width: 30, height: 20 },
 *   ],
 *   edges: [{ id: 'e', sources: ['a'], targets: ['b'] }],
 * });
 * ```
 *
 * ## The runner
 *
 * The runner must answer as the command line `dot -q -y -K<command>` does when it reads the DOT text from standard
 * input. `-y` matters most: without it the layout comes out upside down.
 *
 * The runner is synchronous. It returns a string, never a `Promise`, and the library cannot interrupt it, so a runner
 * that starts a process sets its own timeout and its own limit on the output. To report a failure, throw an error with
 * a message: the layout then fails with a {@link GraphvizException} that has your error as its `cause` and the start of
 * your message in its own. {@link GraphvizRunner} has the full contract.
 *
 * To change the runner later, call `LayoutMetaDataService.unload()` and register a new provider. Without the
 * `unload()`, an algorithm name that a layout has already used (`dot` and `org.eclipse.elk.graphviz.dot` are two names)
 * keeps its old runner.
 *
 * ## Graphs that you do not trust
 *
 * A registration holds for the whole process, and the graph chooses its algorithms. Before you lay out graphs from
 * other people:
 *
 * - **Treat the DOT text as untrusted.** As in ELK, the `elk.font.name` of an edge label is written without escaping
 *   when the label also has an `elk.font.size`, so a `"` in it can add DOT attributes and statements of the author's
 *   choice, and DOT attributes can name files. Reject font names that contain a double quote or a backslash, and run
 *   Graphviz with few rights, for example in a sandbox.
 * - **Limit the work.** The runner is called once for each node with children that is laid out by a Graphviz algorithm,
 *   and each call blocks the thread. Check `elk.algorithm` against a list, limit the number of nodes, and run the
 *   layout in a worker or a process that you can end.
 * - **Do not send the error to the author.** The `message` and the `cause` of a {@link GraphvizException} can hold what
 *   Graphviz printed, host paths included.
 * - **Start Graphviz by its absolute path.** The example finds `dot` through `PATH`.
 *
 * ## Layout algorithm 'org.eclipse.elk.graphviz.dot' not found
 *
 * ```text
 * UnsupportedConfigurationException: Layout algorithm 'org.eclipse.elk.graphviz.dot' not found for Root Node root
 * ```
 *
 * **Cause.** The graph asks for a Graphviz algorithm, and no {@link GraphvizMetaDataProvider} is registered. Either
 * none was registered before the layout, or `LayoutMetaDataService.unload()` was called afterwards: it drops every
 * registration. If you did register one, two copies of the package may be loaded, each with its own registrations.
 *
 * **Fix.** Register a provider with your runner before the layout, and again after each `unload()`:
 *
 * ```ts
 * LayoutMetaDataService.getInstance().registerLayoutMetaDataProviders(new GraphvizMetaDataProvider(runner));
 * ```
 *
 * For two copies, `npm ls @knowvah/elk-engine` lists them: both entries must come from the same one.
 *
 * The same message with `neato`, `fdp`, `twopi` or `circo` has the same cause and the same fix.
 *
 * ## Nodes that contain nodes
 *
 * A node does not inherit `elk.algorithm` from its parent. A node with children and no algorithm of its own is laid out
 * by `org.eclipse.elk.layered`, so set the Graphviz algorithm on each of these nodes too. The exception is `dot` with
 * `elk.hierarchyHandling` set to `INCLUDE_CHILDREN`: `dot` then draws such a node as a cluster, in the same run as its
 * parent.
 *
 * ## Two short option names stop working
 *
 * ELK accepts the end of an option id as its name, if only one option ends so. The Graphviz options add a second
 * `epsilon` and a second `layerSpacingFactor`. After the registration these two short names are ignored, for the other
 * algorithms too: write `elk.stress.epsilon` and `elk.layered.edgeRouting.splines.sloppy.layerSpacingFactor`.
 *
 * @module graphviz
 */

import './core/options/CoreOptions.js';

export { GraphvizMetaDataProvider } from './alg/graphviz/layouter/GraphvizMetaDataProvider.js';
export { GraphvizException } from './alg/graphviz/layouter/GraphvizException.js';
export type { GraphvizRunner } from './alg/graphviz/layouter/GraphvizRunner.js';
