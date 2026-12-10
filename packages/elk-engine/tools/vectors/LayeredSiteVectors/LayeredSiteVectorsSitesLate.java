// SPDX-License-Identifier: EPL-2.0
// Helper 9 of 9 of the recorder tools/vectors/LayeredSiteVectors.java (issue #143):
// S15 non-mutating and S19-S22.
// The helpers are one chain of superclasses in the order of the former single file. The header of the entry file
// says why, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import java.util.function.Supplier;
import org.eclipse.elk.alg.layered.graph.LGraph;
import org.eclipse.elk.alg.layered.graph.LNode;
import org.eclipse.elk.alg.layered.graph.transform.ElkGraphTransformer;
import org.eclipse.elk.alg.layered.options.InternalProperties;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.data.LayoutOptionData;
import org.eclipse.elk.core.options.CoreOptions;
import org.eclipse.elk.graph.ElkNode;
import org.eclipse.elk.graph.json.ElkGraphJson;

abstract class LayeredSiteVectorsSitesLate extends LayeredSiteVectorsSitesTransform {

    // ------------------------------------------------------------------------------------------------------------
    // S15: applyLayoutNonMutating

    /** Steps that move the layerless nodes of every imported graph into one new layer per graph, plus a long-edge dummy. */
    static B layeringSteps(Supplier<ElkNode> prepare, String target) {
        ElkNode root = ElkGraphJson.forGraph(export(prepare.get())).toElk();
        LGraph imported = new ElkGraphTransformer().importGraph(importTarget(root, target));
        Dump d = new Dump(imported, true);
        B b = new B();
        int k = 0;
        for (LGraph lg : d.graphs) {
            String gp = d.paths.get(lg), layer = "layer" + k, dummy = "dummy" + k;
            k++;
            b.mk(layer, "newLayer", gp).c("layersAdd", gp, layer);
            for (LNode n : d.nodeLists.get(lg)) {
                String np = d.paths.get(n);
                b.c("setLayer", np, layer).c("layerlessRemove", gp, np);
            }
            b.mk(dummy, "newLNode", gp).c("setType", dummy, "LONG_EDGE").c("setSize", dummy, 4.0, 4.0)
                    .c("setLayer", dummy, layer);
        }
        return b;
    }

    static B nonMutatingSteps(String target, B layering) {
        B b = new B();
        b.q("graph", "importGraph", "elk", target);
        if (layering != null) {
            b.all(layering);
        }
        b.q("nm", "applyLayoutNonMutating", "g0");
        b.q("elk", "exportElk", "nm");
        return b;
    }

    static final Set<String> LAYERED_VARIANTS = Set.of("externalPorts/free-votes-inside-labels",
            "externalPorts/fixed-side-outside-labels", "hierarchy/three-levels", "hierarchy/three-levels-min-size",
            "insideSelfLoops/hierarchical-host-include-children", "misc/edge-labels", "misc/port-labels",
            "misc/bend-points-interactive", "misc/parent-node-layout-flags-root", "misc/splines-routing-and-target-offset",
            "misc/network-simplex-flexibility");

