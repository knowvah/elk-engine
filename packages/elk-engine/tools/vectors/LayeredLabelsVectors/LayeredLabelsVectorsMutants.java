// SPDX-License-Identifier: EPL-2.0
// Helper 6 of 8 of the recorder tools/vectors/LayeredLabelsVectors.java (issue #194): the graphs of the sites rows <Class>/mutants/<n>.
// Each graph tells at least one one-edit mutant of the port, which no earlier row told from the Java, from the Java. The comment above a
// graph names the mutants by class and number (plans/solo-issues/mutants/). The graphs come from a search over random graphs and were cut
// down as far as the difference held, so they are small but have no further meaning. The search compared the port with its mutants;
// what the rows expect comes from this recorder, as for every row.

import java.util.ArrayList;
import java.util.List;

abstract class LayeredLabelsVectorsMutants extends LayeredLabelsVectorsScenarios {

    /** {row id after "sites/", kind, ELK JSON}. Kinds: "layout", "manager" (a layout with the label manager), "interactive", "stop". */
    static List<String[]> mutantGraphs() {
        List<String[]> out = new ArrayList<>();
        labelGraphs(out);
        visitorGraphs(out);
        commentGraphs(out);
        return out;
    }

    private static void labelGraphs(List<String[]> out) {
        // LabelSideSelector 169
        out.add(new String[] {"LabelSideSelector/mutants/1", "stop", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n2","width":30,"height":80,"layoutOptions":{"elk.portConstraints":"FIXED_POS"},"ports":[{"id":"p2_0","width":30,"height":1},{"id":"p2_1","width":9,"height":10}]},
          {"id":"n3","width":10,"height":80},
          {"id":"n4","width":30,"height":30}],"edges":[
          {"id":"e0","sources":["p2_1"],"targets":["n4"]},
          {"id":"e2","sources":["n3"],"targets":["p2_0"],"labels":[{"text":"e2H1","width":30,"height":20,"layoutOptions":{"elk.edgeLabels.placement":"HEAD"}}]}]}"""});
        // LabelSideSelector 195
        out.add(new String[] {"LabelSideSelector/mutants/2", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.edgeLabels.sideSelection":"SMART_UP"},"children":[
          {"id":"n3","width":70,"height":30},
          {"id":"n6","width":30,"height":30}],"edges":[
          {"id":"e10","sources":["n3"],"targets":["n6"],"layoutOptions":{"elk.edge.thickness":"5"},"labels":[{"text":"e10C1","width":30,"height":30}]}]}"""});
        // LabelSideSelector 58
        out.add(new String[] {"LabelSideSelector/mutants/3", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"DOWN"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":30,"height":30},
          {"id":"n3","width":30,"height":30}],"edges":[
          {"id":"e0","sources":["n2"],"targets":["n3"],"labels":[{"text":"e0C1","width":30,"height":30}]},
          {"id":"e3","sources":["n1"],"targets":["n3"],"labels":[{"text":"e3C1","width":30,"height":30}]},
          {"id":"e4","sources":["n2"],"targets":["n0"]}]}"""});
        // EndLabelPreprocessor 1, 50, 53
        out.add(new String[] {"EndLabelPreprocessor/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30},
          {"id":"n3","width":30,"height":30}],"edges":[
          {"id":"e2","sources":["n1"],"targets":["n3"],"layoutOptions":{"elk.edge.thickness":"-3"},"labels":[{"text":"e2T1","width":0,"height":0,"layoutOptions":{"elk.edgeLabels.placement":"TAIL"}}]}]}"""});
        // LabelDummySwitcher 151, 153
        out.add(new String[] {"LabelDummySwitcher/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.edgeLabels.centerLabelPlacementStrategy":"CENTER_LAYER","elk.layered.spacing.edgeNodeBetweenLayers":"30"},"children":[
          {"id":"n0","width":30,"height":30,"ports":[{"id":"p0_0","width":10,"height":5}]},
          {"id":"n3","width":30,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_ORDER"},"ports":[{"id":"p3_0","width":10,"height":4,"layoutOptions":{"elk.port.side":"WEST"}}]}],"edges":[
          {"id":"e4","sources":["p0_0"],"targets":["p3_0"],"labels":[{"text":"e4C1","width":5,"height":30}]},
          {"id":"e6","sources":["n3"],"targets":["n0"]}]}"""});
        // LabelDummySwitcher 11, 12
        out.add(new String[] {"LabelDummySwitcher/mutants/2", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.edgeLabels.centerLabelPlacementStrategy":"WIDEST_LAYER"},"children":[
          {"id":"n3","width":30,"height":30,"ports":[{"id":"p3_2","width":6,"height":9}]},
          {"id":"n4","width":30,"height":30},
          {"id":"n5","width":30,"height":30,"ports":[{"id":"p5_1","width":8,"height":5}]}],"edges":[
          {"id":"e1","sources":["n5"],"targets":["p3_2"],"labels":[{"text":"e1C1","width":60,"height":30,"layoutOptions":{"elk.layered.edgeLabels.centerLabelPlacementStrategy":"SPACE_EFFICIENT_LAYER"}}]},
          {"id":"e2","sources":["n3"],"targets":["n4"],"labels":[{"text":"e2C1","width":30,"height":30,"layoutOptions":{"elk.layered.edgeLabels.centerLabelPlacementStrategy":"CENTER_LAYER"}}]},
          {"id":"e3","sources":["n4"],"targets":["p5_1"],"labels":[{"text":"e3C1","width":30,"height":30}]}]}"""});
        // LabelDummySwitcher 152
        out.add(new String[] {"LabelDummySwitcher/mutants/3", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.edgeLabels.centerLabelPlacementStrategy":"CENTER_LAYER"},"children":[
          {"id":"n0","width":30,"height":20},
          {"id":"n1","width":24,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_POS"}}],"edges":[
          {"id":"e2","sources":["n1"],"targets":["n0"]},
          {"id":"e3","sources":["n0"],"targets":["n1"],"labels":[{"text":"e3C1","width":30,"height":8}]}]}"""});
        // LabelDummySwitcher 35
        out.add(new String[] {"LabelDummySwitcher/mutants/4", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.edgeLabels.centerLabelPlacementStrategy":"CENTER_LAYER"},"children":[
          {"id":"n0","width":30,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_ORDER"},"ports":[{"id":"p0_0","width":10,"height":10},{"id":"p0_1","width":3,"height":10}]},
          {"id":"n2","width":20,"height":30},
          {"id":"n3","width":30,"height":30}],"edges":[
          {"id":"e1","sources":["p0_1"],"targets":["n3"],"labels":[{"text":"e1C1","width":30,"height":30}]},
          {"id":"e6","sources":["n2"],"targets":["n3"]}]}"""});
        // LabelDummySwitcher 102
        out.add(new String[] {"LabelDummySwitcher/mutants/5", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n1","width":30,"height":30}],"edges":[
          {"id":"e2","sources":["n0"],"targets":["n1"],"labels":[{"text":"e2C2","width":10,"height":30,"layoutOptions":{"elk.layered.edgeLabels.centerLabelPlacementStrategy":"CENTER_LAYER"}},{"text":"e2C1","width":8,"height":30,"layoutOptions":{"elk.layered.edgeLabels.centerLabelPlacementStrategy":"TAIL_LAYER"}}]},
          {"id":"e3","sources":["n0"],"targets":["n1"],"labels":[{"text":"e3C1","width":30,"height":30}]}]}"""});
        // LabelDummyInserter 11, 12, 13, 28; LabelDummyRemover 56
        out.add(new String[] {"LabelDummyInserter/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"UP","elk.spacing.labelLabel":"9"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n2","width":30,"height":30}],"edges":[
          {"id":"e2","sources":["n2"],"targets":["n0"],"labels":[{"text":"e2C2","width":30,"height":5},{"text":"e2C1","width":30,"height":30}]}]}"""});
        // LabelDummyInserter 44
        out.add(new String[] {"LabelDummyInserter/mutants/2", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":30,"height":30}],"edges":[
          {"id":"e7","sources":["n2"],"targets":["n1"],"layoutOptions":{"elk.edge.thickness":"0.5"},"labels":[{"text":"e7C1","width":30,"height":5}]}]}"""});
        // LabelManagementProcessor 62, 66, 67
        out.add(new String[] {"LabelManagementProcessor/mutants/1", "manager", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.spacing.labelLabel":"9"},"children":[
          {"id":"n0","width":30,"height":10},
          {"id":"n2","width":30,"height":30}],"edges":[
          {"id":"e0","sources":["n0"],"targets":["n2"],"labels":[{"text":"e0C1","width":30,"height":8}]}]}"""});
        // LabelDummyInserter 28; LabelManagementProcessor 63, 64, 65
        out.add(new String[] {"LabelManagementProcessor/mutants/2", "manager", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"DOWN","elk.spacing.labelLabel":"9"},"children":[
          {"id":"n3","width":30,"height":30},
          {"id":"n5","width":30,"height":30}],"edges":[
          {"id":"e1","sources":["n5"],"targets":["n3"],"labels":[{"text":"e1C1","width":8,"height":9}]}]}"""});
    }

    private static void visitorGraphs(List<String[]> out) {
        // InteractiveLayeredGraphVisitor 125, 161, 193, 214, 233, 309, 311, 358, 410, 417, 422
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/1", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n0","width":20,"height":30},
          {"id":"n1","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1","elk.layered.crossingMinimization.inLayerPredOf":"n0"}},
          {"id":"n2","width":40,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n0"}},
          {"id":"n3","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"5","elk.layered.crossingMinimization.inLayerSuccOf":"n4"}},
          {"id":"n4","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n2"}},
          {"id":"n5","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n0","elk.layered.crossingMinimization.inLayerSuccOf":"n0"}}]}"""});
        // InteractiveLayeredGraphVisitor 193, 412, 415, 418, 423, 424, 444, 448, 450, 451
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/2", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":20,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n5","elk.layered.crossingMinimization.inLayerSuccOf":"n1"}},
          {"id":"n4","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"5","elk.layered.crossingMinimization.inLayerPredOf":"n1"}},
          {"id":"n5","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n4"}}]}"""});
        // InteractiveLayeredGraphVisitor 93, 94, 96, 97, 100, 101, 113, 557, 558
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/3", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.separateConnectedComponents":"false"},"children":[
          {"id":"e","width":20,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"f"}},
          {"id":"x","width":20,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"2"}},
          {"id":"d","width":20,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"e"}},
          {"id":"f","width":20,"height":20},
          {"id":"g","width":20,"height":20},
          {"id":"b","width":20,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"c"}},
          {"id":"a","width":20,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"b"}},
          {"id":"c","width":20,"height":20}]}"""});
        // InteractiveLayeredGraphVisitor 189, 190, 191, 192, 271
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/4", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n3","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n5","elk.layered.crossingMinimization.inLayerSuccOf":"n0"}},
          {"id":"n5","width":30,"height":30}],"edges":[
          {"id":"e5","sources":["n0"],"targets":["n3"]}]}"""});
        // InteractiveLayeredGraphVisitor 478, 479, 480, 482
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/5", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n2","width":3,"height":0,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n8"}},
          {"id":"n3","width":0,"height":0,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"-1"}},
          {"id":"n5","width":3,"height":1,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n8"}},
          {"id":"n8","width":2,"height":3,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"8"}}],"edges":[
          {"id":"e0","sources":["n5"],"targets":["n2"]}]}"""});
        // InteractiveLayeredGraphVisitor 62, 209, 210
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/6", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n5"}},
          {"id":"n2","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n1"}},
          {"id":"n4","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n5"}},
          {"id":"n5","width":30,"height":30}],"edges":[
          {"id":"e1","sources":["n5"],"targets":["n2"]}]}"""});
        // InteractiveLayeredGraphVisitor 360, 383
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/7", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":0,"height":1},
          {"id":"n3","width":1,"height":1,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1"}}]}"""});
        // InteractiveLayeredGraphVisitor 211, 212
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/8", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":30,"height":30},
          {"id":"n4","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n2"}}],"edges":[
          {"id":"e0","sources":["n4"],"targets":["n1"]}]}"""});
        // InteractiveLayeredGraphVisitor 93, 94, 96, 98, 100, 101, 555
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/9", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n0","width":2,"height":0},
          {"id":"n1","width":1,"height":1,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"2"}},
          {"id":"n2","width":3,"height":2,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n0","elk.layered.crossingMinimization.inLayerPredOf":"n6"}},
          {"id":"n3","width":1,"height":1},
          {"id":"n5","width":0,"height":2},
          {"id":"n6","width":0,"height":2}]}"""});
        // InteractiveLayeredGraphVisitor 96, 97, 101, 553, 554
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/10", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.separateConnectedComponents":"false"},"children":[
          {"id":"n0","width":3,"height":2},
          {"id":"n1","width":0,"height":3},
          {"id":"n3","width":2,"height":0,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"3"}},
          {"id":"n4","width":2,"height":3,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n5"}},
          {"id":"n5","width":1,"height":0},
          {"id":"n6","width":3,"height":2,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n0"}},
          {"id":"n7","width":1,"height":1},
          {"id":"n8","width":1,"height":3,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n5"}}]}"""});
        // InteractiveLayeredGraphVisitor 292
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/11", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n2","width":5,"height":30},
          {"id":"n6","width":30,"height":9,"layoutOptions":{"elk.layered.layering.layerId":"-3"}}]}"""});
        // InteractiveLayeredGraphVisitor 376, 383
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/12", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"DOWN"},"children":[
          {"id":"n1","width":0,"height":0},
          {"id":"n5","width":1,"height":1,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1"}}]}"""});
        // InteractiveLayeredGraphVisitor 441, 444
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/13", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n6","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"0","elk.layered.crossingMinimization.positionChoiceConstraint":"4","elk.layered.crossingMinimization.inLayerPredOf":"n6"}}]}"""});
        // InteractiveLayeredGraphVisitor 374
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/14", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"DOWN"},"children":[
          {"id":"n5","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1"}},
          {"id":"n6","width":30,"height":30},
          {"id":"n7","width":30,"height":10}]}"""});
        // InteractiveLayeredGraphVisitor 363
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/15", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"b","width":20,"height":20},
          {"id":"e","width":30,"height":20},
          {"id":"a","width":5000000000,"height":20}],"edges":[
          {"id":"e3","sources":["b"],"targets":["e"]}]}"""});
        // InteractiveLayeredGraphVisitor 358, 362
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/16", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"c","width":3000000000,"height":20},
          {"id":"e","width":30,"height":20},
          {"id":"a","width":5000000000,"height":20}],"edges":[
          {"id":"e0","sources":["c"],"targets":["e"]}]}"""});
        // InteractiveLayeredGraphVisitor 477, 479, 480, 482
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/17", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n2","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n4","elk.layered.crossingMinimization.inLayerPredOf":"n0"}},
          {"id":"n4","width":9,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"5"}}],"edges":[
          {"id":"e1","sources":["n0"],"targets":["n4"]}]}"""});
        // InteractiveLayeredGraphVisitor 242
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/18", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":20,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n1","elk.algorithm":"layered"},"children":[{"id":"k0","width":9,"height":9}]},
          {"id":"n1","width":30,"height":30}],"edges":[
          {"id":"h","sources":["k0"],"targets":["n1"]}]}"""});
        // InteractiveLayeredGraphVisitor 195, 233, 309, 311, 358
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/19", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"-2"}},
          {"id":"n1","width":70,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n0"}},
          {"id":"n5","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"0"}}]}"""});
        // InteractiveLayeredGraphVisitor 233, 444, 449, 450, 451
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/20", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1","elk.layered.crossingMinimization.positionChoiceConstraint":"3","elk.layered.crossingMinimization.inLayerPredOf":"n1","elk.layered.crossingMinimization.inLayerSuccOf":"n1"}}]}"""});
        // InteractiveLayeredGraphVisitor 200, 214, 233, 358
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/21", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"1"}},
          {"id":"n2","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n4"}},
          {"id":"n4","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"-2"}},
          {"id":"n8","width":50,"height":30}]}"""});
        // InteractiveLayeredGraphVisitor 185, 209, 210, 358, 410, 417, 422
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/22", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n1","width":60,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n0"}},
          {"id":"n2","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n0","elk.layered.crossingMinimization.inLayerSuccOf":"n0"}}],"edges":[
          {"id":"e1","sources":["n2"],"targets":["n0"]}]}"""});
        // InteractiveLayeredGraphVisitor 448, 450, 453
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/23", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n5"}},
          {"id":"n1","width":30,"height":60,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"0"}},
          {"id":"n5","width":30,"height":30},
          {"id":"n6","width":30,"height":60,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"4","elk.layered.crossingMinimization.inLayerSuccOf":"n0"}}],"edges":[
          {"id":"e1","sources":["n5"],"targets":["n1"]}]}"""});
        // InteractiveLayeredGraphVisitor 156, 161, 233, 309, 311
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/24", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n4","width":30,"height":30},
          {"id":"n6","width":30,"height":20,"layoutOptions":{"elk.layered.crossingMinimization.inLayerPredOf":"n4"}},
          {"id":"n7","width":30,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"2","elk.layered.crossingMinimization.inLayerPredOf":"n6"}},
          {"id":"n8","width":40,"height":30,"layoutOptions":{"elk.layered.layering.layerChoiceConstraint":"2","elk.layered.crossingMinimization.inLayerPredOf":"n4"}}],"edges":[
          {"id":"e0","sources":["n6"],"targets":["n4"]}]}"""});
        // InteractiveLayeredGraphVisitor 526
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/25", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.generatePositionAndLayerIds":"true"},"children":[
          {"id":"n3","width":30,"height":30,"ports":[{"id":"q3","width":4,"height":4}]},
          {"id":"n4","width":30,"height":30},
          {"id":"n6","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"1"}},
          {"id":"n7","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"1"}}],"edges":[
          {"id":"e1","sources":["n6"],"targets":["n4"]},
          {"id":"e4","sources":["q3"],"targets":["n4"]}]}"""});
        // InteractiveLayeredGraphVisitor 93, 94, 96, 98, 101, 113, 550
        out.add(new String[] {"InteractiveLayeredGraphVisitor/mutants/26", "interactive", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.separateConnectedComponents":"false"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n1","width":30,"height":30},
          {"id":"n2","width":30,"height":5},
          {"id":"n3","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n6"}},
          {"id":"n4","width":7,"height":30},
          {"id":"n5","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n4"}},
          {"id":"n6","width":8,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.inLayerSuccOf":"n2"}},
          {"id":"n7","width":30,"height":30},
          {"id":"n8","width":30,"height":30,"layoutOptions":{"elk.layered.crossingMinimization.positionChoiceConstraint":"2"}}]}"""});
    }

    private static void commentGraphs(List<String[]> out) {
        // CommentPreprocessor 84, 86, 88
        out.add(new String[] {"CommentPreprocessor/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30,"labels":[{"text":"t","width":9,"height":30}]},
          {"id":"c4","width":30,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x6","sources":["n0"],"targets":["c4"]}]}"""});
        // CommentPreprocessor 87; CommentPostprocessor 101
        out.add(new String[] {"CommentPreprocessor/mutants/2", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30,"ports":[{"id":"n0p2","width":3,"height":1}],"labels":[{"text":"t","width":30,"height":6},{"text":"t","width":30,"height":30}]},
          {"id":"c4","width":30,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x10","sources":["n0p2"],"targets":["c4"]}]}"""});
        // CommentPreprocessor 81
        out.add(new String[] {"CommentPreprocessor/mutants/3", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"UP"},"children":[
          {"id":"n2","width":91,"height":10,"labels":[{"text":"t","x":30,"width":30,"height":30}]},
          {"id":"c5","width":30,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x11","sources":["c5"],"targets":["n2"]}]}"""});
        // CommentPreprocessor 56
        out.add(new String[] {"CommentPreprocessor/mutants/4", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0","width":30,"height":30},
          {"id":"n2","width":30,"height":30,"ports":[{"id":"n2p1","width":7,"height":2,"layoutOptions":{"elk.port.side":"NORTH"}}]},
          {"id":"c0","width":30,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x0","sources":["n2p1"],"targets":["n0"]},
          {"id":"x3","sources":["n2"],"targets":["c0"]}]}"""});
        // CommentPreprocessor 22
        out.add(new String[] {"CommentPreprocessor/mutants/5", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.layered.mergeEdges":"true"},"children":[
          {"id":"n1","width":30,"height":30,"ports":[{"id":"n1p1","width":3,"height":1}]},
          {"id":"n2","width":30,"height":30},
          {"id":"c1","width":30,"height":40,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x1","sources":["n1p1"],"targets":["n2"]},
          {"id":"x3","sources":["c1"],"targets":["n1p1"]}]}"""});
        // CommentPreprocessor 75
        out.add(new String[] {"CommentPreprocessor/mutants/6", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n0_0","width":30,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_POS"},"ports":[{"id":"n0_0p1","width":1,"height":5,"layoutOptions":{"elk.port.side":"SOUTH"}}],"labels":[{"text":"t","width":30,"height":7}]},
          {"id":"n0_2","width":30,"height":30},
          {"id":"c3","width":9,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x3","sources":["n0_2"],"targets":["n0_0p1"]},
          {"id":"x8","sources":["c3"],"targets":["n0_0"]}]}"""});
        // CommentNodeMarginCalculator 12
        out.add(new String[] {"CommentNodeMarginCalculator/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n2_0","width":0.5,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_POS"},"ports":[{"id":"n2_0p2","width":0,"height":7,"layoutOptions":{"elk.port.side":"NORTH"}}]},
          {"id":"n2_1","width":3,"height":4},
          {"id":"c8","width":0,"height":30,"layoutOptions":{"elk.commentBox":"true"}}],"edges":[
          {"id":"x12","sources":["n2_1"],"targets":["n2_0p2"]},
          {"id":"x17","sources":["c8"],"targets":["n2_0"]}]}"""});
        // CommentPostprocessor 52, 62; CommentPreprocessor 109
        out.add(new String[] {"CommentPostprocessor/mutants/1", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered","elk.direction":"DOWN"},"children":[
          {"id":"n0","width":30,"height":30,"layoutOptions":{"elk.portConstraints":"FIXED_SIDE"}},
          {"id":"c0","width":30,"height":7,"layoutOptions":{"elk.commentBox":"true"},"ports":[{"id":"c0p","width":0,"height":3,"layoutOptions":{"elk.port.side":"WEST"}}]}],"edges":[
          {"id":"x2","sources":["n0"],"targets":["c0p"],"sections":[{"id":"x2s","startPoint":{"x":1,"y":2},"endPoint":{"x":30,"y":40}}]}]}"""});
        // CommentPostprocessor 91
        out.add(new String[] {"CommentPostprocessor/mutants/2", "layout", """
        {"id":"root","layoutOptions":{"elk.algorithm":"layered"},"children":[
          {"id":"n1_1","width":30,"height":30,"labels":[{"text":"t","width":30,"height":10}]},
          {"id":"c2","width":30,"height":30,"layoutOptions":{"elk.commentBox":"true"},"ports":[{"id":"c2p","width":4,"height":6,"layoutOptions":{"elk.port.side":"NORTH"}}]}],"edges":[
          {"id":"x7","sources":["c2p"],"targets":["n1_1"]}]}"""});
    }
}
