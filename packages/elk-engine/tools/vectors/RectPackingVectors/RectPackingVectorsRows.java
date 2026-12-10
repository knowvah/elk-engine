// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 3 of the recorder tools/vectors/RectPackingVectors.java (issue #143):
// the constants, the row builders, the run and the recording monitor and dump.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.rectpacking.RectPackingLayoutProvider;
import org.eclipse.elk.alg.rectpacking.options.InternalProperties;
import org.eclipse.elk.alg.rectpacking.options.RectPackingMetaDataProvider;
import org.eclipse.elk.alg.rectpacking.options.RectPackingOptions;
import org.eclipse.elk.alg.rectpacking.p1widthapproximation.AreaApproximation;
import org.eclipse.elk.alg.rectpacking.util.DrawingData;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.math.ElkPadding;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkLabel;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.ElkPort;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

abstract class RectPackingVectorsRows {

    static final String OUTPUT = "rectpacking.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String IDENTIFIER_SEED_PROPERTY = "org.eclipse.elk.graph.util.identifierSeed";
    static final String UNPINNED_ENV = "RECTPACKING_UNPINNED";
    static final String MODELS_ENV = "RECTPACKING_MODELS_DIR";
    static final String ALGORITHM_ID = RectPackingOptions.ALGORITHM_ID;
    static final long SEED = 8301L;
    static final long MAX_BYTES = 16L * 1024 * 1024;
    static final int ROW_TIMEOUT_SECONDS = 60;
    static final String FULL = "full", STOPS = "stops", THROWS = "throws", SORT = "sort";
    static final List<String> GROUPS = List.of(FULL, STOPS, THROWS, SORT);
    static final String ROOT_ID = "root";
    static final String MODE_ENGINE = "engine", MODE_PROVIDER = "provider";
    static final double LABEL_CHAR_WIDTH = 6.5, LABEL_HEIGHT = 13.0;
    static final double[] WIDTHS = {10, 20, 30, 45, 60, 90, 140, 220};
    static final double[] HEIGHTS = {10, 20, 30, 40, 50, 80, 120, 200};
    static final PortSide[] SIDES = {PortSide.NORTH, PortSide.EAST, PortSide.SOUTH, PortSide.WEST};
    static final List<String> NON_FINITE = List.of("-Infinity", "Infinity", "NaN");

    static final Pattern BEFORE = Pattern.compile("(\\d+)-Before (\\w+)");
    static final Pattern FINISHED = Pattern.compile("\\d+-Finished");

    record Row(String id, String group, String json) { }

    /** apply runs on every layout node (a node with children); stops: also recorded as a stops row; micro: only on bases with labels. */
    record Factor(String id, Consumer<ElkNode> apply, boolean micro, boolean stops) { }

    /** A scenario shape: make builds the unprepared graph. auto: the JVM outcome decides full or throws. keep: leave the algorithm options. */
    record Spec(String id, Supplier<ElkNode> make, boolean direct, boolean stops, boolean auto, boolean keep, boolean micro,
            List<Factor> factors) { }

    record Outcome(boolean threw, String json, Map<String, Integer> flags) { }

    static ExecutorService pool;
    static Path REPO;
    static final Map<String, Integer> STOP_FLAGS = new TreeMap<>();