    static void s15() {
        for (TransformCase c : CASES.values()) {
            if (IMPORT_THROWS.contains(c.id())) {
                continue;
            }
            String name = c.id().substring("site/transform/".length());
            add("site/transform/nonMutating/" + name.replace('/', '-'), "ElkGraphLayoutTransferrer", c.prepare(),
                    nonMutatingSteps(c.target(), null));
            if (LAYERED_VARIANTS.contains(name)) {
                add("site/transform/nonMutating/layered-" + name.replace('/', '-'), "ElkGraphLayoutTransferrer",
                        c.prepare(), nonMutatingSteps(c.target(), layeringSteps(c.prepare(), c.target())));
            }
        }
        B bare = new B();
        bare.mk("L", "newLayer", "g0").c("layersAdd", "g0", "L");
        bare.mk("plain", "newLNode", "g0").c("setLayer", "plain", "L").c("setSize", "plain", 10.0, 10.0);
        bare.mk("longEdge", "newLNode", "g0").c("setType", "longEdge", "LONG_EDGE").c("setLayer", "longEdge", "L");
        bare.node("layerless", "g0", 5, 5);
        bare.q("nm", "applyLayoutNonMutating", "g0").q("elk", "exportElk", "nm");
        add("site/transform/nonMutating/lgraph-without-origins", "ElkGraphLayoutTransferrer", bare);
        Supplier<ElkNode> fixedLabels = elkJson(obj(jid("root"), arr("children", obj(jid("n"), dim(60, 40),
                lo(CoreOptions.PORT_LABELS_PLACEMENT, "[]"),
                arr("ports", port("pe", 60, 10, "EAST", arr("labels", label("east", 8, 0))),
                        port("pw", 0, 10, "WEST", arr("labels", label("west", -24, 0))),
                        port("pn", 20, 0, "NORTH", arr("labels", label("north", 0, -10))),
                        port("ps", 20, 40, "SOUTH", arr("labels", label("south", 0, 8))))), leaf("m", 20, 20)),
                arr("edges", edge("e1", "pe", "m"))));
        add("site/transform/nonMutating/port-labels-fixed-placement", "ElkGraphLayoutTransferrer", fixedLabels,
                nonMutatingSteps(null, null));
        String compound = "test/corpus/elkt-curated/tests/layered/port_label_placement/inside_compound_nodes_01.elkt";
        String loops = "test/corpus/elkt-curated/tickets/layered/273_insideSelfLoopsWithLabels.elkt";
        Supplier<ElkNode> compoundModel = () -> curated(compound, true), loopsModel = () -> curated(loops, false);
        add("site/transform/nonMutating/curated-inside-compound-nodes-01", "ElkGraphLayoutTransferrer", compoundModel,
                nonMutatingSteps(null, null));
        add("site/transform/nonMutating/layered-curated-inside-compound-nodes-01", "ElkGraphLayoutTransferrer",
                compoundModel, nonMutatingSteps(null, layeringSteps(compoundModel, null)));
        add("site/transform/nonMutating/curated-273-insideSelfLoopsWithLabels", "ElkGraphLayoutTransferrer", loopsModel,
                nonMutatingSteps(null, null));
        add("site/transform/nonMutating/layered-curated-273-insideSelfLoopsWithLabels", "ElkGraphLayoutTransferrer",
                loopsModel, nonMutatingSteps(null, layeringSteps(loopsModel, null)));
    }

    // ------------------------------------------------------------------------------------------------------------
    // S19: strings, origin identifiers, provider, hierarchy-aware processors

    /** toString and getDesignation of an element, and (with a non-null what) its origin identifier. */
    static void strings(B b, String name, String what) {
        b.q(name + ".toString", "toString", name).q(name + ".designation", "getDesignation", name);
        if (what != null) {
            b.q(name + ".origin", "getOriginIdentifier", name);
        }
    }

    static final String INCLUDE = "'layoutOptions':{'org.eclipse.elk.hierarchyHandling':'INCLUDE_CHILDREN'}";

    /** Ids at four nesting levels (root r, a, b, bb); labels with and without ids; an edge without ports. */
    static String originJson(String rootId) {
        return "{'id':'" + rootId + "'," + INCLUDE + ",'children':[{'id':'a'," + INCLUDE + ",'width':80,'height':60,"
                + "'labels':[{'text':'node a','width':20,'height':8}],"
                + "'ports':[{'id':'p','width':4,'height':4,'labels':[{'text':'port p','id':'pl','width':10,'height':6}]}],"
                + "'children':[{'id':'b'," + INCLUDE + ",'width':40,'height':30,'ports':[{'id':'q','width':2,'height':2}],"
                + "'labels':[{'id':'bl','text':'inner b','width':10,'height':6}],"
                + "'children':[{'id':'bb','width':10,'height':10,'ports':[{'id':'qq','width':2,'height':2,"
                + "'labels':[{'text':'deep','width':4,'height':4}]}]}]},{'id':'b2','width':10,'height':10}],"
                + "'edges':[{'id':'inner','sources':['b'],'targets':['b2'],"
                + "'labels':[{'text':'inner edge','id':'il','width':10,'height':6}]}]},"
                + "{'id':'c','width':10,'height':10}],"
                + "'edges':[{'id':'outer','sources':['a'],'targets':['c'],'labels':[{'text':'outer edge','width':10,'height':6}]},"
                + "{'id':'quiet','sources':['p'],'targets':['c']}]}";
    }

