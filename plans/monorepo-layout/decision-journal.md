<!-- SPDX-License-Identifier: EPL-2.0 -->

# Decision journal — monorepo-layout

Append only. Kinds: `start`, `plan`, `gate`, `fix`, `ruling`, `note`, `finding`.

| Time | Task | Kind | Entry |
| ---- | ---- | ---- | ----- |
| 2026-12-04 10:40 | planning | ruling | Maintainer approved D1-D9, the Phase 5 decomposition (T3/T4 before the move; shared `REPO_ROOT` helpers) and the stop/push-forward lists. Prior session decisions: full move as its own PR; semantic-release-monorepo in PR 2; `@knowvah/elk-svg` published in PR 2. |
| 2026-12-04 10:40 | planning | gate | **Planning baseline** on `main` at `2459b0da` (untouched tracked tree): `npm run typecheck` 0; `npm run complexity` 0; `env $SWEEPS npm run coverage -- --reporter=dot --reporter=json` exit 0: 1,258 files, **52,046 tests: 51,954 passed, 92 skipped, 0 failed**; coverage 98.88 / 97.04 / 98.67 / 98.92 (statements / branches / functions / lines). `npm run format:check` red only on untracked files (`.agent-notes/elk-fork-queue-2026-11.md`, `.plan-mission-progress.md`), clean for tracked files. `codeql`, `docs:build`, `docs:linkcheck` not run at planning (T1 decides). |
| 2026-12-04 10:31 | start | start | Mission start. Branch `chore/monorepo-layout` from `main` at `2459b0da` (unchanged since planning). Brief committed first (`docs(plans): add monorepo-layout mission brief`). Baseline to beat: the planning row above. Executor note: commits are SSH-signed with a hardware key (`id_ed25519_sk`), so each commit waits for a maintainer touch; work continued in the working tree meanwhile, each task staged by its own path list. |
| 2026-12-04 10:38 | T1 | gate | **Pre-move baseline** (tracked tree = `2459b0da`): typecheck 0; complexity 0; `format:check` 1 only on the untracked `.agent-notes/elk-fork-queue-2026-11.md`; coverage exit 0: 1,258 files, 52,046 tests (51,954 passed, 92 skipped, 0 failed), 98.88 / 97.04 / 98.67 / 98.92, equal to planning. `npm pack --dry-run`: 4,392 files (`baseline/pack-manifest.json`); `dist/index.js` `af2685b9…`, `dist/index.d.ts` `1badddf7…` (`baseline/dist-sha256.txt`). `codeql`, `docs:build`, `docs:linkcheck` not run at T1 (T4 runs the docs pair, T5/T8 all three). |
| 2026-12-04 10:38 | T1 | finding | `dist/index.js.map` `sources`: 965 entries, all relative (`../src/…`), so the bundle's sourcemap carries no absolute path; T5's sourcemap risk (stop 1) reduces to the relative layout `dist/` ↔ `src/`, which the move keeps. Map SHA-256 `03315af6…` recorded as informative in `baseline/gates.md`. |
| 2026-12-04 10:36 | T2 | note | AD-18 appended to `plans/elk-engine-skeleton/decisions.md` (pure append: context, D1-D9, consequences incl. D7, rollback, amends AD-7/AD-8). |
