// SPDX-License-Identifier: EPL-2.0
import { AbstractLayoutProvider } from '../../../core/AbstractLayoutProvider.js';
import type { IElkProgressMonitor } from '../../../core/util/IElkProgressMonitor.js';
import { URI } from '../../../emf/common/util/URI.js';
import { ResourceImpl } from '../../../emf/ecore/resource/impl/ResourceImpl.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import { IllegalStateException } from '../../../java/lang/IllegalStateException.js';
import type { GraphvizModel } from '../dot/dot/GraphvizModel.js';
import { GraphvizDot } from '../dot/GraphvizDot.js';
import { Command } from '../dot/transform/Command.js';
import { DotExporter } from '../dot/transform/DotExporter.js';
import { DotTransformationData } from '../dot/transform/DotTransformationData.js';
import type { IDotTransformationData } from '../dot/transform/IDotTransformationData.js';
import { GraphvizException } from './GraphvizException.js';
import type { GraphvizRunner } from './GraphvizRunner.js';
import { GraphvizTool } from './GraphvizTool.js';
import { LayoutDotExporter } from './LayoutDotExporter.js';

/** The URI of the resource `writeDotGraph` serializes the model from. */
const OUTPUT_URI = 'output.graphviz_dot';

/**
 * The Java's message when Graphviz gave no graph, kept verbatim (D8) although the port has neither a timeout nor the
 * Eclipse preferences: the runner owns both, and an empty answer from it lands here.
 */
const NO_OUTPUT =
  'No output from the Graphviz process. Try increasing the timeout value in the Eclipse Diagram Layout preferences.';

/**
 * Layout provider for the Graphviz layout tool. The actual Graphviz layout that is applied is determined by the
 * parameter passed in the {@link initialize} method.
 *
 * Port-local: the constructor takes the {@link GraphvizRunner} that stands in for the Graphviz process (AD-17 point 2,
 * #177 option 1); the generated factories pass it on. Omitted (mission graphviz-layouter D9): the debug-mode tees and
 * files (`ForkedOutputStream`, `ForwardingInputStream`, `~/tmp/graphviz`, the `System.out` fallback), `serialCallNo`,
 * `myCallNo` and `debugFileBase`, the preference constants and the `Platform.isRunning()` read of
 * `PREF_GRAPHVIZ_REUSE_PROCESS` (always false outside Eclipse, so the cleanup mode is `STOP`, which has no process to
 * stop), and the injector with its `DotResourceSetProvider`: `GraphvizDot.serialize` and `GraphvizDot.load` stand in
 * for the Xtext resource set (graphviz-dot D5). `GraphvizTool.run` replaces `initialize()`, `input()` and `output()`
 * (D3): `writeDotGraph` returns the request it would write to the process, and `readDotGraph` runs Graphviz on it where
 * the Java reads `output()`, so a Graphviz error is raised inside the "Parse output" sub-task, as the Java's
 * `cleanup(Cleanup.ERROR)` there raises it.
 *
 * @author msp
 * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/GraphvizLayoutProvider.java
 */
export class GraphvizLayoutProvider extends AbstractLayoutProvider {
  /** command passed to the layouter. */
  #command: Command = Command.INVALID;
  /** the Graphviz process pool. */
  #graphvizTool: GraphvizTool | null = null;
  /** port-local: runs Graphviz in place of the process (D2). */
  readonly #runner: GraphvizRunner;

  /**
   * Creates a provider over the given runner; {@link initialize} selects the Graphviz layout.
   *
   * @param runner runs Graphviz on a DOT text (D2)
   */
  constructor(runner: GraphvizRunner) {
    super();
    this.#runner = runner;
  }

  /**
   * Selects the Graphviz command: `Command.valueOf(parameter)` (an unknown name throws before the command changes),
   * then the tool (an `INVALID` command throws in its constructor, after the command was set).
   *
   * @param parameter the name of a {@link Command} constant
   */
  override initialize(parameter: string): void {
    this.#command = Command.valueOf(parameter);
    this.#graphvizTool = new GraphvizTool(this.#command, this.#runner);
  }

  /** `graphvizTool.cleanup(Cleanup.STOP)` in the Java: there is no process to stop (D3). */
  override dispose(): void {
    // nothing to release: the runner owns the Graphviz process
  }

