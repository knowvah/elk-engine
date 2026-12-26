// SPDX-License-Identifier: EPL-2.0
// Helper 7 of 8 of the recorder tools/vectors/LayeredLabelsVectors.java (issue #143):
// group sites and the build of the file.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.elk.alg.layered.intermediate.IntermediateProcessorStrategy;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

abstract class LayeredLabelsVectorsSites extends LayeredLabelsVectorsMutants {

    // Group sites (T16): one step row per scenario of plans/layered-labels/unreached.md. Expectations come from the oracle only.

    static List<Spec> SITES;
    static final String LCC = "LAYERING_LAYER_CHOICE_CONSTRAINT", PCC = "CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT",
            PRED = "CROSSING_MINIMIZATION_IN_LAYER_PRED_OF", SUCC = "CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF",
            LC = "LAYERING_LAYER_CONSTRAINT", COMMENT_BOX = "COMMENT_BOX", CENTER_STRATEGY = "EDGE_LABELS_CENTER_LABEL_PLACEMENT_STRATEGY";

    /** sites/<id>: stop != null: the chain up to the stop and a dump; otherwise [labelManager,] importGraph, normalise, <terminal>. */
    static void site(String id, String elk, String stop, String terminal, boolean manager) {
        List<Object> st;
        if (stop != null) {
            st = chainOf(elk, null, stop, manager);
            st.add(dump());
        } else {
            planOfGraph(elk, null, manager);
            st = new ArrayList<>();
            if (manager) {
                st.add(S("labelManager", SHRINK));
            }
            st.add(imp(null));
            st.add(norm());
            st.add(S(terminal));
        }
        SITES.add(new Spec("sites/" + id, "sites", null, () -> ElkGraphJson.forGraph(elk).toElk(), null, new TreeMap<>(), null, st, null));
    }

    /** A site with a dump at the stop and, as <id>/layout, the whole layout. */
    static void siteAndLayout(String id, String elk, String stop) {
        site(id, elk, stop, null, false);
        site(id + "/layout", elk, null, "layout", false);
    }

    /** A node of 30 x 30 with layout options (constant, value, ...). */
    static String nd(String id, String... opts) {
        return kn(id, 30, 30, null, opts);
    }

    /** A graph of the interactive rows: the root asks for position and layer ids; direction null leaves it undefined. */
    static String gi(String direction, String nodes, String edges) {
        return flat((direction == null ? "" : ropts("DIRECTION", direction) + ",") + ropts("GENERATE_POSITION_AND_LAYER_IDS", "true"), nodes, edges);
    }

    static void interactiveSite(String id, String direction, String nodes, String edges) {
        site("InteractiveLayeredGraphVisitor/" + id, gi(direction, nodes, edges), null, "interactive", false);
    }

