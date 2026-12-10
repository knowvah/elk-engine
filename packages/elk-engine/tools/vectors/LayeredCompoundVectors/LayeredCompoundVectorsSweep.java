// SPDX-License-Identifier: EPL-2.0
// Helper 7 of 7 of the recorder tools/vectors/LayeredCompoundVectors.java (issue #143):
// the sweep and the dump.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.options.HierarchyHandling;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.graph.ElkEdge;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;

abstract class LayeredCompoundVectorsSweep extends LayeredCompoundVectorsSites {

    // --sweep / --dump (T13, H5)
    // ORIGIN: the shape of LayeredLoopsVectors.java --sweep/--dump (7g, T19, W5; part (a) is the enumeration of LayeredLabelsVectors.java
    // --sweep, 7f2 T15). Cases, each id "<part>/model/<model with its extension>/<variant>", variant "default" or a Direction set on the ROOT only:
    //   a  the label sweep's models (every .elkt of SWEEP_DIRS whose text matches label|comment) kept where the text holds INCLUDE_CHILDREN
    //      (expected 10 models, 50 cases) x default and the four directions
    //   b  every .elkt/.json of SWEEP_DIRS whose text holds INCLUDE_CHILDREN (a subset of them is also part a's) x the same five variants
    //   c  every realworld/ptolemy/hierarchical/*.json x the four directions, with hierarchyHandling INCLUDE_CHILDREN set on the root (no file of
    //      the directory sets it itself: 0 of 256 hold the text; the ptolemy-include family of the rows applies it as an option the same way)
    // A model with a node whose algorithm is not registered (elk.stress) is out of scope, counted per part, never written. No refusal category
    // remains: a Refusal (or Bug) stops the sweep naming the case. results.jsonl, one object per case: { id, part, model, variant, sha256 } |
    // { ..., status: "throws", class, message, frame? } | { id, status: "timeout" }. Canonical form: the 7g one (raw IEEE hex, NaN canonical).

    static final long CASE_TIMEOUT_SECONDS = 20, CASE_STACK_BYTES = 64L * 1024 * 1024;
    static final String STATUS = "status", VARIANT_DEFAULT = "default", PART_A = "a", PART_B = "b", PART_C = "c";
    static final String ELKT_EXTENSION = ".elkt", JSON_EXTENSION = ".json", PTOLEMY_HIERARCHICAL = "realworld/ptolemy/hierarchical";
    static final List<String> SWEEP_DIRS = List.of("tests/layered", "tickets/layered", "examples");
    static final List<String> SWEEP_VARIANTS = List.of(VARIANT_DEFAULT, "RIGHT", "LEFT", "DOWN", "UP");
    static final java.util.regex.Pattern LABEL_BEARING = java.util.regex.Pattern.compile("label|comment");

    record SweepCase(String part, String model, String variant) {
        String id() {
            return part + "/model/" + model + "/" + variant;
        }
    }

    /** The files of dir (relative to base, '/'-separated) with one of the extensions, sorted. */
    static List<String> filesUnder(Path base, Path dir, List<String> extensions) throws IOException {
        try (Stream<Path> files = Files.walk(dir)) {
            return files.filter(Files::isRegularFile).filter(p -> extensions.stream().anyMatch(e -> p.toString().endsWith(e)))
                    .map(p -> base.relativize(p).toString().replace('\\', '/')).sorted().toList();
        }
    }

    /** The models of a part: loadable ones in order, with the ones using an unregistered algorithm counted in OUT_OF_SCOPE. */
    static List<String> candidateFiles(String part, Path modelsDir) throws IOException {
        List<String> files = new ArrayList<>();
        if (part.equals(PART_C)) {
            files.addAll(filesUnder(modelsDir, modelsDir.resolve(PTOLEMY_HIERARCHICAL), List.of(JSON_EXTENSION)));
        } else {
            for (String dir : SWEEP_DIRS) {
                files.addAll(filesUnder(modelsDir, modelsDir.resolve(dir), part.equals(PART_A) ? List.of(ELKT_EXTENSION) : List.of(ELKT_EXTENSION, JSON_EXTENSION)));
            }
        }
        Collections.sort(files);
        List<String> kept = new ArrayList<>();
        for (String f : files) {
            String text = Files.readString(modelsDir.resolve(f), StandardCharsets.UTF_8);
            if (!part.equals(PART_C) && (!text.contains(INCLUDE_CHILDREN) || part.equals(PART_A) && !LABEL_BEARING.matcher(text).find())) {
                continue;
            }
            ElkNode root;
            try {
                root = loadAny(modelsDir.resolve(f));
            } catch (RuntimeException | IOException e) {
                throw new LayeredCompoundVectors.Bug("sweep input " + f + " does not load: " + e); // a stop, not a skip (the labels sweep skipped silently-ish)
            }
            if (usesUnregisteredAlgorithm(root)) {
                OUT_OF_SCOPE.merge(part, 1, Integer::sum);
                System.err.println("out of scope (algorithm) part " + part + ": " + f);
                continue;
            }
            kept.add(f);
        }
        return kept;
    }

