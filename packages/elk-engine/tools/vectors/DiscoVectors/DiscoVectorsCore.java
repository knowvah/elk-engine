// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 4 of the recorder tools/vectors/DiscoVectors.java (issue #143):
// the constants, records and state, setup, the row builders, run and the reflection helpers.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Supplier;
import org.eclipse.elk.alg.common.compaction.options.PolyominoOptions;
import org.eclipse.elk.alg.disco.options.DisCoMetaDataProvider;
import org.eclipse.elk.alg.disco.options.DisCoOptions;
import org.eclipse.elk.alg.force.options.ForceMetaDataProvider;
import org.eclipse.elk.alg.force.options.ForceOptions;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

abstract class DiscoVectorsCore {

    static final String OUTPUT = "disco.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String IDENTIFIER_SEED_PROPERTY = "org.eclipse.elk.graph.util.identifierSeed";
    static final String UNPINNED_ENV = "DISCO_UNPINNED";
    static final String ALGORITHM_ID = DisCoOptions.ALGORITHM_ID;
    static final long SEED = 8201L;
    static final long MAX_BYTES = 16L * 1024 * 1024;
    static final int ROW_TIMEOUT_SECONDS = 60;
    static final int MAX_EXTENSION_ENTRIES = 8;
    static final int STOPS_MAX_COMPONENTS = 10;
    static final String FULL = "full", STOPS = "stops", THROWS = "throws";
    static final String ROOT_ID = "root", GRAPH_ID = "g";
    static final double LABEL_CHAR_WIDTH = 6.5, LABEL_HEIGHT = 13.0;
    static final double[] WIDTHS = {20, 30, 40, 60, 90};
    static final double[] HEIGHTS = {20, 30, 40, 50};
    static final String CORPUS_FILE = "test/corpus/generated/disco-components-small.json";

    static final List<String> NON_FINITE = List.of("-Infinity", "Infinity", "NaN");
    static final String S_SPLIT = "split", S_IMPORT = "import", S_CELL = "cellSizes", S_POLYS = "polys", S_PACK = "pack",
            S_APPLY_DC = "applyToDCGraph", S_APPLY = "applyLayout";
    static final List<String> STEPS = List.of(S_SPLIT, S_IMPORT, S_CELL, S_POLYS, S_PACK, S_APPLY_DC, S_APPLY);
    static final List<String> KINDS = List.of("node", "nodeLabel", "port", "portLabel", "edge", "extEdge", "edgeLabel");

    record Row(String id, String group, String json) { }

    record Factor(String id, Consumer<ElkNode> apply) { }

    /** A scenario shape: make builds the unprepared graph (no algorithm option); layoutId names the layout node (null = root). */
    record Spec(String id, Supplier<ElkNode> make, String layoutId, boolean stops, List<Factor> factors) { }

    /** The outcome of one run: a thrown exception or the serialised expected value, plus the branch flags of a stops run. */
    record Outcome(boolean threw, String json, Map<String, Integer> flags) { }

    static ExecutorService pool;
    static Path REPO;
    static final List<String> NOTES = new ArrayList<>();
    static final Map<String, Integer> STOP_FLAGS = new TreeMap<>();
    static String CURRENT_ROW = "";

