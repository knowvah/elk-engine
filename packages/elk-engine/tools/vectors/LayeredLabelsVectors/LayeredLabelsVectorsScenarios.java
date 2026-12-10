// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 7 of the recorder tools/vectors/LayeredLabelsVectors.java (issue #143):
// the ELK JSON builders, the label families and group scenarios.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.elk.alg.layered.options.CenterEdgeLabelPlacementStrategy;
import org.eclipse.elk.alg.layered.options.EdgeLabelSideSelection;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkLabel;

abstract class LayeredLabelsVectorsScenarios extends LayeredLabelsVectorsRows {

    // ELK JSON builders of this brief: labels, comments, unzipping, interactive

    static String lab(String text, int w, int h, String placement) {
        return "{\"text\":\"" + text + "\",\"width\":" + w + ",\"height\":" + h
                + (placement == null ? "" : ",\"layoutOptions\":{\"" + pid("EDGE_LABELS_PLACEMENT") + "\":\"" + placement + "\"}") + "}";
    }

    /** A label at a position (node labels: the CommentPreprocessor reads their y). */
    static String labAt(String text, int w, int h, int x, int y) {
        return "{\"text\":\"" + text + "\",\"width\":" + w + ",\"height\":" + h + ",\"x\":" + x + ",\"y\":" + y + "}";
    }

    static String labels(String... labels) {
        return "\"labels\":[" + String.join(",", labels) + "]";
    }

    static String edl(String id, String src, String tgt, String... labels) {
        return "{\"id\":\"" + id + "\",\"sources\":[\"" + src + "\"],\"targets\":[\"" + tgt + "\"]"
                + (labels.length == 0 ? "" : "," + labels(labels)) + "}";
    }

    /** A port (see pj) with a label of the given width. */
    static String pjl(String node, int index, String side, int labelWidth) {
        return pj(node, index, side, null).replace("\"height\":4", "\"height\":4," + labels(lab("p" + index, labelWidth, 8, null)));
    }

    /** A node with ports of the given sides and a label per port; pc may be null. */
    static String lnode(String id, String pc, int labelWidth, String extra, String... sides) {
        List<String> ports = new ArrayList<>();
        for (int i = 0; i < sides.length; i++) {
            ports.add(pjl(id, i, sides[i], labelWidth));
        }
        return nodeJson(id, null, pc == null ? null : ropts("PORT_CONSTRAINTS", pc),
                "\"ports\":[" + String.join(",", ports) + "]" + (extra == null ? "" : "," + extra));
    }

    static String comment(String id, int w, int h, String extra) {
        return kn(id, w, h, extra, "COMMENT_BOX", "true");
    }

    /** Center labels (or the given placement) on short and long edges: n0-n1, n1-n2 (two labels), n0-n2 (long), n2-n3. */
    static String gPlace(String ro, String placement) {
        return flat(ro, join(plain("n0"), kn("n1", 40, 30, null), plain("n2"), plain("n3")),
                join(edl("e0", "n0", "n1", lab("ab", 30, 12, placement)),
                        edl("e1", "n1", "n2", lab("cd", 24, 10, placement), lab("ef", 36, 10, placement)),
                        edl("e2", "n0", "n2", lab("long", 44, 14, placement)),
                        edl("e3", "n2", "n3", lab("gh", 20, 10, placement))));
    }

    /** End labels at nodes: tail, center and head labels, several labels of one placement on one edge. */
    static String gHeadTail(String ro) {
        return flat(ro, join(plain("n0"), plain("n1"), plain("n2"), plain("n3")),
                join(edl("e0", "n0", "n1", lab("t0", 20, 10, "TAIL"), lab("c0", 24, 10, "CENTER"), lab("h0", 20, 10, "HEAD")),
                        edl("e1", "n1", "n2", lab("t1", 26, 12, "TAIL"), lab("t1b", 18, 10, "TAIL")),
                        edl("e2", "n0", "n2", lab("h2", 22, 10, "HEAD")),
                        edl("e3", "n2", "n3", lab("h3", 30, 12, "HEAD"), lab("h3b", 14, 10, "HEAD"))));
    }

