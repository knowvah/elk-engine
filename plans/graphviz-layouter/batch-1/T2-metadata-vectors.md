<!-- SPDX-License-Identifier: EPL-2.0 -->

# T2: metadata dump rows for the Graphviz classes

**Owner:** subagent (`claude`, opus). **Budget:** 30 min. **Commit:** `test(graphviz): record the graphviz metadata
providers`.

## Context

D6 item 1. `tools/vectors/MetaDataVectors.java` records, per generated class, the calls its `apply` makes (section
`providers`) and the service dump (`service`). Its class list is explicit (`PROVIDERS`, `:56-77`). The Graphviz
classes are missing because the layouter jar was not on the classpath before T1.

## Write-set

`packages/elk-engine/tools/vectors/MetaDataVectors.java` (`PROVIDERS` only, plus its header's list of exercised
classes), `packages/elk-engine/tools/vectors/metadata-vectors.sh` (`THIRD_PARTY`, only if class init needs a bundle),
`packages/elk-engine/test/golden/refs/java/metadata.json` (by script).

## Read-set

`MetaDataVectors.java`; `metadata-vectors.sh`; `~/git/knowvah/elk-oracle/plugins/org.eclipse.elk.alg.graphviz.layouter/src-gen/org/eclipse/elk/alg/graphviz/layouter/*.java`;
`packages/elk-engine/test/melk/helpers.ts:40-70`.

## Steps

1. Append, in this order: `org.eclipse.elk.alg.graphviz.layouter.GraphvizMetaDataProvider`, then `DotOptions`,
   `NeatoOptions`, `FdpOptions`, `TwopiOptions` and `CircoOptions` (all in that package). That is the `.melk`
   algorithm order; the generated provider applies them in it, so check `GraphvizMetaDataProvider.apply`.
2. `metadata-vectors.sh packages/elk-engine/test/golden/refs/java` twice into scratch dirs, `cmp`, then into the ref dir.
3. `git diff -U0 packages/elk-engine/test/golden/refs/java/metadata.json | grep '^-[^-]'` must print nothing (stop 2).
   Count the added option registrations (expected: 10 options) and algorithm registrations (5) and journal them.
4. `npx vitest run packages/elk-engine/test/melk` stays green (nothing reads the new keys yet).

## Acceptance criteria

- Given the regenerated `metadata.json`, when diffed against the base, then only lines are added, under six new
  `providers` keys, and `service` is byte-identical.
- Given the six new keys, when read, then the five `register` algorithm calls carry ids `org.eclipse.elk.graphviz.{dot,
  neato,fdp,twopi,circo}` and factory classes `org.eclipse.elk.alg.graphviz.layouter.<Alg>Options$<Alg>Factory`.

## Interface contracts

Output: the six `providers` keys, consumed by T4's `test/melk/graphviz-options.test.ts` and its updated
`model-options.test.ts` count.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (restore the ref and the list).
