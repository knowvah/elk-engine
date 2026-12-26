// SPDX-License-Identifier: EPL-2.0
// vector-cache inputs: test/corpus/elkt-curated/tests/layered/port_label_placement/inside_compound_nodes_01.elkt
// vector-cache inputs: test/corpus/elkt-curated/tickets/layered/273_insideSelfLoopsWithLabels.elkt
// java-program shared: shared/LayeredGraphRecorder.java
// Generates frozen JVM reference vectors (AD-13, mission 7a, T10, L4, X5, X6) for the org.eclipse.elk.alg.layered
// framework branches the oracle replays of mission 7a leave untaken (plans/layered-framework/unreached.md: scenario
// groups S1-S22). The Java is the spec; this program only CALLS ELK public APIs (and, where a member is not public,
// reflection on it) and records results; it embeds no ELK implementation.
// Run: tools/vectors/layered-site-vectors.sh <outDir>
//      (program arguments: <outDir> <tools/vectors dir>)
// A MULTI-FILE program (issue #143, the method of #50): this entry file plus the helper sources in tools/vectors/LayeredSiteVectors/,
//   compiled by javac and started by jp_run of tools/vectors/java-program.sh (the script goes through it). JDK 21's source launcher takes
//   one file, so `java LayeredSiteVectors.java` no longer compiles. The helpers hold the former single file, cut at its section comments
//   and kept in its order: LayeredSiteVectorsEncoding, -Context, -OpsCore, -OpsUtil, -Rows, -SitesCore, -SitesAdapters, -SitesTransform,
//   -SitesLate. They are ONE CHAIN OF SUPERCLASSES that ends in this class, for two reasons:
//     (1) a superclass is initialized before its subclass (JLS 12.4.1), so every static initializer runs in the single file's textual
//         order, before main, as it did;
//     (2) a class inherits static members and member types, so a helper names everything an earlier helper declares without a
//         qualifier, as the single file did.
//   A helper qualifies only what it does not inherit: a member of a later helper (LayeredSiteVectorsRows.parseLongArg) and what stays
//   in this file (LayeredSiteVectors.Bug). Staying here: main, elkCommit(), the model table (the script greps this file for it) and the
//   exception class Bug. A record component read from another file goes through its accessor (s.id()): the record's private field is
//   visible only in the file that declares the record. EVERY HELPER'S NAME STARTS WITH "LayeredSiteVectors".
// Code review: helpers and entry reference each other and use wildcard imports, so a nested type added to one could
//   shadow another. Revisit if a nested type is added to a helper or entry file (redo the T2 check of the journal).
//
// Output <outDir>/layered-sites.json (2-space top level, one compact JSON row per line, trailing newline):
//   { jdk, oracle, rowCounts: { "<site>": n }, rows: [row...] }
//   row = { id, site, input, steps, expected }; ids are "site/<group>/<name>", unique and stable. site = the 7a class
//   under test (rowCounts is keyed by it, its values sum to rows.length): LGraphUtil, Spacings, Tarjan, LGraphAdapters,
//   ElkGraphTransformer, ElkGraphLayoutTransferrer, LNode, LEdge, LPort, LGraph, LLabel, LayeredLayoutProvider,
//   IHierarchyAwareLayoutProcessor, enums, LayeredSpacings, NodeFlexibility.
//   input = the prepared ELK graph exported by ElkGraphJson.forGraph(root).omitLayout(false).omitZeroDimension(false)
//   .omitZeroPositions(false).omitUnknownLayoutOptions(true).prettyPrint(false) (the NS1 flags) under system property
//   org.eclipse.elk.graph.json.exportSeed=1, embedded as JSON, or null. With an input the interpreter starts with the
//   re-imported ELK root bound to the name "elk"; with null it starts with a new LGraph() bound to "g0".
//   steps = [ { op, on, args, as } ] (as omitted for a call whose result is not recorded), interpreted in order.
//   expected = { <as label>: value } in step order. A step that throws (an ELK or JDK exception, not an interpreter
//   error) records { "exception": { "class": "<simple name>", "message": "<message>" } } as its label's value and the
//   run continues; a message has its object hashes ("@" + 3 or more hex digits) masked as "@<hash>". Such a step has a
//   label. Doubles are 16 lowercase hex digits, String.format("%016x", Double.doubleToLongBits(d)) (-0.0 kept); a
//   NaN fails the recording. Enums, ids, names and class names are strings. A JVM-worded message (the "Cannot invoke
//   ..." helpful NullPointerException text, the "Index n out of bounds for length m" texts) is the JDK 21 text.
//
// Names. Every step addresses elements and objects by name. Elements imported by importGraph carry T1's positional
//   names ("g0" the first LGraph, "g0/n3" its 4th layerless node, "g0/n3/p1" a port, "g0/e2" an edge, "g0/n3/l0" a node
//   label, "g0/n3/p1/l0" a port label, "g0/e2/l0" an edge label; the nested graph of the first node having one is
//   "g1", and so on, see the LGraph dump below) and keep them when they move. A new<Class> op, or an op returning a
//   Handle (marked <h> below), names its new object by the step's label (an alias when the object already has a name).
//   Any other element met for the first time in a result is named "x/<kind><k>" (kind g, n, p, e, l, layer, o; k counts
//   the auto names of the kind from 0, skipping taken names), in the order results are produced. The ELK root is "elk".
//   Arguments are: names (strings) of elements/objects, null, hex doubles (the scenario author's doubles), ints,
//   booleans, enum constant names (PortSide, PortType, Direction, PortConstraints, LNode.NodeType), a point [hx, hy],
//   a list of names, or a C4 value (below). Statics have on = null; receivers are the "on" name.
//   Result encodings: a double 16-hex; a boolean/int/string as is; an enum its name; an element or object its name; an
//   adapter { "adapter": <name>, "of": <name of the adapted LGraph/LNode/LPort/LLabel/LEdge> }; a KVector a point
//   [hx, hy]; an ElkMargin/ElkPadding/LMargin/LPadding [top, right, bottom, left] hex; an Iterable/array a list of
//   encodings; getProperty and getIndividualOrDefault the C4 value (below); exportElk and dumpLGraph raw JSON.
//   Raw ELK JSON (input, exportElk results) is post-processed so the file is strict JSON: Gson's lenient writer emits
//   non-finite doubles as bare tokens, so in number-token positions (after ':', ',' or '[', outside strings) Infinity,
//   -Infinity and NaN become the strings "Infinity", "-Infinity" and "NaN". dumpLGraph and every other recorded double
//   are 16-hex raw bits and unaffected (Infinity is 7ff0000000000000). The run ends by strict-parsing the written file
//   (Gson JsonReader, default non-lenient mode) and fails if that does not succeed.
//
// C4 values (T1 / MetaDataVectors): {t:"bool",v}, {t:"int",v}, {t:"string",v}, {t:"double",v:"<Double.toString>"},
//   {t:"enum",c:"<Type>",n:"<NAME>"}, {t:"set",c:"<Type>",items:["<NAME>"]} (EnumSet), {t:"list",c:"<class>",items:[]},
//   {t:"obj",c:"<class>",fields:{}}, {ref:"<name>"} an LGraphElement, {elk:"<ELK id>"} an ElkGraphElement, a list of
//   those, null. Argument-only extensions (setProperty): {t:"chain",v:[[hx,hy]...]} a KVectorChain, {t:"vector",
//   v:[hx,hy]} a KVector, {t:"individualSpacings",v:{<property id>:<C4>}} an IndividualSpacings, a JSON list of C4
//   values (an ArrayList). Types of enums are the simple names of the option enums, "LNode.NodeType" for NodeType.
//   Properties are addressed by id (CoreOptions, LayeredOptions, InternalProperties, LabelManagementOptions,
//   LabelSide and LabelDummySwitcher fields; ids are equal when the properties are).
//
// Ops. Signature = the Java call; <h> marks a Handle result; "(x/y)" a receiver choice by type. Every new<Class> op
//   must have a label.
//   new<Class> (the label names the element): newLGraph() new LGraph(); newLNode(graph|null) new LNode(LGraph);
//     newLPort(); newLEdge(); newLLabel(text|null) new LLabel(String); newLLabelDefault() new LLabel();
//     newLayer(graph) new Layer(LGraph); newPropertyHolder() new MapPropertyHolder() <h>; newSpacings(graph)
//     new Spacings(LGraph) <h>; newTarjan([edges]) new Tarjan(List<LEdge>, List<Set<LNode>>, HashMap<LNode,Integer>)
//     with fresh lists <h>; newElkGraph() ElkGraphUtil.createGraph() <h>; newElkNode (on ElkNode parent)
//     ElkGraphUtil.createNode(ElkNode) <h>; newElkEdge (on parent) ElkGraphUtil.createEdge(ElkNode) <h>.
//   ELK helpers: elkSetIdentifier(id) setIdentifier; elkSetDimensions(w, h) setDimensions; elkAddSource(shape)
//     getSources().add; elkAddTarget(shape) getTargets().add; elkFind(id) the ElkGraphElement of the ELK root (on "elk")
//     whose getIdentifier() is id <h>.
//   Geometry (on an LGraph / LShape / Layer, or an adapter): setSize(x, y) getSize().x/y = (GraphElementAdapter.setSize);
//     setPosition(x, y) (LShape.getPosition(), GraphElementAdapter.setPosition); setOffset(x, y) LGraph.getOffset();
//     setAnchor(x, y) LPort.getAnchor(); setMargin(t, r, b, l) LNode/LPort.getMargin() (NodeAdapter/PortAdapter.setMargin);
//     setPadding(t, r, b, l) LNode/LGraph.getPadding() (NodeAdapter.setPadding); getSize, getPosition, getOffset,
//     getAnchor, getMargin, getPadding (the same getters, adapters included); getActualSize LGraph.getActualSize();
//     bendPointsAdd(x, y) LEdge.getBendPoints().add(new KVector(x, y)); getBendPoints() the KVectorChain.
//   Properties: setProperty(id, C4) IPropertyHolder.setProperty(IProperty, value); hasProperty(id) (holders and
//     adapters); getProperty(id) the C4 value (holders and adapters); getVolatileId(), setVolatileId(i) (adapters).
//   state(ids|null): an observable record of an element. LGraph { path, size, padding, offset, parentNode,
//     layerlessNodes, layers, properties }; LNode { path, type, pos, size, margin, padding, graph, layer, ports, labels,
//     nested, properties }; LPort { path, node, side, pos, size, anchor, explicitAnchor, connectedToExternalNodes,
//     margin, labels, incoming, outgoing, properties }; LEdge { path, source, target, bendPoints, labels, properties };
//     LLabel { path, text, pos, size, properties }; Layer { path, graph, size, nodes, properties }. properties = the
//     C4 values of the properties set on the element, keys sorted, restricted to the listed ids (null: all set ones).
//   toString() Object.toString; getDesignation() LGraphElement.getDesignation(); getText() LLabel/LabelAdapter.getText().
//   LGraph and Layer: layerlessAdd(node) getLayerlessNodes().add; layerlessRemove(node) ...remove (boolean);
//     layersAdd(layer) getLayers().add; getLayers(); getLayerlessNodes(); setParentNode(node|null); getParentNode();
//     getNodes() (GraphAdapter.getNodes / Layer.getNodes); getGraph() (Layer/NodeAdapter/LNode.getGraph);
//     layerlessAt(i) getLayerlessNodes().get(i) <h>; portAt(i) (on LNode) getPorts().get(i) <h>.
//   LNode: setLayer(layer|null) setLayer(Layer); setLayerAt(i, layer|null) setLayer(int, Layer); getLayer(); setType(t);
//     getType(); getPortsOfType(type) getPorts(PortType); getPortsOfSide(side) getPorts(PortSide);
//     getPortsOfTypeAndSide(type, side) getPorts(PortType, PortSide); cachePortSides(); getPortSideView(side) the
//     sublist; portSideViewGet(side, i); portSideViewSize(side); portSideViewSet(side, i, port) set (returns the old
//     port); getNestedGraph(); setNestedGraph(graph|null); isInlineEdgeLabel(); borderToContentAreaCoordinates(h, v);
//     getInteractiveReferencePoint() (a point or null).
//   Shared by type: getPorts() (LNode.getPorts / NodeAdapter.getPorts); getLabels() (LNode/LPort/LEdge/NodeAdapter/
//     PortAdapter/EdgeAdapter); labelsAdd(label) (LNode/LPort/LEdge); getIncomingEdges(), getOutgoingEdges() (LNode,
//     LPort, PortAdapter, NodeAdapter); getConnectedEdges() (LNode, LPort); getIndex() (LNode, LPort, Layer);
//     getSide() (LPort, PortAdapter, LabelAdapter).
//   LPort: setNode(node|null); getNode(); setSide(side|null); setExplicitlySuppliedPortAnchor(b);
//     isExplicitlySuppliedPortAnchor(); setConnectedToExternalNodes(b); isConnectedToExternalNodes();
//     getAbsoluteAnchor(); getName(); getDegree(); getNetFlow(); getPredecessorPorts(); getSuccessorPorts();
//     getConnectedPorts().
//   LEdge: setSource(port|null); setTarget(port|null); setTargetAndInsertAtIndex(port|null, i); getSource();
//     getTarget(); reverse(graph, adaptPorts); isSelfLoop(); isInLayerEdge(); getOtherPort(port) getOther(LPort);
//     getOtherNode(node) getOther(LNode).
//   LGraphUtil (static, on = null): LGraphUtil.resizeNode(node, size, movePorts, moveLabels); offsetGraph(graph, dx,
//     dy); offsetGraphs([graphs], dx, dy); placeNodesHorizontally(layer, xoffset); findMaxNonDummyNodeWidth(layer,
//     respectMargins); computeGraphProperties(graph); createPort(node, endpoint|null, type, graph) <h>;
//     provideCollectorPort(graph, node, type, side) <h> (null for PortType.UNDEFINED); initializePort(port,
//     constraints, direction, anchor|null); createExternalPortDummy(holder, constraints, side, netFlow, portNodeSize,
//     portPosition, portSize, direction, graph) <h> (holder is any IPropertyHolder, here an LPort); getExternalPortPosition(
//     graph, dummy, w, h); isDescendant(child, parent); changeCoordSystem(point, oldGraph, newGraph) (returns the
//     moved point); getIndividualOrInherited(node, id) (C4); getDirection(graph); getMinimalModelOrder(graph).
//   Spacings: getHorizontalSpacingNodes(n1, n2) / getVerticalSpacingNodes (LNode overloads); getHorizontalSpacingTypes(t1,
//     t2) / getVerticalSpacingTypes (NodeType overloads); getHorizontalSpacingElements(e1, e2) (the LGraphElement
//     overload); Spacings.getIndividualOrDefault(node, id) (C4); NodeFlexibility.getNodeFlexibility(node) (an enum name);
//     optionTargetFilter(id) LayeredSpacings.OPTION_TARGET_FILTER.apply(holder, property) (boolean).
//   Tarjan (on the newTarjan object): resetTarjan(graph); tarjan(graph); stronglyConnected(node);
//     tarjanComponents() the filled list of components (each a HashSet<LNode>, whose iteration order is identity-hash
//     dependent, so its members are sorted by name) in discovery order; tarjanComponentIds() the node -> component
//     index map as { name: index } sorted by name. Names sort with digit runs compared numerically.
//   LGraphAdapters (statics on = null, results <h>): LGraphAdapters.adaptGraph(graph) adapt(LGraph);
//     adaptGraphTransparent(graph, ns) adapt(LGraph, boolean); adaptGraphFiltered(graph, ns, comments, filter)
//     adapt(LGraph, boolean, boolean, Predicate) with filter "all" (n -> true), "normal" (type == NORMAL) or "none"
//     (n -> false); adaptNode(node, ns) adapt(LNode, boolean); adaptLabel(label) adapt(LLabel). On adapters:
//     adapterAt(what, i) the i-th adapter of getNodes / getPorts / getLabels / getIncomingEdges / getOutgoingEdges
//     (what = nodes, ports, labels, incoming, outgoing, edgeLabels) <h>; adapterItems(what) the whole list;
//     adapterElement() the adapted element (reflection on the field "element"); sortPortList() NodeAdapter.sortPortList();
//     isCompoundNode(); hasCompoundConnections(); LGraphAdapters.compare(port1, port2) DEFAULT_PORTLIST_SORTER.compare.
//     Adapters are cached by the Java adapters: repeated calls return the same adapter objects.
//   Transform (on "elk" unless noted): importGraph(targetId|null) new ElkGraphTransformer().importGraph(root or the node
//     whose identifier is targetId); the imported LGraphs, nodes, ports, edges and labels are named by T1's positional
//     scheme (above) and the LGraph is returned; dumpLGraph() (on g0) T1's whole-graph dump under system property
//     org.eclipse.elk.graph.json.exportSeed=1 (below); applyLayout() (on an LGraph) new ElkGraphTransformer().
//     applyLayout(lgraph); applyLayoutNonMutating() (on an LGraph) ElkGraphLayoutTransferrer.applyLayoutNonMutating(
//     lgraph) <h> (an ElkNode); exportElk() (on an ElkNode) the NS1 ELK JSON export, raw; getOriginIdentifier()
//     (on an LGraphElement) ElkGraphTransformer.getOriginIdentifier; layout("basic" | "cancelled") (on "elk")
//     new LayeredLayoutProvider().layout(root, monitor) with a BasicProgressMonitor, or one whose isCanceled() is
//     true; hierarchyAwareClasses() the sorted binary names of every class of the layered jar assignable to
//     IHierarchyAwareLayoutProcessor other than the interface; isHierarchyAware("LayeredLayoutProvider" |
//     "ElkLayered") instanceof IHierarchyAwareLayoutProcessor for a new instance.
//   enumInfo(binaryName): by reflection on an enum class, { class (simple name; "LNode.NodeType" for the nested one),
//     constants: [{ name, ordinal, toString }], valueOfMiss: the exception of valueOf("NO_SUCH_CONSTANT"),
//     compareTo: { firstToLast, lastToFirst, firstToFirst }, methods: { <name>: { <CONSTANT>: value } } } for every public
//     non-static method the enum class declares itself with no parameter (a value per constant) or one parameter of
//     its own type (a { <CONSTANT>: { <CONSTANT>: value } } matrix, NodeFlexibility.isAtLeast); the create() factories
//     of CycleBreakingStrategy, LayeringStrategy, CrossingMinimizationStrategy and NodePlacementStrategy are never
//     called (X, excluded).
//
// LGraph dump (dumpLGraph, T1 verbatim): { graphs: [graph] }, graphs in pre-order (root first, then the nested graph
//   of the first node that has one, recursively, then the next such node). Paths are positional ("g<k>", "g0/n3",
//   "g0/n3/p1", "g0/e2", "g0/n3/l0", "g0/n3/p1/l0", "g0/e2/l0"); nodes of a graph are numbered layerlessNodes first,
//   then any node found only in a layer; edges per graph in the order node, port, outgoing edge (then incoming edges not
//   seen yet).
//     graph = { path, size, padding, offset, properties, layerlessNodes: [node], layers: [[node path]], edges: [edge] }
//     node  = { path, type, pos, size, margin, padding, properties, ports: [port], labels: [label], nested: path|null }
//     port  = { path, side, pos, size, anchor, explicitAnchor, connectedToExternalNodes, margin, properties,
//               labels: [label], incoming: [edge path], outgoing: [edge path] }
//     edge  = { path, source, target, bendPoints: [[x, y]], labels: [label], properties }  (source/target: port paths)
//     label = { path, text, pos, size, properties }
//   size, pos, anchor, offset are [x, y]; margin, padding are [top, right, bottom, left]; all hex doubles.
//
// Groups (S1-S22 of unreached.md) and their rows; labels are listed with the shapes they record.
//   S1  site/lgraphutil/resizeNode/{free,fixed}-move-{none,ports,labels,both}: one node 40x30 (PORT_CONSTRAINTS FREE or
//       FIXED_POS), a port per side, six node labels; resizeNode(n1, (80, 60), movePorts, moveLabels). Labels: node (state with
//       NODE_SIZE_CONSTRAINTS), <port>.after, <label>.after (states).
//   S2  site/lgraphutil/coordinates/*: g0 (padding, offset) -> P (nested g1: padding, offset) -> Q (nested g2); A, B in g1, C in
//       g2; edges with bend points, one with junction points, labels. offsetGraph, offsetGraphs, isDescendant (booleans),
//       changeCoordSystem (points), actualSizeAndAnchors (getActualSize, getAbsoluteAnchor), borderToContentAreaCoordinates (4 flag
//       pairs), interactiveReferencePoint-{center,top-left} (getInteractiveReferencePoint of A and B).
//   S3  site/lgraphutil/layers/*: one layer; placeNodesHorizontally-{alignments,clamp-left,clamp-right,clamp-both} (node states
//       after), findMaxNonDummyNodeWidth (per DIRECTION, with and without margins).
//   S4  site/lgraphutil/graphProperties/{right,down,up,left,all-free,empty}: computeGraphProperties three times (fresh, again,
//       pre-filled set); recorded: g0 GRAPH_PROPERTIES and each node's PORT_CONSTRAINTS (getProperty).
//   S5  site/lgraphutil/ports/*: createPort-{free,merge-edges,hypernode}-no-endpoint (every direction x PortType),
//       createPort-with-endpoint-{sized,zero-size}, provideCollectorPort, initializePort-undefined-side-<direction>,
//       initializePort-undefined-side-explicit-anchor, initializePort-{zero-size,defined-side,border-offset-preset}; recorded: port states and GRAPH_PROPERTIES.
//   S6  site/lgraphutil/externalPorts/*: <side>-{implicit,explicit}-anchor-{negative,positive}-offset (FIXED_POS),
//       fixed-order-{index,no-index}-<side>, fixed-ratio-<side>, fixed-side-<side>, fixed-side-undefined,
//       free-<direction>-netflow-{positive,zero,negative}; recorded: dummy, dummyPort, holder states, position (the
//       returned point), dummy.moved.
//   S7  site/lgraphutil/other/{individualOrInherited,minimalModelOrder,direction}.
//   S8  site/spacings/{horizontal,vertical}-{nodes,node-types} (every filled cell of the precomputed tables, found by
//       reflection on the private arrays; node pairs plain/plain, individual/plain, plain/individual, individual/individual),
//       horizontal-elements (UnspecifiedSpacingException rows), individualOrDefault.
//   S9  site/tarjan/reversed-{none,2,2-4-8,0-1-2-...}, direct-visit; recorded per node TARJAN_ID, TARJAN_LOWLINK,
//       TARJAN_ON_STACK (suffix .reset .run .again .afterReset), edge IS_PART_OF_CYCLE, components, componentIds.
//   S10 site/lgraphAdapters/*: graph-adapter, graph-adapter-transparent, graph-adapter-filter-{all,normal,none}, node-adapters,
//       node-adapter-standalone, port-adapters-{plain,transparent}, label-and-edge-adapters, sortPortList, portComparator.
//       The graph is layered by steps (X4): layers L0, L1; N/S port dummy D (PORT_DUMMY), TOP/BOTTOM_COMMENTS.
//   S11 site/transform/externalPorts/*, S12 insideSelfLoops/*, S13 hierarchy/*, S14 misc/*: ELK JSON cases; steps
//       importGraph(target) as "graph", dumpLGraph as "lgraph", applyLayout, exportElk as "elk" => expected { graph:
//       "g0", lgraph, elk }. A case whose import throws (the exception is the label "graph"; no further step) records
//       only that. S14 also has steps-built rows (invalid-edge-no-source|target-{flat,hierarchical} on ELK objects built by steps,
//       apply-layout-without-origin) and target-offset (TARGET_OFFSET set on the first imported edge).
//   S15 site/transform/nonMutating/*: the non-throwing S11-S14 cases (and layered-<case>: the imported nodes of every LGraph
//       moved into one new layer per graph plus a LONG_EDGE dummy), curated-* (two curated models, see MODEL_TABLE),
//       lgraph-without-origins, target-offset; steps importGraph, applyLayoutNonMutating as "nm", exportElk(nm) as "elk".
//   S16 site/lnode/{setLayer,getPorts,edgeIterables,portSideView,getIndex,getGraph,isInlineEdgeLabel,strings}.
//   S17 site/ledge/{endpoints,reverse-{plain,adaptPorts}-collect-{none,input,output,both},reverse-unlinked,queries,strings}.
//   S18 site/lport/{setNode,setSide,edges,strings,absoluteAnchor}.
//   S19 site/strings/{lgraph,llabel,origin-identifiers-{root-id,empty-root-id},origin-set-by-steps,hierarchyAware} and
//       site/provider/{flat,include-children,cancelled,include-children-cancelled}: provider rows record the ELK JSON after
//       layout(...) (label "elk"); hierarchyAware records { classes, LayeredLayoutProvider, ElkLayered }.
//   S20 site/enums/<SimpleName>: 35 rows, the 32 option enums of org.eclipse.elk.alg.layered.options, LayeredPhases,
//       ComponentOrderingStrategy and NodeType (the brief's "35 option enums" counts these 35); label "enum" = enumInfo.
//   S21 site/layeredSpacings/targetFilter/{graph,node,edge,port,label,layer,plain}: optionTargetFilter over one option id
//       per distinct target set of the registered options (the smallest id) plus InternalProperties.ORIGIN (no option data).
//   S22 site/nodeFlexibility/{none,port-position,node-size-where-space-permits,node-size,graph-without-default}.
//   The U list (unreached.md) and the X factory arms get no rows. Group coverage, the cross-check printed at the end of
//   the run: every group has at least one row, every row belongs to a group, rowCounts sums to rows.length.
//
// Round trip and stability: for every row with an input (1) the prepared ELK graph is exported to input, (2) input is
//   re-imported with ElkGraphJson.forGraph(String).toElk() and the steps (re-read from their serialised JSON, so a replay
//   sees exactly what the file holds) run on it: that outcome is the recorded expected, (3) the steps also run on a freshly
//   prepared original and the row fails if its outcome differs byte for byte. The whole row is built twice from scratch
//   and the two serialisations must be byte-identical. The output must stay under 16 MiB (L3; raised from 5 MB on 2026-11-03).
//
// SHARED SINCE #211: the JSON helpers, the LGraph Dump and the C4 Encoder that this header calls copied are now
//   tools/vectors/shared/LayeredGraphRecorder.java, the root of the chain of superclasses.
// Code copied from tools/vectors/LayeredFrameworkVectors.java (single-file launchers cannot share code), in that single file before
//   #143: lines 636-871 (the LGraph Dump class, pair/quad/margin/single), lines 873-1020 (the C4 Encoder and its helpers; adapted: an
//   optional `namer` hook names an element on first encounter), lines 1139-1212 (Raw, json, write, hex, str; adapted: hex throws Bug on
//   NaN). Everything else is new. The program embeds no ELK implementation.
//
// Curated models (S15): the cache key covers this source and, through the "// vector-cache inputs:" lines, the two model files
//   read; their SHA-256 is also pinned in MODEL_TABLE below and tools/vectors/layered-site-vectors.sh checks the same lines before
//   every run (warm or cold).
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import org.eclipse.elk.alg.layered.options.LayeredMetaDataProvider;
import org.eclipse.elk.alg.layered.options.LayeredOptions;
import org.eclipse.elk.core.data.LayoutMetaDataService;
import org.eclipse.elk.core.labels.LabelManagementOptions;
import org.eclipse.elk.graph.text.ElkGraphStandaloneSetup;

