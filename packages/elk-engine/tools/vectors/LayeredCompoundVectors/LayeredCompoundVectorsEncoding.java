// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 8 of the recorder tools/vectors/LayeredCompoundVectors.java (issue #143):
// the constants and what this recorder adds to the shared Dump and Encoder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.Constructor;
import java.util.*;
import com.google.common.collect.Multimap;
import org.eclipse.elk.alg.layered.graph.LEdge;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.Layer;
import org.eclipse.elk.alg.layered.compound.CrossHierarchyEdge;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.graph.ElkNode;

abstract class LayeredCompoundVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredCompoundVectors.Bug::new;
    }

    static final String OUTPUT = "layered-compound.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed", REPO_PREFIX = "repo:";
    static final String INPUTS = "test/golden/inputs/";
    /** Directories under INPUTS that hold a copy of the models repository's layout; the model path is the part after them. */
    static final List<String> INPUT_ROOTS = List.of("compound/", "pipeline/");
    static final int MAX_DEPTH = 8, FULL_DUMP_BELOW = 10;
    static final long MAX_BYTES = (System.getenv("COMPOUND_CAP_MB") == null ? 16L : parseLongArg("COMPOUND_CAP_MB", System.getenv("COMPOUND_CAP_MB"))) * 1024 * 1024; // COMPOUND_CAP_MB: diagnosis aid, the committed output stays under 16 MiB
    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING", P3 = "P3_NODE_ORDERING", P4 = "P4_NODE_PLACEMENT", P5 = "P5_EDGE_ROUTING";
    /** The SelfLoopHolder property: reflected, it is about one megabyte per node (a nested object graph), so no row of this recorder dumps it. */
    static final String SELF_LOOP_HOLDER_ID = InternalProperties.SELF_LOOP_HOLDER.getId();
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings", "splines.route.start", SELF_LOOP_HOLDER_ID); // the spline route is recorded in geometry.splines (R3)
    /** The properties a tree dump leaves out: IGNORED_IDS, the engine-resolved algorithm (a reflected provider pool) and the cross hierarchy map (see treeDump). */
    static final Set<String> TREE_IGNORED_IDS = new HashSet<>(IGNORED_IDS);
    static {
        TREE_IGNORED_IDS.add(CoreOptions.RESOLVED_ALGORITHM.getId());
        TREE_IGNORED_IDS.add(InternalProperties.CROSS_HIERARCHY_MAP.getId());
    }
    static final int MAX_HASH_ORDER_SOURCES = 10;
    static int maxBfsSources = 0;
    static volatile String currentRow = "?";
    static final Set<String> SEVEN_B = Set.of("EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER", "LAYER_CONSTRAINT_PREPROCESSOR",
            "LAYER_CONSTRAINT_POSTPROCESSOR", "REVERSED_EDGE_RESTORER", "INTERACTIVE_EXTERNAL_PORT_POSITIONER",
            "NODE_PROMOTION", "HIGH_DEGREE_NODE_LAYER_PROCESSOR", "PARTITION_PREPROCESSOR", "PARTITION_MIDPROCESSOR",
            "PARTITION_POSTPROCESSOR");
    /** C2: the eight processors a default pipeline runs between P2 and P3 plus the two greedy switch arms. */
    static final Set<String> SEVEN_C = Set.of("PORT_SIDE_PROCESSOR", "PORT_LIST_SORTER", "LONG_EDGE_SPLITTER",
            "INVERTED_PORT_PROCESSOR", "NORTH_SOUTH_PORT_PREPROCESSOR", "HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR",
            "SEMI_INTERACTIVE_CROSSMIN_PROCESSOR", "SORT_BY_INPUT_ORDER_OF_MODEL", "ONE_SIDED_GREEDY_SWITCH",
            "TWO_SIDED_GREEDY_SWITCH");
    /** N1: the five processors a P4 stop needs. */
    static final Set<String> SEVEN_D = Set.of("INNERMOST_NODE_MARGIN_CALCULATOR", "LABEL_AND_NODE_SIZE_PROCESSOR",
            "IN_LAYER_CONSTRAINT_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR", "NODE_PLACEMENT_REPEATER");
    /** R1: the six processors around the edge routers (the P5 stops). */
    static final Set<String> SEVEN_E = Set.of("HYPEREDGE_DUMMY_MERGER", "HIERARCHICAL_PORT_POSITION_PROCESSOR",
            "LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR", "LONG_EDGE_JOINER", "NORTH_SOUTH_PORT_POSTPROCESSOR",
            "FINAL_SPLINE_BENDPOINTS_CALCULATOR");
    /** F1: the six processors of 7f (GraphTransformer is two arms). */
    static final Set<String> SEVEN_F = Set.of("DIRECTION_PREPROCESSOR", "DIRECTION_POSTPROCESSOR",
            "HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER", "END_LABEL_SORTER", "HYPERNODE_PROCESSOR", "CONSTRAINTS_POSTPROCESSOR");
    /** G1: the twelve arms of 7f2 (the two label management arms are one class, told apart by their center flag). */
    static final Set<String> SEVEN_F2 = Set.of("LABEL_DUMMY_INSERTER", "LABEL_DUMMY_SWITCHER", "LABEL_SIDE_SELECTOR", "END_LABEL_PREPROCESSOR",
            "CENTER_LABEL_MANAGEMENT_PROCESSOR", "END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "LABEL_DUMMY_REMOVER", "END_LABEL_POSTPROCESSOR",
            "COMMENT_PREPROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "COMMENT_POSTPROCESSOR", "ALTERNATING_LAYER_UNZIPPER");
    /** 7g: the nine arms of the self loop, wrapping and compaction family. */
    static final Set<String> SEVEN_G = Set.of("SELF_LOOP_PREPROCESSOR", "SELF_LOOP_PORT_RESTORER", "SELF_LOOP_ROUTER",
            "SELF_LOOP_POSTPROCESSOR", "BREAKING_POINT_INSERTER", "BREAKING_POINT_PROCESSOR", "BREAKING_POINT_REMOVER",
            "SINGLE_EDGE_GRAPH_WRAPPER", "HORIZONTAL_COMPACTOR");
    /** 7h: the one pending arm. The two compound processors are not enum members: ElkLayered constructs them directly. */
    static final Set<String> SEVEN_H = Set.of("HIERARCHICAL_NODE_RESIZER");
    static final String COMPOUND_PRE = "CompoundGraphPreprocessor", COMPOUND_POST = "CompoundGraphPostprocessor";
    static final Set<String> COMPOUND_PROCESSORS = Set.of(COMPOUND_PRE, COMPOUND_POST);
    /** The routers a P5 stop can name (EdgeRouting.UNDEFINED shares the orthogonal router and is never recorded). */
    static final List<EdgeRouting> ROUTINGS = List.of(EdgeRouting.ORTHOGONAL, EdgeRouting.POLYLINE, EdgeRouting.SPLINES);
    /** N3 + G2: the stops whose rows carry the ports and labels geometry (besides rows with a flexible node); labelSizes only on SEVEN_F2. */
    static final Set<String> PORT_LABEL_STOPS = new HashSet<>(Set.of("LABEL_AND_NODE_SIZE_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR"));
    static {
        PORT_LABEL_STOPS.addAll(SEVEN_F2);
        PORT_LABEL_STOPS.addAll(SEVEN_G); // the self loop, wrapping and compaction arms move ports and labels
        PORT_LABEL_STOPS.addAll(SEVEN_H); // the resizer places the external ports of the compound node
    }

    /** The spline route is recorded in geometry.splines (R3); the self loop holder is never dumped. */
    static final class RecorderDump extends LayeredGraphRecorder.Dump {
        /** tree = a whole-tree dump of a compound run (see treeDump): graphs carry their level path, the properties leave out the ignored ids. */
        final boolean tree;
        RecorderDump(LGraph root, boolean elkIds) {
            this(root, elkIds, false);
        }
        RecorderDump(LGraph root, boolean elkIds, boolean tree) {
            super(root, elkIds);
            this.tree = tree;
        }
        @Override
        boolean records(String id) {
            return !id.equals(InternalProperties.SPLINE_ROUTE_START.getId()) && !id.equals(SELF_LOOP_HOLDER_ID)
                    && !(tree && TREE_IGNORED_IDS.contains(id));
        }
        @Override
        void afterPath(LGraph g, Map<String, Object> graph) {
            if (tree) {
                graph.put("levelPath", levelPathOf(g));
            }
        }
        /**
         * The nodes that only sit in a layer, as node objects, in path order (layer by layer): without them a stop after the
         * layering would not observe a laid-out node's position, size, ports or labels (the 7f dump lists their paths only).
         */
        @Override
        void afterLayers(LGraph g, Map<String, Object> graph) {
            if (tree) {
                List<Object> layerNodes = new ArrayList<>();
                for (Layer layer : g.getLayers()) {
                    layer.getNodes().forEach(n -> layerNodes.add(node(n)));
                }
                graph.put("layerNodes", layerNodes);
            }
        }
        /** The tree dump: { graphs: as dump(), crossHierarchyMap }, see the header (group models). */
        Object treeDump() {
            Map<String, Object> m = new LinkedHashMap<>();
            List<Object> gs = new ArrayList<>();
            for (LGraph g : graphs) {
                gs.add(graph(g));
            }
            m.put("graphs", gs);
            m.put("crossHierarchyMap", crossHierarchyMap());
            return m;
        }
        /** The CROSS_HIERARCHY_MAP of the root graph as a list, keys in the map's iteration order, the values of a key sorted by the comparator. */
        private Object crossHierarchyMap() {
            LGraph root = graphs.get(0);
            Multimap<LEdge, CrossHierarchyEdge> map = root.getProperty(InternalProperties.CROSS_HIERARCHY_MAP);
            if (map == null) {
                return null;
            }
            Comparator<CrossHierarchyEdge> sorted = crossHierarchyComparator(root);
            List<Object> out = new ArrayList<>();
            int k = 0;
            for (Map.Entry<LEdge, Collection<CrossHierarchyEdge>> entry : map.asMap().entrySet()) {
                List<CrossHierarchyEdge> values = new ArrayList<>(entry.getValue());
                values.sort(sorted);
                List<Object> segments = new ArrayList<>();
                for (int i = 0; i < values.size(); i++) {
                    Map<String, Object> seg = new LinkedHashMap<>();
                    seg.put("edge", paths.getOrDefault(values.get(i).getEdge(), "seg/" + k + "/" + i));
                    seg.put("graph", LayeredCompoundVectorsInputs.pathOf(paths, values.get(i).getGraph()));
                    seg.put("type", values.get(i).getType().name());
                    segments.add(seg);
                }
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("origEdge", paths.getOrDefault(entry.getKey(), "orig/" + k));
                row.put("segments", segments);
                out.add(row);
                k++;
            }
            return out;
        }
    }

    /** The level path of a graph: that of the ElkNode it was imported from (the root graph: the root node). */
    static String levelPathOf(LGraph g) {
        if (!(g.getProperty(InternalProperties.ORIGIN) instanceof ElkNode n)) {
            throw new LayeredCompoundVectors.Bug("row " + currentRow + ": a graph without an ElkNode origin");
        }
        return LayeredCompoundVectorsModels.levelPath(n);
    }

    /** CrossHierarchyEdgeComparator (package-private, CompoundGraphPreprocessor.java:260 and CompoundGraphPostprocessor.java:93) for the root. */
    @SuppressWarnings("unchecked")
    static Comparator<CrossHierarchyEdge> crossHierarchyComparator(LGraph root) {
        try {
            Constructor<?> c = Class.forName("org.eclipse.elk.alg.layered.compound.CrossHierarchyEdgeComparator").getDeclaredConstructor(LGraph.class);
            c.setAccessible(true);
            return (Comparator<CrossHierarchyEdge>) c.newInstance(root);
        } catch (ReflectiveOperationException e) {
            throw new LayeredCompoundVectors.Bug("cannot create the CrossHierarchyEdgeComparator: " + e);
        }
    }
    // Steps

    static long parseLongArg(String what, String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
        }
    }
}
