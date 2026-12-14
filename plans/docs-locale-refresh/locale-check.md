<!-- SPDX-License-Identifier: EPL-2.0 -->

# The locale check

Save as `$TMPDIR/locale-check.mjs` and run from the repository root: `node "$TMPDIR/locale-check.mjs"`. It is evidence for the
journal, not part of the repository ([D5](decisions.md#d5)). It compares the inline code spans and the `#<n>` issue numbers of each
locale page with those of its English sources (`plantuml` fences dropped) and checks each `sourceHash`.

```js
import { existsSync, readdirSync, readFileSync } from 'node:fs';

const { hashSource, parseSourceHash } = await import(`${process.cwd()}/scripts/i18n-hash.mjs`);
const PAGES = {
  'guide/architecture.md': ['docs/architecture/overview.md', 'docs/architecture/component-map.md'],
  'guide/java-foundations.md': ['docs-site/guide/java-foundations.md'],
};
const read = (path) => readFileSync(path, 'utf8');
const count = (text) => {
  const prose = text.replace(/^```plantuml[\s\S]*?^```$/gm, '').replace(/\s*\n\s*/g, ' ');
  const out = new Map();
  const add = (key) => out.set(key, (out.get(key) ?? 0) + 1);
  for (const m of prose.matchAll(/`([^`]+)`/g)) add(m[1]);
  for (const m of prose.replace(/\]\([^)]*\)/g, ']').matchAll(/#\d+/g)) add(m[0]);
  return out;
};
const locales = readdirSync('docs-site').filter((d) => /^[a-z]{2}(-[a-z]{2})?$/.test(d));
for (const [rel, sources] of Object.entries(PAGES)) {
  const english = count(sources.map(read).join('\n'));
  for (const locale of locales) {
    const path = `docs-site/${locale}/${rel}`;
    if (!existsSync(path)) throw new Error(`missing ${path}`);
    const page = count(read(path));
    const diff = [...new Set([...english.keys(), ...page.keys()])]
      .filter((key) => (english.get(key) ?? 0) !== (page.get(key) ?? 0))
      .map((key) => `${key} ${english.get(key) ?? 0}->${page.get(key) ?? 0}`);
    const hash = parseSourceHash(read(path)) === hashSource(sources) ? 'hash ok' : 'STALE';
    console.log(`${path}: ${hash}; ${diff.length === 0 ? 'equal' : diff.join(' | ')}`);
  }
}
```
