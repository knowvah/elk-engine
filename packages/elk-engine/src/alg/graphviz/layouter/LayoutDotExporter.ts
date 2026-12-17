// SPDX-License-Identifier: EPL-2.0
import { CoreOptions } from '../../../core/options/CoreOptions.js';
import { Direction } from '../../../core/options/Direction.js';
import { EdgeLabelPlacement } from '../../../core/options/EdgeLabelPlacement.js';
import { EdgeRouting } from '../../../core/options/EdgeRouting.js';
import { HierarchyHandling } from '../../../core/options/HierarchyHandling.js';
import type { EList } from '../../../emf/common/util/EList.js';
import type { ElkEdge } from '../../../graph/ElkEdge.js';
import type { ElkLabel } from '../../../graph/ElkLabel.js';
import type { ElkNode } from '../../../graph/ElkNode.js';
import * as Iterables from '../../../guava/Iterables.js';
import * as Float32 from '../../../java/lang/Float32.js';
import * as Int32 from '../../../java/lang/Int32.js';
import { d2i, roundToLong } from '../../../java/lang/JavaMath.js';
import { PROPERTY_RETURN_VALUE, unboxBoolean, unboxDouble } from '../../../java/lang/Unbox.js';
import type { Attribute } from '../dot/dot/Attribute.js';
import { AttributeType } from '../dot/dot/AttributeType.js';
import { DotFactory } from '../dot/dot/DotFactory.js';
import type { GraphvizModel } from '../dot/dot/GraphvizModel.js';
import type { Statement } from '../dot/dot/Statement.js';
import { Attributes } from '../dot/transform/Attributes.js';
import { Command } from '../dot/transform/Command.js';
import { DotExporter } from '../dot/transform/DotExporter.js';
import type { IDotTransformationData } from '../dot/transform/IDotTransformationData.js';
import { NeatoModel } from '../dot/transform/NeatoModel.js';
import { OverlapMode } from '../dot/transform/OverlapMode.js';
import { GraphvizMetaDataProvider } from './GraphvizMetaDataProvider.js';

/** The transformation data of the exporter: an ElkGraph source and a DOT target. */
type TransData = IDotTransformationData<ElkNode, GraphvizModel>;

/** Base factor for setting {@link Attributes.SIMPLEX_LIMIT} from the iterations limit (a Java `float`, `100.0f`). */
const NSLIMIT_BASE: number = Float32.fromDouble(100.0);

/** The holders whose `getProperty` result is unboxed (the null source of HotSpot's NullPointerException text). */
const ELK_NODE = 'org.eclipse.elk.graph.ElkNode';
const ELK_EDGE = 'org.eclipse.elk.graph.ElkEdge';
/** The DOT value the Java writes for the boolean graph attributes `concentrate` and `compound`. */
const DOT_TRUE = 'true';

/**
 * The locals of `setGraphAttributes` that its blocks share: the method is split into one method per block for the
 * 30-NLOC and CCN-10 limits, each block's statements in the Java's order (as `test/helpers/dot-layout-mimic.ts`).
 */
interface GraphAttributeScope {
  readonly command: Command;
  readonly parentNode: ElkNode;
  readonly graphAttrs: EList<Attribute>;
  readonly edgeAttrs: EList<Attribute>;
  /** The Java `Double spacing` after the defaulting `switch`, hence non-null. */
  readonly spacing: number;
  readonly transData: TransData;
}

/**
 * Specialized exporter for the Dot format that understands layout options.
 *
 * `setGraphAttributes` is split into private methods along its blocks (the `switch (command)` cases, the
 * `NEATO`/`FDP` iterations limit, the non-`DOT` overlap and packing, the edge routing); no block reorders a statement.
 *
 * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/LayoutDotExporter.java
 */
