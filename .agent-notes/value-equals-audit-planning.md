<!-- SPDX-License-Identifier: EPL-2.0 -->

# Planning notes: value-equals-audit (issue #121, 2026-11-26)

## Observation: the CodeQL JS database carries no TypeScript types

- **Context**: Looking for a type-driven query over the port's `===` comparisons (item 3).
- **Finding**: A query on `.codeql/db-js` selecting `EqualityTest` operands whose `getType()` is a `TypeReference`
  named `KVector`, `Pair`, `LayoutAlgorithmData`, `ElkRectangle` or `TEdge` returned 0 rows; CodeQL warns that
  `getType` and `TypeReference` are deprecated. The extractor no longer records TS types by default.
- **Impact**: CodeQL cannot answer "what type is this operand" here. Use the tsc language server (next note).
- **Confidence**: High

## Observation: `tsc --lsp --stdio` (TypeScript 7.0.2) answers hover with the operand's type

- **Context**: TypeScript 7 has no JS compiler API, so a type query needs another route.
- **Finding**: The native binary `node_modules/@typescript/typescript-darwin-arm64/lib/tsc --lsp --stdio` speaks LSP.
  After `initialize`, `initialized` and `textDocument/didOpen`, `textDocument/hover` on an identifier returns plaintext
  such as `const found: Pair<number, number>` (`src/alg/mrtree/intermediate/CompactionProcessor.ts:201`),
  `const leftNode: TNode` (`:360`) and `(parameter) dir: Direction` (`:213`). The first hover took 224 ms, later ones
  0-7 ms. The server sends requests of its own (for example `workspace/configuration`); answer them with
  `result: null`, or it waits.
- **Impact**: About 7,000 candidate sites (ast-grep, non-test `src/`: `===` 3,650, `!==` 1,718, `.includes` 58,
  `.indexOf` 60, `.has` 150, `.add` 624, `.get` 640, `.set` 210, `.delete` 34) can be typed in minutes.
- **Confidence**: High

Probe (`$TMPDIR/p121/lspprobe.mjs`, run from the repo root with `node`):

```js
// SPDX-License-Identifier: EPL-2.0
import { spawn } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';
const root = process.cwd();
const p = spawn(path.join(root, 'node_modules/@typescript/typescript-darwin-arm64/lib/tsc'), ['--lsp', '--stdio'], {
  cwd: root,
});
let buf = Buffer.alloc(0);
const pend = new Map();
let id = 0;
p.stdout.on('data', (d) => {
  buf = Buffer.concat([buf, d]);
  for (;;) {
    const s = buf.indexOf('\r\n\r\n');
    if (s < 0) break;
    const len = +/Content-Length: (\d+)/.exec(buf.slice(0, s).toString())[1];
    if (buf.length < s + 4 + len) break;
    const msg = JSON.parse(buf.slice(s + 4, s + 4 + len));
    buf = buf.slice(s + 4 + len);
    if (msg.id !== undefined && pend.has(msg.id)) {
      pend.get(msg.id)(msg);
      pend.delete(msg.id);
    } else if (msg.id !== undefined && msg.method) {
      send({ jsonrpc: '2.0', id: msg.id, result: null });
    }
  }
});
p.stderr.on('data', (d) => process.stderr.write(d));
const send = (m) => {
  const s = JSON.stringify(m);
  p.stdin.write(`Content-Length: ${Buffer.byteLength(s)}\r\n\r\n${s}`);
};
const req = (method, params) =>
  new Promise((r) => {
    const i = ++id;
    pend.set(i, r);
    send({ jsonrpc: '2.0', id: i, method, params });
  });
const note = (method, params) => send({ jsonrpc: '2.0', method, params });
const uri = (f) => 'file://' + path.join(root, f);
await req('initialize', { processId: process.pid, rootUri: 'file://' + root, capabilities: {} });
note('initialized', {});
const f = 'src/alg/mrtree/intermediate/CompactionProcessor.ts';
note('textDocument/didOpen', {
  textDocument: { uri: uri(f), languageId: 'typescript', version: 1, text: fs.readFileSync(f, 'utf8') },
});
const lines = fs.readFileSync(f, 'utf8').split('\n');
for (const [ln, word] of [
  [360, 'leftNode'],
  [201, 'found'],
  [213, 'dir'],
]) {
  const ch = lines[ln - 1].indexOf(word);
  const t0 = Date.now();
  const h = await req('textDocument/hover', {
    textDocument: { uri: uri(f) },
    position: { line: ln - 1, character: ch },
  });
  console.log(ln, word, Date.now() - t0, 'ms', JSON.stringify(h.result?.contents).slice(0, 160));
}
p.kill();
```

