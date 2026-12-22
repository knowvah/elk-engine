// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 8 of the recorder tools/vectors/LayeredCompoundVectors.java (issue #143):
// group full families, the compound graph builders, group models and scenarios.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.options.GreedySwitchType;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredCompoundVectorsFamilies extends LayeredCompoundVectorsModels {

    // Group full: the families of this brief

    static final List<String> ALL_DIRECTIONS = List.of("RIGHT", "LEFT", "DOWN", "UP");
    static final List<String> ROUTINGS_ALL = List.of("ORTHOGONAL", "POLYLINE", "SPLINES");
    static final String INCLUDE_CHILDREN = "INCLUDE_CHILDREN";

    static Map<String, Object> direction(String d) {
        return E("Direction", d);
    }

    static Map<String, Object> routing(String r) {
        return E("EdgeRouting", r);
    }

    static final Map<String, Object> HANDLING_INCLUDE = E("HierarchyHandling", INCLUDE_CHILDREN);

    /** Issue316Test, 455, 552, 596, 628 (four @Configurators), 700, 701, 734 (665 and the stress inputs of 700: H13) and EdgeCoordsTest. */
    static final List<String> ISSUE_MODELS = List.of("ticket-316_wrongGraphSizeWithIncludeChildren", "ticket-316_wrongGraphSizeWithIncludeChildren2",
            "ticket-455_longHierarchicalEdges", "ticket-455_shortHierarchicalEdges", "ticket-552_hierarchySelfLoopPorts",
            "ticket-596_outsideHierarchicalPortLabels", "ticket-628_hierarchyAwareLayoutProcessor", "ticket-700_brokenHierarchyHandling",
            "examples-hierarchy-hierarchicalEdges", "ticket-701_portLabels", "ticket-734_nodeEdgeSpacingFlat",
            "ticket-734_nodeEdgeSpacingFlatMoreComplex", "ticket-734_nodeEdgeSpacingHierarchical");

    /** JG/EdgeCoordsTest.xtend: the graph of the test, verbatim (the shapeCoords and edgeCoords options only change the JSON import and export). */
    static final String EDGE_COORDS_GRAPH = """
{"id":"root","properties":{"algorithm":"layered","org.eclipse.elk.hierarchyHandling":"INCLUDE_CHILDREN"},"children":[
{"id":"A","children":[{"id":"x","width":50,"height":90},{"id":"B","labels":[{"text":"B","width":10,"height":12}],
"ports":[{"id":"p","width":10,"height":10,"labels":[{"text":"p","width":10,"height":12}]}],
"children":[{"id":"y","width":50,"height":90},{"id":"z","width":50,"height":90}],
"edges":[{"id":"e1","sources":["y"],"targets":["z"]},{"id":"e2","sources":["x"],"targets":["z"],"labels":[{"text":"e2","width":20,"height":12}]},
{"id":"e3","sources":["x"],"targets":["p"]},{"id":"e4","sources":["p"],"targets":["y"]}]}]}]}""";

    static void issueSpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : ISSUE_MODELS) {
            ModelFile f = model(files, id);
            if (!inScope(f)) {
                continue;
            }
            if (id.startsWith("ticket-628")) { // Issue628Test: the four @Configurators on the root; null removes the property
                String hier = "CROSSING_MINIMIZATION_GREEDY_SWITCH_HIERARCHICAL_TYPE", flat = "CROSSING_MINIMIZATION_GREEDY_SWITCH_TYPE";
                Map<String, Object> two = E("GreedySwitchType", "TWO_SIDED");
                out.add(full("issues", id, "hierarchical-two-sided", f.rel(), null, fopts(hier, two)));
                out.add(full("issues", id, "hierarchical-unset", f.rel(), null, fopts(hier, null)));
                out.add(full("issues", id, "switch-two-sided", f.rel(), null, fopts(flat, two)));
                out.add(full("issues", id, "switch-unset", f.rel(), null, fopts(flat, null)));
            } else {
                out.add(full("issues", id, "default", f.rel(), null, fopts()));
            }
        }
        out.add(full("issues", "edgecoords", "default", null, EDGE_COORDS_GRAPH, fopts()));
    }

    /** The inputs that set INCLUDE_CHILDREN (23 at the pin, 20 once the three elk.stress inputs are out of scope). */
    static final List<String> INCLUDE_CHILDREN_MODELS = List.of("examples-hierarchy-hierarchicalEdges", "edge_label_placement-hierarchy01",
            "edge_label_placement-hierarchy_center_edge_label_problem", "ticket-040_includeChildrenWithFixedOrder", "ticket-155_greedySwitchFails",
            "ticket-160_externalPortDummyNullPointer", "ticket-288_selfLoopsCauseNPE_a", "ticket-288_selfLoopsCauseNPE_b",
            "ticket-316_wrongGraphSizeWithIncludeChildren", "ticket-316_wrongGraphSizeWithIncludeChildren2", "ticket-352_selfLoopNPEorAIOOBE",
            "ticket-425_selfLoopInCompoundNode", "ticket-455_longHierarchicalEdges", "ticket-552_hierarchySelfLoopPorts",
            "ticket-596_outsideHierarchicalPortLabels", "ticket-628_hierarchyAwareLayoutProcessor", "ticket-700_brokenHierarchyHandling",
            "ticket-701_portLabels", "ticket-724_includeChildrenModelOrder", "ticket-734_nodeEdgeSpacingHierarchical");

    /** The model's own options ("default"), then every direction x every edge routing (no trim of the routing axis: the ref stays under 16 MiB). */
    static void includeChildrenSpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : INCLUDE_CHILDREN_MODELS) {
            ModelFile f = model(files, id);
            if (!inScope(f)) {
                continue;
            }
            out.add(full("include-children", id, "default", f.rel(), null, fopts()));
            for (String d : ALL_DIRECTIONS) {
                for (String r : ROUTINGS_ALL) {
                    out.add(fullOn("include-children", f, d + "-" + r, fopts("DIRECTION", direction(d), "EDGE_ROUTING", routing(r))));
                }
            }
        }
    }

    /** The four pipeline models of 7f and eight more ptolemy hierarchical models with edges that cross a hierarchy border. */
    static final List<String> PTOLEMY_MODELS = List.of("ptolemy-scrambler", "ptolemy-afdxmulticastsimple", "ptolemy-clockdrifthierarchy",
            "ptolemy-crossbarswitch", "ptolemy-actuatorpattern", "ptolemy-randomwalkintruder", "ptolemy-carwashde", "ptolemy-ifthenelsefsm",
            "ptolemy-squarewave", "ptolemy-bluetoothnodes", "ptolemy-ptidesmergetomultiframe", "ptolemy-clockdrift");

    /** INCLUDE_CHILDREN on the root (row options) and the direction on every level that has children (inline input, as the 7f2 precedent). */
    static void ptolemySpecs(List<Spec> out, List<ModelFile> files) {
        for (String id : PTOLEMY_MODELS) {
            ModelFile f = model(files, id);
            if (!inScope(f)) {
                continue;
            }
            for (String d : ALL_DIRECTIONS) {
                String elk = withLevelOptions(f.rel(), fopts("DIRECTION", direction(d)));
                out.add(full("ptolemy-include", id, d, null, elk, fopts("HIERARCHY_HANDLING", HANDLING_INCLUDE)));
            }
        }
    }

    // ELK JSON builders of the compound graphs

    /** Root options of a compound graph: INCLUDE_CHILDREN, the direction and more (constant, value) pairs. */
    static String H(String d, String... more) {
        List<String> kv = new ArrayList<>(List.of("HIERARCHY_HANDLING", INCLUDE_CHILDREN, "DIRECTION", d));
        kv.addAll(Arrays.asList(more));
        return ropts(kv.toArray(new String[0]));
    }

    /** Options of a node or an edge from (constant, value) pairs; empty when there are none. */
    static String O(String... kv) {
        return kv.length == 0 ? "" : ropts(kv);
    }

    /** A compound node: options (O), ports, children and edges (all JSON members, possibly empty). */
    static String cn(String id, String opts, String ports, String kids, String edges) {
        return "{\"id\":\"" + id + "\",\"width\":30,\"height\":30" + (opts.isEmpty() ? "" : ",\"layoutOptions\":{" + opts + "}")
                + (ports.isEmpty() ? "" : ",\"ports\":[" + ports + "]") + ",\"children\":[" + kids + "],\"edges\":[" + edges + "]}";
    }

    /** An edge with options (O) and further JSON members (labels). */
    static String ed(String id, String src, String tgt, String opts, String extra) {
        return "{\"id\":\"" + id + "\",\"sources\":[\"" + src + "\"],\"targets\":[\"" + tgt + "\"]"
                + (opts.isEmpty() ? "" : ",\"layoutOptions\":{" + opts + "}") + (extra.isEmpty() ? "" : "," + extra) + "}";
    }

    static String ed(String id, String src, String tgt) {
        return ed(id, src, tgt, "", "");
    }

    static String sizedPort(String node, int index, String side, double[] xy) {
        return pj(node, index, side, xy);
    }

    /** One compound node c{x, y; x>y} between a and b (the shape S1 of the scenarios); the root edges are given. */
    static String s1(String d, String rootEdges, String cOpts, String cPorts, String... rootMore) {
        String c = cn("c", cOpts, cPorts, join(plain("x"), plain("y")), ed("ec", "x", "y"));
        return flat(H(d, rootMore), join(plain("a"), plain("b"), c), rootEdges);
    }

    /** Two sibling compound nodes c1{x1, y1}, c2{x2, y2} (S2). */
    static String s2(String d, String rootEdges, String... rootMore) {
        String c1 = cn("c1", "", "", join(plain("x1"), plain("y1")), ed("ec1", "x1", "y1"));
        String c2 = cn("c2", "", "", join(plain("x2"), plain("y2")), ed("ec2", "x2", "y2"));
        return flat(H(d, rootMore), join(c1, c2), rootEdges);
    }

    /** Three levels: a, c1{p, c2{q, c3{z, w}}} (S3) with the edges of every level given; options on c1 and root. */
    static String s3(String d, String rootEdges, String c1Edges, String c2Edges, String c1Opts, String... rootMore) {
        String c3 = cn("c3", "", "", join(plain("z"), plain("w")), ed("ec3", "z", "w"));
        String c2 = cn("c2", "", "", join(plain("q"), c3), c2Edges);
        String c1 = cn("c1", c1Opts, "", join(plain("p"), c2), c1Edges);
        return flat(H(d, rootMore), join(plain("a"), c1), rootEdges);
    }

    static final String S3_MIXED_ROOT = join(ed("r1", "a", "z"), ed("r2", "w", "a")), S3_MIXED_C1 = join(ed("m1", "p", "w"), ed("m2", "q", "p")),
            S3_MIXED_C2 = ed("m3", "q", "z");

    static String s3Mixed(String d, String c1Opts, String... rootMore) {
        return s3(d, S3_MIXED_ROOT, S3_MIXED_C1, S3_MIXED_C2, c1Opts, rootMore);
    }

    static final String BOTH_EDGES = join(ed("e1", "a", "x"), ed("e2", "y", "b"), ed("e3", "a", "b"));

    /** The hierarchy-aware family: sweepiness, the hierarchical greedy switch, a different child strategy (throws) and mixed handling. */
    static void hierarchyAwareSpecs(List<Spec> out) {
        Map<String, java.util.function.Function<String, String>> graphs = new LinkedHashMap<>();
        graphs.put("deep3", opt -> s3Mixed("RIGHT", "", opt.isEmpty() ? new String[0] : opt.split("=")));
        graphs.put("siblings", opt -> s2("RIGHT", join(ed("e1", "y1", "x2"), ed("e2", "x1", "y2")), opt.isEmpty() ? new String[0] : opt.split("=")));
        for (Map.Entry<String, java.util.function.Function<String, String>> g : graphs.entrySet()) {
            String name = g.getKey();
            for (String sweep : List.of("-1", "0", "0.1", "1")) {
                out.add(full("hierarchy-aware", name, "sweepiness-" + sweep, null, g.getValue().apply("CROSSING_MINIMIZATION_HIERARCHICAL_SWEEPINESS=" + sweep), fopts()));
            }
            for (GreedySwitchType t : GreedySwitchType.values()) {
                out.add(full("hierarchy-aware", name, "greedy-hierarchical-" + t.name().toLowerCase(Locale.ROOT).replace('_', '-'), null,
                        g.getValue().apply("CROSSING_MINIMIZATION_GREEDY_SWITCH_HIERARCHICAL_TYPE=" + t.name()), fopts()));
            }
        }
        // a child with another crossing minimization strategy: reviewAndCorrectHierarchicalProcessors throws (an oracle throw row, not recorded)
        out.add(full("hierarchy-aware", "deep3", "child-strategy-median", null,
                s3Mixed("RIGHT", O("CROSSING_MINIMIZATION_STRATEGY", "MEDIAN_LAYER_SWEEP")), fopts()));
        // INCLUDE_CHILDREN set below the root only: the root separates its children, c1 includes its descendants (mixed handling)
        String c3 = cn("c3", "", "", join(plain("z"), plain("w")), ed("ec3", "z", "w"));
        String c2 = cn("c2", "", "", join(plain("q"), c3), join(ed("m3", "q", "z")));
        String c1 = cn("c1", O("HIERARCHY_HANDLING", INCLUDE_CHILDREN), "", join(plain("p"), c2), join(ed("m1", "p", "w"), ed("m2", "q", "p")));
        out.add(full("hierarchy-aware", "deep3", "include-below-root", null,
                flat(ropts("DIRECTION", "RIGHT"), join(plain("a"), c1), ""), fopts()));
        // the opposite: INCLUDE_CHILDREN on the root, and c1 stops the hierarchy handling with SEPARATE_CHILDREN
        String c2s = cn("c2", "", "", join(plain("q"), plain("w")), ed("m3", "q", "w"));
        String c1s = cn("c1", O("HIERARCHY_HANDLING", "SEPARATE_CHILDREN"), "", join(plain("p"), c2s), "");
        out.add(full("hierarchy-aware", "deep3", "separate-below-include", null,
                flat(H("RIGHT"), join(plain("a"), c1s), ed("r1", "a", "c1")), fopts()));
    }

    /** A compound node c with the given options and ports between a and b: a>c.p0, inside c.p0>x, x>y, y>c.p1, c.p1>b; a label on c. */
    static String resizerGraph(String d, String cOpts, String cPorts, String kids) {
        String c = cn("c", cOpts, cPorts, kids, join(ed("ec", "x", "y"), ed("ep0", "c.p0", "x"), ed("ep1", "y", "c.p1")))
                .replace("\"children\"", labels(lab("C", 24, 12, null)) + ",\"children\"");
        return flat(H(d), join(plain("a"), plain("b"), c), join(ed("e1", "a", "c.p0"), ed("e2", "c.p1", "b")));
    }

    static String resizerPorts(String side0, String side1, double[] xy0, double[] xy1) {
        return join(sizedPort("c", 0, side0, xy0), sizedPort("c", 1, side1, xy1));
    }

    /** Compound node resizing (HierarchicalNodeResizingProcessor): size constraints, minimum size, padding, fixed graph size, port constraints. */
    static void resizerSpecs(List<Spec> out) {
        String kids = join(plain("x"), plain("y"));
        String ports = resizerPorts("WEST", "EAST", null, null);
        String[] constraints = {"[]", "[PORTS]", "[NODE_LABELS]", "[PORT_LABELS]", "[MINIMUM_SIZE]", "[PORTS, NODE_LABELS, PORT_LABELS]",
            "[PORTS, NODE_LABELS, PORT_LABELS, MINIMUM_SIZE]"};
        for (String sc : constraints) {
            String variant = "constraints-" + sc.replaceAll("[\\[\\] ,]+", "-").toLowerCase(Locale.ROOT).replaceAll("^-|-$", "");
            out.add(full("resizer", "compound", variant.equals("constraints-") ? "constraints-none" : variant, null,
                    resizerGraph("RIGHT", O("NODE_SIZE_CONSTRAINTS", sc, "NODE_SIZE_MINIMUM", "(220, 160)"), ports, kids), fopts()));
        }
        out.add(full("resizer", "compound", "minimum-size-default", null, resizerGraph("RIGHT",
                O("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_OPTIONS", "[DEFAULT_MINIMUM_SIZE]"), ports, kids), fopts()));
        out.add(full("resizer", "compound", "minimum-size-down", null, resizerGraph("DOWN",
                O("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(220, 160)"), ports, kids), fopts()));
        for (String align : List.of("[H_CENTER, V_CENTER]", "[H_RIGHT, V_BOTTOM]", "[H_LEFT, V_TOP]")) {
            out.add(full("resizer", "compound", "content-alignment-" + align.replaceAll("[\\[\\] ,]+", "-").toLowerCase(Locale.ROOT).replaceAll("^-|-$", ""), null,
                    resizerGraph("RIGHT", O("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(220, 160)", "CONTENT_ALIGNMENT", align), ports, kids), fopts()));
        }
        for (String pad : List.of("[top=20,left=30,bottom=10,right=40]", "[top=0,left=0,bottom=0,right=0]")) {
            out.add(full("resizer", "compound", "padding-" + pad.replaceAll("[^0-9a-z]+", "-").replaceAll("^-|-$", ""), null,
                    resizerGraph("RIGHT", O("PADDING", pad), ports, kids), fopts()));
        }
        out.add(full("resizer", "compound", "fixed-graph-size", null, resizerGraph("RIGHT",
                O("NODE_SIZE_FIXED_GRAPH_SIZE", "true", "NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(220, 160)"), ports, kids), fopts()));
        for (String pc : List.of("FREE", "FIXED_SIDE", "FIXED_ORDER", "FIXED_POS")) {
            boolean free = pc.equals("FREE"), pos = pc.equals("FIXED_POS");
            String pcPorts = resizerPorts(free ? null : "WEST", free ? null : "EAST", pos ? new double[] {0, 20} : null, pos ? new double[] {60, 30} : null);
            out.add(full("resizer", "compound", "port-constraints-" + pc.toLowerCase(Locale.ROOT).replace('_', '-'), null,
                    resizerGraph("RIGHT", O("PORT_CONSTRAINTS", pc), pcPorts, kids), fopts()));
        }
        // empty compound nodes: a compound node with a single child and no edge, and a node whose "children" array is empty (an ordinary node)
        String lone = cn("c", O("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(220, 160)"), "", plain("x"), "");
        out.add(full("resizer", "compound", "single-child", null, flat(H("RIGHT"), join(plain("a"), lone), ed("e1", "a", "c")), fopts()));
        String bare = cn("c", O("NODE_SIZE_CONSTRAINTS", "[MINIMUM_SIZE]", "NODE_SIZE_MINIMUM", "(220, 160)"), "", "", "");
        out.add(full("resizer", "compound", "no-children", null, flat(H("RIGHT"), join(plain("a"), bare, cn("d", "", "", plain("x"), "")), join(ed("e1", "a", "c"), ed("e2", "c", "d"))), fopts()));
    }

    static void fullSpecs(List<Spec> out, List<ModelFile> files) {
        issueSpecs(out, files);
        includeChildrenSpecs(out, files);
        ptolemySpecs(out, files);
        hierarchyAwareSpecs(out);
        resizerSpecs(out);
    }

    // Group models: the stops of a doCompoundLayout run on a handful of small vendored models

    /** Models of the stop rows; the first two also run in direction DOWN. ptolemy-clockdrifthierarchy gets INCLUDE_CHILDREN on its root. */
    static final List<String> STOP_MODELS = List.of("ticket-455_longHierarchicalEdges", "edge_label_placement-hierarchy01",
            "ticket-552_hierarchySelfLoopPorts", "ticket-160_externalPortDummyNullPointer", "ptolemy-clockdrifthierarchy");
    static final int STOP_MODELS_WITH_DOWN = 2;

    /** A models spec: stop = the model id, mode = the variant (the row ids are built per stop in stopRows). The options of `baked` (null: none)
     * are set on every level that has children, in the inline input; `options` go on the root through the row. */
    static Spec modelSpec(ModelFile f, String variant, TreeMap<String, Object> options, TreeMap<String, Object> baked) {
        String id = "models/" + f.id() + "/" + variant;
        if (baked != null) {
            return new Spec(id, "models", null, () -> ElkGraphJson.forGraph(withLevelOptions(f.rel(), baked)).toElk(), null, options, f.id(), null, variant);
        }
        return new Spec(id, "models", f.rel(), null, null, options, f.id(), null, variant);
    }

    static final String GREEDY_HIERARCHICAL = "CROSSING_MINIMIZATION_GREEDY_SWITCH_HIERARCHICAL_TYPE";

    static void modelSpecs(List<Spec> out, List<ModelFile> files) {
        for (int i = 0; i < STOP_MODELS.size(); i++) {
            ModelFile f = model(files, STOP_MODELS.get(i));
            if (!inScope(f)) {
                continue;
            }
            TreeMap<String, Object> own = f.id().startsWith("ptolemy-") ? fopts("HIERARCHY_HANDLING", HANDLING_INCLUDE) : fopts();
            out.add(modelSpec(f, "default", own, null));
            if (i < STOP_MODELS_WITH_DOWN) {
                out.add(modelSpec(f, "DOWN", own, fopts("DIRECTION", direction("DOWN"))));
            }
            if (i == 0) { // the hierarchical greedy switch arms (one more stop each) and the other hierarchy aware sweep
                for (String type : List.of("ONE_SIDED", "TWO_SIDED")) {
                    out.add(modelSpec(f, "greedy-hierarchical-" + type.toLowerCase(Locale.ROOT).replace('_', '-'),
                            fopts(GREEDY_HIERARCHICAL, E("GreedySwitchType", type)), null));
                }
                out.add(modelSpec(f, "median-sweep", own, fopts("CROSSING_MINIMIZATION_STRATEGY", E("CrossingMinimizationStrategy", "MEDIAN_LAYER_SWEEP"))));
            }
        }
    }

    // Evidence models (issues #60, #165 and #237): inline graphs recorded as models runs, one row per stop (see the header of
    // LayeredCompoundVectors.java, "Group models"). "thickness" shows a value that the postprocessor removes; the two resizer runs show
    // the external port dummies right after the resizer, and every stop under a flat engine root. Read right after modelSpecs, so the
    // rows follow every earlier models row and precede the scenarios. EVIDENCE_MODEL_0 is SITE_3 (LayeredCompoundVectorsSiteRows.java,
    // deepOutMerged) plus the two edge.thickness options. EVIDENCE_MODEL_1 holds the compound node of EVIDENCE_13, and EVIDENCE_MODEL_2
    // those of EVIDENCE_14 and EVIDENCE_15 (LayeredCompoundVectorsSites.java), without the crossing minimization options of their roots.
    // Change each graph together with the one it repeats.

    static final String EVIDENCE_MODEL_0 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"b1","x":0,"y":0,"width":30,"height":30},{"id":"b2","x":0,"y":0,"width":30,"height":30},{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"d","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30,"ports":[{"id":"xp","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]}]}]}],"layoutOptions":{"elk.direction":"RIGHT","hierarchyHandling":"INCLUDE_CHILDREN"},"edges":[{"id":"e1","sources":["xp"],"targets":["b1"],"layoutOptions":{"elk.edge.thickness":"1"}},{"id":"e2","sources":["xp"],"targets":["b2"],"layoutOptions":{"elk.edge.thickness":"3"}}]}""";
    static final String EVIDENCE_MODEL_1 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"c","x":0,"y":0,"width":30,"height":30,"children":[{"id":"x","x":0,"y":0,"width":30,"height":30},{"id":"y","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(300, 250)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"ce","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"cs","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"SOUTH"}}],"edges":[{"id":"e1","sources":["x"],"targets":["y"]},{"id":"e2","sources":["y"],"targets":["ce"]},{"id":"e3","sources":["y"],"targets":["cs"]}]}],"layoutOptions":{"elk.direction":"RIGHT"},"edges":[]}""";
    static final String EVIDENCE_MODEL_2 = """
{"id":"root","x":0,"y":0,"width":0,"height":0,"children":[{"id":"cw","x":0,"y":0,"width":30,"height":30,"children":[{"id":"cwx","x":0,"y":0,"width":30,"height":30},{"id":"cwy","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(300, 1)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"cwe","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"edges":[{"id":"cwe1","sources":["cwx"],"targets":["cwy"]},{"id":"cwe2","sources":["cwy"],"targets":["cwe"]}]},{"id":"ch","x":0,"y":0,"width":30,"height":30,"children":[{"id":"chx","x":0,"y":0,"width":30,"height":30},{"id":"chy","x":0,"y":0,"width":30,"height":30}],"layoutOptions":{"hierarchyHandling":"INCLUDE_CHILDREN","nodeSize.constraints":"[MINIMUM_SIZE, PORTS]","nodeSize.minimum":"(1, 250)","portConstraints":"FIXED_SIDE"},"ports":[{"id":"chs","x":0,"y":0,"width":4,"height":4,"layoutOptions":{"port.side":"SOUTH"}}],"edges":[{"id":"che1","sources":["chx"],"targets":["chy"]},{"id":"che2","sources":["chy"],"targets":["chs"]}]}],"layoutOptions":{"elk.direction":"RIGHT"},"edges":[]}""";

    static final String[][] EVIDENCE_MODEL_ROWS = {
        {"thickness", EVIDENCE_MODEL_0},
        {"resizerTopLevelChild", EVIDENCE_MODEL_1},
        {"resizerTopLevelAxes", EVIDENCE_MODEL_2}
    };

    static final String EVIDENCE_MODEL = "evidence";

    static void evidenceModelSpecs(List<Spec> out) {
        for (String[] r : EVIDENCE_MODEL_ROWS) {
            try { // here, outside the runs: buildAll would take an import error of our own graph for an oracle throw and drop its rows
                ElkGraphJson.forGraph(r[1]).toElk();
            } catch (RuntimeException e) {
                throw new LayeredCompoundVectors.Bug("evidence model " + r[0] + " does not load: " + e);
            }
            out.add(new Spec("models/" + EVIDENCE_MODEL + "/" + r[0], "models", null, () -> ElkGraphJson.forGraph(r[1]).toElk(), null,
                    new TreeMap<>(), EVIDENCE_MODEL, null, r[0]));
        }
    }

    // Group scenarios: inline compound graphs run through doCompoundLayout

    static List<Spec> SCENARIOS;

    static void scenario(String cls, String name, String dir, String elk) {
        SCENARIOS.add(new Spec("scenarios/" + cls + "/" + name + (dir == null ? "" : "/" + dir), "scenarios", null,
                () -> ElkGraphJson.forGraph(elk).toElk(), null, new TreeMap<>(), null, null, null));
    }

    static void forDirections(String cls, String name, List<String> dirs, java.util.function.Function<String, String> graph) {
        for (String d : dirs) {
            scenario(cls, name, d, graph.apply(d));
        }
    }

    static final List<String> TWO = List.of("RIGHT", "DOWN");

    /** Cross-hierarchy edges: parent to child, child to parent, between children of sibling compounds, three levels, short and long. */
    static void edgeScenarios() {
        String cls = "CompoundGraphPreprocessor";
        forDirections(cls, "parent-to-child", ALL_DIRECTIONS, d -> s1(d, ed("e1", "a", "x"), "", ""));
        forDirections(cls, "child-to-parent", ALL_DIRECTIONS, d -> s1(d, ed("e1", "y", "b"), "", ""));
        forDirections(cls, "both", ALL_DIRECTIONS, d -> s1(d, BOTH_EDGES, "", ""));
        forDirections(cls, "siblings", ALL_DIRECTIONS, d -> s2(d, join(ed("e1", "y1", "x2"), ed("e2", "x1", "y2"))));
        forDirections(cls, "siblings-reverse", TWO, d -> s2(d, join(ed("e1", "x2", "y1"), ed("e2", "y2", "x1"))));
        forDirections(cls, "deep-in-long", TWO, d -> s3(d, ed("r1", "a", "z"), "", "", ""));
        forDirections(cls, "deep-out-long", TWO, d -> s3(d, ed("r1", "w", "a"), "", "", ""));
        forDirections(cls, "deep-in-short", TWO, d -> s3(d, ed("r1", "a", "p"), ed("m2", "q", "p"), "", ""));
        forDirections(cls, "deep-mixed", ALL_DIRECTIONS, d -> s3Mixed(d, ""));
        forDirections(cls, "deep-between-levels", TWO, d -> s3(d, "", join(ed("m1", "p", "w")), join(ed("m3", "z", "q")), ""));
    }

    static String cPorts(String s0, String s1) {
        return join(pj("c", 0, s0, null), pj("c", 1, s1, null));
    }

    /** External ports of a compound node: port constraints FREE, FIXED_SIDE, FIXED_ORDER; north/south ports for the routing strategies. */
    static void portScenarios() {
        String cls = "CompoundGraphPreprocessor";
        String inEdges = join(ed("e1", "a", "c.p0"), ed("e2", "c.p1", "b"));
        for (String pc : List.of("FREE", "FIXED_SIDE", "FIXED_ORDER")) {
            boolean free = pc.equals("FREE");
            String ports = cPorts(free ? null : "WEST", free ? null : "EAST");
            forDirections(cls, "ports-" + pc.toLowerCase(Locale.ROOT).replace('_', '-'), TWO,
                    d -> flat(H(d), join(plain("a"), plain("b"), cn("c", O("PORT_CONSTRAINTS", pc), ports,
                            join(plain("x"), plain("y")), join(ed("ec", "x", "y"), ed("i0", "c.p0", "x"), ed("i1", "y", "c.p1")))), inEdges));
        }
        String ns = cPorts("NORTH", "SOUTH");
        String nsOpts = O("PORT_CONSTRAINTS", "FIXED_SIDE");
        String kids = join(plain("x"), plain("y"));
        forDirections(cls, "ns-out", TWO, d -> flat(H(d), join(plain("a"), plain("b"), cn("c", nsOpts, ns, kids,
                join(ed("i0", "x", "c.p0"), ed("i1", "y", "c.p1")))), join(ed("e1", "c.p0", "a"), ed("e2", "c.p1", "b"))));
        forDirections(cls, "ns-in", TWO, d -> flat(H(d), join(plain("a"), plain("b"), cn("c", nsOpts, ns, kids,
                join(ed("i0", "c.p0", "x"), ed("i1", "c.p1", "y")))), join(ed("e1", "a", "c.p0"), ed("e2", "b", "c.p1"))));
        java.util.function.BiFunction<String, String[], String> through = (d, more) -> flat(H(d, more), join(plain("a"), plain("b"),
                cn("c", nsOpts, ns, kids, join(ed("i0", "c.p0", "x"), ed("ec", "x", "y"), ed("i1", "y", "c.p1")))),
                join(ed("e1", "a", "c.p0"), ed("e2", "c.p1", "b")));
        forDirections(cls, "ns-through", ALL_DIRECTIONS, d -> through.apply(d, new String[0]));
        for (String r : List.of("POLYLINE", "SPLINES")) {
            forDirections(cls, "ns-through-" + r.toLowerCase(Locale.ROOT), TWO, d -> through.apply(d, new String[] {"EDGE_ROUTING", r}));
        }
    }

    static String insideLoopGraph(String d, String loopOpts, String loopExtra, String cPorts, String loopSrc, String loopTgt) {
        String c = cn("c", O("INSIDE_SELF_LOOPS_ACTIVATE", "true", "PORT_CONSTRAINTS", "FIXED_SIDE"), cPorts, join(plain("x"), plain("y")), ed("ec", "x", "y"));
        return flat(H(d), join(plain("a"), c), join(ed("e1", "a", "c"), ed("loop", loopSrc, loopTgt, loopOpts, loopExtra)));
    }

    /** Inside self loops (insideSelfLoops.activate on the compound node, .yo on the edge) and ordinary self loops on a compound node. */
    static void loopScenarios() {
        String cls = "ElkLayered";
        String yo = O("INSIDE_SELF_LOOPS_YO", "true");
        forDirections(cls, "inside-self-loop", TWO, d -> insideLoopGraph(d, yo, "", "", "c", "c"));
        forDirections(cls, "inside-self-loop-label", TWO, d -> insideLoopGraph(d, yo, labels(lab("loop", 30, 12, "CENTER")), "", "c", "c"));
        forDirections(cls, "inside-self-loop-ports", TWO, d -> insideLoopGraph(d, yo, "", cPorts("WEST", "EAST"), "c.p0", "c.p1"));
        for (String variant : List.of("plain", "label", "ports")) {
            String opts = O("PORT_CONSTRAINTS", "FIXED_SIDE");
            String extra = variant.equals("label") ? labels(lab("loop", 30, 12, "CENTER")) : "";
            String ports = variant.equals("ports") ? cPorts("EAST", "EAST") : "";
            String src = variant.equals("ports") ? "c.p0" : "c", tgt = variant.equals("ports") ? "c.p1" : "c";
            forDirections(cls, "compound-self-loop-" + variant, TWO, d -> flat(H(d), join(plain("a"), plain("b"),
                    cn("c", opts, ports, join(plain("x"), plain("y")), ed("ec", "x", "y"))),
                    join(ed("e1", "a", "c"), ed("e2", "c", "b"), ed("loop", src, tgt, "", extra))));
        }
    }

    /** Labels on hierarchical edges (moveLabelsAndRemoveOriginalEdges, copyLabelsBack), comments and edge labels inside compound nodes. */
    static void labelScenarios() {
        String cls = "CompoundGraphPostprocessor";
        String center = labels(lab("center", 40, 12, "CENTER")), head = labels(lab("head", 30, 12, "HEAD")), tail = labels(lab("tail", 30, 12, "TAIL"));
        String all = labels(lab("center", 40, 12, "CENTER"), lab("head", 30, 12, "HEAD"), lab("tail", 30, 12, "TAIL"));
        String[][] kinds = {{"center", center}, {"head", head}, {"tail", tail}, {"all", all}};
        for (String[] k : kinds) {
            forDirections(cls, "edge-labels-" + k[0], TWO, d -> s1(d, join(ed("e1", "a", "x", "", k[1]), ed("e2", "y", "b", "", k[1])), "", ""));
        }
        forDirections(cls, "edge-labels-deep", TWO, d -> s3(d, ed("r1", "a", "z", "", all), "", "", ""));
        String inner = join(plain("x"), plain("y"), comment("k", 40, 20, null));
        forDirections(cls, "comment-inside", TWO, d -> flat(H(d), join(plain("a"), cn("c", "", "", inner, join(ed("ec", "x", "y", "", center), ed("kx", "k", "x")))),
                ed("e1", "a", "x")));
        forDirections(cls, "comment-on-compound", TWO, d -> flat(H(d), join(plain("a"), comment("k", 40, 20, null),
                cn("c", "", "", join(plain("x"), plain("y")), ed("ec", "x", "y", "", center))), join(ed("e1", "a", "c"), ed("kc", "k", "c"))));
        forDirections(cls, "edge-labels-inside", TWO, d -> flat(H(d), join(plain("a"),
                cn("c", "", "", join(plain("x"), plain("y"), plain("z")), join(ed("ec", "x", "y", "", all), ed("ez", "y", "z", "", head)))), ed("e1", "a", "x")));
    }

    /** Junction points on orthogonal hyperedges that cross a compound border; POLYLINE and SPLINES with cross-hierarchy edges. */
    static void junctionAndRoutingScenarios() {
        String cls = "CompoundGraphPostprocessor";
        String kids = join(plain("x"), plain("y"));
        forDirections(cls, "junctions-out", TWO, d -> flat(H(d), join(pnode("a", "FIXED_SIDE", null, "EAST"), plain("b"),
                cn("c", "", "", kids, ed("ec", "x", "y"))), join(ed("e1", "a.p0", "x"), ed("e2", "a.p0", "y"), ed("e3", "a.p0", "b"))));
        forDirections(cls, "junctions-in", TWO, d -> flat(H(d), join(plain("a"), pnode("b", "FIXED_SIDE", null, "WEST"),
                cn("c", "", "", kids, ed("ec", "x", "y"))), join(ed("e1", "x", "b.p0"), ed("e2", "y", "b.p0"), ed("e3", "a", "b.p0"))));
        for (String r : List.of("POLYLINE", "SPLINES")) {
            String rt = r.toLowerCase(Locale.ROOT);
            forDirections(cls, "routing-" + rt + "-both", TWO, d -> s1(d, BOTH_EDGES, "", "", "EDGE_ROUTING", r));
            forDirections(cls, "routing-" + rt + "-deep", TWO, d -> s3Mixed(d, "", "EDGE_ROUTING", r));
        }
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        edgeScenarios();
        portScenarios();
        loopScenarios();
        labelScenarios();
        junctionAndRoutingScenarios();
    }
}