    static final Map<String, Integer> OUT_OF_SCOPE = new TreeMap<>();

    static List<SweepCase> casesOf(String part, Path modelsDir) throws IOException {
        List<SweepCase> out = new ArrayList<>();
        for (String model : candidateFiles(part, modelsDir)) {
            for (String v : part.equals(PART_C) ? SWEEP_VARIANTS.subList(1, SWEEP_VARIANTS.size()) : SWEEP_VARIANTS) {
                out.add(new SweepCase(part, model, v));
            }
        }
        return out;
    }

    /** The IEEE-754 bits as 16 hex digits with every NaN canonical (Double.doubleToLongBits): the sign bit of a computed NaN is not reproducible (7g, T19). */
    static String rawHex(double d) {
        return String.format("%016x", Double.doubleToLongBits(d));
    }

    static List<Object> box(org.eclipse.elk.graph.ElkShape s) {
        return List.of(rawHex(s.getX()), rawHex(s.getY()), rawHex(s.getWidth()), rawHex(s.getHeight()));
    }

    static List<Object> labelsOf(ElkGraphElement e) {
        List<Object> out = new ArrayList<>();
        e.getLabels().forEach(l -> out.add(box(l)));
        return out;
    }

    static List<Object> point(double x, double y) {
        return List.of(rawHex(x), rawHex(y));
    }

    static Map<String, Object> edgeDump(ElkEdge e) {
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

    /** The canonical tree of a laid-out ElkGraph subtree (7f's elkDump): ids, boxes, labels, ports, children, contained edges. */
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

    /** The whole model through the recursive engine, a Direction set on the root for a variant other than default. */
    static Map<String, Object> sweepCanonical(SweepCase c, Path modelsDir) throws IOException {
        ElkNode root = loadAny(modelsDir.resolve(c.model()));
        if (c.part().equals(PART_C)) {
            root.setProperty(CoreOptions.HIERARCHY_HANDLING, HierarchyHandling.INCLUDE_CHILDREN);
        }
        if (!c.variant().equals(VARIANT_DEFAULT)) {
            root.setProperty(CoreOptions.DIRECTION, org.eclipse.elk.core.options.Direction.valueOf(c.variant()));
        }
        new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor());
        return elkDump(root);
    }