    static void setup() throws Exception {
        if (!"1".equals(System.getenv(UNPINNED_ENV))
                && System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/disco-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new PolyominoOptions(), new DisCoMetaDataProvider(), new DisCoOptions(),
                new ForceMetaDataProvider(), new ForceOptions(), new LayeredMetaDataProvider(), new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        System.setProperty(IDENTIFIER_SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "disco-row");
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

    static List<Row> buildRows(boolean record) throws Exception {
        Random rnd = new Random(SEED);
        List<Row> rows = new ArrayList<>();
        for (Spec s : DiscoVectorsScenarios.shapes(rnd)) {
            for (Factor f : s.factors) {
                Supplier<ElkNode> prep = prepare(s, f);
                rows.add(row(FULL + "/" + s.id + "/" + f.id, FULL, prep, s.layoutId, record));
                if (s.stops) {
                    rows.add(row(STOPS + "/" + s.id + "/" + f.id, STOPS, prep, s.layoutId, record));
                }
            }
        }
        for (Spec s : DiscoVectorsScenarios.throwsSpecs()) {
            rows.add(row(THROWS + "/" + s.id, THROWS, prepare(s, s.factors.get(0)), s.layoutId, record));
        }
        return rows;
    }

    static Supplier<ElkNode> prepare(Spec s, Factor f) {
        return () -> {
            ElkNode root = s.make.get();
            root.setProperty(CoreOptions.ALGORITHM, ALGORITHM_ID);
            ElkNode layout = layoutNode(root, s.layoutId);
            layout.setProperty(CoreOptions.ALGORITHM, ALGORITHM_ID);
            f.apply.accept(layout);
            return root;
        };
    }

    static ElkNode layoutNode(ElkNode root, String layoutId) {
        if (layoutId == null || layoutId.equals(ROOT_ID)) {
            return root;
        }
        ElkNode n = find(root, layoutId);
        if (n == null) {
            throw new DiscoVectors.Bug("no layout node " + layoutId);
        }
        return n;
    }

    static ElkNode find(ElkNode n, String id) {
        if (id.equals(n.getIdentifier())) {
            return n;
        }
        for (ElkNode c : n.getChildren()) {
            ElkNode r = find(c, id);
            if (r != null) {
                return r;
            }
        }
        return null;
    }

    /** Builds one row twice from scratch; the second serialisation must equal the first. */
    static Row row(String id, String group, Supplier<ElkNode> prep, String layoutId, boolean record) throws Exception {
        Row a = buildRow(id, group, prep, layoutId, record);
        Row b = buildRow(id, group, prep, layoutId, false);
        if (!a.json.equals(b.json)) {
            throw new DiscoVectors.Bug("row " + id + " is not stable across two builds");
        }
        return a;
    }

    static Row buildRow(String id, String group, Supplier<ElkNode> prep, String layoutId, boolean record) throws Exception {
        if (record && System.getenv("DISCO_TRACE") != null) {
            System.err.println("TRACE ROW " + id);
        }
        String lid = layoutId == null ? ROOT_ID : layoutId;
        CURRENT_ROW = id;
        ElkNode original = prep.get();
        String input = DiscoVectorsScenarios.export(original);
        if (record) {
            DiscoVectorsDump.countCoverage(group, layoutNode(original, layoutId));
        }
        boolean stops = group.equals(STOPS);
        Outcome viaImport = timed(id, () -> run(ElkGraphJson.forGraph(input).toElk(), lid, stops));
        Outcome viaOriginal = timed(id, () -> run(prep.get(), lid, stops));
        if (viaImport.threw != viaOriginal.threw || !viaImport.json.equals(viaOriginal.json)) {
            throw new DiscoVectors.Bug("round trip: row " + id + " differs between the re-imported and the original graph:\n" + viaImport.json
                    + "\n" + viaOriginal.json);
        }
        if (group.equals(THROWS) != viaImport.threw) {
            throw new DiscoVectors.Bug("row " + id + (viaImport.threw ? " threw but is planned " + group + ": " + viaImport.json
                    : " is planned throws but ran"));
        }
        if (viaImport.threw) {
            Outcome viaStops = timed(id, () -> run(ElkGraphJson.forGraph(input).toElk(), lid, true));
            if (!viaStops.threw || !viaStops.json.equals(viaImport.json)) {
                throw new DiscoVectors.Bug("row " + id + ": the stops path does not throw the same exception: " + viaStops.json + " vs "
                        + viaImport.json);
            }
        } else if (record) {
            for (Map.Entry<String, Integer> e : viaImport.flags.entrySet()) {
                STOP_FLAGS.merge(e.getKey(), e.getValue(), Integer::sum);
            }
        }
        StringBuilder sb = new StringBuilder("{\"id\": ");
        DiscoVectorsScenarios.str(sb, id);
        sb.append(", \"group\": \"").append(group).append("\", \"input\": ").append(input).append(", \"expected\": ")
                .append(viaImport.json).append('}');
        return new Row(id, group, sb.toString());
    }

    // ------------------------------------------------------------------------------------------------------------
    // Runs

    static Outcome run(ElkNode root, String layoutId, boolean stops) {
        try {
            if (!stops) {
                new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
                return new Outcome(false, fullJson(root, layoutId), Map.of());
            }
            return DiscoVectorsStops.runStops(root, layoutId);
        } catch (RuntimeException e) {
            Throwable cause = rootCause(e);
            StackTraceElement frame = elkFrame(cause);
            if (e instanceof DiscoVectors.Bug || frame == null) {
                throw e;
            }
            StringBuilder sb = new StringBuilder("{\"layoutNode\": " + DiscoVectorsScenarios.q(layoutId) + ", \"throws\": {\"class\": ");
            DiscoVectorsScenarios.str(sb, cause.getClass().getName());
            sb.append(", \"message\": ");
            DiscoVectorsScenarios.str(sb, cause.getMessage());
            sb.append(", \"frame\": ");
            DiscoVectorsScenarios.str(sb, frame.getFileName() + ":" + frame.getLineNumber());
            sb.append("}}");
            return new Outcome(true, sb.toString(), Map.of());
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
            if (f.getClassName().startsWith("DiscoVectors")) {
                return null;
            }
            if (f.getClassName().startsWith("org.eclipse.elk.")) {
                return f;
            }
        }
        return null;
    }

    static String fullJson(ElkNode root, String layoutId) {
        return "{\"layoutNode\": " + DiscoVectorsScenarios.q(layoutId) + ", " + DiscoVectorsDump.dumpBody(root) + "}";
    }

    // ------------------------------------------------------------------------------------------------------------
    // Reflection helpers (the recorder is test code; DisCoPolyominoCompactor, ElkGraphTransformer and the components processor keep
    // their state private)

    @SuppressWarnings("unchecked")
    static <T> T getField(Object target, Class<?> owner, String name) {
        try {
            var f = owner.getDeclaredField(name);
            f.setAccessible(true);
            return (T) f.get(target);
        } catch (ReflectiveOperationException e) {
            throw new DiscoVectors.Bug("reflection " + owner.getSimpleName() + "." + name + ": " + e);
        }
    }

    static void setField(Object target, Class<?> owner, String name, Object value) {
        try {
            var f = owner.getDeclaredField(name);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new DiscoVectors.Bug("reflection " + owner.getSimpleName() + "." + name + ": " + e);
        }
    }

    @SuppressWarnings("unchecked")
    static <T> T call(Object target, String name, Object... args) {
        for (Method m : target.getClass().getDeclaredMethods()) {
            if (m.getName().equals(name) && m.getParameterCount() == args.length) {
                m.setAccessible(true);
                try {
                    return (T) m.invoke(target, args);
                } catch (InvocationTargetException e) {
                    if (e.getCause() instanceof RuntimeException re) {
                        throw re;
                    }
                    if (e.getCause() instanceof Error er) {
                        throw er;
                    }
                    throw new DiscoVectors.Bug("reflection call " + name + ": " + e.getCause());
                } catch (IllegalAccessException e) {
                    throw new DiscoVectors.Bug("reflection call " + name + ": " + e);
                }
            }
        }
        throw new DiscoVectors.Bug("no method " + name);
    }
}
