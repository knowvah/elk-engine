<!-- SPDX-License-Identifier: EPL-2.0 -->

# The page check

Save as `$TMPDIR/page-check.mjs` and run from the repository root: `node "$TMPDIR/page-check.mjs"`. It is evidence for the journal, not part of
the repository ([G7](decisions.md#g7)). It compares fences, `<<<` snippet lines, heading levels, the bold bullets, link targets and code
spans of each locale's page with the English page, and checks the `sourceHash`. Before T1 it prints `missing` 23 times. It does not see a
wrong word, so it does not replace the read-back.

```js
import { existsSync, readdirSync, readFileSync } from 'node:fs';

const { hashSource, parseSourceHash } = await import(`${process.cwd()}/scripts/i18n-hash.mjs`);
const REL = 'guide/getting-started.md';
const SOURCE = `docs-site/${REL}`;
const read = (path) => readFileSync(path, 'utf8');
const body = (md) => md.replace(/^---\n[\s\S]*?\n---\n/, '');

function facts(md) {
  const fences = [...body(md).matchAll(/^```[\s\S]*?^```$/gm)].map((m) => m[0]);
  const prose = body(md).replace(/^```[\s\S]*?^```$/gm, '');
  const all = (re) => [...prose.matchAll(re)].map((m) => m[1]);
  return {
    fences,
    snippets: all(/^<<< (.+)$/gm),
    headings: all(/^(#+) /gm),
    bullets: all(/^(- \*\*)/gm),
    links: all(/\]\(([^)]+)\)/g).sort(),
    spans: [...prose.replace(/\s*\n\s*/g, ' ').matchAll(/`([^`]+)`/g)].map((m) => m[1]).sort(),
  };
}

const english = facts(read(SOURCE));
const hash = hashSource(SOURCE);
for (const locale of readdirSync('docs-site').filter((d) => /^[a-z]{2}(-[a-z]{2})?$/.test(d))) {
  const path = `docs-site/${locale}/${REL}`;
  if (!existsSync(path)) {
    console.log(`${path}: missing`);
    continue;
  }
  const page = facts(read(path));
  const diff = Object.keys(english).filter((k) => JSON.stringify(english[k]) !== JSON.stringify(page[k]));
  const state = parseSourceHash(read(path)) === hash ? 'hash ok' : 'STALE';
  console.log(`${path}: ${state}; ${diff.length === 0 ? 'equal' : `differs: ${diff.join(', ')}`}`);
}
```