export class LayoutDotExporter extends DotExporter {
  /**
   * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/LayoutDotExporter.java
   */
  override transform(transData: TransData): void {
    // non-null: the provider sets the source graph before `transform` (the cast `DotExporter` makes too)
    const sourceGraph = transData.getSourceGraph() as ElkNode;
    const command = transData.getProperty(DotExporter.COMMAND);
    transData.setProperty(DotExporter.USE_EDGE_IDS, true);
    transData.setProperty(
      DotExporter.HIERARCHY,
      sourceGraph.getProperty(CoreOptions.HIERARCHY_HANDLING) === HierarchyHandling.INCLUDE_CHILDREN &&
        command === Command.DOT,
    );
    transData.setProperty(DotExporter.TRANSFORM_NODE_LAYOUT, sourceGraph.getProperty(CoreOptions.INTERACTIVE));
    transData.setProperty(DotExporter.TRANSFORM_EDGE_LAYOUT, false);
    transData.setProperty(DotExporter.TRANSFORM_NODE_LABELS, false);
    transData.setProperty(
      DotExporter.ADAPT_PORT_POSITIONS,
      sourceGraph.getProperty(GraphvizMetaDataProvider.ADAPT_PORT_POSITIONS),
    );
    super.transform(transData);
  }

  /**
   * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/LayoutDotExporter.java
   */
  protected override setGraphAttributes(statements: EList<Statement>, parentNode: ElkNode, transData: TransData): void {
    const command = transData.getProperty(DotExporter.COMMAND);
    const graphAttrStatement = DotFactory.eINSTANCE.createAttributeStatement();
    graphAttrStatement.setType(AttributeType.GRAPH);
    const graphAttrs = graphAttrStatement.getAttributes();
    statements.add(graphAttrStatement);

    this.setGeneralNodeAttributes(statements);
    const edgeAttrs = this.setGeneralEdgeAttributes(statements);

    // set minimal spacing
    let spacing: number | null = parentNode.getProperty(CoreOptions.SPACING_NODE_NODE);
    if (spacing === null || spacing < 0) {
      spacing = LayoutDotExporter.defaultSpacing(command);
    }
    const scope: GraphAttributeScope = { command, parentNode, graphAttrs, edgeAttrs, spacing, transData };
    LayoutDotExporter.setCommandAttributes(scope);
    if (command === Command.NEATO || command === Command.FDP) {
      LayoutDotExporter.setMaxiter(scope);
    }
    if (command !== Command.DOT) {
      LayoutDotExporter.setOverlapAndPack(scope);
    }
    LayoutDotExporter.setEdgeRouting(scope);

    // enable edge concentration
    if (unboxBoolean(parentNode.getProperty(GraphvizMetaDataProvider.CONCENTRATE), PROPERTY_RETURN_VALUE(ELK_NODE))) {
      graphAttrs.add(DotExporter.createAttribute(Attributes.CONCENTRATE, DOT_TRUE));
    }
  }

  /** The first `switch (command)` of `setGraphAttributes`: the spacing for a null or negative node spacing. */
  private static defaultSpacing(command: Command): number {
    switch (command) {
      case Command.CIRCO:
      case Command.FDP:
      case Command.NEATO:
        return DotExporter.DEF_SPACING_LARGE;
      case Command.TWOPI:
        return DotExporter.DEF_SPACING_XLARGE;
      default:
        return DotExporter.DEF_SPACING_SMALL;
    }
  }

