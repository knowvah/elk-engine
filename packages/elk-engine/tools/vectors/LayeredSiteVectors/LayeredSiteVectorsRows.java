// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// the rows, groups, curated models, registerOps, buildScenarios, C4 values and S1-S3.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.LabelSide;
import org.eclipse.elk.graph.ElkGraphElement;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.resource.impl.ResourceSetImpl;

abstract class LayeredSiteVectorsRows extends LayeredSiteVectorsOpsUtil {

    // ------------------------------------------------------------------------------------------------------------
    // Rows: scenarios, round trip, stability

    record Row(String id, String site, String json) { }

    /** One scenario: the prepared ELK graph (null: none, the interpreter starts from a new LGraph g0) and its steps. */
    record Scn(String id, String site, Supplier<ElkNode> prepare, List<Step> steps) { }

    static final List<Scn> SCENARIOS = new ArrayList<>();

    static void add(String id, String site, Supplier<ElkNode> prepare, B steps) {
        SCENARIOS.add(new Scn(id, site, prepare, steps.steps));
    }

    static void add(String id, String site, B steps) {
        add(id, site, null, steps);
    }

    /** An ELK graph from ELK JSON text written with single quotes. */
    static Supplier<ElkNode> elkJson(String text) {
        return () -> ElkGraphJson.forGraph(text.replace('\'', '"')).toElk();
    }

