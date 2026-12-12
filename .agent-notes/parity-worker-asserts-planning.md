<!-- SPDX-License-Identifier: EPL-2.0 -->

# parity-worker-asserts: planning notes (2026-12-09, base `f49395a2`)

## Observation: assertions-on corpus run fires two sites, 95 cases

- **Context**: Planning #137. The worker deps hook (`TS_LAYOUT_WORKER_DEPS_MODULE`) loaded a temporary module that
  called `setAssertionsEnabled(true)` and returned `liveDeps(dirs)`, without the end-label rule. The run was then
  compared with a plain run over the same oracle sweep
  (`$ELK_ORACLE_DIR/sweep/8bca22f4…-ac5af2ba…`).
- **Finding**:
  - Plain run: 18,930 cases, 8 shards, 96 s, `findings=611`. 609 of the findings are `sporeOverlap` mismatches, from the
    stale cache of #139.
  - Assertions-on run: `findings=706`.
  - 95 cases changed, all `layered`, tier `native`:
    - 94 are `ts-only-throw` with `TS threw AssertionError` at
      `src/alg/layered/intermediate/EndLabelPreprocessorPlacement.ts:117` (`EndLabelPreprocessor.java:377`, #32), and
      `hasUnsizedEndLabel` is true for all 94;
    - 1 is `mismatch` with `oracle threw IllegalArgumentException, TS threw AssertionError` at
      `src/alg/layered/graph/LGraphUtilExternalPorts.ts:193` (`:194` since #205; `LGraphUtil.java:907`). The case is
      `native/layered/hierarchy-include/tests/core/label_placement/port_labels/variants`, and the rule does not select
      it.
  - The oracle under `-ea` was not run at planning, because the 1-minute load was 75. (Superseded 2026-12-09: the
    mission ran it; it fires `AssertionError: UNDEFINED` at `LGraphUtil.java:907`, R2, knowvah/elk#32.)
- **Impact**: After D4 the expected delta is one case. Its triage (D5) decides between R2 and a port defect.
- **Confidence**: High (two runs, one probe; the outputs were in `$TMPDIR` only).

## Probe (uncommitted; write it to `$TMPDIR`, replace `$PKG` with the absolute `packages/elk-engine` path)

Input: a JSON file `{ "ids": [...], "sweepDir": "..." }`. Output: one count per first `src/` frame under the throw,
tagged with whether `hasUnsizedEndLabel` holds after the overlay. Run it with
`NODE_OPTIONS=--stack-trace-limit=100 npx tsx probe.ts ids.json` from `packages/elk-engine`. (Superseded 2026-12-09:
outside the package, name it `probe.mts`; see `.agent-notes/parity-worker-asserts.md`.)

```ts
import { readFileSync } from 'node:fs';
import path from 'node:path';
import { setAssertionsEnabled } from '$PKG/src/java/lang/DevAssert.js';
import { liveDeps, inputOf } from '$PKG/tools/corpus/ts-layout-pipeline.js';
import { selectRows, overlayAlgorithm } from '$PKG/tools/corpus/ts-layout-classify.js';
import { ElkGraphJson } from '$PKG/src/graph/json/ElkGraphJson.js';
import { ElkGraphText } from '$PKG/src/graph/text/ElkGraphText.js';
import { applyOverlay } from '$PKG/test/helpers/graph-overlay.js';
import { hasUnsizedEndLabel } from '$PKG/test/helpers/unsized-end-labels.js';
import { resolveModelsDir } from '$PKG/test/corpus/corpus.js';
const { ids, sweepDir } = JSON.parse(readFileSync(process.argv[2], 'utf8'));
const want = new Set(ids);
const rows = selectRows(readFileSync(path.join(sweepDir, 'results.jsonl'), 'utf8'), ['layered'], undefined).filter(
  (r) => want.has(r.caseId),
); // widen the algorithm list if the delta holds other algorithms
const md = resolveModelsDir() as { dir: string };
const dirs = { root: '$PKG', modelsDir: md.dir, sweepDir };
const deps = liveDeps(dirs);
const census = JSON.parse(readFileSync('$PKG/test/corpus/census.json', 'utf8'));
const sources = new Map(census.models.map((m: any) => [m.id, m.source]));
setAssertionsEnabled(true);
const sites: Record<string, number> = {};
for (const row of rows) {
  let site = 'none';
  try {
    deps.runTs(row);
  } catch (e: any) {
    const frames = String(e.stack)
      .split('\n')
      .filter((l) => l.includes('/src/') && !l.includes('DevAssert'));
    site = (frames[0] ?? '?')
      .trim()
      .replace(/.*\/src\//, 'src/')
      .replace(/\)$/, '');
  }
  const { file, source } = inputOf(row, dirs, sources as any);
  const text = readFileSync(file, 'utf8');
  const g = source === 'elkt' ? ElkGraphText.load(text).root! : ElkGraphJson.forGraph(text).toElk();
  applyOverlay(g, overlayAlgorithm(row), row.variant);
  const k = site + (hasUnsizedEndLabel(g) ? ' [rule]' : ' [NO RULE]');
  sites[k] = (sites[k] ?? 0) + 1;
}
console.log(rows.length, sites);
```

After T1, `runTs` goes through the rule, so the probe sees only the cases that still fire. To see what the rule hides,
call `layoutToJson`'s steps without `withEndLabelRule`, or run against the base tree.

## Comparison snippet

Arguments: two summaries. It prints the cases whose `category`, `detail` or `optionsOnly` differ.

```bash
node -e '
const fs=require("fs");const [a,b]=process.argv.slice(1).map(f=>JSON.parse(fs.readFileSync(f)));
const key=c=>JSON.stringify([c.category,c.detail,c.optionsOnly??null]);
const m=new Map(a.cases.map(c=>[c.caseId,c]));
const d=b.cases.filter(c=>!m.has(c.caseId)||key(m.get(c.caseId))!==key(c));
console.log("changed",d.length,"of",b.cases.length);for(const c of d)console.log(c.caseId,"|",c.category,"|",c.detail.slice(0,120));
' off.json on.json
```

## Observation: the in-process path already runs with assertions on under vitest

- **Context**: Reading `test/setup/dev-assertions.ts` and the landed `runComparison` tests.
- **Finding**: vitest's setup file enables assertions in every test file's module graph, so `execute` and
  `runComparison` run their fixtures with assertions on. Only the forked workers start with the library default (off).
- **Impact**: D6. The flag affects only the sharded path.
- **Confidence**: High.
