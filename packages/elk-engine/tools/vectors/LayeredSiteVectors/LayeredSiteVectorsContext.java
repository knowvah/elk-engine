// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// the context, classes and properties known by name, the arguments, the op table and interpreter.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import org.eclipse.elk.alg.layered.graph.LEdge;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LGraphElement;
import org.eclipse.elk.alg.layered.graph.LLabel;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.LPort;
import org.eclipse.elk.alg.layered.graph.Layer;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.math.KVectorChain;
import org.eclipse.elk.core.math.Spacing;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.core.options.Direction;
import org.eclipse.elk.core.options.LabelSide;
import org.eclipse.elk.core.options.PortConstraints;
import org.eclipse.elk.core.options.PortSide;
import org.eclipse.elk.core.util.IndividualSpacings;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.properties.IProperty;
import org.eclipse.elk.graph.properties.IPropertyHolder;

abstract class LayeredSiteVectorsContext extends LayeredSiteVectorsEncoding {

    // ------------------------------------------------------------------------------------------------------------
    // Context: names

    static final String[] KINDS = {"g", "n", "p", "e", "l", "layer", "o"};

    static final class Ctx {
        final Map<String, Object> names = new LinkedHashMap<>();
        final Map<Object, String> paths = new IdentityHashMap<>();
        final Map<String, Integer> counters = new HashMap<>();
        final Encoder enc = new Encoder(paths, true, false);

        Ctx() {
            enc.namer = this::pathOf;
        }

        String bind(Object o, String name) {
            Object taken = names.get(name);
            if (taken != null && taken != o) {
                throw new LayeredSiteVectors.Bug("name " + name + " is already bound");
            }
            String had = paths.get(o);
            if (had != null && !had.equals(name)) {
                throw new LayeredSiteVectors.Bug("object already named " + had + ", cannot rename to " + name);
            }
            names.put(name, o);
            paths.put(o, name);
            return name;
        }

        void bindAll(Map<Object, String> dumped) {
            dumped.forEach(this::bind);
        }

        Object get(String name) {
            Object o = names.get(name);
            if (o == null) {
                throw new LayeredSiteVectors.Bug("unknown name " + name);
            }
            return o;
        }

        <T> T as(Class<T> k, Object o, String what) {
            if (o != null && !k.isInstance(o)) {
                throw new LayeredSiteVectors.Bug(what + " is a " + o.getClass().getName() + ", not a " + k.getSimpleName());
            }
            return k.cast(o);
        }

        static String kindOf(Object o) {
            if (o instanceof LGraph) {
                return "g";
            } else if (o instanceof LNode) {
                return "n";
            } else if (o instanceof LPort) {
                return "p";
            } else if (o instanceof LEdge) {
                return "e";
            } else if (o instanceof LLabel) {
                return "l";
            }
            return o instanceof Layer ? "layer" : "o";
        }

        /** The name of o; an object met for the first time is named x/<kind><k>, k counting the auto names of the kind. */
        String pathOf(Object o) {
            String p = paths.get(o);
            if (p != null) {
                return p;
            }
            String kind = kindOf(o);
            String name;
            do {
                int k = counters.merge(kind, 1, Integer::sum) - 1;
                name = AUTO + kind + k;
            } while (names.containsKey(name));
            return bind(o, name);
        }

        /** The result of a step: a Handle, or the element a new<Class> op returns, is named by the step's label (an alias when it already has a name). */
        Object result(String op, Object v, String as) {
            Object target = v instanceof Handle h ? h.target() : v;
            boolean nameable = v instanceof Handle || (v instanceof LGraphElement && op.startsWith("new"));
            if (nameable && target != null && as != null) {
                if (!paths.containsKey(target)) {
                    bind(target, as);
                } else if (names.putIfAbsent(as, target) != null && names.get(as) != target) {
                    throw new LayeredSiteVectors.Bug("name " + as + " is already bound");
                }
            }
            return value(v);
        }