    static String export(ElkNode root) {
        return strictNumbers(ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false)
                .omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false).toJson());
    }

    /**
     * Gson's lenient writer emits non-finite doubles as bare tokens, which is not JSON. In number-token positions
     * (after ':', ',' or '[', outside strings) Infinity, -Infinity and NaN become the strings "Infinity", "-Infinity"
     * and "NaN".
     */
    static String strictNumbers(String json) {
        StringBuilder out = new StringBuilder(json.length() + 16);
        boolean inString = false;
        for (int i = 0; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (inString) {
                out.append(ch);
                if (ch == '\\') {
                    out.append(json.charAt(++i));
                } else if (ch == '"') {
                    inString = false;
                }
            } else if (ch == '"') {
                inString = true;
                out.append(ch);
            } else if (ch == ':' || ch == ',' || ch == '[') {
                out.append(ch);
                int j = i + 1;
                while (j < json.length() && Character.isWhitespace(json.charAt(j))) {
                    out.append(json.charAt(j++));
                }
                i = j - 1;
                for (String t : NON_FINITE) {
                    if (json.startsWith(t, j) && !Character.isLetterOrDigit(json.charAt(j + t.length()))) {
                        out.append('"').append(t).append('"');
                        i = j + t.length() - 1;
                        break;
                    }
                }
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    static final List<String> NON_FINITE = List.of("-Infinity", "Infinity", "NaN");

    /** The written file must be strict JSON (Gson JsonReader in its default non-lenient mode) with nothing after the top-level value. */
    static void strictParse(Path file) throws IOException {
        try (java.io.Reader in = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                com.google.gson.stream.JsonReader reader = new com.google.gson.stream.JsonReader(in)) {
            reader.skipValue();
            if (reader.peek() != com.google.gson.stream.JsonToken.END_DOCUMENT) {
                throw new IllegalStateException(file + " has content after the top-level JSON value");
            }
        }
    }

    static Row stableRow(Scn s) {
        Row first = buildRow(s);
        Row second = buildRow(s);
        if (!first.json.equals(second.json)) {
            throw new IllegalStateException("row " + s.id + " is not stable across two recordings\n"
                    + clip(first.json, second.json) + "\n" + clip(second.json, first.json));
        }
        return first;
    }

    /** The part of s around its first difference from other, so a failing self-check names what differs. */
    static String clip(String s, String other) {
        int d = 0;
        while (d < s.length() && d < other.length() && s.charAt(d) == other.charAt(d)) {
            d++;
        }
        int from = Math.max(0, d - 200);
        return "(at " + d + ") " + s.substring(from, Math.min(s.length(), d + 300));
    }

    @SuppressWarnings("unchecked")
    static Row buildRow(Scn s) {
        List<Object> stepMaps = new ArrayList<>();
        s.steps.forEach(st -> stepMaps.add(st.json()));
        String stepsJson = json(stepMaps);
        // the steps are interpreted from their serialised form, so a TS replay of the file sees exactly these
        List<Object> parsed = (List<Object>) fromJson(JsonParser.parseString(stepsJson));
        String input = null;
        Map<String, Object> expected;
        if (s.prepare == null) {
            expected = run(null, parsed, s.id);
        } else {
            input = export(s.prepare.get());
            Map<String, Object> original = run(s.prepare.get(), parsed, s.id);
            expected = run(ElkGraphJson.forGraph(input).toElk(), parsed, s.id);
            String a = json(original), b = json(expected);
            if (!a.equals(b)) {
                throw new IllegalStateException("row " + s.id + ": outcome on the re-imported input differs from the "
                        + "outcome on the prepared original (round-trip self-check)\n re-imported: " + clip(b, a)
                        + "\n original:    " + clip(a, b));
            }
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", s.id);
        row.put("site", s.site);
        row.put("input", input == null ? null : new Raw(input));
        row.put("steps", new Raw(stepsJson));
        row.put("expected", expected);
        return new Row(s.id, s.site, json(row));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Groups and the cross-check

    /** Scenario group -> row id prefixes (unreached.md: S1-S15 Scenarios, S16-S22 Re-planning input). */
    static final Map<String, List<String>> GROUPS = new LinkedHashMap<>();

    static void groups() {
        GROUPS.put("S1", List.of("site/lgraphutil/resizeNode/"));
        GROUPS.put("S2", List.of("site/lgraphutil/coordinates/"));
        GROUPS.put("S3", List.of("site/lgraphutil/layers/"));
        GROUPS.put("S4", List.of("site/lgraphutil/graphProperties/"));
        GROUPS.put("S5", List.of("site/lgraphutil/ports/"));
        GROUPS.put("S6", List.of("site/lgraphutil/externalPorts/"));
        GROUPS.put("S7", List.of("site/lgraphutil/other/"));
        GROUPS.put("S8", List.of("site/spacings/"));
        GROUPS.put("S9", List.of("site/tarjan/"));
        GROUPS.put("S10", List.of("site/lgraphAdapters/"));
        GROUPS.put("S11", List.of("site/transform/externalPorts/"));
        GROUPS.put("S12", List.of("site/transform/insideSelfLoops/"));
        GROUPS.put("S13", List.of("site/transform/hierarchy/"));
        GROUPS.put("S14", List.of("site/transform/misc/"));
        GROUPS.put("S15", List.of("site/transform/nonMutating/"));
        GROUPS.put("S16", List.of("site/lnode/"));
        GROUPS.put("S17", List.of("site/ledge/"));
        GROUPS.put("S18", List.of("site/lport/"));
        GROUPS.put("S19", List.of("site/strings/", "site/provider/"));
        GROUPS.put("S20", List.of("site/enums/"));
        GROUPS.put("S21", List.of("site/layeredSpacings/targetFilter/"));
        GROUPS.put("S22", List.of("site/nodeFlexibility/"));
    }

    static void crossCheck(List<Row> rows, Map<String, Integer> counts) {
        Map<String, Integer> perGroup = new LinkedHashMap<>();
        GROUPS.keySet().forEach(g -> perGroup.put(g, 0));
        for (Row r : rows) {
            String group = GROUPS.entrySet().stream().filter(e -> e.getValue().stream().anyMatch(r.id::startsWith))
                    .map(Map.Entry::getKey).findFirst().orElse(null);
            if (group == null) {
                throw new IllegalStateException("row " + r.id + " belongs to no listed scenario group");
            }
            perGroup.merge(group, 1, Integer::sum);
        }
        List<String> empty = new ArrayList<>();
        perGroup.forEach((g, n) -> {
            if (n == 0) {
                empty.add(g);
            }
        });
        int sum = counts.values().stream().mapToInt(Integer::intValue).sum();
        if (!empty.isEmpty() || sum != rows.size()) {
            throw new IllegalStateException("cross-check failed: groups without rows " + empty + ", rowCounts sum " + sum
                    + " of " + rows.size() + " rows");
        }
        System.err.println("cross-check ok: rows per group " + perGroup + "; rowCounts sum " + sum + " = rows "
                + rows.size());
    }

    // ------------------------------------------------------------------------------------------------------------
    // Curated models (group S15)

    static String sha256(Path p) throws Exception {
        StringBuilder sb = new StringBuilder();
        for (byte b : MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    static Path REPO;

    /** The curated model at repo-relative path rel, after checking it against MODEL_TABLE. */
    static ElkNode loadModel(String rel) throws Exception {
        String expected = null;
        for (String line : LayeredSiteVectors.MODEL_TABLE.split("\n")) {
            String l = line.strip();
            if (l.endsWith(REPO_PREFIX + rel)) {
                expected = l.substring(0, l.indexOf("  "));
            }
        }
        Path p = REPO.resolve(rel);
        if (expected == null || !expected.equals(sha256(p))) {
            throw new IllegalStateException("model " + rel + " is unlisted or does not match the pinned table");
        }
        Resource r = new ResourceSetImpl().getResource(URI.createFileURI(p.toAbsolutePath().toString()), true);
        if (!r.getErrors().isEmpty() || r.getContents().isEmpty() || !(r.getContents().get(0) instanceof ElkNode)) {
            throw new IllegalStateException("cannot load " + p + ": " + r.getErrors());
        }
        return (ElkNode) r.getContents().get(0);
    }

    /** A model's ELK properties no registered provider knows are dropped, as the JSON export omits them. */
    static ElkNode curated(String rel, boolean includeChildren) {
        try {
            ElkNode g = loadModel(rel);
            List<ElkGraphElement> elements = new ArrayList<>();
            elements.add(g);
            for (TreeIterator<EObject> it = g.eAllContents(); it.hasNext();) {
                if (it.next() instanceof ElkGraphElement e) {
                    elements.add(e);
                }
            }
            for (ElkGraphElement e : elements) {
                List<IProperty<?>> unresolved = new ArrayList<>();
                for (Map.Entry<IProperty<?>, Object> entry : e.getProperties()) {
                    if (entry.getValue() != null && entry.getValue().getClass().getSimpleName().equals("LayoutOptionProxy")) {
                        unresolved.add(entry.getKey());
                    }
                }
                unresolved.forEach(key -> e.getProperties().removeKey(key));
            }
            if (includeChildren) {
                g.setProperty(CoreOptions.HIERARCHY_HANDLING, org.eclipse.elk.core.options.HierarchyHandling.INCLUDE_CHILDREN);
            }
            return g;
        } catch (Exception e) {
            throw new IllegalStateException("cannot prepare " + rel, e);
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Main

    static void registerOps() {
        registerConstruction();
        registerGeometry();
        registerProperties();
        registerState();
        registerGraphOps();
        registerNodeOps();
        registerSharedOps();
        registerPortOps();
        registerEdgeOps();
        registerUtilOps();
        registerSpacingOps();
        registerTarjanOps();
        registerAdapterOps();
        registerTransformOps();
        registerElkOps();
        registerEnumOps();
    }

    static void buildScenarios() throws Exception {
        s1();
        s2();
        s3();
        LayeredSiteVectorsSitesCore.s4();
        LayeredSiteVectorsSitesCore.s5();
        LayeredSiteVectorsSitesCore.s6();
        LayeredSiteVectorsSitesCore.s7();
        LayeredSiteVectorsSitesCore.s8();
        LayeredSiteVectorsSitesCore.s9();
        LayeredSiteVectorsSitesAdapters.s10();
        LayeredSiteVectorsSitesTransform.transformRows();
        LayeredSiteVectorsSitesTransform.s16();
        LayeredSiteVectorsSitesTransform.s17();
        LayeredSiteVectorsSitesTransform.s18();
        LayeredSiteVectorsSitesLate.s15();
        LayeredSiteVectorsSitesLate.s19();
        LayeredSiteVectorsSitesLate.s20();
        LayeredSiteVectorsSitesLate.s21();
        LayeredSiteVectorsSitesLate.s22();
    }
    // ------------------------------------------------------------------------------------------------------------
    // Scenario library: property ids, C4 argument values, small graph builders

    static String id(IProperty<?> p) {
        return p.getId();
    }

    static final String PORT_CONSTRAINTS = id(CoreOptions.PORT_CONSTRAINTS), DIRECTION = id(CoreOptions.DIRECTION),
            NODE_SIZE_CONSTRAINTS = id(CoreOptions.NODE_SIZE_CONSTRAINTS),
            EDGE_LABELS_PLACEMENT = id(CoreOptions.EDGE_LABELS_PLACEMENT), ALIGNMENT = id(CoreOptions.ALIGNMENT),
            COMMENT_BOX = id(CoreOptions.COMMENT_BOX), HYPERNODE = id(CoreOptions.HYPERNODE),
            MERGE_EDGES = id(LayeredOptions.MERGE_EDGES), ASPECT_RATIO = id(CoreOptions.ASPECT_RATIO),
            PORT_BORDER_OFFSET = id(CoreOptions.PORT_BORDER_OFFSET), PORT_ANCHOR = id(CoreOptions.PORT_ANCHOR),
            PORT_INDEX = id(CoreOptions.PORT_INDEX), PORT_SIDE = id(CoreOptions.PORT_SIDE),
            JUNCTION_POINTS = id(CoreOptions.JUNCTION_POINTS), SPACING_INDIVIDUAL = id(CoreOptions.SPACING_INDIVIDUAL),
            SPACING_NODE_NODE = id(CoreOptions.SPACING_NODE_NODE),
            INTERACTIVE_REFERENCE_POINT = id(LayeredOptions.INTERACTIVE_REFERENCE_POINT),
            EDGE_LABELS_INLINE = id(CoreOptions.EDGE_LABELS_INLINE),
            NODE_FLEXIBILITY = id(LayeredOptions.NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY),
            NODE_FLEXIBILITY_DEFAULT = id(LayeredOptions.NODE_PLACEMENT_NETWORK_SIMPLEX_NODE_FLEXIBILITY_DEFAULT),
            GRAPH_PROPERTIES = id(InternalProperties.GRAPH_PROPERTIES), INPUT_COLLECT = id(InternalProperties.INPUT_COLLECT),
            OUTPUT_COLLECT = id(InternalProperties.OUTPUT_COLLECT), REVERSED = id(InternalProperties.REVERSED),
            PORT_DUMMY = id(InternalProperties.PORT_DUMMY), TOP_COMMENTS = id(InternalProperties.TOP_COMMENTS),
            BOTTOM_COMMENTS = id(InternalProperties.BOTTOM_COMMENTS), COMPOUND_NODE = id(InternalProperties.COMPOUND_NODE),
            INSIDE_CONNECTIONS = id(InternalProperties.INSIDE_CONNECTIONS),
            LABEL_SIDE = id(LabelSide.LABEL_SIDE), MODEL_ORDER = id(InternalProperties.MODEL_ORDER),
            REPRESENTED_LABELS = id(InternalProperties.REPRESENTED_LABELS),
            PORT_RATIO_OR_POSITION = id(InternalProperties.PORT_RATIO_OR_POSITION),
            EXT_PORT_SIDE = id(InternalProperties.EXT_PORT_SIDE), EXT_PORT_SIZE = id(InternalProperties.EXT_PORT_SIZE),
            TARJAN_ID = id(InternalProperties.TARJAN_ID), TARJAN_LOWLINK = id(InternalProperties.TARJAN_LOWLINK),
            TARJAN_ON_STACK = id(InternalProperties.TARJAN_ON_STACK),
            IS_PART_OF_CYCLE = id(InternalProperties.IS_PART_OF_CYCLE), ORIGIN = id(InternalProperties.ORIGIN);

    // C4 argument values (the encoding of the property values the dumps record)
    static Map<String, Object> tv(String t, Object v) {
        Map<String, Object> m = new TreeMap<>();
        m.put("t", t);
        m.put("v", v);
        return m;
    }

    static Map<String, Object> D(double d) {
        return tv("double", Double.toString(d));
    }

    static Map<String, Object> I(int i) {
        return tv("int", i);
    }

    static Map<String, Object> Z(boolean b) {
        return tv("bool", b);
    }

    static Map<String, Object> E(String type, String name) {
        Map<String, Object> m = new TreeMap<>();
        m.put("t", "enum");
        m.put("c", type);
        m.put("n", name);
        return m;
    }

    static Map<String, Object> SETOF(String type, String... names) {
        Map<String, Object> m = new TreeMap<>();
        m.put("t", "set");
        m.put("c", type);
        m.put("items", Arrays.asList(names));
        return m;
    }

    static Map<String, Object> ref(String name) {
        return single("ref", name);
    }

    static double parseDoubleArg(String what, String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not a number: " + s, e);
        }
    }

    static long parseLongArg(String what, String s) {
        try {
            return Long.parseLong(s);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " is not an integer: " + s, e);
        }
    }

    static void requirePairs(int length) {
        if (length % 2 != 0) {
            throw new IllegalArgumentException("key/value arguments come in pairs, got " + length);
        }
    }

    static Map<String, Object> chain(double... xy) {
        List<Object> pts = new ArrayList<>();
        requirePairs(xy.length);
        for (int i = 0; i + 1 < xy.length; i += 2) {
            pts.add(List.of(xy[i], xy[i + 1]));
        }
        return tv("chain", pts);
    }

    static Map<String, Object> individual(Map<String, Object> idToC4) {
        return tv("individualSpacings", idToC4);
    }

    static final String[] SIDES = {"NORTH", "EAST", "SOUTH", "WEST"};
    static final String[] ALL_SIDES = {"UNDEFINED", "NORTH", "EAST", "SOUTH", "WEST"};
    static final String[] DIRECTIONS = {"UNDEFINED", "LEFT", "RIGHT", "UP", "DOWN"};
    static final String[] PORT_TYPES = {"INPUT", "OUTPUT", "UNDEFINED"};
    static final String[] NODE_TYPES = {"NORMAL", "LONG_EDGE", "EXTERNAL_PORT", "NORTH_SOUTH_PORT", "LABEL",
        "BREAKING_POINT", "PLACEHOLDER", "NONSHIFTING_PLACEHOLDER"};

    static String lower(String s) {
        return s.toLowerCase(Locale.ROOT).replace('_', '-');
    }

    /** The state of an element with the listed properties (those among them that are set on it). */
    static B state(B b, String label, String on, String... propIds) {
        return b.q(label, "state", on, propIds.length == 0 ? List.of() : Arrays.asList(propIds));
    }

    /** The state of an element with every property set on it. */
    static B stateAll(B b, String label, String on) {
        return b.q(label, "state", on, (Object) null);
    }

    // ------------------------------------------------------------------------------------------------------------
    // S1-S3: LGraphUtil.resizeNode, coordinates, layers

    static final String PC = "PortConstraints", DIR = "Direction";

    static void s1() {
        for (String constraints : List.of("FREE", "FIXED_POS")) {
            for (boolean movePorts : new boolean[] {false, true}) {
                for (boolean moveLabels : new boolean[] {false, true}) {
                    String name = (constraints.equals("FREE") ? "free" : "fixed") + "-move-"
                            + (movePorts ? (moveLabels ? "both" : "ports") : (moveLabels ? "labels" : "none"));
                    add("site/lgraphutil/resizeNode/" + name, "LGraphUtil", resizeScenario(constraints, movePorts,
                            moveLabels));
                }
            }
        }
    }

    /** One node 40x30 with a port per side and six node labels around and inside it (every branch of the moves). */
    static B resizeScenario(String constraints, boolean movePorts, boolean moveLabels) {
        B b = new B();
        b.node("n1", "g0", 40, 30);
        b.prop("n1", PORT_CONSTRAINTS, E(PC, constraints));
        b.port("pN", "n1", "NORTH", 18, -4, 4, 4).port("pE", "n1", "EAST", 38, 13, 4, 4)
                .port("pS", "n1", "SOUTH", 18, 28, 4, 4).port("pW", "n1", "WEST", -2, 13, 4, 4);
        b.label("right", "n1", "right", 45, 5, 10, 10).label("below", "n1", "below", 5, 35, 10, 10)
                .label("inside", "n1", "inside", 15, 10, 10, 10).label("tiny", "n1", "tiny", 1, 1, 2, 2)
                .label("farNegY", "n1", "farNegY", 115, -35, 10, 10).label("farNegX", "n1", "farNegX", -45, 85, 10, 10);
        b.c("LGraphUtil.resizeNode", null, "n1", List.of(80.0, 60.0), movePorts, moveLabels);
        state(b, "node", "n1", NODE_SIZE_CONSTRAINTS);
        for (String p : List.of("pN", "pE", "pS", "pW")) {
            state(b, p + ".after", p);
        }
        for (String l : List.of("right", "below", "inside", "tiny", "farNegY", "farNegX")) {
            state(b, l + ".after", l);
        }
        return b;
    }

    /** g0 -> P (nested g1) -> Q (nested g2); nodes A, B in g1, C in g2; edges with bend points, junctions, labels. */
    static B coordinatesBase() {
        B b = new B();
        b.c("setPadding", "g0", 5.0, 6.0, 7.0, 8.0).c("setOffset", "g0", 3.0, 4.0).c("setSize", "g0", 300.0, 200.0);
        b.node("P", "g0", 80, 60).c("setPosition", "P", 100.0, 50.0);
        b.mk("g1", "newLGraph").c("setParentNode", "g1", "P").c("setNestedGraph", "P", "g1")
                .c("setPadding", "g1", 10.0, 11.0, 12.0, 13.0).c("setOffset", "g1", 1.0, 2.0)
                .c("setSize", "g1", 60.0, 40.0);
        b.mk("A", "newLNode", "g1").c("layerlessAdd", "g1", "A").c("setSize", "A", 20.0, 10.0)
                .c("setPosition", "A", 5.0, 6.0);
        b.mk("B", "newLNode", "g1").c("layerlessAdd", "g1", "B").c("setSize", "B", 20.0, 10.0)
                .c("setPosition", "B", 40.0, 30.0);
        b.node("Q", "g1", 30, 20).c("setPosition", "Q", 12.0, 14.0);
        b.mk("g2", "newLGraph").c("setParentNode", "g2", "Q").c("setNestedGraph", "Q", "g2")
                .c("setPadding", "g2", 1.0, 2.0, 3.0, 4.0).c("setOffset", "g2", 5.0, 6.0);
        b.mk("C", "newLNode", "g2").c("layerlessAdd", "g2", "C").c("setSize", "C", 8.0, 8.0)
                .c("setPosition", "C", 2.0, 3.0);
        b.port("Aout", "A", "EAST", 20, 3, 4, 4).port("Bin", "B", "WEST", -4, 3, 4, 4)
                .port("Bout", "B", "EAST", 20, 3, 4, 4).port("Cin", "C", "WEST", -4, 2, 4, 4);
        b.c("setAnchor", "Aout", 1.0, 2.0).c("setAnchor", "Bin", 3.0, 1.0);
        b.edge("e1", "Aout", "Bin").c("bendPointsAdd", "e1", 10.0, 10.0).c("bendPointsAdd", "e1", 20.0, 30.0)
                .prop("e1", JUNCTION_POINTS, chain(10.0, 10.0, 15.0, 20.0))
                .label("e1l", "e1", "edge", 11.0, 12.0, 5.0, 5.0);
        b.edge("e2", "Bout", "Cin").c("bendPointsAdd", "e2", 1.0, 1.0)
                .label("e2l", "e2", "second", 2.0, 3.0, 4.0, 4.0);
        return b;
    }

    static void s2() {
        B b = coordinatesBase();
        b.c("LGraphUtil.offsetGraph", null, "g1", 7.0, -3.0);
        for (String n : List.of("A", "B", "Q")) {
            state(b, n + ".after", n);
        }
        for (String e : List.of("e1", "e2")) {
            state(b, e + ".after", e, JUNCTION_POINTS);
        }
        state(b, "e1l.after", "e1l");
        state(b, "e2l.after", "e2l");
        add("site/lgraphutil/coordinates/offsetGraph", "LGraphUtil", b);

        b = coordinatesBase();
        b.c("LGraphUtil.offsetGraphs", null, List.of("g0", "g1", "g2"), 1.0, 2.0);
        for (String n : List.of("P", "A", "B", "Q", "C")) {
            state(b, n + ".after", n);
        }
        for (String e : List.of("e1", "e2")) {
            state(b, e + ".after", e, JUNCTION_POINTS);
        }
        add("site/lgraphutil/coordinates/offsetGraphs", "LGraphUtil", b);

        b = coordinatesBase();
        String[][] pairs = {{"C", "P"}, {"C", "Q"}, {"A", "Q"}, {"P", "P"}, {"P", "C"}, {"A", "P"}, {"C", "A"}};
        for (String[] p : pairs) {
            b.q("isDescendant." + p[0] + "." + p[1], "LGraphUtil.isDescendant", null, p[0], p[1]);
        }
        add("site/lgraphutil/coordinates/isDescendant", "LGraphUtil", b);

        b = coordinatesBase();
        String[][] systems = {{"g2", "g0"}, {"g0", "g2"}, {"g1", "g2"}, {"g2", "g1"}, {"g1", "g1"}, {"g0", "g1"},
            {"g1", "g0"}};
        for (String[] s : systems) {
            b.q("changeCoordSystem." + s[0] + "." + s[1], "LGraphUtil.changeCoordSystem", null,
                    List.of(10.0, 20.0), s[0], s[1]);
        }
        add("site/lgraphutil/coordinates/changeCoordSystem", "LGraphUtil", b);

        b = coordinatesBase();
        for (String g : List.of("g0", "g1", "g2")) {
            b.q("actualSize." + g, "getActualSize", g);
        }
        for (String p : List.of("Aout", "Bin", "Bout", "Cin")) {
            b.q("absoluteAnchor." + p, "getAbsoluteAnchor", p);
        }
        add("site/lgraphutil/coordinates/actualSizeAndAnchors", "LGraphUtil", b);

        b = coordinatesBase();
        boolean[][] flags = {{false, false}, {true, false}, {false, true}, {true, true}};
        for (int i = 0; i < flags.length; i++) {
            String n = "bn" + i;
            b.node(n, "g1", 10, 10).c("setPosition", n, 50.0, 60.0);
            b.c("borderToContentAreaCoordinates", n, flags[i][0], flags[i][1]);
            state(b, n + ".after", n);
        }
        b.node("bn.root", "g0", 10, 10).c("setPosition", "bn.root", 50.0, 60.0)
                .c("borderToContentAreaCoordinates", "bn.root", true, true);
        state(b, "bn.root.after", "bn.root");
        add("site/lgraphutil/coordinates/borderToContentAreaCoordinates", "LGraphUtil", b);

        for (String point : List.of("CENTER", "TOP_LEFT")) {
            b = coordinatesBase();
            b.prop("g1", INTERACTIVE_REFERENCE_POINT, E("InteractiveReferencePoint", point));
            b.q("reference.A", "getInteractiveReferencePoint", "A");
            b.q("reference.B", "getInteractiveReferencePoint", "B");
            add("site/lgraphutil/coordinates/interactiveReferencePoint-" + lower(point), "LNode", b);
        }
    }

    static B layerBase(double layerWidth) {
        B b = new B();
        b.mk("L", "newLayer", "g0").c("layersAdd", "g0", "L").c("setSize", "L", layerWidth, 100.0);
        return b;
    }

    /** A node in layer L with a width, margins (left, right), an alignment and numbers of in/out edge ports. */
    static void layerNode(B b, String name, double w, double left, double right, String alignment, int in, int out) {
        b.mk(name, "newLNode", "g0").c("setLayer", name, "L").c("setSize", name, w, 10.0)
                .c("setMargin", name, 0.0, right, 0.0, left);
        if (alignment != null) {
            b.prop(name, ALIGNMENT, E("Alignment", alignment));
        }
        for (int i = 0; i < in + out; i++) {
            String p = name + ".p" + i;
            b.mk(p, "newLPort").c("setNode", p, name).c("setSide", p, i < in ? "WEST" : "EAST");
            String other = name + ".o" + i, op = other + ".p";
            b.mk(other, "newLNode", "g0").mk(op, "newLPort").c("setNode", op, other);
            b.edge(name + ".e" + i, i < in ? op : p, i < in ? p : op);
        }
    }

    static void s3() {
        B b = layerBase(200);
        layerNode(b, "left", 40, 5, 7, "LEFT", 0, 0);
        layerNode(b, "right", 40, 5, 7, "RIGHT", 0, 0);
        layerNode(b, "center", 40, 5, 7, "CENTER", 0, 0);
        layerNode(b, "auto-out", 40, 0, 0, "AUTOMATIC", 1, 2);
        layerNode(b, "auto-in", 40, 0, 0, "AUTOMATIC", 2, 1);
        layerNode(b, "auto-none", 40, 0, 0, "AUTOMATIC", 0, 0);
        layerNode(b, "auto-default", 40, 0, 0, null, 1, 0);
        b.mk("dummy", "newLNode", "g0").c("setLayer", "dummy", "L").c("setType", "dummy", "LONG_EDGE")
                .c("setSize", "dummy", 5.0, 5.0);
        b.c("LGraphUtil.placeNodesHorizontally", null, "L", 10.0);
        for (String n : List.of("left", "right", "center", "auto-out", "auto-in", "auto-none", "auto-default", "dummy")) {
            state(b, n + ".after", n);
        }
        add("site/lgraphutil/layers/placeNodesHorizontally-alignments", "LGraphUtil", b);

        double[][] clamps = {{15, 0}, {0, 15}, {15, 15}};
        String[] names = {"clamp-left", "clamp-right", "clamp-both"};
        for (int i = 0; i < clamps.length; i++) {
            b = layerBase(100);
            layerNode(b, "wide", 80, clamps[i][0], clamps[i][1], "CENTER", 0, 0);
            layerNode(b, "narrow", 20, 0, 0, "LEFT", 0, 0);
            b.c("LGraphUtil.placeNodesHorizontally", null, "L", 0.0);
            state(b, "wide.after", "wide");
            state(b, "narrow.after", "narrow");
            add("site/lgraphutil/layers/placeNodesHorizontally-" + names[i], "LGraphUtil", b);
        }

        b = layerBase(100);
        layerNode(b, "a", 30, 2, 3, null, 0, 0);
        layerNode(b, "b", 50, 4, 5, null, 0, 0);
        b.mk("wideDummy", "newLNode", "g0").c("setLayer", "wideDummy", "L").c("setType", "wideDummy", "LONG_EDGE")
                .c("setSize", "wideDummy", 500.0, 5.0).c("setMargin", "wideDummy", 0.0, 9.0, 0.0, 9.0);
        for (String d : DIRECTIONS) {
            b.prop("g0", DIRECTION, E(DIR, d));
            b.q("max." + d + ".withMargins", "LGraphUtil.findMaxNonDummyNodeWidth", null, "L", true);
            b.q("max." + d + ".withoutMargins", "LGraphUtil.findMaxNonDummyNodeWidth", null, "L", false);
        }
        add("site/lgraphutil/layers/findMaxNonDummyNodeWidth", "LGraphUtil", b);
    }
}
