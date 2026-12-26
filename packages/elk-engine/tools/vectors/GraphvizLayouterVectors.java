// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: tools/vectors/dot-export-scenarios tools/vectors/graphviz-layouter-output tools/vectors/graphviz-fake-dot.mjs tools/oracle/graphviz/read-request.mjs
// Generates frozen JVM reference vectors (AD-13, mission graphviz-layouter D6 items 2-4, D8) for
// org.eclipse.elk.alg.graphviz.layouter at the pinned ELK commit: the real RecursiveGraphLayoutEngine and the real
// GraphvizLayoutProvider (LayoutDotExporter, GraphvizTool and its GraphvizStream), with GraphvizMetaDataProvider
// registered, so the per-algorithm defaults of Graphviz.melk apply. This program only CALLS ELK, EMF and Xtext and
// records results; it embeds no ELK implementation. The Graphviz process is tools/vectors/graphviz-fake-dot.mjs, which
// tools/vectors/graphviz-layouter-vectors.sh puts first on the JVM's PATH (GraphvizTool scans PATH in a static
// initializer); it records each call's arguments and request and answers in the mode this program wrote for the call.
// Run: tools/vectors/graphviz-layouter-vectors.sh <outDir>  (jp_run java -cp ... GraphvizLayouterVectors.java <outDir>
//   <tools/vectors dir>); environment GRAPHVIZ_FAKE_DIR (the fake's control directory, set by the script) and, for the
//   one-time fixture run of tools/vectors/graphviz-layouter-fixtures.sh only, GRAPHVIZ_LAYOUTER_CAPTURE=1 with
//   GRAPHVIZ_LAYOUTER_CAPTURE_DIR, the directory the captured answers go to (default graphviz-layouter-output).
// A MULTI-FILE program (tools/vectors/java-program.sh): this entry file plus tools/vectors/GraphvizLayouterVectors/
//   (GraphvizLayouterVectorsDumps <- GraphvizLayouterVectorsRows <- GraphvizLayouterVectors, one superclass chain, so a
//   helper's members are named without a qualifier), split only for the 500-line file limit.
// The ref carries an `oracle` stamp: the pinned ELK commit, read with elkCommit() from the -Delk.commit property that
// the script passes (issue #173). The script also refuses to run unless the oracle was built from tools/oracle/ELK_COMMIT.
// Registry: LayoutMetaDataService.getInstance(new ClassLoader(null) { }) (CoreOptions only), then
//   registerLayoutMetaDataProviders(new GraphvizMetaDataProvider()) ("registry": "core+graphviz").
// Inputs: dot-export-scenarios/<scenario>.elkt, loaded as tools/oracle/harness/ElkModelReader.readElkt does (a fresh
//   load per row); graphviz-layouter-output/<scenario>.<profile>.dot (or .stderr), the real Graphviz answer to the
//   request of call 1 of row layout/<scenario>/<profile>, and <scenario>.<profile>.call<n>.dot (or .stderr) for call n
//   (see its README); graphviz-layouter-output/hand-written/* for the error rows.
// Rows (GraphvizLayouterVectorsRows): family layout = the layouter-* profiles of DotExportVectorsProfiles over their
//   scenarios, set as layout options; family provider = a GraphvizLayoutProvider called directly (layouter-invalid and
//   layouter-invalid-opts, an uninitialized provider, initialize("BOGUS"), and the early return on the empty graph);
//   family error = flat-basic/layouter-dot with the fake in the stderr, empty, garbage and no-graph modes.
// FILE: 2-space top level, one compact JSON row per line, trailing newline:
//   { jdk, oracle, arch, registry: "core+graphviz", xtextVersion, rowCounts: { layout, provider, error }, rows: [row...] }
// ROW { id: "<family>/<scenario>/<profile or name>", family, scenario, profile, algorithm, initialize, options,
//       edgeOptions, calls, initializeResult, result }
//   algorithm   = the org.eclipse.elk.algorithm id set on the root and on every node with children (layout and error
//                 rows; ELK does not inherit it, and a compound node without it resolves to org.eclipse.elk.layered,
//                 which the registry lacks), else null;
//   initialize  = the provider rows' initialize parameter ("INVALID", "BOGUS", "DOT"), null when not called (and on
//                 the layout and error rows, where the engine's provider factory calls it);
//   options     = [{ id, value }] set on the root, edgeOptions = [{ id, value }] set on every edge (recursively, in
//                 containment order), both after the load and before the layout; value = String.valueOf;
//   calls       = one entry per start of the fake, in order: { argv, request, fixture }; argv = the arguments after the
//                 program name (["-q", "-y", "-K<command>"]); request = the bytes (UTF-8) the fake read before it
//                 answered: up to the first '\n' after the depth-0 '}', i.e. the GraphvizDot serialization, which
//                 ends in '}\n'; the one '\n' GraphvizLayoutProvider.java:205 writes after it is not read (the JVM
//                 never closes stdin, so the fake cannot wait for it); fixture = { mode, file } the fake answered
//                 with: mode replay | stderr | empty | garbage, file relative to tools/vectors (null for empty);
//   initializeResult = null, or { exception, message } when initialize threw (provider rows; null elsewhere);
//   result      = G, the root after the layout, or { exception, message } when layout threw.
//   exception = the binary class name; message = getMessage() with any "@<hex>" identity hash replaced by "@<hash>"
//   (a JDK-worded message, such as Enum.valueOf's, is JDK-version text).
// G = test/helpers/elkt-canon.ts canonGraph (GraphvizLayouterVectorsDumps.Canon, the DotExportVectors form): node =
//   { identifier, x, y, width, height, properties, labels, ports, children, edges }, every properties list sorted by
//   id, property text = String.valueOf, every double Double.toString text.
// Self-checks: the arguments, the elk.commit stamp and the row ids (no duplicate) are checked before the first row. A
//   layout or error row whose fake was started a number of times other than its planned modes fails the run (a
//   missing fixture), as does a row that throws an exception class outside RECORDED_EXCEPTIONS (a harness fault, not
//   ELK behaviour); either failure names the row. Graphviz's 20 s watchdog (GraphvizTool.PROCESS_DEF_TIMEOUT) is
//   raised to WATCHDOG_MS, so a loaded machine cannot record a timeout. Capture mode (fixtures script) plans one
//   capture line for each layout row and skips the count check; its ref is discarded.
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.eclipse.elk.alg.graphviz.layouter.GraphvizException;
import org.eclipse.elk.alg.graphviz.layouter.GraphvizLayoutProvider;
import org.eclipse.elk.alg.graphviz.layouter.GraphvizMetaDataProvider;
import org.eclipse.elk.alg.graphviz.layouter.GraphvizTool;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.*;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.properties.IPropertyHolder;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;
import org.eclipse.xtext.resource.XtextResource;

