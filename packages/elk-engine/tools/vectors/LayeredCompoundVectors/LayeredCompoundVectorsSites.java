// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 7 of the recorder tools/vectors/LayeredCompoundVectors.java (issue #143):
// group sites, the evidence rows, the monitor work, the file build and the plan dump.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.testing.TestController;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.elk.core.util.IElkProgressMonitor;
import org.eclipse.elk.core.util.LoggedGraph;

abstract class LayeredCompoundVectorsSites extends LayeredCompoundVectorsFamilies {

    // Group sites (T14, H2, H8, H12, F12 shape): one row per scenario of plans/layered-compound/unreached.md (see the header)

    static final String SITE_0 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"pn","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"NORTH"},"labels":[{"text":"lp","width":20,"height":10}]}],"edges":[{"id":"ei","sources":["pn"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["pn"]}]}""";
    static final String SITE_1 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true","portConstraints":"FIXED_SIDE"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"p2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"p3","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"ei1","sources":["p1"],"targets":["x"]},{"id":"ei2","sources":["x"],"targets":["p3"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["p1"]},{"id":"e2","sources":["p2"],"targets":["b"]},{"id":"e3","sources":["p1"],"targets":["p3"],"layoutOptions":{"insideSelfLoops.yo":"true"}},{"id":"e4","sources":["p1"],"targets":["p2"]},{"id":"e5","sources":["p2"],"targets":["p3"]}]}""";
    static final String SITE_2 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"}}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["x"],"targets":["b"]}]}""";
    static final String SITE_3 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b1","x":0,"y":0,"width":30,"height":30},{"id":"b2","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["b1"]},{"id":"e2","sources":["xp"],"targets":["b2"]}]}""";
    static final String SITE_4 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}]}],"ports":[{"id":"cp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"cq","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["x"],"targets":["cp"]},{"id":"e2","sources":["y"],"targets":["cp"]},{"id":"e3","sources":["cq"],"targets":["x"]},{"id":"e4","sources":["cq"],"targets":["y"]},{"id":"e5","sources":["a"],"targets":["cq"]}]}""";
    static final String SITE_5 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"edges":[{"id":"ei","sources":["x"],"targets":["y"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN","unnecessaryBendpoints":"true"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]},{"id":"e2","sources":["y"],"targets":["b"]}]}""";
    static final String SITE_6 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"edges":[{"id":"ei","sources":["x"],"targets":["y"]}]}],"layoutOptions":{"elk.direction":"DOWN","hierarchyHandling":"INCLUDE_CHILDREN","unnecessaryBendpoints":"true"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]},{"id":"e2","sources":["y"],"targets":["b"]}]}""";
    static final String SITE_7 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"nodeSize.constraints":"[PORTS]","nodeSize.options":"[DEFAULT_MINIMUM_SIZE]"}}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]}]}""";
    static final String SITE_8 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"nodeSize.constraints":"[MINIMUM_SIZE]","nodeSize.options":"[]","nodeSize.minimum":"(200, 150)"}}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]}]}""";
    static final String SITE_9 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"d","x":0,"y":0,"width":30,"height":30},{"id":"f","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30},{"id":"z","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"w1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"w2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"e1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"e2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"i1","sources":["w1"],"targets":["y"]},{"id":"i2","sources":["w2"],"targets":["x"]},{"id":"i3","sources":["x"],"targets":["e1"]},{"id":"i4","sources":["y"],"targets":["e2"]},{"id":"i5","sources":["x"],"targets":["z"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN","crossingMinimization.strategy":"NONE","greedySwitchHierarchical.type":"TWO_SIDED"},"edges":[{"id":"o1","sources":["a"],"targets":["w1"]},{"id":"o2","sources":["b"],"targets":["w2"]},{"id":"o3","sources":["e1"],"targets":["d"]},{"id":"o4","sources":["e2"],"targets":["f"]}]}""";
    static final String SITE_10 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"d","x":0,"y":0,"width":30,"height":30},{"id":"f","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30},{"id":"z","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"w1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"w2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"e1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"e2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"i1","sources":["w1"],"targets":["y"]},{"id":"i2","sources":["w2"],"targets":["x"]},{"id":"i3","sources":["x"],"targets":["e1"]},{"id":"i4","sources":["y"],"targets":["e2"]},{"id":"i5","sources":["x"],"targets":["z"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN","considerModelOrder.strategy":"NODES_AND_EDGES","considerModelOrder.crossingCounterNodeInfluence":"0.5"},"edges":[{"id":"o1","sources":["a"],"targets":["w1"]},{"id":"o2","sources":["b"],"targets":["w2"]},{"id":"o3","sources":["e1"],"targets":["d"]},{"id":"o4","sources":["e2"],"targets":["f"]}]}""";
    static final String SITE_11 = """
{"id":"root","children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c1","children":[{"id":"p","x":0,"y":0,"width":30,"height":30},{"id":"c2","children":[{"id":"q","x":0,"y":0,"width":30,"height":30},{"id":"c3","children":[{"id":"z","x":0,"y":0,"width":30,"height":30},{"id":"w","x":0,"y":0,"width":30,"height":30}],"x":0,"y":0,"width":30,"height":30,"edges":[{"id":"ec3","sources":["z"],"targets":["w"]}]}],"x":0,"y":0,"width":30,"height":30,"edges":[{"id":"m3","sources":["q"],"targets":["z"]}]}],"x":0,"y":0,"width":30,"height":30,"edges":[{"id":"m1","sources":["p"],"targets":["w"]},{"id":"m2","sources":["q"],"targets":["p"]}]}],"layoutOptions":{"elk.direction":"RIGHT","crossingMinimization.hierarchicalSweepiness":"0.1","hierarchyHandling":"INCLUDE_CHILDREN","considerModelOrder.strategy":"NODES_AND_EDGES","considerModelOrder.crossingCounterNodeInfluence":"0.5"},"x":0,"y":0,"width":0,"height":0,"edges":[{"id":"r1","sources":["a"],"targets":["z"]},{"id":"r2","sources":["w"],"targets":["a"]}]}""";
    static final String SITE_12 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"cm","x":0,"y":0,"width":30,"height":20,"layoutOptions":{"commentBox":"true"}},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"pc","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"ei1","sources":["p1"],"targets":["x"]},{"id":"ei2","sources":["x"],"targets":["y"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["p1"]},{"id":"ec","sources":["cm"],"targets":["pc"]}]}""";
    static final String SITE_13 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"cm","x":0,"y":0,"width":30,"height":20,"layoutOptions":{"commentBox":"true"}},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"pc","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"p2","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"ei1","sources":["p1"],"targets":["x"]},{"id":"ei2","sources":["x"],"targets":["y"]},{"id":"ei3","sources":["y"],"targets":["p2"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["p1"]},{"id":"ec","sources":["cm"],"targets":["pc"]},{"id":"e2","sources":["p2"],"targets":["b"]}]}""";
    static final String SITE_14 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"nodePlacement.favorStraightEdges":"false","highDegreeNodes.treatment":"true","spacing.edgeEdge":"1","nodePlacement.networkSimplex.nodeFlexibility.default":"NODE_SIZE","nodePlacement.networkSimplex.nodeFlexibility.recomputeNodePlacement":"BRANDES_KOEPF"},"edges":[{"id":"ei","sources":["x"],"targets":["y"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN","spacing.edgeEdge":"1"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]},{"id":"e2","sources":["y"],"targets":["b"]}]}""";
    static final String SITE_15 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true","portConstraints":"FIXED_SIDE"},"ports":[{"id":"pn","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"NORTH"}}],"edges":[{"id":"i1","sources":["pn"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["pn"]},{"id":"loop","sources":["pn"],"targets":["pn"],"layoutOptions":{"insideSelfLoops.yo":"true"}}]}""";
    static final String SITE_16 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true","portConstraints":"FIXED_SIDE"},"ports":[{"id":"pn","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"SOUTH"}}],"edges":[{"id":"i1","sources":["pn"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["pn"]},{"id":"loop","sources":["pn"],"targets":["pn"],"layoutOptions":{"insideSelfLoops.yo":"true"}}]}""";
    static final String SITE_17 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}]}],"ports":[{"id":"cp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"cq","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["x"],"targets":["cp"]},{"id":"e2","sources":["y"],"targets":["cp"]},{"id":"e3","sources":["cq"],"targets":["x"]},{"id":"e4","sources":["cq"],"targets":["y"]},{"id":"e5","sources":["a"],"targets":["cq"]}]}""";
    static final String SITE_18 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"nodeSize.fixedGraphSize":"true","nodeSize.constraints":"[MINIMUM_SIZE]","nodeSize.minimum":"(200, 150)"}}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["x"]}]}""";

    static final String[][] SITE_ROWS = {
        {"CompoundGraphPreprocessor/portLabelNorth", "run", SITE_0},
        {"CompoundGraphPreprocessor/insideSelfLoopFlow", "run", SITE_1},
        {"CompoundGraphPreprocessor/fixedSideOut", "run", SITE_2},
        {"CompoundGraphPreprocessor/deepOutMerged", "run", SITE_3},
        {"CompoundGraphPreprocessor/deepToParentPort", "run", SITE_4},
        {"CompoundGraphPostprocessor/unnecessaryBendpoints/RIGHT", "run", SITE_5},
        {"CompoundGraphPostprocessor/unnecessaryBendpoints/DOWN", "run", SITE_6},
        {"HierarchicalNodeResizingProcessor/defaultMinimum", "run", SITE_7},
        {"HierarchicalNodeResizingProcessor/minimumWithoutDefault", "run", SITE_8},
        {"ElkLayered/childStrategyThrow", "throws", SITE_9},
        {"LayerSweepCrossingMinimizer/modelOrderCounterTopDown", "run", SITE_10},
        {"LayerSweepCrossingMinimizer/modelOrderCounterBottomUp", "run", SITE_11},
        {"CommentPreprocessor/hierarchicalPortDummy/lone", "run", SITE_12},
        {"CommentPreprocessor/hierarchicalPortDummy/shared", "run", SITE_13},
        {"GraphConfigurator/levelOptions", "run", SITE_14},
        {"OrthogonalEdgeRouter/extPortSelfLoop/north", "run", SITE_15},
        {"OrthogonalEdgeRouter/extPortSelfLoop/south", "run", SITE_16},
        {"JsonDebugUtil/loggedCompound", "logged", SITE_17},
        {"HierarchicalNodeResizingProcessor/fixedGraphSize", "run", SITE_18}
    };

    // Evidence rows (issue #60, compound-mutant-rows): graphs on which a recorded field observes a statement that earlier rows reach without
    // observing it (one-token mutants of the port survived every row; see the header, "Group sites", for what each graph is for). A separate
    // array, read LAST by siteSpecs, so that no earlier row changes or moves.

    static final String EVIDENCE_0 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a1","x":0,"y":0,"width":30,"height":30},{"id":"a2","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a1"],"targets":["xp"]},{"id":"e2","sources":["a2"],"targets":["xp"]}]}""";
    static final String EVIDENCE_1 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b1","x":0,"y":0,"width":30,"height":30},{"id":"b2","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}],"layoutOptions":{"mergeHierarchyEdges":"false"}}],"layoutOptions":{"mergeHierarchyEdges":"false"}}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["b1"]},{"id":"e2","sources":["xp"],"targets":["b2"]}]}""";
    static final String EVIDENCE_2 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}]}],"ports":[{"id":"cp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["b"]},{"id":"e2","sources":["xp"],"targets":["cp"]}]}""";
    static final String EVIDENCE_3 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}]}],"ports":[{"id":"cp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["cp"]},{"id":"e2","sources":["xp"],"targets":["b"]}]}""";
    static final String EVIDENCE_4 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}]}],"ports":[{"id":"cq","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["xp"]},{"id":"e2","sources":["cq"],"targets":["xp"]}]}""";
    static final String EVIDENCE_5 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}]}],"ports":[{"id":"cq","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["cq"],"targets":["xp"]},{"id":"e2","sources":["a"],"targets":["xp"]}]}""";
    static final String EVIDENCE_6 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4},{"id":"p2","x":0,"y":0,"width":4,"height":4}],"edges":[{"id":"i1","sources":["p1"],"targets":["x"]},{"id":"i2","sources":["x"],"targets":["p1"]},{"id":"i3","sources":["x"],"targets":["p2"]},{"id":"i4","sources":["p2"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"loop","sources":["p1"],"targets":["p2"],"layoutOptions":{"insideSelfLoops.yo":"true"}}]}""";
    static final String EVIDENCE_7 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4},{"id":"p2","x":0,"y":0,"width":4,"height":4}],"edges":[{"id":"i1","sources":["p1"],"targets":["x"]},{"id":"i2","sources":["x"],"targets":["p1"]},{"id":"i3","sources":["x"],"targets":["p2"]},{"id":"i4","sources":["p2"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"loop","sources":["p1"],"targets":["p2"]}]}""";
    static final String EVIDENCE_8 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4},{"id":"p2","x":0,"y":0,"width":4,"height":4}],"edges":[{"id":"i1","sources":["p1"],"targets":["x"]},{"id":"i2","sources":["x"],"targets":["p1"]},{"id":"i3","sources":["x"],"targets":["p2"]},{"id":"i4","sources":["p2"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"loop","sources":["p1"],"targets":["p2"],"layoutOptions":{"insideSelfLoops.yo":"true"}}]}""";
    static final String EVIDENCE_9 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4},{"id":"p2","x":0,"y":0,"width":4,"height":4}],"edges":[{"id":"i1","sources":["p1"],"targets":["x"]},{"id":"i2","sources":["x"],"targets":["p1"]},{"id":"i3","sources":["x"],"targets":["p2"]},{"id":"i4","sources":["p2"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"loop","sources":["p2"],"targets":["p1"],"layoutOptions":{"insideSelfLoops.yo":"true"}}]}""";
    static final String EVIDENCE_10 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"insideSelfLoops.activate":"true"},"ports":[{"id":"p1","x":0,"y":0,"width":4,"height":4},{"id":"p2","x":0,"y":0,"width":4,"height":4}],"edges":[{"id":"i1","sources":["p1"],"targets":["x"]},{"id":"i2","sources":["x"],"targets":["p1"]},{"id":"i3","sources":["x"],"targets":["p2"]},{"id":"i4","sources":["p2"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"loop","sources":["p2"],"targets":["p1"]}]}""";
    static final String EVIDENCE_11 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"a","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"pw","x":0,"y":0,"width":4,"height":10,"layoutOptions":{"port.side":"WEST"}},{"id":"pn","x":0,"y":0,"width":10,"height":4,"layoutOptions":{"port.side":"NORTH"}}],"edges":[{"id":"i1","sources":["pw"],"targets":["x"]},{"id":"i2","sources":["pn"],"targets":["x"]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["a"],"targets":["pw"]},{"id":"e2","sources":["a"],"targets":["pn"]}]}""";
    static final String EVIDENCE_12 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b1","x":0,"y":0,"width":30,"height":30},{"id":"b2","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]},{"id":"z","x":0,"y":0,"width":30,"height":30}],"edges":[{"id":"i1","sources":["x"],"targets":["z"]}]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["b1"],"layoutOptions":{"elk.edge.thickness":"1"}},{"id":"e2","sources":["xp"],"targets":["b2"],"layoutOptions":{"elk.edge.thickness":"3"}}]}""";
    static final String EVIDENCE_13 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(300, 250)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"ce","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"cs","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"SOUTH"}}],"edges":[{"id":"e1","sources":["x"],"targets":["y"]},{"id":"e2","sources":["y"],"targets":["ce"]},{"id":"e3","sources":["y"],"targets":["cs"]}]}],"layoutOptions":{"elk.direction":"RIGHT","crossingMinimization.strategy":"NONE","crossingMinimization.greedySwitch.type":"OFF"},"edges":[]}""";
    static final String EVIDENCE_14 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"cw","x":0,"y":0,"width":30,"height":30,"children":[{"id":"cwx","x":0,"y":0,"width":30,"height":30},{"id":"cwy","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(300, 1)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"cwe","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"cwe1","sources":["cwx"],"targets":["cwy"]},{"id":"cwe2","sources":["cwy"],"targets":["cwe"]}]}],"layoutOptions":{"elk.direction":"RIGHT","crossingMinimization.strategy":"NONE","crossingMinimization.greedySwitch.type":"OFF"},"edges":[]}""";
    static final String EVIDENCE_15 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"ch","x":0,"y":0,"width":30,"height":30,"children":[{"id":"chx","x":0,"y":0,"width":30,"height":30},{"id":"chy","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(1, 250)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"chs","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"SOUTH"}}],"edges":[{"id":"che1","sources":["chx"],"targets":["chy"]},{"id":"che2","sources":["chy"],"targets":["chs"]}]}],"layoutOptions":{"elk.direction":"RIGHT","crossingMinimization.strategy":"NONE","crossingMinimization.greedySwitch.type":"OFF"},"edges":[]}""";

    static final String[][] EVIDENCE_ROWS = {
        {"CompoundGraphPreprocessor/mergeInDeep", "run", EVIDENCE_0},
        {"CompoundGraphPreprocessor/mergeOffOut", "run", EVIDENCE_1},
        {"CompoundGraphPreprocessor/outThenParent", "run", EVIDENCE_2},
        {"CompoundGraphPreprocessor/parentThenOut", "run", EVIDENCE_3},
        {"CompoundGraphPreprocessor/inThenParent", "run", EVIDENCE_4},
        {"CompoundGraphPreprocessor/parentThenIn", "run", EVIDENCE_5},
        {"CompoundGraphPreprocessor/flowInside", "run", EVIDENCE_6},
        {"CompoundGraphPreprocessor/flowPlain", "run", EVIDENCE_7},
        {"CompoundGraphPreprocessor/flowYoInactive", "run", EVIDENCE_8},
        {"CompoundGraphPreprocessor/flowInsideRev", "run", EVIDENCE_9},
        {"CompoundGraphPreprocessor/flowPlainRev", "run", EVIDENCE_10},
        {"HierarchicalNodeResizingProcessor/nonSquarePort", "run", EVIDENCE_11},
        {"CompoundGraphPreprocessor/mergedThickness", "run", EVIDENCE_12},
        {"HierarchicalNodeResizingProcessor/resizerTopLevelChild", "run", EVIDENCE_13},
        {"HierarchicalNodeResizingProcessor/resizerTopLevelWidth", "run", EVIDENCE_14},
        {"HierarchicalNodeResizingProcessor/resizerTopLevelHeight", "run", EVIDENCE_15},
        {"ElkLayered/recursiveWork", "worked", SITE_2}
    };

    /** The smallest of the three inputs of the hierarchical SPLINES throw (tickets 040, 160, 701; SplineSegment.java:247, the "ORACLE THROWS" of
     * the T1 recording). A probe of all three, both directions, threw the same exception from the same frame, so one input is recorded. */
    static final List<String> SPLINE_THROW_MODELS = List.of("ticket-040_includeChildrenWithFixedOrder");

    /** A compound node c whose port p (no explicit side: the importer derives it from the position) has a cross-hierarchy edge on both sides. */
    static String fixedPortGraph(String portConstraints) {
        return "{\"id\":\"root\",\"children\":[{\"id\":\"a\",\"width\":30,\"height\":30},{\"id\":\"c\",\"width\":30,\"height\":30,"
                + "\"children\":[{\"id\":\"x\",\"width\":30,\"height\":30}],\"layoutOptions\":{\"portConstraints\":\"" + portConstraints + "\"},"
                + "\"ports\":[{\"id\":\"p\",\"x\":0,\"y\":13,\"width\":4,\"height\":4}],"
                + "\"edges\":[{\"id\":\"ei\",\"sources\":[\"p\"],\"targets\":[\"x\"]}]}],"
                + "\"layoutOptions\":{\"elk.direction\":\"RIGHT\",\"hierarchyHandling\":\"INCLUDE_CHILDREN\"},"
                + "\"edges\":[{\"id\":\"e1\",\"sources\":[\"a\"],\"targets\":[\"p\"]}]}";
    }

    static void site(List<Spec> out, String id, String mode, String path, String elk) {
        out.add(new Spec("sites/" + id, "sites", path, path == null ? () -> ElkGraphJson.forGraph(elk).toElk() : null, null,
                new TreeMap<>(), null, null, mode));
    }

    static void siteSpecs(List<Spec> out, List<ModelFile> files) {
        for (String[] r : SITE_ROWS) {
            site(out, r[0], r[1], null, r[2]);
        }
        for (String m : SPLINE_THROW_MODELS) {
            for (String d : List.of("DOWN", "UP")) {
                String elk = withLevelOptions(model(files, m).rel(), fopts("DIRECTION", direction(d), "EDGE_ROUTING", routing("SPLINES")));
                site(out, "SplineSegment/anchorYWithoutPortCoordinate/" + d, "throws", null, elk);
            }
        }
        site(out, "ElkGraphImporter/selfLoopInCompoundNode", "throws", model(files, "ticket-425_selfLoopInCompoundNode").rel(), null);
        for (String pc : List.of("FIXED_RATIO", "FIXED_POS")) {
            site(out, "CompoundGraphPreprocessor/hierarchicalPort" + pc, "either", null, fixedPortGraph(pc));
        }
        for (String[] r : EVIDENCE_ROWS) {
            site(out, r[0], r[1], null, r[2]);
        }
    }

    /** A sites row: modes "run" (the engine run completes), "logged" (as run, under a monitor with logging on), "worked" (as run, under a
     * monitor that records the work of every begin), "throws" (the run throws
     * inside ELK: expected = { throws }) and "either" (records whichever happens). A throw outside "throws" / "either" is an oracle throw
     * (the row is not recorded, as in the other groups). */
    static Result runSite(Spec s, ElkNode root) {
        try {
            Result r = runSiteLayout(s, root);
            if (s.mode().equals("throws")) {
                throw new LayeredCompoundVectors.Bug("row " + s.id() + ": the oracle run completes, a throw row is expected");
            }
            return r;
        } catch (RuntimeException e) {
            StackTraceElement frame = elkFrame(e);
            if (frame == null || !(s.mode().equals("throws") || s.mode().equals("either"))) {
                throw e;
            }
            Map<String, Object> thrown = new LinkedHashMap<>();
            thrown.put("class", e.getClass().getName());
            thrown.put("message", e.getMessage());
            thrown.put("frame", frame.getFileName() + ":" + frame.getLineNumber());
            return new Result(single("throws", thrown), null);
        }
    }

    /** As runScenario, with a logging monitor in mode "logged" and expected.logged added, and under a WorkRecorder in mode "worked", with
     * expected.work added. */
    static Result runSiteLayout(Spec s, ElkNode root) {
        currentRow = s.id();
        s.options().forEach((id, c4) -> setProperty(root, id, c4));
        checkSeeds(root);
        BasicProgressMonitor monitor = s.mode().equals("worked") ? new WorkRecorder() : new BasicProgressMonitor();
        if (s.mode().equals("logged")) {
            monitor.withLogging(true);
        }
        StopRecorder recorder = new StopRecorder();
        Map<String, Object> plans = layoutOnce(s, root, monitor, recorder);
        if (recorder.stops.isEmpty()) {
            throw new LayeredCompoundVectors.Bug("row " + s.id() + ": the run made no compound layout (no hierarchical stop)");
        }
        Map<String, Object> expected = new LinkedHashMap<>();
        expected.put("layout", new Raw(export(root)));
        expected.put("plans", plans);
        expected.put("stops", recorder.stops.size());
        expected.put("tree", recorder.stops.get(recorder.stops.size() - 1).get("tree"));
        if (s.mode().equals("logged")) {
            expected.put("logged", logged(monitor));
        }
        if (s.mode().equals("worked")) {
            List<Object> work = new ArrayList<>();
            collectWork(monitor, work);
            expected.put("work", work);
        }
        return new Result(expected, null);
    }

    // The monitor work of mode "worked" (issue #60): see the header, "Group sites"

    /** Keeps the task name and the total work its begin was given, and makes sub-monitors of its own kind. */
    static final class WorkRecorder extends BasicProgressMonitor {
        String task;
        float work;

        @Override
        protected void doBegin(String name, float newTotalWork, boolean topInstance, int maxHierarchyLevels) {
            task = name;
            work = newTotalWork;
        }

        /** As BasicProgressMonitor.doSubTask, for a monitor without logging, log persistence or execution times. */
        @Override
        protected BasicProgressMonitor doSubTask(float subWork, int maxHierarchyLevels) {
            return new WorkRecorder().withMaxHierarchyLevels(maxHierarchyLevels > 0 ? maxHierarchyLevels - 1 : maxHierarchyLevels);
        }
    }

    /** expected.work: { task, work } of every monitor of the tree that began, depth first, sub-monitors in creation order. */
    static void collectWork(IElkProgressMonitor m, List<Object> out) {
        WorkRecorder w = (WorkRecorder) m;
        if (w.task != null) {
            if (w.work != (int) w.work) {
                throw new LayeredCompoundVectors.Bug("row " + currentRow + ": the work of task " + w.task + " is not an int: " + w.work);
            }
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("task", w.task);
            entry.put("work", (int) w.work);
            out.add(entry);
        }
        for (IElkProgressMonitor child : m.getSubMonitors()) {
            collectWork(child, out);
        }
    }

    // The logged graphs of a monitor tree: copied from tools/vectors/LayeredLabelsVectors.java (7f2, T1: collectLogged, logged)

    static void collectLogged(IElkProgressMonitor m, List<LoggedGraph> out) {
        List<LoggedGraph> own = m.getLoggedGraphs();
        if (own != null) {
            out.addAll(own);
        }
        for (IElkProgressMonitor child : m.getSubMonitors()) {
            collectLogged(child, out);
        }
    }

    /** expected.logged: { tags, dot, json } over the monitor tree, depth first (see the header, "Group sites"). */
    static Map<String, Object> logged(IElkProgressMonitor root) {
        List<LoggedGraph> graphs = new ArrayList<>();
        collectLogged(root, graphs);
        List<Object> tags = new ArrayList<>(), dot = new ArrayList<>(), json = new ArrayList<>(), jsonTags = new ArrayList<>();
        for (LoggedGraph g : graphs) {
            switch (g.getGraphType()) {
                case DOT -> {
                    tags.add(g.getTag());
                    dot.add(g.getGraph());
                }
                case JSON -> {
                    jsonTags.add(g.getTag());
                    json.add(g.getGraph());
                }
                default -> throw new LayeredCompoundVectors.Bug("row " + currentRow + ": a logged graph of type " + g.getGraphType());
            }
        }
        if (!tags.equals(jsonTags)) {
            throw new LayeredCompoundVectors.Bug("row " + currentRow + ": the logged DOT and JSON graphs do not pair up by tag");
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("tags", tags);
        m.put("dot", dot);
        m.put("json", json);
        return m;
    }

    // Building the file

    static final boolean MARKERS = System.getenv("COMPOUND_MARKERS") != null;
    static final String FILTER = System.getenv("COMPOUND_FILTER");
    static final String GROUPS = "full,models,scenarios,sites";
    static final Map<String, Integer> FAMILY_ROWS = new TreeMap<>();
    static final Set<String> STOP_KINDS = new TreeSet<>();

    /** The rows of a models spec: one per stop, id models/<model>/<n>-<level path>-<SimpleClassName>/<variant> (spec.stop = model, spec.mode = variant). */
    @SuppressWarnings("unchecked")
    static List<Row> stopRows(Spec s, Result first, Map<String, Object> input) {
        List<Row> rows = new ArrayList<>();
        for (Object o : (List<Object>) first.expected().get("stops")) {
            Map<String, Object> expected = (Map<String, Object>) o;
            Map<String, Object> stop = (Map<String, Object>) expected.get("stop");
            String id = "models/" + s.stop() + "/" + stop.get("index") + "-" + stop.get("levelPath") + "-" + stop.get("className") + "/" + s.mode();
            STOP_KINDS.add((String) stop.get("processor"));
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", id);
            m.put("group", "models");
            m.put("input", input);
            m.put("target", null);
            m.put("options", s.options());
            m.put("steps", null);
            m.put("prefix", null);
            m.put("expected", expected);
            rows.add(new Row(id, "models", json(m)));
        }
        return rows;
    }

    /** Records every row; returns the output file text. */
    static String buildAll() {
        RAN.clear();
        BYTES.clear();
        FAMILY_ROWS.clear();
        STOP_KINDS.clear();
        ORACLE_THROWS.clear();
        outOfScope = 0;
        buildProcessorNames();
        checkClassification();
        List<ModelFile> files = modelFiles();
        List<Spec> specs = new ArrayList<>();
        fullSpecs(specs, files);
        modelSpecs(specs, files);
        scenarioSpecs(specs);
        siteSpecs(specs, files);
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String group : GROUPS.split(",")) {
            counts.put(group, 0);
        }
        List<Row> rows = new ArrayList<>();
        for (Spec s : specs) {
            if (FILTER != null && !s.id().contains(FILTER)) {
                continue;
            }
            if (TRACE) {
                System.err.println("row " + s.id());
            }
            if (MARKERS) {
                System.out.println("ROW " + s.id());
                System.out.flush();
            }
            List<Row> built;
            try {
                built = buildRows(s);
            } catch (LayeredCompoundVectors.Refusal r) {
                throw r;
            } catch (RuntimeException e) {
                StackTraceElement frame = elkFrame(e);
                if (frame == null) {
                    throw e;
                }
                ORACLE_THROWS.add(s.id() + " " + e.getClass().getName() + ": " + e.getMessage() + " at " + frame);
                continue;
            }
            for (Row r : built) {
                if (!ids.add(r.id())) {
                    throw new IllegalStateException("duplicate row id " + r.id());
                }
                rows.add(r);
                counts.merge(r.group(), 1, Integer::sum);
                String[] p = r.id().split("/");
                String family = p[0].equals("full") ? "full/" + p[1] : p[0].equals("scenarios") ? "scenarios/" + p[1] : p[0].equals("sites") ? "sites" : "models";
                FAMILY_ROWS.merge(family, 1, Integer::sum);
                BYTES.merge(family, (long) r.json().length(), Long::sum);
            }
        }
        if (FILTER == null) {
            checkCoverage();
        }
        System.err.println("skipped stops: 0 (a models row is one stop of a real run; nothing is selected from a plan)");
        System.err.println("out of scope (algorithm): " + outOfScope);
        ORACLE_THROWS.forEach(t -> System.err.println("ORACLE THROWS " + t));
        System.err.println("oracle throws: " + ORACLE_THROWS.size() + " rows");
        if (System.getenv("COMPOUND_STATS") != null) {
            BYTES.forEach((kind, v) -> System.err.println("STATS " + v + " " + kind + " rows " + FAMILY_ROWS.get(kind)));
        }
        System.err.println("rows " + rows.size() + " " + counts);
        return fileText(counts, rows);
    }

    /** Every family recorded rows, and the stops of the four kinds (H2) all occurred. */
    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (String family : List.of("full/issues", "full/include-children", "full/ptolemy-include", "full/hierarchy-aware", "full/resizer", "models")) {
            if (FAMILY_ROWS.getOrDefault(family, 0) == 0) {
                missing.add("rows of " + family);
            }
        }
        for (String kind : List.of(COMPOUND_PRE, COMPOUND_POST, "HIERARCHICAL_NODE_RESIZER")) {
            if (!STOP_KINDS.contains(kind)) {
                missing.add("a stop of " + kind);
            }
        }
        for (String kind : List.of(P3 + "/LAYER_SWEEP", P3 + "/MEDIAN_LAYER_SWEEP", "ONE_SIDED_GREEDY_SWITCH", "TWO_SIDED_GREEDY_SWITCH")) {
            if (!STOP_KINDS.contains(kind)) {
                missing.add("a stop of " + kind);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no row covers " + missing);
        }
        System.err.println("row timeouts: 0 (a timeout stops the recording)");
    }

    static void setup(String vectorsDir) throws Exception {
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-compound-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1"); // the seed properties of tools/oracle/run.sh (F4)
        System.setProperty("org.eclipse.elk.graph.util.identifierSeed", "1");
        ElkGraphStandaloneSetup.doSetup();
        REPO = vectorsDir == null ? null : Path.of(vectorsDir).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
    }

    // --plan-dump (F8)

    static ElkNode loadAny(Path p) throws IOException {
        if (p.toString().endsWith(".json")) {
            return ElkGraphJson.forGraph(Files.readString(p, StandardCharsets.UTF_8)).toElk();
        }
        Resource r = new ResourceSetImpl().getResource(URI.createFileURI(p.toAbsolutePath().toString()), true);
        if (!r.getErrors().isEmpty() || r.getContents().isEmpty() || !(r.getContents().get(0) instanceof ElkNode)) {
            throw new IOException("cannot load " + p + ": " + r.getErrors());
        }
        ElkNode g = (ElkNode) r.getContents().get(0);
        dropUnresolvedOptions(g);
        return g;
    }

    static List<Path> expand(Path root, String rel) throws IOException {
        Path p = root.resolve(rel);
        List<Path> files = new ArrayList<>();
        if (Files.isDirectory(p)) {
            try (var walk = Files.walk(p)) {
                walk.filter(Files::isRegularFile).filter(f -> f.toString().endsWith(".elkt") || f.toString().endsWith(".json"))
                        .sorted().forEach(files::add);
            }
        } else {
            files.add(p);
        }
        List<Path> kept = new ArrayList<>();
        for (Path f : files) {
            String name = f.toString();
            if (name.endsWith(".elkt") && files.contains(Path.of(name.replaceAll("\\.elkt$", ".json")))) {
                continue; // ptolemy: the .json twin of the same model is read
            }
            kept.add(f);
        }
        return kept;
    }

    /** args: --plan-dump <vectorsDir> <modelsDir> <path or dir>... [-o CONSTANT=value]... (options set on every node with children). */
    static void planDump(String[] args) throws Exception {
        setup(args[1]);
        buildProcessorNames();
        Path models = Path.of(args[2]);
        List<String[]> opts = new ArrayList<>();
        List<String> paths = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            if (args[i].equals("-o")) {
                if (i + 1 >= args.length) {
                    throw new IllegalArgumentException("-o needs a CONSTANT=value argument");
                }
                opts.add(args[++i].split("=", 2));
            } else {
                paths.add(args[i]);
            }
        }
        for (String rel : paths) {
            for (Path file : expand(models, rel)) {
                String name = models.relativize(file).toString();
                try {
                    ElkNode root = loadAny(file);
                    List<ElkNode> nodes = new ArrayList<>();
                    nodes.add(root);
                    for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
                        if (it.next() instanceof ElkNode n) {
                            nodes.add(n);
                        }
                    }
                    for (String[] o : opts) {
                        var data = LayoutMetaDataService.getInstance().getOptionData(pid(o[0]));
                        for (ElkNode n : nodes) {
                            if (!n.getChildren().isEmpty()) {
                                n.setProperty(data, data.parseValue(o[1]));
                            }
                        }
                    }
                    currentRow = name;
                    PlanRecorder recorder = new PlanRecorder();
                    TestController controller = new TestController(LayeredOptions.ALGORITHM_ID);
                    controller.addLayoutExecutionListener(recorder);
                    var pool = LayoutMetaDataService.getInstance().getAlgorithmData(LayeredOptions.ALGORITHM_ID).getInstancePool();
                    AbstractLayoutProvider provider = pool.fetch();
                    controller.install(provider);
                    pool.release(provider);
                    try {
                        new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
                    } finally {
                        controller.uninstall();
                    }
                    Set<String> refused = new TreeSet<>();
                    for (Map.Entry<String, Object> e : recorder.plans().entrySet()) {
                        List<?> names = (List<?>) e.getValue();
                        System.out.println("PLAN\t" + name + "\t" + e.getKey() + "\t" + String.join(",", names.stream().map(Object::toString).toList()));
                        names.stream().map(Object::toString).filter(n -> !allowed(n)).forEach(refused::add);
                    }
                    System.out.println("FILE\t" + name + "\t" + (refused.isEmpty() ? "-" : String.join(",", refused)));
                } catch (RuntimeException | IOException e) {
                    System.out.println("FILE\t" + name + "\tERROR " + e.getClass().getSimpleName() + ": " + String.valueOf(e.getMessage()).replace('\n', ' '));
                }
            }
        }
    }
}
