// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 8 of the recorder tools/vectors/LayeredPipelineVectors.java (issue #143):
// the constants, what this recorder adds to the shared Dump and Encoder, and the property decoding.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.*;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphElement;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.properties.IProperty;

abstract class LayeredPipelineVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredPipelineVectors.Bug::new;
    }

    static final String OUTPUT = "layered-pipeline.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed", REPO_PREFIX = "repo:";
    static final String PTOLEMY = "test/golden/inputs/realworld/ptolemy/", LAYERED_TESTS = "test/golden/inputs/tests/layered/";
    static final String TICKETS = "test/golden/inputs/tickets/layered/";
    static final int MAX_DEPTH = 8, FULL_DUMP_BELOW = 10;
    static final long MAX_BYTES = (System.getenv("PIPELINE_CAP_MB") == null ? 16L : parseLongArg("PIPELINE_CAP_MB", System.getenv("PIPELINE_CAP_MB"))) * 1024 * 1024; // PIPELINE_CAP_MB: diagnosis aid, the committed output stays under 16 MiB (F3)
    static final String P1 = "P1_CYCLE_BREAKING", P2 = "P2_LAYERING", P3 = "P3_NODE_ORDERING", P4 = "P4_NODE_PLACEMENT", P5 = "P5_EDGE_ROUTING";
    static final Set<String> IGNORED_IDS = Set.of("processors", "random", "spacings", "splines.route.start"); // T1: the spline route is recorded in geometry.splines (R3)
    /** Refusals (F1) the recorder accepts, "<family>/<model>/<member>" for full rows and "<model>/<target or root>/<member>" for models rows:
     * the level's plan names a member of a later mission (7f2 labels and comments, 7g self loops, wrapping and compaction, 7h nested
     * graphs), so the row cannot be replayed by the 7b-7f sets and is not recorded. Any other refusal exits 1. Found with
     * PIPELINE_DISCOVER=1. */
    static final Set<String> ACCEPTED_REFUSALS = Set.of(
//ACCEPTED_REFUSALS_BEGIN
            "hyperedge_merging-hyperedge_labels/root/LABEL_DUMMY_INSERTER",
            "hyperedge_merging-unequal_src_tgt_with_labels/root/LABEL_DUMMY_INSERTER",
            "model/hyperedge_merging-hyperedge_labels/LABEL_DUMMY_INSERTER",
            "model/hyperedge_merging-unequal_src_tgt_with_labels/LABEL_DUMMY_INSERTER",
            "model/node_placement-KIPRA-1426-demo2-KIPRA-1426/COMMENT_PREPROCESSOR",
            "model/partitioning-withEdgeLabels/LABEL_DUMMY_INSERTER",
            "model/preserve_order-backwardsEdges/LABEL_DUMMY_INSERTER",
            "model/preserve_order-dummyNodeNoConnectedNode/LABEL_DUMMY_INSERTER",
            "model/preserve_order-dummyNodeNoConnectingNode2/LABEL_DUMMY_INSERTER",
            "model/preserve_order-longConflictingExample/LABEL_DUMMY_INSERTER",
            "model/preserve_order-noCrossings/LABEL_DUMMY_INSERTER",
            "model/preserve_order-nodeBetweenDummies/LABEL_DUMMY_INSERTER",
            "model/preserve_order-oneCrossing/LABEL_DUMMY_INSERTER",
            "model/preserve_order-sameTargetTogether/LABEL_DUMMY_INSERTER",
            "model/preserve_order-sameTargetTogether2/LABEL_DUMMY_INSERTER",
            "model/preserve_order-simpleConflictingExample/LABEL_DUMMY_INSERTER",
            "model/preserve_order-simpleLongEdges01/LABEL_DUMMY_INSERTER",
            "model/preserve_order-simpleLongEdges02/LABEL_DUMMY_INSERTER",
            "model/preserve_order-smallExample/LABEL_DUMMY_INSERTER",
            "model/preserve_order-timedAutomaton/LABEL_DUMMY_INSERTER",
            "model/preserve_order-timedAutomatonMoreEdges/LABEL_DUMMY_INSERTER",
            "model/ptolemy-sinewaveoptimization/SELF_LOOP_PREPROCESSOR",
            "node_placement-KIPRA-1426-demo2-KIPRA-1426/root/COMMENT_PREPROCESSOR",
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
            "ptolemy-sinewaveoptimization/N1/SELF_LOOP_PREPROCESSOR",
            "");
