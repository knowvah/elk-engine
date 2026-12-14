// SPDX-License-Identifier: EPL-2.0
// Helper 5 of 6 of the recorder tools/vectors/LayeredOrderVectors.java (issue #156):
// the group arm search, the six order rows of issue #59.
// The helpers are one chain of superclasses in the order of the former single file; this one was added after the
// split, so that LayeredOrderVectorsScenarios (over 500 lines) does not grow. The header of the entry file says why
// they are a chain, what a helper names without a qualifier, and how the program is built and run.

import java.util.*;
import org.eclipse.elk.alg.layered.options.OrderingStrategy;

abstract class LayeredOrderVectorsArmSearch extends LayeredOrderVectorsScenarios {

    // ---- group arm search (issue #59, plans/layered-arm-search T5): the six order candidates of tools/arm-search/model-order and
    // tools/arm-search/barycenter (candidates.json; generate.ts there derives each graph from the guard of the arm it reaches), with the
    // candidates' steps. A scenarios row runs the plan prefix of its graph; a sites row builds state no layout produces (a hand-placed
    // layering against the edges, the model order strategy set after the import, SORT_BY_INPUT_ORDER_OF_MODEL run twice). The rows with
    // a layers step have ten imported nodes (isolated fillers): no full dump. Arms per row: test/helpers/layered-order-search-arms.json.

    static final String ARM_0 = """
{"id":"root","layoutOptions":{"considerModelOrder.strategy":"NODES_AND_EDGES"},"children":[{"id":"a","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE","considerModelOrder.noModelOrder":"true"},"ports":[{"id":"a.p0","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"a.p1","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]},{"id":"b","width":30,"height":30},{"id":"c","width":30,"height":30}],"edges":[{"id":"e0","sources":["b"],"targets":["c"]}]}""";
    static final String ARM_1 = """
{"id":"root","layoutOptions":{"considerModelOrder.strategy":"NODES_AND_EDGES"},"children":[{"id":"s","width":30,"height":30},{"id":"x","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"x.p0","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"x.p1","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"x.p2","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"x.p3","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]},{"id":"y","width":30,"height":30},{"id":"z","width":30,"height":30},{"id":"u","width":30,"height":30},{"id":"f0","width":30,"height":30},{"id":"f1","width":30,"height":30},{"id":"f2","width":30,"height":30},{"id":"f3","width":30,"height":30},{"id":"f4","width":30,"height":30}],"edges":[{"id":"e0","sources":["s"],"targets":["x.p0"]},{"id":"e1","sources":["x.p1"],"targets":["y"]},{"id":"e2","sources":["x.p2"],"targets":["z"]},{"id":"e3","sources":["x.p3"],"targets":["u"]}]}""";
    static final String ARM_2 = """
{"id":"root","layoutOptions":{"considerModelOrder.strategy":"NODES_AND_EDGES"},"children":[{"id":"a","width":30,"height":30},{"id":"b","width":30,"height":30},{"id":"x","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"x.p0","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"x.p1","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]},{"id":"s1","width":30,"height":30},{"id":"s2","width":30,"height":30},{"id":"f0","width":30,"height":30},{"id":"f1","width":30,"height":30},{"id":"f2","width":30,"height":30},{"id":"f3","width":30,"height":30},{"id":"f4","width":30,"height":30}],"edges":[{"id":"e0","sources":["a"],"targets":["b"]},{"id":"e1","sources":["b"],"targets":["x"]},{"id":"e2","sources":["s1"],"targets":["x.p0"]},{"id":"e3","sources":["s2"],"targets":["x.p1"]}]}""";
    static final String ARM_3 = """
{"id":"root","layoutOptions":{"considerModelOrder.strategy":"NODES_AND_EDGES"},"children":[{"id":"t","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"t.p0","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"t.p1","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]},{"id":"w","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"w.p0","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}},{"id":"w.p1","width":4,"height":4,"layoutOptions":{"port.side":"WEST"}}]},{"id":"f0","width":30,"height":30},{"id":"f1","width":30,"height":30},{"id":"f2","width":30,"height":30},{"id":"f3","width":30,"height":30},{"id":"f4","width":30,"height":30},{"id":"f5","width":30,"height":30},{"id":"f6","width":30,"height":30},{"id":"f7","width":30,"height":30}],"edges":[{"id":"e0","sources":["w.p0"],"targets":["t.p0"]},{"id":"e1","sources":["w.p1"],"targets":["t.p1"]}]}""";
    static final String ARM_4 = """
{"id":"root","children":[{"id":"T","width":300,"height":200,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"T.p0","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"T.p1","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}],"children":[{"id":"c","width":30,"height":30,"layoutOptions":{"portConstraints":"FIXED_SIDE"},"ports":[{"id":"c.p0","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}},{"id":"c.p1","width":4,"height":4,"layoutOptions":{"port.side":"EAST"}}]},{"id":"f0","width":30,"height":30},{"id":"f1","width":30,"height":30},{"id":"f2","width":30,"height":30},{"id":"f3","width":30,"height":30},{"id":"f4","width":30,"height":30},{"id":"f5","width":30,"height":30},{"id":"f6","width":30,"height":30}],"edges":[{"id":"e0","sources":["c.p0"],"targets":["T.p0"]},{"id":"e1","sources":["c.p1"],"targets":["T.p1"]}]}]}""";
    static final String ARM_5 = """
{"id":"root","layoutOptions":{"org.eclipse.elk.layered.crossingMinimization.semiInteractive":"true","org.eclipse.elk.layered.considerModelOrder.strategy":"NODES_AND_EDGES","org.eclipse.elk.separateConnectedComponents":"false","org.eclipse.elk.randomSeed":"1"},"children":[{"id":"u2","width":30,"height":30},{"id":"u1","width":30,"height":30},{"id":"p","width":30,"height":30,"layoutOptions":{"org.eclipse.elk.position":"(0.0,0.0)"}},{"id":"x","width":30,"height":30,"layoutOptions":{"org.eclipse.elk.position":"(0.0,20.0)"}},{"id":"g","width":30,"height":30,"layoutOptions":{"org.eclipse.elk.position":"(0.0,10.0)"}},{"id":"w","width":30,"height":30}],"edges":[{"id":"e0","sources":["u2"],"targets":["g"]},{"id":"e1","sources":["u1"],"targets":["p"]},{"id":"e2","sources":["x"],"targets":["w"]},{"id":"e3","sources":["p"],"targets":["w"]},{"id":"e4","sources":["g"],"targets":["w"]}]}""";

