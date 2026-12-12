// SPDX-License-Identifier: EPL-2.0
import { readFileSync } from 'node:fs';
const R = process.env.PKG!;
const { ElkGraphText } = await import(`${R}/src/graph/text/ElkGraphText.ts`);
const { registerLayered } = await import(`${R}/test/helpers/layered-framework-replay.ts`);
const { RecursiveGraphLayoutEngine } = await import(`${R}/src/core/RecursiveGraphLayoutEngine.ts`);
const { NullElkProgressMonitor } = await import(`${R}/src/core/util/NullElkProgressMonitor.ts`);
registerLayered();
for (const f of process.argv.slice(2)) {
  const { root, errors } = ElkGraphText.load(readFileSync(f, 'utf8'));
  const n = f.split('/').pop();
  if (!root || errors.length) { console.log(n, 'PARSE', errors.map((e: any) => e.message)); continue; }
  try { new RecursiveGraphLayoutEngine().layout(root, new NullElkProgressMonitor()); console.log(n, 'ok', root.getWidth(), root.getHeight()); }
  catch (e: any) { console.log(n, e.constructor.name, e.message, e.stack.split('\n').slice(1,3).join(' ')); }
}