public class LayeredSiteVectors extends LayeredSiteVectorsSitesLate {
    /** The pinned ELK commit: the recorder script passes tools/oracle/ELK_COMMIT as -Delk.commit (issue #96). */
    static String elkCommit() {
        String commit = System.getProperty("elk.commit");
        if (commit == null || !commit.matches("[0-9a-f]{40}")) {
            throw new IllegalStateException("system property elk.commit is " + commit
                + ", not a 40-digit sha; run this recorder through its tools/vectors/*-vectors.sh script");
        }
        return commit;
    }

    // SHA-256 of every curated model read (group S15), "<sha256>  repo:<path under the repo root>". Keep these lines:
    // the shell script parses them.
    static final String MODEL_TABLE = """
9e2fc4996c51a290ea1bf387e6611005e557ca39dc1cdc7e57c92c2adc029ad0  repo:test/corpus/elkt-curated/tests/layered/port_label_placement/inside_compound_nodes_01.elkt
fdf40c543b7543ce9711e3b62dfb87ac198ea223eb3a381b047e83491a6b02dd  repo:test/corpus/elkt-curated/tickets/layered/273_insideSelfLoopsWithLabels.elkt
""";

    // ------------------------------------------------------------------------------------------------------------
    // Steps

    /** A scenario or interpreter bug: stops the recording; never recorded as a row's expected exception. */
    static final class Bug extends RuntimeException {
        Bug(String message) {
            super(message);
        }
    }