    /** Every name of the LGraph an import of the prepared graph (its target) produces, in natural name order. */
    static List<String> importedNames(Supplier<ElkNode> prepare, String target) {
        ElkNode root = ElkGraphJson.forGraph(export(prepare.get())).toElk();
        Dump d = new Dump(new ElkGraphTransformer().importGraph(importTarget(root, target)), true);
        List<String> names = new ArrayList<>(d.paths.values());
        names.sort(LayeredSiteVectors::byName);
        return names;
    }

    static void s19Origins() {
        for (String rootId : List.of("r", "")) {
            Supplier<ElkNode> prepare = elkJson(originJson(rootId));
            B b = new B();
            b.q("graph", "importGraph", "elk", (Object) null);
            for (String name : importedNames(prepare, null)) {
                strings(b, name, "origin");
            }
            add("site/strings/origin-identifiers-" + (rootId.isEmpty() ? "empty-root-id" : "root-id"), "ElkGraphTransformer",
                    prepare, b);
        }

        Supplier<ElkNode> prepare = elkJson(originJson("r"));
        B b = new B();
        b.q("graph", "importGraph", "elk", (Object) null);
        b.q("elkA", "elkFind", "elk", "a").q("elkP", "elkFind", "elk", "p").q("elkOuter", "elkFind", "elk", "outer")
                .q("elkQ", "elkFind", "elk", "q").q("elkRoot", "elkFind", "elk", "r");
        b.mk("withOriginNode", "newLNode", "g0").prop("withOriginNode", ORIGIN, ref("elkA"));
        b.mk("withOriginPort", "newLPort").prop("withOriginPort", ORIGIN, ref("elkP"));
        b.mk("withOriginEdge", "newLEdge").prop("withOriginEdge", ORIGIN, ref("elkOuter"));
        b.mk("emptyLabelWithOrigin", "newLLabelDefault").prop("emptyLabelWithOrigin", ORIGIN, ref("elkQ"));
        b.mk("textLabelWithOrigin", "newLLabel", "text wins").prop("textLabelWithOrigin", ORIGIN, ref("elkQ"));
        b.mk("nullTextLabelWithOrigin", "newLLabel", (Object) null).prop("nullTextLabelWithOrigin", ORIGIN, ref("elkA"));
        b.mk("graphWithOrigin", "newLGraph").prop("graphWithOrigin", ORIGIN, ref("elkRoot"));
        b.mk("nodeWithEmptyLabelAndOrigin", "newLNode", "g0").prop("nodeWithEmptyLabelAndOrigin", ORIGIN, ref("elkA"))
                .mk("emptyText", "newLLabelDefault").c("labelsAdd", "nodeWithEmptyLabelAndOrigin", "emptyText");
        b.mk("nodeWithLabel", "newLNode", "g0").prop("nodeWithLabel", ORIGIN, ref("elkA"))
                .mk("someText", "newLLabel", "caption").c("labelsAdd", "nodeWithLabel", "someText");
        b.mk("notElkOrigin", "newLNode", "g0").prop("notElkOrigin", ORIGIN, ref("withOriginNode"));
        b.mk("noOrigin", "newLNode", "g0");
        b.mk("portNoOrigin", "newLPort").mk("edgeNoOrigin", "newLEdge").mk("labelNoOrigin", "newLLabelDefault");
        for (String n : List.of("withOriginNode", "withOriginPort", "withOriginEdge", "emptyLabelWithOrigin",
                "textLabelWithOrigin", "nullTextLabelWithOrigin", "graphWithOrigin", "nodeWithEmptyLabelAndOrigin",
                "nodeWithLabel", "notElkOrigin", "noOrigin", "portNoOrigin", "edgeNoOrigin", "labelNoOrigin")) {
            strings(b, n, "origin");
        }
        add("site/strings/origin-set-by-steps", "ElkGraphTransformer", prepare, b);
    }