    /** A cycle: the back edge n2-n0 (center and tail labels) and n2-n1 (tail) are reversed by the cycle breaker. */
    static String gReversed(String ro) {
        return flat(ro, join(plain("n0"), plain("n1"), plain("n2")),
                join(edl("e0", "n0", "n1", lab("ab", 28, 10, "CENTER")), edl("e1", "n1", "n2", lab("bc", 24, 10, "HEAD")),
                        edl("e2", "n2", "n0", lab("back", 36, 12, "CENTER"), lab("bt", 20, 10, "TAIL")),
                        edl("e3", "n2", "n1", lab("bt2", 22, 10, "TAIL"))));
    }

    /** End labels at ports of each side (b has FIXED_SIDE ports W, E, N, S). */
    static String gPortLabels(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, E_, N_, S_), plain("c"), plain("d")),
                join(edl("e0", "a", "b.p0", lab("h0", 24, 10, "HEAD"), lab("t0", 20, 10, "TAIL")),
                        edl("e1", "b.p1", "c", lab("t1", 22, 10, "TAIL"), lab("h1", 26, 12, "HEAD")),
                        edl("e2", "a", "b.p2", lab("h2", 28, 10, "HEAD")),
                        edl("e3", "b.p3", "d", lab("t3", 24, 10, "TAIL")),
                        edl("e4", "a", "d", lab("m", 20, 10, "CENTER"))));
    }

    /** FX2: three parallel edges share the source port a.p0, the target node b and its port b.p0 (EndLabelSorter.java:160-177), plus a fourth to c. */
    static String gFx2(String ro) {
        return flat(ro, join(pnode("a", FS, null, E_), pnode("b", FS, null, W_), plain("c")),
                join(edl("e0", "a.p0", "b.p0", lab("h0", 30, 10, "HEAD"), lab("t0", 18, 10, "TAIL")),
                        edl("e1", "a.p0", "b.p0", lab("h1", 20, 14, "HEAD"), lab("t1", 26, 10, "TAIL"), lab("t1b", 10, 10, "TAIL")),
                        edl("e2", "a.p0", "b.p0", lab("h2", 24, 10, "HEAD"), lab("t2", 22, 12, "TAIL")),
                        edl("e3", "a.p0", "c", lab("h3", 20, 10, "HEAD"))));
    }

    /** Comment boxes on top and bottom (CommentPreprocessor.java:126-205): a (label above), b (label below: bottom first), box to node and node to box. */
    static String gCommentsFree(String ro) {
        return flat(ro, join(kn("a", 40, 30, labels(labAt("A", 20, 10, 5, 2))), kn("b", 40, 40, labels(labAt("B", 20, 10, 5, 28))),
                plain("c"), comment("k0", 40, 20, null), comment("k1", 50, 20, null), comment("k2", 40, 20, null),
                comment("k3", 30, 20, null), comment("k4", 36, 22, labels(lab("note", 30, 10, null)))),
                join(edl("e0", "a", "b"), edl("e1", "b", "c"), edl("c0", "k0", "a"), edl("c1", "k1", "a"), edl("c2", "k2", "b"),
                        edl("c3", "b", "k3"), edl("c4", "k4", "b")));
    }

    /** Nodes with isSideFixed() ports: b has a north port (onlyBottom), c a south port (onlyTop). */
    static String gCommentsFixed(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, E_, N_), pnode("c", FS, null, W_, S_), plain("d"), plain("e"),
                comment("k0", 40, 20, null), comment("k1", 40, 24, null), comment("k2", 36, 20, null), comment("k3", 44, 20, null)),
                join(edl("e0", "a", "b.p0"), edl("e1", "b.p1", "c.p0"), edl("e2", "d", "b.p2"), edl("e3", "c.p1", "e"),
                        edl("c0", "k0", "b"), edl("c1", "k1", "b"), edl("c2", "k2", "c"), edl("c3", "c", "k3")));
    }

    /** The graph of AlternatingLayerUnzipperTest: n0 -> children -> nf, n1 with options (layer split, reset, minimize); optional long edge n0 -> nf. */
    static String gUnzip(String ro, int children, boolean longEdge, String... n1Options) {
        List<String> kids = new ArrayList<>(List.of(plain("n0"), kn("n1", 30, 30, null, n1Options)));
        for (int i = 2; i <= children; i++) {
            kids.add(plain("n" + i));
        }
        kids.add(plain("nf"));
        List<String> edges = new ArrayList<>();
        for (int i = 1; i <= children; i++) {
            edges.add("n0>n" + i);
            edges.add("n" + i + ">nf");
        }
        if (longEdge) {
            edges.add("n0>nf");
        }
        return flat(ro + (ro.isEmpty() ? "" : ",") + ropts("LAYER_UNZIPPING_STRATEGY", "ALTERNATING", "CONSIDER_MODEL_ORDER_STRATEGY",
                "PREFER_EDGES"), String.join(",", kids), eds(edges.toArray(new String[0])));
    }

    /** Wide labels everywhere a label manager looks: center labels, end labels, node and port labels, a comment label (G6). */
    static String gManager(String ro) {
        return flat(ro, join(lnode("a", FS, 90, labels(labAt("Alpha node label", 200, 14, 0, 0)), E_, S_),
                lnode("b", FS, 90, labels(labAt("Bravo", 120, 14, 0, 0)), W_, N_), plain("c"),
                comment("k0", 40, 20, labels(lab("a wide comment label", 160, 10, null)))),
                join(edl("e0", "a.p0", "b.p0", lab("head", 130, 10, "HEAD"), lab("tail", 120, 10, "TAIL")),
                        edl("e1", "b", "c", lab("a center label that is wide", 160, 12, "CENTER")),
                        edl("e2", "a", "c", lab("a really wide long edge center label", 220, 14, "CENTER")),
                        edl("c0", "k0", "b")));
    }

    /** A second wide-label graph: two center labels on one edge and short end labels (some below the target width). */
    static String gManager2(String ro) {
        return flat(ro, join(lnode("a", FS, 30, labels(lab("n", 30, 10, null)), E_), plain("b"), plain("c")),
                join(edl("e0", "a.p0", "b", lab("short", 30, 10, "CENTER"), lab("a rather wide second center label", 150, 12, "CENTER")),
                        edl("e1", "b", "c", lab("tail", 40, 10, "TAIL"), lab("head", 140, 10, "HEAD")),
                        edl("e2", "a", "c", lab("also wide center label", 100, 10, "CENTER"))));
    }

    /** The graph of the interactive rows: n0 -> n1, n2 -> n3 -> n4, n5; node options per variant, root options ro. */
    static String gInteractive(String ro, Map<Integer, String[]> nodeOptions) {
        List<String> kids = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            String[] o = nodeOptions.get(i);
            kids.add(o == null ? plain("n" + i) : kn("n" + i, 30, 30, null, o));
        }
        return flat(ro + (ro.isEmpty() ? "" : ",") + ropts("GENERATE_POSITION_AND_LAYER_IDS", "true"), String.join(",", kids),
                eds("n0>n1", "n0>n2", "n1>n3", "n2>n3", "n3>n4", "n3>n5"));
    }

    // Group full: the families of this brief

    static Spec full(String family, String model, String variant, String path, String elk, TreeMap<String, Object> options, String mode) {
        return new Spec("full/" + family + "/" + model + "/" + variant, "full", path,
                path == null ? () -> ElkGraphJson.forGraph(elk).toElk() : null, null, options, null, null, mode);
    }

    static Spec full(String family, String model, String variant, String path, String elk, TreeMap<String, Object> options) {
        return full(family, model, variant, path, elk, options, null);
    }

    /** The model with the option set on every edge label (the option is a per-label one), as the inline ELK JSON the row replays. */
    static String withEdgeLabelOption(String rel, String constant, String value) {
        ElkNode g = loadFile(rel);
        var data = LayoutMetaDataService.getInstance().getOptionData(pid(constant));
        List<ElkLabel> edgeLabels = new ArrayList<>();
        for (TreeIterator<EObject> it = g.eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkLabel l && l.eContainer() instanceof ElkEdge) {
                edgeLabels.add(l); // collected first: setting a property changes the contents
            }
        }
        edgeLabels.forEach(l -> l.setProperty(data, data.parseValue(value)));
        return export(g);
    }

    static final List<String> LABEL_OPTION_MODELS = List.of("edge_label_placement-edge_labels", "edge_label_placement-endLabelsWithPorts",
            "edge_label_placement-labelStacking_right_up", "edge_label_placement-smartLabelSideSelection_right_01",
            "ticket-905_beginLabelAboveEdge", "labels-edge_label_side_selection-smart_01");

    static void labelOptionSpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : LABEL_OPTION_MODELS) {
            ModelFile f = model(files, id);
            for (String p : List.of("CENTER", "HEAD", "TAIL")) {
                out.add(full("label-options", f.id(), "placement-" + p, null, withEdgeLabelOption(f.rel(), "EDGE_LABELS_PLACEMENT", p), fopts()));
            }
            for (EdgeLabelSideSelection s : EdgeLabelSideSelection.values()) {
                out.add(full("label-options", f.id(), "side-" + s.name(), f.rel(), null,
                        fopts("EDGE_LABELS_SIDE_SELECTION", E("EdgeLabelSideSelection", s))));
            }
            for (CenterEdgeLabelPlacementStrategy c : CenterEdgeLabelPlacementStrategy.values()) {
                out.add(full("label-options", f.id(), "center-" + c.name(), f.rel(), null,
                        fopts("EDGE_LABELS_CENTER_LABEL_PLACEMENT_STRATEGY", E("CenterEdgeLabelPlacementStrategy", c))));
            }
            String inline = withEdgeLabelOption(f.rel(), "EDGE_LABELS_INLINE", "true");
            for (String d : ALL_DIRECTIONS) {
                out.add(full("label-options", f.id(), "inline-" + d, null, inline, fopts("DIRECTION", E("Direction", d))));
            }
        }
    }

    static void commentSpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : List.of("comment_boxes-multiple_comments", "comment_boxes-multipler_comments", "comment_boxes-single_comment_01",
                "node_placement-KIPRA-1426-demo2-KIPRA-1426")) {
            out.add(full("comments", id, "default", model(files, id).rel(), null, fopts()));
        }
        out.add(full("comments", "inline-top-bottom", "default", null, gCommentsFree(""), fopts()));
        out.add(full("comments", "inline-fixed-side", "default", null, gCommentsFixed(""), fopts()));
    }

    static final String LAYER_SPLIT = "LAYER_UNZIPPING_LAYER_SPLIT", RESET_LONG = "LAYER_UNZIPPING_RESET_ON_LONG_EDGES",
            MINIMIZE = "LAYER_UNZIPPING_MINIMIZE_EDGE_LENGTH";

    static void unzipSpecs(List<Spec> out) {
        for (int split : List.of(2, 3, 4)) {
            out.add(full("unzipping", "fan5", "split-" + split, null, gUnzip("", 5, false, LAYER_SPLIT, "" + split), fopts()));
            out.add(full("unzipping", "fan5-long", "split-" + split, null, gUnzip("", 5, true, LAYER_SPLIT, "" + split), fopts()));
        }
        for (boolean b : new boolean[] {true, false}) {
            out.add(full("unzipping", "fan4-long", "reset-" + b, null, gUnzip("", 4, true, LAYER_SPLIT, "2", RESET_LONG, "" + b), fopts()));
            out.add(full("unzipping", "fan4", "minimize-" + b, null, gUnzip("", 4, false, LAYER_SPLIT, "2", MINIMIZE, "" + b), fopts()));
            out.add(full("unzipping", "fan5-long", "minimize-" + b, null, gUnzip("", 5, true, LAYER_SPLIT, "3", MINIMIZE, "" + b), fopts()));
        }
    }

    /** The variants of the interactive rows (G5): node options by node index. LayerConstraint arms, choice constraints, position choices, chains. */
    static Map<String, Map<Integer, String[]>> interactiveVariants() {
        Map<String, Map<Integer, String[]>> v = new LinkedHashMap<>();
        v.put("none", Map.of());
        v.put("layer-first", Map.of(3, new String[] {"LAYERING_LAYER_CONSTRAINT", "FIRST"}));
        v.put("layer-last", Map.of(1, new String[] {"LAYERING_LAYER_CONSTRAINT", "LAST"}));
        v.put("layer-first-separate", Map.of(5, new String[] {"LAYERING_LAYER_CONSTRAINT", "FIRST_SEPARATE"}));
        v.put("layer-last-separate", Map.of(2, new String[] {"LAYERING_LAYER_CONSTRAINT", "LAST_SEPARATE"}));
        v.put("layer-choice", Map.of(4, new String[] {"LAYERING_LAYER_CHOICE_CONSTRAINT", "1"}));
        v.put("position-choice", Map.of(1, new String[] {"CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT", "0"},
                2, new String[] {"CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT", "1"}));
        v.put("position-choice-last-layer", Map.of(5, new String[] {"CROSSING_MINIMIZATION_POSITION_CHOICE_CONSTRAINT", "0"}));
        v.put("chain-pred", Map.of(5, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_PRED_OF", "n4"}));
        v.put("chain-succ", Map.of(4, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF", "n5"}));
        v.put("chain-both-a", Map.of(1, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_PRED_OF", "n2",
                "CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF", "n4"}));
        v.put("chain-both-b", Map.of(4, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_PRED_OF", "n5",
                "CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF", "n2"}));
        v.put("chain-pair", Map.of(4, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF", "n5"},
                5, new String[] {"CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF", "n1"}));
        v.put("layer-choice-and-chain", Map.of(5, new String[] {"LAYERING_LAYER_CHOICE_CONSTRAINT", "2",
                "CROSSING_MINIMIZATION_IN_LAYER_PRED_OF", "n4"}));
        return v;
    }

    static void interactiveSpecs(List<Spec> out) {
        for (Map.Entry<String, Map<Integer, String[]>> v : interactiveVariants().entrySet()) {
            for (String d : ALL_DIRECTIONS) {
                out.add(full("interactive", "graph6-" + v.getKey(), d, null, gInteractive(ropts("DIRECTION", d), v.getValue()),
                        fopts(), "interactive"));
            }
        }
    }

    /** Issue871Test: n1..n4 / n1..n3 with node labels n1.., feedback edges; padding 0, spacing 10 / 20, model order, no crossing min. */
    static String g871(boolean feedback, int nodes, String... edges) {
        String ro = ropts("DIRECTION", "RIGHT", "CYCLE_BREAKING_STRATEGY", "MODEL_ORDER", "CONSIDER_MODEL_ORDER_STRATEGY", "PREFER_EDGES",
                "CROSSING_MINIMIZATION_STRATEGY", "NONE", "CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE", "OFF", "PADDING",
                "[top=0.0,left=0.0,bottom=0.0,right=0.0]", "SPACING_NODE_NODE", "10.0", "SPACING_NODE_NODE_BETWEEN_LAYERS", "20.0")
                + (feedback ? "," + ropts("FEEDBACK_EDGES", "true") : "");
        List<String> kids = new ArrayList<>();
        for (int i = 1; i <= nodes; i++) {
            kids.add(kn("n" + i, 30, 30, "\"labels\":[{\"text\":\"n" + i + "\"}]"));
        }
        List<String> edgeJson = new ArrayList<>();
        for (int i = 0; i < edges.length; i++) {
            String[] parts = edges[i].split(":");
            String[] ends = parts[0].split(">");
            edgeJson.add(edl("e" + i, ends[0], ends[1], parts.length > 1 ? new String[] {"{\"text\":\"" + parts[1] + "\"}"} : new String[0]));
        }
        return flat(ro, String.join(",", kids), String.join(",", edgeJson));
    }

    static void issueSpecs(List<Spec> out, List<ModelFile> files) {
        for (ModelFile f : files) {
            String name = f.model().substring(f.model().lastIndexOf('/') + 1);
            if (name.startsWith("445_")) { // Issue445Test: the graph's padding is set to zero
                ElkNode g = loadFile(f.rel());
                g.setProperty(LayeredOptions.PADDING, new ElkPadding(0));
                out.add(full("issues", f.id(), "padding-0", null, export(g), fopts()));
            } else if (name.startsWith("471_") || name.startsWith("541_") || name.startsWith("656_") || name.startsWith("905_")
                    || name.startsWith("599_")) { // Issue471Test, 541, PartitionTest, Issue905Test, LabelSideSelectorTest
                out.add(full("issues", f.id(), "default", f.rel(), null, fopts()));
            }
        }
        out.add(full("issues", "issue871-feedback-below", "default", null, g871(true, 4, "n1>n2", "n1>n3", "n2>n4", "n4>n3"), fopts()));
        out.add(full("issues", "issue871-feedback-basic", "default", null, g871(true, 3, "n1>n2", "n2>n3", "n3>n2"), fopts()));
        out.add(full("issues", "issue871-no-feedback", "default", null,
                g871(false, 4, "n1>n2:1", "n1>n4:2", "n2>n4", "n3>n2", "n3>n4"), fopts()));
        for (String d : ALL_DIRECTIONS) { // FX2 (G9): end labels on parallel edges sharing source port, target node and target port
            out.add(full("issues", "fx2-parallel-end-labels", d, null, gFx2(ropts("DIRECTION", d)), fopts()));
        }
    }

    static void loggedSpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : List.of("comment_boxes-single_comment_01")) { // each logged row is about 290 kB (journaled trim)
            out.add(full("logged", id, "logging", model(files, id).rel(), null, fopts(), "logging"));
        }
        out.add(full("logged", "inline-fx2", "logging-down", null, gFx2(ropts("DIRECTION", "DOWN")), fopts(), "logging"));
        out.add(full("logged", "inline-unzip", "logging", null, gUnzip("", 4, true, LAYER_SPLIT, "2"), fopts(), "logging"));
    }

    static void fullSpecs(List<Spec> out, List<ModelFile> files) {
        for (ModelFile f : files) {
            out.add(full("labels", f.id(), "default", f.rel(), null, fopts()));
        }
        labelOptionSpecs(out, files);
        commentSpecs(out, files);
        unzipSpecs(out);
        interactiveSpecs(out);
        issueSpecs(out, files);
        loggedSpecs(out, files);
    }

    // Group scenarios

    static List<Spec> SCENARIOS;
    /** Scenario rows per "<stop>/<direction>"; the coverage check wants at least two graphs per processor and direction. */
    static final Map<String, Integer> FAMILIES = new TreeMap<>();
    static final String SHRINK = "shrink-width", NO_MANAGER = "none";

    /** The whole plan of the inline graph (a label manager set on its root first when manager is true), GraphTransformer by position. */
    static List<String> planOfGraph(String elk, String target, boolean manager) {
        ElkNode root = ElkGraphJson.forGraph(elk).toElk();
        if (manager) {
            root.setProperty(LabelManagementOptions.LABEL_MANAGER, new LayeredLabelsVectors.ShrinkWidthManager());
        }
        LGraph g = new ElkGraphTransformer().importGraph(importTarget(root, target));
        ElkLayered layered = new ElkLayered();
        List<String> plan = positionalNames(layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g)));
        for (String name : plan) {
            if (!allowed(name)) { // G2: decided on the whole plan, also for scenarios
                throw new LayeredLabelsVectors.Bug("scenario plan names " + name + " outside the ported sets: " + plan);
            }
        }
        return plan;
    }

    /** [labelManager], importGraph, normalise, then the plan's members in order up to and including the stop (null = the whole plan). */
    static List<Object> chainOf(String elk, String target, String stop, boolean manager) {
        List<String> plan = planOfGraph(elk, target, manager);
        List<Object> st = new ArrayList<>();
        if (manager) {
            st.add(S("labelManager", SHRINK));
        }
        st.add(imp(target));
        st.add(norm());
        boolean hit = stop == null;
        for (String name : plan) {
            if (name.contains("/")) {
                String[] ph = name.split("/");
                st.add(phase(ph[0], ph[1]));
            } else {
                st.add(proc(name));
            }
            if (name.equals(stop)) {
                hit = true;
                break;
            }
        }
        if (!hit) {
            throw new LayeredLabelsVectors.Bug("scenario stop " + stop + " is not in the plan " + plan);
        }
        return st;
    }

    static void add(String id, String elk, List<Object> steps) {
        SCENARIOS.add(new Spec(id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), null, new TreeMap<>(), null, steps, null));
    }

    /** scenarios/<cls>/<name>: stop = a plan member name, or null for the whole plan; the family counts toward the coverage check. */
    static void sc(String cls, String name, String family, String elk, String stop, boolean manager) {
        List<String> plan = planOfGraph(elk, null, manager);
        String stopName = stop == null ? plan.get(plan.size() - 1) : stop;
        if (!plan.contains(stopName)) { // a graph without the stop's trigger (e.g. no center label): skipped and counted
            NOT_IN_PLAN.merge("scenario " + stopName, 1, Integer::sum);
            return;
        }
        List<Object> st = chainOf(elk, null, stopName, manager);
        st.add(dump());
        add("scenarios/" + cls + "/" + name, elk, st);
        FAMILIES.merge(family, 1, Integer::sum);
    }

    /** A terminal-step row: [labelManager,] importGraph, normalise, <op>. */
    static void terminal(String name, String elk, String op, boolean manager) {
        planOfGraph(elk, null, manager);
        List<Object> st = new ArrayList<>();
        if (manager) {
            st.add(S("labelManager", SHRINK));
        }
        st.add(imp(null));
        st.add(norm());
        st.add(S(op));
        add("scenarios/Layout/" + name, elk, st);
    }

    /** One scenario family: the stop, its class name (id prefix), the graphs (name -> builder of the root options -> ELK JSON). */
    record Family(String stop, String cls, String prefix, boolean manager, Map<String, java.util.function.UnaryOperator<String>> graphs) { }

    static Map<String, java.util.function.UnaryOperator<String>> graphs(Object... nameAndBuilder) {
        Map<String, java.util.function.UnaryOperator<String>> m = new LinkedHashMap<>();
        requirePairs(nameAndBuilder.length);
        for (int i = 0; i + 1 < nameAndBuilder.length; i += 2) {
            @SuppressWarnings("unchecked")
            java.util.function.UnaryOperator<String> b = (java.util.function.UnaryOperator<String>) nameAndBuilder[i + 1];
            m.put((String) nameAndBuilder[i], b);
        }
        return m;
    }

    static List<Family> families() {
        java.util.function.UnaryOperator<String> center = ro -> gPlace(ro, "CENTER"), head = ro -> gPlace(ro, "HEAD"),
                tail = ro -> gPlace(ro, "TAIL"), headTail = ro -> gHeadTail(ro), reversed = ro -> gReversed(ro),
                ports = ro -> gPortLabels(ro), fx2 = ro -> gFx2(ro), cfree = ro -> gCommentsFree(ro), cfixed = ro -> gCommentsFixed(ro),
                m1 = ro -> gManager(ro), m2 = ro -> gManager2(ro);
        Map<String, java.util.function.UnaryOperator<String>> centerGraphs = graphs("center", center, "head", head, "tail", tail,
                "head-tail", headTail, "reversed", reversed);
        Map<String, java.util.function.UnaryOperator<String>> endGraphs = graphs("head-tail", headTail, "port-labels", ports, "fx2", fx2);
        Map<String, java.util.function.UnaryOperator<String>> commentGraphs = graphs("free", cfree, "fixed-side", cfixed);
        java.util.function.UnaryOperator<String> z1 = ro -> gUnzip(ro, 5, false, LAYER_SPLIT, "2"),
                z2 = ro -> gUnzip(ro, 5, true, LAYER_SPLIT, "3"),
                z3 = ro -> gUnzip(ro, 4, true, LAYER_SPLIT, "2", RESET_LONG, "false");
        Map<String, java.util.function.UnaryOperator<String>> unzipGraphs = graphs("fan5-split2", z1, "fan5-long-split3", z2,
                "fan4-long-noreset", z3);
        Map<String, java.util.function.UnaryOperator<String>> managerGraphs = graphs("wide", m1, "wide-mixed", m2);
        List<Family> f = new ArrayList<>();
        for (String stop : List.of("LABEL_DUMMY_INSERTER", "LABEL_DUMMY_SWITCHER", "LABEL_DUMMY_REMOVER")) {
            f.add(new Family(stop, camel(stop), "", false, centerGraphs));
        }
        f.add(new Family("LABEL_SIDE_SELECTOR", "LabelSideSelector", "", false, graphs("center", center, "head-tail", headTail,
                "reversed", reversed, "port-labels", ports, "fx2", fx2)));
        f.add(new Family("END_LABEL_PREPROCESSOR", "EndLabelPreprocessor", "", false, endGraphs));
        f.add(new Family("END_LABEL_POSTPROCESSOR", "EndLabelPostprocessor", "", false, endGraphs));
        f.add(new Family(ELS, "EndLabelSorter", "", false, endGraphs));
        for (String stop : List.of("COMMENT_PREPROCESSOR", "COMMENT_NODE_MARGIN_CALCULATOR", "COMMENT_POSTPROCESSOR")) {
            f.add(new Family(stop, camel(stop), "", false, commentGraphs));
        }
        f.add(new Family(ALU, "AlternatingLayerUnzipper", "", false, unzipGraphs));
        f.add(new Family("CENTER_LABEL_MANAGEMENT_PROCESSOR", "LabelManagementProcessor", "center/", true, managerGraphs));
        f.add(new Family("END_NODE_PORT_LABEL_MANAGEMENT_PROCESSOR", "LabelManagementProcessor", "end-node-port/", true, managerGraphs));
        return f;
    }

    static String camel(String constant) {
        StringBuilder sb = new StringBuilder();
        for (String part : constant.split("_")) {
            sb.append(part.charAt(0)).append(part.substring(1).toLowerCase());
        }
        return sb.toString();
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        for (Family fam : families()) {
            for (Map.Entry<String, java.util.function.UnaryOperator<String>> g : fam.graphs.entrySet()) {
                for (String d : ALL_DIRECTIONS) {
                    String elk = g.getValue().apply(ropts("DIRECTION", d));
                    String name = fam.prefix + g.getKey() + "/" + d;
                    sc(fam.cls, name, fam.stop + "/" + d, elk, fam.stop, fam.manager);
                    if (d.equals("RIGHT")) { // the whole chain once per graph (journaled trim: the ref stays well under 16 MiB)
                        sc(fam.cls, name + "/end", "end/" + fam.stop + "/" + d, elk, null, fam.manager);
                    }
                }
            }
        }
        // The label manager kind "none": nothing is set, the plan has no management arm.
        for (String d : List.of("RIGHT", "DOWN")) {
            String elk = gManager(ropts("DIRECTION", d));
            List<Object> st = chainOf(elk, null, null, false);
            st.add(0, S("labelManager", NO_MANAGER));
            st.add(dump());
            add("scenarios/LabelManagementProcessor/none/" + d, elk, st);
        }
        // The terminal steps (G2, G5, G6): logging, interactive, and a layout through a manager.
        // The logging rows hold every logged DOT and JSON graph (about 280 kB each): four rows, one direction per graph pair (journaled trim).
        terminal("logging/place-center/RIGHT", gPlace(ropts("DIRECTION", "RIGHT"), "CENTER"), "logging", false);
        terminal("logging/place-center/UP", gPlace(ropts("DIRECTION", "UP"), "CENTER"), "logging", false);
        terminal("logging/comments-free/DOWN", gCommentsFree(ropts("DIRECTION", "DOWN")), "logging", false);
        terminal("logging/fx2/LEFT", gFx2(ropts("DIRECTION", "LEFT")), "logging", false);
        for (String d : ALL_DIRECTIONS) {
            terminal("manager/wide/" + d, gManager(ropts("DIRECTION", d)), "layout", true);
        }
        for (Map.Entry<String, Map<Integer, String[]>> v : interactiveVariants().entrySet()) {
            for (String d : List.of("RIGHT", "DOWN")) {
                terminal("interactive/" + v.getKey() + "/" + d, gInteractive(ropts("DIRECTION", d), v.getValue()), "interactive", false);
            }
        }
    }
}