    public static void main(String[] args) throws Exception {
        elkCommit(); // refuse before the first row is recorded, not at the stamp, when the pin was not passed
        LayoutMetaDataService svc = LayoutMetaDataService.getInstance(new ClassLoader(null) { });
        svc.registerLayoutMetaDataProviders(new LabelManagementOptions(), new LayeredMetaDataProvider(),
                new LayeredOptions());
        System.setProperty(SEED_PROPERTY, "1");
        ElkGraphStandaloneSetup.doSetup();
        REPO = Path.of(args[1]).toAbsolutePath().normalize().getParent().getParent();
        discoverProperties();
        discoverEnums();
        registerOps();
        groups();
        buildScenarios();

        List<Row> rows = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        Map<String, Integer> counts = new TreeMap<>();
        for (Scn s : SCENARIOS) {
            if (!ids.add(s.id())) {
                throw new IllegalStateException("duplicate row id " + s.id());
            }
            rows.add(stableRow(s));
            counts.merge(s.site(), 1, Integer::sum);
        }
        if (System.getProperty("site.skipCrossCheck") == null) {
            crossCheck(rows, counts);
        }

        StringBuilder out = new StringBuilder("{\n  \"jdk\": ");
        str(out, System.getProperty("java.version"));
        out.append(",\n  \"oracle\": \"").append(elkCommit()).append("\",\n  \"rowCounts\": {");
        int k = 0;
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            out.append(k++ == 0 ? "" : ", ").append('"').append(e.getKey()).append("\": ").append(e.getValue());
        }
        out.append("},\n  \"rows\": [\n");
        for (int i = 0; i < rows.size(); i++) {
            out.append("    ").append(rows.get(i).json()).append(i + 1 < rows.size() ? ",\n" : "\n");
        }
        out.append("  ]\n}\n");
        long bytes = out.toString().getBytes(StandardCharsets.UTF_8).length;
        if (bytes > MAX_BYTES) {
            throw new IllegalStateException("output is " + bytes + " bytes, over the 16 MiB cap (L3)");
        }
        Files.createDirectories(Path.of(args[0]));
        Files.writeString(Path.of(args[0], OUTPUT), out, StandardCharsets.UTF_8);
        strictParse(Path.of(args[0], OUTPUT));
        System.err.println("strict JSON parse ok");
        System.err.println("rows " + rows.size() + " " + counts + " bytes " + bytes);
    }
}