//ACCEPTED_REFUSALS_END
    /** Rows on which the oracle itself throws a NullPointerException or ArrayIndexOutOfBoundsException for some stop,
     * "<model>/<target or root>/<exception>@<class of the top frame>" (models rows) or "<family>/<model>/<exception>@<class>" (full
     * rows): those rows are skipped (nothing to port) and counted on stderr. Found with PIPELINE_DISCOVER=1; anything else that throws
     * stops the recording. */
    static final Set<String> ORACLE_THROWS = Set.of(
//ORACLE_THROWS_BEGIN
            "");
//ORACLE_THROWS_END
    static final Map<String, Integer> ORACLE_THROWN = new TreeMap<>();
    /** The refusal categories F1 allows (the members the recorder refuses), with the owning mission. */
    static final Map<String, String> REFUSAL_CATEGORIES = new TreeMap<>();
    static {
        for (String m : List.of("LABEL_DUMMY_INSERTER", "LABEL_DUMMY_SWITCHER", "LABEL_SIDE_SELECTOR", "END_LABEL_PREPROCESSOR",
                "CENTER_LABEL_MANAGEMENT_PROCESSOR", "END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "LABEL_DUMMY_REMOVER",
                "END_LABEL_POSTPROCESSOR", "COMMENT_PREPROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "COMMENT_POSTPROCESSOR",
                "ALTERNATING_LAYER_UNZIPPER")) {
            REFUSAL_CATEGORIES.put(m, "labels and comments (7f2)");
        }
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
    /** R1: the six processors around the edge routers (the P5 stops). */
    static final Set<String> SEVEN_E = Set.of("HYPEREDGE_DUMMY_MERGER", "HIERARCHICAL_PORT_POSITION_PROCESSOR",
            "LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR", "LONG_EDGE_JOINER", "NORTH_SOUTH_PORT_POSTPROCESSOR",
            "FINAL_SPLINE_BENDPOINTS_CALCULATOR");
    /** F1: the six processors of this brief (GraphTransformer is two arms). */
    static final Set<String> SEVEN_F = Set.of("DIRECTION_PREPROCESSOR", "DIRECTION_POSTPROCESSOR",
            "HIERARCHICAL_PORT_ORTHOGONAL_EDGE_ROUTER", "END_LABEL_SORTER", "HYPERNODE_PROCESSOR", "CONSTRAINTS_POSTPROCESSOR");
    /** The routers a P5 stop can name (EdgeRouting.UNDEFINED shares the orthogonal router and is never recorded). */
    static final List<EdgeRouting> ROUTINGS = List.of(EdgeRouting.ORTHOGONAL, EdgeRouting.POLYLINE, EdgeRouting.SPLINES);
    /** N3: the stops whose rows carry the ports and labels geometry (besides rows with a flexible node). */
    static final Set<String> PORT_LABEL_STOPS = Set.of("LABEL_AND_NODE_SIZE_PROCESSOR", "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR");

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

    // Properties and C4 decoding

    static final Map<String, IProperty<?>> BY_ID = new TreeMap<>();
    static final Map<String, IProperty<?>> BY_NAME = new TreeMap<>();
    static final String[] OPTION_PACKAGES = {"org.eclipse.elk.alg.layered.options.", "org.eclipse.elk.core.options.",
            "org.eclipse.elk.alg.layered.components."}; // the last one: ComponentOrderingStrategy

    static void discoverProperties() throws ReflectiveOperationException {
        for (Class<?> k : List.of(LayeredOptions.class, CoreOptions.class, InternalProperties.class, LabelManagementOptions.class)) {
            for (Field f : k.getFields()) {
                if (Modifier.isStatic(f.getModifiers()) && IProperty.class.isAssignableFrom(f.getType())) {
                    IProperty<?> p = (IProperty<?>) f.get(null);
                    BY_ID.putIfAbsent(p.getId(), p);
                    BY_NAME.putIfAbsent(f.getName(), p);
                }
            }
        }
    }

    static IProperty<?> propertyById(String id) {
        IProperty<?> p = BY_ID.get(id);
        if (p == null) {
            throw new LayeredPipelineVectors.Bug("unknown property id " + id);
        }
        return p;
    }

    /** The id of the property declared under the Java constant name (LayeredOptions, CoreOptions, InternalProperties). */
    static String pid(String constant) {
        IProperty<?> p = BY_NAME.get(constant);
        if (p == null) {
            throw new LayeredPipelineVectors.Bug("unknown property constant " + constant);
        }
        return p.getId();
    }

    static Map<String, Object> tv(String t, Object v) {
        return scalar(t, v);
    }

    static Map<String, Object> Z(boolean b) {
        return tv("bool", b);
    }

    static Map<String, Object> E(String type, Enum<?> value) {
        Map<String, Object> m = tagged("enum", type);
        m.put("n", value.name());
        return m;
    }

    static Map<String, Object> E(String type, String name) {
        Map<String, Object> m = tagged("enum", type);
        m.put("n", name);
        return m;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object decode(Object c4) {
        if (c4 instanceof List<?> l) { return l.stream().map(LayeredPipelineVectors::decode).toList(); } // T11: a list value (the in-layer successor constraints)
        if (c4 instanceof Map<?, ?> r && r.containsKey("ref")) { return LayeredPipelineVectorsSteps.CURRENT.element((String) r.get("ref")); } // T11: {ref} = the LGraph element at that path
        if (!(c4 instanceof Map<?, ?> m)) {
            throw new LayeredPipelineVectors.Bug("cannot decode C4 value " + c4);
        }
        String t = (String) m.get("t");
        Object v = m.get("v");
        switch (t) {
            case "bool": return (Boolean) v;
            case "int": return ((Number) v).intValue();
            case "string": return (String) v;
            case "double": return LayeredPipelineVectorsRows.parseDoubleArg("property value", (String) v);
            case "enum": for (String pkg : OPTION_PACKAGES) {
                    try {
                        return Enum.valueOf((Class<? extends Enum>) Class.forName(pkg + m.get("c")), (String) m.get("n"));
                    } catch (ClassNotFoundException e) {
                        // try the next package
                    }
                }
                throw new LayeredPipelineVectors.Bug("unknown enum type " + m.get("c"));
            default: throw new LayeredPipelineVectors.Bug("unsupported C4 type " + t);
        }
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void setProperty(Object holder, String id, Object c4) {
        IProperty p = propertyById(id);
        Object value = decode(c4);
        if (holder instanceof LGraphElement e) {
            e.setProperty(p, value);
        } else if (holder instanceof ElkGraphElement e) {
            e.setProperty(p, value);
        } else {
            throw new LayeredPipelineVectors.Bug("not a property holder: " + holder);
        }
    }

    /** Gson tree to plain Java: objects LinkedHashMap, arrays ArrayList, whole numbers Integer. */
    static Object fromJson(JsonElement e) {
        if (e.isJsonNull()) {
            return null;
        } else if (e.isJsonObject()) {
            Map<String, Object> m = new LinkedHashMap<>();
            for (Map.Entry<String, JsonElement> en : e.getAsJsonObject().entrySet()) {
                m.put(en.getKey(), fromJson(en.getValue()));
            }
            return m;
        } else if (e.isJsonArray()) {
            List<Object> l = new ArrayList<>();
            for (JsonElement x : e.getAsJsonArray()) {
                l.add(fromJson(x));
            }
            return l;
        }
        JsonPrimitive p = e.getAsJsonPrimitive();
        if (p.isBoolean()) {
            return p.getAsBoolean();
        } else if (p.isNumber()) {
            return p.getAsInt();
        }
        return p.getAsString();
    }

    static long parseLongArg(String what, String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
        }
    }
}
