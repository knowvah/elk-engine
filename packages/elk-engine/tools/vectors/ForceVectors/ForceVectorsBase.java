// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 4 of the recorder tools/vectors/ForceVectors.java (issue #143):
// the constants, the records, the row writer and the row builders.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.eclipse.elk.alg.force.options.ForceMetaDataProvider;
import org.eclipse.elk.alg.force.options.StressMetaDataProvider;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

abstract class ForceVectorsBase {

    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String IDENTIFIER_SEED_PROPERTY = "org.eclipse.elk.graph.util.identifierSeed";
    static final String FORCE_ID = "org.eclipse.elk.force", STRESS_ID = "org.eclipse.elk.stress";
    static final long SEED = 8201L, LOG_SEED = 8202L;
    static final long MAX_BYTES = 16L * 1024 * 1024;
    static final int ROW_TIMEOUT_SECONDS = 120;
    static final int STRESS_STOPS_MAX_NODES = 12, STRESS_MAX_NODES = 30;
    static final int LOG_HALF = 10_000;
    static final String NAN_HEX = "7ff8000000000000";
    static final String FULL = "full", STOPS = "stops", THROWS = "throws", LOG = "log";
    static final double LABEL_CHAR_WIDTH = 6.5, LABEL_HEIGHT = 13.0;
    static final double[] WIDTHS = {20, 30, 40, 60, 90};
    static final double[] HEIGHTS = {20, 30, 40, 50};
    static final String CORPUS_FILE = "test/corpus/generated/force-graph-small.json";

    static final List<String> NON_FINITE = List.of("-Infinity", "Infinity", "NaN");

    enum Kind {
        FORCE("force.json", FORCE_ID, List.of(FULL, STOPS, THROWS, LOG)),
        STRESS("stress.json", STRESS_ID, List.of(FULL, STOPS, THROWS));

        final String file, algorithm;
        final List<String> groups;

        Kind(String file, String algorithm, List<String> groups) {
            this.file = file;
            this.algorithm = algorithm;
            this.groups = groups;
        }
    }

    record Row(String id, String group, String json) { }

    record Factor(String id, Predicate<ElkNode> applies, Consumer<ElkNode> apply) { }

    /** A scenario shape: make builds the unprepared graph (no label sizes, algorithm set by prepare). */
    record Shape(String id, Supplier<ElkNode> make, int nodes, int stopsLevel) { }

    /** The outcome of one run: a thrown exception or the serialised expected value; last = the ELK dump after the run. */
    record Outcome(boolean threw, String json, String last, Set<String> tags) { }

    static ExecutorService pool;
    static Path REPO;
    static final Map<String, Map<String, int[]>> COVERAGE = new TreeMap<>();
    static final Map<String, int[]> STOP_COVERAGE = new TreeMap<>();
    static final Map<String, Integer> BRANCHES = new TreeMap<>();
    static final List<String> NOTES = new ArrayList<>();

