<!-- SPDX-License-Identifier: EPL-2.0 -->

# resize-zero-size-nan: mission brief (issue #108)

## Objective

26 `sporeOverlap` corpus cases throw "Invalid hitboxes for scanline overlap calculation." on the oracle and in the
port. The cause is in ELK `core`: `ElkUtil.resizeNode` scales a node's port positions by `newSize / oldSize`, so a
node that starts at size 0 gives `0 * Infinity = NaN`. #108 asks whether to report it, and whether the scanline's
reaction to `NaN` belongs to the same report. Ruling R2 answers the first (one `knowvah/elk` issue, `queue:ready`, then
resolved for elk-engine); [D2](decisions.md#d2) answers the second (same report). The port keeps the Java behaviour.

Exit: the fork issue is filed to the fork-issue standard with two minimal `.elkt` repros; the port's copy of the
behaviour is pinned by unit tests ([D4](decisions.md#d4)); the docs name the fork issue and say 26; queue gates 1-7 are
green; one squashed commit carries `Refs: #108`; #108 has a comment and stays open ([D6](decisions.md#d6)).

**Not in this mission:** any non-test `src/` change; any ref, vector, golden or recorder change; any write to
`~/git/knowvah/elk`; anything filed or commented on `eclipse-elk/*`; choosing or trying the fix; the `NaN` cases of
#147 and #148 (other mechanisms until shown otherwise: comment there if T1 finds a link).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md),
   [decision-journal.md](decision-journal.md) and `gh issue view 108 --comments`.
3. `git branch --show-current` must print `chore/issue-queue`. Commit the brief if it is not committed
   (`docs(plans): add resize-zero-size-nan mission brief`, `git -c commit.gpgsign=false`). Journal the squash base: the
   driver's base if the prompt names one, else that commit's parent (`9cf28ce8` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning).
   If not, rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it.
   `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD` over `core`, `alg.spore` and `alg.common` gave `7da82fb1`
   (top-down minimum sizes) and `1bf1da95` (carried as patch 0004); neither touches `ElkUtil.java`. Journal a change.
5. The planning baseline is green (journal row `baseline`). Rerun it only if the base differs from `9cf28ce8`.
6. Use `git -C <dir>` for the Java checkout. A bare `cd` there moves the session's working directory.

## Batches

| Batch                          | Tasks                                              | Status |
| ------------------------------ | -------------------------------------------------- | ------ |
| [batch-1](batch-1/overview.md) | T1 evidence, T2 file the fork issue                | [x] |
| [batch-2](batch-2/overview.md) | T3 pin tests, T4 docs, T5 close-out and squash     | [x] |

All tasks run inline, in sequence: T2 needs T1, T4 needs T2's issue number, and T3 is too small to delegate.

## Blast radius

No data model, API contract or service dependency changes; the published package does not change. Engine paths are
relative to `packages/elk-engine/`.

| File                                                           | Action                                  | Task   |
| -------------------------------------------------------------- | --------------------------------------- | ------ |
| `plans/resize-zero-size-nan/fork-issue.md`                     | Create                                  | T1, T2 |
| GitHub: one `knowvah/elk` issue (`queue:ready`)                | Create                                  | T2     |
| GitHub: comments on #108                                       | Create                                  | T2, T5 |
| `src/core/util/ElkUtilSizing.test.ts`                          | Modify (add cases; edit none)           | T3     |
| `src/alg/spore/OverlapRemovalLayoutProvider.sites.test.ts`     | Create                                  | T3     |
| `docs/conformance.md`                                          | Modify (name the fork issue)            | T4     |
| `docs/architecture/alg-packing.md`                             | Modify (name the fork issue; 27 to 26)  | T4     |
| `plans/roadmap.md`, `.agent-notes/`, this brief, the journal   | Append/Create                           | T5     |

Doc versus code conflict found at planning: `docs/architecture/alg-packing.md` (§ 4 "NaN centres", § 5 row #108) says 27
cases. The sweep cache has 26 since oracle patch 0004, as `docs/conformance.md` and `docs/parity-report.md` say.

## Operational readiness

Observability, scalability and on-call: N/A (tests and prose only). Rollback: reversible by reverting the commit. The
fork issue is outward-facing; a wrong one is closed with a comment, never deleted. Backwards compatibility: unaffected.

## Quality gates

After each task run `npx prettier --check <changed files>`. T5 runs queue gates 1-7 from the repository root:

```bash
npm run format:check && npm run typecheck && npm run complexity
npm run coverage
npm run docs:build
npm run codeql
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: empty, no recorder input changes
```

`npm run coverage` is sensitive to other projects' load on this machine. At planning, `test/corpus/phase-sweep.test.ts`
hit its 900 s limit at load averages above 100 (it logged `mismatches=0`), then passed alone in 203 s and in a full
rerun. Check `uptime` first and wait while it is above 12. Never raise a timeout to get green.

## Landing

Subject: `test(core): pin the nan ports of a resized zero-size node` (57 characters). The body says why: the port
copies an ELK defect; R2 sends it to the fork queue as knowvah/elk#<N>; no test pinned either the `NaN` positions or
the scanline throw they cause. Footer `Refs: #108`, no attribution lines (queue rule). Tag
`resize-zero-size-nan/pre-squash`, `git reset --soft <base>`, one `git -c commit.gpgsign=false commit -F <file>`.
Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-13)

- **Tasks:** 5 of 5 done. Nothing is blocked.
- **Fork issue:** knowvah/elk#44, `queue:ready`. Its first repro is smaller than the planned one: two lines, no options.
- **Pins:** 24 tests in two files (7 before the review). No existing assertion changed.
- **Docs:** the four planned places, and two more sentences of `alg-packing.md` that gave 27 as the current count.
- **Decisions:** D1 to D6 hold. D3's trace confirmed the mechanism on repro B and, case by case, on the corpus.
- **Gates:** 1 to 7 green on the first run (journal row `gates`).
- **For the maintainer:** the title of #108 still says 27 cases. When the fork fix is carried, the pin tests need a ruling.
