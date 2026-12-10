// SPDX-License-Identifier: EPL-2.0
// Helper 8 of 8 of the recorder tools/vectors/LayeredPipelineVectors.java (issue #143):
// the sweep and the dump.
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
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.testing.TestController;
import org.eclipse.elk.core.AbstractLayoutProvider;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.EdgeRouting;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;

abstract class LayeredPipelineVectorsSweep extends LayeredPipelineVectorsBuild {

    // --sweep / --dump (F6, T14)

    static final long CASE_TIMEOUT_SECONDS = 20, CASE_STACK_BYTES = 64L * 1024 * 1024;
    static final String PTOLEMY_DIR = "realworld/ptolemy", JSON_EXTENSION = ".json", STATUS = "status", KIND_LEVEL = "level", KIND_MODEL = "model";
    static final List<String> MODEL_DIRECTIONS = List.of("RIGHT", "LEFT", "DOWN", "UP");

    /** One sweep case: kind, model, target (null: root) and the variant (a routing for levels, a direction for models). */
    record SweepCase(String kind, String model, String target, String variant) {
        String id() {
            return kind.equals(KIND_LEVEL) ? "level/" + model + "/" + levelName(target) + "/" + variant : "model/" + model + "/" + variant;
        }
    }

    static ElkNode loadText(String text) {
        return ElkGraphJson.forGraph(text).toElk();
    }

    static List<String> sweepModels(Path modelsDir) throws IOException {
        try (var files = Files.walk(modelsDir.resolve(PTOLEMY_DIR))) {
            return files.filter(p -> p.toString().endsWith(JSON_EXTENSION))
                    .map(p -> modelsDir.relativize(p).toString().replace('\\', '/'))
                    .map(f -> f.substring(0, f.length() - JSON_EXTENSION.length())).sorted().toList();
        }
    }

    /** Levels: null (root), then every ElkNode with children and a unique id (the recorder's levels() rule). */
    static List<String> sweepTargets(String text, String model) {
        List<String> targets = new ArrayList<>();
        targets.add(null);
        for (TreeIterator<EObject> it = loadText(text).eAllContents(); it.hasNext();) {
            if (it.next() instanceof ElkNode n && !n.getChildren().isEmpty()) {
                if (n.getIdentifier() == null || targets.contains(n.getIdentifier())) {
                    System.err.println("skipped level of " + model + ": node id " + n.getIdentifier() + " is missing or not unique");
                } else {
                    targets.add(n.getIdentifier());
                }
            }
        }
        return targets;
    }

    static List<SweepCase> sweepCases(String model, String text) {
        List<SweepCase> out = new ArrayList<>();
        for (String t : sweepTargets(text, model)) {
            if (new Base(new ElkGraphTransformer().importGraph(importTarget(loadText(text), t))).edges.isEmpty()) {
                System.err.println("skipped level " + model + " " + levelName(t) + " (no edges)");
                continue;
            }
            for (EdgeRouting r : ROUTINGS) {
                out.add(new SweepCase(KIND_LEVEL, model, t, r.name()));
            }
        }
        for (String d : MODEL_DIRECTIONS) {
            out.add(new SweepCase(KIND_MODEL, model, null, d));
        }
        return out;
    }

    /** The sweep hash hex: Double.doubleToLongBits, so every NaN is the canonical 7ff8000000000000 (issue #72, ruling #53: the
     * sign bit of a computed NaN is not reproducible); every other value keeps its raw bits. */
    static String hx(double d) {
        return String.format("%016x", Double.doubleToLongBits(d));
    }

    static List<Object> box(org.eclipse.elk.graph.ElkShape s) {
        return List.of(hx(s.getX()), hx(s.getY()), hx(s.getWidth()), hx(s.getHeight()));
    }

    static List<Object> labelsOf(ElkGraphElement e) {
        List<Object> out = new ArrayList<>();
        e.getLabels().forEach(l -> out.add(box(l)));
        return out;
    }

    static List<Object> point(double x, double y) {
        return List.of(hx(x), hx(y));
    }

    static Map<String, Object> edgeDump(org.eclipse.elk.graph.ElkEdge e) {
        Map<String, Object> m = new TreeMap<>();
        m.put("id", e.getIdentifier());
        List<Object> sections = new ArrayList<>();
        e.getSections().forEach(sec -> {
            Map<String, Object> s = new TreeMap<>();
            s.put("start", point(sec.getStartX(), sec.getStartY()));
            s.put("end", point(sec.getEndX(), sec.getEndY()));
            List<Object> bends = new ArrayList<>();
            sec.getBendPoints().forEach(b -> bends.add(point(b.getX(), b.getY())));
            s.put("bends", bends);
            sections.add(s);
        });
        m.put("sections", sections);
        List<Object> junctions = new ArrayList<>();
        e.getProperty(CoreOptions.JUNCTION_POINTS).forEach(v -> junctions.add(point(v.x, v.y)));
        m.put("junctions", junctions);
        m.put("labels", labelsOf(e));
        return m;
    }

