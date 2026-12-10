<!-- SPDX-License-Identifier: EPL-2.0 -->

# Audit: Java value `equals` in collection calls (issue #121)

## Purpose

Java's collection calls compare with `equals`; the port's arrays, `Set`s, `Map`s and `===` compare by identity (or
SameValueZero). #47 audited the `LinkedList` shim's callers and the direct `List` calls. This audit covers the three
items #121 left open, one table each:

1. [1-entry-points.md](1-entry-points.md): equality reached through other entry points (`Objects.equals`/`hash`,
   `Stream.distinct`, `Collectors.toSet`, `Sets.*`, `ImmutableSet.*`, `Collections.disjoint`, `equals` on collections).
2. [2-containers.md](2-containers.md): every `Set`/`Map` container whose key or element type has a value `equals`,
   against the AD-10 inventories.
3. [3-overrides.md](3-overrides.md): the 20 classes that declare `boolean equals(`, and each port site where one of
   their instances meets `===`, `!==`, `includes`, `indexOf` or a plain `Set`/`Map` key.

Verdicts (#47's vocabulary, decision D2): `same`, `handled`, `differs`, `unreachable-differs`. Java paths are relative
to `plugins/org.eclipse.elk.` at `8bca22f4` (oracle worktree, patches 0001-0004); TS paths are relative to the repo
root.

## Method

Both sides are enumerated by type, not by grep (decision D1). The programs are in § Programs; their outputs are
scratch files under `$TMPDIR/v121/`.

**Java.** `EqCalls2.java` is #47's javac Tree program (`plans/linkedlist-int32-cleanup/audit.md` § 5), widened to
every call on a `Collection`/`Map`/`Multimap`/`Multiset`/`Table`/`Stream`/`Iterable` receiver, every static call on
`Objects`, `Collections`, `Arrays`, the Guava and Xbase helpers and `Collectors`, and every `equals`. Input: the 39
`src`/`src-gen`/`xtend-gen` directories of the 18 in-scope bundles. Classpath: the oracle jars plus the third-party
bundles (`build_classpath` of `tools/oracle/elkt-sweep.sh`).

```sh
CP=$(ROOT=$PWD ELK_ORACLE_DIR=$HOME/git/knowvah/elk-oracle bash -c \
  'set -euo pipefail; source <(sed -n "19,69p" tools/oracle/elkt-sweep.sh); build_classpath')
O=$HOME/git/knowvah/elk-oracle/plugins/org.eclipse.elk; DIRS=()
for b in core core.debug.grandom graph graph.json graph.text graph.json.text alg.common alg.layered alg.mrtree \
  alg.radial alg.force alg.disco alg.rectpacking alg.spore alg.topdownpacking alg.vertiflex alg.graphviz.dot \
  alg.graphviz.layouter; do for d in src src-gen xtend-gen; do [ -d $O.$b/$d ] && DIRS+=($O.$b/$d); done; done
cd $TMPDIR/v121
nice -n 10 java -Xss16m -cp "$CP" EqCalls2.java "$CP" "${DIRS[@]}" > java-typed.tsv   # 10,791 lines, 3.1 s
cp java-typed.tsv typed.tsv && node filt.mjs      # eqrows.json: the 1,868 equality-relevant calls
node narrow.mjs                                   # java-eq.tsv (519), java-eq-same.tsv (1,343)
```

`filt.mjs` classifies each call (`set`, `map-key`, `list`, `stream-distinct`, `entry:<Owner.method>`, `equals`) and
takes the key or element type from the receiver's type arguments. `narrow.mjs` keeps a call when that type is:

- one of the 20 classes, a subclass (`ElkPadding`, `ElkMargin`), `KVectorChain` (a `LinkedList<KVector>`, so
  `AbstractList.equals`) or `IProperty` (implemented by `Property` and `LayoutOptionData`);
- `Double`, `Float` or `Number` (`Double.equals`: `NaN` equals `NaN`, `-0.0` does not equal `0.0`);
- a `java.util` or Guava collection (value `equals`);
- `Object`, `Comparable`, a wildcard or a type variable (resolved by hand in the tables);
- any entry-point call (item 1 has one row per call site).

Everything else compares the same in both languages and is only counted (§ Counts): `String`, `Integer`, `Long`,
`Boolean`, enums, `Class`, EMF objects and classes with no `equals` override.

**TS.** `lsp-types.mjs` asks ast-grep for every site of the patterns below in non-test `src/`, then drives the native
`tsc --lsp --stdio` (TypeScript 7 has no JS compiler API) with one `textDocument/hover` per operand. The hover is
placed on the operand's last identifier, after dropping trailing calls, `!` and casts; at a `new Map`/`new Set` it is
placed on the constructor name, which shows the instantiated type arguments. `ts-filter.mjs` joins the operands of one
site into one row and keeps the site when an operand, key or element type names one of the classes above, is `number`
(a `Map`/`Set` key or an array element), is a collection, or is unresolved (`any`, `unknown`, `object`, a type
variable, no hover).

```sh
node $TMPDIR/v121/lsp-types.mjs $TMPDIR/v121/ts-all.tsv     # from the repo root; 3.1 s
(cd $TMPDIR/v121 && node ts-filter.mjs ts-all.tsv ts-typed.tsv)
```

Two names are ambiguous in a hover: `TEdge` (`alg.common.TEdge` has a value `equals`; `alg.mrtree.graph.TEdge` has
not) and `Point` (`alg.common.Point` and `alg.layered.compaction.recthull.Point`, both value). The tables resolve them
by the file's import.

## Counts

Every count names the command that produces it.

**Java** (`wc -l java-typed.tsv`; `node filt.mjs`; `node narrow.mjs`):

| What | Count |
| ---- | ----- |
| Typed calls | 10,791 (no error output) |
| Equality-relevant (`filt.mjs`) | 1,868 |
| `set` operations | 459 |
| `map-key` operations | 830 |
| `list` `contains`/`indexOf`/`remove(Object)`/… | 147 |
| `equals` calls | 282 |
| `Objects.equals` / `Objects.hash` / `Objects.hashCode` | 51 / 5 / 5 |
| `Sets.newHashSet` / `Sets.newLinkedHashSet` / `Sets.intersection` | 42 / 20 / 5 |
| `ImmutableSet.of` / `Collections.disjoint` / `Collectors.toSet` | 2 / 2 / 8 |
| `Stream.distinct` | 4 |
| `Arrays.copyOf` (no comparison; dropped) | 6 |

Zero calls, by the same enumeration: `removeIf`, `Collections.frequency`, `Sets.difference`/`union`/
`symmetricDifference`, Guava `Iterables.contains`/`indexOf`/`frequency`/`removeAll`/`elementsEqual`,
`Arrays.equals`/`deepEquals`, `Map.containsValue`, `Collectors.toMap`/`groupingBy`, `ImmutableSet.copyOf`.
`ImmutableMap.copyOf` has one call (a map copy; its keys are item 2's). No `::equals`
method reference (`grep -rn '::equals'` over the 39 directories).

`narrow.mjs` keeps **519** rows (`java-eq.tsv`) and counts **1,343** as the same by type (`java-eq-same.tsv`):

| Kind | Kept | By key or element type (kept) | Same by type |
| ---- | ---- | ----------------------------- | ------------ |
| `map-key` | 297 | collection 178 (`Set<PortSide>`); unresolved 49; `IProperty` 38; `KVector` 23; `TEdge` 5; `LayoutAlgorithmData` 2; `Pair` 2 | 533 |
| `set` | 25 | `HyperEdgeSegment` 6; `KVector` 4; `Pair` 4; `TEdge` 4; `TTriangle` 3; `IProperty` 2; unresolved 2 | 434 |
| `list` | 14 | unresolved 8; `KVector` 2; `LayoutAlgorithmData` 1; `LinearSegment` 1; `Pair` 1; collection 1 | 133 |
| `equals` | 42 | collection 18; unresolved 13; `Double` 5; `IProperty` 2; `LayoutAlgorithmData` 2; `KVector` 1; `LayoutOptionData` 1 | 240 (101 `String`, 39 Xtext `AbstractElementAlias`) |
| `stream-distinct` | 1 | `Double` 1 | 3 |
| `entry:*` | 140 | every call | 0 |

**Counts are inventories (ruling R1, decision D5).** #121 cites #47's enumeration: 845 calls, 329 of them on a `Set`
or `Map`. #47's program named 17 methods and read 19 source directories of 16 bundles; this one prints every
collection call of 39 directories of 18 bundles, with the generated options classes on the classpath. The comparable
numbers here are 1,868 equality-relevant calls, 1,289 of them `set` or `map-key` operations. `grep -rl
'boolean equals('` over the 39 directories lists 20 files and `grep -rn` lists 21 declarations
(`ExclusiveBounds.java` holds two nested classes), so the "20 classes" of #121 are 20 files with 21 classes, and
`docs/translation-rules.md` § 6.1 ("21 `equals` and 21 `hashCode` overrides") is right.

**TS** (`node lsp-types.mjs`: 7,536 sites in 990 files, 11,371 hovers, 3.1 s; `node ts-filter.mjs`: 607 kept):

| Pattern | Sites | Kept (`ts-typed.tsv`) |
| ------- | ----- | --------------------- |
| `===` / `!==` | 3,650 / 1,718 | 160 / 164 (195 of the 324 compare a value-class instance with `null` or `undefined`) |
| `!=` / `==` | 2 / 0 | 0 |
| `Object.is` | 7 | 1 |
| `.includes` / `.indexOf` / `.lastIndexOf` | 58 / 73 / 6 | 6 / 30 / 1 |
| `.has` / `.get` / `.set` / `.add` / `.delete` | 150 / 640 / 210 / 624 / 34 | 15 / 74 / 34 / 27 / 9 (31 of them on a `JavaHashMap`/`JavaHashSet`) |
| `new Map` / `new Set` | 171 / 165 | 56 / 21 |
| `.equals` (evidence for `handled`) | 28 | 9 |

The sites not kept have operand, key or element types that compare the same in both languages (enums, `string`,
identity classes), or are positional list calls (`get(i)`, `set(i, v)`, `add(v)` on a list). 82 operands had no hover
(arithmetic such as `length - 1`, parenthesised conditions); all are `number` or `boolean` expressions.

## Programs

`EqCalls2.java` (typed enumeration of the Java):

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

`filt.mjs` (equality-relevant calls, their kind and key or element type):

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

`narrow.mjs` (decision D1's value types):

```js
// SPDX-License-Identifier: EPL-2.0
// Narrows filt.mjs's eqrows.json to D1's value types. Writes java-eq.tsv (value or unresolved key/element type, and
// every entry point) and java-eq-same.tsv (types that compare the same in both languages; counted, no row).
import fs from 'node:fs';
const E = 'org\\.eclipse\\.elk\\.';
// The 20 classes that declare `boolean equals(`, their subclasses (ElkPadding, ElkMargin) and the interface two of
// them implement (IProperty); KVectorChain is a LinkedList<KVector> (AbstractList.equals).
const CLASSES = new RegExp(
  `^${E}(core\\.util\\.(Maybe|Pair|ExclusiveBounds|Triple|Quadruple|internal\\.LayoutOptionProxy)|` +
    `core\\.math\\.(ElkRectangle|KVector|KVectorChain|Spacing|ElkPadding|ElkMargin)|` +
    `core\\.data\\.Layout(Category|Option|Algorithm)Data|core\\.validation\\.GraphIssue|` +
    `graph\\.properties\\.(Property|IProperty)|alg\\.common\\.(TEdge|Point|TTriangle)|` +
    `alg\\.layered\\.compaction\\.recthull\\.Point|` +
    `alg\\.layered\\.p4nodes\\.LinearSegmentsNodePlacer\\.LinearSegment|` +
    `alg\\.layered\\.p5edges\\.orthogonal\\.HyperEdgeSegment)(<|$)`,
);
const BOXED = /^java\.lang\.(Double|Float|Number)$/;
const COLL = /^(java\.util\.[A-Za-z.]*(List|Set|Map|Collection|Deque|Queue|Optional)|com\.google\.common\.collect\.\w+)(<|$)/;
const UNRESOLVED = /^(java\.lang\.(Object|Comparable)(<|$)|\?|capture#|[A-Z][A-Za-z0-9]*$|-$)/;
function cls(t) {
  if (CLASSES.test(t)) return 'value:' + t.replace(/<.*/, '').split('.').pop();
  if (BOXED.test(t)) return 'boxed:' + t.split('.').pop();
  if (COLL.test(t)) return 'collection';
  if (UNRESOLVED.test(t)) return 'unresolved';
  return null;
}
const rows = JSON.parse(fs.readFileSync('eqrows.json', 'utf8'));
const keep = [];
const same = [];
for (const r of rows) {
  if (r.kind === 'entry:Arrays.copyOf') continue; // array copy, no comparison
  let c;
  if (r.kind.startsWith('entry:')) c = 'entry';
  else if (r.kind === 'equals') {
    const a = r.argt.slice(1, -1);
    c = cls(r.recv) ?? (a ? cls(a) : null);
  } else c = cls(r.ty);
  const line = [r.kind, r.loc, r.name, r.recv, r.argt, c ?? 'same:' + (r.kind === 'equals' ? r.recv : r.ty)];
  (c ? keep : same).push(line);
}
fs.writeFileSync('java-eq.tsv', keep.map((l) => l.join('\t')).join('\n') + '\n');
fs.writeFileSync('java-eq-same.tsv', same.map((l) => l.join('\t')).join('\n') + '\n');
const count = (ls, f) => {
  const by = {};
  for (const l of ls) by[f(l)] = (by[f(l)] || 0) + 1;
  return Object.fromEntries(Object.entries(by).sort());
};
console.log('kept', keep.length, count(keep, (l) => l[0]));
console.log('kept by class', count(keep.filter((l) => l[5] !== 'entry'), (l) => l[0].split(':')[0] + ' ' + l[5]));
console.log('same', same.length, count(same, (l) => l[0]));
```

`lsp-types.mjs` (types of the port's equality operands):

```js
// SPDX-License-Identifier: EPL-2.0
// Types every equality operand of the port. ast-grep finds the sites in non-test src/; the native tsc language
// server answers a hover for each operand. Run from the repo root: node lsp-types.mjs <out.tsv>
import { spawn, spawnSync } from 'node:child_process';
import fs from 'node:fs';
import path from 'node:path';

const root = process.cwd();
const out = process.argv[2];
// pattern -> the metavariables to type, with their role.
const PATTERNS = [
  ['$A === $B', '===', ['A', 'B']],
  ['$A !== $B', '!==', ['A', 'B']],
  ['$A == $B', '==', ['A', 'B']],
  ['$A != $B', '!=', ['A', 'B']],
  ['$R.includes($X)', '.includes', ['R', 'X']],
  ['$R.includes($X, $Y)', '.includes', ['R', 'X']],
  ['$R.indexOf($X)', '.indexOf', ['R', 'X']],
  ['$R.indexOf($X, $Y)', '.indexOf', ['R', 'X']],
  ['$R.lastIndexOf($X)', '.lastIndexOf', ['R', 'X']],
  ['$R.has($X)', '.has', ['R', 'X']],
  ['$R.get($X)', '.get', ['R', 'X']],
  ['$R.set($X, $V)', '.set', ['R', 'X']],
  ['$R.add($X)', '.add', ['R', 'X']],
  ['$R.delete($X)', '.delete', ['R', 'X']],
  ['new Set($$$ARGS)', 'new Set', []],
  ['new Set<$$$T>($$$ARGS)', 'new Set', []],
  ['new Map($$$ARGS)', 'new Map', []],
  ['new Map<$$$T>($$$ARGS)', 'new Map', []],
  ['Object.is($A, $B)', 'Object.is', ['A', 'B']],
  ['$R.equals($X)', '.equals', ['R', 'X']],
];

const sites = [];
for (const [pattern, name, vars] of PATTERNS) {
  const r = spawnSync('ast-grep', ['run', '-p', pattern, '-l', 'ts', '--json=stream', 'src'], {
    cwd: root,
    maxBuffer: 1 << 30,
    encoding: 'utf8',
  });
  for (const line of r.stdout.split('\n')) {
    if (!line) continue;
    const m = JSON.parse(line);
    if (/\.test\.ts$|\.d\.ts$/.test(m.file)) continue;
    sites.push({ file: m.file, line: m.range.start.line, col: m.range.start.column, name, vars, m });
  }
}

// --- language server ---
const p = spawn(path.join(root, 'node_modules/@typescript/typescript-darwin-arm64/lib/tsc'), ['--lsp', '--stdio'], {
  cwd: root,
});
let buf = Buffer.alloc(0);
const pend = new Map();
let id = 0;
const send = (m) => {
  const s = JSON.stringify(m);
  p.stdin.write(`Content-Length: ${Buffer.byteLength(s)}\r\n\r\n${s}`);
};
p.stdout.on('data', (d) => {
  buf = Buffer.concat([buf, d]);
  for (;;) {
    const s = buf.indexOf('\r\n\r\n');
    if (s < 0) break;
    const len = +/Content-Length: (\d+)/.exec(buf.subarray(0, s).toString())[1];
    if (buf.length < s + 4 + len) break;
    const msg = JSON.parse(buf.subarray(s + 4, s + 4 + len));
    buf = buf.subarray(s + 4 + len);
    if (msg.id !== undefined && !msg.method && pend.has(msg.id)) {
      pend.get(msg.id)(msg);
      pend.delete(msg.id);
    } else if (msg.id !== undefined && msg.method) {
      send({ jsonrpc: '2.0', id: msg.id, result: null }); // the server's own requests, or it waits
    }
  }
});
p.stderr.on('data', (d) => process.stderr.write(d));
const req = (method, params) =>
  new Promise((r) => {
    const i = ++id;
    pend.set(i, r);
    send({ jsonrpc: '2.0', id: i, method, params });
  });
const note = (method, params) => send({ jsonrpc: '2.0', method, params });
const uri = (f) => 'file://' + path.join(root, f);

// The position to hover for an operand: its last identifier, after dropping trailing calls, `!` and casts.
// Returns { off, elem } (elem: the operand is an element access, and off points at the indexed receiver).
function anchor(text) {
  let end = text.length;
  let elem = 0;
  for (;;) {
    while (end > 0 && /[\s!]/.test(text[end - 1])) end--;
    const c = text[end - 1];
    if (c === ')' || c === ']') {
      const open = c === ')' ? '(' : '[';
      let d = 0;
      let i = end - 1;
      for (; i >= 0; i--) {
        if (text[i] === c) d++;
        else if (text[i] === open && --d === 0) break;
      }
      if (i < 0) return null;
      if (c === ']') elem++;
      if (i === 0) {
        // parenthesized expression: look inside
        text = text.slice(1, end - 1);
        const m = / as [^()]+$/.exec(text);
        end = m ? m.index : text.length;
        const inner = anchor(text.slice(0, end));
        return inner ? { off: inner.off + 1, elem: elem + inner.elem, call: inner.call } : null;
      }
      end = i;
      if (c === ')') return withCall(text, end, elem);
      continue;
    }
    break;
  }
  return ident(text, end, elem, false);
}
function withCall(text, end, elem) {
  return ident(text, end, elem, true);
}
function ident(text, end, elem, call) {
  while (end > 0 && /[\s!?]/.test(text[end - 1])) end--;
  let s = end;
  while (s > 0 && /[\w$#]/.test(text[s - 1])) s--;
  if (s === end) return null;
  return { off: s, elem, call };
}
function position(start, text, off) {
  let line = start.line;
  let col = start.column;
  for (let i = 0; i < off; i++) {
    if (text[i] === '\n') {
      line++;
      col = 0;
    } else col++;
  }
  return { line, character: col };
}
// The type part of a hover line: after the top-level ": " that follows the name or the parameter list.
function typeOf(hover, call) {
  let h = hover.split('\n')[0];
  let d = 0;
  let last = -1;
  for (let i = 0; i < h.length; i++) {
    const c = h[i];
    if (c === '=' && h[i + 1] === '>') {
      i++;
      continue;
    }
    if ('(<[{'.includes(c)) d++;
    else if (')>]}'.includes(c)) d--;
    else if (c === ':' && h[i + 1] === ' ' && d === 0) {
      last = i;
      if (!call) break;
    }
  }
  if (h.startsWith('(') && last < 0) return h;
  // "(property) X.foo: T" starts with a parenthesis at depth 0 that closes before the name.
  return last < 0 ? h : h.slice(last + 2);
}
const LIT = /^(null|undefined|true|false|-?\d[\d_.e+-]*|'[^']*'|"[^"]*"|`[^`]*`)$/;

await req('initialize', { processId: process.pid, rootUri: 'file://' + root, capabilities: { textDocument: { hover: { contentFormat: ['markdown'] } } } });
note('initialized', {});
const byFile = new Map();
for (const s of sites) {
  if (!byFile.has(s.file)) byFile.set(s.file, []);
  byFile.get(s.file).push(s);
}
const t0 = Date.now();
const rows = [];
let hovers = 0;
for (const [file, list] of [...byFile].sort()) {
  const text = fs.readFileSync(path.join(root, file), 'utf8');
  note('textDocument/didOpen', { textDocument: { uri: uri(file), languageId: 'typescript', version: 1, text } });
  for (const s of list.sort((a, b) => a.line - b.line || a.col - b.col)) {
    const loc = `${file}:${s.line + 1}`;
    const src = s.m.text.replace(/\s+/g, ' ').slice(0, 160);
    if (s.vars.length === 0) {
      // `new Map(...)`: the hover on the constructor name shows the instantiated signature.
      const h = await req('textDocument/hover', {
        textDocument: { uri: uri(file) },
        position: { line: s.line, character: s.col + 4 },
      });
      hovers++;
      const raw = (h.result?.contents?.value ?? '').replace(/^```\w*\n/, '').replace(/\n```[\s\S]*$/, '');
      const first = raw.split('\n')[0];
      const m = /^var (Set|Map): new </.exec(first);
      let inst = '?' + first.slice(0, 60);
      if (m) {
        let d = 1;
        let i = m[0].length;
        for (; i < first.length && d > 0; i++) {
          if (first[i] === '=' && first[i + 1] === '>') i++;
          else if (first[i] === '<') d++;
          else if (first[i] === '>') d--;
        }
        inst = `${m[1]}<${first.slice(m[0].length, i - 1)}>`;
      }
      const line = s.m.lines.trim().replace(/\s+/g, ' ').slice(0, 200);
      rows.push([loc, s.name, 'decl', inst + ' ⟵ ' + line, src]);
      continue;
    }
    for (const v of s.vars) {
      const mv = s.m.metaVariables.single[v];
      const t = mv.text.trim();
      let type;
      if (LIT.test(t)) type = 'literal ' + t.slice(0, 40);
      else {
        const a = anchor(mv.text);
        if (!a) type = '?expr';
        else {
          const h = await req('textDocument/hover', {
            textDocument: { uri: uri(file) },
            position: position(mv.range.start, mv.text, a.off),
          });
          hovers++;
          const c = h.result?.contents;
          const raw = typeof c === 'string' ? c : (c?.value ?? '');
          const body = raw.replace(/^```\w*\n/, '').replace(/\n```[\s\S]*$/, '');
          type = body ? typeOf(body, a.call) + (a.elem ? ` @elem${a.elem}` : '') : '?nohover';
          if (a.call) type = 'call→ ' + type;
        }
      }
      rows.push([loc, s.name, v, type.replace(/\s+/g, ' '), t.replace(/\s+/g, ' ').slice(0, 120)]);
    }
  }
  note('textDocument/didClose', { textDocument: { uri: uri(file) } });
}
fs.writeFileSync(out, rows.map((r) => r.join('\t')).join('\n') + '\n');
console.error(`sites ${sites.length}, files ${byFile.size}, hovers ${hovers}, rows ${rows.length}, ${Date.now() - t0} ms`);
p.kill();
```

`ts-filter.mjs` (one row per site, value-typed sites only):

```js
// SPDX-License-Identifier: EPL-2.0
// Joins lsp-types.mjs's operand rows into one row per site and keeps the sites whose operand, key or element type
// names one of the value classes, is a `number` key or element, a collection, or is unresolved.
// node ts-filter.mjs ts-all.tsv ts-typed.tsv
import fs from 'node:fs';
const [, , inp, outp] = process.argv;
const VALUE =
  /(?<![\w$.])(Maybe|Pair|ExclusiveBounds|Triple|Quadruple|LayoutOptionProxy|ElkRectangle|KVector|KVectorChain|Spacing|ElkPadding|ElkMargin|LayoutCategoryData|LayoutOptionData|LayoutAlgorithmData|GraphIssue|Property|IProperty|TEdge|Point|TTriangle|LinearSegment|HyperEdgeSegment)(?![\w$])/;
const UNRES = /(?<![\w$.])(any|unknown|object|\{\}|[A-Z])(?![\w$<(.])/;
const COLL = /(?<![\w$.])(Set|ReadonlySet|EnumSet|Map|ReadonlyMap|Array|ReadonlyArray|LinkedList|ArrayList)<|\[\]/;
const lines = fs.readFileSync(inp, 'utf8').split('\n').filter(Boolean).map((l) => l.split('\t'));
// group operand rows by (loc, pattern, order of appearance): operands of one site are adjacent.
const sites = [];
for (let i = 0; i < lines.length; i++) {
  const [loc, pat, role, type, text] = lines[i];
  if (role === 'decl') sites.push({ loc, pat, a: type, b: '', ta: text, tb: '' });
  else {
    const [, , , type2, text2] = lines[++i];
    sites.push({ loc, pat, a: type, b: type2, ta: text, tb: text2 });
  }
}
const strip = (t) => t.replace(/^call→ /, '').replace(/ @elem\d+$/, '');
// first type argument of a Map/Set-like receiver, or the element type of an array.
function keyOf(t) {
  t = strip(t);
  const m = /^(?:readonly )?([\w$.]+)<(.*)>(?: \| (?:null|undefined))*$/.exec(t);
  if (m) {
    let d = 0;
    let cur = '';
    for (const c of m[2]) {
      if ('<([{'.includes(c)) d++;
      if ('>)]}'.includes(c)) d--;
      if (c === ',' && d === 0) break;
      cur += c;
    }
    return { base: m[1], key: cur.trim() };
  }
  const arr = /^(?:readonly )?(.*)\[\](?: \| (?:null|undefined))*$/.exec(t);
  if (arr) return { base: 'Array', key: arr[1].replace(/^\((.*)\)$/, '$1') };
  return { base: t, key: null };
}
const tagOf = (t) => {
  if (VALUE.test(t)) return 'value:' + VALUE.exec(t)[1];
  if (/(?<![\w$.])number(?![\w$])/.test(t)) return 'number';
  if (COLL.test(t)) return 'collection';
  if (UNRES.test(t)) return 'unresolved';
  return null;
};
const keep = [];
const counts = {};
const bump = (k) => (counts[k] = (counts[k] || 0) + 1);
for (const s of sites) {
  let tag = null;
  const isLit = (t) => t.startsWith('literal ');
  if (['===', '!==', '==', '!=', 'Object.is'].includes(s.pat)) {
    const a = strip(s.a);
    const b = strip(s.b);
    const va = VALUE.test(a) ? VALUE.exec(a)[1] : null;
    const vb = VALUE.test(b) ? VALUE.exec(b)[1] : null;
    if (va || vb) {
      const nullish = /^literal (null|undefined)$/.test(s.a) || /^literal (null|undefined)$/.test(s.b);
      tag = (nullish ? 'null-check:' : 'value:') + (va ?? vb);
    } else if (!isLit(s.a) && !isLit(s.b)) {
      const ca = COLL.test(a) && !/^(string|number|boolean)/.test(a);
      const cb = COLL.test(b) && !/^(string|number|boolean)/.test(b);
      if (ca || cb) tag = 'collection';
      else if (UNRES.test(a) || UNRES.test(b) || a.startsWith('?') || b.startsWith('?')) tag = 'unresolved';
    }
    bump(s.pat + (tag ? ' kept' : ' same-by-type'));
  } else if (s.pat === '.equals') {
    const v = VALUE.test(strip(s.a)) ? VALUE.exec(strip(s.a))[1] : VALUE.test(strip(s.b)) ? VALUE.exec(strip(s.b))[1] : null;
    if (v) tag = 'equals-call:' + v;
    bump(s.pat + (tag ? ' kept' : ' other'));
  } else if (s.pat.startsWith('new ')) {
    // key or element type: the instantiated constructor signature, else the annotation on the same line.
    const [inst, line] = s.a.split(' ⟵ ');
    const ann = /(?:Readonly)?(?:Set|Map)<.*>(?= =| \| null =)/.exec(line ?? '');
    const key = inst.startsWith('?') || /<any(, any)?>$/.test(inst) ? (ann ? keyOf(ann[0]).key : null) : keyOf(inst).key;
    tag = key === null ? 'untyped' : tagOf(key);
    bump(s.pat + (tag ? ' kept' : ' same-by-type'));
  } else {
    const { base, key } = keyOf(s.a);
    const membership = ['.includes', '.indexOf', '.lastIndexOf'].includes(s.pat);
    if (/^string\b/.test(base) || base === 'String') tag = null;
    else if (/JavaHash(Map|Set)/.test(base)) tag = 'java-hash:' + (key ?? '?');
    else if (key !== null) {
      // .get(int)/.set(int, v)/.add(v) on lists are positional, not equality: only Map/Set-like bases count there.
      const hashed = /(Map|Set|Multimap|Table|BiMap)$/.test(base);
      if (membership || hashed) tag = tagOf(key);
      else tag = null;
      if (!membership && !hashed) bump(s.pat + ' positional');
    } else if (membership) tag = tagOf(strip(s.b)) ?? (s.a.startsWith('?') || UNRES.test(strip(s.a)) ? 'unresolved' : null);
    else if (/(Map|Set|Multimap|Table|BiMap)\b/.test(base)) tag = tagOf(base) ?? null;
    else if (s.a.startsWith('?') || UNRES.test(strip(s.a))) tag = 'unresolved';
    bump(s.pat + (tag ? ' kept' : ' same-by-type-or-positional'));
  }
  if (tag) keep.push([s.loc, s.pat, tag, s.a, s.b, s.ta, s.tb]);
}
fs.writeFileSync(outp, keep.map((r) => r.join('\t')).join('\n') + '\n');
console.log('sites', sites.length, 'kept', keep.length);
console.log(Object.fromEntries(Object.entries(counts).sort()));
const byTag = {};
for (const r of keep) {
  const k = r[1] + ' ' + r[2].replace(/^java-hash:.*/, 'java-hash');
  byTag[k] = (byTag[k] || 0) + 1;
}
console.log(Object.fromEntries(Object.entries(byTag).sort()));
```

## Summary

**288 rows and 18 zero-call rows; 4 `differs` rows over 3 defects: 1 fixed, 2 waiting for a ruling (#191); 6
`unreachable-differs`.**

| Item | Rows | `same` | `handled` | `differs` | `unreachable-differs` | Cross-reference |
| ---- | ---- | ------ | --------- | --------- | --------------------- | --------------- |
| 1. [Entry points](1-entry-points.md) | 158, plus 18 zero-call rows (all `same`) | 108 | 29 | 0 | 0 | 21 (`→ item 3`) |
| 2. [Containers](2-containers.md) | 48 | 16 | 31 | 1 | 0 | — |
| 3. [Overrides](3-overrides.md) | 82 (75 over the 20 classes, 7 for generic helpers) | 53 | 20 | 3 | 6 | — |

**`differs` rows.**

- **C1** (item 2) and **O12.6** (item 3) are one container: `GraphValidator.algorithmSpecificValidators`, inventory V5.
  Java keys a `HashMap` by `LayoutAlgorithmData` (`hashCode` and `equals` by id); the port kept a plain `Map` (identity,
  insertion order). Fixed test first with oracle values: `fix(core): key the validator cache by java equals`
  (`src/core/validation/GraphValidator.ts:42`, a `JavaHashMap` with `hashable()`; seven new cases in
  `GraphValidator.test.ts`, five of them red before the fix).
- **O11.1** and **O14.1** (item 3) are one mechanism: `isIProperty` stands in for `instanceof IProperty<?>` and accepts
  any object with a `getId` function, so `Property.equals` and `LayoutOptionData.equals` answer `true` for a
  `LayoutAlgorithmData` or `LayoutCategoryData` with an equal id where Java answers `false` (oracle values in #191).
  The reach is the exported API only. Not fixed: the stricter guards can pass only by changing an existing assertion
  (`Property.test.ts:281` or `:214`), and the one variant that changes none is a design choice on the frozen public
  surface. Filed as `needs-ruling` #191; the rows are left as they are.

**`unreachable-differs` rows** (item 3; not fixed and not filed, decision D3: each proof is the typed enumeration, with
no call of the method in the Java or the port):

| Row | Site | The two would differ for | Why no caller builds it |
| --- | ---- | ------------------------ | ----------------------- |
| O1.1 | `Maybe.equals` (`src/core/util/Maybe.ts:74`) | one instance of a non-reflexive value (a `KVector` with a `NaN`) in both: Java calls `equals` directly, the port goes through `JavaObjects.equals` and its identity shortcut | nothing calls `Maybe.equals`; the only instantiation is `Maybe<JsonImporter>` |
| O2.1 | `Pair.equals` (`src/core/util/Pair.ts:112`) | the same input as O1.1 | every `Pair` that reaches `equals` (lists, hashed containers) has reflexive members |
| O4.2 | `Triple.equals` (`src/core/util/Triple.ts:61-63`) | `equals(null)`: `NullPointerException` in Java, `ClassCastException` in the port | nothing calls `Triple.equals`; lists of `Triple` are only added to and indexed |
| O5.2 | `Quadruple.equals` (`src/core/util/Quadruple.ts:70-72`) | as O4.2 | nothing calls `Quadruple.equals` |
| O8.8 | `KVectorChain` (`src/core/math/KVectorChain.ts:47`) | `a.equals(b)` on two chains: list equality in Java, no method in the port | no Java call has a `KVectorChain` operand in `equals`, `hashCode` or `Objects.*`, and no container is keyed by a chain |
| O14.5 | `ImmutableMap` (`src/guava/ImmutableMap.ts:20`) through `ElkSpacings…getFactors()` | a lookup by another `IProperty` instance with an equal id: found in Java, `undefined` in the port | `getFactors` has no caller outside tests in either language |

**Agent caveat not upheld.** The table agent for item 2 noted that C24/C25 (`Set<Pair<SideToProcess, LEdge>>` in the
spline router) would differ for a `NaN` port anchor. They do not: self-loops never enter `edgesRemainingLayer`
(`SplineEdgeRouter.java:378,425`), so no edge is added twice for one port (item 1, E86/E87).

**AD-10 inventory** (`docs/translation-rules-collections.md` §§ 2.1-2.2):

- contradicted by the port, now fixed: **V5**;
- confirmed by a row: V1, V2, V6, V7, V8, I11, I12, I33, I34, I35, I37;
- confirmed by the same-by-type count: V3, V4, V9, V10, I28, I29, I32;
- containers with a value-typed key or value that the inventory does not list (it covers iterated containers) and that
  the port handles or that hold identical objects only: C6, C7, C9, C17, C18, C20-C23, C26-C33, C39-C47.

**No follow-up issue.** Decision D3's cap of six fixes was not reached, and no row was halted by stop 1, 2 or 7.

## Draft rule

**A draft, not adopted** (decision D4): `docs/translation-rules.md` § 6.1 covers `equals`/`hashCode` as map **keys**
only, and no row covers the calls below. Adopting it, and where it goes (a new § 6.1a, or rows of § 6.1), is the
maintainer's call. It is also posted on #121.

> ### `equals` at collection calls and comparisons
>
> A Java call that compares with `equals` keeps comparing with `equals`. `===`, `includes`, `indexOf` and a plain
> `Set`/`Map` are right only when the Java comparison is identity too.
>
> | Java | TypeScript | Precedent |
> | ---- | ---------- | --------- |
> | `list.contains(x)`, `indexOf(x)`, `lastIndexOf(x)`, `remove(Object)`, `removeAll(c)` on a list whose element class overrides `equals` | `some((e) => x.equals(e))`, `findIndex`, a `removeEqual` helper: the **argument's** `equals`, as the Javadoc says (`o.equals(e)`). Never `includes`/`indexOf`/`splice(indexOf(…))` | `LayoutMetaDataService.ts:140`, `CompactionProcessor.ts:199-201`, `HypernodesProcessor.ts:28-35`, `LinearSegmentsNodePlacerCreation.ts:346-351`, `NodeLabelLocation.ts:403` |
> | A hashed key or element whose class overrides `equals`/`hashCode` (`HashMap`, `HashSet`, `LinkedHash*`, a `Multimap` key or value set, a `BiMap` key **or value**), iterated or not | `JavaHashMap`/`JavaHashSet` with a `HashStrategy` (`hashable()`, `PROPERTY`, `DOUBLE`). A plain `Map`/`Set` only with a comment at the declaration that says why no two equal, distinct keys can be inserted | `MapPropertyHolder.ts:17-23`, `DotImporter.ts:41`, `MinSTPhase.ts:36`, `GraphValidator.ts:42`; proof comments: item 2, rows C24, C25 |
> | `a.equals(b)` on such a class | `a.equals(b)`. A direct call has no identity shortcut; `Objects.equals(a, b)` has one (`JavaObjects.equals`). Keep whichever the Java wrote: they differ for a non-reflexive `equals` (a `KVector` with a `NaN`) | item 3, rows O1.1, O2.1 |
> | `==` on objects; `equals` of a class with no override, of `String`, `Integer`, `Long`, `Boolean`, an enum, `Class` | `===` | — |
> | Boxed `Double`/`Float`: `Double.equals`, `List<Double>.contains`/`indexOf`, a `Double` key, `Stream<Double>.distinct()` | `Object.is`, `DoubleCompare.compare(a, b) === 0`, or the `DOUBLE` strategy: `NaN` equals `NaN`, and `-0.0` does not equal `0.0`. `===` gets both wrong; `includes`, `Set` and `Map` (SameValueZero) get `-0.0` wrong. A primitive `double ==` stays `===` | `OrthogonalRoutingGeneratorConflicts.ts:23-34` |
> | `Set.equals`, `List.equals` (element-wise), and a collection used as a key | the shim's `equals` (`EnumSet.ts:124`); for a key, § 6.1's `Set<PortSide>` case | `NodeLabelLocation.ts:403`, `ComponentGroup` |
> | `obj instanceof <interface>` inside an `equals` body | open: #191 (`isIProperty`) | — |
>
> Audit a new site by type, not by name: the element or key type decides, and a type variable is resolved at each
> instantiation (`plans/value-equals-audit/audit/README.md` § Method).