  override layout(parentNode: ElkNode, progressMonitor: IElkProgressMonitor): void {
    if (this.#command === Command.INVALID) {
      throw new IllegalStateException('The Graphviz layout provider is not initialized.');
    }
    progressMonitor.begin(`Graphviz layout (${this.#command.toString()})`, 2);
    if (parentNode.getChildren().isEmpty()) {
      // return if there is nothing in this node
      progressMonitor.done();
      return;
    }

    // create the dot exporter we'll be using
    const dotExporter: DotExporter = new LayoutDotExporter();

    // translate the KGraph to Graphviz and write to the process
    const transData: IDotTransformationData<ElkNode, GraphvizModel> = new DotTransformationData<
      ElkNode,
      GraphvizModel
    >();
    transData.setSourceGraph(parentNode);
    transData.setProperty(DotExporter.COMMAND, this.#command);

    dotExporter.transform(transData);
    const graphvizInput = transData.getTargetGraphs()[0] as GraphvizModel;
    const request = this.writeDotGraph(graphvizInput, progressMonitor.subTask(1)!);

    try {
      // read Graphviz output and apply layout information to the KGraph
      const graphvizOutput = this.readDotGraph(request, progressMonitor.subTask(1)!);
      transData.getTargetGraphs()[0] = graphvizOutput;
      dotExporter.transferLayout(transData);
    } finally {
      progressMonitor.done();
    }
  }

  /**
   * Serializes the Graphviz model as the Java writes it to the process: the model in a resource named
   * `output.graphviz_dot`, saved without formatting or validation, then one `'\n'`.
   *
   * @param graphvizModel Graphviz model to serialize
   * @param monitor a monitor to which progress is reported
   * @returns the text the Java writes to the process
   */
  private writeDotGraph(graphvizModel: GraphvizModel, monitor: IElkProgressMonitor): string {
    monitor.begin('Serialize model', 1);
    try {
      const resource = new ResourceImpl(URI.createURI(OUTPUT_URI));
      resource.getContents().add(graphvizModel);

      /* KIPRA-1498
       * We disable formatting and validation when saving the resource. Enabling it lead to
       * possible ConcurrentModificationExceptions in Xtext.
       */
      // Port: the Java passes save options to `resource.save`; `GraphvizDot.serialize` neither formats nor validates,
      // so there are no options to pass. The resource is kept so the model sits in one, as the Java's does
      // (`eResource()`), for the serializer's diagnostics (T7).
      return `${GraphvizDot.serialize(graphvizModel)}\n`;
    } finally {
      monitor.done();
    }
  }

  /**
   * Runs Graphviz on the request and parses its output.
   *
   * @param request the text {@link writeDotGraph} produced
   * @param monitor a monitor to which progress is reported
   * @returns an instance of the parsed graphviz model
   */
  private readDotGraph(request: string, monitor: IElkProgressMonitor): GraphvizModel {
    monitor.begin('Parse output', 1);
    // GraphvizTool.output(): `initialize` ran before any layout reaches this point (command is not INVALID)
    const graphvizTool = this.#graphvizTool!;
    const output = graphvizTool.run(request);

    // parse the output stream of the dot process
    const resource = GraphvizDot.load(output);

    // analyze errors and retrieve parse result
    if (resource.errors.length > 0) {
      // Code review: parse diagnostics are concatenated into the exception message
      // with no length cap (Java parity). Revisit if the runner can return output
      // from an untrusted source or the message is forwarded to an external log.
      let errorString = 'Errors in Graphviz output:';
      for (const diagnostic of resource.errors) {
        errorString += `\n${String(diagnostic.line)}: ${diagnostic.message}`;
      }
      throw new GraphvizException(errorString);
    }
    const graphvizModel = resource.model;
    if (graphvizModel === null || graphvizModel.getGraphs().isEmpty()) {
      // port-local: a runner throw with an empty message (read as an empty error stream) becomes the cause
      const cause = graphvizTool.emptyErrorCause();
      throw cause === undefined ? new GraphvizException(NO_OUTPUT) : new GraphvizException(NO_OUTPUT, cause);
    }

    monitor.done();
    return graphvizModel;
  }
}
