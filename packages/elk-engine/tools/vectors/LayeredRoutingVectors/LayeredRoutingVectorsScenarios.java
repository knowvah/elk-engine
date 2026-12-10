// SPDX-License-Identifier: EPL-2.0
// Helper 4 of 5 of the recorder tools/vectors/LayeredRoutingVectors.java (issue #143):
// the calls interpreter, group models (R2) and group scenarios.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.SplineRoutingMode;
import org.eclipse.elk.alg.layered.p5edges.splines.NubSpline;
import org.eclipse.elk.alg.layered.p5edges.splines.NubsSelfLoop;
import org.eclipse.elk.alg.layered.p5edges.splines.Rectangle;
import org.eclipse.elk.core.math.ElkMargin;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredRoutingVectorsScenarios extends LayeredRoutingVectorsRows {

    // Calls (R12): a step row whose last step is ["call", "<Class>.<method>", <arg>...]

    static final String SPLINES_PACKAGE = "org.eclipse.elk.alg.layered.p5edges.splines.";
    /** Every Class.method a call row ran (the coverage check lists the methods the brief names). */
    static final Set<String> CALLED = new TreeSet<>();

    static double dbl(Object hex) {
        return Double.longBitsToDouble(Long.parseUnsignedLong((String) hex, 16));
    }

    @SuppressWarnings("unchecked")
    static List<KVector> vectors(Object pairs) {
        List<KVector> list = new ArrayList<>();
        for (Object p : (List<Object>) pairs) {
            list.add(new KVector(dbl(((List<Object>) p).get(0)), dbl(((List<Object>) p).get(1))));
        }
        return list;
    }

    /** Args: port/node path, double (hex), boolean, int, enum "<Type>.<NAME>", vector (hex x, y), vectors, rectangle (hex top, right, bottom, left), nubs (clamped, dim, vectors). */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object callArg(Base base, List<Object> a) {
        return switch ((String) a.get(0)) {
            case "port", "node" -> base.element((String) a.get(1));
            case "double" -> dbl(a.get(1));
            case "boolean", "int" -> a.get(1);
            case "enum" -> {
                String[] parts = ((String) a.get(1)).split("\\.");
                try {
                    yield Enum.valueOf((Class<? extends Enum>) Class.forName("org.eclipse.elk.core.options." + parts[0]), parts[1]);
                } catch (ClassNotFoundException e) {
                    throw new LayeredRoutingVectors.Bug("unknown enum type " + parts[0]);
                }
            }
            case "vector" -> new KVector(dbl(a.get(1)), dbl(a.get(2)));
            case "vectors" -> vectors(a.get(1));
            case "rectangle" -> new Rectangle(dbl(a.get(4)), dbl(a.get(1)), dbl(a.get(2)), dbl(a.get(3)));
            case "nubs" -> new NubSpline((Boolean) a.get(1), (Integer) a.get(2), vectors(a.get(3)));
            default -> throw new LayeredRoutingVectors.Bug("unknown call argument kind " + a.get(0));
        };
    }

    static boolean fits(Class<?>[] params, Object[] args) {
        for (int i = 0; i < params.length; i++) {
            Class<?> p = params[i];
            boolean ok = p == double.class ? args[i] instanceof Double : p == int.class ? args[i] instanceof Integer
                    : p == boolean.class ? args[i] instanceof Boolean : p.isInstance(args[i]);
            if (!ok) {
                return false;
            }
        }
        return true;
    }

    /** Runs the call step; an instance method's first argument is the receiver, a void method returns it. */
    @SuppressWarnings("unchecked")
    static Object call(Base base, List<Object> step) {
        String[] name = ((String) step.get(1)).split("\\.");
        List<Object> args = new ArrayList<>();
        for (Object a : step.subList(2, step.size())) {
            args.add(callArg(base, (List<Object>) a));
        }
        try {
            for (boolean wantStatic : new boolean[] {true, false}) {
                for (Class<?> c = Class.forName(SPLINES_PACKAGE + name[0]); c != null; c = c.getSuperclass()) {
                    for (Method m : c.getDeclaredMethods()) {
                        boolean stat = Modifier.isStatic(m.getModifiers());
                        Object[] callArgs = (stat ? args : args.subList(Math.min(1, args.size()), args.size())).toArray();
                        if (stat == wantStatic && m.getName().equals(name[1]) && !m.isSynthetic()
                                && m.getParameterCount() == callArgs.length && fits(m.getParameterTypes(), callArgs)) {
                            m.setAccessible(true);
                            Object receiver = stat ? null : args.get(0);
                            Object r = m.invoke(receiver, callArgs);
                            CALLED.add(step.get(1).toString());
                            return result(m.getReturnType() == void.class ? receiver : r);
                        }
                    }
                }
            }
        } catch (InvocationTargetException e) {
            throw new LayeredRoutingVectors.Bug("call " + step.get(1) + " threw " + e.getCause());
        } catch (ReflectiveOperationException e) {
            throw new LayeredRoutingVectors.Bug("cannot call " + step.get(1) + ": " + e);
        }
        throw new LayeredRoutingVectors.Bug("no method matches " + step.get(1) + " with " + args.size() + " arguments");
    }

    static Map<String, Object> typed(String type, Object value) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("type", type);
        m.put("value", value);
        return m;
    }

    static List<Object> rect(Rectangle r) {
        return quad(r.getTop(), r.getRight(), r.getBottom(), r.getLeft());
    }

    /** expected.result = { type, value }: double, boolean, vector (null: parallel lines), rectangle (also an ElkMargin), nubs. */
    static Map<String, Object> result(Object r) {
        if (r instanceof Double d) {
            return typed("double", hex(d));
        } else if (r instanceof Boolean z) {
            return typed("boolean", z);
        } else if (r == null || r instanceof KVector) {
            return typed("vector", r == null ? null : pair((KVector) r));
        } else if (r instanceof Rectangle rc) {
            return typed("rectangle", rect(rc));
        } else if (r instanceof ElkMargin mg) {
            return typed("rectangle", margin(mg)); // top, right, bottom, left, as Rectangle stores them
        } else if (r instanceof NubSpline n) {
            Map<String, Object> v = new LinkedHashMap<>();
            List<Object> cps = new ArrayList<>();
            n.getControlPoints().forEach(p -> cps.add(pair(p)));
            List<Object> knots = new ArrayList<>();
            n.getKnotVector().forEach(k -> knots.add(hex(k)));
            v.put("controlPoints", cps);
            v.put("knotVector", knots);
            v.put("dim", n.getDim());
            v.put("outerBox", n.getOuterBox() == null ? null : rect(n.getOuterBox()));
            if (n instanceof NubsSelfLoop s) {
                v.put("firstLabelPosition", pair(s.getFirstLabelPosition()));
            }
            return typed("nubs", v);
        }
        throw new LayeredRoutingVectors.Bug("unsupported call result of class " + r.getClass().getName());
    }

    // Group models (R2): P5 stops, the six processors and the variant set

    static final String P4S = "P4", P5S = "P5";
    static final String LSGHC = "LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR", HPPP = "HIERARCHICAL_PORT_POSITION_PROCESSOR",
            HDM = "HYPEREDGE_DUMMY_MERGER", LEJ = "LONG_EDGE_JOINER", NSPP = "NORTH_SOUTH_PORT_POSTPROCESSOR",
            FSBC = "FINAL_SPLINE_BENDPOINTS_CALCULATOR", ILC = "IN_LAYER_CONSTRAINT_PROCESSOR",
            LANS = "LABEL_AND_NODE_SIZE_PROCESSOR", INMC = "INNERMOST_NODE_MARGIN_CALCULATOR",
            HPDS = "HIERARCHICAL_PORT_DUMMY_SIZE_PROCESSOR";
    static final String EDGE_ROUTING = "EDGE_ROUTING", SPLINES_MODE = "EDGE_ROUTING_SPLINES_MODE",
            SLOPPY_FACTOR = "EDGE_ROUTING_SPLINES_SLOPPY_LAYER_SPACING_FACTOR",
            SLOPED_ZONE = "EDGE_ROUTING_POLYLINE_SLOPED_EDGE_ZONE_WIDTH", UNNECESSARY = "UNNECESSARY_BENDPOINTS",
            MERGE_EDGES = "MERGE_EDGES", FEEDBACK = "FEEDBACK_EDGES", EDGE_EDGE = "SPACING_EDGE_EDGE_BETWEEN_LAYERS",
            EDGE_NODE = "SPACING_EDGE_NODE_BETWEEN_LAYERS", NODE_NODE = "SPACING_NODE_NODE_BETWEEN_LAYERS";
    /** Non-default values (defaults: sloppy factor 0.8, spacings 10 / 10 / 20, sloped zone 2.0). */
    static final double SLOPPY_NON_DEFAULT = 0.6, SLOPED_ZONE_NON_DEFAULT = 0.0, EE_NON_DEFAULT = 17, EN_NON_DEFAULT = 14, NN_NON_DEFAULT = 32;

    /** Options of a row: the edge router plus pairs of (Java constant name, C4 value). */
    static TreeMap<String, Object> routing(EdgeRouting r, Object... kv) {
        Object[] all = new Object[kv.length + 2];
        all[0] = EDGE_ROUTING;
        all[1] = E("EdgeRouting", r);
        System.arraycopy(kv, 0, all, 2, kv.length);
        return opts(all);
    }

    /** The names of the processors the assembled algorithm of the level holds (one import, nothing run). */
    static List<String> planNames(ModelFile f, String target, TreeMap<String, Object> options) {
        ElkNode t = importTarget(loadFile(f.rel()), target);
        options.forEach((id, c4) -> setProperty(t, id, c4));
        LGraph g = new ElkGraphTransformer().importGraph(t);
        ElkLayered layered = new ElkLayered();
        List<String> names = new ArrayList<>();
        layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g)).forEach(p -> names.add(nameOf(p)));
        return names;
    }

    /** The stops of every level: LSGHC, P5 and the post-P5 processors per router, HPPP, HDM and (hyperedge levels) P4. TRIMMING (R2): ptolemy levels
     * outside the trim set record P5 POLYLINE / SPLINES (and the SPLINES result FINAL_SPLINE_BENDPOINTS_CALCULATOR) and LONG_EDGE_JOINER only inside it. */
    static void routingRows(List<Spec> out, ModelFile f, Level lv, boolean hyperedges, boolean inTrimSet) {
        String t = lv.target();
        boolean full = inTrimSet || !f.kind().equals(KIND_PTOLEMY);
        out.add(pipeline(f, t, LSGHC, "default", opts()));
        for (EdgeRouting r : ROUTINGS) {
            if (full || r == EdgeRouting.ORTHOGONAL) {
                out.add(pipeline(f, t, P5S, r.name(), routing(r)));
            }
            out.add(pipeline(f, t, NSPP, r.name(), routing(r)));
        }
        if (inTrimSet) {
            out.add(pipeline(f, t, LEJ, "ORTHOGONAL", routing(EdgeRouting.ORTHOGONAL)));
        }
        if (full) {
            out.add(pipeline(f, t, FSBC, "SPLINES", routing(EdgeRouting.SPLINES)));
        }
        out.add(pipeline(f, t, HPPP, "default", opts()));
        out.add(pipeline(f, t, HDM, "default", opts()));
        if (hyperedges) {
            out.add(pipeline(f, t, P4S, "BRANDES_KOEPF", opts()));
        }
    }

    static void p5(List<Spec> out, ModelFile f, String t, EdgeRouting r, String variant, TreeMap<String, Object> o, String... more) {
        out.add(pipeline(f, t, P5S, r.name() + "-" + variant, o));
        for (String stop : more) {
            out.add(pipeline(f, t, stop, r.name() + "-" + variant, o));
        }
    }

    /** The variant families of R2 (one non-default value each) on a variant-set level. */
    static void variantRows(List<Spec> out, ModelFile f, Level lv) {
        String t = lv.target();
        EdgeRouting ortho = EdgeRouting.ORTHOGONAL, poly = EdgeRouting.POLYLINE, spl = EdgeRouting.SPLINES;
        p5(out, f, t, ortho, "unnecessary-bendpoints", routing(ortho, UNNECESSARY, Z(true)), LEJ);
        Object sloppy = E("SplineRoutingMode", SplineRoutingMode.SLOPPY);
        p5(out, f, t, spl, "sloppy", routing(spl, SPLINES_MODE, sloppy), FSBC);
        p5(out, f, t, spl, "sloppy-0.6", routing(spl, SPLINES_MODE, sloppy, SLOPPY_FACTOR, D(SLOPPY_NON_DEFAULT)), FSBC);
        p5(out, f, t, poly, "sloped-edge-zone-0.0", routing(poly, SLOPED_ZONE, D(SLOPED_ZONE_NON_DEFAULT)));
        p5(out, f, t, ortho, "merge-edges", routing(ortho, MERGE_EDGES, Z(true)), HDM, LEJ);
        p5(out, f, t, ortho, "edge-edge-17", routing(ortho, EDGE_EDGE, D(EE_NON_DEFAULT)));
        p5(out, f, t, spl, "edge-edge-17", routing(spl, EDGE_EDGE, D(EE_NON_DEFAULT)), FSBC);
        p5(out, f, t, ortho, "edge-node-14", routing(ortho, EDGE_NODE, D(EN_NON_DEFAULT)));
        p5(out, f, t, spl, "edge-node-14", routing(spl, EDGE_NODE, D(EN_NON_DEFAULT)), FSBC);
        for (EdgeRouting r : ROUTINGS) {
            p5(out, f, t, r, "node-node-32", routing(r, NODE_NODE, D(NN_NON_DEFAULT)), r == spl ? new String[] {FSBC} : new String[0]);
            p5(out, f, t, r, "feedback-edges", routing(r, FEEDBACK, Z(true)));
        }
    }

    /** TRIMMING (R2, 5 MiB): the variant families (variantRows) run on these models only; the three smallest flattened ptolemy models join them as the
     * "trim set" of the ptolemy P5 POLYLINE / SPLINES and LONG_EDGE_JOINER rows. The untrimmed variant set (the three smallest ptolemy models and
     * the 32 vendored 7e models) measured 6.0 MB of variant rows on top of 5.4 MB of stop rows (journal: T1). */
    static final Set<String> VARIANT_MODELS = Set.of("ptolemy-producer", "splines-sloppy_curvature", "ticket-371", "hyperedge_merging-north_south_ports_01");

    static void modelSpecs(List<Spec> out) {
        List<ModelFile> files = modelFiles();
        Map<String, List<Level>> levels = new LinkedHashMap<>();
        for (ModelFile f : files) {
            levels.put(f.id(), levels(f));
        }
        List<ModelFile> smallest = files.stream().filter(f -> f.flattened()).sorted(Comparator
                .comparingInt((ModelFile f) -> levels.get(f.id()).stream().mapToInt(Level::nodes).sum())
                .thenComparingInt(f -> levels.get(f.id()).stream().mapToInt(Level::edges).sum())
                .thenComparing(ModelFile::rel)).limit(3).toList();
        System.err.println("smallest flattened models " + smallest.stream().map(ModelFile::id).toList());
        for (ModelFile f : files) {
            for (Level lv : levels.get(f.id())) {
                boolean hyperedges;
                try {
                    hyperedges = planNames(f, lv.target(), opts()).contains(HDM);
                } catch (org.eclipse.elk.core.UnsupportedConfigurationException e) {
                    hyperedges = false; // the rows of this level are skipped with the same message
                }
                routingRows(out, f, lv, hyperedges, smallest.contains(f) || VARIANT_MODELS.contains(f.id()));
                if (VARIANT_MODELS.contains(f.id())) {
                    variantRows(out, f, lv);
                }
            }
        }
    }

    // Group scenarios (R2): one inline graph per scenario; steps follow the plan of a pipeline row

    static final String FS = "FIXED_SIDE", FP = "FIXED_POS", E_ = "EAST", W_ = "WEST", N_ = "NORTH", S_ = "SOUTH";

    static String kn(String id, int w, int h, String extra, String... opts) {
        return sz(nodeJson(id, null, opts.length == 0 ? null : ropts(opts), extra), w, h);
    }

    static String sz(String node, int w, int h) {
        return node.replace("\"width\":30,\"height\":30", "\"width\":" + w + ",\"height\":" + h);
    }

    /** Root options: the router plus pairs of (Java constant name, value string). */
    static String rr(EdgeRouting r, String... kv) {
        String[] all = new String[kv.length + 2];
        all[0] = EDGE_ROUTING;
        all[1] = r.name();
        System.arraycopy(kv, 0, all, 2, kv.length);
        return ropts(all);
    }

    /** Six nodes of different sizes with long edges (dummies). */
    static String gLong(String ro) {
        String kids = join(kn("n0", 30, 30, null), kn("n1", 40, 60, null), kn("n2", 30, 20, null), kn("n3", 50, 30, null),
                kn("n4", 30, 80, null), kn("n5", 30, 30, null));
        return flat(ro, kids, eds("n0>n1", "n1>n2", "n2>n3", "n3>n4", "n0>n3", "n0>n4", "n1>n5", "n5>n4"));
    }

    /** A fan out and in with seven nodes of different sizes and one long edge. */
    static String gFan(String ro) {
        String kids = join(kn("n0", 30, 20, null), kn("n1", 30, 50, null), kn("n2", 40, 30, null), kn("n3", 30, 40, null),
                kn("n4", 30, 60, null), kn("n5", 30, 25, null), kn("n6", 50, 35, null));
        return flat(ro, kids, eds("n0>n1", "n0>n2", "n0>n3", "n1>n4", "n2>n4", "n3>n4", "n2>n5", "n5>n6", "n4>n6", "n0>n6"));
    }

    /** One node with fixed-side ports on every side: north and south ports, with edges to and from all of them. */
    static String gNorthSouth(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, N_, N_, S_, S_, E_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "a>b.p1", "b.p2>c", "b.p3>d", "a>b.p4", "b.p5>e", "c>e", "d>e", "a>e"));
    }

    /** Fixed-side nodes whose edges leave and enter on the wrong side (inverted ports) and on the north and south sides. */
    static String gSides(String ro) {
        return flat(ro, join(pnode("a", FS, null, E_, E_, S_, N_), pnode("b", FS, null, W_, W_, E_, N_, S_),
                pnode("c", FS, null, W_, E_, N_), plain("d")),
                eds("a.p0>b.p0", "a.p1>c.p0", "a.p2>b.p4", "a.p3>c.p2", "b.p3>d", "c.p1>d", "b.p1>d"));
    }

    /** The hierarchical node T with external ports on every side (the imported level is T). */
    static String gExternal(String ro, boolean chain) {
        String ports = join(pj("T", 0, W_, null), pj("T", 1, E_, null), pj("T", 2, N_, null), pj("T", 3, N_, null),
                pj("T", 4, S_, null), pj("T", 5, S_, null));
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        String edges = chain ? eds("c0>c1", "c1>c2", "c2>c3", "T.p0>c0", "c3>T.p1", "T.p2>c1", "T.p3>c3", "c0>T.p4", "c2>T.p5")
                : eds("T.p0>c0", "T.p2>c1", "c0>c2", "c1>c2", "c1>c3", "c2>T.p1", "c3>T.p4", "c0>T.p5");
        return hier(ro, ports, kids, edges);
    }

    /** External ports on the west and east sides only: SplineSegment.anchorY reads the north / south port coordinate NorthSouthPortPostprocessor
     * sets (SplineSegment.java:247), which the plan lacks when the only north / south ports are external (a NullPointerException). */
    static String gExternalWE(String ro) {
        String ports = join(pj("T", 0, W_, null), pj("T", 1, W_, null), pj("T", 2, E_, null), pj("T", 3, E_, null));
        String kids = join(at("c0", 40, 40), at("c1", 90, 40), at("c2", 140, 40), at("c3", 190, 40));
        return hier(ro, ports, kids, eds("T.p0>c0", "T.p1>c1", "c0>c2", "c1>c2", "c2>c3", "c2>T.p2", "c3>T.p3"));
    }

    static String gChain(String ro) {
        return gj(ro, 4, null, new int[][] {{0, 1}, {1, 2}, {2, 3}, {0, 2}, {0, 3}}, null);
    }

    static String gFeedback(String ro) {
        return gj(ro, 3, null, new int[][] {{0, 1}, {1, 2}, {2, 0}}, null);
    }

    /** Port a.p0 fans out over three edges (and one long edge) and e.p0 collects them: hyperedges at both ends. */
    static String gHyper(String ro) {
        return flat(ro, join(pnode("a", FS, null, E_), plain("b"), plain("c"), plain("d"), pnode("e", FS, null, W_)),
                eds("a.p0>b", "a.p0>c", "a.p0>d", "b>e.p0", "c>e.p0", "d>e.p0", "a.p0>e.p0"));
    }

    /** b has a normal WEST input and EAST output, an inverted EAST input (from d) and an inverted WEST output (to e). */
    static String gInLayer(String ro) {
        return flat(ro, join(plain("a"), pnode("b", FS, null, W_, E_, E_, W_), plain("c"), plain("d"), plain("e")),
                eds("a>b.p0", "b.p1>c", "d>b.p2", "b.p3>e"));
    }

    static String gNoEdges(String ro) {
        return flat(ro, join(plain("a"), plain("b")), "");
    }

    static String gNoNodes(String ro) {
        return flat(ro, "", "");
    }

    static String gSizes(String ro) {
        return flat(ro, join(kn("n0", 40, 90, null), kn("n1", 30, 20, null), kn("n2", 30, 60, null), kn("n3", 50, 30, null),
                kn("n4", 30, 40, null)), eds("n0>n1", "n0>n2", "n1>n3", "n2>n3", "n0>n3", "n3>n4", "n0>n4"));
    }

    /** The chain of a scenario: normalise, P1 GREEDY, P2 NETWORK_SIMPLEX (with the 7b layer constraint processors a pipeline always runs around
     * them), the processors up to the stop in plan order. Flags: h = hyperedges, i = inverted (non-free) ports, n = north / south ports,
     * e = external ports, f = feedback edges. stop = a processor member, "P4" or "P5". */
    static List<Object> chain(String flags, EdgeRouting r, String stop, String target) {
        boolean splines = r == EdgeRouting.SPLINES, north = flags.contains("n");
        List<Object> st = new ArrayList<>(List.of(imp(target), norm(), proc("EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER")));
        if (flags.contains("f")) { // feedbackEdges: the port sides are fixed before cycle breaking (GraphConfigurator.java:214)
            st.add(proc("PORT_SIDE_PROCESSOR"));
        }
        st.addAll(List.of(phase(P1, "GREEDY"), proc("LAYER_CONSTRAINT_PREPROCESSOR"), phase(P2, "NETWORK_SIMPLEX"),
                proc("LAYER_CONSTRAINT_POSTPROCESSOR")));
        List<String> pre = new ArrayList<>();
        if (flags.contains("e") && r == EdgeRouting.ORTHOGONAL) { // only the orthogonal router adds the hierarchical port processors
            pre.add("HIERARCHICAL_PORT_CONSTRAINT_PROCESSOR");
        }
        pre.add("LONG_EDGE_SPLITTER");
        if (!flags.contains("f")) {
            pre.add("PORT_SIDE_PROCESSOR");
        }
        if (r != EdgeRouting.ORTHOGONAL || flags.matches(".*[hinf].*")) {
            pre.add("INVERTED_PORT_PROCESSOR");
        }
        pre.add("PORT_LIST_SORTER");
        if (north) {
            pre.add("NORTH_SOUTH_PORT_PREPROCESSOR");
        }
        pre.forEach(m -> st.add(proc(m)));
        st.add(phase(P3, "LAYER_SWEEP"));
        List<String> post = new ArrayList<>(List.of("TWO_SIDED_GREEDY_SWITCH", ILC, LANS, INMC));
        if (flags.contains("h") && r == EdgeRouting.ORTHOGONAL) {
            post.add(HDM);
        }
        if (flags.contains("e") && r == EdgeRouting.ORTHOGONAL) {
            post.add(HPDS);
        }
        post.forEach(m -> st.add(proc(m)));
        st.add(phase(P4, "BRANDES_KOEPF"));
        List<String> before = new ArrayList<>(List.of(LSGHC));
        if (flags.contains("e")) {
            before.add(HPPP);
        }
        if (splines && north) {
            before.add(NSPP);
        }
        before.forEach(m -> st.add(proc(m)));
        st.add(phase(P5, r.name()));
        List<String> after = new ArrayList<>(List.of(LEJ));
        if (!splines && north) {
            after.add(NSPP);
        }
        if (splines) {
            after.add(FSBC);
        }
        after.forEach(m -> st.add(proc(m)));
        return cut(st, stop);
    }

    /** The steps up to and including the stop. */
    static List<Object> cut(List<Object> st, String stop) {
        for (int i = 0; i < st.size(); i++) {
            @SuppressWarnings("unchecked")
            List<Object> s = (List<Object>) st.get(i);
            boolean hit = stop.equals("P4") ? s.get(0).equals("runPhase") && s.get(1).equals(P4)
                    : stop.equals("P5") ? s.get(0).equals("runPhase") && s.get(1).equals(P5)
                    : s.get(0).equals("runProcessor") && s.get(1).equals(stop);
            if (hit) {
                return new ArrayList<>(st.subList(0, i + 1));
            }
        }
        throw new LayeredRoutingVectors.Bug("scenario stop " + stop + " is not in the chain");
    }

    static final Map<String, String[]> CROSS = new LinkedHashMap<>();
    /** Scenario rows per family (router, option family, special graph): the coverage check wants at least two each. */
    static final Map<String, Integer> FAMILIES = new TreeMap<>();

    /** Registers scenarios/<cls>/<name>; the graph holds its options as root options (the cross check replays it as a pipeline row). */
    static void sc(String cls, String name, String family, String elk, String target, String flags, EdgeRouting r, String stop) {
        String id = "scenarios/" + cls + "/" + name;
        List<Object> st = chain(flags, r, stop, target);
        st.add(dump());
        SCENARIOS.add(new Spec(id, "scenarios", null, () -> ElkGraphJson.forGraph(elk).toElk(), target, new TreeMap<>(), null, st));
        CROSS.put(id, new String[] {elk, target, stop});
        FAMILIES.merge(family, 1, Integer::sum);
    }

    static final Map<EdgeRouting, String> ROUTER_CLASS = Map.of(EdgeRouting.ORTHOGONAL, "OrthogonalEdgeRouter",
            EdgeRouting.POLYLINE, "PolylineEdgeRouter", EdgeRouting.SPLINES, "SplineEdgeRouter");

    /** A graph builder taking root options. */
    interface Graph {
        String build(String rootOptions);
    }

    static void scenarioSpecs(List<Spec> out) {
        SCENARIOS = out;
        Map<String, Graph> graphs = new LinkedHashMap<>();
        graphs.put("long-edges", ro -> gLong(ro));
        graphs.put("fan", ro -> gFan(ro));
        graphs.put("chain", ro -> gChain(ro));
        graphs.put("sizes", ro -> gSizes(ro));
        for (EdgeRouting r : ROUTINGS) {
            String cls = ROUTER_CLASS.get(r), fam = "router-" + r.name();
            for (Map.Entry<String, Graph> g : graphs.entrySet()) {
                sc(cls, g.getKey(), fam, g.getValue().build(rr(r)), null, "", r, "P5");
            }
            sc(cls, "hyperedges", fam, gHyper(rr(r)), null, "h", r, "P5");
            sc(cls, "north-south-ports", fam, gNorthSouth(rr(r)), null, "n", r, "P5");
            sc(cls, "inverted-ports", fam, gSides(rr(r)), null, "in", r, "P5");
            sc(cls, "external-ports", fam, r == EdgeRouting.ORTHOGONAL ? gExternal(rr(r), true) : gExternalWE(rr(r)), "T", "e", r, "P5");
            sc(cls, "in-layer-edges", fam, gInLayer(rr(r)), null, "i", r, "P5");
            sc(cls, "no-edges", fam, gNoEdges(rr(r)), null, "", r, "P5");
            sc(cls, "no-layers", fam, gNoNodes(rr(r)), null, "", r, "P5");
            sc(cls, "feedback-edges", "feedbackEdges", gFeedback(rr(r, FEEDBACK, "true")), null, "f", r, "P5");
            sc(cls, "feedback-edges-sizes", "feedbackEdges", gSizes(rr(r, FEEDBACK, "true")), null, "f", r, "P5");
            sc("NorthSouthPortPostprocessor", r.name() + "/north-south-ports", "NORTH_SOUTH_PORT_POSTPROCESSOR", gNorthSouth(rr(r)), null, "n", r, NSPP);
            sc("NorthSouthPortPostprocessor", r.name() + "/inverted-ports", "NORTH_SOUTH_PORT_POSTPROCESSOR", gSides(rr(r)), null, "in", r, NSPP);
        }
        EdgeRouting ortho = EdgeRouting.ORTHOGONAL, poly = EdgeRouting.POLYLINE, spl = EdgeRouting.SPLINES;
        for (Map.Entry<String, Graph> g : graphs.entrySet()) {
            sc("LayerSizeAndGraphHeightCalculator", g.getKey(), "LAYER_SIZE_AND_GRAPH_HEIGHT_CALCULATOR", g.getValue().build(rr(ortho)), null, "", ortho, LSGHC);
            sc("LongEdgeJoiner", g.getKey(), "LONG_EDGE_JOINER", g.getValue().build(rr(ortho)), null, "", ortho, LEJ);
            sc("FinalSplineBendpointsCalculator", g.getKey(), "FINAL_SPLINE_BENDPOINTS_CALCULATOR", g.getValue().build(rr(spl)), null, "", spl, FSBC);
        }
        sc("FinalSplineBendpointsCalculator", "hyperedges", "FINAL_SPLINE_BENDPOINTS_CALCULATOR", gHyper(rr(spl)), null, "h", spl, FSBC);
        sc("FinalSplineBendpointsCalculator", "north-south-ports", "FINAL_SPLINE_BENDPOINTS_CALCULATOR", gNorthSouth(rr(spl)), null, "n", spl, FSBC);
        sc("LongEdgeJoiner", "hyperedges", "LONG_EDGE_JOINER", gHyper(rr(ortho)), null, "h", ortho, LEJ);
        sc("HierarchicalPortPositionProcessor", "external-chain", "HIERARCHICAL_PORT_POSITION_PROCESSOR", gExternal(rr(ortho), true), "T", "e", ortho, HPPP);
        sc("HierarchicalPortPositionProcessor", "external-fan", "HIERARCHICAL_PORT_POSITION_PROCESSOR", gExternal(rr(ortho), false), "T", "e", ortho, HPPP);
        sc("HierarchicalPortPositionProcessor", "external-chain-splines", "HIERARCHICAL_PORT_POSITION_PROCESSOR", gExternalWE(rr(spl)), "T", "e", spl, HPPP);
        sc("HyperedgeDummyMerger", "hyperedges", "HYPEREDGE_DUMMY_MERGER", gHyper(rr(ortho)), null, "h", ortho, HDM);
        sc("HyperedgeDummyMerger", "merge-edges-fan", "HYPEREDGE_DUMMY_MERGER", gFan(rr(ortho, MERGE_EDGES, "true")), null, "h", ortho, HDM);
        sc("HyperedgeDummyMerger", "merge-edges-hyperedges", "HYPEREDGE_DUMMY_MERGER", gHyper(rr(ortho, MERGE_EDGES, "true")), null, "h", ortho, HDM);
        for (String n : List.of("long-edges", "fan")) {
            Graph g = graphs.get(n);
            sc("OrthogonalEdgeRouter", "unnecessary-bendpoints/" + n, "unnecessaryBendpoints", g.build(rr(ortho, UNNECESSARY, "true")), null, "", ortho, "P5");
            sc("SplineEdgeRouter", "sloppy/" + n, "splines.mode.sloppy", g.build(rr(spl, SPLINES_MODE, "SLOPPY")), null, "", spl, "P5");
            sc("SplineEdgeRouter", "sloppy-0.6/" + n, "splines.sloppy.layerSpacingFactor", g.build(rr(spl, SPLINES_MODE, "SLOPPY", SLOPPY_FACTOR, "0.6")), null, "", spl, "P5");
            sc("FinalSplineBendpointsCalculator", "sloppy/" + n, "splines.mode.sloppy", g.build(rr(spl, SPLINES_MODE, "SLOPPY")), null, "", spl, FSBC);
            sc("PolylineEdgeRouter", "sloped-edge-zone-0.0/" + n, "polyline.slopedEdgeZoneWidth", g.build(rr(poly, SLOPED_ZONE, "0.0")), null, "", poly, "P5");
            for (EdgeRouting r : ROUTINGS) {
                sc(ROUTER_CLASS.get(r), "edge-edge-17/" + n, "spacing.edgeEdgeBetweenLayers", g.build(rr(r, EDGE_EDGE, "17")), null, "", r, "P5");
                sc(ROUTER_CLASS.get(r), "edge-node-14/" + n, "spacing.edgeNodeBetweenLayers", g.build(rr(r, EDGE_NODE, "14")), null, "", r, "P5");
                sc(ROUTER_CLASS.get(r), "node-node-32/" + n, "spacing.nodeNodeBetweenLayers", g.build(rr(r, NODE_NODE, "32")), null, "", r, "P5");
            }
        }
    }
}