    /** Runs the case on a thread with a big stack; null when the timeout fires. */
    static Map<String, Object> runCase(SweepCase c, Path modelsDir) throws Throwable {
        java.util.concurrent.FutureTask<Map<String, Object>> task = new java.util.concurrent.FutureTask<>(() -> {
            currentRow = c.id();
            return sweepCanonical(c, modelsDir);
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

    /** The first org.eclipse.elk frame of a throwable as "File.java:line", or null (Errors and exceptions thrown outside ELK have none). */
    static String elkFrameOf(Throwable e) {
        StackTraceElement f = e instanceof RuntimeException re ? elkFrame(re) : null;
        return f == null ? null : f.getFileName() + ":" + f.getLineNumber();
    }

    static void describe(Map<String, Object> m, SweepCase c) {
        m.put("part", c.part());
        m.put("model", c.model());
        m.put("variant", c.variant());
    }

    /** Diagnosis aids (the stamp of compound-sweep.sh does not cover them: run --force after a run that set one). COMPOUND_SWEEP_ONLY=<regex>
     * runs only the cases whose id contains a match; COMPOUND_SWEEP_DUMP_DIR=<dir> writes the canonical form of every ok case there. */
    static final java.util.regex.Pattern SWEEP_ONLY = System.getenv("COMPOUND_SWEEP_ONLY") == null ? null : java.util.regex.Pattern.compile(System.getenv("COMPOUND_SWEEP_ONLY"));
    static final String SWEEP_DUMP_DIR = System.getenv("COMPOUND_SWEEP_DUMP_DIR");

    static Map<String, Object> sweepOutcome(SweepCase c, Path modelsDir) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.id());
        try {
            Map<String, Object> dump = runCase(c, modelsDir);
            if (dump == null) {
                m.put(STATUS, "timeout");
                return m;
            }
            describe(m, c);
            m.put("sha256", sha256Text(canonicalText(dump)));
            if (SWEEP_DUMP_DIR != null) {
                Files.createDirectories(Path.of(SWEEP_DUMP_DIR));
                Files.writeString(Path.of(SWEEP_DUMP_DIR, c.id().replace('/', '_') + ".json"), canonicalText(dump) + "\n", StandardCharsets.UTF_8);
            }
        } catch (LayeredCompoundVectors.Refusal | LayeredCompoundVectors.Bug r) {
            throw new LayeredCompoundVectors.Bug("sweep stops at " + c.id() + ": " + r);
        } catch (Throwable e) {
            m.put(STATUS, "throws");
            describe(m, c);
            m.put("class", e.getClass().getSimpleName());
            m.put("message", String.valueOf(e.getMessage()));
            String frame = elkFrameOf(e);
            if (frame != null) {
                m.put("frame", frame);
            }
            System.err.println("ORACLE THROWS " + c.id() + " " + e.getClass().getSimpleName() + ": " + e.getMessage() + " at " + frame);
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
            throw new LayeredCompoundVectors.Bug("uncanonical value of class " + v.getClass().getName());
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
        Map<String, Integer> counts = new TreeMap<>(), enumerated = new TreeMap<>(), throwsBy = new TreeMap<>();
        long start = System.currentTimeMillis();
        try (var out = Files.newBufferedWriter(outDir.resolve("results.jsonl"), StandardCharsets.UTF_8)) {
            for (String part : List.of(PART_A, PART_B, PART_C)) {
                List<SweepCase> cases = casesOf(part, modelsDir);
                enumerated.put(part, cases.size());
                System.err.println("part " + part + ": " + cases.size() + " cases, out of scope models " + OUT_OF_SCOPE.getOrDefault(part, 0));
                for (SweepCase c : cases) {
                    if (SWEEP_ONLY != null && !SWEEP_ONLY.matcher(c.id()).find()) {
                        continue;
                    }
                    Map<String, Object> m = sweepOutcome(c, modelsDir);
                    String status = String.valueOf(m.getOrDefault(STATUS, "ok"));
                    counts.merge(part + " " + status, 1, Integer::sum);
                    if (status.equals("throws")) {
                        throwsBy.merge(part + " " + m.get("class") + " " + m.get("frame"), 1, Integer::sum);
                    }
                    out.write(json(m));
                    out.write('\n');
                    out.flush();
                }
            }
        }
        System.err.println("sweep done " + counts + " in " + (System.currentTimeMillis() - start) / 1000 + " s");
        System.err.println("enumerated " + enumerated + " out of scope models " + OUT_OF_SCOPE);
        System.err.println("throws " + throwsBy);
    }

    /** Writes the canonical form of one case (the text the hash is taken over) to <outDir>/<id with / as _>.json. */
    static void dumpCase(String id, Path modelsDir, Path outDir) throws Throwable {
        for (SweepCase c : casesOf(id.substring(0, 1), modelsDir)) {
            if (!c.id().equals(id)) {
                continue;
            }
            Map<String, Object> dump = runCase(c, modelsDir);
            if (dump == null) {
                throw new LayeredCompoundVectors.Bug("case " + id + " times out");
            }
            Files.createDirectories(outDir);
            Path file = outDir.resolve(id.replace('/', '_') + ".json");
            Files.writeString(file, canonicalText(dump) + "\n", StandardCharsets.UTF_8);
            System.err.println("wrote " + file);
            return;
        }
        throw new LayeredCompoundVectors.Bug("no sweep case has the id " + id);
    }

    static void sweepMain(String[] args) throws Throwable {
        setup(null);
        buildProcessorNames();
        if (args.length == 3 && args[0].equals("--sweep")) {
            sweep(Path.of(args[1]), Path.of(args[2]));
        } else if (args.length >= 4 && args[0].equals("--dump")) {
            for (int i = 1; i < args.length - 2; i++) {
                dumpCase(args[i], Path.of(args[args.length - 2]), Path.of(args[args.length - 1]));
            }
        } else {
            throw new IllegalArgumentException("usage: --sweep <modelsDir> <outDir> | --dump <case id>... <modelsDir> <outDir>");
        }
        System.exit(0);
    }
}
