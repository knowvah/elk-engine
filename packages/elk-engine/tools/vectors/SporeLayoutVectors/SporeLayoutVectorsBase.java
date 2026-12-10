// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 4 of the recorder tools/vectors/SporeLayoutVectors.java (issue #143):
// the constants, the records, setup and the rows (groups full, stops, throws, minst, objects).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.stream.Stream;
import org.eclipse.elk.alg.common.TEdge;
import org.eclipse.elk.alg.common.TTriangle;
import org.eclipse.elk.alg.force.options.ForceMetaDataProvider;
import org.eclipse.elk.alg.force.options.ForceOptions;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.alg.spore.options.SporeCompactionOptions;
import org.eclipse.elk.alg.spore.options.SporeMetaDataProvider;
import org.eclipse.elk.alg.spore.options.SporeOverlapRemovalOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class SporeLayoutVectorsBase {

    static final String OUTPUT = "spore-layout.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String IDENTIFIER_SEED_PROPERTY = "org.eclipse.elk.graph.util.identifierSeed";
    static final String UNPINNED_ENV = "SPORE_UNPINNED";
    static final String DEBUG_HOME = ".spore-debug-home";
    static final String OVERLAP = SporeOverlapRemovalOptions.ALGORITHM_ID, COMPACTION = SporeCompactionOptions.ALGORITHM_ID;
    static final long SEED = 8301L;
    static final long MAX_BYTES = 16L * 1024 * 1024;
    static final int ROW_TIMEOUT_SECONDS = 120, CHAIN_TIMEOUT_SECONDS = 300;
    static final int JITTER_RUNS = 6, MINST_MAX_CALLS = 8, CHAIN_NODES = 2000;
    static final int TREEIFY_THRESHOLD = 8, MIN_TREEIFY_CAPACITY = 64, DEFAULT_CAPACITY = 16;
    static final double LOAD_FACTOR = 0.75, OVERLAP_EPS = 1e-9, DISPLACEMENT_FACTOR = 4;
    static final String FULL = "full", STOPS = "stops", THROWS = "throws", MINST = "minst", JITTER = "jitter";
    static final List<String> GROUPS = List.of(FULL, STOPS, THROWS, MINST, JITTER);
    /** The additive group (T13b): JDK/ELK equality semantics, no graph. Not part of GROUPS (coverage and tieSummary stay as they were). */
    static final String OBJECTS = "objects";
    /** The additive group of issue #106: the jitter scenarios as exact stops rows. Not part of GROUPS either. */
    static final String SHIFT = "shift";
    static final List<String> ROW_GROUPS = List.of(FULL, STOPS, THROWS, MINST, JITTER, SHIFT, OBJECTS);
    static final String ROOT_ID = "root";
    static final double LABEL_CHAR_WIDTH = 6.5, LABEL_HEIGHT = 13.0;
    static final String S_UNDERLYING = "underlying", S_IMPORT = "import", S_SCANLINE = "scanline", S_TRIANGULATION = "triangulation",
            S_TREE = "tree", S_GROW = "grow", S_UPDATE = "update", S_COMPACTION = "compaction", S_END = "end";
    static final List<String> STOP_NAMES = List.of(S_UNDERLYING, S_IMPORT, S_SCANLINE, S_TRIANGULATION, S_TREE, S_GROW, S_UPDATE,
            S_COMPACTION, S_END);
    static final String CORPUS_OVERLAP = "test/corpus/generated/sporeOverlap-graph-small.json";
    static final String CORPUS_COMPACTION = "test/corpus/generated/sporeCompaction-graph-small.json";

    static final List<String> NON_FINITE = List.of("-Infinity", "Infinity", "NaN");

    record Row(String id, String group, String json, String alg, boolean orderSensitive, boolean treeified) { }

    record Factor(String id, Consumer<ElkNode> apply) { }

    /** A scenario: make builds the unprepared graph (no algorithm option); light = the sporeCompaction chain row (see build). */
    record Spec(String id, String alg, Supplier<ElkNode> make, boolean stops, List<Factor> factors, boolean light) {
        Spec(String id, String alg, Supplier<ElkNode> make, boolean stops, List<Factor> factors) {
            this(id, alg, make, stops, factors, false);
        }
    }

    /** One NaiveMinST call of a stepwise run. */
    record Minst(int iteration, boolean scanline, String json, boolean orderSensitive, boolean treeified) { }

    /** The outcome of an engine run: the ELK dump, or the throws body. */
    record Outcome(boolean threw, String body) { }

    static ExecutorService pool;
    static Path REPO;
    static final List<String> NOTES = new ArrayList<>();

    static void setup(Path debugHome) throws Exception {
        if (!"1".equals(System.getenv(UNPINNED_ENV))
                && System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/spore-layout-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new SporeMetaDataProvider(), new SporeCompactionOptions(), new SporeOverlapRemovalOptions(),
                new ForceMetaDataProvider(), new ForceOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        System.setProperty(IDENTIFIER_SEED_PROPERTY, "1");
        // ElkUtil.debugFolderPath writes under user.home; debugMode rows must stay inside the output directory
        deleteTree(debugHome);
        Files.createDirectories(debugHome);
        System.setProperty("user.home", debugHome.toString());
        pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "spore-row");
            t.setDaemon(true);
            return t;
        });
    }

    static void deleteTree(Path p) throws IOException {
        if (!Files.exists(p)) {
            return;
        }
        try (Stream<Path> s = Files.walk(p)) {
            for (Path q : s.sorted(Comparator.reverseOrder()).toList()) {
                Files.delete(q);
            }
        }
    }

    /** Runs the task on the worker thread; a run past the timeout ends the recording. */
    static <T> T timed(String what, int seconds, Callable<T> task) throws Exception {
        Future<T> f = pool.submit(task);
        try {
            return f.get(seconds, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            System.err.println("TIMEOUT " + what + " (" + seconds + " s)");
            System.exit(1);
            return null;
        } catch (ExecutionException e) {
            if (e.getCause() instanceof Exception ex) {
                throw ex;
            }
            if (e.getCause() instanceof Error er) {
                throw er;
            }
            throw e;
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Rows

    static List<Row> buildRows() throws Exception {
        List<Row> rows = new ArrayList<>();
        for (Spec s : SporeLayoutVectorsScenarios.fullSpecs()) {
            for (Factor f : s.factors) {
                rows.addAll(stable(s, f, FULL));
                if (s.stops) {
                    rows.addAll(stable(s, f, STOPS));
                }
            }
        }
        for (Spec s : SporeLayoutVectorsScenarios.throwsSpecs()) {
            rows.addAll(stable(s, s.factors.get(0), THROWS));
        }
        for (Spec s : SporeLayoutVectorsScenarios.minstSpecs()) {
            for (Factor f : s.factors) {
                rows.addAll(stable(s, f, MINST));
            }
        }
        for (Spec s : SporeLayoutVectorsScenarios.jitterSpecs()) {
            for (Factor f : s.factors) {
                List<Row> r = stable(s, f, FULL);
                if (!r.get(0).group.equals(JITTER)) {
                    throw new SporeLayoutVectors.Bug("jitter scenario " + s.id + " did not reach the shiftUntilUnique loop");
                }
                rows.addAll(r);
                rows.addAll(stable(s, f, SHIFT));
            }
        }
        rows.addAll(objectsRows());
        rows.sort(Comparator.comparingInt(r -> ROW_GROUPS.indexOf(r.group)));
        return rows;
    }

    // ------------------------------------------------------------------------------------------------------------
    // Group objects (T13b)

    /** One operand of an objects row: type KVector (x, y), Double (x) or TEdge (r0, r1) / TTriangle (r0, r1, r2) over named objects. */
    record Spec3(String type, double x, double y, String r0, String r1, String r2) { }

    static Spec3 kv(double x, double y) {
        return new Spec3("KVector", x, y, null, null, null);
    }

    static Spec3 dbl(double d) {
        return new Spec3("Double", d, 0, null, null, null);
    }

    static Spec3 edge(String u, String v) {
        return new Spec3("TEdge", 0, 0, u, v, null);
    }

    static Spec3 tri(String a, String b, String c) {
        return new Spec3("TTriangle", 0, 0, a, b, c);
    }

    static String bits(double d) {
        return "\"" + String.format("%016x", Double.doubleToLongBits(d)) + "\"";
    }

    static String specJson(Spec3 s) {
        return switch (s.type) {
            case "KVector" -> "{\"type\": \"KVector\", \"x\": " + bits(s.x) + ", \"y\": " + bits(s.y) + "}";
            case "Double" -> "{\"type\": \"Double\", \"bits\": " + bits(s.x) + "}";
            case "TEdge" -> "{\"type\": \"TEdge\", \"u\": " + SporeLayoutVectorsScenarios.q(s.r0) + ", \"v\": " + SporeLayoutVectorsScenarios.q(s.r1) + "}";
            default -> "{\"type\": \"TTriangle\", \"a\": " + SporeLayoutVectorsScenarios.q(s.r0) + ", \"b\": " + SporeLayoutVectorsScenarios.q(s.r1) + ", \"c\": " + SporeLayoutVectorsScenarios.q(s.r2) + "}";
        };
    }

    static Object instantiate(String name, Map<String, Spec3> specs, Map<String, Object> made) {
        Object done = made.get(name);
        if (done != null) {
            return done;
        }
        Spec3 s = specs.get(name);
        Object o = switch (s.type) {
            case "KVector" -> new KVector(s.x, s.y);
            case "Double" -> Double.valueOf(s.x);
            case "TEdge" -> new TEdge((KVector) instantiate(s.r0, specs, made), (KVector) instantiate(s.r1, specs, made));
            default -> new TTriangle((KVector) instantiate(s.r0, specs, made), (KVector) instantiate(s.r1, specs, made),
                    (KVector) instantiate(s.r2, specs, made));
        };
        made.put(name, o);
        return o;
    }

    static boolean callObjects(String call, Object a, Object b) {
        if (a == null && !call.equals("Objects.equals")) {
            throw new IllegalArgumentException(call + " needs a non-null receiver (only Objects.equals rows pass null)");
        }
        return switch (call) {
            case "Objects.equals" -> Objects.equals(a, b);
            case "equals" -> a.equals(b);
            default -> ((TTriangle) a).contains((KVector) b);
        };
    }

    static Row objectsRow(String call, String scenario, Map<String, Spec3> specs, String arg0, String arg1) {
        Map<String, Object> made = new HashMap<>();
        for (String name : specs.keySet()) {
            instantiate(name, specs, made);
        }
        boolean result = callObjects(call, arg0 == null ? null : made.get(arg0), arg1 == null ? null : made.get(arg1));
        StringBuilder in = new StringBuilder("{\"call\": " + SporeLayoutVectorsScenarios.q(call) + ", \"objects\": {");
        int i = 0;
        for (Map.Entry<String, Spec3> e : specs.entrySet()) {
            in.append(i++ == 0 ? "" : ", ").append(SporeLayoutVectorsScenarios.q(e.getKey())).append(": ").append(specJson(e.getValue()));
        }
        in.append("}, \"args\": [").append(arg0 == null ? "null" : SporeLayoutVectorsScenarios.q(arg0)).append(", ").append(arg1 == null ? "null" : SporeLayoutVectorsScenarios.q(arg1))
                .append("]}");
        String id = OBJECTS + "/" + call + "/" + scenario;
        return new Row(id, OBJECTS, rowJson(id, OBJECTS, in.toString(), "{\"result\": " + result + "}"), "none", false, false);
    }

    static Map<String, Spec3> specs(Object... nameSpecPairs) {
        if (nameSpecPairs.length % 2 != 0) {
            throw new IllegalArgumentException("specs() takes name/spec pairs, got " + nameSpecPairs.length + " arguments");
        }
        Map<String, Spec3> m = new LinkedHashMap<>();
        for (int i = 0; i < nameSpecPairs.length; i += 2) {
            m.put((String) nameSpecPairs[i], (Spec3) nameSpecPairs[i + 1]);
        }
        return m;
    }

    static List<Row> objectsRows() {
        List<Row> rows = new ArrayList<>();
        Object[][] vectors = {{"nanY", 1.5, Double.NaN}, {"nanX", Double.NaN, 1.5}, {"nanBoth", Double.NaN, Double.NaN},
                {"finite", 1.5, -2.5}};
        for (Object[] v : vectors) {
            Spec3 spec = kv((double) v[1], (double) v[2]);
            String sc = "kvector/" + v[0];
            for (String call : List.of("Objects.equals", "equals")) {
                rows.add(objectsRow(call, sc + "/same", specs("v", spec), "v", "v"));
                rows.add(objectsRow(call, sc + "/distinct", specs("v", spec, "w", spec), "v", "w"));
            }
        }
        for (String call : List.of("Objects.equals", "equals")) {
            rows.add(objectsRow(call, "kvector/zeroNegZero/distinct", specs("v", kv(0.0, 0.0), "w", kv(-0.0, 0.0)), "v", "w"));
        }
        Map<String, Spec3> one = specs("v", kv(1.5, -2.5));
        rows.add(objectsRow("Objects.equals", "null/nullNull", one, null, null));
        rows.add(objectsRow("Objects.equals", "null/nullVector", one, null, "v"));
        rows.add(objectsRow("Objects.equals", "null/vectorNull", one, "v", null));
        for (String t : List.of("nanTriangle", "finiteTriangle")) {
            double cx = t.equals("nanTriangle") ? Double.NaN : 2.0;
            Map<String, Spec3> m = specs("a", kv(0.0, 0.0), "b", kv(4.0, 0.0), "c", kv(cx, 3.0), "t", tri("a", "b", "c"),
                    "aCopy", kv(0.0, 0.0), "cCopy", kv(cx, 3.0), "other", kv(9.0, 9.0));
            rows.add(objectsRow("TTriangle.contains", t + "/sameVertexC", m, "t", "c"));
            rows.add(objectsRow("TTriangle.contains", t + "/distinctEqualC", m, "t", "cCopy"));
            rows.add(objectsRow("TTriangle.contains", t + "/sameVertexA", m, "t", "a"));
            rows.add(objectsRow("TTriangle.contains", t + "/distinctEqualA", m, "t", "aCopy"));
            rows.add(objectsRow("TTriangle.contains", t + "/unrelated", m, "t", "other"));
        }
        for (String t : List.of("nanEdge", "finiteEdge")) {
            double px = t.equals("nanEdge") ? Double.NaN : 1.0;
            Map<String, Spec3> m = specs("p", kv(px, 1.0), "q", kv(2.0, 2.0), "pCopy", kv(px, 1.0), "qCopy", kv(2.0, 2.0),
                    "e1", edge("p", "q"), "e2", edge("p", "q"), "swapped", edge("q", "p"), "copies", edge("pCopy", "qCopy"));
            for (String call : List.of("Objects.equals", "equals")) {
                rows.add(objectsRow(call, t + "/self", m, "e1", "e1"));
                rows.add(objectsRow(call, t + "/sameVertices", m, "e1", "e2"));
                rows.add(objectsRow(call, t + "/swappedVertices", m, "e1", "swapped"));
                rows.add(objectsRow(call, t + "/distinctEqualVertices", m, "e1", "copies"));
            }
        }
        Object[][] boxes = {{"nan", Double.NaN, Double.NaN}, {"zeroNegZero", 0.0, -0.0}, {"zeroZero", 0.0, 0.0},
                {"finite", 1.5, 1.5}};
        for (Object[] b : boxes) {
            for (String call : List.of("Objects.equals", "equals")) {
                rows.add(objectsRow(call, "double/" + b[0] + "/sameBox", specs("d", dbl((double) b[1])), "d", "d"));
                rows.add(objectsRow(call, "double/" + b[0] + "/distinctBoxes",
                        specs("d", dbl((double) b[1]), "e", dbl((double) b[2])), "d", "e"));
            }
        }
        return rows;
    }

    static String algShort(String alg) {
        return alg.equals(OVERLAP) ? "overlap" : "compaction";
    }

    static Supplier<ElkNode> prepare(Spec s, Factor f) {
        return () -> {
            ElkNode root = s.make.get();
            root.setProperty(CoreOptions.ALGORITHM, s.alg);
            f.apply.accept(root);
            return root;
        };
    }

    /** Builds a planned row twice from scratch (a light row once); the serialisations must agree. */
    static List<Row> stable(Spec s, Factor f, String group) throws Exception {
        String base = algShort(s.alg) + "/" + s.id + (group.equals(THROWS) ? "" : "/" + f.id);
        Supplier<ElkNode> prep = prepare(s, f);
        List<Row> a = build(base, group, s, prep, true);
        if (!s.light) {
            List<Row> b = build(base, group, s, prep, false);
            if (a.size() != b.size()) {
                throw new SporeLayoutVectors.Bug("row " + base + " is not stable across two builds (row count)");
            }
            for (int i = 0; i < a.size(); i++) {
                if (!a.get(i).json.equals(b.get(i).json)) {
                    throw new SporeLayoutVectors.Bug("row " + a.get(i).id + " is not stable across two builds:\n" + expectedOf(a.get(i).json) + "\n"
                            + expectedOf(b.get(i).json));
                }
            }
        }
        if (!group.equals(THROWS) && !group.equals(JITTER) && Boolean.TRUE.equals(debugFlag(prep.get()))) {
            checkDebugInvariant(base, group, s, prep, a);
        }
        return a;
    }

    static Boolean debugFlag(ElkNode root) {
        return root.hasProperty(CoreOptions.DEBUG_MODE) ? root.getProperty(CoreOptions.DEBUG_MODE) : null;
    }

    /** A debugMode row must record what the same input records without debugMode (debug output only writes SVG files). */
    static void checkDebugInvariant(String base, String group, Spec s, Supplier<ElkNode> prep, List<Row> rows) throws Exception {
        Supplier<ElkNode> plain = () -> {
            ElkNode r = prep.get();
            r.setProperty(CoreOptions.DEBUG_MODE, false);
            return r;
        };
        List<Row> b = build(base, group, s, plain, false);
        for (int i = 0; i < rows.size(); i++) {
            String e1 = expectedOf(rows.get(i).json), e2 = expectedOf(b.get(i).json);
            if (!e1.equals(e2)) {
                throw new SporeLayoutVectors.Bug("row " + rows.get(i).id + ": debugMode changes the result");
            }
        }
    }

    static String expectedOf(String rowJson) {
        return rowJson.substring(rowJson.indexOf(", \"expected\": "));
    }

    static List<Row> build(String base, String group, Spec s, Supplier<ElkNode> prep, boolean record) throws Exception {
        String alg = s.alg;
        int timeout = s.light ? CHAIN_TIMEOUT_SECONDS : ROW_TIMEOUT_SECONDS;
        ElkNode original = prep.get();
        String input = SporeLayoutVectorsScenarios.export(original);
        boolean complete = !s.light; // light: the stepwise run stops after P2 (DepthFirstCompaction runs in the engine only)
        SporeLayoutVectorsSteps.Step viaImport = timed(base, timeout, () -> SporeLayoutVectorsSteps.stepRun(load(input), alg, complete));
        SporeLayoutVectorsSteps.Step viaOriginal = timed(base, timeout, () -> SporeLayoutVectorsSteps.stepRun(prep.get(), alg, complete));
        if (viaImport.jitterNodes != viaOriginal.jitterNodes) {
            throw new SporeLayoutVectors.Bug("row " + base + ": the jitter guard differs between the re-imported and the original graph");
        }
        boolean shift = group.equals(SHIFT); // the exact twin of a jitter row: it takes every check below
        if (shift && viaImport.jitterNodes == 0) {
            throw new SporeLayoutVectors.Bug("row " + base + " is planned shift but did not reach the shiftUntilUnique loop");
        }
        if (viaImport.jitterNodes > 0 && !shift) {
            if (!group.equals(FULL) && !group.equals(STOPS)) {
                throw new SporeLayoutVectors.Bug("row " + base + " is planned " + group + " but reached the shiftUntilUnique loop");
            }
            if (group.equals(STOPS)) {
                return List.of(); // the full twin of this scenario records the jitter row
            }
            if (record) {
                NOTES.add("jitter: " + base + " (" + viaImport.jitterNodes + " shifted vertices)");
                SporeLayoutVectorsHash.countCoverage(JITTER, alg, original);
            }
            return List.of(SporeLayoutVectorsHash.jitterRow(JITTER + "/" + base, alg, input, prep, viaImport.jitterNodes));
        }
        if (!viaImport.json().equals(viaOriginal.json())) {
            throw new SporeLayoutVectors.Bug("round trip: row " + base + " differs between the re-imported and the original graph (stepwise):\n"
                    + viaImport.json() + "\n" + viaOriginal.json());
        }
        Outcome engineImport = timed(base, timeout, () -> SporeLayoutVectorsSteps.engine(load(input)));
        Outcome engineOriginal = timed(base, timeout, () -> SporeLayoutVectorsSteps.engine(prep.get()));
        if (!engineImport.equals(engineOriginal)) {
            throw new SporeLayoutVectors.Bug("round trip: row " + base + " differs between the re-imported and the original graph:\n" + engineImport.body
                    + "\n" + engineOriginal.body);
        }
        if (group.equals(THROWS) != engineImport.threw) {
            throw new SporeLayoutVectors.Bug("row " + base + (engineImport.threw ? " threw but is planned " + group + ": " + engineImport.body
                    : " is planned throws but ran"));
        }
        if (engineImport.threw) {
            if (viaImport.throwsBody == null || !viaImport.throwsBody.equals(engineImport.body)) {
                throw new SporeLayoutVectors.Bug("row " + base + ": the stepwise path does not throw the same exception: " + viaImport.throwsBody + " vs "
                        + engineImport.body);
            }
        } else {
            if (viaImport.throwsBody != null) {
                throw new SporeLayoutVectors.Bug("row " + base + ": the stepwise path threw " + viaImport.throwsBody);
            }
            if (complete && !viaImport.endBody.equals(engineImport.body)) {
                throw new SporeLayoutVectors.Bug("row " + base + ": the stepwise run differs from the engine run:\n" + viaImport.endBody + "\n"
                        + engineImport.body);
            }
        }
        if (record && !shift) { // shift is not in GROUPS: optionCoverage stays as it was
            SporeLayoutVectorsHash.countCoverage(group, alg, original);
        }
        String head = "{\"algorithm\": " + SporeLayoutVectorsScenarios.q(alg) + ", \"jitterNodes\": " + viaImport.jitterNodes + ", ";
        return switch (group) {
            case FULL -> List.of(row(FULL + "/" + base, FULL, input, head + "\"tieOrder\": " + viaImport.tieOrder() + ", "
                    + engineImport.body + "}", alg, viaImport));
            case STOPS, SHIFT -> List.of(row(group + "/" + base, group, input, head + "\"tieOrder\": " + viaImport.tieOrder()
                    + ", \"stops\": " + SporeLayoutVectorsHash.list(viaImport.stops) + "}", alg, viaImport));
            case THROWS -> List.of(row(THROWS + "/" + base, THROWS, input, head + engineImport.body + "}", alg, viaImport));
            default -> minstRows(base, input, head, viaImport);
        };
    }

    static Row row(String id, String group, String input, String expected, String alg, SporeLayoutVectorsSteps.Step st) {
        boolean os = st != null && st.minst.stream().anyMatch(Minst::orderSensitive);
        boolean tf = st != null && st.minst.stream().anyMatch(Minst::treeified);
        return new Row(id, group, rowJson(id, group, input, expected), alg, os, tf);
    }

    static String rowJson(String id, String group, String input, String expected) {
        StringBuilder sb = new StringBuilder("{\"id\": ");
        SporeLayoutVectorsScenarios.str(sb, id);
        sb.append(", \"group\": \"").append(group).append("\", \"input\": ").append(input).append(", \"expected\": ").append(expected)
                .append('}');
        return sb.toString();
    }

    static List<Row> minstRows(String base, String input, String head, SporeLayoutVectorsSteps.Step st) {
        if (st.minst.isEmpty()) {
            throw new SporeLayoutVectors.Bug("minst scenario " + base + " made no NaiveMinST call");
        }
        List<Row> rows = new ArrayList<>();
        for (Minst m : st.minst.subList(0, Math.min(MINST_MAX_CALLS, st.minst.size()))) {
            String id = MINST + "/" + base + "/i" + m.iteration;
            String expected = head + m.json + "}";
            rows.add(new Row(id, MINST, rowJson(id, MINST, input, expected), st.alg, m.orderSensitive, m.treeified));
        }
        return rows;
    }

    static ElkNode load(String json) {
        return ElkGraphJson.forGraph(json).toElk();
    }
}
