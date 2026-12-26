// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 7 of the recorder tools/vectors/LayeredLabelsVectors.java (issue #143):
// the constants and what this recorder adds to the shared Dump and Encoder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.core.options.EdgeRouting;

abstract class LayeredLabelsVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredLabelsVectors.Bug::new;
    }

    static final String OUTPUT = "layered-labels.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed", REPO_PREFIX = "repo:";
    static final String INPUTS = "test/golden/inputs/", LABEL_INPUTS = INPUTS + "labels/";
    static final int MAX_DEPTH = 8, FULL_DUMP_BELOW = 10;
    static final long MAX_BYTES = (System.getenv("LABELS_CAP_MB") == null ? 16L : parseLongArg("LABELS_CAP_MB", System.getenv("LABELS_CAP_MB"))) * 1024 * 1024; // LABELS_CAP_MB: diagnosis aid, the committed output stays under 16 MiB (G2)
    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING", P3 = "P3_NODE_ORDERING", P4 = "P4_NODE_PLACEMENT", P5 = "P5_EDGE_ROUTING";
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings", "splines.route.start"); // the spline route is recorded in geometry.splines (R3)
    /** The refusal categories G2 allows (the members the recorder refuses), with the owning mission. */
    static final Map<String, String> REFUSAL_CATEGORIES = new TreeMap<>();
    static {
        for (String m : List.of("SELF_LOOP_PREPROCESSOR", "SELF_LOOP_PORT_RESTORER", "SELF_LOOP_ROUTER", "SELF_LOOP_POSTPROCESSOR",
                "BREAKING_POINT_INSERTER", "BREAKING_POINT_PROCESSOR", "BREAKING_POINT_REMOVER", "SINGLE_EDGE_GRAPH_WRAPPER",
                "HORIZONTAL_COMPACTOR", "COMPACTION_CONNECTED_COMPONENTS")) {
            REFUSAL_CATEGORIES.put(m, "self loops, wrapping, compaction (7g)");
        }
        REFUSAL_CATEGORIES.put("INCLUDE_CHILDREN", "nested graphs (7h)");
        REFUSAL_CATEGORIES.put("HIERARCHICAL_NODE_RESIZER", "nested graphs (7h)");
    }
    static final int MAX_HASH_ORDER_SOURCES = 10;
    static int maxBfsSources = 0;
    static volatile String currentRow = "?";
    static final Map<String, Integer> REFUSED_BY_CATEGORY = new TreeMap<>();
    static final Map<String, Integer> NOT_IN_PLAN = new TreeMap<>();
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
    /** G1: the twelve arms of this brief (the two label management arms are one class, told apart by their center flag). */
    static final Set<String> SEVEN_F2 = Set.of("LABEL_DUMMY_INSERTER", "LABEL_DUMMY_SWITCHER", "LABEL_SIDE_SELECTOR", "END_LABEL_PREPROCESSOR",
            "CENTER_LABEL_MANAGEMENT_PROCESSOR", "END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "LABEL_DUMMY_REMOVER", "END_LABEL_POSTPROCESSOR",
            "COMMENT_PREPROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "COMMENT_POSTPROCESSOR", "ALTERNATING_LAYER_UNZIPPER");
    /** The routers a P5 stop can name (EdgeRouting.UNDEFINED shares the orthogonal router and is never recorded). */
    static final List<EdgeRouting> ROUTINGS = List.of(EdgeRouting.ORTHOGONAL, EdgeRouting.POLYLINE, EdgeRouting.SPLINES);
    /** N3 + G2: the stops whose rows carry the ports and labels geometry (besides rows with a flexible node); labelSizes only on SEVEN_F2. */
    static final Set<String> PORT_LABEL_STOPS = new HashSet<>(Set.of("LABEL_AND_NODE_SIZE_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR"));
    static {
        PORT_LABEL_STOPS.addAll(SEVEN_F2);
    }

    /** The spline route is recorded in geometry.splines (R3). */
    static final class RecorderDump extends LayeredGraphRecorder.Dump {
        RecorderDump(LGraph root, boolean elkIds) {
            super(root, elkIds);
        }
        @Override
        boolean records(String id) {
            return !id.equals(InternalProperties.SPLINE_ROUTE_START.getId());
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
