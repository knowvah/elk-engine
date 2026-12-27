<!-- SPDX-License-Identifier: EPL-2.0 -->

# Mutants of `InteractiveLayeredGraphVisitor`

566 mutants: 481 killed before #194, 69 more by its new tests and rows, 16 equivalent, 0 open.
How they were made and run, and what the columns mean: [README.md](README.md).

## `InteractiveLayeredGraphVisitor.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 1 | 53 | `` condition `isElkNode(element)` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, structural cases (J i…) | = | killed |
| 2 | 53 | `` condition `isElkNode(element)` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 3 | 54 | `` delete `this.setInteractiveOptionsAndPseudoPositions(element);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 4 | 66 | `` condition `!root.getChildren().isEmpty()` → true `` | survived | survived | equivalent, P1 |
| 5 | 66 | `` condition `!root.getChildren().isEmpty()` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 6 | 66 | `` drop ! of `!root.getChildren().isEmpty()` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 7 | 69 | `` condition `algorithm === null \|\| LayeredOptions.ALGORITHM_ID.endsWith(algorithm)` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, structural cases (J i…) | = | killed |
| 8 | 69 | `` condition `algorithm === null \|\| LayeredOptions.ALGORITHM_ID.endsWith(algorithm)` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 9 | 69 | `` `algorithm === null \|\| LayeredOptions.ALGORITHM_ID.endsWith(algorithm)`: drop `algorithm === null` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 10 | 69 | `` `algorithm === null \|\| LayeredOptions.ALGORITHM_ID.endsWith(algorithm)`: drop `LayeredOptions.ALGORITHM_ID.endsWith(algorithm)` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, structural cases (J i…) | = | killed |
| 11 | 69 | `` `algorithm === null`: === → !== `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 12 | 73 | `` condition `node.hasProperty(LayeredOptions.LAYERING_LAYER_CONSTRAINT)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 13 | 73 | `` condition `node.hasProperty(LayeredOptions.LAYERING_LAYER_CONSTRAINT)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 14 | 75 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_CONSTRAINT, LayerConstr` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 15 | 76 | `` delete `translateLayerConstraint(node, constraint);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 16 | 78 | `` delete `this.setCoordinates(root);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 17 | 79 | `` delete `this.setInteractiveStrategies(root);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 18 | 93 | `` delete `setCoordinateInLayoutDirection(layers, direction);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 19 | 94 | `` literal 0 → 1 in `layerId = 0` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 20 | 96 | `` condition `layer.length > 0` → true `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 21 | 96 | `` condition `layer.length > 0` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 22 | 96 | `` `layer.length > 0`: > → >= `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 23 | 96 | `` literal 0 → 1 in `layer.length > 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 24 | 97 | `` delete `setCoordinatesOrthogonalToLayoutDirection(layer, layerId, direction);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 25 | 98 | `` delete `layerId++;` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 26 | 110 | `` delete `parent.setProperty(LayeredOptions.CROSSING_MINIMIZATION_SEMI_INTERACTI` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 27 | 110 | `` literal true → false in `parent.setProperty(LayeredOptions.CROSSING_MINIMIZATION_SEMI_INTERACTI` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 28 | 111 | `` delete `parent.setProperty(LayeredOptions.LAYERING_STRATEGY, LayeringStrategy.` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 29 | 112 | `` delete `parent.setProperty(LayeredOptions.CYCLE_BREAKING_STRATEGY, CycleBreaki` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 30 | 114 | `` delete `parent.setProperty(LayeredOptions.CONSIDER_MODEL_ORDER_STRATEGY, Order` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 31 | 115 | `` delete `parent.setProperty(LayeredOptions.CROSSING_MINIMIZATION_FORCE_NODE_MOD` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 32 | 115 | `` literal false → true in `parent.setProperty(LayeredOptions.CROSSING_MINIMIZATION_FORCE_NODE_MOD` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 33 | 116 | `` delete `parent.setProperty(LayeredOptions.CROSSING_MINIMIZATION_STRATEGY, Cros` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 34 | 129 | `` empty `case LayerConstraint.FIRST: if (!node.hasProperty(LayeredOptions.LAYER` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 35 | 129 | `` condition `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, structural cases (J i…) | = | killed |
| 36 | 129 | `` condition `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 37 | 129 | `` drop ! of `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 38 | 130 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT, 0);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 39 | 130 | `` literal 0 → 1 in `node.setProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT, 0)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 40 | 134 | `` empty `case LayerConstraint.LAST: if (!node.hasProperty(LayeredOptions.LAYERI` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 41 | 134 | `` condition `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, structural cases (J i…) | = | killed |
| 42 | 134 | `` condition `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 43 | 134 | `` drop ! of `!node.hasProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 44 | 135 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT, LAST` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |

## `InteractiveLayeredGraphVisitorChains.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 45 | 30 | `` condition `node === null` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 46 | 30 | `` condition `node === null` → false `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorChains null handling (…) | = | killed |
| 47 | 30 | `` `node === null`: === → !== `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 48 | 43 | `` condition `id === null` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 49 | 43 | `` condition `id === null` → false `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorChains null handling (…) | = | killed |
| 50 | 43 | `` `id === null`: === → !== `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 51 | 47 | `` condition `id === eN.getIdentifier()` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 52 | 47 | `` condition `id === eN.getIdentifier()` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 53 | 47 | `` `id === eN.getIdentifier()`: === → !== `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 54 | 62 | `` condition `nodesWithRC.length > 0` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 55 | 62 | `` `nodesWithRC.length > 0`: > → >= `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 56 | 62 | `` literal 0 → 1 in `nodesWithRC.length > 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 57 | 63 | `` literal true → false in `circle = true` `` | killed (never ends) | = | killed |
| 58 | 64 | `` literal 0 → 1 in `i = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 59 | 64 | `` `i < nodesWithRC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 60 | 65 | `` condition `moveIfReferenceIsSorted(i, nodesWithRC, allNodes, nodes)` → true `` | killed (never ends) | = | killed |
| 61 | 65 | `` condition `moveIfReferenceIsSorted(i, nodesWithRC, allNodes, nodes)` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 62 | 66 | `` delete `i--;` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/6) | killed |
| 63 | 67 | `` delete `circle = false;` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 64 | 67 | `` literal false → true in `circle = false` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 65 | 72 | `` condition `circle` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 66 | 72 | `` condition `circle` → false `` | killed (never ends) | = | killed |
| 67 | 73 | `` delete `breakCircle(nodesWithRC, nodesWithoutC);` `` | killed (never ends) | = | killed |
| 68 | 92 | `` condition `cur.hasProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 69 | 92 | `` condition `cur.hasProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 70 | 95 | `` condition `!JList.contains(nodesWithRC, target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 71 | 95 | `` condition `!JList.contains(nodesWithRC, target)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 72 | 95 | `` drop ! of `!JList.contains(nodesWithRC, target)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 73 | 96 | `` delete `nodes.push(cur);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 74 | 97 | `` delete `JList.removeAt(nodesWithRC, i);` `` | killed (never ends) | = | killed |
| 75 | 98 | `` literal true → false in `return true;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 76 | 103 | `` condition `!JList.contains(nodesWithRC, target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 77 | 103 | `` condition `!JList.contains(nodesWithRC, target)` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 78 | 103 | `` drop ! of `!JList.contains(nodesWithRC, target)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 79 | 104 | `` delete `nodes.push(cur);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 80 | 105 | `` delete `JList.removeAt(nodesWithRC, i);` `` | killed (never ends) | = | killed |
| 81 | 106 | `` literal true → false in `return true;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 82 | 109 | `` literal false → true in `return false;` `` | killed (never ends) | = | killed |
| 83 | 114 | `` literal 0 → 1 in `JList.get(nodesWithRC, 0)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 84 | 115 | `` condition `cur.hasProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 85 | 115 | `` condition `cur.hasProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 86 | 116 | `` delete `cur.setProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF,` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 87 | 118 | `` delete `cur.setProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_SUCC_OF,` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 88 | 120 | `` delete `JList.removeAt(nodesWithRC, 0);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 89 | 120 | `` literal 0 → 1 in `JList.removeAt(nodesWithRC, 0)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 90 | 121 | `` delete `nodesWithoutC.push(cur);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 91 | 135 | `` `pos - 1`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 92 | 135 | `` literal 1 → 2 in `pos - 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 93 | 135 | `` `i >= 0`: >= → > `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 3 cases) | killed |
| 94 | 135 | `` literal 0 → 1 in `i >= 0` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 3 cases) | killed |
| 95 | 137 | `` condition `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 96 | 137 | `` condition `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT` → false `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 4 cases) | killed |
| 97 | 137 | `` `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT`: drop `JList.get(layerNodes, i).hasProperty(LayeredOptio… `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 2 cases) | killed |
| 98 | 137 | `` `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT`: drop `JList.get(layerNodes, i + 1).hasProperty(LayeredO… `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/9; 2 cases) | killed |
| 99 | 138 | `` `i + 1`: + → - `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 100 | 138 | `` literal 1 → 2 in `i + 1` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 2 cases) | killed |
| 101 | 140 | `` delete `chainNodes.unshift(JList.get(layerNodes, i));` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 4 cases) | killed |
| 102 | 142 | `` delete `break;` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 103 | 147 | `` `pos + 1`: + → - `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 104 | 147 | `` literal 1 → 2 in `pos + 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 105 | 147 | `` `i < layerNodes.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 106 | 149 | `` condition `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 107 | 149 | `` condition `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 108 | 149 | `` `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT`: drop `JList.get(layerNodes, i).hasProperty(LayeredOptio… `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 109 | 149 | `` `JList.get(layerNodes, i).hasProperty(LayeredOptions.CROSSING_MINIMIZAT`: drop `JList.get(layerNodes, i - 1).hasProperty(LayeredO… `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 110 | 150 | `` `i - 1`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 111 | 150 | `` literal 1 → 2 in `i - 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 112 | 152 | `` delete `chainNodes.push(JList.get(layerNodes, i));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 113 | 154 | `` delete `break;` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3; 2 cases) | killed |
| 114 | 172 | `` condition `succName !== null` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 115 | 172 | `` `succName !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 116 | 175 | `` delete `chain.push(succNode);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 117 | 176 | `` delete `succName = stringProperty(succNode, LayeredOptions.CROSSING_MINIMIZATI` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 118 | 178 | `` condition `predName !== null` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 119 | 178 | `` `predName !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 120 | 180 | `` delete `chain.push(predNode);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 121 | 181 | `` delete `predName = stringProperty(predNode, LayeredOptions.CROSSING_MINIMIZATI` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |

## `InteractiveLayeredGraphVisitorLayers.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 122 | 52 | `` condition `hasLayerChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))` → true `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 123 | 52 | `` condition `hasLayerChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 124 | 52 | `` `hasLayerChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))`: drop `hasLayerChoice(node)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 125 | 52 | `` `hasLayerChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))`: drop `(hasPredOf(node) \|\| hasSuccOf(node))` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1) | killed |
| 126 | 52 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasPredOf(node)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 127 | 52 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasSuccOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 128 | 53 | `` delete `nodesWithRCAndLC.push(node);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 129 | 54 | `` condition `hasLayerChoice(node)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 130 | 54 | `` condition `hasLayerChoice(node)` → false `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 131 | 55 | `` delete `nodesWithLayerConstraint.push(node);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 132 | 56 | `` condition `hasPredOf(node) \|\| hasSuccOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 133 | 56 | `` condition `hasPredOf(node) \|\| hasSuccOf(node)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 134 | 56 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasPredOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 135 | 56 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasSuccOf(node)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 136 | 57 | `` delete `nodesWithRC.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 137 | 59 | `` delete `nodesWithoutC.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 138 | 64 | `` delete `updateListsForLayerAssignment(nodesWithRCAndLC, nodes, nodesWithLayerC` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 139 | 66 | `` delete `nodesWithRC = sortRCNodes(nodesWithRC, nodes, nodesWithoutC);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 140 | 76 | `` delete `assignLayersToNodesWithRC(nodesWithRC, layerNodes, nodes, diff);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 141 | 94 | `` literal 0 → 1 in `i = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 142 | 94 | `` `i < nodesWithRCAndLC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 143 | 96 | `` delete `nodesWithLayerConstraint.push(node);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 144 | 99 | `` condition `hasPredOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 145 | 99 | `` condition `hasPredOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 146 | 100 | `` delete `targets.push(getElkNode(nodes, stringProperty(node, LayeredOptions.CRO` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 147 | 102 | `` condition `hasSuccOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 148 | 102 | `` condition `hasSuccOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 149 | 103 | `` delete `targets.push(getElkNode(nodes, stringProperty(node, LayeredOptions.CRO` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 150 | 109 | `` delete `updateListsForTarget(target, node, { nodesWithRCAndLC, nodesWithLayerC` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 151 | 125 | `` condition `!hasLayerChoice(target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 152 | 125 | `` condition `!hasLayerChoice(target)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 153 | 125 | `` drop ! of `!hasLayerChoice(target)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 154 | 127 | `` delete `target.setProperty(LayeredOptions.LAYERING_LAYER_CHOICE_CONSTRAINT, va` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 155 | 129 | `` condition `!JList.contains(lists.nodesWithRC, target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 156 | 129 | `` condition `!JList.contains(lists.nodesWithRC, target)` → false `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/24) | killed |
| 157 | 129 | `` drop ! of `!JList.contains(lists.nodesWithRC, target)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 158 | 130 | `` delete `lists.nodesWithLayerConstraint.push(target);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 159 | 131 | `` delete `JList.remove(lists.nodesWithoutC, target);` `` | survived | survived | equivalent, P2 |
| 160 | 133 | `` delete `lists.nodesWithRCAndLC.push(target);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 161 | 134 | `` delete `JList.remove(lists.nodesWithRC, target);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 2 cases) | killed |
| 162 | 145 | `` condition `hasLayerChoice(node)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 163 | 145 | `` condition `hasLayerChoice(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 164 | 159 | `` literal 0 → 1 in `i = 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 165 | 159 | `` `i < nodesWithRC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 166 | 166 | `` condition `succName !== null` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 167 | 166 | `` condition `succName !== null` → false `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 168 | 166 | `` `succName !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 169 | 167 | `` delete `succNode = getElkNode(allNodes, succName);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 170 | 169 | `` condition `predName !== null` → true `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 171 | 169 | `` condition `predName !== null` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 172 | 169 | `` `predName !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 173 | 170 | `` delete `predNode = getElkNode(allNodes, predName);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 174 | 173 | `` condition `succNode !== null && predNode !== null` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 175 | 173 | `` condition `succNode !== null && predNode !== null` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 176 | 173 | `` `succNode !== null && predNode !== null`: drop `succNode !== null` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 177 | 173 | `` `succNode !== null && predNode !== null`: drop `predNode !== null` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 178 | 173 | `` `succNode !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 179 | 173 | `` `predNode !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 180 | 174 | `` delete `assignChainLayers(node, { succNode, predNode }, layering, allNodes);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 181 | 176 | `` delete `assignSingleLayer(node, { succNode, predNode }, layering, diff);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 182 | 202 | `` condition `succVal > predVal` → true `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 183 | 202 | `` condition `succVal > predVal` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 184 | 202 | `` `succVal > predVal`: > → >= `` | survived | survived | equivalent, P3 |
| 185 | 206 | `` condition `oldVal !== val` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/22) | killed |
| 186 | 206 | `` condition `oldVal !== val` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 187 | 206 | `` `oldVal !== val`: !== → === `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 188 | 207 | `` delete `n.setProperty(LayeredOptions.LAYERING_LAYER_ID, val);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 189 | 208 | `` delete `shiftOtherNodes(n, val, layering, true);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/4; 2 cases) | killed |
| 190 | 208 | `` literal true → false in `shiftOtherNodes(n, val, layering, true)` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/4; 2 cases) | killed |
| 191 | 209 | `` delete `shiftOtherNodes(n, val, layering, false);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/4; 2 cases) | killed |
| 192 | 209 | `` literal false → true in `shiftOtherNodes(n, val, layering, false)` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/4; 2 cases) | killed |
| 193 | 211 | `` delete `JList.remove(JList.get(layering, oldVal), n);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 194 | 212 | `` delete `JList.get(layering, val).push(n);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 195 | 228 | `` literal 1 → 2 in `-1` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/19) | killed |
| 196 | 229 | `` condition `referenced.succNode !== null` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 197 | 229 | `` condition `referenced.succNode !== null` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 198 | 229 | `` `referenced.succNode !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 199 | 230 | `` delete `succVal = layerOfReferenced(referenced.succNode);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 200 | 232 | `` literal 1 → 2 in `-1` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/21) | killed |
| 201 | 233 | `` condition `referenced.predNode !== null` → true `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 202 | 233 | `` condition `referenced.predNode !== null` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 203 | 233 | `` `referenced.predNode !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 204 | 234 | `` delete `predVal = layerOfReferenced(referenced.predNode);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 205 | 238 | `` condition `succVal > predVal` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 206 | 238 | `` condition `succVal > predVal` → false `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 207 | 238 | `` `succVal > predVal`: > → >= `` | survived | survived | equivalent, P3 |
| 208 | 239 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_ID, sub(val, diff));` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 209 | 240 | `` delete `shiftOtherNodes(node, sub(val, diff), layering, true);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/6; 2 cases) | killed |
| 210 | 240 | `` literal true → false in `shiftOtherNodes(node, sub(val, diff), layering, true)` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/6; 2 cases) | killed |
| 211 | 241 | `` delete `shiftOtherNodes(node, sub(val, diff), layering, false);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 212 | 241 | `` literal false → true in `shiftOtherNodes(node, sub(val, diff), layering, false)` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 213 | 242 | `` delete `JList.get(layering, sub(val, diff)).push(node);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 214 | 252 | `` delete `nodesWithLayerConstraint.sort((a, b) => sub(layerChoiceInt(a), layerCh` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 2 cases) | killed |
| 215 | 260 | `` literal 0 → 1 in `diff = 0` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 216 | 263 | `` condition `currentLayer < layering.length && currentLayer >= 0` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 217 | 263 | `` condition `currentLayer < layering.length && currentLayer >= 0` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 218 | 263 | `` `currentLayer < layering.length && currentLayer >= 0`: drop `currentLayer < layering.length` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 219 | 263 | `` `currentLayer < layering.length && currentLayer >= 0`: drop `currentLayer >= 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 220 | 263 | `` `currentLayer < layering.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 221 | 263 | `` `currentLayer >= 0`: >= → > `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 222 | 263 | `` literal 0 → 1 in `currentLayer >= 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 223 | 266 | `` delete `shiftOtherNodes(node, currentLayer, layering, true);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 224 | 266 | `` literal true → false in `shiftOtherNodes(node, currentLayer, layering, true)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 225 | 267 | `` delete `shiftOtherNodes(node, currentLayer, layering, false);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 226 | 267 | `` literal false → true in `shiftOtherNodes(node, currentLayer, layering, false)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 227 | 268 | `` delete `nodesOfLayer.push(node);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 228 | 269 | `` condition `currentLayer === -1` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 229 | 269 | `` condition `currentLayer === -1` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 230 | 269 | `` `currentLayer === -1`: === → !== `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 231 | 269 | `` literal 1 → 2 in `-1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 232 | 270 | `` delete `layering.unshift([node]);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 233 | 272 | `` delete `diff = sub(add(diff, currentLayer), layering.length);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 5 cases) | killed |
| 234 | 273 | `` delete `layering.push([node]);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 235 | 286 | `` condition `incoming` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 236 | 286 | `` condition `incoming` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 237 | 287 | `` condition `target === movedNode \|\| (isElkPort(target) && target.getParent() === m` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 238 | 287 | `` condition `target === movedNode \|\| (isElkPort(target) && target.getParent() === m` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 239 | 287 | `` `target === movedNode \|\| (isElkPort(target) && target.getParent() === m`: drop `target === movedNode` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 240 | 287 | `` `target === movedNode \|\| (isElkPort(target) && target.getParent() === m`: drop `(isElkPort(target) && target.getParent() === move… `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 241 | 287 | `` `target === movedNode`: === → !== `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 242 | 287 | `` `isElkPort(target) && target.getParent() === movedNode`: drop `isElkPort(target)` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/18) | killed |
| 243 | 287 | `` `isElkPort(target) && target.getParent() === movedNode`: drop `target.getParent() === movedNode` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 244 | 287 | `` `target.getParent() === movedNode`: === → !== `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 245 | 288 | `` delete `edges.push(edge);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 246 | 297 | `` condition `incoming` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 247 | 297 | `` condition `incoming` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 248 | 297 | `` literal 0 → 1 in `edge.getSources().get(0)` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 249 | 297 | `` literal 0 → 1 in `edge.getTargets().get(0)` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 250 | 298 | `` condition `isElkPort(first)` → true `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 251 | 298 | `` condition `isElkPort(first)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 252 | 300 | `` condition `isElkNode(first)` → true `` | survived | survived | equivalent, P4 |
| 253 | 300 | `` condition `isElkNode(first)` → false `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 254 | 319 | `` literal 0 → 1 in `index: 0` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 255 | 328 | `` condition `node !== null && JList.contains(frame.nodesOfLayer, node)` → true `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 256 | 328 | `` condition `node !== null && JList.contains(frame.nodesOfLayer, node)` → false `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 257 | 328 | `` `node !== null && JList.contains(frame.nodesOfLayer, node)`: drop `node !== null` `` | survived | survived | equivalent, P5 |
| 258 | 328 | `` `node !== null && JList.contains(frame.nodesOfLayer, node)`: drop `JList.contains(frame.nodesOfLayer, node)` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 259 | 328 | `` `node !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 260 | 329 | `` delete `JList.remove(frame.nodesOfLayer, node);` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 261 | 330 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_ID, add(frame.layer, 1)` `` | killed (InteractiveLayeredGraphVisitor: shiftOtherNodes (explicit stack against the verbatim recu…) | = | killed |
| 262 | 330 | `` literal 1 → 2 in `add(frame.layer, 1)` `` | killed (InteractiveLayeredGraphVisitor: shiftOtherNodes (explicit stack against the verbatim recu…) | = | killed |
| 263 | 331 | `` condition `add(frame.layer, 1) < layerNodes.length` → true `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 264 | 331 | `` condition `add(frame.layer, 1) < layerNodes.length` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 265 | 331 | `` `add(frame.layer, 1) < layerNodes.length`: < → <= `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 266 | 331 | `` literal 1 → 2 in `add(frame.layer, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 267 | 332 | `` literal 1 → 2 in `add(frame.layer, 1)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 268 | 333 | `` delete `newLayer.push(node);` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 269 | 335 | `` delete `frame.pending = [ { node, incoming: false }, { node, incoming: true },` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 270 | 336 | `` literal false → true in `incoming: false` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 271 | 337 | `` literal true → false in `incoming: true` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/4) | killed |
| 272 | 340 | `` delete `layerNodes.push([node]);` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 273 | 355 | `` delete `checkStackDepth(stack.length);` `` | survived | survived | equivalent, P6 |
| 274 | 356 | `` condition `stack.length > 0` → false `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 275 | 356 | `` `stack.length > 0`: > → >= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 276 | 356 | `` literal 0 → 1 in `stack.length > 0` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 277 | 357 | `` `stack.length - 1`: - → + `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 278 | 357 | `` literal 1 → 2 in `stack.length - 1` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 279 | 359 | `` condition `call !== undefined` → true `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 280 | 359 | `` condition `call !== undefined` → false `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 281 | 359 | `` `call !== undefined`: !== → === `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 282 | 360 | `` delete `stack.push(openFrame(call.node, add(frame.layer, 1), layerNodes, call.` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 283 | 360 | `` literal 1 → 2 in `add(frame.layer, 1)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 284 | 361 | `` delete `checkStackDepth(stack.length);` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 285 | 362 | `` condition `frame.index < frame.edges.length` → true `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 286 | 362 | `` condition `frame.index < frame.edges.length` → false `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 287 | 362 | `` `frame.index < frame.edges.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 288 | 363 | `` delete `shiftEdge(frame, frame.edges[frame.index++] as ElkEdge, layerNodes);` `` | killed (never ends) | = | killed |
| 289 | 365 | `` delete `stack.pop();` `` | killed (never ends) | = | killed |
| 290 | 377 | `` delete `nodes.sort((a, b) => sub(layerIdOf(a), layerIdOf(b)));` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 291 | 381 | `` literal 0 → 1 in `layerId = 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 292 | 382 | `` literal 1 → 2 in `-1` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/11) | killed |
| 293 | 386 | `` condition `layer > currentLayer` → true `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 294 | 386 | `` condition `layer > currentLayer` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 295 | 386 | `` `layer > currentLayer`: > → >= `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 296 | 388 | `` condition `nodesOfLayer.length > 0` → true `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 297 | 388 | `` condition `nodesOfLayer.length > 0` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 298 | 388 | `` `nodesOfLayer.length > 0`: > → >= `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 299 | 388 | `` literal 0 → 1 in `nodesOfLayer.length > 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 300 | 389 | `` delete `layerNodes.push(nodesOfLayer);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 301 | 390 | `` delete `layerId++;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 302 | 392 | `` delete `nodesOfLayer = [];` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 303 | 393 | `` delete `currentLayer = layer;` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 304 | 397 | `` condition `!hasLayerChoice(node)` → true `` | survived | survived | equivalent, P7 |
| 305 | 397 | `` condition `!hasLayerChoice(node)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 306 | 397 | `` drop ! of `!hasLayerChoice(node)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 307 | 398 | `` delete `node.setProperty(LayeredOptions.LAYERING_LAYER_ID, layerId);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 308 | 399 | `` delete `nodesOfLayer.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 309 | 402 | `` condition `nodesOfLayer.length > 0` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 3 cases) | killed |
| 310 | 402 | `` condition `nodesOfLayer.length > 0` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 311 | 402 | `` `nodesOfLayer.length > 0`: > → >= `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 3 cases) | killed |
| 312 | 402 | `` literal 0 → 1 in `nodesOfLayer.length > 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 313 | 404 | `` delete `layerNodes.push(nodesOfLayer);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |

## `InteractiveLayeredGraphVisitorLists.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 314 | 14 | `` condition `index < 0 \|\| index >= list.length` → true `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 315 | 14 | `` condition `index < 0 \|\| index >= list.length` → false `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 316 | 14 | `` `index < 0 \|\| index >= list.length`: drop `index < 0` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 317 | 14 | `` `index < 0 \|\| index >= list.length`: drop `index >= list.length` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (quirks of the Java) throw…) | = | killed |
| 318 | 14 | `` `index < 0`: < → <= `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 319 | 14 | `` literal 0 → 1 in `index < 0` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 320 | 14 | `` `index >= list.length`: >= → > `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 321 | 22 | `` `candidate === element`: === → !== `` | killed (the test run breaks) | = | killed |
| 322 | 27 | `` `candidate === element`: === → !== `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 323 | 31 | `` condition `index < 0 \|\| index > size` → true `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 324 | 31 | `` condition `index < 0 \|\| index > size` → false `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 325 | 31 | `` `index < 0 \|\| index > size`: drop `index < 0` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 326 | 31 | `` `index < 0 \|\| index > size`: drop `index > size` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 327 | 31 | `` `index < 0`: < → <= `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 328 | 31 | `` literal 0 → 1 in `index < 0` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 329 | 31 | `` `index > size`: > → >= `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 330 | 38 | `` delete `checkAddIndex(list.length, index);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 331 | 39 | `` delete `list.splice(index, 0, element);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 332 | 39 | `` literal 0 → 1 in `list.splice(index, 0, element)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 333 | 44 | `` delete `checkAddIndex(list.length, index);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 334 | 45 | `` delete `list.splice(index, 0, ...elements);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 335 | 45 | `` literal 0 → 1 in `list.splice(index, 0, ...elements)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists addAt and addAll…) | = | killed |
| 336 | 51 | `` delete `list.splice(index, 1);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 337 | 51 | `` literal 1 → 2 in `list.splice(index, 1)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists get and removeAt…) | = | killed |
| 338 | 58 | `` condition `index < 0` → true `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 339 | 58 | `` condition `index < 0` → false `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 340 | 58 | `` `index < 0`: < → <= `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 341 | 58 | `` literal 0 → 1 in `index < 0` `` | killed (InteractiveLayeredGraphVisitor.stack-depth: InteractiveLayeredGraphVisitorLayers.shiftOth…) | = | killed |
| 342 | 59 | `` literal false → true in `return false;` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 343 | 61 | `` delete `list.splice(index, 1);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 344 | 61 | `` literal 1 → 2 in `list.splice(index, 1)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 345 | 62 | `` literal true → false in `return true;` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists contains, indexO…) | = | killed |
| 346 | 67 | `` drop ! of `!contains(other, element)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists removeAll remove…) | = | killed |
| 347 | 68 | `` `kept.length !== list.length`: !== → === `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists removeAll remove…) | = | killed |
| 348 | 69 | `` delete `list.splice(0, list.length, ...kept);` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists removeAll remove…) | = | killed |
| 349 | 69 | `` literal 0 → 1 in `list.splice(0, list.length, ...kept)` `` | killed (InteractiveLayeredGraphVisitorLists: InteractiveLayeredGraphVisitorLists removeAll remove…) | = | killed |

## `InteractiveLayeredGraphVisitorPositions.ts`

| M | Line | Edit | Before | After | Verdict |
| -- | ---- | ---- | ------ | ----- | ------- |
| 350 | 47 | `` delete `node.setX(position);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 351 | 48 | `` condition `direction === Direction.LEFT` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 352 | 48 | `` condition `direction === Direction.LEFT` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 353 | 48 | `` `direction === Direction.LEFT`: === → !== `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 354 | 49 | `` condition `node.getX() <= nextPosition` → true `` | survived | survived | equivalent, P8 |
| 355 | 49 | `` condition `node.getX() <= nextPosition` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 356 | 49 | `` `node.getX() <= nextPosition`: <= → < `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 357 | 49 | `` `node.getX() - PSEUDO_POSITION_SPACING`: - → + `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays full…) | = | killed |
| 358 | 51 | `` condition `position + node.getWidth() / 2 >= nextPosition` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 6 cases) | killed |
| 359 | 51 | `` condition `position + node.getWidth() / 2 >= nextPosition` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 360 | 51 | `` `position + node.getWidth() / 2 >= nextPosition`: >= → > `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 361 | 51 | `` `position + node.getWidth() / 2`: + → - `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 362 | 51 | `` `node.getWidth() / 2`: / → * `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/16) | killed |
| 363 | 51 | `` literal 2 → 3 in `node.getWidth() / 2` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/15) | killed |
| 364 | 52 | `` `node.getX() + node.getWidth() + PSEUDO_POSITION_SPACING`: + → - `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 365 | 52 | `` `node.getX() + node.getWidth()`: + → - `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 366 | 63 | `` delete `node.setY(position);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 367 | 64 | `` condition `direction === Direction.UP` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 368 | 64 | `` condition `direction === Direction.UP` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 369 | 64 | `` `direction === Direction.UP`: === → !== `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 370 | 65 | `` condition `node.getY() <= nextPosition` → true `` | survived | survived | equivalent, P8 |
| 371 | 65 | `` condition `node.getY() <= nextPosition` → false `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 372 | 65 | `` `node.getY() <= nextPosition`: <= → < `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 373 | 65 | `` `node.getY() - PSEUDO_POSITION_SPACING`: - → + `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 374 | 67 | `` condition `position + node.getHeight() >= nextPosition` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/14) | killed |
| 375 | 67 | `` condition `position + node.getHeight() >= nextPosition` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 376 | 67 | `` `position + node.getHeight() >= nextPosition`: >= → > `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/12) | killed |
| 377 | 67 | `` `position + node.getHeight()`: + → - `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 378 | 68 | `` `node.getY() + node.getHeight() + PSEUDO_POSITION_SPACING`: + → - `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 379 | 68 | `` `node.getY() + node.getHeight()`: + → - `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 380 | 84 | `` empty `case Direction.LEFT: return placeNodeX(node, direction, position, next` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 381 | 87 | `` empty `case Direction.UP: return placeNodeY(node, direction, position, nextPo` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 382 | 100 | `` literal 0 → 1 in `position = 0` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 383 | 101 | `` literal 0 → 1 in `nextPosition = 0` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 3 cases) | killed |
| 384 | 106 | `` delete `nextPosition = placeNode(node, direction, position, nextPosition);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 385 | 108 | `` delete `position = nextPosition;` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 386 | 137 | `` delete `lists.allNodes.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 387 | 138 | `` condition `hasPositionChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 388 | 138 | `` condition `hasPositionChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 389 | 138 | `` `hasPositionChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))`: drop `hasPositionChoice(node)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 390 | 138 | `` `hasPositionChoice(node) && (hasPredOf(node) \|\| hasSuccOf(node))`: drop `(hasPredOf(node) \|\| hasSuccOf(node))` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 391 | 138 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasPredOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 392 | 138 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasSuccOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 393 | 139 | `` delete `lists.nodesWithPCAndRC.push(node);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 394 | 140 | `` condition `hasPositionChoice(node)` → true `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 395 | 140 | `` condition `hasPositionChoice(node)` → false `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 396 | 141 | `` delete `lists.nodesWithPC.push(node);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 397 | 142 | `` condition `hasPredOf(node) && hasSuccOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 398 | 142 | `` condition `hasPredOf(node) && hasSuccOf(node)` → false `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 399 | 142 | `` `hasPredOf(node) && hasSuccOf(node)`: drop `hasPredOf(node)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 400 | 142 | `` `hasPredOf(node) && hasSuccOf(node)`: drop `hasSuccOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 401 | 143 | `` delete `lists.nodesWithBothRC.push(node);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 402 | 144 | `` condition `hasPredOf(node) \|\| hasSuccOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 403 | 144 | `` condition `hasPredOf(node) \|\| hasSuccOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 404 | 144 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasPredOf(node)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 405 | 144 | `` `hasPredOf(node) \|\| hasSuccOf(node)`: drop `hasSuccOf(node)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 406 | 145 | `` delete `lists.nodesWithOneRC.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 407 | 147 | `` delete `lists.nodesWithoutC.push(node);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 408 | 163 | `` literal 0 → 1 in `n = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 409 | 163 | `` `n < nodesWithBothRC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 410 | 169 | `` delete `node.setProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_PRED_OF` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/1; 2 cases) | killed |
| 411 | 170 | `` condition `hasPositionChoice(target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 412 | 170 | `` condition `hasPositionChoice(target)` → false `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2) | killed |
| 413 | 172 | `` delete `node.setProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_CHOICE_` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 414 | 172 | `` literal 1 → 2 in `sub(posCosTarget, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 415 | 173 | `` delete `nodesWithPCAndRC.push(node);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2) | killed |
| 416 | 175 | `` delete `target.setProperty(LayeredOptions.CROSSING_MINIMIZATION_IN_LAYER_SUCC_` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 417 | 176 | `` delete `nodesWithOneRC.push(node);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 418 | 177 | `` condition `!hasPredOf(target)` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2) | killed |
| 419 | 177 | `` condition `!hasPredOf(target)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 420 | 177 | `` drop ! of `!hasPredOf(target)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 421 | 178 | `` delete `JList.remove(nodesWithoutC, target);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…) | killed |
| 422 | 179 | `` delete `nodesWithOneRC.push(target);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 423 | 181 | `` delete `JList.remove(nodesWithOneRC, target);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2) | killed |
| 424 | 182 | `` delete `JList.addAt(nodesWithBothRC, n + 1, target);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2) | killed |
| 425 | 182 | `` `n + 1`: + → - `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 426 | 182 | `` literal 1 → 2 in `n + 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 427 | 201 | `` condition `hasPredOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 428 | 201 | `` condition `hasPredOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 429 | 204 | `` delete `targets.push(getElkNode(allNodes, stringProperty(node, nodeProp)));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 430 | 205 | `` delete `vals.push(add(val, 1));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 431 | 205 | `` literal 1 → 2 in `add(val, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 432 | 206 | `` delete `node.setProperty(nodeProp, null);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 433 | 208 | `` condition `hasSuccOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 434 | 208 | `` condition `hasSuccOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 435 | 211 | `` delete `targets.push(getElkNode(allNodes, stringProperty(node, nodeProp)));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 436 | 212 | `` delete `vals.push(sub(val, 1));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 437 | 212 | `` literal 1 → 2 in `sub(val, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 438 | 213 | `` delete `node.setProperty(nodeProp, null);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 439 | 231 | `` literal 0 → 1 in `i = 0` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 440 | 231 | `` `i < nodesWithPCAndRC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 441 | 233 | `` delete `nodesWithPositionConstraint.push(node);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/13) | killed |
| 442 | 238 | `` literal 0 → 1 in `t = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 443 | 238 | `` `t < targets.length`: < → <= `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 444 | 241 | `` condition `!JList.contains(nodesWithPositionConstraint, target)` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/2; 3 cases) | killed |
| 445 | 241 | `` condition `!JList.contains(nodesWithPositionConstraint, target)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 446 | 241 | `` drop ! of `!JList.contains(nodesWithPositionConstraint, target)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 447 | 242 | `` delete `target.setProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_CHOIC` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 448 | 243 | `` condition `!JList.contains(nodesWithRC, target)` → true `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 449 | 243 | `` condition `!JList.contains(nodesWithRC, target)` → false `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 4 cases) | killed |
| 450 | 243 | `` drop ! of `!JList.contains(nodesWithRC, target)` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 6 cases) | killed |
| 451 | 244 | `` delete `nodesWithPositionConstraint.push(target);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 452 | 245 | `` delete `JList.remove(nodes, target);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 3 cases) | killed |
| 453 | 247 | `` delete `nodesWithPCAndRC.push(target);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 2 cases) | killed |
| 454 | 248 | `` delete `JList.remove(nodesWithRC, target);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 455 | 263 | `` delete `nodesWithPositionConstraint.sort((a, b) => sub(positionChoiceInt(a), p` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 456 | 265 | `` delete `nodes.sort((a, b) => { switch (direction) { case Direction.UNDEFINED: ` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 457 | 270 | `` empty `case Direction.LEFT: return d2i(a.getY() - b.getY());` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 458 | 270 | `` `a.getY() - b.getY()`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 459 | 273 | `` empty `case Direction.UP: return d2i(a.getX() - b.getX());` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 460 | 273 | `` `a.getX() - b.getX()`: - → + `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 461 | 275 | `` literal 0 → 1 in `return 0;` `` | survived | survived | equivalent, P9 |
| 462 | 288 | `` condition `!hasPositionChoice(target)` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 463 | 288 | `` condition `!hasPositionChoice(target)` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 464 | 288 | `` drop ! of `!hasPositionChoice(target)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 465 | 290 | `` condition `t === 0` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 466 | 290 | `` condition `t === 0` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 467 | 290 | `` `t === 0`: === → !== `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 468 | 290 | `` literal 0 → 1 in `t === 0` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 469 | 290 | `` literal 1 → 2 in `add(JList.indexOf(nodesWithoutC, target), 1)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 470 | 291 | `` delete `JList.addAt(nodesWithoutC, index, node);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 471 | 295 | `` condition `t === 0` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 472 | 295 | `` condition `t === 0` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 473 | 295 | `` `t === 0`: === → !== `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 474 | 295 | `` literal 0 → 1 in `t === 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 475 | 295 | `` literal 1 → 2 in `sub(val, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 476 | 295 | `` literal 1 → 2 in `add(val, 1)` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 477 | 297 | `` condition `t === 0` → true `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/17) | killed |
| 478 | 297 | `` condition `t === 0` → false `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5) | killed |
| 479 | 297 | `` `t === 0`: === → !== `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 480 | 297 | `` literal 0 → 1 in `t === 0` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 481 | 300 | `` delete `node.setProperty(LayeredOptions.CROSSING_MINIMIZATION_POSITION_CHOICE_` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 482 | 301 | `` delete `node.setProperty(nodeProp, null);` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/5; 2 cases) | killed |
| 483 | 302 | `` delete `nodesWithPC.push(node);` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…) | killed |
| 484 | 316 | `` condition `hasPredOf(node)` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 485 | 316 | `` condition `hasPredOf(node)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 486 | 319 | `` delete `targets[0] = getElkNode(allNodes, stringProperty(node, nodeProp));` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 487 | 319 | `` literal 0 → 1 in `targets[0]` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 488 | 323 | `` delete `targets[1] = getElkNode(allNodes, stringProperty(node, nodeProp));` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 489 | 323 | `` literal 1 → 2 in `targets[1]` `` | survived | survived | equivalent, P10 |
| 490 | 326 | `` literal 0 → 1 in `t = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 491 | 326 | `` `t < targets.length`: < → <= `` | survived | survived | equivalent, P11 |
| 492 | 327 | `` `targets[t] ?? null`: default always `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 493 | 328 | `` condition `target !== null` → true `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 494 | 328 | `` condition `target !== null` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 495 | 328 | `` `target !== null`: !== → === `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 496 | 329 | `` delete `addNodeNextToTarget(node, t, target, lists);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 497 | 342 | `` delete `nodesWithPC.sort((a, b) => sub(positionChoiceOf(a), positionChoiceOf(b` `` | survived | killed (InteractiveLayeredGraphVisitorThrows: InteractiveLayeredGraphVisitor, position choice aga…; 2 cases) | killed |
| 498 | 346 | `` condition `pos < nodesWithoutC.length` → true `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 499 | 346 | `` condition `pos < nodesWithoutC.length` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 500 | 346 | `` `pos < nodesWithoutC.length`: < → <= `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 501 | 347 | `` condition `pos > 0` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 502 | 347 | `` condition `pos > 0` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 503 | 347 | `` `pos > 0`: > → >= `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 504 | 347 | `` literal 0 → 1 in `pos > 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 505 | 348 | `` delete `swapNodes(nodesWithoutC, pos);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 506 | 350 | `` delete `JList.addAt(nodesWithoutC, pos, node);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 507 | 352 | `` delete `nodesWithoutC.push(node);` `` | killed (InteractiveLayeredGraphVisitorUnboxing: InteractiveLayeredGraphVisitor: a null choice con…) | = | killed |
| 508 | 368 | `` empty `case Direction.LEFT: { let yPos = JList.get(nodesWithoutC, 0).getY(); ` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 509 | 369 | `` literal 0 → 1 in `JList.get(nodesWithoutC, 0)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 510 | 371 | `` delete `node.setProperty(LayeredOptions.POSITION, new KVector(node.getX(), yPo` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 511 | 372 | `` delete `yPos += node.getHeight() + PSEUDO_POSITION_SPACING;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 512 | 372 | `` `yPos += node.getHeight() + PSEUDO_POSITION_SPACING`: += → -= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 513 | 372 | `` `node.getHeight() + PSEUDO_POSITION_SPACING`: + → - `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 514 | 374 | `` delete `break;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 515 | 377 | `` empty `case Direction.UP: { let xPos = JList.get(nodesWithoutC, 0).getX() + m` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 516 | 378 | `` `JList.get(nodesWithoutC, 0).getX() + mul(mul(2, layerId), PSEUDO_POSIT`: + → - `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 517 | 378 | `` literal 0 → 1 in `JList.get(nodesWithoutC, 0)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 518 | 378 | `` literal 2 → 3 in `mul(2, layerId)` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 519 | 380 | `` delete `node.setProperty(LayeredOptions.POSITION, new KVector(xPos, node.getY(` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 520 | 381 | `` delete `xPos += node.getWidth() + PSEUDO_POSITION_SPACING;` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 521 | 381 | `` `xPos += node.getWidth() + PSEUDO_POSITION_SPACING`: += → -= `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 522 | 381 | `` `node.getWidth() + PSEUDO_POSITION_SPACING`: + → - `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 523 | 383 | `` delete `break;` `` | survived | survived | equivalent, P12 |
| 524 | 405 | `` delete `removeConstraintToOtherLayer(node, LayeredOptions.CROSSING_MINIMIZATIO` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testPredecessorAnd…) | = | killed |
| 525 | 406 | `` delete `removeConstraintToOtherLayer(node, LayeredOptions.CROSSING_MINIMIZATIO` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 526 | 413 | `` delete `lists.nodesWithPC.sort((a, b) => sub(positionIdOf(a), positionIdOf(b))` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/25) | killed |
| 527 | 415 | `` delete `translateNodesWithBothRC(lists);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 528 | 419 | `` delete `handleNodesWithPCAndRC( lists.allNodes, lists.nodesWithoutC, lists.nod` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 529 | 428 | `` delete `lists.nodesWithOneRC = sortRCNodes(lists.nodesWithOneRC, lists.allNode` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 530 | 429 | `` delete `sortNodesInLayer(lists.nodesWithPC, lists.nodesWithoutC, direction);` `` | killed (InteractiveLayeredGraphVisitorArms: InteractiveLayeredGraphVisitor, LayerConstraint and D…) | = | killed |
| 531 | 432 | `` delete `addNodesWithOneRC(lists);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 532 | 434 | `` delete `addNodesWithPC(lists.nodesWithPC, lists.nodesWithoutC);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 533 | 436 | `` delete `setPositionsInOrder(lists.nodesWithoutC, layerId, direction);` `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 534 | 447 | `` `position - 1`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 535 | 447 | `` literal 1 → 2 in `position - 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 536 | 452 | `` condition `JList.contains(chain, succ)` → true `` | survived | survived | equivalent, P13 |
| 537 | 452 | `` condition `JList.contains(chain, succ)` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 538 | 458 | `` `position + (chain.length - count)`: + → - `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 539 | 458 | `` `chain.length - count`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 540 | 462 | `` literal 0 → 1 in `i = 0` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 541 | 462 | `` `i < count`: < → <= `` | survived | survived | equivalent, P14 |
| 542 | 463 | `` condition `end >= nodes.length` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 543 | 463 | `` condition `end >= nodes.length` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 544 | 463 | `` `end >= nodes.length`: >= → > `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 545 | 464 | `` delete `break;` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 546 | 467 | `` delete `chain = getChainByLayerNodes(currentNode, nodes);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 547 | 469 | `` condition `chain.length + i <= count` → true `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 548 | 469 | `` condition `chain.length + i <= count` → false `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 549 | 469 | `` `chain.length + i <= count`: <= → < `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 550 | 469 | `` `chain.length + i`: + → - `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/26) | killed |
| 551 | 470 | `` delete `JList.removeAll(nodes, chain);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 552 | 471 | `` delete `swapNodeList.push(...chain);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 553 | 472 | `` delete `i += chain.length - 1;` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/10) | killed |
| 554 | 472 | `` `i += chain.length - 1`: += → -= `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/10) | killed |
| 555 | 472 | `` `chain.length - 1`: - → + `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/9) | killed |
| 556 | 472 | `` literal 1 → 2 in `chain.length - 1` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 557 | 475 | `` delete `end += chain.length;` `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3) | killed |
| 558 | 475 | `` `end += chain.length`: += → -= `` | survived | killed (LayeredLabelsVectors: sites/InteractiveLayeredGraphVisitor/mutants/3) | killed |
| 559 | 480 | `` delete `JList.addAllAt(nodes, position - count, swapNodeList);` `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 560 | 480 | `` `position - count`: - → + `` | killed (InteractiveLayeredGraphVisitorSites: InteractiveLayeredGraphVisitor, site rows (Sc2-Sc8) …) | = | killed |
| 561 | 497 | `` condition `node.hasProperty(property) && getElkNode(nodesOfLayer, stringProperty(` → true `` | killed (InteractiveLayeredGraphVisitor: InteractiveLayeredGraphVisitor (oracle rows) replays scen…) | = | killed |
| 562 | 497 | `` condition `node.hasProperty(property) && getElkNode(nodesOfLayer, stringProperty(` → false `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 563 | 497 | `` `node.hasProperty(property) && getElkNode(nodesOfLayer, stringProperty(`: drop `node.hasProperty(property)` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 564 | 497 | `` `node.hasProperty(property) && getElkNode(nodesOfLayer, stringProperty(`: drop `getElkNode(nodesOfLayer, stringProperty(node, pro… `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 565 | 497 | `` `getElkNode(nodesOfLayer, stringProperty(node, property)) === null`: === → !== `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |
| 566 | 498 | `` delete `node.setProperty(property, null);` `` | killed (InteractiveLayeredGraphVisitorTest: InteractiveLayeredGraphVisitorTest testSuccessorConst…) | = | killed |

## Why the survivors are equivalent

- **P1** (4). Without children the loop has no element, and the calls are inside the loop.
- **P2** (159). The target then stays in `nodesWithoutC` with a layer choice, and `initialLayers` skips such a node (`hasLayerChoice`). A skipped node does not raise `layerId` by itself: that needs a non-empty `nodesOfLayer`, which the next node would have closed as well. This guard and the removal cover each other; see 304.
- **P3** (184, 207). The two values are equal when `>` and `>=` differ, so the result is the same.
- **P4** (252). The first end of an edge is a port or a node; ports are handled before.
- **P5** (257). `contains(null)` is false: the list holds no null.
- **P6** (273). `checkStackDepth` throws above a limit. Here the depth is always 1.
- **P7** (304). `nodesWithoutC` never holds a node with a layer choice (`plans/unzipper-mutants/mutants.md`, proof P6). See 159.
- **P8** (354, 370). `nextPosition` starts at `position` and drops by the spacing at the first node. For a later node the mutant returns `position - spacing`, which is what `nextPosition` already is.
- **P9** (461). The switch names every `Direction`.
- **P10** (489). The target lands at index 2 instead of 1. The loop runs to the length of the array, and `addNodeNextToTarget` only asks whether the index is 0.
- **P11** (491). The extra step reads `undefined`, which `?? null` turns into the null the loop skips.
- **P12** (523). Falls through into `default`, which only breaks.
- **P13** (536). If `succ` is not in the chain, `count` is -1: the loop does not run, and an empty list is inserted at `position + 1`, which is at most the length.
- **P14** (541). In the extra step `chain.length + count <= count` is false, since a chain has at least one node. The step only changes `end` and `chain`, which nothing reads afterwards.
