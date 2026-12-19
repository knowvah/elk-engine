<!-- SPDX-License-Identifier: EPL-2.0 -->

# bundle-null-unboxing: execution observations (issue #220, 2026-12-19)

Beyond `bundle-null-unboxing-planning.md`. The evidence is in `plans/bundle-null-unboxing/decision-journal.md`.

## Observation: the byte code lists every unboxing, the source does not

- **Context**: the search for boxes that come out of collections, arrays, pairs and methods.
- **Finding**: javac compiles each unboxing to a call such as `Double.doubleValue()`.
  `plans/bundle-null-unboxing/probes/unboxings.py` lists them with the instruction that gives the box: 1,245 in the 18
  bundles, 768 of them property reads (694 `getProperty` calls and 74 others, such as `getIndividualOrDefault`);
  `probes/citations.py` checks that the audit cites the other 477. A method reference that takes a primitive where a box
  is passed (`max(Integer::compare)`) has no such call: the lambda metafactory unboxes at run time, and `--lambdas`
  lists those six.
- **Impact**: for a search by construct, start from the byte code of the oracle jars and check the audit against it by
  script.
- **Confidence**: High

## Observation: a missing map entry does not always look like a missing key

- **Context**: `NaiveMinST`, whose weights are keyed by `TEdge`.
- **Finding**: a `TEdge` hashes its two mutable vectors. An `ICostFunction` that changes a vector loses the entry of
  every edge measured before that shares it, but not its own: Java evaluates the cost before `put` hashes the key.
- **Impact**: for a map keyed by value, ask whether a callback between `put` and `get` can change the key.
- **Confidence**: High (JVM runs)

## Observation: public stage methods can be called in an order that leaves slots unset

- **Context**: `BKAlignedLayout.blockSize`, first thought always set.
- **Finding**: `verticalAlignment`, `horizontalCompaction`, `layoutSize` without `insideBlockShift` is a legal call
  sequence, and it reads a null slot on the JVM. The check of all ELK callers did not show it.
- **Impact**: "every ELK caller sets it first" proves a layout safe, not a direct call. Fill the port's array with null
  unless each reader needs another value that only the setting stage gives (outside `BKAligner`, a read of `innerShift`
  first needs the `root`, `align` or `y` of the same node).
- **Confidence**: High (JVM runs)

## Observation: V8 and the JVM call a sort comparator with the same argument order here

- **Context**: `weight.get(e1).compareTo(weight.get(e2))`, where the message depends on which argument is null.
- **Finding**: for two and three elements both call the comparator with the later element first, so the two messages
  agree.
- **Impact**: a test may pin the text for such short lists. Longer lists were not compared.
- **Confidence**: High for two and three elements