    static void s19Graph() {
        B b = layered2();
        b.q("empty", "toString", "g0");
        b.node("n1", "g0", 1, 1).node("n2", "g0", 1, 1);
        b.q("layerless", "toString", "g0");
        b.mk("loose", "newLNode", "g0").c("setLayer", "loose", "L0");
        b.q("both", "toString", "g0");
        b.c("layerlessRemove", "g0", "n1").c("layerlessRemove", "g0", "n2");
        b.q("layeredOnly", "toString", "g0");
        b.q("layer0", "toString", "L0").q("layer1", "toString", "L1");
        b.q("designation", "getDesignation", "g0").q("layerDesignation", "getDesignation", "L0");
        b.c("layersAdd", "g0", "L0");
        b.q("duplicateLayer", "toString", "g0");
        add("site/strings/lgraph", "LGraph", b);

        b = new B();
        b.mk("text", "newLLabel", "hello").mk("empty", "newLLabel", "").mk("defaultLabel", "newLLabelDefault")
                .mk("nullText", "newLLabel", (Object) null);
        for (String l : List.of("text", "empty", "defaultLabel", "nullText")) {
            b.q(l + ".text", "getText", l);
            strings(b, l, null);
        }
        add("site/strings/llabel", "LLabel", b);
    }

    static void s19Provider() {
        String flat = "{'id':'root','children':[{'id':'a','width':30,'height':20,'ports':[{'id':'ap','width':4,'height':4}]},"
                + "{'id':'b','width':30,'height':20},{'id':'c','width':30,'height':20}],"
                + "'edges':[{'id':'e1','sources':['ap'],'targets':['b']},{'id':'e2','sources':['b'],'targets':['c'],"
                + "'labels':[{'text':'lab','width':12,'height':6}]}]}";
        String nested = "{'id':'root'," + INCLUDE + ",'children':[{'id':'a','width':30,'height':20},"
                + "{'id':'g'," + INCLUDE + ",'children':[{'id':'g1','width':20,'height':20},{'id':'g2','width':20,'height':20}],"
                + "'edges':[{'id':'ge','sources':['g1'],'targets':['g2']}]}],"
                + "'edges':[{'id':'e1','sources':['a'],'targets':['g']}]}";
        for (String[] c : new String[][] {{"flat", flat, "basic"}, {"include-children", nested, "basic"},
            {"cancelled", flat, "cancelled"}, {"include-children-cancelled", nested, "cancelled"}}) {
            B b = new B();
            b.q("layout", "layout", "elk", c[2]);
            b.q("elk", "exportElk", "elk");
            add("site/provider/" + c[0], "LayeredLayoutProvider", elkJson(c[1]), b);
        }
        B b = new B();
        b.q("classes", "hierarchyAwareClasses", null);
        b.q("LayeredLayoutProvider", "isHierarchyAware", null, "LayeredLayoutProvider");
        b.q("ElkLayered", "isHierarchyAware", null, "ElkLayered");
        add("site/strings/hierarchyAware", "IHierarchyAwareLayoutProcessor", b);
    }

    static void s19() {
        s19Graph();
        s19Origins();
        s19Provider();
    }

    // ------------------------------------------------------------------------------------------------------------
    // S20-S22: enums, LayeredSpacings.OPTION_TARGET_FILTER, NodeFlexibility