    static void write(Kind kind, List<Row> rows, Path out) throws Exception {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String g : kind.groups) {
            counts.put(g, (int) rows.stream().filter(r -> r.group.equals(g)).count());
        }
        StringBuilder sb = new StringBuilder("{\n  \"jdk\": ");
        ForceVectorsShapes.str(sb, System.getProperty("java.version"));
        sb.append(",\n  \"oracle\": \"").append(ForceVectors.elkCommit()).append("\",\n  \"seed\": ").append(SEED);
        sb.append(",\n  \"logSeed\": ").append(LOG_SEED).append(",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            sb.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        sb.append("},\n  \"optionCoverage\": ").append(ForceVectorsDump.coverageJson()).append(",\n  \"stopCoverage\": ").append(ForceVectorsDump.stopCoverageJson())
                .append(",\n  \"branchCoverage\": ").append(ForceVectorsDump.branchJson()).append(",\n  \"rows\": [\n");
        Set<String> ids = new HashSet<>();
        for (int i = 0; i < rows.size(); i++) {
            if (!ids.add(rows.get(i).id)) {
                throw new ForceVectors.Bug("duplicate row id " + rows.get(i).id);
            }
            sb.append("    ").append(rows.get(i).json).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        sb.append("  ]\n}\n");
        byte[] bytes = sb.toString().getBytes(StandardCharsets.UTF_8);
        if (bytes.length >= MAX_BYTES) {
            throw new ForceVectors.Bug(kind.file + " " + bytes.length + " bytes reaches the 16 MiB cap");
        }
        ForceVectorsShapes.strictParse(sb.toString());
        Files.write(out.resolve(kind.file), bytes);
        System.err.println(kind.file + ": rows " + rows.size() + " " + counts + " bytes " + bytes.length);
        System.err.println("optionCoverage " + ForceVectorsDump.coverageJson());
        System.err.println("stopCoverage " + ForceVectorsDump.stopCoverageJson());
        System.err.println("branchCoverage " + ForceVectorsDump.branchJson());
        for (String note : NOTES) {
            System.err.println(note);
        }
    }

    static void setup() throws Exception {
        if (System.identityHashCode(new Object()) != System.identityHashCode(new Object())) {
            throw new IllegalStateException("run with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 "
                    + "(tools/vectors/force-vectors.sh does)");
        }
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new ForceMetaDataProvider(), new StressMetaDataProvider());
        System.setProperty(SEED_PROPERTY, "1");
        System.setProperty(IDENTIFIER_SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        pool = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "force-row");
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

    static List<Row> buildRows(Kind kind, boolean record) throws Exception {
        Random rnd = new Random(SEED);
        List<Shape> shapes = ForceVectorsShapes.shapes(rnd);
        List<Factor> factors = kind == Kind.FORCE ? ForceVectorsDump.forceFactors() : ForceVectorsDump.stressFactors();
        List<Row> rows = new ArrayList<>();
        for (Shape s : shapes) {
            if (kind == Kind.STRESS && s.nodes > STRESS_MAX_NODES) {
                continue;
            }
            int stopsLevel = kind == Kind.STRESS && s.nodes > STRESS_STOPS_MAX_NODES ? 0 : s.stopsLevel;
            boolean first = true;
            for (Factor f : factors) {
                if (!first && !f.applies.test(s.make.get())) {
                    continue;
                }
                Supplier<ElkNode> prep = prepare(kind, s.make, f);
                rows.add(row(kind, FULL + "/" + s.id + "/" + f.id, FULL, prep, record));
                if (stopsLevel == 2 || (stopsLevel == 1 && first)) {
                    rows.add(row(kind, STOPS + "/" + s.id + "/" + f.id, STOPS, prep, record));
                }
                first = false;
            }
        }
        for (Object[] t : ForceVectorsShapes.throwsScenarios(kind)) {
            @SuppressWarnings("unchecked")
            Supplier<ElkNode> make = (Supplier<ElkNode>) t[1];
            rows.add(row(kind, THROWS + "/" + t[0], THROWS, prepare(kind, make, factors.get(0)), record));
        }
        return rows;
    }

    static Supplier<ElkNode> prepare(Kind kind, Supplier<ElkNode> make, Factor f) {
        return () -> {
            ElkNode g = make.get();
            for (ElkNode p : ForceVectorsDump.parents(g)) {
                p.setProperty(CoreOptions.ALGORITHM, kind.algorithm);
            }
            f.apply.accept(g);
            ForceVectorsDump.sizeLabels(g);
            return g;
        };
    }

    /** Builds one row twice from scratch; the second serialisation must equal the first. */
    static Row row(Kind kind, String id, String group, Supplier<ElkNode> prep, boolean record) throws Exception {
        Row a = buildRow(kind, id, group, prep, record);
        Row b = buildRow(kind, id, group, prep, false);
        if (!a.json.equals(b.json)) {
            throw new ForceVectors.Bug("row " + id + " is not stable across two builds");
        }
        return a;
    }

    static Row buildRow(Kind kind, String id, String group, Supplier<ElkNode> prep, boolean record) throws Exception {
        try {
            return buildRowChecked(kind, id, group, prep, record);
        } catch (ForceVectors.Bug b) {
            throw new ForceVectors.Bug("row " + id + ": " + b.getMessage());
        }
    }

    static Row buildRowChecked(Kind kind, String id, String group, Supplier<ElkNode> prep, boolean record) throws Exception {
        if (record && System.getenv("FORCE_TRACE") != null) {
            System.err.println("TRACE ROW " + kind + " " + id);
        }
        ElkNode original = prep.get();
        String input = ForceVectorsShapes.export(original);
        boolean stops = group.equals(STOPS);
        Outcome viaImport = timed(id, () -> ForceVectorsRun.run(kind, ElkGraphJson.forGraph(input).toElk(), stops));
        Outcome viaOriginal = timed(id, () -> ForceVectorsRun.run(kind, prep.get(), stops));
        if (viaImport.threw != viaOriginal.threw || !viaImport.json.equals(viaOriginal.json)) {
            throw new ForceVectors.Bug("round trip: row " + id + " differs between the re-imported and the original graph:\n" + viaImport.json
                    + "\n" + viaOriginal.json);
        }
        if (group.equals(THROWS) != viaImport.threw) {
            throw new ForceVectors.Bug("row " + id + (viaImport.threw ? " threw but is planned " + group : " is planned throws but ran: "
                    + viaImport.json));
        }
        Set<String> tags = viaImport.tags;
        if (viaImport.threw) {
            Outcome viaStops = timed(id, () -> ForceVectorsRun.run(kind, ElkGraphJson.forGraph(input).toElk(), true));
            if (!viaStops.threw || !viaStops.json.equals(viaImport.json)) {
                throw new ForceVectors.Bug("row " + id + ": the stops path does not throw the same exception: " + viaStops.json);
            }
        } else if (!stops && isFlat(original)) {
            // the reflective drive must end bit-identical to the engine run (checked inside run), for every full row too
            Outcome drive = timed(id, () -> ForceVectorsRun.run(kind, ElkGraphJson.forGraph(input).toElk(), true));
            if (!drive.last.equals(viaImport.json)) {
                throw new ForceVectors.Bug("row " + id + ": the reflective drive differs from the engine run");
            }
            tags = drive.tags;
        } else if (stops && !viaImport.last.equals(runFullDump(kind, input))) {
            throw new ForceVectors.Bug("row " + id + ": the reflective drive differs from the engine run");
        }
        if (record) {
            ForceVectorsDump.countCoverage(kind, group, original);
            for (String t : tags) {
                BRANCHES.merge(group + ":" + t, 1, Integer::sum);
            }
            if (stops) {
                ForceVectorsDump.countStops(viaImport.json);
            }
        }
        StringBuilder sb = new StringBuilder("{\"id\": ");
        ForceVectorsShapes.str(sb, id);
        sb.append(", \"group\": \"").append(group).append("\", \"input\": ").append(input).append(", \"expected\": ")
                .append(viaImport.json).append('}');
        return new Row(id, group, sb.toString());
    }

    static String runFullDump(Kind kind, String input) throws Exception {
        return timed("engine", () -> ForceVectorsRun.run(kind, ElkGraphJson.forGraph(input).toElk(), false).json);
    }

    static boolean isFlat(ElkNode g) {
        return g.getChildren().stream().allMatch(c -> c.getChildren().isEmpty());
    }
}
