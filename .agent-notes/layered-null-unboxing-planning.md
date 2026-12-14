<!-- SPDX-License-Identifier: EPL-2.0 -->

# layered-null-unboxing: planning observations (issue #205, 2026-12-12)

Measured at `c20f9b02`. Probe sources: `plans/layered-null-unboxing/probes/`.

## Observation: a null partition ID also breaks the partition sort

- **Context**: probing `partitioning.partition: null` on the oracle.
- **Finding**: `PartitionMidprocessor.java:79-81` sorts the IDs in natural order and throws when one of at least two is null. The
  message depends on the null's place in hash order: `Cannot read field "value" because "anotherInteger" is null`, or one that names
  the JDK comparator's `c1`. With the null ID alone nothing is compared and the layout completes.
- **Impact**: an audit of unboxings misses null receivers and arguments inside JDK calls on boxed values.
- **Confidence**: High (layout runs)

## Observation: `port` is a keyword in `.elkt` property keys

- **Context**: writing a graph with `port.index: null`.
- **Finding**: `port.index` inside a `port` block is a syntax error; `^port.index` and `^port.side` parse. `layout [ … ]` must come
  before the properties of an element. `#117`'s `null-portindex.elkt` failed for the first reason.
- **Impact**: check that a repro parses before reading its result.
- **Confidence**: High

## Observation: the oracle harness can fail in the JSON export after a layout that worked

- **Context**: `tools/oracle/run.sh` on a graph with a null-valued option and no throwing reader.
- **Finding**: it reports `Cannot invoke "Object.toString()" because the return value of "java.util.Map$Entry.getValue()" is null`. That is the
  exporter (`JsonExporterNullValue.test.ts` pins the same in the port), not the layout.
- **Impact**: for a null-valued option use a probe that only lays out, or read the stack.
- **Confidence**: High

## Observation: `BKCompactor`'s class shift stays null only with crossing blocks

> Superseded in part (2026-12-13) by [unzip-in-layer-edges.md](unzip-in-layer-edges.md): a layout does reach the state. Layer unzipping on a layer
> with an edge inside it makes `BKAligner` build such blocks (knowvah/elk#55).

- **Context**: whether `BKCompactor.java:142` can unbox null.
- **Finding**: a cycle in the class graph keeps `indegree` above 0, so the class is never polled. Random alignments whose blocks cross
  give one (3,512 of 240,000); alignments without crossing blocks gave none in 800,000.
- **Impact**: the state needs a direct call. The search is evidence, not a proof.
- **Confidence**: Medium for "never in a layout run", High for the JVM's exception

## Observation: an added import moves line-anchored evidence

- **Context**: the trial wrap of every site.
- **Finding**: `arm-search-arms.fitness.test.ts` and `math-call-sites.fitness.test.ts` fail when an edited source is in their tables.
- **Impact**: plan the table correction into any task that edits `p3order`, `preserveorder` or the wrapping sources.
- **Confidence**: High
