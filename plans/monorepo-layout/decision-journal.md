<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal — monorepo-layout

Append only. Kinds: `start`, `plan`, `gate`, `fix`, `ruling`, `note`, `finding`.

| Time | Task | Kind | Entry |
| ---- | ---- | ---- | ----- |
| 2026-12-04 10:40 | planning | ruling | Maintainer approved D1-D9, the Phase 5 decomposition (T3/T4 before the move; shared `REPO_ROOT` helpers) and the stop/push-forward lists. Prior session decisions: full move as its own PR; semantic-release-monorepo in PR 2; `@knowvah/elk-svg` published in PR 2. |
| 2026-12-04 10:40 | planning | gate | **Planning baseline** on `main` at `2459b0da` (untouched tracked tree): `npm run typecheck` 0; `npm run complexity` 0; `env $SWEEPS npm run coverage -- --reporter=dot --reporter=json` exit 0: 1,258 files, **52,046 tests: 51,954 passed, 92 skipped, 0 failed**; coverage 98.88 / 97.04 / 98.67 / 98.92 (statements / branches / functions / lines). `npm run format:check` red only on untracked files (`.agent-notes/elk-fork-queue-2026-11.md`, `.plan-mission-progress.md`), clean for tracked files. `codeql`, `docs:build`, `docs:linkcheck` not run at planning (T1 decides). |
