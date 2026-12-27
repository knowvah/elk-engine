// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/golden/inputs
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7h layered-compound, T1, H2, H3, H5, H13) for the compound graph layout of
// org.eclipse.elk.alg.layered: CompoundGraphPreprocessor, CompoundGraphPostprocessor (with CrossHierarchyEdge and its comparator),
// HierarchicalNodeResizingProcessor, and the hierarchical driver ElkLayered.doCompoundLayout / hierarchicalLayout that interleaves the
// levels. The Java is the spec; this program only CALLS ELK APIs (reflection where a member is package-private) and records results; it
// embeds no ELK implementation. Expectations come from the oracle only, before any TypeScript of the mission exists.
// Run: tools/vectors/layered-compound-vectors.sh <outDir>   (the program's arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredCompoundVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script and tools/oracle/compound-sweep.sh go through it).
//   JDK 21's source launcher takes one file, so `java LayeredCompoundVectors.java` no longer compiles. The helpers hold the former single
//   file, cut at its section comments and kept in its order: LayeredCompoundVectorsEncoding, -Inputs, -Steps, -Models, -Families,
//   -SiteRows (the table of group sites, moved out of -Sites by issue #156), -Sites, -Sweep. They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredCompoundVectorsModels.levelPath) and what stays
//   in this file (LayeredCompoundVectors.Bug). parseLongArg moved to LayeredCompoundVectorsEncoding, beside the MAX_BYTES initializer that
//   calls it (a call into a later helper would initialize it early). Staying here: main, elkCommit(), the model table (the script greps
//   this file for it) and the exception classes Bug and Refusal. A record component read from another file goes through its accessor
//   (s.id()): the record's private field is visible only in the file that declares the record. The two program-wide static initializers sit
//   in LayeredCompoundVectorsEncoding with the constants they extend. EVERY HELPER'S NAME STARTS WITH "LayeredCompoundVectors": elkFrame
//   (in LayeredCompoundVectorsModels) tests that a stack frame's class name starts with it, to tell a recorder frame from an oracle frame.
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
// Plan dump (diagnosis): layered-compound-vectors.sh --plan-dump <tools/vectors dir> <modelsDir> <path>... [-o CONSTANT=value]...
//   prints "PLAN <path> <level path> <member>,..." per hierarchy level (a directory path is expanded to its .elkt / .json files).
// Sweep (T13, H5): layered-compound-vectors.sh --sweep <modelsDir> <outDir> | --dump <case id>... <modelsDir> <outDir> (from the repo
// root; tools/oracle/compound-sweep.sh runs them). Cases and line format: the header of the "--sweep / --dump" section of
// tools/vectors/LayeredCompoundVectors/LayeredCompoundVectorsSweep.java.
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// ORIGIN (B7: single-file launchers share no code): the logged-graph capture of Group sites is copied from LayeredLabelsVectors.java
// (7f2, T1: collectLogged, logged); the rest is copied from tools/vectors/LayeredLoopsVectors.java (7g, T1; itself copied from
// LayeredLabelsVectors, LayeredRoutingVectors, LayeredPlacementVectors and LayeredOrderVectors): the JSON helpers, the LGraph Dump, the C4
// Encoder and decode, importGraph/normalise/Base/phaseDump and the flat step interpreter (ops importGraph, normalise, setProperty,
// runProcessor, runPhase, layout, dump: no row of this file uses them yet, T14 may), Spec/execute/buildRows, strictNumbers/strictParse, the
// row timeout, PlanRecorder, the ELK JSON builders, the --plan-dump. The row format, the C4 values, the BFS guard, the re-run /
// build-twice / strict-parse / size checks are 7c's through 7g's (see their headers).
// NOT copied from the 7g file, to leave room for T13 (sweep, ~600 lines) and T14 (sites, ~400): the loops, wrapping, compaction and
// components families and scenarios, the self loop sites, the SelfLoopHolder summary (expected.selfLoops) and the "processor" step op, the
// 7e pipeline stop rows (runPipeline, levels), the label manager / interactive / logging / layoutCancelled ops and the "logged" dump, the
// refusal categories (no category remains: every IntermediateProcessorStrategy member is allowed, see SEVEN_H), the sweep.
//
// Output: ONE file <outDir>/layered-compound.json (2-space top level, one compact JSON row per line, trailing newline, under 16 MiB):
//   { jdk, oracle, rowCounts: { full, models, scenarios, sites }, rows }
//   row = { id, group, input, target, options, steps, prefix, expected }; ids are unique and stable. input = { path, sha256 } (vendored
//   file under test/golden/inputs, the sha256 in MODEL_TABLE) or { elk } (inline ELK JSON object: a prepared graph, recorded as the export
//   it is replayed from). target = null, steps = null, prefix = null on every row of this recorder. options = the option values applied
//   to the ROOT ElkNode after loading the input and before the layout: a map from option id to a C4 value, or null (a null value REMOVES
//   the property, i.e. setProperty(prop, null)); {} when the input carries its options. C4 values: { t: "bool"|"int"|"string"|"double", v }
//   (a double's v is its Double.toString text), { t: "enum", c: <simple class name, from org.eclipse.elk.core.options or
//   org.eclipse.elk.alg.layered.options>, n: <member> }; the enum classes used here are HierarchyHandling, Direction, EdgeRouting,
//   GreedySwitchType. Rows are built in memory in a fixed order, from lists and LinkedHashMaps only, and the whole build runs twice and
//   must agree byte for byte (the second run of the script is a cache hit). Every row is also run twice from a fresh import.
//
// How every row is run (full, models, scenarios): load the input, apply options to the root, check that no level has random seed 0,
//   then new RecursiveGraphLayoutEngine().layout(root, new BasicProgressMonitor()) with a TestController installed on the layered provider
//   (the engine resolves the hierarchy handling of INHERIT nodes and hands the root to LayeredLayoutProvider, which calls
//   ElkLayered.doCompoundLayout when the root is INCLUDE_CHILDREN). Seed properties are those of tools/oracle/run.sh (export and
//   identifier seed 1) so exported ids agree with refs/elk. A TS replay does the same through its engine and its test controller.
//
// Plans: expected.plans = { "<level path>": [member names] } captured by the controller in the real run (the first graph of a level; the
//   processors it was notified of, in order). Names are F4's: an IntermediateProcessorStrategy member name, "P<n>_<PHASE>/<STRATEGY>" for a
//   phase, GraphTransformer by position (DIRECTION_PREPROCESSOR first, DIRECTION_POSTPROCESSOR last), and, new in this file, the
//   simple class names "CompoundGraphPreprocessor" and "CompoundGraphPostprocessor" (not enum members: ElkLayered constructs them
//   directly, no enum in between; doCompoundLayout notifies them on the root graph). Hence the root level of a compound run starts with
//   CompoundGraphPreprocessor and ends with CompoundGraphPostprocessor. A nested level's list lacks the hierarchy aware processors
//   (the P3 layer sweep and the hierarchical greedy switch): hierarchicalLayout skips them on a nested graph without notifying, the
//   root runs them for every level. The level path is the ids of the ElkNodes from the root down joined by "/", a missing id as "" (so an
//   .elkt root without an identifier has the path "" and its child "o" the path "/o"; an inline input exported by this recorder has
//   ids on all nodes). A level path must be unique within a row.
//
// Group full (F4), id full/<family>/<model>/<variant>: expected = { layout, plans }; layout = compact exported ELK JSON of the root after the
//   engine run (as 7f: omitLayout false, omitZeroDimension false, omitZeroPositions false, unknown options omitted, non-finite numbers
//   as strings). model = the model id: tests/layered/<dir>/<name> -> "<dir>-<name>", tickets/layered/<name> -> "ticket-<name>",
//   examples/<dir>/<name> -> "examples-<dir>-<name>", realworld/ptolemy/**/<file> -> "ptolemy-<last token of the file name, lower case>";
//   inline graphs name themselves. A hierarchical model whose options vary (direction, routing) has them baked into its inline input on
//   every level that has children (options = {}, the 7f2 padding-0 precedent), except where noted. Families:
//     issues            the inputs of the nine suites Issue316, 455, 552, 596, 628, 665, 700, 701, 734 without H13's stress inputs (665 and
//                       hierarchicalLayoutMixing/588: out of scope), variant "default" (the suites' default configuration); Issue628Test's four
//                       @Configurators on the root of 628_hierarchyAwareLayoutProcessor as options: "hierarchical-two-sided"
//                       (crossingMinimization.greedySwitchHierarchical.type TWO_SIDED), "hierarchical-unset" (the same option null),
//                       "switch-two-sided" and "switch-unset" (crossingMinimization.greedySwitch.type); JG/EdgeCoordsTest.xtend's graph, verbatim
//                       ("edgecoords/default"; shapeCoords and edgeCoords only change the JSON import and export, not the layout).
//     include-children  the 20 inputs of tests/layered, tickets/layered and examples that set INCLUDE_CHILDREN (23 at the pin, minus 588, 665 and
//                       examples/hierarchy/hierarchicalLayoutMixing which use elk.stress, H13): variant "default" (the file's own options) and
//                       "<DIRECTION>-<ROUTING>" for DIRECTION RIGHT, LEFT, DOWN, UP x edgeRouting ORTHOGONAL, POLYLINE, SPLINES, baked in.
//     ptolemy-include   12 ptolemy hierarchical models (the four of test/golden/inputs/pipeline and eight vendored under compound/), each with
//                       hierarchyHandling INCLUDE_CHILDREN at the root only (row options) and the direction (variant RIGHT, LEFT, DOWN, UP)
//                       baked into every level that has children: the direction x mode cells H4's goldens leave out.
//     hierarchy-aware   inline graphs deep3 (a, c1{p, c2{q, c3{z, w}}}, five edges across the borders) and siblings: variants "sweepiness-<-1|0|0.1|1>"
//                       (crossingMinimization.hierarchicalSweepiness), "greedy-hierarchical-<off|one-sided|two-sided>", "include-below-root"
//                       (INCLUDE_CHILDREN on c1 only: mixed handling), "separate-below-include" (SEPARATE_CHILDREN on c1 under an INCLUDE_CHILDREN
//                       root); "child-strategy-median" (a child with another crossingMinimization.strategy: reviewAndCorrectHierarchicalProcessors
//                       throws UnsupportedGraphException, an oracle throw row, not recorded, T14 records it as a site).
//     resizer           HierarchicalNodeResizingProcessor on an inline compound node c (a, b, c{x, y} with two ports): variants constraints-<set>
//                       (nodeSize.constraints [], [PORTS], [NODE_LABELS], [PORT_LABELS], [MINIMUM_SIZE], two combinations, all with
//                       nodeSize.minimum (220, 160)), minimum-size-default (DEFAULT_MINIMUM_SIZE), minimum-size-down, content-alignment-*,
//                       padding-*, fixed-graph-size (nodeSize.fixedGraphSize), port-constraints-<free|fixed-side|fixed-order|fixed-pos> on the
//                       compound node, single-child and no-children (a node whose children array is empty is an ordinary node).
//
// Group models (H2), id models/<model>/<n>-<level path>-<SimpleClassName>/<variant>: one row per hierarchical STOP of one engine run.
//   The id embeds the level path verbatim, so it can hold more than four "/" separated segments (the variant is always the last one;
//   read expected.stop.levelPath, not the id). Models and variants: ticket-455_longHierarchicalEdges "default", "DOWN" (direction baked into
//   every level), "greedy-hierarchical-one-sided" and "greedy-hierarchical-two-sided" (crossingMinimization.greedySwitchHierarchical.type on
//   the root: one more stop each) and "median-sweep" (crossingMinimization.strategy MEDIAN_LAYER_SWEEP baked into every level);
//   edge_label_placement-hierarchy01 "default" and "DOWN"; ticket-552_hierarchySelfLoopPorts, ticket-160_externalPortDummyNullPointer and
//   ptolemy-clockdrifthierarchy "default" (the ptolemy model gets INCLUDE_CHILDREN at the root through options); and the inline graphs of
//   the model id "evidence" (see "Evidence models" at the end of this group).
//   WHEN a stop fires: ElkLayered notifies its TestController around every (graph, processor) pair through notifyProcessorReady /
//   notifyProcessorFinished (the Root variants when the graph has no parent node). doCompoundLayout notifies the two compound processors
//   directly: ready, process, finished on the ROOT graph, the preprocessor before hierarchicalLayout and the postprocessor after it.
//   hierarchicalLayout notifies every processor it runs; a hierarchy aware processor (a LayerSweepCrossingMinimizer: the P3 sweep and the
//   hierarchical greedy switch arm) runs, and is notified, on the root only, after every nested graph has reached it and paused; then the
//   nested graphs resume, deepest level first, and the root last. A stop is the state right AFTER such a "finished" notification, in
//   run order, numbered from 0 (index). The stops are exactly:
//     1. CompoundGraphPreprocessor on the root (index 0 when the engine root is the compound graph; in the resizer runs of "Evidence models"
//        the stops of a later compound node follow those of the earlier one). A TS replay finds this moment right after
//        compoundGraphPreprocessor.process returns in doCompoundLayout, before hierarchicalLayout starts;
//     2. every hierarchy aware processor on the root, in plan order: "P3_NODE_ORDERING/LAYER_SWEEP" (or MEDIAN_LAYER_SWEEP), then
//        "ONE_SIDED_GREEDY_SWITCH" / "TWO_SIDED_GREEDY_SWITCH" when the root's plan has the hierarchical greedy switch (both are the class
//        LayerSweepCrossingMinimizer: tell them apart by stop.processor);
//     3. HIERARCHICAL_NODE_RESIZER on every graph, nested graphs deepest first, the ROOT's last (the root run is a superset of H2's "each
//        nested graph" wording: the processor also resizes the root graph, and nothing else observes that);
//     4. CompoundGraphPostprocessor on the root (the last stop of a compound run; in the resizer runs of "Evidence models" the stops of the
//        next compound node and of the flat root follow). A TS replay finds it right after compoundGraphPostprocessor.process returns, at
//        the end of doCompoundLayout.
//   Nothing is selected from a plan: an engine run that makes no compound layout is a recorder bug (stops "skipped: 0" on stderr).
//   expected = { stop, tree }.
//     stop = { index: int, levelPath: <level path of the graph the processor ran on>, processor: <positional name as in plans: a member name,
//              "P3_NODE_ORDERING/LAYER_SWEEP", ..., "CompoundGraphPreprocessor", "CompoundGraphPostprocessor">, className: <Java simple class
//              name of the processor> }.
//     tree  = the WHOLE LGraph tree from the root graph at that moment (found from the notified graph by following getParentNode().getGraph()):
//              { graphs: [graph], crossHierarchyMap: null | [mapEntry] }.
//     graphs: depth-first pre-order, root first: the graph of a node is registered right after the node itself while the nodes of the
//       owning graph are walked, before the owner's next node. Paths: the graph "g<k>" (k = its position in `graphs`).
//       A graph's node list = its layerless nodes in order, then the nodes that only sit in a layer (layer by layer): node paths
//       "g<k>/n<i>" in that list order, port "g<k>/n<i>/p<j>" (index in the node's port list), node label "<node>/l<i>", port label
//       "<port>/l<i>", layer "g<k>/layer<n>", edge "g<k>/e<m>" (m = order of first meeting while walking the node list and, per node, its
//       ports in order, each port's outgoing edges then incoming edges; an edge of two graphs belongs to the first graph that meets it), edge
//       label "<edge>/l<i>".
//     graph = { path, levelPath: <the level path of its ORIGIN ElkNode>, size: [x, y], padding: [top, right, bottom, left], offset: [x, y],
//               properties, layerlessNodes: [node], layers: [[node path]], layerNodes: [node], edges: [edge] }  (all numbers are hex:
//               see below). layerNodes = the nodes that only sit in a layer, as node objects, layer by layer in the layers' node order (the
//               order of their paths), so that a stop after the layering observes laid-out nodes; a tree dump only (the 7f dump has none).
//     node  = { path, type: <LNode.NodeType name>, pos, size, margin: [top, right, bottom, left], padding, properties, ports: [port],
//               labels: [label], nested: null | <path of the nested graph in `graphs`> }. `nested` is the per-node nested graph link
//               (LNode.getNestedGraph(), what H2 calls nestedGraph).
//     port  = { path, side: <PortSide name>, pos, size, anchor, explicitAnchor, connectedToExternalNodes, margin, properties, labels,
//               incoming: [edge path], outgoing: [edge path] }.
//     edge  = { path, source: <port path or null>, target: <port path or null>, bendPoints: [[x, y]], labels, properties }; a null end is a
//               port outside the tree.   label = { path, text, pos, size, properties }.
//     Numbers (pos, size, margin, padding, offset, bend points): each double is its IEEE bits as 16 lower-case hex digits
//       (Double.doubleToLongBits); a NaN in a recorded value stops the recording.
//     properties = { "<option or internal id>": C4 }, sorted by id, all properties of the element EXCEPT the ids processors, random,
//       spacings, splines.route.start, the SelfLoopHolder, org.eclipse.elk.resolvedAlgorithm (a reflected provider pool) and
//       crossHierarchyMap (listed apart). C4 for a reference: { ref: <path> } for an LGraph element that is in the tree, { class: <Java class
//       name> } for one that is not (an element that left the graph, e.g. an original edge), { elk: <identifier or null> } for an ElkGraph
//       element (ORIGIN); an opaque object { class: <name> }; doubles as { t: "double", v: <Double.toString> }; sets { t: "set", c, items };
//       lists { t: "list", c, items }; a set or collection of references a sorted array of refs; other ELK objects { t: "obj", c, fields }.
//     mapEntry = { origEdge, segments: [{ edge, graph, type }] }: the CROSS_HIERARCHY_MAP property of the root graph (a HashMultimap<LEdge,
//       CrossHierarchyEdge>), one entry per key in the map's iteration order (insertion order under -XX:hashCode=2, H3), the values of a key
//       in the order of a stable sort with CrossHierarchyEdgeComparator(root graph) over the values' own iteration order (insertion order;
//       the TS twin reverses that order to show comparator ties). origEdge = the path of the original LEdge when it is in the tree, else
//       "orig/<k>" (k = the key's position in the list); edge = the path of CrossHierarchyEdge.getEdge() when in the tree, else
//       "seg/<k>/<i>" (i = position in the sorted values); graph = the path of CrossHierarchyEdge.getGraph(); type = PortType name
//       (INPUT, OUTPUT, UNDEFINED). Null when the property is not set: at every stop of a flat layered run
//       (the root of the resizer runs, see "Evidence models"), and at no stop of a compound run.
//   The row's input and options are those of a full row; the stops of one run share them.
//   Evidence models (issues #60, #165 and #237, EVIDENCE_MODEL_ROWS, model id "evidence", the variant names the graph; right after every
//   models row above, so none of them changes or moves). Inline graphs (input = { elk }, options = {}), every stop of the run recorded as above:
//     thickness             deepOutMerged (sites) with elk.edge.thickness 1 on e1 and 3 on e2. The merged dummy edges carry the larger
//                           thickness (CompoundGraphPreprocessor.java:802-804) at every stop before the postprocessor, which removes them:
//                           the last stop and the export do not show it.
//     resizerTopLevelChild  a root WITHOUT INCLUDE_CHILDREN holding one compound node c (hierarchyHandling INCLUDE_CHILDREN,
//                           nodeSize.constraints [MINIMUM_SIZE, PORTS], nodeSize.minimum (300, 250), portConstraints FIXED_SIDE, an EAST
//                           port ce and a SOUTH port cs, children x, y, edges x -> y, y -> ce, y -> cs). c's graph is the top-level graph
//                           of its own compound run and has no parent LNode, so HierarchicalNodeResizingProcessor skips graphLayoutToNode
//                           and the external port dummies keep the position resizeGraphNoReallyIMeanIt gave them (java:207-220): the
//                           stops of the resizer and of the postprocessor on c show it; in a nested graph getExternalPortPosition
//                           overwrites the same coordinate in the same call.
//     resizerTopLevelAxes   the same with two compound nodes: cw (minimum (300, 1), one EAST port: only the width grows) and ch (minimum
//                           (1, 250), one SOUTH port: only the height grows), for the two operands of the guard at java:205.
//   The two resizer runs are the only models runs whose engine root is not the compound graph. Their stops are those of items 1-4 for
//   each compound node, in the order the engine lays the nodes out (levelPath names the node), followed by the hierarchy aware
//   processors of the FLAT layout of the root (item 2 on a graph that is the root of an ordinary run: "P3_NODE_ORDERING/LAYER_SWEEP" and
//   the greedy switch, once per connected component). stopProcessor and StopRecorder are unchanged: they record these as they always did.
//
// Group scenarios, id scenarios/<Class>/<name>/<direction>: inline compound graphs of 3 to 12 nodes run as above (INCLUDE_CHILDREN set in the
//   graph at the root; children inherit it), in all four directions RIGHT, LEFT, DOWN, UP for parent-to-child, child-to-parent, both,
//   siblings, deep-mixed and ns-through, in RIGHT and DOWN for every other name. expected =
//   { layout, plans, stops: <number of stops>, tree: <the tree dump at the LAST stop, after CompoundGraphPostprocessor> }. Classes name the
//   Java class the graph aims at (they select rows, they are not a filter of what the run executes). CompoundGraphPreprocessor: parent-to-child,
//   child-to-parent, both, siblings, siblings-reverse, deep-in-long, deep-out-long, deep-in-short, deep-mixed, deep-between-levels (cross-hierarchy
//   edges parent to child, child to parent, between children of sibling compounds, three levels, short and long), ports-<free|fixed-side|
//   fixed-order> (external ports of the compound node), ns-out, ns-in, ns-through (north/south hierarchical ports, with POLYLINE and SPLINES
//   variants: the routing strategies of H8 (3)). CompoundGraphPostprocessor: edge-labels-<center|head|tail|all>, edge-labels-deep
//   (moveLabelsAndRemoveOriginalEdges, copyLabelsBack), comment-inside, comment-on-compound, edge-labels-inside, junctions-out, junctions-in
//   (orthogonal hyperedges across a border: clearJunctionPoints, copyJunctionPoints), routing-<polyline|splines>-<both|deep>. ElkLayered:
//   inside-self-loop, inside-self-loop-label, inside-self-loop-ports (insideSelfLoops.activate on the compound node, .yo on the edge) and
//   compound-self-loop-<plain|label|ports> (ordinary self loops on a compound node, SelfLoopPreProcessor.java:55,90,100).
//
// Group sites (T14, H2, H8, H12, F12 shape), id sites/<Class>/<name>[/<variant>]: inline compound graphs (input = { elk }, options = {})
//   and one vendored file, one row per scenario of plans/layered-compound/unreached.md (Sc1..Sc16, ids as the document names them) plus the
//   throw rows below. Appended after the scenarios, so no row of the other groups changes. A site row is one whole engine run, recorded as a
//   scenarios row (the run, the checks and the TestController are those of "Group scenarios"); the row's shape tells the four kinds apart:
//     run      expected = { layout, plans, stops, tree } exactly as a scenarios row (INCLUDE_CHILDREN in the graph; no hierarchical stop of
//              its own: the stops are observed, not selected). The TS replay of a scenarios row replays it.
//     logged   (Sc15, sites/JsonDebugUtil/loggedCompound) as run, with the engine run under new BasicProgressMonitor().withLogging(true);
//              expected additionally holds logged = { tags: [string], dot: [string], json: [string] } (copied from LayeredLabelsVectors:
//              collectLogged / logged): every graph the monitor tree logged, depth first (a monitor's own graphs before its sub-monitors',
//              sub-monitors in creation order), one entry per DOT/JSON pair, tags[i] = slotIndex + "-" + name. A JSON text is compared as
//              the landed labels twin does (test/helpers/layered-labels-replay-logged.ts: textual line comparison, never JSON.parse; the
//              identity hash of every object is "@1" under -XX:hashCode=2, normalizeIdentityHashes). What the compound graph adds to the
//              text: the property "crossHierarchyMap" of every logged ROOT graph (HashMultimap.toString: "{<key>=[<value>, <value>], ...}",
//              the entries in insertion order, the values of a key in the multimap's own order, here NOT the comparator order of the tree
//              dump) with, per value, CrossHierarchyEdge.toString() = "<PortType>:<LEdge.toString()>" (e.g. "OUTPUT:e_root.c.e1
//              0[n_root.c.d.x] -> 0[n(external_port)_0]"; LEdge.toString is "e_<origin id> " followed by the source and target as
//              "<port index>[<node toString>]"); a nested graph is written by JsonDebugUtil as the "children" of its node (no separate entry).
//     worked   (issue #60, sites/ElkLayered/recursiveWork) as run, with the engine run under a WorkRecorder, a BasicProgressMonitor that
//              overrides its two protected hooks: doBegin(name, newTotalWork, topInstance, maxHierarchyLevels) keeps the task name and
//              the total work, and doSubTask(work, maxHierarchyLevels) returns a WorkRecorder (configured as the base class configures
//              its sub-monitor), so the whole monitor tree records. expected additionally holds work = [{ task: string, work: int }]:
//              one entry per monitor of the tree that began, depth first (a monitor before its sub-monitors, sub-monitors in creation
//              order; a monitor that never began has no entry). The work of a begin is a Java float; every begin of the run passes a
//              whole number (a count of processors or of nodes), so it is written as an int, and any other value stops the recording.
//              A TS replay runs under the same kind of monitor and compares the list exactly. What it observes that no other field
//              does: the total ElkLayered.hierarchicalLayout announces, the sum of the processor counts of every graph of the
//              hierarchy (ElkLayered.java:225-235, "Recursive hierarchical layout").
//     throws   expected = { throws: { class, message, frame } }: the oracle run threw inside ELK (the first frame outside this program is
//              an org.eclipse.elk frame, as ORACLE THROWS below). class = the exception's fully qualified Java class name; message =
//              getMessage() or null (a JDK 21 helpful NullPointerException message names the failed access and is JVM text: compare the
//              class and frame, not the message, for a NullPointerException); frame = the first org.eclipse.elk frame as "File.java:line".
//              The row's run-twice check covers it (the second run must throw the same class, message and frame). There is no layout, no
//              plans, no tree: a replay must throw from the corresponding TS site.
//   Rows (kind): Sc1..Sc8 and Sc10..Sc16 as run (Sc15 logged); Sc9 sites/ElkLayered/childStrategyThrow throws (UnsupportedGraphException,
//   ElkLayered.java:344); sites/SplineSegment/anchorYWithoutPortCoordinate/{DOWN,UP} throws (ticket 040 with direction and SPLINES baked
//   into every level that has children; NullPointerException, SplineSegment.java:247); sites/ElkGraphImporter/selfLoopInCompoundNode throws
//   (input = { path, sha256 } of tickets/layered/425_selfLoopInCompoundNode.elkt loaded from the file with its own options;
//   NullPointerException, ElkGraphImporter.java:1205); sites/CompoundGraphPreprocessor/hierarchicalPortFIXED_RATIO throws and
//   .../hierarchicalPortFIXED_POS runs (a compound node c, port p without an explicit side at (0, 13), edges a -> p outside and p -> x
//   inside, direction RIGHT, INCLUDE_CHILDREN; the oracle decides which, see the row). A throw outside a row of kind throws is an oracle
//   throw (the row is not recorded).
//   Arm search rows (issue #59, landed with #156; the last four of SITE_ROWS, so they stand before the throw rows): the graphs of
//   tools/arm-search/north-south (its generate.ts derives each from the guards of the arms it reaches; the arms per row are in
//   test/helpers/layered-compound-site-arms.json). All run rows: a root with INCLUDE_CHILDREN, direction RIGHT, and one compound node c
//   (portConstraints FIXED_SIDE) around the chain x0 -> x1 -> x2 -> x3. The variant names the side of c's ports; a northern port is routed
//   by SouthToNorthRoutingStrategy, a southern one by NorthToSouthRoutingStrategy:
//     sites/HierarchicalPortOrthogonalEdgeRouter/splitSegment/{north,south}   p1 -> x1, p1 -> x3, x0 -> p2, x2 -> p2: two segments with
//                                                     critical dependencies both ways; the router splits one, so the strategy sees a split
//                                                     partner (java:72) and a dummy segment (java:47).
//     sites/HierarchicalPortOrthogonalEdgeRouter/straightEdge/{north,south}   p1 -> x1, x2, x3 with x2 0.003 wider than the others: in a
//                                                     segment that is not straight as a whole, the ends of one edge differ by 5e-4, less
//                                                     than the straight edge tolerance (java:62).
//   Evidence rows (issue #60, EVIDENCE_ROWS, appended after every row above so that none of them changes or moves): graphs on which a
//   recorded field observes a statement the earlier rows reach without observing it. Each was chosen with a one-token mutant of the port
//   that survived every earlier row and that the row kills (plans/compound-mutant-rows/items.md). All run rows, direction RIGHT,
//   INCLUDE_CHILDREN at the root, nodes 30 by 30, ports 4 by 4 unless stated (the last one is of kind worked):
//     sites/CompoundGraphPreprocessor/mergeInDeep     c{d{x}}, x's WEST port xp, edges a1 -> xp and a2 -> xp from outside c (the mirror of
//                                                     deepOutMerged): the second edge reuses the external input port one level up, and
//                                                     the reused port is not added to the created ports again (java:433).
//     .../mergeOffOut                                 deepOutMerged with mergeHierarchyEdges false on c and d: one external port per edge
//                                                     (the !mergeExternalPorts operand, java:750).
//     .../outThenParent, parentThenOut                c{d{x[xp EAST]}} with an EAST port cp on c; xp -> b (outside c) and xp -> cp, in both
//                                                     JSON orders: the edge that ends at the parent's port gets a port of its own although
//                                                     an exported one exists (the parentEndPort operand, java:750). The importer puts the
//                                                     outside edge first whatever the JSON order.
//     .../inThenParent, parentThenIn                  the mirror: xp WEST, a WEST port cq on c, a -> xp and cq -> xp.
//     .../flowInside, flowPlain, flowYoInactive,      c{x} with free ports p1, p2 (no side), inside edges p1 -> x, x -> p1, x -> p2, p2 -> x and
//     flowInsideRev, flowPlainRev                     one self loop of c: p1 -> p2 with insideSelfLoops.yo on the edge and
//                                                     insideSelfLoops.activate on c (flowInside), without yo (flowPlain), with yo but
//                                                     without activate (flowYoInactive), and p2 -> p1 with and without yo (the Rev rows).
//                                                     The loop decides the sign of each port's net flow (calculateNetFlow, java:829),
//                                                     and the side of a free port's dummy follows the sign.
//     sites/HierarchicalNodeResizingProcessor/nonSquarePort   a -> c{x} through a WEST port 4 by 10 and a NORTH port 10 by 4 of c
//                                                     (portConstraints FIXED_SIDE): graphLayoutToNode passes the port's width and height to
//                                                     getExternalPortPosition in that order (java:86).
//     sites/CompoundGraphPreprocessor/mergedThickness deepOutMerged with elk.edge.thickness 1 on e1 and 3 on e2, and a second node z in d
//                                                     behind an edge x -> z. The merged dummy edge takes the larger thickness
//                                                     (java:792-794); in d it is a long edge past z's layer, and its long edge dummy is as
//                                                     high as the edge is thick, so the layout shows the value after the postprocessor
//                                                     has removed the dummy edge itself.
//     sites/HierarchicalNodeResizingProcessor/resizerTopLevelChild, resizerTopLevelWidth, resizerTopLevelHeight
//                                                     a root WITHOUT INCLUDE_CHILDREN (direction RIGHT, crossingMinimization.strategy NONE
//                                                     and greedySwitch.type OFF, so that its own flat layout runs no hierarchy aware
//                                                     processor and makes no stop) holding one compound node with hierarchyHandling
//                                                     INCLUDE_CHILDREN, nodeSize.constraints [MINIMUM_SIZE, PORTS], portConstraints
//                                                     FIXED_SIDE, two children and an edge between them: c (nodeSize.minimum (300, 250),
//                                                     an EAST port ce and a SOUTH port cs, edges y -> ce, y -> cs), cw (minimum (300, 1),
//                                                     one EAST port: only the width grows) and ch (minimum (1, 250), one SOUTH port: only
//                                                     the height grows). The compound node's graph is the top-level graph of its own
//                                                     compound run and has no parent LNode, so HierarchicalNodeResizingProcessor skips
//                                                     graphLayoutToNode and the external port dummies keep the coordinate
//                                                     resizeGraphNoReallyIMeanIt shifted (java:203-220, the guard at :205): the tree at
//                                                     the last stop, the postprocessor on that node, shows it. In a nested graph
//                                                     getExternalPortPosition overwrites the same coordinate in the same call, and the
//                                                     export never shows it. The engine root of these rows is not the compound
//                                                     graph (as in the two resizer runs of "Evidence models", group models):
//                                                     levelPath and the plans name the compound node.
//     sites/ElkLayered/recursiveWork (kind worked)    the graph of fixedSideOut (two levels: root and c) under a WorkRecorder.
//
// ORACLE THROWS: a row whose oracle run throws inside ELK (the first frame outside this program is an org.eclipse.elk frame) is not
//   recorded; the recorder prints "ORACLE THROWS <row id> <exception>: <message> at <first ELK frame>" and "oracle throws: n rows" on stderr
//   (the JDK 21 source launcher masks short-stack exceptions, so they are caught and printed inside the recorder). The rows are
//   deterministic: the second build throws the same rows. Every other exception stops the recording.
//
// REFUSAL: a plan member outside the ported sets (an IntermediateProcessorStrategy member outside SEVEN_B..SEVEN_H, P1-P5, or a processor
//   class this file cannot name) exits 1 naming the row. No refusal category remains and INCLUDE_CHILDREN is not refused by option.
//
// OUT OF SCOPE (H13): a model whose hierarchy names an algorithm the classpath does not register (elk.stress) is skipped and counted on
//   stderr ("out of scope (algorithm): n"), never recorded. tickets/layered/588, 665 and examples/hierarchy/hierarchicalLayoutMixing are
//   never vendored; when COMPOUND_MODELS_DIR names the models repository (the script sets it if the directory exists) the program audits on
//   stderr that every INCLUDE_CHILDREN file of tests/layered, tickets/layered and examples is vendored (in MODEL_TABLE) or out of scope,
//   and fails on any other (a new input would otherwise be missed). The audit reads outside the cache key and changes no output.
//
// Size (journaled, COMPOUND_STATS=1 prints the bytes and rows per family): no family needed a trim; the whole ref stays well under 16 MiB.
//
// Identity hashes: the script runs the JVM with -XX:+UnlockExperimentalVMOptions -XX:hashCode=2 so identity-hashed collections iterate in
//   insertion order (AD-10, H3; up to 10 entries, then HashMap treeifies); main fails without it. The crossHierarchyMap, the dummyNodeMap and
//   the postprocessor's dummyEdges are the identity-hashed containers of this brief (H3).
//
// Diagnosis aids (environment, output unchanged when unset): COMPOUND_FILTER=<text> builds only rows whose id contains the text (no coverage
//   check, one build); COMPOUND_MARKERS=1 writes "ROW <id>" to stdout per row; PHASE_TRACE=1 one stderr line per row; COMPOUND_STATS=1
//   prints the bytes and rows per family; COMPOUND_CAP_MB=<n> raises the size cap for a measuring run (never for the ref).
//   A filtered run must not populate the cache: run it with ELK_VECTORS_CACHE=off.
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class LayeredCompoundVectors extends LayeredCompoundVectorsSweep {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    // SHA-256 of every vendored input read, "<sha256>  repo:<path under the repo root>". Keep these lines: the shell
    // script parses them (grep for 64 hex digits, two spaces, "repo:"). The table is the list of every model of this recorder: the
    // model path is the part after inputs/ (and after compound/ or pipeline/, the directories that mirror the models repository).
    static final String MODEL_TABLE = """
2a8c92c4bc09ec6df71b05b2103ece4abb752d2cc29a38dcb30fa425e975f91d  repo:test/golden/inputs/compound/examples/hierarchy/hierarchicalEdges.elkt
27e70b2d7ffa62bb0a2395601d2c1767af82ed9d344d11da3ba1a1e96016d5f3  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/continuous_squarewave_SquareWave.json
8a94078c57c919e216dd3458de32f15f8a690563e8d9c2017e96be8189b751af  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/ddf_ifthenelse_IfThenElseFSM.json
afc265ab78822e7138a8fb951b83f0cc4ae808b03b06452195cffbedfb1c90e7  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/de_clockdrift_ClockDrift.json
224fd8fb507eeb6c6c1a15d351cf5db66d7f6517d045b28ab5662d7c7a7ca244  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/de_ptidesmergetomultiframe_PtidesMergeToMultiFrame.json
facf21d1c587b9f15b834459b4cb01ce4cd6206c688fa88becb22971a0a17596  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/ptera_carwash_CarWashDE.json
2e23cc9f65202c00b4634a1864eff8a8183ce2ab5d2fb47f47ad77ee763445f2  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/ptides_actuatorpattern_ActuatorPattern.json
ec9850fbc2745563f905a4e0d1451b3290f1b810219aa73828de7256ad838100  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/ptolemy_robot_RandomWalkIntruder.json
1c4d0de140c5b38c55570bb175b2c5dfa3100fb0720efb0528eb6ae0ae1f4d86  repo:test/golden/inputs/compound/realworld/ptolemy/hierarchical/wireless_personalareanetwork_BluetoothNodes.json
4236b093561e2d4030cc727c25887d73e1f6ff6d8b6b4a8d6bd4a3feacc1b31d  repo:test/golden/inputs/compound/tests/layered/edge_label_placement/hierarchy01.elkt
7cff0e561ce5a2506fbc50537738c27807768f45328f7b2170dd3b81884b4724  repo:test/golden/inputs/compound/tests/layered/edge_label_placement/hierarchy_center_edge_label_problem.elkt
5f6f2c283523c1c4d2e9776d50ef0a446f42c21c0cf018e6f5601463e4c10851  repo:test/golden/inputs/compound/tickets/layered/040_includeChildrenWithFixedOrder.elkt
ff71c3d8969ca744b878002eebcf386315825928ae67d9f052da7e937bbf1cf2  repo:test/golden/inputs/compound/tickets/layered/155_greedySwitchFails.elkt
04e4043f52ed96d92828d348df81f836cfd21d324bd900ecd470b5374eb88f5c  repo:test/golden/inputs/compound/tickets/layered/160_externalPortDummyNullPointer.elkt
a907f7a43910365c7edba50d0d88be4b5e01407fbd60fa54ce95629d5953ef4b  repo:test/golden/inputs/compound/tickets/layered/288_selfLoopsCauseNPE_a.elkt
70de5a62f64e234d1e0857d83fdff377d240277957f18df1b89030456562307e  repo:test/golden/inputs/compound/tickets/layered/288_selfLoopsCauseNPE_b.elkt
2d7c720bb3d222326f1e1efc811c731ce1434e4e46028e5a61e4dedda2d926d4  repo:test/golden/inputs/compound/tickets/layered/316_wrongGraphSizeWithIncludeChildren.elkt
c4a5e11912141ca16097c194e25e3241a15a2f83db04116863c9e66bc42f8085  repo:test/golden/inputs/compound/tickets/layered/316_wrongGraphSizeWithIncludeChildren2.elkt
866425e365b9fa39aa61d676f5c6305a7ebdf149ae60845dabac35c6789b34f8  repo:test/golden/inputs/compound/tickets/layered/352_selfLoopNPEorAIOOBE.elkt
3b24acef4aca227321b20e57b843a5c33baedbc150ba4d39bc0b79809b1a039d  repo:test/golden/inputs/compound/tickets/layered/425_selfLoopInCompoundNode.elkt
8d4d6c32f364d7762fd33da6e7598f63ebfb348afe751a653b7697c86c062f4d  repo:test/golden/inputs/compound/tickets/layered/455_longHierarchicalEdges.elkt
7bd86bdbb96289ae9f65925f3182df723c69f9b4804f9f2bf9b26d8083d59c8b  repo:test/golden/inputs/compound/tickets/layered/455_shortHierarchicalEdges.elkt
83d376646bc17240ca3415a35b7ee1ae7bcd95562dea6ca053493bad27bdfad1  repo:test/golden/inputs/compound/tickets/layered/552_hierarchySelfLoopPorts.elkt
c67c945ce57f50d328a5c97db584ea7d6db5e044e960f447b1a738bf63084547  repo:test/golden/inputs/compound/tickets/layered/596_outsideHierarchicalPortLabels.elkt
1e21879f181703feefddb887a761465a49d27e92b212f328f3c6c2c0488ef216  repo:test/golden/inputs/compound/tickets/layered/628_hierarchyAwareLayoutProcessor.elkt
7637117cf3f93f0ac31519458436bb69821b132adb42de27726b52a7b6071ab6  repo:test/golden/inputs/compound/tickets/layered/700_brokenHierarchyHandling.elkt
264c396d5ce65a2d92c9239506ef2cc14040e89d94eb22b66b929965c013729f  repo:test/golden/inputs/compound/tickets/layered/701_portLabels.elkt
8cc03ddf742f3fd654712eb63fbcc00435fdd5ae904891da3524c9f88c7ac778  repo:test/golden/inputs/compound/tickets/layered/724_includeChildrenModelOrder.elkt
ab3e2cb9b71b47ae2437c6ee00bd32d7aedae8cc3e75f114a34609c2669a8ecf  repo:test/golden/inputs/compound/tickets/layered/734_nodeEdgeSpacingFlat.elkt
880730e2c8bfd68ba4f0f170e4ab81fd0aec10750c544e836cf524a3398cc77f  repo:test/golden/inputs/compound/tickets/layered/734_nodeEdgeSpacingFlatMoreComplex.elkt
f561f2fd1ec30158e71d9fd076376fc20a7fa1ac0acffb8463160897af54e1e3  repo:test/golden/inputs/compound/tickets/layered/734_nodeEdgeSpacingHierarchical.elkt
a78212a04054c839dce3f947456062160c5d668370c43a0945e0e395d865c57b  repo:test/golden/inputs/pipeline/realworld/ptolemy/hierarchical/comm_scrambler_Scrambler.json
ce3418acfa52e7afca791ec96756021d02268d6996185bc588e974e00c702f70  repo:test/golden/inputs/pipeline/realworld/ptolemy/hierarchical/de_afdx_AFDXMulticastSimple.json
8d3f9d6477c3849c5406992c893b0d365cab19e225802d0442b47a3bb537c3c2  repo:test/golden/inputs/pipeline/realworld/ptolemy/hierarchical/de_clockdrift_ClockDriftHierarchy.json
7a3828beab03773ed1e6acac596c7ef2d7fc7038ce36af07da2ebcf69eaf04a7  repo:test/golden/inputs/pipeline/realworld/ptolemy/hierarchical/de_switch_CrossbarSwitch.json
""";

    static final class Bug extends RuntimeException {
        Bug(String message) {
            super(message);
        }
    }

    /** A pipeline row whose prefix names a processor outside the 7b set (exit 1, B4). */
    static final class Refusal extends RuntimeException {
        final String member;
        Refusal(String message, String member) {
            super(message);
            this.member = member;
        }
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && (args[0].equals("--sweep") || args[0].equals("--dump"))) {
            try {
                sweepMain(args);
            } catch (Exception | Error e) {
                throw e;
            } catch (Throwable t) {
                throw new IllegalStateException(t);
            }
            return;
        }
        if (args.length > 0 && args[0].equals("--plan-dump")) {
            planDump(args);
            return;
        }
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        setup(args[1]);
        String file;
        try {
            file = buildAll();
            if (FILTER == null) {
                String again = buildAll();
                if (!file.equals(again)) {
                    throw new IllegalStateException("two builds differ\n" + clip(file, again) + "\n" + clip(again, file));
                }
                auditModelsDir();
            }
        } catch (Refusal r) {
            System.err.println("refused: " + r.getMessage());
            System.exit(1);
            return;
        }
        Files.createDirectories(Path.of(args[0]));
        long bytes = file.getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MAX_BYTES) {
            throw new IllegalStateException(OUTPUT + " is " + bytes + " bytes, over the 16 MiB cap");
        }
        Files.writeString(Path.of(args[0], OUTPUT), file, StandardCharsets.UTF_8);
        strictParse(Path.of(args[0], OUTPUT));
        System.err.println("strict JSON parse ok, " + OUTPUT + " bytes " + bytes);
    }
}
