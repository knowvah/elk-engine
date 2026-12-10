<!-- SPDX-License-Identifier: EPL-2.0 -->

# layered-port-alignment-default: mission brief (issue #142)

## Objective

Report to the fork queue that ELK Layered's declared `portAlignment.default = JUSTIFIED` (`Layered.melk:144`) never
reaches node sizing, and record the report in elk-engine. The maintainer ruled on #142: "yes, report upstream and
create a commit. remember to raise the issue locally first, no need to go to the eclipse project proper first". That
is ruling R2 applied: one `knowvah/elk` issue to the fork-issue standard, labelled `queue:ready`, and the case is then
resolved for elk-engine. Nothing in the port changes: `NodeContext.ts:208` reads `CoreOptions.PORT_ALIGNMENT_DEFAULT`
exactly as `NodeContext.java:237` does, and the `scenarios/PortAlignment/*` rows of `layered-pipeline.json` already
pin the effective DISTRIBUTED placement ([D3](decisions.md#d3)).

Exit (#142): a `knowvah/elk` issue exists with a minimal `.elkt` repro run on the oracle and shrunk, the history with
shas, what was checked and what was not, a `**Branch:**` line and a link to this journal ([D1](decisions.md#d1),
[D2](decisions.md#d2)). `docs/conformance.md` and `docs/architecture/alg-layered-pipeline.md` name that issue where
they state the effective behaviour. Queue gates 1-7 are green, and the mission lands as one squashed commit on the base
with `Refs: #142`. #142 gets a comment with the fork issue and the sha, and stays open ([D4](decisions.md#d4)).
`plans/roadmap.md` gains `## Revision <date> (layered-port-alignment-default)`, and
`.agent-notes/layered-port-alignment-default.md` is written, or the journal says nothing novel was found.

**Not in this mission:** any `src/`, test or ref change; any write to `~/git/knowvah/elk`; anything filed or commented
on `eclipse-elk/*`; choosing the fix (the fork queue does); an audit of other algorithm-declared defaults that
`alg.common` reads through `CoreOptions` (the open upstream class eclipse-elk/elk#104; listed as not checked).

## Mission start

1. Read `~/.claude/docs/reference/autonomous-execution.md` in full. The queue rules in your system prompt win over it.
2. Read [decisions.md](decisions.md), [stop-conditions.md](stop-conditions.md), [decision-journal.md](decision-journal.md),
   and `gh issue view 142 --comments`.
3. `git branch --show-current` must print `chore/issue-queue`. If the brief is not committed, commit it with
   `git add plans/layered-port-alignment-default` and
   `git -c commit.gpgsign=false commit -m "docs(plans): add layered-port-alignment-default mission brief"`. Journal
   the squash base: the driver's base if the prompt names one, else that commit's parent (`db1692fb` at planning).
4. Oracle: `~/git/knowvah/elk-oracle/oracle-build.json` must name `8bca22f4…` and patches 0001-0004 (true at planning,
   built 2026-11-25T00:05:58Z). If not, rebuild with `packages/elk-engine/tools/oracle/build.sh` and journal it.
   Journal `git -C ~/git/knowvah/elk log --oneline 8bca22f4..HEAD -- plugins/org.eclipse.elk.alg.layered plugins/org.eclipse.elk.alg.common plugins/org.eclipse.elk.core`.
5. The planning baseline is journal row `planning`. Rerun it only if the base sha differs from `db1692fb`.
6. Find the first batch below marked `[ ]`, read its `overview.md`, and resume at its first task that is not done.

## Batches

| Batch | Tasks | Status |
| ----- | ----- | ------ |
| [batch-1](batch-1/overview.md) | T1 repro + history, T2 file the fork issue | [x] |
| [batch-2](batch-2/overview.md) | T3 docs, T4 close-out + squash | [x] |

All tasks run inline and in sequence; each needs the one before it, so nothing passes the parallelism test.

## Blast radius

No data model, API contract or service dependency changes. The published package does not change: no `src/` file, no
test, no ref, no export. Engine paths are relative to `packages/elk-engine/`.

| File | Action | Task |
| ---- | ---- | ---- |
| `plans/layered-port-alignment-default/fork-issue.md` | Create (repro, shrink record, history, issue body) | T1, T2 |
| GitHub: one `knowvah/elk` issue, `queue:ready` | Create | T2 |
| GitHub: comments on #142 | Create | T2, T4 |
| `docs/conformance.md` (`:1544-1546` after the edit) | Modify (name the fork issue) | T3 |
| `docs/architecture/alg-layered-pipeline.md` (`:69-72` after the edit) | Modify (name the fork issue) | T3 |
| `plans/roadmap.md`, `.agent-notes/layered-port-alignment-default.md`, this brief, the journal | Append/Create | T4 |

Doc versus code conflicts found at planning: none. Both docs already state the effective behaviour correctly. The
generated option text (`LayeredOptions.ts:908-911`, the docs-site option pages) says JUSTIFIED because the Java
metadata does; it stays verbatim (Java-faithful).

**Consumer impact.** None from this mission. A consumer who reads the option metadata
(`LayeredOptions.PORT_ALIGNMENT_DEFAULT`, the option registry, the docs-site option pages; `LayeredOptions.ts` is
generated from `Layered.melk` and is not edited by hand) sees JUSTIFIED, while an unset side is placed DISTRIBUTED,
as on the JVM. Of the two fixes the fork issue lists, setting `Layered.melk:144` to DISTRIBUTED changes only that
metadata; making layered read `LayeredOptions.PORT_ALIGNMENT_DEFAULT` changes every layered layout that sets no port
alignment.

**When knowvah/elk#33 lands.** The fix reaches the port only as a carried oracle patch or through a pin move
(`docs/architecture/elk-upgrade.md`), never from the fork branch alone. If the fix sets the layered declaration to
DISTRIBUTED: `LayeredOptions.ts` is regenerated by `tools/melk`, the two layered `addOptionSupport` rows for
`org.eclipse.elk.portAlignment.default` in `test/golden/refs/java/metadata.json` flip to DISTRIBUTED by recorder, the
`scenarios/PortAlignment/*` rows of `test/golden/refs/java/layered-pipeline.json` stay as they are, and the clause
naming knowvah/elk#33 in `docs/conformance.md` and `docs/architecture/alg-layered-pipeline.md` is reworded. If the fix
makes layered read its own property instead, the metadata rows stay and the unset-side `scenarios/PortAlignment/*`
rows flip to the JUSTIFIED positions, re-recorded by script and journaled with the patch id.

## Quality gates

After each task, `npx prettier --check <changed files>`. T4 runs queue gates 1-7 from the repository root and journals
each one:

```bash
npm run format:check && npm run typecheck && npm run complexity   # never trust plain lizard's exit code
npm run coverage                                                  # 90/90/90/90, the full suite
npm run docs:build                                                # journal the typedoc warning count (200 at the last mission)
npm run codeql                                                    # every finding fixed or accepted with a reason
git diff --exit-code <base> -- packages/elk-engine/test/golden/refs/   # gate 7: empty (no recorder input changes)
```

No recorder or regen script's inputs change, so gate 7 reruns none. The oracle runs in T1 are short (about 1 s
each); still check `uptime` and wait while it is above 12.

## Landing

Subject: `docs(layered): report the unused layered port alignment default` (63 characters, lowercase). The body gives
the why: the declared JUSTIFIED default has had no effect on node sizing since `3982275e` (2017, #247) moved the core
default to DISTRIBUTED; R2 sends it to the fork queue as `knowvah/elk#<N>`; the port stays verbatim and the
`scenarios/PortAlignment/*` rows pin the behaviour. Footer `Refs: #142`, and no attribution lines (queue rule). Tag
`layered-port-alignment-default/pre-squash`, run `git reset --soft <base>`, and make one commit with
`git -c commit.gpgsign=false commit -F <file>`. Never push.

## Documents

[decisions.md](decisions.md) · [stop-conditions.md](stop-conditions.md) · [decision-journal.md](decision-journal.md) ·
[diagrams/data-flow.md](diagrams/data-flow.md) · [diagrams/component-map.md](diagrams/component-map.md)

## Mission summary (2026-12-09)

- Tasks: 4 of 4 done (T1-T4). The fork issue is knowvah/elk#33 (`queue:ready`, branch
  `fix/layered-port-alignment-default`), filed under ruling R2; #142 has comments and keeps its labels.
- The repro shrank past the planning candidate to one 100 × 80 node with two ports and no options (unset and
  DISTRIBUTED: y 53.33, 26.67; JUSTIFIED: y 80, 0). The port gives the oracle's coordinates exactly in a scratch run.
- Decisions: D1-D4 held. Journal departures: the brief's `$X.PORT_ALIGNMENT_DEFAULT` pattern matches nothing in
  ast-grep's Java grammar, so the reader proof used the bare identifier with a control; the history gained `3090bc47`
  and `74374701`; the filed body joins soft line breaks for GitHub. None needs review.
- Gates 1-7 green: 52,135 tests passed, 83 skipped; coverage 98.92 / 97.05 / 98.67 / 98.88; 200 typedoc warnings;
  CodeQL clean with no new acceptance; refs unchanged.
- Follow-ups: none filed. Not checked (listed in the issue): Eclipse's layout view, other algorithm-declared defaults
  read through `CoreOptions` (eclipse-elk/elk#104), SOUTH, FIXED_ORDER/FIXED_POS, hierarchical nodes.