    /** The canonical tree of a laid-out ElkGraph subtree (see the header). */
    static Map<String, Object> elkDump(ElkNode n) {
        Map<String, Object> m = new TreeMap<>();
        m.put("id", n.getIdentifier());
        m.put("box", box(n));
        m.put("labels", labelsOf(n));
        List<Object> ports = new ArrayList<>();
        n.getPorts().forEach(p -> {
            Map<String, Object> pm = new TreeMap<>();
            pm.put("id", p.getIdentifier());
            pm.put("box", box(p));
            pm.put("labels", labelsOf(p));
            ports.add(pm);
        });
        m.put("ports", ports);
        List<Object> children = new ArrayList<>();
        n.getChildren().forEach(c -> children.add(elkDump(c)));
        m.put("children", children);
        List<Object> edges = new ArrayList<>();
        n.getContainedEdges().forEach(e -> edges.add(edgeDump(e)));
        m.put("edges", edges);
        return m;
    }

    /** The plan of a level (nothing run): the first member outside the 7b-7f sets, or null. */
    static String firstRefused(List<String> plan) {
        return plan.stream().filter(name -> !allowed(name)).findFirst().orElse(null);
    }

    static Map<String, Object> levelCanonical(SweepCase c, String text) {
        ElkNode probe = importTarget(loadText(text), c.target());
        probe.setProperty(CoreOptions.EDGE_ROUTING, EdgeRouting.valueOf(c.variant()));
        ElkLayered planner = new ElkLayered();
        String refused = firstRefused(positionalNames(planner.getLayoutTestConfiguration(
                planner.prepareLayoutTest(new ElkGraphTransformer().importGraph(probe)))));
        if (refused != null) {
            throw new LayeredPipelineVectors.Refusal("level " + c.id() + " names " + refused, refused);
        }
        ElkNode level = importTarget(loadText(text), c.target());
        level.setProperty(CoreOptions.EDGE_ROUTING, EdgeRouting.valueOf(c.variant()));
        ElkGraphTransformer transformer = new ElkGraphTransformer();
        LGraph lgraph = transformer.importGraph(level);
        new ElkLayered().doLayout(lgraph, new BasicProgressMonitor().withMaxHierarchyLevels(0));
        transformer.applyLayout(lgraph);
        return elkDump(level);
    }

    static Map<String, Object> modelCanonical(SweepCase c, String text) {
        ElkNode root = loadText(text);
        root.setProperty(CoreOptions.DIRECTION, org.eclipse.elk.core.options.Direction.valueOf(c.variant()));
        refuseOptions(root);
        PlanRecorder recorder = new PlanRecorder();
        TestController controller = new TestController(LayeredOptions.ALGORITHM_ID);
        controller.addLayoutExecutionListener(recorder);
        var pool = LayoutMetaDataService.getInstance().getAlgorithmData(LayeredOptions.ALGORITHM_ID).getInstancePool();
        AbstractLayoutProvider provider = pool.fetch();
        controller.install(provider);
        pool.release(provider);
        try {
            new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
        } finally {
            controller.uninstall();
        }
        for (List<Object> plan : recorder.processors.values()) {
            String refused = firstRefused(positionalNames(plan));
            if (refused != null) {
                throw new LayeredPipelineVectors.Refusal("model " + c.id() + " names " + refused, refused);
            }
        }
        return elkDump(root);
    }

    /** Runs the case on a thread with a big stack; null when the timeout fires. */
    static Map<String, Object> runCase(SweepCase c, String text) throws Throwable {
        java.util.concurrent.FutureTask<Map<String, Object>> task = new java.util.concurrent.FutureTask<>(
                () -> {
                    currentRow = c.id();
                    return c.kind().equals(KIND_LEVEL) ? levelCanonical(c, text) : modelCanonical(c, text);
                });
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

    static void describe(Map<String, Object> m, SweepCase c) {
        m.put("kind", c.kind());
        m.put("model", c.model());
        m.put("target", c.target());
        m.put(c.kind().equals(KIND_LEVEL) ? "routing" : "direction", c.variant());
    }

    static Map<String, Object> sweepOutcome(SweepCase c, String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.id());
        try {
            Map<String, Object> dump = runCase(c, text);
            if (dump == null) {
                m.put(STATUS, "timeout");
                return m;
            }
            describe(m, c);
            m.put("sha256", sha256Text(canonicalText(dump)));
        } catch (LayeredPipelineVectors.Refusal r) {
            m.put(STATUS, "refused");
            m.put("processor", r.member);
            if (!REFUSAL_CATEGORIES.containsKey(r.member)) {
                System.err.println("refusal OUTSIDE F1: " + c.id() + " " + r.member);
            }
        } catch (Throwable e) {
            m.put(STATUS, "throws");
            describe(m, c);
            m.put("class", e.getClass().getSimpleName());
            m.put("message", String.valueOf(e.getMessage()));
        }
        return m;
    }