        Object value(Object v) {
            if (v == null || v instanceof Boolean || v instanceof Integer || v instanceof String || v instanceof Raw
                    || v instanceof Long) {
                return v;
            } else if (v instanceof Double d) {
                return hex(d);
            } else if (v instanceof Enum<?> e) {
                return e.name();
            } else if (v instanceof Handle h) {
                return refOf(h.target());
            } else if (v instanceof LGraphElement) {
                return refOf(v);
            } else if (v instanceof KVector k) {
                return pair(k);
            } else if (v instanceof Spacing s) {
                return quad(s.top, s.right, s.bottom, s.left);
            } else if (v instanceof Map<?, ?> m) {
                Map<String, Object> r = new LinkedHashMap<>();
                m.forEach((k, x) -> r.put((String) k, value(x)));
                return r;
            } else if (v instanceof Iterable<?> it) {
                List<Object> r = new ArrayList<>();
                it.forEach(x -> r.add(value(x)));
                return r;
            } else if (v instanceof Object[] arr) {
                List<Object> r = new ArrayList<>();
                for (Object x : arr) {
                    r.add(value(x));
                }
                return r;
            }
            return refOf(v);
        }

        Object refOf(Object o) {
            if (o == null) {
                return null;
            }
            if (isAdapter(o)) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("adapter", pathOf(o));
                m.put("of", pathOf(adapted(o)));
                return m;
            }
            return pathOf(o);
        }

        // ---- property values ----

        Object decode(Object v) {
            if (v == null) {
                return null;
            }
            if (v instanceof List<?> l) {
                List<Object> r = new ArrayList<>();
                l.forEach(x -> r.add(decode(x)));
                return r;
            }
            Map<?, ?> m = (Map<?, ?>) v;
            if (m.containsKey("ref")) {
                return get((String) m.get("ref"));
            }
            String t = (String) m.get("t");
            switch (t) {
                case "bool", "int", "string":
                    return m.get("v");
                case "double":
                    return LayeredSiteVectorsRows.parseDoubleArg("double value", (String) m.get("v"));
                case "enum":
                    return enumConstant((String) m.get("c"), (String) m.get("n"));
                case "set":
                    return enumSet((String) m.get("c"), (List<?>) m.get("items"));
                case "chain":
                    KVectorChain chain = new KVectorChain();
                    for (Object p : (List<?>) m.get("v")) {
                        chain.add(vector(p));
                    }
                    return chain;
                case "vector":
                    return vector(m.get("v"));
                case "individualSpacings":
                    IndividualSpacings spacings = new IndividualSpacings();
                    ((Map<?, ?>) m.get("v")).forEach((id, x) -> setProperty(spacings, (String) id, decode(x)));
                    return spacings;
                default:
                    throw new LayeredSiteVectors.Bug("unknown value type " + t);
            }
        }

