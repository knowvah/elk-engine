<!-- SPDX-License-Identifier: EPL-2.0 -->

# Pre-move baseline — monorepo-layout T1

Recorded 2026-12-04 on `chore/monorepo-layout` with the tracked tree at `main` `2459b0da` (no source edit; the
mission brief and AD-18 draft were the only working-tree changes, both under `plans/`). macOS arm64, Node 26.3.1.

## Tarball and dist

| Item | Value |
| ---- | ----- |
| `npm pack --dry-run --json` files | 4,392 (sorted list in `pack-manifest.json`) |
| tarball `shasum` / size / unpacked | `b4940f5e4584143b4829e78e85f1911cd457eae9` / 4,623,542 / 24,177,806 bytes |
| `dist/index.js` SHA-256 | `af2685b9582258489407f859c6c4abb0321b60ab18989e646d1e49cda840237b` |
| `dist/index.d.ts` SHA-256 | `1badddf795a1cee3123fe16598ad2232d495080cade3a253c3efb660426cec32` |
| `dist/index.js.map` SHA-256 (informative) | `03315af60e2056116ce1ab3bd6cbb3205a357552ac2faf85047d944129de4ad1` |
| `dist/index.js.map` `sources` | 965 entries, every one relative (`../src/…`) |

The tarball `shasum` covers `package.json`, which T5 edits (scripts, devDependencies), so stop 1 compares the file
list and the two dist hashes, not the tarball hash.

## Gates

| Gate | Result |
| ---- | ------ |
| `npm run typecheck` | exit 0 |
| `npm run complexity` | exit 0 |
| `npm run format:check` | exit 1, only on the untracked `.agent-notes/elk-fork-queue-2026-11.md` (tracked tree clean) |
| `env $SWEEPS npm run coverage -- --reporter=dot --reporter=json` | exit 0, coverage gate ok |
| test files | 1,258 |
| tests | 52,046: 51,954 passed, 92 skipped, 0 failed |
| coverage (statements / branches / functions / lines) | 98.88 / 97.04 / 98.67 / 98.92 |
| `npm run codeql`, `npm run docs:build`, `npm run docs:linkcheck` | not run at T1 (not run at planning either); T5 and T8 run them |