    static String sha256Text(String s) {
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

    static String canonicalText(Object v) {
        StringBuilder sb = new StringBuilder();
        canonicalInto(sb, v);
        return sb.toString();
    }

    /** Compact JSON as JSON.stringify writes it, object keys sorted (the TS side: layered-phase-sweep.ts canonical). */
    static void canonicalInto(StringBuilder sb, Object v) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof String s) {
            canonicalString(sb, s);
        } else if (v instanceof Map<?, ?> m) {
            TreeMap<String, Object> sorted = new TreeMap<>();
            m.forEach((k, x) -> sorted.put((String) k, x));
            sb.append('{');
            int i = 0;
            for (Map.Entry<String, Object> e : sorted.entrySet()) {
                sb.append(i++ == 0 ? "" : ",");
                canonicalString(sb, e.getKey());
                sb.append(':');
                canonicalInto(sb, e.getValue());
            }
            sb.append('}');
        } else if (v instanceof List<?> l) {
            sb.append('[');
            for (int i = 0; i < l.size(); i++) {
                sb.append(i == 0 ? "" : ",");
                canonicalInto(sb, l.get(i));
            }
            sb.append(']');
        } else {
            throw new LayeredPipelineVectors.Bug("uncanonical value of class " + v.getClass().getName());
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
                    } else if (Character.isHighSurrogate(ch) && i + 1 < s.length() && Character.isLowSurrogate(s.charAt(i + 1))) {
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
        Map<String, Integer> counts = new TreeMap<>(), refusals = new TreeMap<>();
        List<String> models = sweepModels(modelsDir);
        long start = System.currentTimeMillis();
        try (var out = Files.newBufferedWriter(outDir.resolve("results.jsonl"), StandardCharsets.UTF_8)) {
            for (int i = 0; i < models.size(); i++) {
                String text = Files.readString(modelsDir.resolve(models.get(i) + JSON_EXTENSION), StandardCharsets.UTF_8);
                for (SweepCase c : sweepCases(models.get(i), text)) {
                    Map<String, Object> m = sweepOutcome(c, text);
                    String status = String.valueOf(m.getOrDefault(STATUS, "ok"));
                    counts.merge(c.kind() + " " + status, 1, Integer::sum);
                    if (status.equals("refused")) {
                        String member = (String) m.get("processor");
                        refusals.merge(c.kind() + " " + REFUSAL_CATEGORIES.getOrDefault(member, "OUTSIDE F1") + " " + member, 1, Integer::sum);
                    }
                    out.write(json(m));
                    out.write('\n');
                }
                out.flush();
                System.err.println("model " + (i + 1) + "/" + models.size() + " " + models.get(i) + " "
                        + (System.currentTimeMillis() - start) / 1000 + " s " + counts);
            }
        }
        System.err.println("sweep done " + counts + " in " + (System.currentTimeMillis() - start) / 1000 + " s");
        System.err.println("refusals " + refusals);
    }

    /** Writes the canonical form of one case (the text the hash is taken over) to <outDir>/<id with / as _>.json. */
    static void dump(String id, Path modelsDir, Path outDir) throws Throwable {
        for (String model : sweepModels(modelsDir)) {
            if (!id.startsWith(KIND_LEVEL + "/" + model + "/") && !id.startsWith(KIND_MODEL + "/" + model + "/")) {
                continue;
            }
            String text = Files.readString(modelsDir.resolve(model + JSON_EXTENSION), StandardCharsets.UTF_8);
            for (SweepCase c : sweepCases(model, text)) {
                if (!c.id().equals(id)) {
                    continue;
                }
                Map<String, Object> dump = runCase(c, text);
                if (dump == null) {
                    throw new LayeredPipelineVectors.Bug("case " + id + " times out");
                }
                Files.createDirectories(outDir);
                Path file = outDir.resolve(id.replace('/', '_') + ".json");
                Files.writeString(file, canonicalText(dump) + "\n", StandardCharsets.UTF_8);
                System.err.println("wrote " + file);
                return;
            }
        }
        throw new LayeredPipelineVectors.Bug("no sweep case has the id " + id);
    }

    static void sweepMain(String[] args) throws Throwable {
        setup(null);
        buildProcessorNames();
        if (args.length == 3 && args[0].equals("--sweep")) {
            sweep(Path.of(args[1]), Path.of(args[2]));
        } else if (args.length == 4 && args[0].equals("--dump")) {
            dump(args[1], Path.of(args[2]), Path.of(args[3]));
        } else {
            throw new IllegalArgumentException("usage: --sweep <modelsDir> <outDir> | --dump <case id> <modelsDir> <outDir>");
        }
        System.exit(0);
    }
}