  /** The second `switch (command)` of `setGraphAttributes` (no case for `INVALID`, as in the Java). */
  private static setCommandAttributes(s: GraphAttributeScope): void {
    switch (s.command) {
      case Command.DOT:
        LayoutDotExporter.setDotAttributes(s);
        break;
      case Command.TWOPI:
        s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.RANKSEP, s.spacing / DotExporter.DPI));
        break;
      case Command.CIRCO:
        s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.MINDIST, s.spacing / DotExporter.DPI));
        break;
      case Command.NEATO:
        LayoutDotExporter.setNeatoAttributes(s);
        break;
      case Command.FDP:
        s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.SPRING_CONSTANT, s.spacing / DotExporter.DPI));
        break;
      default:
        break;
    }
  }

  /** The `case DOT` block of `setGraphAttributes`. */
  private static setDotAttributes(s: GraphAttributeScope): void {
    s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.NODESEP, s.spacing / DotExporter.DPI));
    const rankSepFactor = unboxDouble(
      s.parentNode.getProperty(GraphvizMetaDataProvider.LAYER_SPACING_FACTOR),
      PROPERTY_RETURN_VALUE(ELK_NODE),
    );
    s.graphAttrs.add(
      DotExporter.createAttributeDouble(Attributes.RANKSEP, (rankSepFactor * s.spacing) / DotExporter.DPI),
    );
    // set layout direction
    LayoutDotExporter.setRankdir(s);
    // set iterations limit
    LayoutDotExporter.setIterationsLimit(s);
    // enable compound mode
    if (s.parentNode.getProperty(CoreOptions.HIERARCHY_HANDLING) === HierarchyHandling.INCLUDE_CHILDREN) {
      s.graphAttrs.add(DotExporter.createAttribute(Attributes.COMPOUND, DOT_TRUE));
    }
  }

  /** The layout direction `switch` of the `case DOT` block. */
  private static setRankdir(s: GraphAttributeScope): void {
    switch (s.parentNode.getProperty(CoreOptions.DIRECTION)) {
      case Direction.UP:
        s.graphAttrs.add(DotExporter.createAttribute(Attributes.RANKDIR, 'BT'));
        break;
      case Direction.LEFT:
        s.graphAttrs.add(DotExporter.createAttribute(Attributes.RANKDIR, 'RL'));
        break;
      case Direction.RIGHT:
        s.graphAttrs.add(DotExporter.createAttribute(Attributes.RANKDIR, 'LR'));
        break;
      default: // DOWN
        s.graphAttrs.add(DotExporter.createAttribute(Attributes.RANKDIR, 'TB'));
    }
  }

  /** The iterations limit of the `case DOT` block (`Double iterationsFactor`, null-checked before unboxing). */
  private static setIterationsLimit(s: GraphAttributeScope): void {
    const iterationsFactor: number | null = s.parentNode.getProperty(GraphvizMetaDataProvider.ITERATIONS_FACTOR);
    if (iterationsFactor !== null && iterationsFactor > 0) {
      s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.CROSSMIN_LIMIT, iterationsFactor));
      if (iterationsFactor < 1) {
        const simplexLimit = iterationsFactor * NSLIMIT_BASE;
        s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.SIMPLEX_LIMIT, simplexLimit));
      }
    }
  }

  /** The `case NEATO` block of `setGraphAttributes`. */
  private static setNeatoAttributes(s: GraphAttributeScope): void {
    s.edgeAttrs.add(DotExporter.createAttributeDouble(Attributes.EDGELEN, s.spacing / DotExporter.DPI));
    // configure initial placement of nodes
    let seed: number | null = s.parentNode.getProperty(CoreOptions.RANDOM_SEED);
    if (seed === null) {
      seed = 1;
    } else if (seed === 0) {
      seed = -1;
    } else if (seed < 0) {
      seed = Int32.neg(seed);
    }
    s.graphAttrs.add(DotExporter.createAttribute(Attributes.START, `random${String(seed)}`));
    // set epsilon value
    const epsilon: number | null = s.parentNode.getProperty(GraphvizMetaDataProvider.EPSILON);
    if (epsilon !== null && epsilon > 0) {
      s.graphAttrs.add(DotExporter.createAttributeDouble(Attributes.EPSILON, epsilon));
    }
    // set distance model
    const model = s.parentNode.getProperty(GraphvizMetaDataProvider.NEATO_MODEL);
    if (model !== NeatoModel.SHORTPATH) {
      s.graphAttrs.add(DotExporter.createAttribute(Attributes.NEATO_MODEL, model.literal()));
    }
  }

  /** The `NEATO`/`FDP` block of `setGraphAttributes`: set maximum number of iterations (`Integer maxiter`). */
  private static setMaxiter(s: GraphAttributeScope): void {
    const maxiter: number | null = s.parentNode.getProperty(GraphvizMetaDataProvider.MAXITER);
    if (maxiter !== null && maxiter > 0) {
      s.graphAttrs.add(DotExporter.createAttributeInt(Attributes.MAXITER, maxiter));
    }
  }

  /**
   * The non-`DOT` block of `setGraphAttributes`. `Math.round(spacing / 2)` is a `long` concatenated into the string:
   * `roundToLong`, so a spacing beyond 2^53 saturates as the JVM does; `spacing.intValue()` is `(int)`, `d2i`.
   */
  private static setOverlapAndPack(s: GraphAttributeScope): void {
    // enable or disable node overlap avoidance
    const mode = s.parentNode.getProperty(GraphvizMetaDataProvider.OVERLAP_MODE);
    if (mode !== OverlapMode.NONE) {
      s.graphAttrs.add(DotExporter.createAttribute(Attributes.OVERLAP, mode.literal()));
      s.graphAttrs.add(DotExporter.createAttribute(Attributes.SEP, `"+${String(roundToLong(s.spacing / 2))}"`));
    }
    // enable or disable connected component packing
    const pack: boolean | null = s.parentNode.getProperty(CoreOptions.SEPARATE_CONNECTED_COMPONENTS);
    if (s.command === Command.TWOPI || (pack !== null && pack)) {
      s.graphAttrs.add(DotExporter.createAttributeInt(Attributes.PACK, d2i(s.spacing)));
    }
  }

  /** The edge routing block of `setGraphAttributes`. */
  private static setEdgeRouting(s: GraphAttributeScope): void {
    const edgeRouting = s.parentNode.getProperty(CoreOptions.EDGE_ROUTING);
    let splineMode: string;
    switch (edgeRouting) {
      case EdgeRouting.POLYLINE:
        splineMode = 'polyline';
        break;
      case EdgeRouting.ORTHOGONAL:
        splineMode = 'ortho';
        break;
      default:
        splineMode = 'spline';
        s.transData.setProperty(DotExporter.USE_SPLINES, true);
    }
    s.graphAttrs.add(DotExporter.createAttribute(Attributes.SPLINES, splineMode));
  }

  /**
   * @see org.eclipse.elk.alg.graphviz.layouter/src/org/eclipse/elk/alg/graphviz/layouter/LayoutDotExporter.java
   */
  protected override setEdgeLabels(kedge: ElkEdge, attributes: EList<Attribute>, isVertical: boolean): void {
    super.setEdgeLabels(kedge, attributes, isVertical);
    // set label distance and angle
    if (
      Iterables.any(kedge.getLabels(), (label: ElkLabel) => {
        const elp = label.getProperty(CoreOptions.EDGE_LABELS_PLACEMENT);
        return elp === EdgeLabelPlacement.HEAD || elp === EdgeLabelPlacement.TAIL;
      })
    ) {
      const distance = unboxDouble(
        kedge.getProperty(GraphvizMetaDataProvider.LABEL_DISTANCE),
        PROPERTY_RETURN_VALUE(ELK_EDGE),
      );
      if (distance >= 0.0) {
        attributes.add(DotExporter.createAttributeDouble(Attributes.LABELDISTANCE, distance));
      }
      const angle = unboxDouble(
        kedge.getProperty(GraphvizMetaDataProvider.LABEL_ANGLE),
        PROPERTY_RETURN_VALUE(ELK_EDGE),
      );
      attributes.add(DotExporter.createAttributeDouble(Attributes.LABELANGLE, angle));
    }
  }
}