    /** A node with FIXED_SIDE ports on the given sides (ids <id>.p0 ...) and further options (constant, value, ...). */
    static String fixedNode(String id, String[] opts, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pj(id, i, sides[i], null));
        }
        return nodeJson(id, null, ropts(Stream.concat(Stream.of("PORT_CONSTRAINTS", FS), Arrays.stream(opts)).toArray(String[]::new)),
                "\"ports\":[" + String.join(",", ports) + "]");
    }

    static String labelled(String id, String src, String tgt, int w) {
        return edl(id, src, tgt, lab("l" + id, w, 10, null));
    }

    static void siteSpecs(List<Spec> out) {
        SITES = out;
        // Sc1: the segment graph of LinearSegmentsNodePlacer, logged per component (two components: several segments, and one)
        site("JsonDebugUtil/segmentGraph", flat(ropts("NODE_PLACEMENT_STRATEGY", "LINEAR_SEGMENTS", "SEPARATE_CONNECTED_COMPONENTS", "true"),
                join(nd("a"), nd("b"), nd("c"), nd("d")), eds("a>b", "b>c", "a>c")), null, "logging", false);
        interactiveSites();
        commentSites();
        labelSites();
        handOffSites();
        mutantSites();
    }

    /** The graphs of LayeredLabelsVectorsMutants (issue #194), after every earlier row. */
    static void mutantSites() {
        for (String[] graph : mutantGraphs()) {
            String id = graph[0], kind = graph[1], elk = graph[2];
            switch (kind) {
                case "stop" -> site(id, elk, "LABEL_SIDE_SELECTOR", null, false);
                case "interactive" -> site(id, elk, null, "interactive", false);
                case "layout", "manager" -> site(id, elk, null, "layout", kind.equals("manager"));
                default -> throw new LayeredLabelsVectors.Bug("unknown kind " + kind + " of " + id);
            }
        }
    }

    static void interactiveSites() {
        String r = "RIGHT", chain = eds("a>b", "b>c", "c>d");
        // Sc2
        interactiveSite("layerChoice/minusOne", r, join(nd("a"), nd("b"), nd("c"), nd("d", LCC, "-1")), chain);
        interactiveSite("layerChoice/all", r, join(nd("a", LCC, "0"), nd("b", LCC, "1"), nd("c", LCC, "1"), nd("d", LCC, "2")), chain);
        // Sc3: four unconnected nodes and a chain x > y
        String xy = eds("x>y");
        interactiveSite("layerRelative/succ", r, join(nd("a", LCC, "1", SUCC, "b"), nd("b"), nd("c"), nd("d"), nd("x"), nd("y")), xy);
        interactiveSite("layerRelative/targetRelative", r, join(nd("a", LCC, "1", PRED, "b"), nd("b", PRED, "c"), nd("c"), nd("d"), nd("x"),
                nd("y")), xy);
        interactiveSite("layerRelative/referencedChoice", r, join(nd("a", PRED, "b"), nd("b", LCC, "1"), nd("c"), nd("d"), nd("x"), nd("y")), xy);
        // Sc4
        String abc = eds("a>b", "b>c");
        interactiveSite("shift/existingLayer", r, join(nd("a", LCC, "0"), nd("b"), nd("c")), abc);
        interactiveSite("shift/ports", r, join(fixedNode("a", new String[] {LCC, "0"}, E_), fixedNode("b", new String[0], W_, E_),
                fixedNode("c", new String[0], W_)), join(edl("e0", "a.p0", "b.p0"), edl("e1", "b.p1", "c.p0")));
        // Sc5: one layer of unconnected nodes
        String none = "";
        interactiveSite("positionRelative/pred", r, join(nd("a", PCC, "0", PRED, "b"), nd("b", SUCC, "c"), nd("c"), nd("d"), nd("e")), none);
        interactiveSite("positionRelative/succ", r, join(nd("a", PCC, "2", SUCC, "b"), nd("b", PCC, "1"), nd("c"), nd("d"), nd("e")), none);
        interactiveSite("positionRelative/bothTargetChoice", r, join(nd("x", PRED, "y", SUCC, "z"), nd("y", PCC, "2"), nd("z"), nd("v"), nd("w")), none);
        interactiveSite("positionRelative/bothTargetPred", r, join(nd("x", PRED, "y", SUCC, "z"), nd("y", PRED, "w"), nd("z"), nd("w"), nd("v")), none);
        interactiveSite("positionRelative/oneTargetChoice", r, join(nd("a", PRED, "b"), nd("b", PCC, "1"), nd("c", SUCC, "d"), nd("d", PCC, "2"),
                nd("e")), none);
        // Sc6
        interactiveSite("circle/pred", r, join(nd("a", PRED, "b"), nd("b", PRED, "a"), nd("c")), none);
        interactiveSite("circle/succ", r, join(nd("a", SUCC, "b"), nd("b", SUCC, "a"), nd("c")), none);
        // Sc7: s has position choice 1
        interactiveSite("swap/unrelated", r, join(nd("s", PCC, "1"), nd("a"), nd("b"), nd("c")), none);
        interactiveSite("swap/chain", r, join(nd("s", PCC, "1"), nd("r", PRED, "u0"), nd("u0"), nd("u1"), nd("u2")), none);
        interactiveSite("swap/chainAtEnd", r, join(nd("s", PCC, "1"), nd("r", PRED, "u0"), nd("u0")), none);
        interactiveSite("swap/backward", r, join(nd("s", PCC, "2"), nd("x", PRED, "y"), nd("y", PRED, "z"), nd("z")), none);
        interactiveSite("swap/longChain", r, join(nd("s", PCC, "1"), nd("r", PRED, "u0"), nd("u0"), nd("v", SUCC, "w"), nd("w")), none);
        // Sc8: no direction on the root
        interactiveSite("undefinedDirection", null, join(nd("a"), nd("b"), nd("c")), eds("a>c", "b>c"));
    }

    static void commentSites() {
        // Sc9: a comment box with four oddly connected edges (two of them share a port with another edge)
        siteAndLayout("CommentPreprocessor/oddlyConnected", flat("", join(comment("c", 40, 20, null), pnode("a", FS, null, W_), nd("d"), nd("b"),
                pnode("e", FS, null, E_), nd("f"), nd("g")), join(edl("e0", "c", "a.p0"), edl("e1", "a.p0", "d"), edl("e2", "c", "b"),
                edl("e3", "e.p0", "c"), edl("e4", "f", "e.p0"), edl("e5", "g", "c"))), "COMMENT_PREPROCESSOR");
        // Sc10: the label sits at the top, so the bottom is favoured; the fourth box goes to the top
        String n10 = kn("n", 60, 60, labels(labAt("L", 20, 10, 0, 0)));
        siteAndLayout("CommentPreprocessor/fourBoxes", flat("", join(n10, comment("c0", 40, 20, null), comment("c1", 40, 20, null),
                comment("c2", 40, 20, null), comment("c3", 40, 20, null)), join(edl("e0", "c0", "n"), edl("e1", "c1", "n"), edl("e2", "c2", "n"),
                edl("e3", "c3", "n"))), "COMMENT_PREPROCESSOR");
        // Sc11: an idle explicit port on the box before the port of its edge
        String box = fixedNode("c", new String[] {COMMENT_BOX, "true"}, E_);
        site("CommentPostprocessor/idlePort", flat("", join(box, nd("n")), edl("e0", "c", "n")), null, "layout", false);
        // Sc14: attached comments of a node without a label, under a label manager
        site("LabelManagementProcessor/comments", flat("", join(nd("n"), comment("c1", 40, 20, labels(lab("a wide label of the first box", 160, 10, null))),
                comment("c2", 40, 20, labels(lab("a wide label of the second box", 180, 10, null))), comment("c3", 40, 20, null)),
                join(edl("e1", "c1", "n"), edl("e2", "c2", "n"), edl("e3", "c3", "n"))), null, "layout", true);
    }

    static void labelSites() {
        // Sc12: a negative thickness on an edge with a center label
        String thick = "{\"id\":\"e0\",\"sources\":[\"a\"],\"targets\":[\"b\"],\"layoutOptions\":{\"" + pid("EDGE_THICKNESS") + "\":\"-2\"},"
                + labels(lab("wide", 40, 10, null)) + "}";
        siteAndLayout("LabelDummyInserter/negativeThickness", flat("", join(nd("a"), nd("b")), thick), "LABEL_DUMMY_INSERTER");
        // Sc13: every label is wider than any layer; three of them span two or more layers
        String slim = ropts(CENTER_STRATEGY, "SPACE_EFFICIENT_LAYER");
        site("LabelDummySwitcher/spaceEfficient", flat(slim, join(kn("a", 20, 30, null), kn("b", 20, 30, null), kn("c", 20, 30, null),
                kn("d", 20, 30, null), kn("e", 20, 30, null)), join(edl("e0", "a", "b"), edl("e1", "b", "c"), edl("e2", "c", "d"), edl("e3", "d", "e"),
                labelled("e4", "a", "e", 100), labelled("e5", "a", "d", 80), labelled("e6", "b", "e", 60), labelled("e7", "c", "e", 90))),
                "LABEL_DUMMY_SWITCHER", null, false);
        spaceEfficientSites(slim);
        // Sc15: layer splits 2, 3 and 4 in one layer: the minimum is taken
        site("AlternatingLayerUnzipper/mixedSplit", flat(ropts("LAYER_UNZIPPING_STRATEGY", "ALTERNATING", "CONSIDER_MODEL_ORDER_STRATEGY",
                "NODES_AND_EDGES"), join(nd("s"), nd("x", LAYER_SPLIT, "2"), nd("y", LAYER_SPLIT, "3"), nd("z", LAYER_SPLIT, "4")),
                eds("s>x", "s>y", "s>z")), ALU, null, false);
        unzipperSites();
    }

    /**
     * Siblings of Sc15 (issue #125, plans/unzipper-mutants/mutants.md): graphs on which a one-edit mutant of the unzipper that no recorded
     * row told from the Java gives other layers (AlternatingLayerUnzipper.java:68-100, 160-208, 263-291). Model order keeps a layer's input
     * order; the heuristic compares (widest node + layer spacing term) / (average height + node spacing term) with nodes / 4.
     */
    static void unzipperSites() {
        String unzip = ropts("LAYER_UNZIPPING_STRATEGY", "ALTERNATING", "CONSIDER_MODEL_ORDER_STRATEGY", "NODES_AND_EDGES");
        String fan = eds("s>a", "s>b", "s>c", "s>d", "a>e", "b>f", "c>g", "d>h");
        // A14, A16, A19, A40, A41, A55, A56: 2 * edgeNodeBetweenLayers = 80 is the width term and only the last node of a layer asks for
        // the heuristic; a..d (30 x 100) give 110 / 120 < 1 and are split, e..h (30 x 90) give 110 / 110 = 4 / 4.0 and are skipped
        site("AlternatingLayerUnzipper/heuristicEdgeNode", flat(unzip + "," + ropts("SPACING_EDGE_NODE_BETWEEN_LAYERS", "40"),
                join(nd("s"), kn("a", 30, 100, null), kn("b", 30, 100, null), kn("c", 30, 100, null), kn("d", 30, 100, null, MINIMIZE, "true"),
                        kn("e", 30, 90, null), kn("f", 30, 90, null), kn("g", 30, 90, null), kn("h", 30, 90, null, MINIMIZE, "true")), fan),
                ALU, null, false);
        // A14, A18, A40, A42, A56: nodeNodeBetweenLayers = 100 is the width term and edgeNode = 60 > nodeNode the height term;
        // a..d (30 x 30) give 130 / 90 >= 1 and are skipped, e..h (30 x 90) give 130 / 150 < 1 and are split
        site("AlternatingLayerUnzipper/heuristicSpacings", flat(unzip + "," + ropts("SPACING_EDGE_NODE", "60", "SPACING_NODE_NODE_BETWEEN_LAYERS",
                "100"), join(nd("s"), nd("a", MINIMIZE, "true"), nd("b"), nd("c"), nd("d"), kn("e", 30, 90, null, MINIMIZE, "true"),
                        kn("f", 30, 90, null), kn("g", 30, 90, null), kn("h", 30, 90, null)), fan), ALU, null, false);
        // A51, A53, S18: the layer is a (two outgoing edges), the dummy of s>t, b, c; only the last node, c, sets split 3 and no reset.
        // b's dummy in the second sub-layer comes after the moved dummy: a's placeholder kept the node index up (:234-238, :272-284)
        site("AlternatingLayerUnzipper/lastNode", flat(unzip, join(nd("s"), nd("a"), nd("b"), nd("c", LAYER_SPLIT, "3", RESET_LONG, "false"),
                nd("x"), nd("y"), nd("t")), eds("s>a", "s>t", "s>b", "s>c", "a>x", "a>y", "b>t")), ALU, null, false);
    }

    /**
     * Siblings of Sc13 (issue #48, plans/label-switcher-mutants/mutants.md): graphs on which a one-edit mutant of the space-efficient
     * strategy (LabelDummySwitcher.java:407-530) that Sc13 cannot tell from the Java gives another layer. Chains as in Sc13.
     */
    static void spaceEfficientSites(String slim) {
        String stop = "LABEL_DUMMY_SWITCHER", chain = join(edl("e0", "a", "b"), edl("e1", "b", "c"), edl("e2", "c", "d"), edl("e3", "d", "e"));
        // M6, M7, M8, M14, M17, M26: a 0-wide label (the one trivial "wider layer" fit), a label as wide as its first layer (b), and a
        // tie between the potential widths of two layers (the leftmost wins)
        site("LabelDummySwitcher/spaceEfficient-fitsAndTies", flat(slim, join(kn("a", 20, 30, null), kn("b", 50, 30, null), kn("c", 20, 30, null),
                kn("d", 50, 30, null), kn("e", 20, 30, null)), join(chain, labelled("e4", "a", "d", 0), labelled("e5", "a", "d", 50),
                labelled("e6", "b", "e", 80))), stop, null, false);
        // M10, M14, M17, M18: a vertical layout, where every layer width starts at 0 (LGraphUtil.java:316-318) and a label's height is
        // its extent along the layers; two unassigned labels share layers 1 and 2 and the last, narrowest one counts
        String down = slim + "," + ropts("DIRECTION", "DOWN");
        String five = join(kn("a", 20, 30, null), kn("b", 20, 30, null), kn("c", 20, 30, null), kn("d", 20, 30, null), kn("e", 20, 30, null));
        site("LabelDummySwitcher/spaceEfficient-vertical", flat(down, five, join(chain, edl("e4", "a", "d", lab("le4", 40, 30, null)),
                edl("e5", "a", "e", lab("le5", 40, 50, null)), edl("e6", "a", "e", lab("le6", 40, 80, null)))), stop, null, false);
        // M11 (a NaN potential width) has no row: a NaN label-label spacing makes the label dummies of a vertical layout NaN wide
        // (LabelDummyInserter.java:95,111), and a NaN in a recorded value stops the recording (hex)
    }

    static void handOffSites() {
        // H1: label dummies in front of FIRST and behind LAST
        String h1 = flat("", join(nd("fs", LC, "FIRST_SEPARATE"), nd("f", LC, "FIRST"), nd("m"), nd("l", LC, "LAST"), nd("ls", LC, "LAST_SEPARATE")),
                join(labelled("e0", "fs", "f", 30), labelled("e1", "l", "ls", 30), edl("e2", "f", "m"), edl("e3", "m", "l")));
        siteAndLayout("LayerConstraintPostprocessor/labelLayers", h1, "LAYER_CONSTRAINT_POSTPROCESSOR");
        // H2
        String h2 = flat(ropts("LAYERING_STRATEGY", "BF_MODEL_ORDER"), join(nd("a"), nd("b"), nd("c")),
                join(labelled("e0", "a", "b", 30), labelled("e1", "b", "c", 30), labelled("e2", "a", "c", 30)));
        site("BreadthFirstModelOrderLayerer/labels", h2, P2 + "/BF_MODEL_ORDER", null, false);
        // H3
        String h3 = flat(ropts("LAYERING_STRATEGY", "DF_MODEL_ORDER"), join(nd("a"), nd("b"), nd("c"), nd("d"), nd("e")),
                join(labelled("e0", "a", "b", 30), labelled("e1", "c", "d", 30), labelled("e2", "d", "e", 30)));
        site("DepthFirstModelOrderLayerer/labels", h3, P2 + "/DF_MODEL_ORDER", null, false);
        // H4: model order node promotion over label layers
        for (String v : List.of("LEFT_TO_RIGHT", "RIGHT_TO_LEFT")) {
            String ro = ropts("LAYERING_NODE_PROMOTION_STRATEGY", "MODEL_ORDER_" + v);
            // all edges carry a center label: the layer after a candidate holds only label dummies; the two graphs found by a search
            // over random graphs (labels connected to the candidate with the far end more than 2 layers away, left to right and right to left)
            int[][] pairs = v.equals("LEFT_TO_RIGHT") ? new int[][] {{0, 5}, {1, 2}, {1, 3}, {2, 4}, {3, 5}, {4, 5}}
                    : new int[][] {{0, 1}, {0, 2}, {0, 5}, {1, 4}, {4, 6}, {5, 6}};
            List<String> kids = new ArrayList<>(), edgeJson = new ArrayList<>();
            for (int i = 0; i < (v.equals("LEFT_TO_RIGHT") ? 6 : 7); i++) {
                kids.add(nd("n" + i));
            }
            for (int i = 0; i < pairs.length; i++) {
                edgeJson.add(labelled("e" + i, "n" + pairs[i][0], "n" + pairs[i][1], 30));
            }
            site("NodePromotion/modelOrderLabels/" + v, flat(ro, String.join(",", kids), String.join(",", edgeJson)), "NODE_PROMOTION", null, false);
            // the unlabelled edges n0 > n3 and n2 > n3 keep the label layer after n0 from blocking; n1 has no model order (a normal node in the next layer)
            if (v.equals("LEFT_TO_RIGHT")) {
                String m1Edges = join(labelled("e0", "n0", "n1", 30), edl("e1", "n0", "n3"), edl("e2", "n2", "n3"));
                site("NodePromotion/modelOrderLabels/" + v + "/blocked", flat(ro, join(nd("n0"), nd("n1"), nd("n2"), nd("n3")), m1Edges),
                        "NODE_PROMOTION", null, false);
                site("NodePromotion/modelOrderLabels/" + v + "/noModelOrder", flat(ro, join(nd("n0"), nd("n1", "CONSIDER_MODEL_ORDER_NO_MODEL_ORDER", "true"),
                        nd("n2"), nd("n3")), m1Edges), "NODE_PROMOTION", null, false);
            }
        }
        // H5
        site("HyperedgeDummyMerger/labelledSameTarget", flat("", join(fixedNode("a", new String[0], E_), fixedNode("b", new String[0], E_),
                nd("m1"), nd("m2"), fixedNode("t", new String[0], W_)), join(labelled("e0", "a.p0", "t.p0", 30), labelled("e1", "b.p0", "t.p0", 30),
                edl("e2", "a", "m1"), edl("e5", "b", "m1"), edl("e3", "m1", "m2"), edl("e4", "m2", "t"))), "HYPEREDGE_DUMMY_MERGER", null, false);
        // H6
        siteAndLayout("SortByInputModelProcessor/northSouthInOut", flat(ropts("CONSIDER_MODEL_ORDER_STRATEGY", "NODES_AND_EDGES", "CONSIDER_MODEL_ORDER_CROSSING_COUNTER_NODE_INFLUENCE", "0.5"),
                join(fixedNode("a", new String[0], N_), fixedNode("b", new String[0], N_), nd("c")), join(edl("e0", "a.p0", "b.p0"), edl("e1", "b.p0", "c"))),
                P3 + "/LAYER_SWEEP");
    }

    // Building the file

    static final boolean MARKERS = System.getenv("LABELS_MARKERS") != null;
    static final boolean DISCOVER = System.getenv("LABELS_DISCOVER") != null;
    static final String FILTER = System.getenv("LABELS_FILTER");
    static final String GROUPS = "full,models,scenarios,sites";

    static String fileText(Map<String, Integer> counts, List<Row> rows) {
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredLabelsVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        return out.append("  ]\n}\n").toString();
    }

    /** Every IntermediateProcessorStrategy member is in exactly one of the ported sets or the refusal categories. */
    static void checkClassification() {
        for (IntermediateProcessorStrategy m : IntermediateProcessorStrategy.values()) {
            int sets = (SEVEN_B.contains(m.name()) ? 1 : 0) + (SEVEN_C.contains(m.name()) ? 1 : 0) + (SEVEN_D.contains(m.name()) ? 1 : 0)
                    + (SEVEN_E.contains(m.name()) ? 1 : 0) + (SEVEN_F.contains(m.name()) ? 1 : 0) + (SEVEN_F2.contains(m.name()) ? 1 : 0)
                    + (REFUSAL_CATEGORIES.containsKey(m.name()) ? 1 : 0);
            if (sets != 1) {
                throw new LayeredLabelsVectors.Bug("IntermediateProcessorStrategy." + m.name() + " is in " + sets + " of the ported sets and refusal categories");
            }
        }
    }

    static final Map<String, Long> BYTES = new TreeMap<>();

    /** Records every row; returns the output file text. */
    static String buildAll() {
        RAN.clear();
        REFUSED_BY_CATEGORY.clear();
        NOT_IN_PLAN.clear();
        FAMILIES.clear();
        BYTES.clear();
        buildProcessorNames();
        checkClassification();
        List<Spec> specs = new ArrayList<>();
        List<Spec> fulls = new ArrayList<>();
        modelSpecs(specs, fulls, modelFiles());
        scenarioSpecs(specs);
        siteSpecs(specs);
        specs.addAll(0, fulls);
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String group : GROUPS.split(",")) {
            counts.put(group, 0);
        }
        List<Row> rows = new ArrayList<>();
        for (Spec s : specs) {
            if (!ids.add(s.id())) {
                throw new IllegalStateException("duplicate row id " + s.id());
            }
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
            try {
                rows.add(buildRow(s));
            } catch (LayeredLabelsVectors.Refusal r) {
                String category = REFUSAL_CATEGORIES.get(r.member);
                if (DISCOVER) {
                    System.err.println("DISCOVER refusal " + s.id() + " " + r.member + (category == null ? "  OUTSIDE 7g/7h" : ""));
                } else if (category == null) {
                    throw r;
                }
                REFUSED_BY_CATEGORY.merge(category == null ? "OUTSIDE 7g/7h" : category, 1, Integer::sum);
                continue;
            } catch (LayeredLabelsVectors.NotInPlan e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                NOT_IN_PLAN.merge(s.id().split("/")[3], 1, Integer::sum);
                continue;
            } catch (NullPointerException | IndexOutOfBoundsException e) {
                if (DISCOVER) {
                    System.err.println("DISCOVER oracle throws " + s.id() + " " + e.getClass().getSimpleName() + "@" + e.getStackTrace()[0]);
                    continue;
                }
                throw e;
            }
            counts.merge(s.group(), 1, Integer::sum);
            Row r = rows.get(rows.size() - 1);
            String[] p = r.id().split("/");
            BYTES.merge(p[0] + "/" + p[1], (long) r.json().length(), Long::sum);
            BYTES.merge("model " + (p[0].equals("full") ? p[2] : p[0].equals("models") ? p[1] : p[1] + "/" + p[2]), (long) r.json().length(), Long::sum);
        }
        if (FILTER == null) {
            checkCoverage();
        }
        System.err.println("max BFS_NODE_ORDER sources " + maxBfsSources);
        REFUSED_BY_CATEGORY.forEach((k, n) -> System.err.println("accepted refusal category " + k + ": " + n + " rows"));
        NOT_IN_PLAN.forEach((k, n) -> System.err.println("stop not in the algorithm (skipped) " + n + " rows: " + k));
        if (System.getenv("LABELS_STATS") != null) {
            BYTES.forEach((kind, v) -> System.err.println("STATS " + v + " " + kind));
        }
        System.err.println("rows " + rows.size() + " " + counts);
        return fileText(counts, rows);
    }

    /** Every arm of this brief ran in a step row, two graphs per arm and direction; the interactive and logged rows exist. */
    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (String m : SEVEN_F2) {
            if (!RAN.contains(m)) {
                missing.add(m);
            }
            for (String d : ALL_DIRECTIONS) {
                if (FAMILIES.getOrDefault(m + "/" + d, 0) < 2) {
                    missing.add("two scenarios of " + m + " in direction " + d);
                }
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row covers " + missing);
        }
        System.err.println("skipped stops are listed above; row timeouts: 0 (a timeout stops the recording)");
    }

    static void setup(String vectorsDir) throws Exception {
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/layered-labels-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1"); // the seed properties of tools/oracle/run.sh (F4)
        System.setProperty("org.eclipse.elk.graph.util.identifierSeed", "1");
        ElkGraphStandaloneSetup.doSetup();
        REPO = vectorsDir == null ? null : Path.of(vectorsDir).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
    }
}
