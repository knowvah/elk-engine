<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 1: #250

Writes: `package-lock.json`, `packages/elk-engine/tools/typedoc/package-lock.json`.

- Given the root lockfile, when `npm audit fix` ran, then `npm audit` lists no critical and no `domutils` finding.
- Given the new lockfile, when `npm ci`, the gates, `npm run docs:build` and `npm run publish:check` run, then all pass.
- Given what remains, when the issue is closed, then a comment names each high and why it stays.
