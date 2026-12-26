// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 6 of the recorder tools/vectors/LayeredPlacementVectors.java (issue #143):
// the constants and what this recorder adds to the shared Dump and Encoder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;

abstract class LayeredPlacementVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredPlacementVectors.Bug::new;
    }

    static final String OUTPUT = "layered-placement.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String REPO_PREFIX = "repo:";
    static final String PTOLEMY = "test/golden/inputs/realworld/ptolemy/";
    static final String LAYERED_TESTS = "test/golden/inputs/tests/layered/";
    static final String TICKETS = "test/golden/inputs/tickets/layered/";
    static final int MAX_DEPTH = 8;
    static final int FULL_DUMP_BELOW = 10;
    static final long MAX_BYTES = (System.getenv("PLACEMENT_CAP_MB") == null ? 16L : parseLongArg("PLACEMENT_CAP_MB", System.getenv("PLACEMENT_CAP_MB"))) * 1024 * 1024; // PLACEMENT_CAP_MB: diagnosis aid, the committed output stays under 16 MiB (raised from 5 MB on 2026-11-03)
    static final String BASE_GRAPH = "g0";
    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING", P3 = "P3_NODE_ORDERING", P4 = "P4_NODE_PLACEMENT";
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings");
    /**
     * Refusals (N1, amends B4/C2) the recorder accepts, "<model id>/<target or root>/<member>": the level's imported graph
     * makes ElkLayered add a processor of a later mission (7e hyperedges, 7f label dummies, comments and label
     * processors, 7g self loops, wrapping and breaking points, direction) to the prefix, so its rows cannot be replayed
     * by the 7b, 7c and 7d sets and are not recorded. The member is the first refused processor of the prefix. Any other
     * refusal exits 1.
     */
    static final Set<String> ACCEPTED_REFUSALS = Set.of(
            "node_placement-KIPRA-1426-demo2-KIPRA-1426/root/COMMENT_PREPROCESSOR",
            "node_placement-bk-edge_length-edge_length_space_above/root/HYPEREDGE_DUMMY_MERGER",
            "node_placement-bk-edge_length-edge_length_space_below/root/HYPEREDGE_DUMMY_MERGER",
            "partitioning-withEdgeLabels/root/LABEL_DUMMY_INSERTER",
            "preserve_order-backwardsEdges/root/LABEL_DUMMY_INSERTER",
            "preserve_order-dummyNodeNoConnectedNode/root/LABEL_DUMMY_INSERTER",
            "preserve_order-dummyNodeNoConnectingNode2/root/LABEL_DUMMY_INSERTER",
            "preserve_order-longConflictingExample/root/LABEL_DUMMY_INSERTER",
            "preserve_order-noCrossings/root/LABEL_DUMMY_INSERTER",
            "preserve_order-nodeBetweenDummies/root/LABEL_DUMMY_INSERTER",
            "preserve_order-oneCrossing/root/LABEL_DUMMY_INSERTER",
            "preserve_order-sameTargetTogether/root/LABEL_DUMMY_INSERTER",
            "preserve_order-sameTargetTogether2/root/LABEL_DUMMY_INSERTER",
            "preserve_order-simpleConflictingExample/root/LABEL_DUMMY_INSERTER",
            "preserve_order-simpleLongEdges01/root/LABEL_DUMMY_INSERTER",
            "preserve_order-simpleLongEdges02/root/LABEL_DUMMY_INSERTER",
            "preserve_order-smallExample/root/LABEL_DUMMY_INSERTER",
            "preserve_order-timedAutomaton/root/LABEL_DUMMY_INSERTER",
            "preserve_order-timedAutomatonMoreEdges/root/LABEL_DUMMY_INSERTER",
            "ptolemy-checkexecutiontimeconstraints/N1/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-checkexecutiontimeconstraints/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-htvq4/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-levelcrossingdetector/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-multicoreexecution/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-randomwalk/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-router/root/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-sinewaveoptimization/N1/SELF_LOOP_PREPROCESSOR",
            "ptolemy-sinewaveoptimization/N7/HYPEREDGE_DUMMY_MERGER",
            "ptolemy-thalesdynamicmodalmodelpn/root/HYPEREDGE_DUMMY_MERGER",
            "ticket-528-nodeEdgeOverlap/A/HYPEREDGE_DUMMY_MERGER",
            "ticket-528-violatedNodeOrder/root/HYPEREDGE_DUMMY_MERGER",
            "ticket-600/N1/HYPEREDGE_DUMMY_MERGER");
    /** The refusal categories N1 allows (the members the recorder refuses). */
    static final Set<String> REFUSAL_CATEGORIES = Set.of("LABEL_DUMMY_INSERTER", "COMMENT_PREPROCESSOR",
            "DIRECTION_PREPROCESSOR", "SELF_LOOP_PREPROCESSOR", "BREAKING_POINT_INSERTER", "LABEL_DUMMY_SWITCHER",
            "LABEL_SIDE_SELECTOR", "END_LABEL_PREPROCESSOR", "CENTER_LABEL_MANAGEMENT_PROCESSOR",
            "END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "ALTERNATING_LAYER_UNZIPPER",
            "HYPEREDGE_DUMMY_MERGER", "SELF_LOOP_PORT_RESTORER", "SELF_LOOP_ROUTER", "SINGLE_EDGE_GRAPH_WRAPPER",
            "BREAKING_POINT_PROCESSOR");
    static final int MAX_HASH_ORDER_SOURCES = 10;
    static int maxBfsSources = 0;
    static volatile String currentRow = "?";
    static final Map<String, Integer> REFUSED_ROWS = new TreeMap<>();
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
    /** N3: the stops whose rows carry the ports and labels geometry (besides rows with a flexible node). */
    static final Set<String> PORT_LABEL_STOPS = Set.of("LABEL_AND_NODE_SIZE_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR");

    static long parseLongArg(String what, String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
        }
    }
}
