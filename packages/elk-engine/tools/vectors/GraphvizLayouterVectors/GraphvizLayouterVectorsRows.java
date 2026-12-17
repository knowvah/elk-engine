// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 2 of the recorder tools/vectors/GraphvizLayouterVectors.java: the profiles (layout options) and the row
// table. The helpers are one chain of superclasses (Dumps <- Rows <- the entry class); the header of the entry file
// documents the program, its inputs and the ref.
import java.util.*;
import org.eclipse.elk.alg.graphviz.dot.transform.NeatoModel;
import org.eclipse.elk.alg.graphviz.dot.transform.OverlapMode;
import org.eclipse.elk.alg.graphviz.layouter.GraphvizMetaDataProvider;
import org.eclipse.elk.core.options.*;
import org.eclipse.elk.graph.properties.IProperty;

class GraphvizLayouterVectorsRows extends GraphvizLayouterVectorsDumps {
    /** A profile: the Graphviz algorithm id (null: no Graphviz command) and the options set on the root and edges. */
    record Profile(String algorithm, Map<IProperty<?>, Object> graph, Map<IProperty<?>, Object> edges) { }

    /** One fake call's planned mode: mode and its file relative to tools/vectors (null for empty). */
    record Mode(String mode, String file) { }

    /**
     * One row. layout: the engine on the scenario, fixtures found under graphviz-layouter-output; error: the engine
     * with the given modes; provider: a GraphvizLayoutProvider called directly, initialize(parameter) first unless the
     * parameter is null.
     */
    record Row(String id, String family, String scenario, String profile, String initialize, List<Mode> modes) { }

    static final String ALG = "org.eclipse.elk.graphviz.";
    static final String NONE = "none";

    static Map<IProperty<?>, Object> props(Object... kv) {
        Map<IProperty<?>, Object> m = new LinkedHashMap<>();
        // Key and value alternate, so i + 1 < length is the same bound as i < length; written out so the pair access
        // below is visibly in bounds.
        for (int i = 0; i + 1 < kv.length; i += 2) {
            m.put((IProperty<?>) kv[i], kv[i + 1]);
        }
        return m;
    }

    static final Map<String, Profile> PROFILES = new LinkedHashMap<>();

    static void profile(String name, String command, Map<IProperty<?>, Object> graph) {
        PROFILES.put(name, new Profile(command == null ? null : ALG + command, graph, props()));
    }

    // The layouter-* profiles of tools/vectors/DotExportVectors/DotExportVectorsProfiles.java, with the same values,
    // set as layout options (Gv there = GraphvizMetaDataProvider here); "layouter-<command>" sets only the algorithm.
    // Added: layouter-dot-label-distance-2 (labelDistance 2, the other setEdgeLabels arm beside -1) and none.
    static {
        for (String c : List.of("dot", "neato", "fdp", "twopi", "circo")) {
            profile("layouter-" + c, c, props());
        }
        profile("layouter-invalid", null, props());
        profile("layouter-dot-opts", "dot", props(CoreOptions.DIRECTION, Direction.UP,
                GraphvizMetaDataProvider.ITERATIONS_FACTOR, 0.5, CoreOptions.HIERARCHY_HANDLING,
                HierarchyHandling.INCLUDE_CHILDREN, CoreOptions.INTERACTIVE, true, CoreOptions.EDGE_ROUTING,
                EdgeRouting.POLYLINE, GraphvizMetaDataProvider.CONCENTRATE, true, CoreOptions.SPACING_NODE_NODE, -1.0,
                GraphvizMetaDataProvider.LAYER_SPACING_FACTOR, 2.5, GraphvizMetaDataProvider.ADAPT_PORT_POSITIONS,
                false));
        profile("layouter-dot-left", "dot", props(CoreOptions.DIRECTION, Direction.LEFT,
                GraphvizMetaDataProvider.ITERATIONS_FACTOR, 2.0, CoreOptions.EDGE_ROUTING, EdgeRouting.ORTHOGONAL,
                CoreOptions.SPACING_NODE_NODE, 13.7));
        profile("layouter-dot-right", "dot", props(CoreOptions.DIRECTION, Direction.RIGHT,
                GraphvizMetaDataProvider.ITERATIONS_FACTOR, 0.0, CoreOptions.HIERARCHY_HANDLING,
                HierarchyHandling.SEPARATE_CHILDREN));
        profile("layouter-dot-down", "dot", props(CoreOptions.DIRECTION, Direction.DOWN, CoreOptions.EDGE_ROUTING,
                EdgeRouting.SPLINES));
        profile("layouter-neato-opts", "neato", props(CoreOptions.RANDOM_SEED, 0, GraphvizMetaDataProvider.EPSILON,
                0.25, GraphvizMetaDataProvider.NEATO_MODEL, NeatoModel.CIRCUIT, GraphvizMetaDataProvider.MAXITER, 77,
                GraphvizMetaDataProvider.OVERLAP_MODE, OverlapMode.NONE, CoreOptions.SPACING_NODE_NODE, -5.0,
                CoreOptions.SEPARATE_CONNECTED_COMPONENTS, true, CoreOptions.HIERARCHY_HANDLING,
                HierarchyHandling.INCLUDE_CHILDREN, CoreOptions.INTERACTIVE, true));
        profile("layouter-neato-seed", "neato", props(CoreOptions.RANDOM_SEED, -7, GraphvizMetaDataProvider.EPSILON,
                0.0, GraphvizMetaDataProvider.NEATO_MODEL, NeatoModel.SUBSET, GraphvizMetaDataProvider.OVERLAP_MODE,
                OverlapMode.SCALEXY, GraphvizMetaDataProvider.MAXITER, 0));
        profile("layouter-neato-positive-seed", "neato", props(CoreOptions.RANDOM_SEED, 42,
                GraphvizMetaDataProvider.NEATO_MODEL, NeatoModel.SHORTPATH));
        profile("layouter-fdp-opts", "fdp", props(GraphvizMetaDataProvider.MAXITER, 12,
                GraphvizMetaDataProvider.OVERLAP_MODE, OverlapMode.COMPRESS, CoreOptions.SEPARATE_CONNECTED_COMPONENTS,
                false, CoreOptions.SPACING_NODE_NODE, 33.3, GraphvizMetaDataProvider.CONCENTRATE, true));
        profile("layouter-twopi-opts", "twopi", props(CoreOptions.SPACING_NODE_NODE, -1.0,
                GraphvizMetaDataProvider.OVERLAP_MODE, OverlapMode.SCALE));
        profile("layouter-circo-opts", "circo", props(CoreOptions.SPACING_NODE_NODE, -1.0,
                CoreOptions.SEPARATE_CONNECTED_COMPONENTS, true, GraphvizMetaDataProvider.OVERLAP_MODE, OverlapMode.NONE));
        profile("layouter-invalid-opts", null, props(CoreOptions.SPACING_NODE_NODE, -1.0,
                GraphvizMetaDataProvider.OVERLAP_MODE, OverlapMode.NONE));
        edgeProfile("layouter-dot-labels", props(GraphvizMetaDataProvider.LABEL_DISTANCE, -1.0,
                GraphvizMetaDataProvider.LABEL_ANGLE, 30.5));
        edgeProfile("layouter-dot-label-distance", props(GraphvizMetaDataProvider.LABEL_DISTANCE, 0.0,
                GraphvizMetaDataProvider.LABEL_ANGLE, 0.1));
        edgeProfile("layouter-dot-label-distance-2", props(GraphvizMetaDataProvider.LABEL_DISTANCE, 2.0));
        profile(NONE, null, props());
    }

