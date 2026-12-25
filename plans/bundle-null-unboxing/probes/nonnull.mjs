// SPDX-License-Identifier: EPL-2.0
// Lists every non-null assertion `expr!` in src whose result is a plain number or boolean. It does not list casts, nor a null
// that a type hides (`IProperty<number>`). It loads TypeScript from the package it is given: pass a checkout you trust.
// usage, from the repository root: node plans/bundle-null-unboxing/probes/nonnull.mjs packages/elk-engine
import { createRequire } from 'node:module';
import path from 'node:path';
const fail = (text) => {
  console.error(`nonnull.mjs: ${text}`);
  process.exit(1);
};
if (process.argv.length < 3) fail('usage: node nonnull.mjs <package directory>');
const pkg = path.resolve(process.argv[2]);
let ts;
try {
  ts = createRequire(path.join(pkg, 'tools/typedoc/package.json'))('typescript');
} catch (error) {
  fail(`no TypeScript in ${pkg}/tools/typedoc, "npm run docs:api" installs it (${error.code})`);
}
if (ts.getParsedCommandLineOfConfigFile === undefined) fail(`TypeScript ${ts.version} has no classic API; use packages/elk-engine`);
const cfg = ts.getParsedCommandLineOfConfigFile(path.join(pkg, 'tsconfig.json'), {}, {
  ...ts.sys,
  onUnRecoverableConfigFileDiagnostic: (d) => fail(ts.flattenDiagnosticMessageText(d.messageText, ' ')),
});
const prog = ts.createProgram(cfg.fileNames, cfg.options);
const ck = prog.getTypeChecker();
const N = ts.TypeFlags;
const prim = (t) => (t.isUnion() ? t.types : [t]).every((x) => x.flags & (N.NumberLike | N.BooleanLike));
for (const sf of prog.getSourceFiles()) {
  const rel = path.relative(path.join(pkg, 'src'), sf.fileName);
  if (rel.startsWith('..') || rel.includes('.test.') || sf.isDeclarationFile) continue;
  const visit = (n) => {
    if (ts.isNonNullExpression(n) && prim(ck.getTypeAtLocation(n))) {
      const kind = ts.isElementAccessExpression(n.expression) ? 'INDEX' : 'OTHER';
      const l = sf.getLineAndCharacterOfPosition(n.getStart()).line + 1;
      console.log(`${kind}\t${rel}:${l}\t${n.getText().replace(/\s+/g, ' ')}\t${ts.isElementAccessExpression(n.expression) ? ck.typeToString(ck.getTypeAtLocation(n.expression.expression)) : ''}`);
    }
    ts.forEachChild(n, visit);
  };
  visit(sf);
}