        @SuppressWarnings({"unchecked", "rawtypes"})
        Object enumSet(String typeName, List<?> items) {
            Class<?> k = enumClass(typeName);
            EnumSet set = EnumSet.noneOf((Class) k);
            for (Object n : items) {
                set.add(Enum.valueOf((Class) k, (String) n));
            }
            return set;
        }
    }

    static boolean isAdapter(Object o) {
        return o.getClass().getName().startsWith("org.eclipse.elk.alg.layered.graph.LGraphAdapters$")
                && !(o instanceof Comparator);
    }

    static Object adapted(Object adapter) {
        for (Class<?> k = adapter.getClass(); k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField("element");
                f.setAccessible(true);
                return f.get(adapter);
            } catch (NoSuchFieldException e) {
                continue;
            } catch (IllegalAccessException e) {
                throw new LayeredSiteVectors.Bug("cannot read the adapted element: " + e);
            }
        }
        throw new LayeredSiteVectors.Bug("no element field on " + adapter.getClass().getName());
    }

    static KVector vector(Object pair) {
        List<?> l = (List<?>) pair;
        return new KVector(unhex((String) l.get(0)), unhex((String) l.get(1)));
    }

    static double unhex(String h) {
        return Double.longBitsToDouble(Long.parseUnsignedLong(h, 16));
    }

    // ------------------------------------------------------------------------------------------------------------
    // Classes, enums and properties known by name

    static final Map<String, Class<?>> ENUM_TYPES = new TreeMap<>();
    static final Map<String, IProperty<?>> PROPS = new TreeMap<>();

    static Class<?> enumClass(String typeName) {
        Class<?> k = ENUM_TYPES.get(typeName);
        if (k == null) {
            throw new LayeredSiteVectors.Bug("unknown enum type " + typeName);
        }
        return k;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    static Object enumConstant(String typeName, String name) {
        return Enum.valueOf((Class) enumClass(typeName), name);
    }

    static IProperty<?> property(String id) {
        IProperty<?> p = PROPS.get(id);
        if (p == null) {
            throw new LayeredSiteVectors.Bug("unknown property " + id);
        }
        return p;
    }

    @SuppressWarnings("unchecked")
    static void setProperty(IPropertyHolder holder, String id, Object value) {
        holder.setProperty((IProperty<Object>) property(id), value);
    }

    static void discoverProperties() {
        for (Class<?> k : List.of(CoreOptions.class, LayeredOptions.class, InternalProperties.class,
                LabelManagementOptions.class, LabelSide.class,
                org.eclipse.elk.alg.layered.intermediate.LabelDummySwitcher.class)) {
            for (Field f : k.getFields()) {
                if (Modifier.isStatic(f.getModifiers()) && IProperty.class.isAssignableFrom(f.getType())) {
                    try {
                        IProperty<?> p = (IProperty<?>) f.get(null);
                        PROPS.putIfAbsent(p.getId(), p); // equal ids are equal properties (Property.equals)
                    } catch (IllegalAccessException e) {
                        throw new LayeredSiteVectors.Bug("cannot read " + f);
                    }
                }
            }
        }
    }

    /** Binary names of every class in the jar holding anchor whose entry path starts with the prefix, sorted. */
    static List<String> classNames(Class<?> anchor, String prefix) throws IOException, URISyntaxException {
        Path jar = Path.of(anchor.getProtectionDomain().getCodeSource().getLocation().toURI());
        List<String> names = new ArrayList<>();
        try (JarFile jf = new JarFile(jar.toFile())) {
            for (JarEntry e : Collections.list(jf.entries())) {
                String n = e.getName();
                if (n.endsWith(".class") && n.startsWith(prefix) && !n.contains("module-info")) {
                    names.add(n.substring(0, n.length() - ".class".length()).replace('/', '.'));
                }
            }
        }
        Collections.sort(names);
        return names;
    }

    static Class<?> load(String binaryName) throws ClassNotFoundException {
        return Class.forName(binaryName, false, LayeredSiteVectors.class.getClassLoader());
    }

    static void discoverEnums() throws Exception {
        List<String> names = new ArrayList<>(classNames(LayeredOptions.class, "org/eclipse/elk/alg/layered/"));
        names.addAll(classNames(CoreOptions.class, "org/eclipse/elk/core/options/"));
        for (String n : names) {
            Class<?> k = load(n);
            if (k.isEnum()) {
                ENUM_TYPES.putIfAbsent(typeName(k), k);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------
    // Arguments, the op table and the interpreter loop

    interface Op {
        Object run(Args a) throws Exception;
    }

    static final Map<String, Op> OPS = new LinkedHashMap<>();

    static void op(String name, Op o) {
        if (OPS.put(name, o) != null) {
            throw new IllegalStateException("duplicate op " + name);
        }
    }

    static final class Args {
        final Ctx c;
        final String on;
        final List<Object> v;

        Args(Ctx c, String on, List<Object> v) {
            this.c = c;
            this.on = on;
            this.v = v;
        }

        Object raw(int i) {
            if (i >= v.size()) {
                throw new LayeredSiteVectors.Bug("missing argument " + i);
            }
            return v.get(i);
        }

        boolean isNull(int i) {
            return i >= v.size() || v.get(i) == null;
        }

        String s(int i) {
            return (String) raw(i);
        }

        int i(int i) {
            return (Integer) raw(i);
        }

        boolean b(int i) {
            return (Boolean) raw(i);
        }

        double d(int i) {
            return unhex(s(i));
        }

        KVector vec(int i) {
            return isNull(i) ? null : vector(raw(i));
        }

        <T> T ref(int i, Class<T> k) {
            return isNull(i) ? null : c.as(k, c.get(s(i)), "argument " + i);
        }

        LGraph g(int i) {
            return ref(i, LGraph.class);
        }

        LNode n(int i) {
            return ref(i, LNode.class);
        }

        LPort p(int i) {
            return ref(i, LPort.class);
        }

        LEdge e(int i) {
            return ref(i, LEdge.class);
        }

        LLabel l(int i) {
            return ref(i, LLabel.class);
        }

        Layer y(int i) {
            return ref(i, Layer.class);
        }

        Object on() {
            if (on == null) {
                throw new LayeredSiteVectors.Bug("step has no receiver");
            }
            return c.get(on);
        }

        <T> T on(Class<T> k) {
            return c.as(k, on(), "receiver " + on);
        }

        LGraph onG() {
            return on(LGraph.class);
        }

        LNode onN() {
            return on(LNode.class);
        }

        LPort onP() {
            return on(LPort.class);
        }

        LEdge onE() {
            return on(LEdge.class);
        }

        LLabel onL() {
            return on(LLabel.class);
        }

        Layer onY() {
            return on(Layer.class);
        }

        List<Object> list(int i) {
            @SuppressWarnings("unchecked")
            List<Object> l = (List<Object>) raw(i);
            return l;
        }

        List<LNode> nodes(int i) {
            List<LNode> r = new ArrayList<>();
            list(i).forEach(x -> r.add(c.as(LNode.class, c.get((String) x), "node list item")));
            return r;
        }

        List<LEdge> edges(int i) {
            List<LEdge> r = new ArrayList<>();
            list(i).forEach(x -> r.add(c.as(LEdge.class, c.get((String) x), "edge list item")));
            return r;
        }

        PortSide side(int i) {
            return isNull(i) ? null : PortSide.valueOf(s(i));
        }

        org.eclipse.elk.alg.layered.options.PortType type(int i) {
            return isNull(i) ? null : org.eclipse.elk.alg.layered.options.PortType.valueOf(s(i));
        }

        Direction direction(int i) {
            return Direction.valueOf(s(i));
        }

        PortConstraints constraints(int i) {
            return PortConstraints.valueOf(s(i));
        }

        LNode.NodeType nodeType(int i) {
            return LNode.NodeType.valueOf(s(i));
        }

        IProperty<?> prop(int i) {
            return property(s(i));
        }
    }

    /** Records an exception thrown by ELK or the JDK as {class, message}; the message's object hashes are masked. */
    static Map<String, Object> exceptionOf(Throwable t) {
        Throwable e = t;
        while ((e instanceof InvocationTargetException || e instanceof java.lang.reflect.UndeclaredThrowableException)
                && e.getCause() != null) {
            e = e.getCause();
        }
        Map<String, Object> x = new LinkedHashMap<>();
        x.put("class", e.getClass().getSimpleName());
        x.put("message", e.getMessage() == null ? null : e.getMessage().replaceAll("@[0-9a-f]{3,}", HASH_MARK));
        return single("exception", x);
    }

    /**
     * Runs the (parsed) steps on a context that starts from the ELK root (named "elk"), or from a new LGraph named
     * g0 when elk is null; returns the label -> value map.
     */
    static Map<String, Object> run(ElkNode elk, List<Object> steps, String rowId) {
        Ctx c = new Ctx();
        if (elk == null) {
            c.bind(new LGraph(), FIRST_GRAPH);
        } else {
            c.bind(elk, ELK_ROOT);
        }
        Map<String, Object> expected = new LinkedHashMap<>();
        for (Object o : steps) {
            Map<?, ?> m = (Map<?, ?>) o;
            String name = (String) m.get("op"), on = (String) m.get("on"), as = (String) m.get("as");
            @SuppressWarnings("unchecked")
            List<Object> args = (List<Object>) m.get("args");
            Op op = OPS.get(name);
            if (op == null) {
                throw new LayeredSiteVectors.Bug(rowId + ": unknown op " + name);
            }
            if (name.startsWith("new") && as == null) {
                throw new LayeredSiteVectors.Bug(rowId + ": " + name + " needs a label (it names the element)");
            }
            Object value;
            try {
                value = c.result(name, op.run(new Args(c, on, args)), as);
            } catch (LayeredSiteVectors.Bug b) {
                throw new LayeredSiteVectors.Bug(rowId + " step " + name + " on " + on + ": " + b.getMessage());
            } catch (Exception | StackOverflowError e) {
                if (as == null) {
                    throw new LayeredSiteVectors.Bug(rowId + ": step " + name + " on " + on + " threw " + e + " but has no label");
                }
                value = exceptionOf(e);
                if (System.getProperty("site.trace") != null) {
                    System.err.println("trace: " + rowId + " " + name + " on " + on + " -> " + e);
                }
            }
            if (as != null && expected.put(as, value) != null) {
                throw new LayeredSiteVectors.Bug(rowId + ": label " + as + " used twice");
            }
        }
        return expected;
    }
}