    /** normalise, then the plan prefix of a graph up to the layering, the three layer-constraint members of 7b included. */
    static Sc armPlanPrefix(Sc s) {
        s.norm().procs("EDGE_AND_LAYER_CONSTRAINT_EDGE_REVERSER");
        s.st.add(phase(P1, "GREEDY"));
        s.procs("LAYER_CONSTRAINT_PREPROCESSOR");
        s.st.add(phase(P2, "NETWORK_SIMPLEX"));
        return s.procs("LAYER_CONSTRAINT_POSTPROCESSOR");
    }

    // Code review: armSearchScenarios() appends to the static SCENARIOS that scenarioSpecs() sets, so it must run after it.
    // Revisit if the call order in the sweep changes or a second caller appears.
    static void armSearchScenarios() {
        String nc = "sites/ModelOrderNodeComparator/", pc = "sites/ModelOrderPortComparator/";
        armPlanPrefix(sc("ModelOrderPortComparator/noModelOrderPorts", ARM_0)).procs(LES, PSP, IPP, PLS, SBI).done();
        armPlanPrefix(sc(nc + "sourceThenTargetFeedback", ARM_1)).procs(LES, PSP, IPP, PLS, SBI, SBI).done();
        sc(nc + "targetFeedbackPair", ARM_2).norm().layers(List.of("g0/n0"), List.of("g0/n1"), List.of("g0/n2"), List.of("g0/n3", "g0/n4"))
                .procs(LES, PSP, IPP, PLS, SBI).done();
        sc(pc + "westLongEdgeSources", ARM_3).norm().layers(List.of("g0/n0"), List.of("g0/n1")).procs(LES, PSP, IPP, PLS, SBI).done();
        armPlanPrefix(sc(pc + "edgesWithoutModelOrder", ARM_4).target("T")
                .set("g0", "CONSIDER_MODEL_ORDER_STRATEGY", E("OrderingStrategy", OrderingStrategy.NODES_AND_EDGES)))
                        .procs(HPC, LES, PSP, IPP, PLS, SBI).done();
        sc("ForsterConstraintResolver/equalFloatBarycenter", ARM_5).base().procs(SIC, LES, PSP, PLS, SBI).p3("LAYER_SWEEP").done();
    }
}
