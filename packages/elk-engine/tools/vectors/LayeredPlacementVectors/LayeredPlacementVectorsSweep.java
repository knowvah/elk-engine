// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 6 of the recorder tools/vectors/LayeredPlacementVectors.java (issue #143):
// the sweep and dump modes, the build and the coverage check.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import org.eclipse.elk.alg.layered.ElkLayered;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.NodePlacementStrategy;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPlacementVectorsSweep extends LayeredPlacementVectorsScenarios {

    // ------------------------------------------------------------------------------------------------------------
    // Sweep and dump modes (mission 7d, T10, N10, B6): the breadth of the Java tests over every ptolemy model, hashed.
    // The recording path is untouched; main branches here only when the first argument starts with "--". The canonical
    // form, the line format and the diagnosis flow are 7c's (OrderSweep in tools/vectors/LayeredOrderVectors.java,
    // copied here: single-file launchers share no code), extended with N3's geometry.
    //   LayeredPlacementVectors.java --sweep <modelsDir> <outDir>            writes <outDir>/results.jsonl
    //   LayeredPlacementVectors.java --dump <case id> <modelsDir> <outDir>   writes the full row of one case
    // Every realworld/ptolemy/**.json under <modelsDir>, every level levels() would record (an ElkNode with children,
    // the root as null; levels whose flat import has no edge are skipped and counted), every NodePlacementStrategy
    // (SIMPLE, INTERACTIVE, LINEAR_SEGMENTS, BRANDES_KOEPF, NETWORK_SIMPLEX; stop P4, default options of the stop,
    // SEPARATE_CONNECTED_COMPONENTS=false) is one pipeline row built by runPipeline (the recording path, untouched).
    // One line per case, ids "<model>/<root|target>/P4/<STRATEGY>":
    //   {"id":..,"model":..,"target":<id|null>,"prefix":[...],"options":{...},"sha256":"<hex>"[,"geometryExtras":true]}
    //   sha256 = SHA-256 (UTF-8) of canonical(placementCanonical(expected)): "edges" and "changed" sorted by "path"
    //   (layers/layerless/hidden keep their order; "ports" and "geometry" are maps: their keys are sorted); every C4
    //   value rewritten (recursively): {t:int|double} -> {t:"number", v:<16 hex digits of Double.doubleToLongBits as a double>},
    //   {t:enum} -> c cut to the segment after the last '.' or '$', {t:set} -> likewise (an empty set: c null); the
    //   geometry's hex doubles are already canonical; then JSON with object keys sorted recursively, no whitespace,
    //   strings as JSON.stringify writes them. The TS twin is test/helpers/layered-placement-sweep.ts.
    //   geometryExtras is true on a case whose expected.geometry carries ports and labels (N3: a flexible node in the
    //   import; a P4 stop otherwise omits them): the TS side hashes ports and labels only then.
    //   {"id":..,"status":"refused","processor":"<member>"}   N1 refusal (the first refused processor of the plan)
    //   {"id":..,"status":"throws","model","target","prefix":<planned prefix|null>,"options","class":"<simple name>",
    //    "message":".."}                                       the oracle throws
    //   {"id":..,"status":"timeout"}                           no result within CASE_TIMEOUT_SECONDS
    // Cases run one after another (runPipeline uses static state). INTERACTIVE cases run on the model as it is on
    // disk (the 7b convention): the recorder's seeded coordinate configurator belongs to the committed rows.
    static final class PlacementSweep {
        static final long CASE_TIMEOUT_SECONDS = 20;
        static final long CASE_STACK_BYTES = 64L * 1024 * 1024;
        static final String PTOLEMY_DIR = "realworld/ptolemy";
        static final String JSON_EXTENSION = ".json";

        record Case(String id, String model, String target, TreeMap<String, Object> options) { }

        static ElkNode load(String text) {
            return ElkGraphJson.forGraph(text).toElk();
        }

        static List<String> modelIds(Path modelsDir) throws IOException {
            try (var files = Files.walk(modelsDir.resolve(PTOLEMY_DIR))) {
                return files.filter(p -> p.toString().endsWith(JSON_EXTENSION))
                        .map(p -> modelsDir.relativize(p).toString().replace('\\', '/'))
                        .map(s -> s.substring(0, s.length() - JSON_EXTENSION.length())).sorted().toList();
            }
        }

        /** The recorder's level rule (levels()): null (root), then every ElkNode with children and a unique id. */
        static List<String> targets(String text, String model) {
            List<String> targets = new ArrayList<>();
            targets.add(null);
            for (TreeIterator<EObject> it = load(text).eAllContents(); it.hasNext();) {
                if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                    if (n.getIdentifier() == null || targets.contains(n.getIdentifier())) {
                        System.err.println("skipped level of " + model + ": node id " + n.getIdentifier()
                                + " is missing or not unique");
                    } else {
                        targets.add(n.getIdentifier());
                    }
                }
            }
            return targets;
        }

        static List<Case> cases(String model, String text) {
            List<Case> out = new ArrayList<>();
            for (String t : targets(text, model)) {
                Base b = new Base(new ElkGraphTransformer().importGraph(importTarget(load(text), t)));
                if (b.edges.isEmpty()) {
                    System.err.println("skipped level " + model + " " + levelName(t) + " (no edges)");
                    continue;
                }
                for (NodePlacementStrategy s : NodePlacementStrategy.values()) {
                    out.add(new Case(model + "/" + levelName(t) + "/" + P4S + "/" + s.name(), model, t, placement(s)));
                }
            }
            return out;
        }

        /** Runs the case's pipeline row on a thread with a big stack; null when the timeout fires. */
        static Result run(Case c, String text) throws Throwable {
            Spec s = new Spec(c.id, "models", null, () -> load(text), c.target, c.options, P4S, null);
            java.util.concurrent.FutureTask<Result> task = new java.util.concurrent.FutureTask<>(
                    () -> runPipeline(s, s.prepare().get()));
            Thread t = new Thread(null, task, "case", CASE_STACK_BYTES);
            t.setDaemon(true);
            t.start();
            try {
                return task.get(CASE_TIMEOUT_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
            } catch (java.util.concurrent.TimeoutException e) {
                t.interrupt();
                return null;
            } catch (java.util.concurrent.ExecutionException e) {
                throw e.getCause();
            }
        }

        @SuppressWarnings("unchecked")
        static Map<String, Object> outcome(Case c, String text) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.id);
            try {
                Result r = run(c, text);
                if (r == null) {
                    m.put("status", "timeout");
                    return m;
                }
                m.put("model", c.model);
                m.put("target", c.target);
                m.put("prefix", r.prefix());
                m.put("options", c.options);
                m.put("sha256", sha256Hex(canonical(placementCanonical(r.expected()))));
                if (((Map<String, Object>) r.expected().get("geometry")).containsKey("ports")) {
                    m.put("geometryExtras", true);
                }
            } catch (LayeredPlacementVectors.Refusal r) {
                m.put("status", "refused");
                m.put("processor", r.member);
                if (!REFUSAL_CATEGORIES.contains(r.member)) {
                    System.err.println("refusal OUTSIDE N1: " + c.id + " " + r.member);
                }
            } catch (Throwable e) {
                m.put("status", "throws");
                m.put("model", c.model);
                m.put("target", c.target);
                m.put("prefix", planPrefix(c, text));
                m.put("options", c.options);
                m.put("class", e.getClass().getSimpleName());
                m.put("message", String.valueOf(e.getMessage()));
            }
            return m;
        }

        /** The processors getLayoutTestConfiguration lists up to the P4 stop (null when even that throws). */
        static List<Object> planPrefix(Case c, String text) {
            try {
                ElkNode target = importTarget(load(text), c.target);
                c.options.forEach((id, c4) -> setProperty(target, id, c4));
                LGraph g = new ElkGraphTransformer().importGraph(target);
                ElkLayered layered = new ElkLayered();
                var plan = layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g));
                String stop = stopName(P4S, g);
                List<Object> prefix = new ArrayList<>();
                for (var p : plan) {
                    prefix.add(nameOf(p));
                    if (prefix.get(prefix.size() - 1).equals(stop)) {
                        return prefix;
                    }
                }
                return null;
            } catch (RuntimeException e) {
                return null;
            }
        }

        /** The canonical form documented above (7c's orderCanonical; geometry needs no extra step). */
        @SuppressWarnings("unchecked")
        static Object placementCanonical(Map<String, Object> expected) {
            Map<String, Object> copy = new LinkedHashMap<>(expected);
            for (String key : List.of("edges", "changed")) {
                List<Object> sorted = new ArrayList<>((List<Object>) expected.get(key));
                sorted.sort(Comparator.comparing(e -> (String) ((Map<String, Object>) e).get("path")));
                copy.put(key, sorted);
            }
            return c4Free(copy);
        }

        static String lastSegment(String name) {
            return name.substring(Math.max(name.lastIndexOf('.'), name.lastIndexOf('$')) + 1);
        }

        @SuppressWarnings("unchecked")
        static Object c4Free(Object v) {
            if (v instanceof List<?> l) {
                List<Object> out = new ArrayList<>();
                l.forEach(x -> out.add(c4Free(x)));
                return out;
            }
            if (!(v instanceof Map<?, ?>)) {
                return v;
            }
            Map<String, Object> m = (Map<String, Object>) v;
            Map<String, Object> out = new LinkedHashMap<>();
            Object tag = m.get("t");
            if ("int".equals(tag) || "double".equals(tag)) {
                Object x = m.get("v");
                double d = x instanceof Number n ? n.doubleValue() : parseDoubleArg("value", (String) x);
                out.put("t", "number");
                out.put("v", String.format("%016x", Double.doubleToLongBits(d)));
                return out;
            }
            m.forEach((k, x) -> out.put(k, c4Free(x)));
            if ("enum".equals(tag)) {
                out.put("c", lastSegment((String) m.get("c")));
            } else if ("set".equals(tag)) {
                out.put("c", ((List<?>) m.get("items")).isEmpty() ? null : lastSegment((String) m.get("c")));
            }
            return out;
        }

        static String sha256Hex(String s) {
            try {
                StringBuilder sb = new StringBuilder();
                for (byte b : MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (java.security.NoSuchAlgorithmException e) {
                throw new IllegalStateException(e);
            }
        }

        static String canonical(Object v) {
            StringBuilder sb = new StringBuilder();
            canonical(sb, v);
            return sb.toString();
        }

        static void canonical(StringBuilder sb, Object v) {
            if (v == null) {
                sb.append("null");
            } else if (v instanceof String s) {
                canonicalString(sb, s);
            } else if (v instanceof Boolean || v instanceof Integer) {
                sb.append(v);
            } else if (v instanceof Map<?, ?> m) {
                TreeMap<String, Object> sorted = new TreeMap<>();
                m.forEach((k, x) -> sorted.put((String) k, x));
                sb.append('{');
                int i = 0;
                for (Map.Entry<String, Object> e : sorted.entrySet()) {
                    sb.append(i++ == 0 ? "" : ",");
                    canonicalString(sb, e.getKey());
                    sb.append(':');
                    canonical(sb, e.getValue());
                }
                sb.append('}');
            } else if (v instanceof List<?> l) {
                sb.append('[');
                for (int i = 0; i < l.size(); i++) {
                    sb.append(i == 0 ? "" : ",");
                    canonical(sb, l.get(i));
                }
                sb.append(']');
            } else {
                throw new LayeredPlacementVectors.Bug("uncanonical value of class " + v.getClass().getName());
            }
        }

        /** A JSON string literal as JSON.stringify writes it (well-formed: a lone surrogate becomes \\udxxx). */
        static void canonicalString(StringBuilder sb, String s) {
            sb.append('"');
            for (int i = 0; i < s.length(); i++) {
                char ch = s.charAt(i);
                switch (ch) {
                    case '"' -> sb.append("\\\"");
                    case '\\' -> sb.append("\\\\");
                    case '\b' -> sb.append("\\b");
                    case '\f' -> sb.append("\\f");
                    case '\n' -> sb.append("\\n");
                    case '\r' -> sb.append("\\r");
                    case '\t' -> sb.append("\\t");
                    default -> {
                        if (ch < 0x20) {
                            sb.append(String.format("\\u%04x", (int) ch));
                        } else if (Character.isHighSurrogate(ch) && i + 1 < s.length()
                                && Character.isLowSurrogate(s.charAt(i + 1))) {
                            sb.append(ch).append(s.charAt(++i));
                        } else if (Character.isSurrogate(ch)) {
                            sb.append(String.format("\\u%04x", (int) ch));
                        } else {
                            sb.append(ch);
                        }
                    }
                }
            }
            sb.append('"');
        }

        static void sweep(Path modelsDir, Path outDir) throws IOException {
            Files.createDirectories(outDir);
            Map<String, Integer> counts = new TreeMap<>();
            List<String> models = modelIds(modelsDir);
            long start = System.currentTimeMillis();
            try (var out = Files.newBufferedWriter(outDir.resolve("results.jsonl"), StandardCharsets.UTF_8)) {
                for (int i = 0; i < models.size(); i++) {
                    String model = models.get(i);
                    String text = Files.readString(modelsDir.resolve(model + JSON_EXTENSION), StandardCharsets.UTF_8);
                    for (Case c : cases(model, text)) {
                        Map<String, Object> m = outcome(c, text);
                        counts.merge(String.valueOf(m.getOrDefault("status", "ok")), 1, Integer::sum);
                        out.write(json(m));
                        out.write('\n');
                    }
                    out.flush();
                    System.err.println("model " + (i + 1) + "/" + models.size() + " " + model + " "
                            + (System.currentTimeMillis() - start) / 1000 + " s " + counts);
                }
            }
            System.err.println("sweep done " + counts);
        }

        /** Writes the committed row format of one case: input = the model file inline. */
        static void dump(String id, Path modelsDir, Path outDir) throws Throwable {
            for (String model : modelIds(modelsDir)) {
                if (!id.startsWith(model + "/")) {
                    continue;
                }
                String text = Files.readString(modelsDir.resolve(model + JSON_EXTENSION), StandardCharsets.UTF_8);
                for (Case c : cases(model, text)) {
                    if (!c.id.equals(id)) {
                        continue;
                    }
                    Result r = run(c, text);
                    if (r == null) {
                        throw new LayeredPlacementVectors.Bug("case " + id + " times out");
                    }
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("id", c.id);
                    row.put("group", "models");
                    row.put("input", single("elk", new Raw(text)));
                    row.put("target", c.target);
                    row.put("options", c.options);
                    row.put("steps", null);
                    row.put("prefix", r.prefix());
                    row.put("expected", r.expected());
                    Files.createDirectories(outDir);
                    Path file = outDir.resolve(id.replace('/', '_') + ".json");
                    Files.writeString(file, json(row) + "\n", StandardCharsets.UTF_8);
                    System.err.println("wrote " + file);
                    return;
                }
            }
            throw new LayeredPlacementVectors.Bug("no sweep case has the id " + id);
        }

        static void main(String[] args) throws Throwable {
            buildProcessorNames();
            discoverProperties();
            if (args[0].equals("--sweep") && args.length == 3) {
                sweep(Path.of(args[1]), Path.of(args[2]));
            } else if (args[0].equals("--dump") && args.length == 4) {
                dump(args[1], Path.of(args[2]), Path.of(args[3]));
            } else {
                throw new IllegalArgumentException(
                        "usage: --sweep <modelsDir> <outDir> | --dump <case id> <modelsDir> <outDir>");
            }
            System.exit(0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Build and main

    static final String FILTER = System.getenv("PLACEMENT_FILTER");
    static final boolean MARKERS = System.getenv("PLACEMENT_MARKERS") != null;
    static final boolean DISCOVER = System.getenv("PLACEMENT_DISCOVER") != null;
    static final boolean CROSSCHECK = System.getenv("PLACEMENT_CROSSCHECK") != null;

    static String buildAll() {
        RAN.clear();
        REFUSED_ROWS.clear();
        NOT_IN_PLAN.clear();
        buildProcessorNames();
        List<Spec> specs = new ArrayList<>();
        modelSpecs(specs);
        scenarioSpecs(specs);
        if (CROSSCHECK) {
            crossCheck(specs);
        }
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("models", 0);
        counts.put("scenarios", 0);
        counts.put("sites", 0);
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
            } catch (LayeredPlacementVectors.Refusal r) {
                String[] parts = s.id().split("/");
                String key = parts[1] + "/" + parts[2] + "/" + r.member;
                if (DISCOVER) {
                    System.err.println("DISCOVER refusal " + key + (REFUSAL_CATEGORIES.contains(r.member) ? "" : "  OUTSIDE N1"));
                } else if (!s.group().equals("models") || !ACCEPTED_REFUSALS.contains(key)
                        || !REFUSAL_CATEGORIES.contains(r.member)) {
                    throw r;
                }
                REFUSED_ROWS.merge(key, 1, Integer::sum);
                continue;
            } catch (LayeredPlacementVectors.NotInPlan e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                NOT_IN_PLAN.merge(s.id().split("/")[3], 1, Integer::sum);
                continue;
            } catch (org.eclipse.elk.core.UnsupportedConfigurationException e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                // ELK rejects the configuration itself: a row records no exception.
                System.err.println("skipped row " + s.id().substring("models/".length()) + " (oracle throws "
                        + "UnsupportedConfigurationException: " + e.getMessage() + ")");
                continue;
            }
            counts.merge(s.group(), 1, Integer::sum);
        }
        if (FILTER == null) {
            checkCoverage();
        }
        System.err.println("max BFS_NODE_ORDER sources " + maxBfsSources);
        REFUSED_ROWS.forEach((k, n) -> System.err.println("refused (accepted) " + n + " rows: " + k));
        NOT_IN_PLAN.forEach((k, n) -> System.err.println("stop not in the algorithm (skipped) " + n + " rows: " + k));
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredPlacementVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        out.append("  ]\n}\n");
        if (System.getenv("PLACEMENT_STATS") != null) {
            Map<String, Long> bytes = new TreeMap<>();
            for (Row r : rows) {
                String[] p = r.id().split("/");
                bytes.merge(p.length > 4 ? p[3] + "/" + p[4].replaceAll("-.*", "") : p[0] + "/" + p[1], (long) r.json().length(), Long::sum);
                bytes.merge(p.length > 4 ? "model " + p[1] : "x", (long) r.json().length(), Long::sum);
            }
            bytes.forEach((kind, v) -> System.err.println("STATS " + v + " " + kind));
        }
        System.err.println("rows " + rows.size() + " " + counts);
        return out.toString();
    }

    /** N2 coverage: every NodePlacementStrategy and every 7d processor is run by some step row. */
    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (NodePlacementStrategy s : NodePlacementStrategy.values()) {
            if (!RAN.contains(P4 + "/" + s.name())) {
                missing.add(P4 + "/" + s.name());
            }
        }
        for (String m : SEVEN_D) {
            if (!RAN.contains(m)) {
                missing.add(m);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row runs " + missing);
        }
        System.err.println("skipped levels and stops are listed above; row timeouts: 0 (a timeout stops the recording)");
    }
}