    static void edgeProfile(String name, Map<IProperty<?>, Object> edges) {
        PROFILES.put(name, new Profile(ALG + "dot", props(), edges));
    }

    static final List<Row> ROWS = new ArrayList<>();

    /** layout rows: the scenario under each profile; a profile without a Graphviz command becomes a provider row. */
    static void cases(String scenario, String... profiles) {
        for (String p : profiles) {
            if (PROFILES.get(p).algorithm() == null) {
                ROWS.add(new Row(PROVIDER + "/" + scenario + "/" + p, PROVIDER, scenario, p, "INVALID", List.of()));
            } else {
                ROWS.add(new Row(LAYOUT + "/" + scenario + "/" + p, LAYOUT, scenario, p, null, null));
            }
        }
    }

    static void provider(String scenario, String name, String parameter) {
        ROWS.add(new Row(PROVIDER + "/" + scenario + "/" + name, PROVIDER, scenario, NONE, parameter, List.of()));
    }

    static void error(String name, Mode mode) {
        ROWS.add(new Row(ERROR + "/flat-basic/" + name, ERROR, "flat-basic", "layouter-dot", null, List.of(mode)));
    }

    // The layouter-* cases of DotExportVectorsProfiles.EXPORT_CASES, in its order, plus the label distance 2 row.
    static {
        cases("edge-label-no-font-size", "layouter-dot");
        cases("edge-labels", "layouter-dot", "layouter-dot-labels", "layouter-dot-label-distance",
                "layouter-dot-label-distance-2", "layouter-neato", "layouter-circo", "layouter-twopi");
        cases("edge-labels-right", "layouter-dot", "layouter-dot-labels");
        cases("empty", "layouter-dot");
        cases("flat-basic", "layouter-dot", "layouter-neato", "layouter-fdp", "layouter-twopi", "layouter-circo",
                "layouter-invalid", "layouter-dot-opts", "layouter-dot-left", "layouter-dot-right", "layouter-dot-down",
                "layouter-neato-opts", "layouter-neato-seed", "layouter-neato-positive-seed", "layouter-fdp-opts",
                "layouter-twopi-opts", "layouter-circo-opts", "layouter-invalid-opts");
        cases("flat-positions", "layouter-dot", "layouter-dot-opts");
        cases("hierarchy", "layouter-dot", "layouter-dot-opts", "layouter-dot-right", "layouter-fdp",
                "layouter-neato-opts");
        cases("labels-escape", "layouter-dot");
        cases("ports-sides", "layouter-dot", "layouter-neato");
        cases("self-loops", "layouter-dot", "layouter-neato");
        // GraphvizLayoutProvider's own arms: the early return, no initialize, an unknown command name.
        provider("empty", "initialize-DOT", "DOT");
        provider("flat-basic", "uninitialized", null);
        provider("flat-basic", "initialize-BOGUS", "BOGUS");
        // The GraphvizException texts (fake modes on hand-written files).
        error("stderr", new Mode(STDERR, HAND_WRITTEN + "/long.stderr"));
        error("empty", new Mode(EMPTY, null));
        error("garbage", new Mode(GARBAGE, HAND_WRITTEN + "/garbage.dot"));
        error("no-graph", new Mode(REPLAY, HAND_WRITTEN + "/no-graph.dot"));
    }
}