    static void s20() throws Exception {
        List<Class<?>> enums = new ArrayList<>();
        for (String n : classNames(LayeredOptions.class, "org/eclipse/elk/alg/layered/options/")) {
            Class<?> k = load(n);
            if (k.isEnum() && k.getEnclosingClass() == null) {
                enums.add(k);
            }
        }
        enums.add(load("org.eclipse.elk.alg.layered.LayeredPhases"));
        enums.add(load("org.eclipse.elk.alg.layered.components.ComponentOrderingStrategy"));
        enums.add(LNode.NodeType.class);
        for (Class<?> k : enums) {
            B b = new B();
            b.q("enum", "enumInfo", null, k.getName());
            add("site/enums/" + k.getSimpleName(), "enums", b);
        }
        System.err.println("enum rows " + enums.size());
    }

    static void s21() {
        Map<String, String> bySet = new TreeMap<>();
        for (LayoutOptionData o : LayoutMetaDataService.getInstance().getOptionData()) {
            if (PROPS.containsKey(o.getId())) {
                List<String> targets = new ArrayList<>();
                o.getTargets().forEach(t -> targets.add(t.name()));
                Collections.sort(targets);
                bySet.merge(String.join("+", targets), o.getId(), (x, y) -> x.compareTo(y) <= 0 ? x : y);
            }
        }
        List<String> ids = new ArrayList<>(bySet.values());
        ids.add(id(InternalProperties.ORIGIN));
        System.err.println("target sets " + bySet.keySet());
        String[] holders = {"graph", "node", "edge", "port", "label", "layer", "plain"};
        for (String h : holders) {
            B b = layered2();
            b.node("n", "g0", 1, 1).mk("p", "newLPort").mk("e", "newLEdge").mk("l", "newLLabelDefault")
                    .mk("plain", "newPropertyHolder");
            String on = switch (h) {
                case "graph" -> "g0";
                case "node" -> "n";
                case "edge" -> "e";
                case "port" -> "p";
                case "label" -> "l";
                case "layer" -> "L0";
                default -> "plain";
            };
            for (String id : ids) {
                b.q(id, "optionTargetFilter", on, id);
            }
            add("site/layeredSpacings/targetFilter/" + h, "LayeredSpacings", b);
        }
    }

    static void s22() {
        String nodeFlex = "NodeFlexibility";
        for (String c : List.of("NONE", "PORT_POSITION", "NODE_SIZE_WHERE_SPACE_PERMITS", "NODE_SIZE")) {
            B b = new B();
            b.node("nodeWith", "g0", 1, 1).prop("nodeWith", NODE_FLEXIBILITY, E(nodeFlex, c));
            b.node("nodeWithout", "g0", 1, 1);
            b.q("withOption", "NodeFlexibility.getNodeFlexibility", null, "nodeWith");
            b.q("withoutGraphUnset", "NodeFlexibility.getNodeFlexibility", null, "nodeWithout");
            b.prop("g0", NODE_FLEXIBILITY_DEFAULT, E(nodeFlex, c));
            b.q("withoutGraphDefault", "NodeFlexibility.getNodeFlexibility", null, "nodeWithout");
            b.q("withOptionGraphDefault", "NodeFlexibility.getNodeFlexibility", null, "nodeWith");
            add("site/nodeFlexibility/" + lower(c), "NodeFlexibility", b);
        }
        B b = new B();
        b.node("n", "g0", 1, 1);
        b.q("noGraphProperties", "NodeFlexibility.getNodeFlexibility", null, "n");
        b.mk("looseWith", "newLNode", (Object) null).prop("looseWith", NODE_FLEXIBILITY, E(nodeFlex, "PORT_POSITION"));
        b.q("looseWithOption", "NodeFlexibility.getNodeFlexibility", null, "looseWith");
        add("site/nodeFlexibility/graph-without-default", "NodeFlexibility", b);
    }
}
