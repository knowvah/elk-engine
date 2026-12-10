// SPDX-License-Identifier: EPL-2.0
// Helper 7 of 7 of the recorder tools/vectors/LayeredPhaseVectors.java (issue #143):
// the sweep and dump modes, buildAll and checkCoverage.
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
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.CycleBreakingStrategy;
import org.eclipse.elk.alg.layered.options.LayeringStrategy;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPhaseVectorsSweep extends LayeredPhaseVectorsSites {

    // ------------------------------------------------------------------------------------------------------------
    // Sweep and dump modes (mission 7b, T10, B6): the breadth of the Java tests over every ptolemy model, hashed.
    //   LayeredPhaseVectors.java --sweep <modelsDir> <outDir>        writes <outDir>/results.jsonl
    //   LayeredPhaseVectors.java --dump <case id> <modelsDir> <outDir>   writes the full row of one case
    // Every realworld/ptolemy/**/*.json under <modelsDir>, every level (an ElkNode with children, the root as null),
    // every CycleBreakingStrategy (stop P1) and every LayeringStrategy (stop P2, default cycle breaker) is one B1
    // pipeline row built by runPipeline (the recording path above, untouched): the same options (incl.
    // SEPARATE_CONNECTED_COMPONENTS=false), the same normalisation and expected shape, no dump. One line per case:
    //   {"id":"<model>/<root|target>/<P1|P2>/<STRATEGY>","model":"<model>","target":<id|null>,"prefix":[...],
    //    "options":{...},"sha256":"<hex>"}   sha256 = SHA-256 (UTF-8) of phaseCanonical(expected), see below
    //   canonical form of expected: "edges" and "changed" sorted by "path" (layers/layerless/hidden keep their order);
    //   every C4 value rewritten (recursively): {t:int|double} -> {t:"number", v:<16 hex digits of Double.doubleToLongBits of the
    //   value as a double>}, {t:enum} -> c cut to the segment after the last '.' or '$', {t:set} -> likewise (an empty
    //   set has no class: c null); then JSON with object keys sorted recursively, no whitespace, strings escaped as
    //   JSON.stringify does. The TS twin is test/helpers/layered-phase-sweep.ts (the TS number type cannot tell
    //   int from double, nor does it know nested class names).
    //   {"id":...,"status":"refused","processor":"<name>"}       B4 refusal, or BFS_NODE_ORDER_SOURCES (the guard)
    //   {"id":...,"status":"throws","class":"<simple name>","message":"..."}   the oracle throws
    //   {"id":...,"status":"timeout"}                            no result within CASE_TIMEOUT_SECONDS, or STRETCH_WIDTH
    //        over a level with a zero-height NORMAL node (never terminates, StretchWidthLayerer.java:149; recorded
    //        without running it so no spinning thread is left behind: "reason" says so)
    // Cases run one after another (runPipeline uses static state). INTERACTIVE cases run on the model as it is: the
    // recorder's seeded coordinate configurator belongs to the committed rows, not to files read from disk.
    static final class PhaseSweep {
        static final long CASE_TIMEOUT_SECONDS = 20;
        static final long CASE_STACK_BYTES = 64L * 1024 * 1024;
        static final String RESULTS = "results.jsonl";
        static final String PTOLEMY_DIR = "realworld/ptolemy";
        static final String ROOT_TARGET = "root";
        static final String P1 = "P1", P2 = "P2";

        record Case(String id, String model, String target, String stop, String strategy, TreeMap<String, Object> options,
                boolean knownHang) { }

        static List<String> modelIds(Path modelsDir) throws IOException {
            try (var files = Files.walk(modelsDir.resolve(PTOLEMY_DIR))) {
                return files.filter(p -> p.toString().endsWith(".json"))
                        .map(p -> modelsDir.relativize(p).toString().replace('\\', '/'))
                        .map(s -> s.substring(0, s.length() - ".json".length())).sorted().toList();
            }
        }

        static ElkNode load(String text) {
            return ElkGraphJson.forGraph(text).toElk();
        }

        /** Level targets in pre-order: null (root) then every ElkNode with children and a unique id. */
        static List<String> targets(String text, String model) {
            ElkNode root = load(text);
            List<String> targets = new ArrayList<>();
            targets.add(null);
            for (TreeIterator<EObject> it = root.eAllContents(); it.hasNext();) {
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

        /** True when the level's flat import has a NORMAL node of height 0 (the recorder's zeroHeight, :1476). */
        static boolean zeroHeight(String text, String target) {
            try {
                LGraph g = new ElkGraphTransformer().importGraph(importTarget(load(text), target));
                return g.getLayerlessNodes().stream()
                        .anyMatch(n -> n.getType() == LNode.NodeType.NORMAL && n.getSize().y <= 0);
            } catch (RuntimeException e) {
                return false;
            }
        }

        static List<Case> cases(String model, String text) {
            List<Case> out = new ArrayList<>();
            for (String t : targets(text, model)) {
                boolean zero = zeroHeight(text, t);
                for (CycleBreakingStrategy cb : CycleBreakingStrategy.values()) {
                    out.add(newCase(model, t, P1, cb.name(), opts("CYCLE_BREAKING_STRATEGY", E("CycleBreakingStrategy", cb)),
                            false));
                }
                for (LayeringStrategy ls : LayeringStrategy.values()) {
                    out.add(newCase(model, t, P2, ls.name(), opts("LAYERING_STRATEGY", E("LayeringStrategy", ls)),
                            ls == LayeringStrategy.STRETCH_WIDTH && zero));
                }
            }
            return out;
        }

        static Case newCase(String model, String target, String stop, String strategy, TreeMap<String, Object> options,
                boolean knownHang) {
            String id = model + "/" + (target == null ? ROOT_TARGET : target) + "/" + stop + "/" + strategy;
            return new Case(id, model, target, stop, strategy, options, knownHang);
        }

        /** Runs the case's pipeline row on a thread with a big stack; null when the timeout fires. */
        static Result run(Case c, String text) throws Throwable {
            Spec s = new Spec(c.id, "models", null, () -> load(text), c.target, c.options, c.stop, null);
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

        static Map<String, Object> line(Case c) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", c.id);
            return m;
        }

        static Map<String, Object> outcome(Case c, String text) {
            Map<String, Object> m = line(c);
            if (c.knownHang) {
                m.put("status", "timeout");
                m.put("reason", "zero-height NORMAL node: StretchWidthLayerer.java:149 never terminates");
                return m;
            }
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
                m.put("sha256", sha256Hex(canonical(phaseCanonical(r.expected()))));
            } catch (LayeredPhaseVectors.Refusal r) {
                m.put("status", "refused");
                m.put("processor", r.member);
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

        static final String C4_TAG = "t";

        /** The canonical form documented above: sorted "edges"/"changed", C4 values rewritten. */
        @SuppressWarnings("unchecked")
        static Object phaseCanonical(Map<String, Object> expected) {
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

        /** Double.doubleToLongBits as 16 hex digits: raw bits, every NaN the canonical 7ff8000000000000 (issue #72). */
        static String bitsOf(double d) {
            return String.format("%016x", Double.doubleToLongBits(d));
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
            Object tag = m.get(C4_TAG);
            if ("int".equals(tag) || "double".equals(tag)) {
                Object x = m.get("v");
                double d = x instanceof Number n ? n.doubleValue() : parseDoubleArg("value", (String) x);
                out.put(C4_TAG, "number");
                out.put("v", bitsOf(d));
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

        /** The processors getLayoutTestConfiguration lists up to the stop (null when even that throws). */
        static List<Object> planPrefix(Case c, String text) {
            try {
                ElkNode target = importTarget(load(text), c.target);
                c.options.forEach((id, c4) -> setProperty(target, id, c4));
                LGraph g = new ElkGraphTransformer().importGraph(target);
                ElkLayered layered = new ElkLayered();
                ElkLayered.TestExecutionState state = layered.prepareLayoutTest(g);
                Class<?> stop = stopClass(c.stop, g);
                List<Object> prefix = new ArrayList<>();
                for (var p : layered.getLayoutTestConfiguration(state)) {
                    List<String> names = PROCESSOR_NAMES.get(p.getClass());
                    prefix.add(names == null || names.isEmpty() ? p.getClass().getSimpleName() : names.get(0));
                    if (p.getClass() == stop) {
                        return prefix;
                    }
                }
                return null;
            } catch (RuntimeException e) {
                return null;
            }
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
                throw new LayeredPhaseVectors.Bug("uncanonical value of class " + v.getClass().getName());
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
            try (var out = Files.newBufferedWriter(outDir.resolve(RESULTS), StandardCharsets.UTF_8)) {
                for (int i = 0; i < models.size(); i++) {
                    String model = models.get(i);
                    String text = Files.readString(modelsDir.resolve(model + ".json"), StandardCharsets.UTF_8);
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
                String text = Files.readString(modelsDir.resolve(model + ".json"), StandardCharsets.UTF_8);
                for (Case c : cases(model, text)) {
                    if (!c.id.equals(id)) {
                        continue;
                    }
                    Result r = run(c, text);
                    if (r == null) {
                        throw new LayeredPhaseVectors.Bug("case " + id + " times out");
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
            throw new LayeredPhaseVectors.Bug("no sweep case has the id " + id);
        }

        static void main(String[] args) throws Exception {
            try {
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
            } catch (Exception | Error e) {
                throw e;
            } catch (Throwable t) {
                throw new IllegalStateException(t);
            }
            System.exit(0);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Main

    static String buildAll() {
        RAN.clear();
        REFUSED_ROWS.clear();
        buildProcessorNames();
        List<Spec> specs = new ArrayList<>();
        modelSpecs(specs);
        scenarioSpecs(specs);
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
            if (TRACE) {
                System.err.println("row " + s.id());
            }
            try {
                rows.add(buildRow(s));
            } catch (LayeredPhaseVectors.Refusal r) {
                String[] parts = s.id().split("/");
                String key = parts[1] + "/" + parts[2] + "/" + r.member;
                if (!s.group().equals("models") || !ACCEPTED_REFUSALS.contains(key)) {
                    throw r;
                }
                REFUSED_ROWS.merge(key, 1, Integer::sum);
                continue;
            } catch (org.eclipse.elk.core.UnsupportedConfigurationException
                    | org.eclipse.elk.core.UnsupportedGraphException e) {
                if (!s.group().equals("models")) {
                    throw e;
                }
                // ELK rejects the configuration itself (e.g. InteractiveLayerer has no edge reverser, so a FIRST node
                // with an incoming edge throws in LayerConstraintPostprocessor; since eclipse-elk/elk#1219 the BF and
                // DF model order layerers refuse an edge that does not point to a later layer, which only the
                // MODEL_ORDER cycle breaker rules out): a row records no exception.
                System.err.println("skipped row " + s.id().substring("models/".length()) + " (oracle throws "
                        + e.getClass().getSimpleName() + ": " + e.getMessage() + ")");
                continue;
            }
            counts.merge(s.group(), 1, Integer::sum);
        }
        checkCoverage();
        System.err.println("max BFS_NODE_ORDER sources " + maxBfsSources);
        REFUSED_ROWS.forEach((k, n) -> System.err.println("refused (accepted) " + n + " rows: " + k));
        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(LayeredPhaseVectors.elkCommit()).append("\",\n  \"rowCounts\": {");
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
        for (CycleBreakingStrategy s : CycleBreakingStrategy.values()) {
            if (!RAN.contains("P1_CYCLE_BREAKING/" + s.name())) {
                missing.add("P1_CYCLE_BREAKING/" + s.name());
            }
        }
        for (LayeringStrategy s : LayeringStrategy.values()) {
            if (!RAN.contains("P2_LAYERING/" + s.name())) {
                missing.add("P2_LAYERING/" + s.name());
            }
        }
        for (String m : SEVEN_B) {
            if (!RAN.contains(m)) {
                missing.add(m);
            }
        }
        if (!missing.isEmpty()) {
            throw new IllegalStateException("no step row runs " + missing);
        }
    }
}
