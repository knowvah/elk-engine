// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 6 of the recorder tools/vectors/LayeredOrderVectors.java (issue #143):
// the sweep and dump modes and the build.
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
import org.eclipse.elk.alg.layered.options.CrossingMinimizationStrategy;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredOrderVectorsSweep extends LayeredOrderVectorsArmSearch {

    // ------------------------------------------------------------------------------------------------------------
    // Sweep and dump modes (mission 7c, T10, B6): the breadth of the Java tests over every ptolemy model, hashed. The
    // recording path above and below is untouched; main branches here only when the first argument starts with "--".
    //   LayeredOrderVectors.java --sweep <modelsDir> <outDir>            writes <outDir>/results.jsonl
    //   LayeredOrderVectors.java --dump <case id> <modelsDir> <outDir>   writes the full row of one case
    // Every realworld/ptolemy/**.json under <modelsDir>, every level (an ElkNode with children, the root as null;
    // levels whose flat import has no edge are skipped and counted, as the recorder's levels() does), every
    // CrossingMinimizationStrategy (LAYER_SWEEP, MEDIAN_LAYER_SWEEP, INTERACTIVE, NONE; stop P3, default greedy switch,
    // thoroughness and cycle breaker) is one pipeline row built by runPipeline (the recording path, untouched): the
    // same options (incl. SEPARATE_CONNECTED_COMPONENTS=false), the same normalisation and expected shape. One line
    // per case, ids "<model>/<root|target>/P3/<STRATEGY>":
    //   {"id":..,"model":..,"target":<id|null>,"prefix":[...],"options":{...},"sha256":"<hex>"}
    //   sha256 = SHA-256 (UTF-8) of canonical(orderCanonical(expected)): "edges" and "changed" sorted by "path"
    //   (layers/layerless/hidden keep their order, "ports" is a map: its keys are sorted); every C4 value rewritten
    //   (recursively): {t:int|double} -> {t:"number", v:<16 hex digits of Double.doubleToLongBits as a double>}, {t:enum} -> c cut
    //   to the segment after the last '.' or '$', {t:set} -> likewise (an empty set: c null); then JSON with object
    //   keys sorted recursively, no whitespace, strings as JSON.stringify writes them. The TS twin is
    //   test/helpers/layered-order-sweep.ts (the 7b canonical form plus ports).
    //   {"id":..,"status":"refused","processor":"<member>"}   B4/C2 refusal (the first refused processor of the plan)
    //   {"id":..,"status":"throws","model","target","prefix":<planned prefix|null>,"options","class":"<simple name>",
    //    "message":".."}                                       the oracle throws
    //   {"id":..,"status":"timeout"}                           no result within CASE_TIMEOUT_SECONDS
    // Cases run one after another (runPipeline uses static state). INTERACTIVE cases run on the model as it is on
    // disk (the 7b convention): the recorder's seeded coordinate configurator belongs to the committed rows.
    static final class OrderSweep {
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

        /** The recorder's level rule: null (root), then every ElkNode with children and a unique id, in pre-order. */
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
                for (CrossingMinimizationStrategy cm : CrossingMinimizationStrategy.values()) {
                    out.add(new Case(model + "/" + levelName(t) + "/P3/" + cm.name(), model, t,
                            opts("CROSSING_MINIMIZATION_STRATEGY", strategyOf(cm))));
                }
            }
            return out;
        }

        /** Runs the case's pipeline row on a thread with a big stack; null when the timeout fires. */
        static Result run(Case c, String text) throws Throwable {
            Spec s = new Spec(c.id, "models", null, () -> load(text), c.target, c.options, "P3", null);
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
                m.put("sha256", sha256Hex(canonical(orderCanonical(r.expected()))));
            } catch (LayeredOrderVectors.Refusal r) {
                m.put("status", "refused");
                m.put("processor", r.member);
                if (!REFUSAL_CATEGORIES.contains(r.member)) {
                    System.err.println("refusal OUTSIDE C2: " + c.id + " " + r.member);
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

        /** The processors getLayoutTestConfiguration lists up to the P3 stop (null when even that throws). */
        static List<Object> planPrefix(Case c, String text) {
            try {
                ElkNode target = importTarget(load(text), c.target);
                c.options.forEach((id, c4) -> setProperty(target, id, c4));
                LGraph g = new ElkGraphTransformer().importGraph(target);
                ElkLayered layered = new ElkLayered();
                var plan = layered.getLayoutTestConfiguration(layered.prepareLayoutTest(g));
                String stop = stopName("P3", g);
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

        /** The canonical form documented above. */
        @SuppressWarnings("unchecked")
        static Object orderCanonical(Map<String, Object> expected) {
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
                throw new LayeredOrderVectors.Bug("uncanonical value of class " + v.getClass().getName());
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
                        throw new LayeredOrderVectors.Bug("case " + id + " times out");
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
            throw new LayeredOrderVectors.Bug("no sweep case has the id " + id);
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
    // Main

    /** Diagnosis aid: only rows whose id contains this text are built (no coverage check, no ref written under the name). */
    static final String FILTER = System.getenv("ORDER_FILTER");
    /** Diagnosis aid: one stdout marker line per row, for class-load attribution (-Xlog:class+load:stdout). */
    static final boolean MARKERS = System.getenv("ORDER_MARKERS") != null;
    /** Diagnosis aid: refusals are printed (and the rows skipped) instead of stopping the recording; nothing is written. */
    static final boolean DISCOVER = System.getenv("ORDER_DISCOVER") != null;

    static String buildAll() {
        RAN.clear();
        REFUSED_ROWS.clear();
        NOT_IN_PLAN.clear();
        buildProcessorNames();
        List<Spec> specs = new ArrayList<>();
        modelSpecs(specs);
        scenarioSpecs(specs);
        armSearchScenarios();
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
            } catch (LayeredOrderVectors.Refusal r) {
                String[] parts = s.id().split("/");
                String key = parts[1] + "/" + parts[2] + "/" + r.member;
                if (DISCOVER) {
                    System.err.println("DISCOVER refusal " + key + (REFUSAL_CATEGORIES.contains(r.member) ? "" : "  OUTSIDE C2"));
                } else if (!s.group().equals("models") || !ACCEPTED_REFUSALS.contains(key)
                        || !REFUSAL_CATEGORIES.contains(r.member)) {
                    throw r;
                }
                REFUSED_ROWS.merge(key, 1, Integer::sum);
                continue;
            } catch (LayeredOrderVectors.NotInPlan e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                String[] parts = s.id().split("/");
                NOT_IN_PLAN.merge(parts[3], 1, Integer::sum);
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
        out.append(",\n  \"oracle\": \"").append(LayeredOrderVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        out.append("  ]\n}\n");
        System.err.println("rows " + rows.size() + " " + counts);
        return out.toString();
    }

    static void checkCoverage() {
        List<String> missing = new ArrayList<>();
        for (CrossingMinimizationStrategy s : CrossingMinimizationStrategy.values()) {
            if (!RAN.contains(P3 + "/" + s.name())) {
                missing.add(P3 + "/" + s.name());
            }
        }
        for (String m : SEVEN_C) {
            if (!RAN.contains(m)) {
                missing.add(m);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row runs " + missing);
        }
    }
}
