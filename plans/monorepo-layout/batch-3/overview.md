<!-- SPDX-License-Identifier: EPL-2.0 -->

# Batch 3: release wiring and documentation

Both depend on T5. Their write-sets are disjoint except `PUBLISHING.md` (T6 adds the recovery section, T7 fixes paths
elsewhere in it), so run T6 then T7, inline.

| ID | Description | Agent | Writes | Depends On | Done |
| -- | ----------- | ----- | ------ | ---------- | ---- |
| [T6](T6-release.md) | `.releaserc.json` into the package; `release.yml` working-directory; dry run | inline | `packages/elk-engine/.releaserc.json`, `.github/workflows/release.yml`, `PUBLISHING.md` (recovery section) | T5 | [x] |
| [T7](T7-docs.md) | Root README index; CLAUDE.md, overview, CONTRIBUTING, PUBLISHING paths | inline | `README.md`, `CLAUDE.md`, `docs/architecture/overview.md`, `CONTRIBUTING.md`, `PUBLISHING.md` | T6 | [x] |
