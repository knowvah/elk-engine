// SPDX-License-Identifier: EPL-2.0
// Helper 2 of 4 of the recorder tools/vectors/ForceVectors.java (issue #143):
// the engine run and the stepwise driver.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;
import java.util.concurrent.*;
import org.eclipse.elk.alg.common.NodeMicroLayout;
import org.eclipse.elk.alg.force.ComponentsProcessor;
import org.eclipse.elk.alg.force.ElkGraphImporter;
import org.eclipse.elk.alg.force.ForceLayoutProvider;
import org.eclipse.elk.alg.force.graph.FBendpoint;
import org.eclipse.elk.alg.force.graph.FGraph;
import org.eclipse.elk.alg.force.graph.FParticle;
import org.eclipse.elk.alg.force.model.AbstractForceModel;
import org.eclipse.elk.alg.force.options.ForceModelStrategy;
import org.eclipse.elk.alg.force.options.ForceOptions;
import org.eclipse.elk.alg.force.options.InternalProperties;
import org.eclipse.elk.alg.force.options.StressOptions;
import org.eclipse.elk.alg.force.stress.StressMajorization;
import org.eclipse.elk.core.RecursiveGraphLayoutEngine;
import org.eclipse.elk.core.data.LayoutAlgorithmResolver;
import org.eclipse.elk.core.math.KVector;
import org.eclipse.elk.core.util.BasicProgressMonitor;
import org.eclipse.elk.core.util.ElkUtil;
import org.eclipse.elk.core.util.IElkProgressMonitor;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class ForceVectorsRun extends ForceVectorsBase {

    // ------------------------------------------------------------------------------------------------------------
    // Runs

    static Outcome run(Kind kind, ElkNode graph, boolean stops) {
        try {
            if (!stops) {
                new RecursiveGraphLayoutEngine().layout(graph, new BasicProgressMonitor());
                String d = ForceVectorsDump.elkDump(graph);
                return new Outcome(false, d, d, Set.of());
            }
            return kind == Kind.FORCE ? new Driver(graph).force() : new Driver(graph).stress();
        } catch (RuntimeException e) {
            StackTraceElement frame = elkFrame(e);
            if (frame == null) {
                throw e;
            }
            StringBuilder sb = new StringBuilder("{\"throws\": {\"class\": ");
            ForceVectorsShapes.str(sb, e.getClass().getName());
            sb.append(", \"message\": ");
            ForceVectorsShapes.str(sb, e.getMessage());
            sb.append(", \"frame\": ");
            ForceVectorsShapes.str(sb, frame.getFileName() + ":" + frame.getLineNumber());
            sb.append("}}");
            return new Outcome(true, sb.toString(), null, Set.of());
        }
    }

    /** The first org.eclipse.elk frame of an exception thrown while ELK code runs (before any frame of this program), or null. */
    static StackTraceElement elkFrame(RuntimeException e) {
        if (e instanceof ForceVectors.Bug) {
            return null;
        }
        for (StackTraceElement f : e.getStackTrace()) {
            if (f.getClassName().startsWith("ForceVectors")) {
                return null;
            }
            if (f.getClassName().startsWith("org.eclipse.elk.")) {
                return f;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------
    // The reflective drive of the providers

    static Object invoke(Method m, Object target, Object... args) {
        try {
            return m.invoke(target, args);
        } catch (InvocationTargetException e) {
            if (e.getCause() instanceof RuntimeException re) {
                throw re;
            }
            throw new ForceVectors.Bug("checked exception from " + m + ": " + e.getCause());
        } catch (IllegalAccessException e) {
            throw new ForceVectors.Bug("cannot call " + m + ": " + e);
        }
    }

    static Method method(Class<?> c, String name, Class<?>... types) {
        for (Class<?> k = c; k != null; k = k.getSuperclass()) {
            try {
                Method m = k.getDeclaredMethod(name, types);
                m.setAccessible(true);
                return m;
            } catch (NoSuchMethodException e) {
                // try the superclass
            }
        }
        throw new ForceVectors.Bug("no method " + name + " in " + c);
    }

    static Object field(Object o, String name) {
        for (Class<?> k = o.getClass(); k != null; k = k.getSuperclass()) {
            try {
                Field f = k.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(o);
            } catch (NoSuchFieldException e) {
                // try the superclass
            } catch (IllegalAccessException e) {
                throw new ForceVectors.Bug("cannot read " + name + ": " + e);
            }
        }
        throw new ForceVectors.Bug("no field " + name + " in " + o.getClass());
    }

    /** One drive of a provider: collects the stops in order. */
    static final class Driver {
        final ElkNode graph;
        final List<String> steps = new ArrayList<>();
        final List<String> stops = new ArrayList<>();
        final Set<String> tags = new TreeSet<>();

        Driver(ElkNode graph) {
            this.graph = graph;
        }

        void stop(String step, Integer component, String body) {
            steps.add(step);
            stops.add("{\"step\": \"" + step + "\", \"component\": " + (component == null ? "null" : component.toString()) + ", "
                    + body + "}");
        }

        Outcome finish() {
            StringBuilder sb = new StringBuilder("{\"steps\": [");
            for (int i = 0; i < steps.size(); i++) {
                sb.append(i == 0 ? "" : ", ").append('"').append(steps.get(i)).append('"');
            }
            sb.append("], \"stops\": [\n").append(String.join(",\n", stops)).append("\n]}");
            return new Outcome(false, sb.toString().replace("\n", ""), ForceVectorsDump.elkDump(graph), tags);
        }

        /** What RecursiveGraphLayoutEngine.layout does before any provider runs (RecursiveGraphLayoutEngine.java:105-106): the
         * LayoutAlgorithmResolver sets RESOLVED_ALGORITHM on every node. The property lookups of the providers see it: without
         * it a stress row ends with padding 12 instead of 50 (NodeMicroLayout writes the CoreOptions default 12 as an explicit
         * root padding where the engine's context yields 50). */
        void resolve() {
            ElkUtil.applyVisitors(graph, new LayoutAlgorithmResolver());
        }

        /** The engine run of a pristine copy of the input is the reference the drive must reproduce bit for bit. */
        void checkAgainstEngine(ElkNode pristine) {
            new RecursiveGraphLayoutEngine().layout(pristine, new BasicProgressMonitor());
            String expected = ForceVectorsDump.elkDump(pristine), actual = ForceVectorsDump.elkDump(graph);
            if (!expected.equals(actual)) {
                throw new ForceVectors.Bug("the reflective drive ends differently from the engine run:\n" + actual + "\n" + expected);
            }
        }

        // ---- force: the body of ForceLayoutProvider.layout, one step at a time (F/ForceLayoutProvider.java:41-71)

        Outcome force() {
            ElkNode pristine = ElkGraphJson.forGraph(ForceVectorsShapes.export(graph)).toElk();
            resolve();
            ForceLayoutProvider provider = new ForceLayoutProvider();
            if (!graph.getProperty(ForceOptions.OMIT_NODE_MICRO_LAYOUT)) {
                NodeMicroLayout.forGraph(graph).execute();
            }
            ElkGraphImporter importer = new ElkGraphImporter();
            FGraph fgraph = importer.importGraph(graph);
            stop("import", null, "\"state\": " + ForceVectorsDump.fdump(fgraph, false));
            invoke(method(ForceLayoutProvider.class, "setOptions", FGraph.class, ElkNode.class), provider, fgraph, graph);
            invoke(method(ForceLayoutProvider.class, "updateModel", ForceModelStrategy.class), provider,
                    fgraph.getProperty(ForceOptions.MODEL));
            AbstractForceModel model = (AbstractForceModel) field(provider, "forceModel");
            ComponentsProcessor processor = new ComponentsProcessor();
            List<FGraph> components = processor.split(fgraph);
            if (components.size() > 1) {
                tags.add("split>1");
            } else {
                tags.add("split=1");
            }
            List<String> parts = new ArrayList<>();
            for (FGraph c : components) {
                parts.add(ForceVectorsDump.fdump(c, false));
            }
            stop("split", null, "\"model\": " + ForceVectorsShapes.q(model.getClass().getSimpleName()) + ", \"randomPeek\": "
                    + ForceVectorsDump.peek(fgraph.getProperty(InternalProperties.RANDOM)) + ", \"components\": [" + String.join(", ", parts) + "]");
            for (int k = 0; k < components.size(); k++) {
                forceComponent(model, components.get(k), k);
            }
            FGraph result = processor.recombine(components);
            tags.add(components.size() > 1 ? "recombine>1" : "recombine=1");
            stop("recombine", null, recombineBody(components, result, false));
            importer.applyLayout(result);
            stop("applyLayout", null, "\"elk\": " + ForceVectorsDump.elkDump(graph));
            checkAgainstEngine(pristine);
            return finish();
        }

        /** The loop body of AbstractForceModel.layout (F/model/AbstractForceModel.java:101-127), driven by reflection. */
        void forceComponent(AbstractForceModel model, FGraph comp, int k) {
            Method initialize = method(model.getClass(), "initialize", FGraph.class);
            Method more = method(model.getClass(), "moreIterations", int.class);
            Method done = method(model.getClass(), "iterationDone");
            Method calc = method(model.getClass(), "calcDisplacement", FParticle.class, FParticle.class);
            invoke(initialize, model, comp);
            stop("initialize", k, "\"iteration\": 0, \"state\": " + ForceVectorsDump.fdump(comp, false) + ", \"model\": " + ForceVectorsDump.modelDump(model));
            double dispBound = (Double) field(model, "dispBound");
            int iterations = 0;
            while ((Boolean) invoke(more, model, iterations)) {
                invoke(done, model);
                for (FParticle v : comp.getParticles()) {
                    for (FParticle u : comp.getParticles()) {
                        if (u != v) {
                            tagSamePosition(u, v);
                            KVector displacement = (KVector) invoke(calc, model, u, v);
                            if (displacement != null) {
                                v.getDisplacement().add(displacement);
                            }
                        }
                    }
                }
                for (FParticle v : comp.getParticles()) {
                    KVector d = v.getDisplacement();
                    d.bound(-dispBound, -dispBound, dispBound, dispBound);
                    v.getPosition().add(d);
                    d.reset();
                }
                iterations++;
                if (iterations == 1 || iterations == 2 || iterations == 10) {
                    stop("iteration" + iterations, k, iterationBody(model, comp, iterations));
                }
            }
            stop("iterationLast", k, iterationBody(model, comp, iterations));
            tags.add("iterations" + (iterations == 0 ? "=0" : iterations < 10 ? "<10" : ">=10"));
        }

        String iterationBody(AbstractForceModel model, FGraph comp, int iterations) {
            return "\"iteration\": " + iterations + ", \"state\": " + ForceVectorsDump.fdump(comp, false) + ", \"model\": " + ForceVectorsDump.modelDump(model);
        }

        /** Which arm of AbstractForceModel.avoidSamePosition (F/model/AbstractForceModel.java:174-201) the pair will take. */
        void tagSamePosition(FParticle u, FParticle v) {
            KVector pu = u.getPosition(), pv = v.getPosition();
            if (pu.x - pv.x == 0 && pu.y - pv.y == 0) {
                tags.add(u instanceof FBendpoint && v instanceof FBendpoint ? "avoidSamePosition:bendpoints"
                        : "avoidSamePosition:wiggle");
            }
        }

        // ---- stress: the body of StressLayoutProvider.layout (F/stress/StressLayoutProvider.java:46-85)

        Outcome stress() {
            ElkNode pristine = ElkGraphJson.forGraph(ForceVectorsShapes.export(graph)).toElk();
            resolve();
            if (!graph.getProperty(StressOptions.INTERACTIVE)) {
                IElkProgressMonitor monitor = new BasicProgressMonitor();
                monitor.begin("ELK Stress", 1);
                new ForceLayoutProvider().layout(graph, monitor.subTask(1));
                stop("forcePass", null, "\"elk\": " + ForceVectorsDump.elkDump(graph));
            } else {
                if (!graph.getProperty(StressOptions.OMIT_NODE_MICRO_LAYOUT)) {
                    NodeMicroLayout.forGraph(graph).execute();
                }
                stop("microLayout", null, "\"elk\": " + ForceVectorsDump.elkDump(graph));
            }
            ElkGraphImporter importer = new ElkGraphImporter();
            FGraph fgraph = importer.importGraph(graph);
            stop("import", null, "\"state\": " + ForceVectorsDump.fdump(fgraph, true));
            ComponentsProcessor processor = new ComponentsProcessor();
            List<FGraph> components = processor.split(fgraph);
            tags.add(components.size() > 1 ? "split>1" : "split=1");
            List<String> parts = new ArrayList<>();
            for (FGraph c : components) {
                parts.add(ForceVectorsDump.fdump(c, true));
            }
            stop("split", null, "\"components\": [" + String.join(", ", parts) + "]");
            StressMajorization majorization = new StressMajorization();
            for (int k = 0; k < components.size(); k++) {
                FGraph sub = components.get(k);
                if (sub.getNodes().size() <= 1) {
                    tags.add("stress:skippedComponent");
                    continue;
                }
                majorization.initialize(sub);
                stop("initialize", k, "\"state\": " + ForceVectorsDump.fdump(sub, true) + ", \"stress\": " + ForceVectorsDump.stressDump(majorization, true));
                majorization.execute();
                stop("execute", k, "\"state\": " + ForceVectorsDump.fdump(sub, true) + ", \"stress\": " + ForceVectorsDump.stressDump(majorization, false));
                sub.getLabels().forEach(label -> label.refreshPosition());
                stop("labelRefresh", k, "\"state\": " + ForceVectorsDump.fdump(sub, true));
            }
            FGraph result = processor.recombine(components);
            tags.add(components.size() > 1 ? "recombine>1" : "recombine=1");
            stop("recombine", null, recombineBody(components, result, true));
            importer.applyLayout(result);
            stop("applyLayout", null, "\"elk\": " + ForceVectorsDump.elkDump(graph));
            checkAgainstEngine(pristine);
            return finish();
        }
    }

    static String recombineBody(List<FGraph> components, FGraph result, boolean stress) {
        List<String> parts = new ArrayList<>();
        for (FGraph c : components) {
            KVector ul = c.getProperty(InternalProperties.BB_UPLEFT), lr = c.getProperty(InternalProperties.BB_LOWRIGHT);
            parts.add("{\"first\": " + (c.getNodes().isEmpty() ? "null" : ForceVectorsShapes.q(ForceVectorsDump.nameOf(c.getNodes().get(0)))) + ", \"nodes\": "
                    + c.getNodes().size() + ", \"prio\": " + c.getProperty(ForceOptions.PRIORITY) + ", \"bbUpLeft\": "
                    + (ul == null ? "null" : ForceVectorsDump.vec(ul)) + ", \"bbLowRight\": " + (lr == null ? "null" : ForceVectorsDump.vec(lr)) + "}");
        }
        return "\"components\": [" + String.join(", ", parts) + "], \"result\": " + ForceVectorsDump.fdump(result, stress);
    }
}