## Observation: a typed enumeration of every collection call takes three seconds

- **Context**: Sizing items 1 and 2 against the Java.
- **Finding**: `EqCalls2.java` below extends #47's program (`plans/linkedlist-int32-cleanup/audit.md` § 5). It prints
  every call on a `Collection`/`Map`/`Multimap`/`Multiset`/`Table`/`Stream`/`Iterable` receiver, every static call on
  `Objects`, `Collections`, `Arrays`, Guava `Iterables`/`Iterators`/`Sets`/`Lists`/`Maps`/`Immutable*`, `Collectors`
  and the Xbase helpers, and every `equals`. Over the 39 `src`/`src-gen`/`xtend-gen` directories of the 18 in-scope
  bundles in the oracle worktree, with the oracle jars plus the third-party bundles on the classpath (so the generated
  options classes resolve, unlike #47's run): **10,791 calls in 2.9 s**, no error output. It needs `-Xss16m` only as a
  precaution. `filt.mjs` keeps the equality-relevant ones: **1,868** (Set ops 459, Map key ops 830, List
  `contains`/`indexOf`/`remove(Object)`… 147, `equals` 282, `Objects.equals` 51, `Objects.hash`/`hashCode` 10,
  `Sets.newHashSet` 42, `Sets.newLinkedHashSet` 20, `Sets.intersection` 5, `ImmutableSet.of` 2, `Collections.disjoint`
  2, `Collectors.toSet` 8, `Stream.distinct` 4, plus 6 `Arrays.copyOf` to drop). **768** of them have a value-`equals`
  or unresolved (`Object`, type variable) key or element type; 178 of those are `Multimap<Set<PortSide>, …>` calls
  (`ComponentGroup`, translation rule 6.1), one container.
- **Zero hits**, which item 1 can cite: `removeIf`, `Collections.frequency`, `Sets.difference`/`union`/
  `symmetricDifference`, Guava `Iterables.contains`/`indexOf`/`frequency`/`removeAll`/`elementsEqual`, and any
  `::equals` method reference (`grep` over the bundles' `src`).
- **Impact**: The filter is a planning sketch: its value-type regex also matched `alg.common` identity classes (`CNode`,
  `NNode`). T1 reruns it and narrows it to the 20 classes plus `Double`/`Float`, collections and unresolved types.
- **Confidence**: High (counts); Medium (the filter's precision)

Classpath and run (from the repo root; the `sed` range follows `tools/oracle/elkt-sweep.sh`, check it before reuse):

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c 'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')
O=$HOME/git/knowvah/elk-oracle/plugins/org.eclipse.elk; DIRS=()
for b in core core.debug.grandom graph graph.json graph.text graph.json.text alg.common alg.layered alg.mrtree \
  alg.radial alg.force alg.disco alg.rectpacking alg.spore alg.topdownpacking alg.vertiflex alg.graphviz.dot \
  alg.graphviz.layouter; do for d in src src-gen xtend-gen; do [ -d $O.$b/$d ] && DIRS+=($O.$b/$d); done; done
nice -n 10 java -Xss16m -cp "$CP" EqCalls2.java "$CP" "${DIRS[@]}" > typed.tsv
node filt.mjs   # reads typed.tsv, writes eqrows.json and ve.tsv
```

```java
// SPDX-License-Identifier: EPL-2.0
import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;

/** Every call whose receiver is a Collection/Map/Multimap/Multiset/Table/Stream, or a static call on
 *  Objects/Collections/Arrays/Iterables/Iterators/Sets/Lists/Maps/Collectors/Objects/ImmutableSet...
 *  Usage: java -cp <cp> EqCalls2.java <classpath> <src dir>... */
public final class EqCalls2 {
  static final Set<String> STATIC_OWNERS = Set.of("java.util.Objects", "java.util.Collections", "java.util.Arrays",
      "com.google.common.collect.Iterables", "com.google.common.collect.Iterators", "com.google.common.collect.Sets",
      "com.google.common.collect.Lists", "com.google.common.collect.Maps", "java.util.stream.Collectors",
      "com.google.common.base.Objects", "com.google.common.collect.ImmutableSet", "com.google.common.collect.ImmutableMap",
      "com.google.common.collect.ImmutableList", "com.google.common.collect.HashMultimap",
      "com.google.common.collect.HashMultiset", "com.google.common.collect.LinkedHashMultimap",
      "com.google.common.collect.ArrayListMultimap", "com.google.common.collect.HashBiMap", "java.util.Set",
      "java.util.Map", "java.util.List", "org.eclipse.xtext.xbase.lib.IterableExtensions",
      "org.eclipse.xtext.xbase.lib.CollectionLiterals", "org.eclipse.xtext.xbase.lib.ObjectExtensions",
      "org.eclipse.xtext.xbase.lib.Conversions");
  static final List<String> RECEIVERS = List.of("java.util.Collection", "java.util.Map",
      "com.google.common.collect.Multimap", "com.google.common.collect.Multiset", "com.google.common.collect.Table",
      "java.util.stream.Stream", "java.lang.Iterable");

  public static void main(final String[] args) throws IOException {
    List<Path> files = new ArrayList<>();
    for (int i = 1; i < args.length; i++) {
      try (Stream<Path> walk = Files.walk(Path.of(args[i]))) {
        walk.filter(p -> p.toString().endsWith(".java")).forEach(files::add);
      }
    }
    JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
    StandardJavaFileManager fm = compiler.getStandardFileManager(d -> { }, null, null);
    JavacTask task = (JavacTask) compiler.getTask(null, fm, d -> { }, List.of("-proc:none", "-cp", args[0],
        "-XDshould-stop.at=FLOW", "-Xmaxerrs", "100000"), null, fm.getJavaFileObjectsFromPaths(files));
    Iterable<? extends CompilationUnitTree> trees = task.parse();
    task.analyze();
    Trees t = Trees.instance(task);
    Types types = task.getTypes();
    Elements els = task.getElements();
    List<TypeMirror> recv = new ArrayList<>();
    for (String r : RECEIVERS) { TypeElement te = els.getTypeElement(r); if (te != null) recv.add(types.erasure(te.asType())); }
    for (CompilationUnitTree unit : trees) {
      new TreePathScanner<Void, Void>() {
        @Override public Void visitMethodInvocation(final MethodInvocationTree node, final Void u) {
          TreePath path = getCurrentPath();
          Element el = t.getElement(path);
          if (el instanceof ExecutableElement ex) {
            String owner = ex.getEnclosingElement().toString();
            ExpressionTree select = node.getMethodSelect();
            String receiver = "-";
            boolean hit = false;
            if (select instanceof MemberSelectTree ms) {
              TypeMirror rt = t.getTypeMirror(new TreePath(new TreePath(path, select), ms.getExpression()));
              if (rt != null) {
                receiver = rt.toString();
                if (!ex.getModifiers().contains(Modifier.STATIC) && rt.getKind() == TypeKind.DECLARED)
                  for (TypeMirror r : recv) if (types.isAssignable(types.erasure(rt), r)) { hit = true; break; }
              }
            }
            if (ex.getModifiers().contains(Modifier.STATIC) && STATIC_OWNERS.contains(owner)) hit = true;
            if (owner.equals("java.lang.Object") || ex.getSimpleName().contentEquals("equals")) hit = true;
            if (hit) {
              long pos = t.getSourcePositions().getStartPosition(unit, node);
              long line = unit.getLineMap().getLineNumber(select instanceof MemberSelectTree ms2
                  ? t.getSourcePositions().getEndPosition(unit, ms2.getExpression()) : pos);
              String argTypes = node.getArguments().stream()
                  .map(a -> String.valueOf(t.getTypeMirror(new TreePath(path, a)))).collect(Collectors.joining(",", "(", ")"));
              System.out.println(unit.getSourceFile().getName() + ":" + line + "\t" + ex.getSimpleName() + "\t" + receiver
                  + "\t" + owner + "#" + ex.getSimpleName() + ex.getParameters().stream().map(p -> p.asType().toString())
                  .collect(Collectors.joining(",", "(", ")")) + "\t" + argTypes);
            }
          }
          return super.visitMethodInvocation(node, u);
        }
      }.scan(unit, null);
    }
  }
}
```

```js
// SPDX-License-Identifier: EPL-2.0
import fs from 'node:fs';
const VE =
  /^(org\.eclipse\.elk\.(core\.util\.(Maybe|Pair|ExclusiveBounds|Triple|Quadruple|internal\.LayoutOptionProxy)|core\.math\.(ElkRectangle|KVector|KVectorChain|Spacing|ElkPadding|ElkMargin)|core\.data\.Layout(Category|Option|Algorithm)Data|core\.validation\.GraphIssue|graph\.properties\.(Property|IProperty)|alg\.common\.(TEdge|Point|TTriangle)|alg\.layered\.compaction\.recthull\.Point|alg\.layered\.p4nodes\.LinearSegmentsNodePlacer\.LinearSegment|alg\.layered\.p5edges\.orthogonal\.HyperEdgeSegment)|java\.lang\.(Double|Float|Object)|java\.util\.(List|Set|Map|Collection|EnumSet|LinkedList|ArrayList|HashSet)|\?|[A-Z])\b/;
function args(t) {
  const i = t.indexOf('<');
  if (i < 0) return [];
  let d = 0,
    cur = '',
    out = [];
  for (const c of t.slice(i + 1, -1)) {
    if (c === '<') d++;
    if (c === '>') d--;
    if (c === ',' && d === 0) {
      out.push(cur);
      cur = '';
      continue;
    }
    cur += c;
  }
  out.push(cur);
  return out.map((s) => s.replace(/^\? (extends|super) /, '').trim());
}
const KEYOPS = new Set([
  'put',
  'get',
  'containsKey',
  'remove',
  'getOrDefault',
  'putIfAbsent',
  'computeIfAbsent',
  'compute',
  'merge',
  'containsEntry',
  'putAll',
  'removeAll',
  'replaceValues',
]);
const COLLOPS = new Set([
  'contains',
  'containsAll',
  'indexOf',
  'lastIndexOf',
  'remove',
  'removeAll',
  'retainAll',
  'removeFirstOccurrence',
  'removeLastOccurrence',
  'count',
  'setCount',
]);
const SETOPS = new Set(['add', 'addAll', 'contains', 'containsAll', 'remove', 'removeAll', 'retainAll']);
const rows = [];
for (const l of fs.readFileSync('typed.tsv', 'utf8').split('\n')) {
  if (!l) continue;
  const [loc, name, recv, res, argt] = l.split('\t');
  const owner = res.split('#')[0];
  const base = recv.replace(/<.*/, '');
  const a = args(recv);
  let kind = null,
    ty = null;
  const isMap = /(Map|Multimap|Table|BiMap|EMap)$/.test(base) || /Map$/.test(owner) || /Multimap$/.test(owner);
  const isSet = /(Set|Multiset)$/.test(base);
  const isColl = /(List|Collection|Queue|Deque|Iterable|KVectorChain|Hullpoints|EList)$/.test(base);
  if (isMap && KEYOPS.has(name)) {
    kind = 'map-key';
    ty = a[0];
  } else if (isMap && name === 'containsValue') {
    kind = 'map-value';
    ty = a[1];
  } else if (isSet && SETOPS.has(name)) {
    kind = 'set';
    ty = a[0];
  } else if (isColl && COLLOPS.has(name) && !(name === 'remove' && /\(int\)$/.test(res))) {
    kind = 'list';
    ty = a[0] ?? (base.endsWith('KVectorChain') ? 'org.eclipse.elk.core.math.KVector' : null);
  } else if (['distinct'].includes(name)) {
    kind = 'stream-distinct';
    ty = a[0];
  } else if (
    /^(java\.util\.(Collections|Objects|Arrays)|com\.google\.common\.(collect\.(Iterables|Iterators|Sets|ImmutableSet|HashMultiset)|base\.Objects)|java\.util\.stream\.Collectors|org\.eclipse\.xtext\.xbase\.lib\.(IterableExtensions|ObjectExtensions))$/.test(
      owner,
    ) &&
    /^(frequency|disjoint|equals|equal|hash|hashCode|contains|indexOf|difference|intersection|union|symmetricDifference|newHashSet|newLinkedHashSet|copyOf|of|toSet|toMap|groupingBy|elementsEqual|deepEquals|removeAll|retainAll|toSet|operator_equals|operator_notEquals|identical)$/.test(
      name,
    )
  ) {
    kind = 'entry:' + owner.split('.').pop() + '.' + name;
    ty = argt;
  } else if (name === 'equals' || name === 'hashCode') {
    kind = 'equals';
    ty = recv + ' ' + argt;
  }
  if (!kind) continue;
  rows.push({ loc: loc.replace(/.*plugins\/org\.eclipse\.elk\./, ''), name, recv, res, argt, kind, ty: ty ?? '?' });
}
fs.writeFileSync('eqrows.json', JSON.stringify(rows));
const by = {};
for (const r of rows) {
  by[r.kind] = (by[r.kind] || 0) + 1;
}
console.log('all equality rows', rows.length, by);
const ve = rows.filter((r) => r.kind.startsWith('entry:') || r.kind === 'equals' || VE.test(r.ty));
const by2 = {};
for (const r of ve) {
  by2[r.kind] = (by2[r.kind] || 0) + 1;
}
console.log('value-or-unknown typed', ve.length, by2);
fs.writeFileSync('ve.tsv', ve.map((r) => [r.kind, r.loc, r.name, r.recv, r.argt].join('\t')).join('\n'));
```

## Observation: most value-keyed containers are already handled; one strong candidate is not

- **Context**: Spot checks of the value-keyed containers the enumeration lists.
- **Finding**: `JavaHashMap` with a strategy at `MapPropertyHolder` (`IProperty` by id), spore `ElkGraphImporter` and
  `MinSTPhase` (`KVECTOR_STRATEGY`), graphviz `DotImporter` (`Pair` through `hashable()`).
  `HierarchicalPortConstraintProcessor`'s `Map<Object, LNode>` is keyed by `InternalProperties.ORIGIN` (graph
  elements, identity): same. **Candidate, not verified:** `GraphValidator.algorithmSpecificValidators`
  (`core/src/.../validation/GraphValidator.java:43`, inventory row V5) is a Java `HashMap` keyed by
  `LayoutAlgorithmData` (`hashCode` and `equals` by id) whose `values()` order builds `getIssues()` (`:154`). The port
  keys a plain `Map` by identity (`src/core/validation/GraphValidator.ts:36`) and iterates in insertion order
  (`:147`). With validators of two algorithms, the issue order may differ from the JVM's.
- **Impact**: T3 should verify this row first; it is the likeliest `differs`.
- **Confidence**: Medium (no oracle run yet)
