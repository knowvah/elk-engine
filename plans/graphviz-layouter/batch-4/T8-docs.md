<!-- SPDX-License-Identifier: EPL-2.0 -->

# T8: documentation

**Owner:** orchestrator. **Budget:** 60 min. **Commit:** `docs(graphviz): document the layouter port and its runner`.

## Context

#177 ruling (3): document what to do when the absent-algorithm error is raised. Until #247 is ruled, that guidance
lives in the architecture doc and in the TSDoc of `GraphvizMetaDataProvider`'s source table. It cannot go on the
docs site yet (D5).

## Write-set

`docs/architecture/graphviz-layouter.md` (new), `docs/architecture/overview.md` (index row),
`docs/architecture/melk-codegen.md` (13 → 14 files, Graphviz no longer excluded, the injected-parameter table, the
pending entry's history), `docs/architecture/graphviz-dot.md` § 11 (a pointer: step 3 landed), `inventory.md` and
`port-map.md` (bundle and class rows), `docs/conformance.md` (bundle row, the omitted classes with reasons, the
D2/D3/D9 departures, the evidence refs and their counts).

## Steps

1. `graphviz-layouter.md`, front-loaded:
   - the runner contract (D2): input, command, output, failure mapping, synchronous;
   - registration (D4), with the exact call;
   - **"If you see `Layout algorithm 'org.eclipse.elk.graphviz.<alg>' not found`"**: the cause (no runner
     registered), the fix (register `new GraphvizMetaDataProvider(runner)` on the service before layout), and that
     the public import path waits on #247;
   - the three failure modes and their exact messages;
   - the port map (D1), the evidence (D6, D10) with row counts, and what #178 item 4 still owes.
   Use PlantUML for the flow, adapted from [../diagrams/data-flow.md](../diagrams/data-flow.md).
2. The other files. Run `npx vitest run packages/elk-engine/test/docs docs-site` (the link and inventory fitness
   tests), then `npm run docs:build`.

## Acceptance criteria

- Given the docs fitness tests, when run, then they pass, and `overview.md` links the new doc.
- Given `graphviz-layouter.md`, when read, then it names the not-found message, the registration call, #247, and the
  three `GraphvizException` texts verbatim.

**Observability:** N/A — no new observable operations. **Rollback:** Reversible (docs only).
