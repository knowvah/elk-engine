// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 10 of the recorder tools/vectors/LayeredLoopsVectors.java (issue #50):
// the constants and what this recorder adds to the shared Dump and Encoder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.intermediate.loops.SelfLoopHolder;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.core.options.EdgeRouting;

abstract class LayeredLoopsVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredLoopsVectors.Bug::new;
    }

    static final String OUTPUT = "layered-loops.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed", REPO_PREFIX = "repo:";
    static final String INPUTS = "test/golden/inputs/";
    /** Directories under INPUTS that hold a copy of the models repository's layout; the model path is the part after them. */
    static final List<String> INPUT_ROOTS = List.of("labels/", "loops/", "pipeline/");
    static final int MAX_DEPTH = 8, FULL_DUMP_BELOW = 10;
    // Code review: layered-loops.json is within about 260 KB of this 16 MiB cap (16,517,335 bytes after #192; about 40
    // rows at about 6 KB each). Revisit before adding site rows: plan a cap raise or a split.
    static final long MAX_BYTES = (System.getenv("LOOPS_CAP_MB") == null ? 16L : LayeredLoopsVectorsSteps.parseLongArg("LOOPS_CAP_MB", System.getenv("LOOPS_CAP_MB"))) * 1024 * 1024; // LOOPS_CAP_MB: diagnosis aid, the committed output stays under 16 MiB
    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING", P3 = "P3_NODE_ORDERING", P4 = "P4_NODE_PLACEMENT", P5 = "P5_EDGE_ROUTING";
    /** The SelfLoopHolder property: reflected, it is about one megabyte per node (a nested object graph), so it is recorded as expected.selfLoops. */
    static final String SELF_LOOP_HOLDER_ID = InternalProperties.SELF_LOOP_HOLDER.getId();
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings", "splines.route.start", SELF_LOOP_HOLDER_ID); // the spline route is recorded in geometry.splines (R3), the holder in selfLoops (W3)
    /** The refusal categories W3 allows (the members the recorder refuses), with the owning mission: 7h only. */
    static final Map<String, String> REFUSAL_CATEGORIES = new TreeMap<>();
    static {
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
    /** G1: the twelve arms of 7f2 (the two label management arms are one class, told apart by their center flag). */
    static final Set<String> SEVEN_F2 = Set.of("LABEL_DUMMY_INSERTER", "LABEL_DUMMY_SWITCHER", "LABEL_SIDE_SELECTOR", "END_LABEL_PREPROCESSOR",
            "CENTER_LABEL_MANAGEMENT_PROCESSOR", "END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "LABEL_DUMMY_REMOVER", "END_LABEL_POSTPROCESSOR",
            "COMMENT_PREPROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "COMMENT_POSTPROCESSOR", "ALTERNATING_LAYER_UNZIPPER");
    /** W3: the nine arms of this brief (7g). */
    static final List<String> SELF_LOOP_STOPS = List.of("SELF_LOOP_PREPROCESSOR", "SELF_LOOP_PORT_RESTORER", "SELF_LOOP_ROUTER",
            "SELF_LOOP_POSTPROCESSOR");
    static final List<String> MULTI_EDGE_STOPS = List.of("BREAKING_POINT_INSERTER", "BREAKING_POINT_PROCESSOR", "BREAKING_POINT_REMOVER");
    static final String SINGLE_EDGE_STOP = "SINGLE_EDGE_GRAPH_WRAPPER", COMPACTOR_STOP = "HORIZONTAL_COMPACTOR";
    static final Set<String> SEVEN_G = Set.of("SELF_LOOP_PREPROCESSOR", "SELF_LOOP_PORT_RESTORER", "SELF_LOOP_ROUTER",
            "SELF_LOOP_POSTPROCESSOR", "BREAKING_POINT_INSERTER", "BREAKING_POINT_PROCESSOR", "BREAKING_POINT_REMOVER",
            "SINGLE_EDGE_GRAPH_WRAPPER", "HORIZONTAL_COMPACTOR");
    /** The routers a P5 stop can name (EdgeRouting.UNDEFINED shares the orthogonal router and is never recorded). */
    static final List<EdgeRouting> ROUTINGS = List.of(EdgeRouting.ORTHOGONAL, EdgeRouting.POLYLINE, EdgeRouting.SPLINES);
    /** N3 + G2: the stops whose rows carry the ports and labels geometry (besides rows with a flexible node); labelSizes only on SEVEN_F2. */
    static final Set<String> PORT_LABEL_STOPS = new HashSet<>(Set.of("LABEL_AND_NODE_SIZE_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR"));
    static {
        PORT_LABEL_STOPS.addAll(SEVEN_F2);
        PORT_LABEL_STOPS.addAll(SEVEN_G); // the self loop, wrapping and compaction arms move ports and labels
    }

    /** The spline route is recorded in geometry.splines (R3), the self loop holder in expected.selfLoops (W3). */
    static final class RecorderDump extends LayeredGraphRecorder.Dump {
        RecorderDump(LGraph root, boolean elkIds) {
            super(root, elkIds);
        }
        @Override
        boolean records(String id) {
            return !id.equals(InternalProperties.SPLINE_ROUTE_START.getId())
                    && !id.equals(SELF_LOOP_HOLDER_ID);
        }
    }
}
