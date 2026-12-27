// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 7 of the recorder tools/vectors/LayeredPhaseVectors.java (issue #143):
// the constants and what this recorder adds to the shared Dump and Encoder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;

abstract class LayeredPhaseVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredPhaseVectors.Bug::new;
    }

    static final String OUTPUT = "layered-phases.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String REPO_PREFIX = "repo:";
    static final String PTOLEMY = "test/golden/inputs/realworld/ptolemy/";
    static final String LAYERED_TESTS = "test/golden/inputs/tests/layered/";
    static final String TICKETS = "test/golden/inputs/tickets/layered/";
    static final int MAX_DEPTH = 8;
    static final int FULL_DUMP_BELOW = 10;
    static final long MAX_BYTES = 16L * 1024 * 1024;
    static final String BASE_GRAPH = "g0";
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings");
    /**
     * Refusals (B4) the recorder accepts, "<model id>/<target or root>/<member>": the level's imported graph makes
     * ElkLayered add a processor of a later mission (7g self loops, 7f label dummies) to the prefix, so its rows
     * cannot be replayed by the 7b set and are not recorded. Any other refusal exits 1.
     */
    static final Set<String> ACCEPTED_REFUSALS = Set.of(
            "ptolemy-sinewaveoptimization/N1/SELF_LOOP_PREPROCESSOR",
            "partitioning-withEdgeLabels/root/LABEL_DUMMY_INSERTER");
    static final int MAX_HASH_ORDER_SOURCES = 10;
    static int maxBfsSources = 0;
    static volatile String currentRow = "?";
    static final Map<String, Integer> REFUSED_ROWS = new TreeMap<>();
    static final Set<String> SEVEN_B = Set.of("EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER", "LAYER_CONSTRAINT_PREPROCESSOR",
            "LAYER_CONSTRAINT_POSTPROCESSOR", "REVERSED_EDGE_RESTORER", "INTERACTIVE_EXTERNAL_PORT_POSITIONER",
            "NODE_PROMOTION", "HIGH_DEGREE_NODE_LAYER_PROCESSOR", "PARTITION_PREPROCESSOR", "PARTITION_MIDPROCESSOR",
            "PARTITION_POSTPROCESSOR");
    // ------------------------------------------------------------------------------------------------------------
    // Steps
}