public class GraphvizLayouterVectors extends GraphvizLayouterVectorsRows {
    /** The exception classes a row may record: those the ref pins today. Any other is a harness fault. */
    static final Set<String> RECORDED_EXCEPTIONS = Set.of(GraphvizException.class.getName(),
            IllegalArgumentException.class.getName(), IllegalStateException.class.getName(),
            NullPointerException.class.getName());
    /** The Graphviz watchdog during recording (ms): far above any fake answer, so no row can record a timeout. */
    static final int WATCHDOG_MS = 600_000;

    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #173). */
    private static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("usage: GraphvizLayouterVectors <outDir> <tools/vectors dir>");
        }
        String commit = elkCommit();
        checkUniqueIds();
        GraphvizTool.PROCESS_DEF_TIMEOUT.set(WATCHDOG_MS);
        LayoutMetaDataService.getInstance(new ClassLoader(null) { })
                .registerLayoutMetaDataProviders(new GraphvizMetaDataProvider());
        ElkGraphStandaloneSetup.doSetup();
        String control = System.getenv("GRAPHVIZ_FAKE_DIR");
        if (control == null || control.isEmpty()) {
            throw new IllegalStateException("GRAPHVIZ_FAKE_DIR is not set; run tools/vectors/graphviz-layouter-vectors.sh");
        }
        boolean capture = "1".equals(System.getenv("GRAPHVIZ_LAYOUTER_CAPTURE"));
        String captureDir = System.getenv("GRAPHVIZ_LAYOUTER_CAPTURE_DIR");
        Path vectors = Path.of(args[1]);
        Path captured = captureDir == null || captureDir.isEmpty() ? vectors.resolve(FIXTURES) : Path.of(captureDir);
        Recorder recorder = new Recorder(vectors, Path.of(control), capture, captured);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Row row : ROWS) {
            try {
                rows.add(recorder.record(row));
            } catch (RuntimeException | IOException e) {
                throw new IllegalStateException("row " + row.id() + ": " + e.getMessage(), e);
            }
        }
        write(Path.of(args[0], OUTPUT), rows, commit);
    }

    /** Fails before the first row, not after the last, when two rows share an id. */
    static void checkUniqueIds() {
        Set<String> ids = new HashSet<>();
        for (Row row : ROWS) {
            if (!ids.add(row.id())) {
                throw new IllegalStateException("duplicate row id " + row.id());
            }
        }
    }

    static void write(Path out, List<Map<String, Object>> rows, String commit) throws IOException {
        Map<String, Object> counts = obj(LAYOUT, 0, PROVIDER, 0, ERROR, 0);
        rows.forEach(r -> counts.merge((String) r.get("family"), 1, (a, b) -> (Integer) a + (Integer) b));
        StringBuilder sb = new StringBuilder("{\n");
        sb.append("  \"jdk\": ");
        Json.write(sb, System.getProperty("java.version"));
        sb.append(",\n  \"oracle\": ");
        Json.write(sb, commit);
        sb.append(",\n  \"arch\": ");
        Json.write(sb, System.getProperty("os.arch"));
        sb.append(",\n  \"registry\": \"core+graphviz\",\n  \"xtextVersion\": ");
        Json.write(sb, xtextVersion());
        sb.append(",\n  \"rowCounts\": ");
        Json.write(sb, counts);
        sb.append(",\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            sb.append("    ");
            Json.write(sb, rows.get(i));
            sb.append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        Files.createDirectories(out.getParent());
        Files.writeString(out, sb.append("  ]\n}\n"), StandardCharsets.UTF_8);
    }

    static String xtextVersion() {
        String location = XtextResource.class.getProtectionDomain().getCodeSource().getLocation().toString();
        Matcher m = Pattern.compile("org\\.eclipse\\.xtext/(\\d+\\.\\d+\\.\\d+)").matcher(location);
        if (!m.find()) {
            throw new IllegalStateException("cannot read the Xtext version from " + location);
        }
        return m.group(1);
    }

    /** Builds the rows. */
    static final class Recorder {
        final Path vectors;
        final Path control;
        final boolean capture;
        /** Where capture mode saves the real Graphviz answers. */
        final Path captured;

        Recorder(Path vectors, Path control, boolean capture, Path captured) {
            this.vectors = vectors;
            this.control = control;
            this.capture = capture;
            this.captured = captured;
        }

        /** Mirrors tools/oracle/harness/ElkModelReader.readElkt. */
        ElkNode load(String scenario) {
            Path file = vectors.resolve(SCENARIOS).resolve(scenario + ELKT).toAbsolutePath();
            Resource resource = new ResourceSetImpl().getResource(URI.createFileURI(file.toString()), true);
            if (!resource.getErrors().isEmpty()) {
                throw new IllegalStateException(scenario + ": " + resource.getErrors().get(0).getMessage());
            }
            return (ElkNode) resource.getContents().get(0);
        }

        Map<String, Object> record(Row row) throws IOException {
            Profile p = PROFILES.get(row.profile());
            Map<String, Object> out = obj("id", row.id(), "family", row.family(), "scenario", row.scenario(),
                    "profile", row.profile(), "algorithm", PROVIDER.equals(row.family()) ? null : p.algorithm(),
                    "initialize", row.initialize(), "options", propList(p.graph()), "edgeOptions", propList(p.edges()));
            List<Mode> modes = plan(row);
            ElkNode root = load(row.scenario());
            p.graph().forEach((k, v) -> set(root, k, v));
            for (ElkEdge edge : edgesOf(root, new ArrayList<>())) {
                p.edges().forEach((k, v) -> set(edge, k, v));
            }
            Map<String, Object> results = PROVIDER.equals(row.family()) ? provider(row, root) : engine(p, root);
            out.put("calls", calls(modes));
            out.putAll(results);
            return out;
        }

        /** A GraphvizLayoutProvider called directly: initialize (unless null), then layout. */
        static Map<String, Object> provider(Row row, ElkNode root) {
            GraphvizLayoutProvider provider = new GraphvizLayoutProvider();
            Object initializeResult = null;
            if (row.initialize() != null) {
                try {
                    provider.initialize(row.initialize());
                } catch (RuntimeException e) {
                    initializeResult = recorded(e);
                }
            }
            Object result = layout(root, () -> provider.layout(root, new BasicProgressMonitor()));
            return obj("initializeResult", initializeResult, "result", result);
        }

        /**
         * The engine on the root with the profile's algorithm, set on the root and on every node with children: ELK does
         * not inherit org.eclipse.elk.algorithm, and an unset compound node resolves to the default org.eclipse.elk.layered,
         * which this registry does not hold. A node whose resolved algorithm equals its parent's stays inside an
         * INCLUDE_CHILDREN layout (RecursiveGraphLayoutEngine.layoutRecursively).
         */
        static Map<String, Object> engine(Profile p, ElkNode root) {
            setAlgorithm(root, p.algorithm());
            Object result = layout(root, () -> new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor()));
            return obj("initializeResult", null, "result", result);
        }

        static Object layout(ElkNode root, Runnable run) {
            try {
                run.run();
                return Canon.node(root);
            } catch (RuntimeException e) {
                return recorded(e);
            }
        }

        /** thrown(e) for an exception class the ref may hold; any other is rethrown, failing the run. */
        static Map<String, Object> recorded(RuntimeException e) {
            if (!RECORDED_EXCEPTIONS.contains(e.getClass().getName())) {
                throw e;
            }
            return thrown(e);
        }

        /** Clears the control directory and writes the fake's modes file; returns the planned modes (null: capture). */
        List<Mode> plan(Row row) throws IOException {
            try (Stream<Path> s = Files.list(control)) {
                for (Path f : s.toList()) {
                    Files.delete(f);
                }
            }
            StringBuilder lines = new StringBuilder();
            List<Mode> modes = row.modes();
            if (modes == null && capture) {
                Path base = captured.resolve(fixtureBase(row)).toAbsolutePath();
                lines.append(CAPTURE).append(' ').append(base).append('\n');
            } else {
                modes = modes != null ? modes : discover(row);
                for (Mode m : modes) {
                    lines.append(m.mode());
                    if (m.file() != null) {
                        lines.append(' ').append(vectors.resolve(m.file()).toAbsolutePath());
                    }
                    lines.append('\n');
                }
            }
            Files.writeString(control.resolve("modes"), lines, StandardCharsets.UTF_8);
            return modes;
        }

        static String fixtureBase(Row row) {
            return row.scenario() + "." + row.profile();
        }

        /** The real-Graphviz fixtures of a layout row, call by call: <base>.dot | <base>.stderr, then .call<n>.*. */
        List<Mode> discover(Row row) {
            List<Mode> modes = new ArrayList<>();
            for (int n = 1; ; n++) {
                String name = FIXTURES + "/" + fixtureBase(row) + (n == 1 ? "" : ".call" + n);
                if (Files.exists(vectors.resolve(name + ".dot"))) {
                    modes.add(new Mode(REPLAY, name + ".dot"));
                } else if (Files.exists(vectors.resolve(name + ".stderr"))) {
                    modes.add(new Mode(STDERR, name + ".stderr"));
                } else {
                    return modes;
                }
            }
        }

        /**
         * The fake's calls of this row; none may have faulted, and outside capture mode their count must equal the
         * planned modes'.
         */
        List<Object> calls(List<Mode> modes) throws IOException {
            List<Object> calls = new ArrayList<>();
            for (int n = 1; Files.exists(control.resolve("call-" + n + ".argv")); n++) {
                Path fault = control.resolve("call-" + n + ".fault");
                if (Files.exists(fault)) {
                    throw new IllegalStateException("the fake dot failed on call " + n + ": "
                            + Files.readString(fault, StandardCharsets.UTF_8));
                }
                List<String> argv = Files.readAllLines(control.resolve("call-" + n + ".argv"), StandardCharsets.UTF_8);
                String request = Files.readString(control.resolve("call-" + n + ".request"), StandardCharsets.UTF_8);
                Mode m = modes == null ? new Mode(CAPTURE, null) : n <= modes.size() ? modes.get(n - 1) : null;
                calls.add(obj("argv", argv, "request", request, "fixture",
                        m == null ? null : obj("mode", m.mode(), "file", m.file())));
            }
            if (modes != null && calls.size() != modes.size()) {
                throw new IllegalStateException("the fake dot was started " + calls.size() + " times, " + modes.size()
                        + " modes were planned (a missing fixture? run tools/vectors/graphviz-layouter-fixtures.sh)");
            }
            return calls;
        }

        static List<Object> propList(Map<IProperty<?>, Object> props) {
            List<Object> out = new ArrayList<>();
            props.forEach((k, v) -> out.add(obj("id", k.getId(), "value", String.valueOf(v))));
            return out;
        }

        @SuppressWarnings("unchecked")
        static void set(IPropertyHolder holder, IProperty<?> key, Object value) {
            holder.setProperty((IProperty<Object>) key, value);
        }

        static void setAlgorithm(ElkNode node, String algorithm) {
            node.setProperty(CoreOptions.ALGORITHM, algorithm);
            node.getChildren().stream().filter(c -> !c.getChildren().isEmpty()).forEach(c -> setAlgorithm(c, algorithm));
        }

        static List<ElkEdge> edgesOf(ElkNode node, List<ElkEdge> out) {
            out.addAll(node.getContainedEdges());
            node.getChildren().forEach(c -> edgesOf(c, out));
            return out;
        }
    }
}