    static void setup() throws Exception {
        if (!"1".equals(System.getenv(UNPINNED_ENV))
                && System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/rectpacking-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new RectPackingMetaDataProvider(), new RectPackingOptions(),
                new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        System.setProperty(IDENTIFIER_SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "rectpacking-row");
            t.setDaemon(true);
            return t;
        });
    }

    /** Runs the task on the worker thread; a run past the timeout ends the recording. */
    static <T> T timed(String what, Callable<T> task) throws Exception {
        Future<T> f = pool.submit(task);
        try {
            return f.get(ROW_TIMEOUT_SECONDS, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            System.err.println("TIMEOUT " + what + " (" + ROW_TIMEOUT_SECONDS + " s)");
            System.exit(1);
            return null;
        } catch (ExecutionException e) {
            if (e.getCause() instanceof Exception ex) {
                throw ex;
            }
            throw e;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Rows

    static List<Row> buildRows() throws Exception {
        Random rnd = new Random(SEED);
        List<Row> rows = new ArrayList<>();
        for (Spec s : RectPackingVectorsScenarios.shapes(rnd)) {
            for (Factor f : s.factors) {
                if (f.micro && !s.micro) {
                    continue;
                }
                Supplier<ElkNode> prep = prepare(s, f);
                Row full = row(FULL + "/" + s.id + "/" + f.id, FULL, prep, s);
                rows.add(full);
                if (s.stops && f.stops && full.group.equals(FULL) && stopsWanted(s, f)) {
                    rows.add(row(STOPS + "/" + s.id + "/" + f.id, STOPS, prep, s));
                }
            }
        }
        for (Spec s : RectPackingVectorsScenarios.throwsSpecs()) {
            rows.add(row(THROWS + "/" + s.id, THROWS, prepare(s, s.factors.get(0)), s));
        }
        return rows;
    }

    /** The hierarchy dumps every compound node's loop at every stop (about 100 kB a row): only these factors get a stops row there. */
    static final Map<String, Set<String>> STOPS_ONLY = Map.of("hier", Set.of("default", "packingSIMPLE", "whitespaceEQUAL_BETWEEN_STRUCTURES",
            "iterations2", "interactiveDesiredTies", "orderBySize", "inNewRowThird", "targetWidth150"));

    static boolean stopsWanted(Spec s, Factor f) {
        Set<String> only = STOPS_ONLY.get(s.id);
        return only == null || only.contains(f.id);
    }

    static Supplier<ElkNode> prepare(Spec s, Factor f) {
        return () -> {
            ElkNode root = s.make.get();
            if (s.keep) {
                root.setProperty(CoreOptions.ALGORITHM, ALGORITHM_ID);
            } else {
                for (ElkNode l : layouts(root)) {
                    l.setProperty(CoreOptions.ALGORITHM, ALGORITHM_ID);
                }
                if (!root.hasProperty(CoreOptions.ALGORITHM)) {
                    root.setProperty(CoreOptions.ALGORITHM, ALGORITHM_ID);
                }
            }
            for (ElkNode l : layouts(root)) {
                f.apply.accept(l);
            }
            if (!root.hasProperty(CoreOptions.ALGORITHM)) {
                throw new RectPackingVectors.Bug("root without algorithm");
            }
            return root;
        };
    }

    /** The root and every descendant that has children, pre-order. */
    static List<ElkNode> layouts(ElkNode root) {
        List<ElkNode> r = new ArrayList<>();
        collectLayouts(root, r);
        if (r.isEmpty()) {
            r.add(root);
        }
        return r;
    }

    static void collectLayouts(ElkNode n, List<ElkNode> out) {
        if (!n.getChildren().isEmpty()) {
            out.add(n);
            for (ElkNode c : n.getChildren()) {
                collectLayouts(c, out);
            }
        }
    }

    /** Builds one row twice from scratch; the second serialisation must equal the first. */
    static Row row(String id, String group, Supplier<ElkNode> prep, Spec spec) throws Exception {
        Row a = buildRow(id, group, prep, spec, true);
        Row b = buildRow(id, group, prep, spec, false);
        if (!a.json.equals(b.json)) {
            throw new RectPackingVectors.Bug("row " + id + " is not stable across two builds");
        }
        return a;
    }

    static Row buildRow(String id, String group, Supplier<ElkNode> prep, Spec spec, boolean record) throws Exception {
        if (record && System.getenv("RECTPACKING_TRACE") != null) {
            System.err.println("TRACE ROW " + id);
        }
        ElkNode original = prep.get();
        String input = RectPackingVectorsScenarios.export(original);
        boolean stops = group.equals(STOPS);
        Outcome viaImport = timed(id, () -> run(ElkGraphJson.forGraph(input).toElk(), spec.direct, stops));
        Outcome viaOriginal = timed(id, () -> run(prep.get(), spec.direct, stops));
        if (viaImport.threw != viaOriginal.threw || !viaImport.json.equals(viaOriginal.json)) {
            throw new RectPackingVectors.Bug("round trip: row " + id + " differs between the re-imported and the original graph:\n" + viaImport.json
                    + "\n" + viaOriginal.json);
        }
        String finalGroup = group;
        String finalId = id;
        if (spec.auto && group.equals(FULL) && viaImport.threw) {
            finalGroup = THROWS;
            finalId = THROWS + "/" + spec.id;
        }
        if (finalGroup.equals(THROWS) != viaImport.threw) {
            throw new RectPackingVectors.Bug("row " + id + (viaImport.threw ? " threw but is planned " + group + ": " + viaImport.json
                    : " is planned throws but ran"));
        }
        if (record) {
            RectPackingVectorsOptions.countCoverage(finalGroup, original);
        }
        if (viaImport.threw) {
            Outcome viaStops = timed(id, () -> run(ElkGraphJson.forGraph(input).toElk(), spec.direct, true));
            if (!viaStops.threw || !viaStops.json.equals(viaImport.json)) {
                throw new RectPackingVectors.Bug("row " + id + ": the stops path does not throw the same exception: " + viaStops.json + " vs "
                        + viaImport.json);
            }
        } else if (record) {
            for (Map.Entry<String, Integer> e : viaImport.flags.entrySet()) {
                STOP_FLAGS.merge(e.getKey(), e.getValue(), Integer::sum);
            }
        }
        StringBuilder sb = new StringBuilder("{\"id\": ");
        RectPackingVectorsScenarios.str(sb, finalId);
        sb.append(", \"group\": \"").append(finalGroup).append("\", \"input\": ").append(input).append(", \"expected\": ")
                .append(viaImport.json).append('}');
        return new Row(finalId, finalGroup, sb.toString());
    }

    // ------------------------------------------------------------------------------------------------------------
    // Runs

    static Outcome run(ElkNode root, boolean direct, boolean stops) {
        String mode = direct ? MODE_PROVIDER : MODE_ENGINE;
        try {
            if (!stops) {
                drive(root, direct, new BasicProgressMonitor());
                return new Outcome(false, "{\"layoutNode\": \"" + ROOT_ID + "\", \"mode\": \"" + mode + "\", " + dumpBody(root) + "}",
                        Map.of());
            }
            return runStops(root, direct, mode);
        } catch (RuntimeException e) {
            Throwable cause = rootCause(e);
            StackTraceElement frame = elkFrame(cause);
            if (e instanceof RectPackingVectors.Bug || frame == null) {
                throw e;
            }
            StringBuilder sb = new StringBuilder("{\"layoutNode\": \"" + ROOT_ID + "\", \"mode\": \"" + mode
                    + "\", \"throws\": {\"class\": ");
            RectPackingVectorsScenarios.str(sb, cause.getClass().getName());
            sb.append(", \"message\": ");
            RectPackingVectorsScenarios.str(sb, cause.getMessage());
            sb.append(", \"frame\": ");
            RectPackingVectorsScenarios.str(sb, frame.getFileName() + ":" + frame.getLineNumber());
            sb.append("}}");
            return new Outcome(true, sb.toString(), Map.of());
        }
    }

    static void drive(ElkNode root, boolean direct, org.eclipse.elk.core.util.IElkProgressMonitor monitor) {
        if (direct) {
            RectPackingLayoutProvider provider = new RectPackingLayoutProvider();
            provider.initialize("");
            provider.layout(root, monitor);
        } else {
            new RecursiveGraphLayoutEngine().layout(root, monitor);
        }
    }

    static Throwable rootCause(Throwable t) {
        Throwable c = t;
        while (c.getCause() != null && c.getCause() != c) {
            c = c.getCause();
        }
        return c;
    }

    /** The innermost org.eclipse.elk frame of the throwable (before any frame of this program), or null. */
    static StackTraceElement elkFrame(Throwable e) {
        for (StackTraceElement f : e.getStackTrace()) {
            if (f.getClassName().startsWith("RectPackingVectors")) {
                return null;
            }
            if (f.getClassName().startsWith("org.eclipse.elk.")) {
                return f;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------
    // The recording monitor

    /** A progress monitor with logging on that hands every logGraph(ElkNode, tag) of the provider loop to the recorder. */
    static final class Rec extends BasicProgressMonitor {
        final Recorder rec;

        Rec(Recorder rec) {
            this.rec = rec;
            withLogging(true);
        }

        @Override
        protected BasicProgressMonitor doSubTask(float work, int maxHierarchyLevels) {
            return new Rec(rec);
        }

        @Override
        public void logGraph(ElkNode graph, String tag) {
            rec.event(graph, tag);
        }
    }

    static final class Entry {
        final String graph;
        final List<String> processors = new ArrayList<>();
        final List<String> stops = new ArrayList<>();
        String last;

        Entry(String graph) {
            this.graph = graph;
        }
    }

    static final class Recorder {
        final Map<String, Entry> graphs = new LinkedHashMap<>();
        final Map<String, Integer> flags = new TreeMap<>();

        void event(ElkNode g, String tag) {
            Matcher m = BEFORE.matcher(tag);
            if (m.matches()) {
                Entry e = graphs.computeIfAbsent(RectPackingVectorsOptions.id(g), Entry::new);
                int k = RectPackingVectorsScenarios.parseIntArg("processor index", m.group(1));
                String name = m.group(2);
                if (k != e.processors.size()) {
                    throw new RectPackingVectors.Bug("processor index " + k + " out of order on " + e.graph);
                }
                e.stops.add(stop(k == 0 ? "begin" : "after:" + e.last, g, e.last));
                e.processors.add(name);
                e.last = name;
                flags.merge("proc:" + name, 1, Integer::sum);
            } else if (FINISHED.matcher(tag).matches()) {
                Entry e = graphs.get(RectPackingVectorsOptions.id(g));
                e.stops.add(stop("after:" + e.last, g, e.last));
            } else if (tag.equals("Output")) {
                graphs.get(RectPackingVectorsOptions.id(g)).stops.add(stop("end", g, null));
            } else {
                flags.merge("log:" + tag.replaceAll("\\d+", "N"), 1, Integer::sum);
            }
        }

        String stop(String name, ElkNode g, String previous) {
            return "{\"stop\": " + RectPackingVectorsScenarios.q(name) + ", \"state\": {" + stateBody(g, previous, flags) + "}}";
        }
    }

    static Outcome runStops(ElkNode root, boolean direct, String mode) {
        String inputJson = RectPackingVectorsScenarios.export(root);
        Recorder rec = new Recorder();
        drive(root, direct, new Rec(rec));
        String finalBody = dumpBody(root);
        ElkNode copy = ElkGraphJson.forGraph(inputJson).toElk();
        drive(copy, direct, new BasicProgressMonitor());
        if (!finalBody.equals(dumpBody(copy))) {
            throw new RectPackingVectors.Bug("the recording run differs from a plain run:\n" + finalBody + "\n" + dumpBody(copy));
        }
        List<String> gs = new ArrayList<>();
        for (Entry e : rec.graphs.values()) {
            List<String> procs = new ArrayList<>();
            e.processors.forEach(p -> procs.add(RectPackingVectorsScenarios.q(p)));
            gs.add("{\"graph\": " + RectPackingVectorsScenarios.q(e.graph) + ", \"processors\": " + RectPackingVectorsOptions.list(procs) + ", \"stops\": [\n" + String.join(",\n", e.stops)
                    + "\n]}");
        }
        if (rec.graphs.isEmpty()) {
            rec.flags.put("box", 1);
        }
        String json = "{\"layoutNode\": \"" + ROOT_ID + "\", \"mode\": \"" + mode + "\", \"graphs\": [\n" + String.join(",\n", gs)
                + "\n], \"flags\": " + RectPackingVectorsOptions.flagsJson(rec.flags) + ", \"final\": {" + finalBody + "}}";
        return new Outcome(false, json.replace("\n", ""), rec.flags);
    }

    // ------------------------------------------------------------------------------------------------------------
    // Dumps

    static String dumpBody(ElkNode top) {
        Dump d = new Dump();
        d.run(top);
        return d.body();
    }

    static final class Dump {
        String graph;
        final List<String> nodes = new ArrayList<>(), ports = new ArrayList<>(), labels = new ArrayList<>(), extras = new ArrayList<>();
        final Set<String> seen = new HashSet<>();

        void run(ElkNode top) {
            graph = RectPackingVectorsOptions.box(unique(RectPackingVectorsOptions.id(top)), top.getX(), top.getY(), top.getWidth(), top.getHeight());
            labels(top.getLabels());
            ports(top);
            visit(top);
        }

        String body() {
            return "\"graph\": " + graph + ", \"nodes\": " + RectPackingVectorsOptions.list(nodes) + ", \"ports\": " + RectPackingVectorsOptions.list(ports) + ", \"labels\": "
                    + RectPackingVectorsOptions.list(labels) + ", \"extras\": " + RectPackingVectorsOptions.list(extras);
        }

        String unique(String id) {
            if (!seen.add(id)) {
                throw new RectPackingVectors.Bug("duplicate element id " + id);
            }
            return id;
        }

        void ports(ElkNode n) {
            for (ElkPort p : n.getPorts()) {
                String pid = unique(RectPackingVectorsOptions.id(p));
                ports.add(RectPackingVectorsOptions.box(pid, p.getX(), p.getY(), p.getWidth(), p.getHeight()));
                labels(p.getLabels());
            }
        }

        void visit(ElkNode parent) {
            if (!parent.getContainedEdges().isEmpty()) {
                throw new RectPackingVectors.Bug("graphs with edges are not recorded: " + parent.getIdentifier());
            }
            for (ElkNode n : parent.getChildren()) {
                String nid = unique(RectPackingVectorsOptions.id(n));
                nodes.add(RectPackingVectorsOptions.box(nid, n.getX(), n.getY(), n.getWidth(), n.getHeight()));
                if (n.hasProperty(RectPackingOptions.CURRENT_POSITION) || n.hasProperty(CoreOptions.PRIORITY)) {
                    extras.add("{\"id\": " + RectPackingVectorsScenarios.q(nid) + ", \"currentPosition\": "
                            + (n.hasProperty(RectPackingOptions.CURRENT_POSITION) ? String.valueOf(n.getProperty(RectPackingOptions.CURRENT_POSITION))
                                    : "null")
                            + ", \"priority\": "
                            + (n.hasProperty(CoreOptions.PRIORITY) ? String.valueOf(n.getProperty(CoreOptions.PRIORITY)) : "null") + "}");
                }
                labels(n.getLabels());
                ports(n);
                visit(n);
            }
        }

        void labels(List<ElkLabel> ls) {
            for (ElkLabel l : ls) {
                String lid = unique(RectPackingVectorsOptions.id(l));
                labels.add(RectPackingVectorsOptions.box(lid, l.getX(), l.getY(), l.getWidth(), l.getHeight()));
                labels(l.getLabels());
            }
        }
    }

    static String stateBody(ElkNode g, String previous, Map<String, Integer> flags) {
        StringBuilder sb = new StringBuilder(dumpBody(g));
        sb.append(", \"props\": {\"additionalHeight\": ").append(dprop(g, InternalProperties.ADDITIONAL_HEIGHT))
                .append(", \"drawingHeight\": ").append(dprop(g, InternalProperties.DRAWING_HEIGHT))
                .append(", \"drawingWidth\": ").append(dprop(g, InternalProperties.DRAWING_WIDTH))
                .append(", \"minHeight\": ").append(dprop(g, InternalProperties.MIN_HEIGHT))
                .append(", \"minWidth\": ").append(dprop(g, InternalProperties.MIN_WIDTH))
                .append(", \"targetWidth\": ").append(dprop(g, InternalProperties.TARGET_WIDTH))
                .append(", \"minRowIncrease\": ").append(dprop(g, InternalProperties.MIN_ROW_INCREASE))
                .append(", \"maxRowIncrease\": ").append(dprop(g, InternalProperties.MAX_ROW_INCREASE))
                .append(", \"minRowDecrease\": ").append(dprop(g, InternalProperties.MIN_ROW_DECREASE))
                .append(", \"maxRowDecrease\": ").append(dprop(g, InternalProperties.MAX_ROW_DECREASE)).append('}');
        sb.append(", \"padding\": ").append(explicitPadding(g));
        sb.append(", \"rows\": ").append(g.hasProperty(InternalProperties.ROWS) ? RectPackingVectorsOptions.rowsJson(g.getProperty(InternalProperties.ROWS), flags) : "null");
        if ("GreedyWidthApproximator".equals(previous)) {
            sb.append(", \"drawing\": ").append(drawingJson(g));
        }
        return sb.toString();
    }

    static String dprop(ElkNode g, IProperty<Double> p) {
        return g.hasProperty(p) ? RectPackingVectorsScenarios.hex(g.getProperty(p)) : "null";
    }

    /** The stored padding without getProperty (which would store a copy of the default on the element). */
    static String explicitPadding(ElkNode g) {
        for (Map.Entry<IProperty<?>, Object> e : g.getAllProperties().entrySet()) {
            if (e.getKey().getId().equals(CoreOptions.PADDING.getId())) {
                return e.getValue() instanceof ElkPadding p ? RectPackingVectorsOptions.padding(p) : "null";
            }
        }
        return "null";
    }

    /** Re-runs the first iteration on the live graph (the Greedy processor discards its DrawingData); the nodes must not move. */
    static String drawingJson(ElkNode g) {
        List<ElkNode> rects = g.getChildren();
        long[] before = positions(rects);
        AreaApproximation a = new AreaApproximation(g.getProperty(RectPackingOptions.ASPECT_RATIO),
                g.getProperty(RectPackingOptions.WIDTH_APPROXIMATION_OPTIMIZATION_GOAL),
                g.getProperty(RectPackingOptions.WIDTH_APPROXIMATION_LAST_PLACE_SHIFT));
        DrawingData d = a.approxBoundingBox(rects, g.getProperty(RectPackingOptions.SPACING_NODE_NODE),
                g.getProperty(RectPackingOptions.PADDING));
        if (!Arrays.equals(before, positions(rects))) {
            throw new RectPackingVectors.Bug("the re-run of AreaApproximation moved a node of " + g.getIdentifier());
        }
        return "{\"dar\": " + RectPackingVectorsScenarios.hex(d.getDesiredAspectRatio()) + ", \"drawingWidth\": " + RectPackingVectorsScenarios.hex(d.getDrawingWidth())
                + ", \"drawingHeight\": " + RectPackingVectorsScenarios.hex(d.getDrawingHeight()) + ", \"scaleMeasure\": " + RectPackingVectorsScenarios.hex(d.getScaleMeasure())
                + ", \"area\": " + RectPackingVectorsScenarios.hex(d.getArea()) + ", \"aspectRatio\": " + RectPackingVectorsScenarios.hex(d.getAspectRatio()) + ", \"placementOption\": "
                + RectPackingVectorsScenarios.q(d.getPlacementOption().name()) + ", \"nextX\": " + RectPackingVectorsScenarios.hex(d.getNextXcoordinate()) + ", \"nextY\": "
                + RectPackingVectorsScenarios.hex(d.getNextYcoordinate()) + "}";
    }

    /** The x and y of every rectangle as Double.doubleToLongBits: a NaN equals a NaN whichever its sign bit (issue #72). */
    static long[] positions(List<ElkNode> rects) {
        long[] r = new long[rects.size() * 2];
        for (int i = 0; i < rects.size(); i++) {
            r[2 * i] = Double.doubleToLongBits(rects.get(i).getX());
            r[2 * i + 1] = Double.doubleToLongBits(rects.get(i).getY());
        }
        return r;
    }
}
