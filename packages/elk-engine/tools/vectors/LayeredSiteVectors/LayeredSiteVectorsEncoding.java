// SPDX-License-Identifier: EPL-2.0
// Helper 1 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// the constants, steps and the builder.
// The JSON helpers, the LGraph Dump and the C4 Encoder are in tools/vectors/shared/LayeredGraphRecorder.java (issue #211).
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.*;

abstract class LayeredSiteVectorsEncoding extends LayeredGraphRecorder {
    static {
        bug = LayeredSiteVectors.Bug::new;
    }

    static final String OUTPUT = "layered-sites.json";
    static final String SEED_PROPERTY = "org.eclipse.elk.graph.json.exportSeed";
    static final String REPO_PREFIX = "repo:";
    static final int MAX_DEPTH = 8;
    static final String ELK_ROOT = "elk", FIRST_GRAPH = "g0", AUTO = "x/";
    static final String NO_SUCH_CONSTANT = "NO_SUCH_CONSTANT";
    static final String HASH_MARK = "@<hash>";
    static final long MAX_BYTES = 16L * 1024 * 1024;

    /** A non-element result that gets a name (the step's label when it has none). */
    record Handle(Object target) { }

    record Step(String op, String on, List<Object> args, String as) {
        Map<String, Object> json() {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("op", op);
            m.put("on", on);
            m.put("args", args);
            if (as != null) {
                m.put("as", as);
            }
            return m;
        }
    }

    /** Scenario author's step list; Double arguments become 16-hex raw bits, nested lists and maps likewise. */
    static final class B {
        final List<Step> steps = new ArrayList<>();

        /** A command: no label (it must not throw). */
        B c(String op, String on, Object... args) {
            steps.add(new Step(op, on, norm(Arrays.asList(args)), null));
            return this;
        }

        /** A query or creation: its result is recorded under the label (and names a new element). */
        B q(String as, String op, String on, Object... args) {
            steps.add(new Step(op, on, norm(Arrays.asList(args)), as));
            return this;
        }

        /** Creation of a named element: new<Class> with the name as label. */
        B mk(String name, String op, Object... args) {
            return q(name, op, null, args);
        }

        B all(B other) {
            steps.addAll(other.steps);
            return this;
        }

        /** A layerless node of the graph with a size. */
        B node(String name, String graph, double w, double h) {
            return mk(name, "newLNode", graph).c("layerlessAdd", graph, name).c("setSize", name, w, h);
        }

        /** A port of a node: size, position, then side (the side computes the default anchor from the size). */
        B port(String name, String node, String side, double x, double y, double w, double h) {
            return mk(name, "newLPort").c("setSize", name, w, h).c("setPosition", name, x, y).c("setNode", name, node)
                    .c("setSide", name, side);
        }

        /** A label of a node, port or edge with a position and a size. */
        B label(String name, String owner, String text, double x, double y, double w, double h) {
            return mk(name, "newLLabel", text).c("labelsAdd", owner, name).c("setPosition", name, x, y)
                    .c("setSize", name, w, h);
        }

        B edge(String name, String source, String target) {
            return mk(name, "newLEdge").c("setSource", name, source).c("setTarget", name, target);
        }

        B prop(String on, String id, Object c4) {
            return c("setProperty", on, id, c4);
        }

    }

    static List<Object> norm(List<?> in) {
        List<Object> out = new ArrayList<>();
        for (Object o : in) {
            out.add(normOne(o));
        }
        return out;
    }

    static Object normOne(Object o) {
        if (o instanceof Double d) {
            return hex(d);
        } else if (o instanceof List<?> l) {
            return norm(l);
        } else if (o instanceof Map<?, ?> m) {
            Map<String, Object> r = new LinkedHashMap<>();
            m.forEach((k, v) -> r.put((String) k, normOne(v)));
            return r;
        } else if (o instanceof Long || o instanceof Short || o instanceof Byte) {
            return ((Number) o).intValue();
        }
        return o;
    }

    static Object fromJson(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return null;
        } else if (e.isJsonPrimitive()) {
            JsonPrimitive p = e.getAsJsonPrimitive();
            if (p.isBoolean()) {
                return p.getAsBoolean();
            }
            return p.isNumber() ? (Object) p.getAsInt() : p.getAsString();
        } else if (e.isJsonArray()) {
            List<Object> l = new ArrayList<>();
            for (JsonElement x : e.getAsJsonArray()) {
                l.add(fromJson(x));
            }
            return l;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> x : e.getAsJsonObject().entrySet()) {
            m.put(x.getKey(), fromJson(x.getValue()));
        }
        return m;
    }
}
